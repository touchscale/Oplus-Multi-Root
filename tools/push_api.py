#!/usr/bin/env python3
"""
Push the working tree to GitHub through the REST API instead of `git push`.

Why: the git transport keeps dying on this network (TLS resets, early EOF),
while plain HTTPS API calls go through. The script diffs the local files
against the remote tree, uploads only what changed, and creates one commit.

Usage:
    python3 tools/push_api.py "commit message"
    python3 tools/push_api.py --dry-run "commit message"

The token is read from /sdcard/Download/gh_token.txt (or $GH_TOKEN).

File produced by CI (update.json) and build outputs are excluded so that a
local push never fights with the workflow.
"""

import base64
import hashlib
import json
import os
import subprocess
import sys
import urllib.error
import urllib.request

REPO = "touchscale/Oplus-Multi-Root"
BRANCH = "main"
TOKEN_FILE = "/sdcard/Download/gh_token.txt"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

EXCLUDE_DIRS = {
    ".git", "dist", "build", "apk/build", "apk-multi/build",
    "__pycache__", "third_party/Shark-en/app",
    "third_party/Shark-en/exploit/rust-kplant/target",
    "third_party/Shark-en/exploit/rust-k61821/target",
    "node_modules", ".github/workflows/cache",
}
EXCLUDE_FILES = {"update.json"}
EXCLUDE_SUFFIX = (".apk", ".idsig", ".keystore", ".jks", ".pyc", ".zip")


def token():
    tok = os.environ.get("GH_TOKEN")
    if tok:
        return tok.strip()
    with open(TOKEN_FILE) as f:
        return f.read().strip()


def api(method, path, body=None, raw=False):
    url = "https://api.github.com" + path
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", "Bearer " + token())
    req.add_header("Accept", "application/vnd.github+json")
    if data:
        req.add_header("Content-Type", "application/json")
    req.add_header("User-Agent", "oplus-root-push")
    for attempt in range(5):
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                payload = r.read()
                return payload if raw else (json.loads(payload) if payload else None)
        except urllib.error.HTTPError as e:
            detail = e.read().decode("utf-8", "ignore")[:300]
            if e.code in (409, 422) and attempt == 4:
                raise SystemExit("API %s %s failed: %s %s" % (method, path, e.code, detail))
            if e.code >= 500 and attempt < 4:
                continue
            raise SystemExit("API %s %s failed: %s %s" % (method, path, e.code, detail))
        except (urllib.error.URLError, TimeoutError, OSError):
            if attempt == 4:
                raise
    raise SystemExit("unreachable")


def git_blob_sha(path):
    """SHA-1 of the blob as git would hash it."""
    with open(path, "rb") as f:
        data = f.read()
    h = hashlib.sha1()
    h.update(b"blob %d\0" % len(data))
    h.update(data)
    return h.hexdigest(), data


def local_files():
    out = {}
    for dirpath, dirnames, filenames in os.walk(ROOT):
        rel_dir = os.path.relpath(dirpath, ROOT).replace(os.sep, "/")
        if rel_dir == ".":
            rel_dir = ""
        dirnames[:] = [
            d for d in dirnames
            if (os.path.join(rel_dir, d).lstrip("./") if rel_dir else d) not in EXCLUDE_DIRS
        ]
        for name in filenames:
            rel = (rel_dir + "/" + name).lstrip("/")
            if rel in EXCLUDE_FILES:
                continue
            if rel.endswith(EXCLUDE_SUFFIX):
                continue
            if any(rel.startswith(d + "/") for d in EXCLUDE_DIRS):
                continue
            out[rel] = os.path.join(dirpath, name)
    return out


def main():
    args = [a for a in sys.argv[1:]]
    dry = "--dry-run" in args
    args = [a for a in args if a != "--dry-run"]
    if not args:
        raise SystemExit('usage: push_api.py ["message"]')
    message = args[0]

    ref = api("GET", "/repos/%s/git/ref/heads/%s" % (REPO, BRANCH))
    head_sha = ref["object"]["sha"]
    head = api("GET", "/repos/%s/git/commits/%s" % (REPO, head_sha))
    base_tree = head["tree"]["sha"]
    tree = api("GET", "/repos/%s/git/trees/%s?recursive=1" % (REPO, base_tree))
    remote = {}
    for item in tree.get("tree", []):
        if item["type"] == "blob":
            remote[item["path"]] = item["sha"]
    remote_set = set(remote)

    changed = []
    added = []
    deleted = []
    for rel, path in sorted(local_files().items()):
        sha, _ = git_blob_sha(path)
        if rel not in remote_set:
            added.append((rel, path, sha))
        elif remote[rel] != sha:
            changed.append((rel, path, sha))
    # Deletions: only paths that exist remotely, look like our sources, and are
    # not CI-managed.  Without a tracked manifest this is the safe subset.
    for rel in sorted(remote_set):
        if rel in EXCLUDE_FILES:
            continue
        if rel.endswith(EXCLUDE_SUFFIX) and not rel.startswith("apk-assets/"):
            continue
        if not os.path.exists(os.path.join(ROOT, rel)):
            deleted.append(rel)

    print("head=%s tree=%s" % (head_sha[:10], base_tree[:10]))
    print("add=%d update=%d delete=%d" % (len(added), len(changed), len(deleted)))
    for rel, _, _ in added[:10]:
        print("  + " + rel)
    for rel, _, _ in changed[:10]:
        print("  * " + rel)
    for rel in deleted[:10]:
        print("  - " + rel)
    if dry:
        return
    if not (added or changed or deleted):
        print("nothing to push")
        return

    entries = []
    for rel, path, sha in added + changed:
        data = open(path, "rb").read()
        blob = api("POST", "/repos/%s/git/blobs" % REPO, {
            "content": base64.b64encode(data).decode(),
            "encoding": "base64",
        })
        entries.append({"path": rel, "mode": "100644", "type": "blob", "sha": blob["sha"]})
    for rel in deleted:
        entries.append({"path": rel, "mode": "100644", "type": "blob", "sha": None})

    new_tree = api("POST", "/repos/%s/git/trees" % REPO, {
        "base_tree": base_tree,
        "tree": entries,
    })
    commit = api("POST", "/repos/%s/git/commits" % REPO, {
        "message": message,
        "tree": new_tree["sha"],
        "parents": [head_sha],
    })
    api("PATCH", "/repos/%s/git/refs/heads/%s" % (REPO, BRANCH), {
        "sha": commit["sha"],
        "force": False,
    })
    print("pushed %s" % commit["sha"])
    print("https://github.com/%s/commit/%s" % (REPO, commit["sha"]))


if __name__ == "__main__":
    main()
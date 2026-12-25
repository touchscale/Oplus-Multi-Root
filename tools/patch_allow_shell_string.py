#!/usr/bin/env python3
"""Patch Shark Rust engines that build a shell command string.

Replace the literal `--allow-shell` with `$ALLOW_SHELL ` (13 bytes, same
length).  The app sets ALLOW_SHELL=--allow-shell to keep the old behaviour,
or ALLOW_SHELL= (empty) to omit the flag.  Only shell-command strings are
safe to patch; argv-based engines are rebuilt from source or shipped as a
separate noas helper.
"""
import sys

TARGETS = [
    "apk-multi/jniLibs/arm64-v8a/libcph2841.so",
    "apk-multi/jniLibs/arm64-v8a/libk61157.so",
    "apk-multi/jniLibs/arm64-v8a/libk61238.so",
    "apk-multi/jniLibs/arm64-v8a/libk61258.so",
    "apk-multi/jniLibs/arm64-v8a/libk61269.so",
    "apk-multi/jniLibs/arm64-v8a/libk61821.so",
    "apk-multi/jniLibs/arm64-v8a/libk66118.so",
    "apk-multi/jniLibs/arm64-v8a/libk66118_13t.so",
    "apk-multi/jniLibs/arm64-v8a/libkace5.so",
]

OLD = b"--allow-shell"
NEW = b"$ALLOW_SHELL "  # 13 bytes: same length as OLD

for p in TARGETS:
    d = open(p, "rb").read()
    n = d.count(OLD)
    if n != 1:
        print(f"skip {p}: {n} occurrence(s)", file=sys.stderr)
        continue
    d = d.replace(OLD, NEW, 1)
    open(p, "wb").write(d)
    print(f"patched {p}")

#!/usr/bin/env bash
# Generate profiles/<id>.json + .syms + device_profile.h from a device vmlinux.
#   tools/add_profile.sh --vmlinux vmlinux --ko lkm-aarch64-android13-5.15_kernelsu.ko \
#     --release "$(uname -r)" --device OP5D0B --kmi android13-5.15 --id oplus-op5d0b-5.15 \
#     [--pick-first] [--allow-missing]
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ARGS=()
ID=""
while [ $# -gt 0 ]; do
  case "$1" in
    --id) ID="$2"; ARGS+=("$1" "$2"); shift 2;;
    --out) echo "use --id, not --out" >&2; exit 2;;
    *) ARGS+=("$1"); shift;;
  esac
done
[ -n "$ID" ] || { echo "--id is required" >&2; exit 2; }
OUT="$ROOT/profiles/$ID.json"
python3 "$ROOT/tools/mkprofile.py" "${ARGS[@]}" --out "$OUT"
python3 "$ROOT/tools/gen_header.py" "$OUT" "$ROOT/profiles/$ID.hppreview.h"
echo "[+] profile: $OUT"
echo "[+] symbols: $OUT.syms"
echo "[+] preview header: $ROOT/profiles/$ID.hppreview.h (build uses build/headers/)"

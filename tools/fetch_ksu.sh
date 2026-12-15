#!/usr/bin/env bash
# Download the KernelSU v3.3.2 assets for one KMI.
#   tools/fetch_ksu.sh android13-5.15 ./ksu-v3.3.2
#   tools/fetch_ksu.sh android13-5.15 ./ksu-v3.3.2 --manager
set -euo pipefail
KMI="${1:?usage: fetch_ksu.sh <kmi> <outdir> [--manager]}"
OUT="${2:?usage: fetch_ksu.sh <kmi> <outdir> [--manager]}"
MANAGER=0
[ "${3:-}" = "--manager" ] && MANAGER=1
BASE="https://github.com/tiann/KernelSU/releases/download/v3.3.2"
mkdir -p "$OUT"
get() {
  local name="$1"
  echo "[*] $name"
  curl -fL --retry 3 -o "$OUT/$name" "$BASE/$name"
  sha256sum "$OUT/$name"
}
get "lkm-aarch64-${KMI}_kernelsu.ko"
get "ksud-aarch64-linux-android"
if [ "$MANAGER" -eq 1 ]; then
  get "KernelSU_v3.3.2_32767-release.apk"
fi

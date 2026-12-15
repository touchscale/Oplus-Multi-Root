#!/usr/bin/env bash
# Extract an uncompressed vmlinux ELF from an Android boot/vendor_boot image.
#   tools/extract_vmlinux.sh boot.img vmlinux
# Requires magiskboot or unpack_bootimg.  Kernel may live in vendor_boot on
# some devices; pass whichever image contains it.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
IMG="${1:?usage: extract_vmlinux.sh <boot.img|vendor_boot.img> <out-vmlinux>}"
OUT="${2:?usage: extract_vmlinux.sh <boot.img|vendor_boot.img> <out-vmlinux>}"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

if command -v magiskboot >/dev/null 2>&1; then
  (cd "$TMP" && magiskboot unpack "$IMG" >/dev/null)
  K="$TMP/kernel"
elif command -v unpack_bootimg >/dev/null 2>&1; then
  unpack_bootimg --boot_img "$IMG" --out "$TMP" >/dev/null
  K="$TMP/kernel"
else
  echo "need magiskboot or unpack_bootimg" >&2
  exit 1
fi
[ -f "$K" ] || { echo "no kernel found in $IMG" >&2; exit 1; }
"$ROOT/tools/extract-vmlinux" "$K" > "$OUT.tmp"
head -c4 "$OUT.tmp" | od -An -tx1 | grep -q '7f 45 4c 46' || {
  echo "result is not an ELF; try the vendor_boot image or another extraction path" >&2
  rm -f "$OUT.tmp"; exit 1; }
mv "$OUT.tmp" "$OUT"
echo "[+] $OUT"

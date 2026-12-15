#!/usr/bin/env bash
# Push and run one profile's exploit + KernelSU 3.3.2 assets over adb.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ADB="${ADB:-adb}"
PROFILE=""
LKM=""
KSUD=""
SYMS=""
EXP=""
CHECK_ONLY=0
FORCE=0
NO_PUSH=0

usage() {
  cat <<'USAGE'
usage: tools/run_device.sh <profile-id> [options]
  --lkm PATH     lkm-aarch64-<kmi>_kernelsu.ko from KernelSU v3.3.2
  --ksud PATH    ksud-aarch64-linux-android from KernelSU v3.3.2
  --syms PATH    ko symbol table (default: profiles/<id>.json.syms)
  --exp PATH     exploit binary (default: dist/exp-<id>)
  --check        only run --check (profile + environment preflight)
  --force        pass --force to both preflight and exploit
  --no-push      reuse files already in /data/local/tmp
  Environment: ADB=/path/to/adb
USAGE
}

while [ $# -gt 0 ]; do
  case "$1" in
    --lkm) LKM="$2"; shift 2;;
    --ksud) KSUD="$2"; shift 2;;
    --syms) SYMS="$2"; shift 2;;
    --exp) EXP="$2"; shift 2;;
    --check) CHECK_ONLY=1; shift;;
    --force) FORCE=1; shift;;
    --no-push) NO_PUSH=1; shift;;
    -h|--help) usage; exit 0;;
    -*) echo "unknown option: $1" >&2; usage; exit 2;;
    *) PROFILE="$1"; shift;;
  esac
done

if [ -z "$PROFILE" ]; then usage; exit 2; fi
JSON="$ROOT/profiles/$PROFILE.json"
EXP="${EXP:-$ROOT/dist/exp-$PROFILE}"
SYMS="${SYMS:-$JSON.syms}"
[ -f "$JSON" ] || { echo "profile not found: $JSON" >&2; exit 1; }
[ -x "$EXP" ] || { echo "exploit not built: $EXP (make PROFILE=$PROFILE)" >&2; exit 1; }
[ -f "$SYMS" ] || { echo "symbol table not found: $SYMS" >&2; exit 1; }

KMI=$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["kmi"])' "$JSON")
RELEASE=$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["kernel_release"])' "$JSON")
echo "[*] profile=$PROFILE kmi=$KMI release=$RELEASE"

if [ "$NO_PUSH" -eq 0 ]; then
  [ -f "$LKM" ] || { echo "--lkm is required" >&2; exit 1; }
  [ -f "$KSUD" ] || { echo "--ksud is required" >&2; exit 1; }
  base="$(basename "$LKM")"
  case "$base" in
    *"$KMI"*) ;;
    *) echo "[-] $base does not look built for KMI $KMI" >&2; exit 1;;
  esac
  "$ADB" get-state >/dev/null
  "$ADB" shell 'mkdir -p /data/local/tmp'
  "$ADB" push "$EXP" /data/local/tmp/cve99491-exp >/dev/null
  "$ADB" push "$LKM" /data/local/tmp/ksu-lkm.ko >/dev/null
  "$ADB" push "$KSUD" /data/local/tmp/ksud >/dev/null
  "$ADB" push "$SYMS" /data/local/tmp/ko-syms.txt >/dev/null
  "$ADB" shell 'chmod 755 /data/local/tmp/cve99491-exp /data/local/tmp/ksud; chmod 644 /data/local/tmp/ksu-lkm.ko /data/local/tmp/ko-syms.txt'
fi

FORCE_ARG=""
[ "$FORCE" -eq 1 ] && FORCE_ARG="--force"

echo "[*] preflight: profile + environment"
"$ADB" shell "/data/local/tmp/cve99491-exp --check $FORCE_ARG" || {
  rc=$?
  echo "[-] preflight failed (rc=$rc). Fix the device/profile first; --force skips it." >&2
  exit $rc
}
[ "$CHECK_ONLY" -eq 1 ] && exit 0

echo "[*] running exploit chain"
set +e
"$ADB" shell "/data/local/tmp/cve99491-exp $FORCE_ARG"
rc=$?
set -e
echo "[*] exploit exit=$rc"

echo "[*] KernelSU verification"
"$ADB" shell '/data/adb/ksud debug version; su -c id' 2>&1 || true
exit $rc

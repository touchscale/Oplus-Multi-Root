#!/system/bin/sh
# OplusRoot CVE-2026-98260: 6.1 系列两段式收尾（对应文档 OplusRoot-98260-KernelSU）
#   阶段 1  timer_capfirst3 capfirst : 关 SELinux / 卸 guard / 一次性 uid=0
#   阶段 2  timer_ksu2 fake          : fake cred (full caps) + ksud late-load
# 由 OplusRoot runTimerCapfirst() 用 setsid 启动；stdout 就是 App 看的 timer98260.log。
# MGR_PKG / MGR_KSUD 由 App 传入；未传时用 KernelSU 默认值。

[ -n "$MGR_PKG" ] || MGR_PKG=me.weishu.kernelsu
[ -n "$MGR_KSUD" ] || MGR_KSUD=/data/local/tmp/ksud
export MGR_PKG MGR_KSUD
export ALLOW_SHELL=1

CAP=/data/local/tmp/timer_capfirst3
KSU=/data/local/tmp/timer_ksu2
LOG1=/data/local/tmp/oplus98260_capfirst.log
LOG2=/data/local/tmp/oplus98260_ksu.log

rm -f "$LOG1" "$LOG2"

if [ ! -x "$CAP" ] || [ ! -x "$KSU" ]; then
    echo "[!] OplusRoot 98260 helper missing"
    echo "slide calibration plant failed"
    exit 1
fi

"$CAP" capfirst > "$LOG1" 2>&1
if ! grep -q 'ROOT_SHELL_OK' "$LOG1" 2>/dev/null; then
    tail -n 120 "$LOG1" 2>/dev/null
    echo "slide calibration plant failed"
    exit 1
fi
if grep -q 'parking' "$LOG1" 2>/dev/null; then
    tail -n 40 "$LOG1" 2>/dev/null
    echo "slide calibration plant failed"
    exit 1
fi

setsid "$KSU" fake > "$LOG2" 2>&1 &

i=0
while [ "$i" -lt 900 ]; do
    if grep -q '^kernelsu ' /proc/modules 2>/dev/null || grep -q '^sukisu ' /proc/modules 2>/dev/null || grep -q '^sevenk ' /proc/modules 2>/dev/null; then
        echo "KSU_LOADED"
        echo "ROOT_SHELL_OK"
        exit 0
    fi
    i=$((i + 1))
    sleep 0.2
done

echo "KSU_MISSING"
tail -n 120 "$LOG2" 2>/dev/null
exit 1

#!/system/bin/sh
# Run on the device as the unprivileged shell user:
#   adb push tools/device_probe.sh /data/local/tmp/ && \
#   adb shell sh /data/local/tmp/device_probe.sh
# Collects the facts needed to select a profile and KMI.  Read-only.

echo "=== identity ==="
for p in ro.product.brand ro.product.manufacturer ro.product.model \
         ro.product.device ro.product.name ro.build.version.release \
         ro.build.version.sdk ro.build.fingerprint ro.soc.model \
         ro.boot.hardware ro.boot.hardware.platform \
         ro.boot.verifiedbootstate ro.boot.flash.locked; do
  echo "$p=$(getprop $p)"
done
echo "uname=$(uname -a)"
grep -m1 '^Linux version' /proc/version 2>/dev/null
echo "identity=$(id)"
echo "selinux=$(getenforce 2>/dev/null)"
echo "panic_on_warn=$(cat /proc/sys/kernel/panic_on_warn 2>/dev/null || echo unreadable)"
echo "page_size=$(getconf PAGESIZE 2>/dev/null)"

echo "=== uhid ==="
ls -lZ /dev/uhid 2>&1
test -r /dev/uhid && echo "uhid_read=yes" || echo "uhid_read=no"
test -w /dev/uhid && echo "uhid_write=yes" || echo "uhid_write=no"

echo "=== wacom hid ==="
echo "driver_dir=$(ls -d /sys/bus/hid/drivers/wacom 2>/dev/null || echo missing)"
echo "module_dir=$(ls -d /sys/module/wacom 2>/dev/null || echo missing)"
grep -i wacom /proc/modules 2>/dev/null || true
ls /sys/bus/hid/devices 2>/dev/null | head -20

echo "=== tracefs ==="
TR=/sys/kernel/tracing
ls -ld "$TR" 2>&1
ls -l "$TR/events/kmem" 2>/dev/null | head -5
for f in events/kmem/rss_stat/trigger events/kmem/kmalloc/trigger \
         per_cpu/cpu0/trace_pipe_raw tracing_on; do
  ls -lZ "$TR/$f" 2>&1
done
test -w "$TR/tracing_on" && echo "tracing_on_write=yes" || echo "tracing_on_write=no"

echo "=== kernel config (if readable) ==="
if [ -r /proc/config.gz ]; then
  zcat /proc/config.gz 2>/dev/null | grep -E 'CONFIG_HID_WACOM=|CONFIG_UHID=|CONFIG_SECURITY_SELINUX=|CONFIG_CFI|CONFIG_RANDOMIZE_BASE|CONFIG_MODULE_SIG' || true
else
  echo "/proc/config.gz unreadable"
fi

echo "=== modules / ksu presence ==="
ls -l /data/adb/ksud /data/adb/ksu 2>&1 | head
ls -l /data/local/tmp/ksu-lkm.ko 2>/dev/null || true

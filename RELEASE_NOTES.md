# 1.39-multi

- Timer 链在模块加载成功后直接探测 su_compat 是否应答：依次尝试
  /system/bin/su、/system/xbin/su、/sbin/su、/debug_ramdisk/su、/data/adb/ksu/bin/su。
- 不再执行 `ksud install`，避免破坏已加载的模块。
- 追加 `ksud feature` 输出，便于确认 su_compat / shell_su_adb_only 等开关状态。
- 已核对 SukiSU Nova v3.0.0-r1 与 SukiSU Ultra v4.3.0-r2：两者 ksud 均为随机命名
  lib*.so，均自带 android12-5.10 到 android17-6.18 的 LKM，均支持
  `late-load --kmi --allow-shell --package-name`。

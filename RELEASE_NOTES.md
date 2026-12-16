# 1.33-multi

- 修复 CVE-2026-99491 链参数拼接错误：`CVE99491_SHELL_CMD` 之前被多转义了一层，
  导致 late-load.sh 路径带上引号，报 `No such file or directory`。
- Timer 链在 late-load 成功后补上 `ksud install`，用于生成 su 等 userspace 组件。
- su 检测会依次尝试 /system/bin/su、/debug_ramdisk/su、/data/adb/ksu/bin/su、/data/adb/ksud。
- 事件 id 配对增加合理性校验，避免在 6.1 上用错误的 id 继续校准。

# 2.46-multi

- 新增 OnePlus Ace 5（PKG110，6.1.157-gdc612721d560）的 CVE-2026-99491 profile 与 CVE-2026-98260 Timer profile。
- 新增 realme GT5 150W（5.15.197-gbee5b6ef6244）的 CVE-2026-99491 profile 与 CVE-2026-98260 Timer profile。
- 现有 OnePlus Ace 3 Pro / Ace 3V（gfa18a61ca1b1）同步保留 99491 与 98260 支持。
- Timer 引擎重新编译，加入 PKG110 与 realme GT5 150W 的新内核 profile。

# 2.45-multi

- 新增实验性 CVE-2026-43499 GhostLock 4.9 引擎，支持 OPPO Reno PCAM00 `4.9.227-perf+` 的 4.9 profile。
- 合入 GhostLock 4.9 原生引擎 `libghostlock49.so` 与 `profile_pcam00_4.9.227.priv1`。
- 该选项标记为“实验”，尚未完成真机验证；请仅在已备份且可恢复的设备上测试。
- 运行日志导出增加 GhostLock 4.9 日志文件。

# 2.44-multi

- 运行日志区域按钮改为“导出日志”。
- 删除“复制”按钮及 copyDiagnostics 方法，更新相关提示文案。

# 2.28-multi

- 修复模块已加载但管理器拉不起来、su 不生成的问题：
  - AndroidManifest 增加 <queries>，声明 KernelSU/KernelSU Next/BakaSU/
    SukiSU Ultra/YukiSU/SukiSU Nova/FinaSU 管理器包名，使
    getLaunchIntentForPackage 在 Android 11+ 能返回启动入口。
  - Java 侧 getLaunchIntentForPackage 返回 null 时，新增 Shizuku shell 兜底：
    通过 cmd package resolve-activity 解析 launch component，再 am start；
    若解析失败则用 monkey -p <pkg> 启动管理器。

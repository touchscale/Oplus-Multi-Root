# 1.68-multi

- 新增“无线调试”入口：在 App 内完成 Android 无线调试配对并连接 ADB shell。
- 连接成功后作为 Shizuku 之外的 Shell 通道使用，无需 Shizuku 授权即可执行后续流程。
- 支持手动填写配对端口、配对码、连接端口；配对与仅连接两个按钮。
- 加入 libadb.so 提供 SPAKE2 配对，ADB 密钥与证书本地生成。

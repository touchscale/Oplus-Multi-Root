# 1.38-multi

- 回滚 Timer 链里的 `ksud install` 步骤。实机反馈显示该步骤会破坏原本成功的 late-load，
  导致从 KSU_LOADED 退化为加载失败。
- 现在只执行已验证的 late-load，并在加载成功后报告 su 是否存在，不再改动其他状态。
- 保留 tracefs 双路径探测（/sys/kernel/tracing 与 /sys/kernel/debug/tracing）。

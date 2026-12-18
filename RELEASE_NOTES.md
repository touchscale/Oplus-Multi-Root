# 2.05-multi

- 修复 CVE-2026-99491 uhidroot 在 swap cred 后的内核重启窗口：
  原流程写完 task->cred 后会 sleep 1ms、再 getuid/printf/PLOG，然后才修复
  real_cred 高 16 位；这段时间 real_cred 是非法的 0x0016xxxx 指针。
  现改为 swap 写入后立即注入 EV_ABS 修复 real_cred，中间不再 sleep、
  不再调用 getuid/日志，去掉约 2ms+ 的危险窗口。
- Ace 6 (6.6.118 ge10635625ae9) 等 99491 机型共用此修复。
- 2.04 的 Find X8 17.0.2.300 profile 和其他机型的 Timer/Shark 配置不变。

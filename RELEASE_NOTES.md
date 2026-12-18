# 2.11-multi

- 修复 K13 Turbo 上 Timer 已到 uid=0 但 late-load 停在
  "[ksu] ksud missing for me.weishu.kernelsu" 的问题：
  随 APK 附带 KernelSU 3.3.2 的 ksud（含 android15-6.6 模块），
  Timer 启动前自动复制到 /data/local/tmp/ksud，管理器 APK 没有
  libksud 时脚本会使用它完成 late-load。
- 2.09 的 Timer spray 时序修复在 2.10 日志中已验证：K13 Turbo
  stage fake_cred/selinux/fake_uid 全部命中，child woke uid=0。

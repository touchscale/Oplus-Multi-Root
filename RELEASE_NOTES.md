# 2.18-multi

- 99491 KASLR leak 失败修复（Ace6 200 / gb1422）：
  - 每个 anchor 的 MSC_SERIAL 等待 500ms→1000ms，新增 20ms 稳定等待与重试日志。
  - leak_word 尝试 4→6 次，KASLR low/high 外层尝试 5→8 次。
- Timer selinux 阶段 spray miss 修复：
  - 保留 10000 次、50us 的快速 burst 不变；
  - 快速 burst 后增加 8000 次、1.5ms 的尾部慢速 spray，覆盖约
    12 秒的迟到释放窗口，避免 15 秒观察期内线程早已停止。

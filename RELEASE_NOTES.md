# 2.25-multi

- 修复 vivo Y500 Timer 的 child report missing：
  - wait-child 被唤醒后先写回 4 字节 CHILD_WOKE 标记并输出
    "[child] wake signal received"；父进程先验证标记，再读取 child_report，
    轮询超时从 10s 增加到 30s。
  - child 的 read(3) 对 EINTR 重试，避免被信号打断时直接退出。
  - 这样可以区分“从未被唤醒/读 go 失败”与“被唤醒后 getuid/report 失败”。
- App 的 Timer 轮询遇到 child report missing、parking without reap、
  cred leak failed、stage ... failed 时提前结束，不再空等 360 秒。

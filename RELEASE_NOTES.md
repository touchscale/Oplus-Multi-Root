# 2.27-multi

- 修复 vivo Y500 等设备 Timer 的 child report missing：
  - 不再依赖 wait-child 的 go/status 管道完成唤醒和回报；
  - child 启动后轮询 /data/local/tmp/.timer_wake_<ppid> 文件，
    父进程在所有 plant 完成后创建该文件作为唤醒；
  - child 把 struct child_report 写入
    /data/local/tmp/.timer_report_<ppid>，父进程直接读取该文件；
  - 管道只保留最初的 CHILD_HELLO 握手，避免 exec/fd 复用/EOF 引起
    wake marker missing 或 child report missing；
  - 唤醒文件最长等 30 分钟，父进程退出后 child 检测到 ppid=1 也会退出。

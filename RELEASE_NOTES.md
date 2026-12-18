# 2.10-multi

- 修复 99491 在实际运行前就被 Shizuku 取消的问题：
  部署和工具执行合并为一个后台命令启动，Shizuku 调用立即返回
  UHIDROOT_STARTED，再轮询 /data/local/tmp/cve99491_run.log，
  不再同步等待整个部署/执行过程，避免 Command cancelled by user。
- 说明：2.09 日志里显示的 Timer uid=2000 是 2.08 上一次运行留下的旧日志；
  2.09 实际只跑了 99491 且停在部署被取消，2.09 的 Timer 时序修复尚未被测试。

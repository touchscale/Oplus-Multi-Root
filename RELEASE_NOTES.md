# 1.37-multi

- Timer 引擎启动时自动探测 tracefs 挂载点：`/sys/kernel/tracing` 不存在时改用
  `/sys/kernel/debug/tracing`。
- 6.1.157 上原来所有 trace 写入都落在不存在的路径，trace 缓冲为空，
  导致 `records=8192 pairs=0`、`page event ids not found`。
- 日志首行会打印实际使用的 tracefs 路径，方便确认。

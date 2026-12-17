# 1.66-multi

- 99491 WACOM 链（g5fd）与 Shark 链的输出改为同时写入 /data/local/tmp 日志：
  cve99491/exp.log 与 shark_last.log，导出时一并收集。
- 修复一加 15 17.0.1.201（g5fd）这类失败后设备重启导致日志丢失、无法定位的问题。

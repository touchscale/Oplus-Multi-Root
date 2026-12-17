# 1.74-multi

- 配对成功后丢弃配对前的连接端口并重新用 mDNS 发现 `_adb-tls-connect._tcp`，
  因为无线调试在配对后通常会重启连接服务、端口变化。
- 连接失败时同样清空端口、重新发现再试，避免一直用旧端口。
- wadb.log 记录 connect start/result 与异常。

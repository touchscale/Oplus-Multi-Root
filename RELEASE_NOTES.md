# 1.71-multi

- 无线调试配对地址固定使用 127.0.0.1，避免 mDNS 解析出的 IPv6 链路本地地址带 scope 导致连接失败。
- Android 16+ 请求 ACCESS_LOCAL_NETWORK 运行时权限，权限结果返回后再启动配对通知与 mDNS 发现。
- mDNS 事件写入 files/wadb.log，导出日志时一并附带，方便排查“等待配对端口”。

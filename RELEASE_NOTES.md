# 2.39-multi

- 确认 A6x 99491 使用无缓冲 real_cred 引擎 libk99491real.so。
- App 日志导出列表加入 /data/local/tmp/cve99491/exp2.log。
- real_cred 的 plog 直接 write + fsync 到 exp2.log；导出时该文件内容
  会作为导出 txt 内的一个分段，而不是单独复制成另一个文件。

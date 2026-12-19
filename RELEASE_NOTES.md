# 2.38-multi

- 99491 real_cred 引擎改为显式无缓冲：
  - 新增 libk99491real.so（由 real_cred 源码重新编译，main 开头即
    setvbuf(stdout/stderr, NULL, _IONBF, 0)）；
  - A6x 99491 选项改用该引擎，避免 panic/reboot 前 printf 缓冲丢失；
  - real_cred 的 PLOG 原本就是直接 write + fsync 到 exp2.log。
- App 日志导出新增 /data/local/tmp/cve99491/exp2.log，便于查看重启前
  real_cred 的详细阶段。

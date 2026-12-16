# 1.30-multi

- 回滚 g242（OnePlus 15/15T、GT8 Pro 106）的 Timer `selinux_blob_off` 到上游实测值 0x8。
  上一版按 BTF 改成 0x0 是误判：BTF 的 osid/sid 是 task_security_struct 内部偏移，
  不是 cred->security 指向的 LSM blob 基址。
- 保留 1.29 的多偏移 trace 探测（先试 8，不影响 6.6/6.12/6.18）。
- 保留 BakaSU 命名与定时器链路的管理器包名修正。

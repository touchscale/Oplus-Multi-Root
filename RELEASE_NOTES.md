# 1.87-multi

- 修复 6.1 内核 99491 uhidroot 在 "fake cred" 之后重启的问题：
  6.1 的 selinux_state.initialized 在 byte 2，旧代码写入固定常量 0x01010000 只清掉了 byte1，导致 cred swap 窗口内 SELinux 钩子仍然激活并解引用损坏的 real_cred。
- 现在 permissive 写入按 profile 的 selinux_enforcing_off / selinux_initialized_off 动态构造，并保留读到的 policycap 字。

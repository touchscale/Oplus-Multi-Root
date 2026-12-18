# 2.23-multi

- 99491 交接修复：
  - 最后不再用 execl 替换自身，而是 fork 出的子进程执行
    CVE99491_SHELL_CMD，父进程 waitpid 并把命令/退出码写入 tool.log，
    可看到 shell 是否真正启动以及 exec 失败 errno。
- Timer plant 修复：
  - plant1 burst hit=0 时不再直接终止阶段，而是保留旧 zombie（不 reap）
    并标记 retry，由 stage_write 用新子进程重新尝试，最多 6 次。
  - 旧 zombie 的 stale timerqueue 节点永不再触碰，避免 panic。

# 2.13-multi

- 尝试修复 99491 的 Shizuku "Command cancelled by user"：
  不再用一条长命令做完整部署，而是把 mkdir/cp/chmod 拆成多个短
  Shizuku 命令（短命令失败重试 3 次），并在外部目录生成 run.sh；
  最后只用一条短命令 setsid 启动工具并写到 /data/local/tmp/cve99491_run.log。
- 若短命令仍被取消，会明确报出是哪一步；如 cp 被拒绝则说明
  Shizuku shell 无法读取 App 外部目录。

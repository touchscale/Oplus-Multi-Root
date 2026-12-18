# 2.09-multi

- 修复 2.08 在 K13 Turbo 6.6.89 上 Timer fake cred 写入未生效：
  1.99 把 spray 改成了更慢的 20000/80us，导致 stale timerqueue 的写入窗口
  错过（本次 stage 命中时间从 1.98 的 5ms 级别变成 35ms 级别）。
  现已恢复 1.98 验证过的 SPRAY_POST=10000、50us。
- run_plant 的 exec 目标改为 noop 参数，exec 后不再启动第二个 exploit
  实例，避免干扰 trace 和时序。
- 99491 资产部署遇到 Command cancelled by user 时自动重试 3 次；
  仍失败会明确提示而不是继续 cd 到不存在的目录。

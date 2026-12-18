# 2.08-multi

- 修复 Find X8 99491 第一次 pad report 重启：
  - oracle 的 2k 分配判定现在要求分配 pid 必须是当前工具进程，
    不再把后台对象的 kmalloc-2k 当成自己的 skb。
  - 命中深度超过 1024 的弱命中直接拒绝并中止，不再用 8192 极限
    深度命中去触发 pad report。
- 修复 Find X8 Timer fake_uid 阶段卡死：
  - 选中 timer 所在 8KB slab 归属不足（如 15/32）时，
    该 slab 不会随 exec 释放，现在检测到后立即回收子进程并重试，
    不再 spray 15 秒超时。

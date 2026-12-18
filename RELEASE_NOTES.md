# 2.06-multi

- 提高 CVE-2026-99491 bootstrap oracle capture 成功率（Ace 3 Pro 6.1.157 等）：
  - oracle 生命周期内把过小的 ftrace per-CPU 缓冲申请到 8MB（不支持则 4MB），
    退出时恢复原值，减少三个 input_dev 分配记录被覆盖导致失败。
  - 每次 trace 读取缓冲上限从 4MB 提高到 16MB。
  - capture 重试次数从 4 次增加到 8 次。
  - 保留 oracle 必须命中的保护，失败时仍不会 blind reclaim。

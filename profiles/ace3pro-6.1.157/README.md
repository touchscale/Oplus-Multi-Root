# OnePlus Ace 3 Pro 17.0.1.200 — 6.1.157 gfa18a61ca1b1

- boot image: `一加_Ace_3_Pro_17.0.1.200_boot.img` (192 MB)
- exact release: `6.1.157-android14-11-o-gfa18a61ca1b1`
- boot SHA-256: see `boot.sha256`
- KMI: android14-6.1, cred_compact = 1

## 现状

- **98260 Timer**：新增 profile，可直接使用。
  - `timer_site = 0xffffffc00844bc68`
  - `copy_process_low21 = 0x1ec72c`
  - `cred_req = 0xb0`, `off_task_cred = 0x838`
- **99491**：暂无 runner。uhidroot 的标定模板只覆盖 6.6 / 6.12 / 6.18，
  6.1 缺少独立模板与 KCFI typeid 实测值，无法离线标定。
- **Shark**：现有 `libk61157.so` / `libkace5.so` 的 release 表里没有
  `gfa18a61ca1b1`，runner 会按 `kernel does not match profile` 拒绝。

内核里存在 `uhid_device_add_worker` 与 wacom 字符串，说明 99491 的驱动前提是有的，
后续如果要补 99491，需要 6.1 家族的标定模板（BTF offset 已可从本镜像推导，
缺的是 KCFI typeid 与 uhid 布局常量）。

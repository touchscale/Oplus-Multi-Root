# 2.34-multi

- 修复 OPPO A6x 5G 99491 的 invalid spray geometry：
  profile 改用 real_cred 布局常量（spray_len=1664、c_off_d=800、
  c_off_fake=3000），并删除 uhidroot 专用的 uhid_rd_data_off 键。
- 修复 OPPO A6x 5G Timer 的 base calibration failed：
  当 tracefs 格式不可读、fallback 事件 ID 不可靠时：
  - find_base / plant_base 在按事件 ID 找不到 pfn 时，
    自动进行不依赖事件 ID 的 pfn 扫描；
  - scan_page_alloc_ours 不再依赖事件 ID，直接按 victim pfn +
    spray 线程 tid 判定命中；
  - scan_page_free 不再依赖事件 ID，按 pfn + order 记录 free_seen。

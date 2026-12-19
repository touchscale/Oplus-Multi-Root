# 2.35-multi

- 修复 OPPO A6x 5G Timer 仍报 base calibration failed：
  - scan_timer_allocs 不再要求 bytes_req/bytes_alloc 必须等于 0x180，
    只按 pid + do_timer_create 调用点低 21 位 + 内核指针识别 timer；
  - calibrate_base / plant_base 的 pfn 扫描完全去掉事件 ID 过滤，
    只要求 pfn/order==1/pid 匹配，避免 fallback 事件 ID 320 错误时
    找不到 page_alloc pfn。

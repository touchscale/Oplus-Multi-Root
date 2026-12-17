# 1.82-multi

- 针对实际设备内核 6.12.69-g5fd39602326e-ab16372235（PLG110 17.0.2.301）新增：
  - CVE-2026-99491 uhidroot 标定 profile（由官方 g5fd kernel.img 生成，ok=true problems=[]）
  - CVE-2026-98260 Timer profile（timer_site 0xffffffc08035783c、copy_process 0xf4320）
  - 保留原有 Shark 与旧 WACOM 选项。

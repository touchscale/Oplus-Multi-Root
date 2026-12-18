# 2.02-multi

- 新增一加 13T 16.0.3.501 适配：
  内核 6.6.89-android15-8-gf4dc45704e54-abogki446052083-4k。
- 新增 CVE-2026-99491 uhidroot 标定 profile（ok=true problems=[]）。
- 新增 Timer profile（timer_site 0xffffffc0801a20c8、copy_process 0xaa5e0）。
- 该构建仅提供 99491 与 Timer 两条链，无 Shark。
- 2.01 中恢复的 1.79 libk66118.so 保持不变。

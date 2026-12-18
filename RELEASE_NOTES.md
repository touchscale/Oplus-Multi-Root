# 2.24-multi

- 新增一加 Ace6 至尊版 16.0.10.500 支持：
  内核 6.12.58-android16-6-g7704a1ae279b-ab15213644-4k。
- 原有 Shark 6.12.58 链继续使用 libk61258.so，并补充该机型文案。
- 新增 Timer profile（timer_site 0xffffffc080517ee8、copy_process 0x1ab018）。
- 新增 CVE-2026-99491 uhidroot 选项，使用内置 g7704a1ae279b profile
  （verified=0）。

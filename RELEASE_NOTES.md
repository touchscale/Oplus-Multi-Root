# 2.26-multi

- 适配一加平板2 Pro 16.0.10.600：
  内核 6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k。
- 该内核与 OPPO PKB110 17.0.1.200 共用：
  - Shark 使用 libk66118.so；
  - 新增 Timer profile（timer_site 0xffffffc080195d48、copy_process 0xab93c）；
  - 新增 99491 uhidroot 选项，使用内置 gc4127a25dcf3 profile。

# 1.78-multi

- 新增 realme GT8 Pro 16.0.10.501 适配：内核 6.12.23-android16-5-gb2a876903b49-ab14541642-4k。
- Timer profile 由 boot.img 推导；该内核在 dup_task_struct 中分配 task_struct，copy_process_low21=0xcfd98。
- 新增 99491 标定 profile（ok=true problems=[]），提供 CVE-2026-99491 与 Timer 两条链。

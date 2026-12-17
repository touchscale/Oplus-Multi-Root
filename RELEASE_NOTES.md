# 1.59-multi

- 新增 realme GT5 Pro 17.0.0.120（6.1.157-android14-11-o-gdb34703cc893）的 Timer profile。
- 该构建目前只有 CVE-2026-98260 Timer 链；99491 暂无 6.1 runner。
- Timer 偏移由 boot.img 实测推导：timer_site 0xffffffc00844bc08、copy_process 0x1e7400。

# 1.65-multi

- 新增一加 13 16.0.10.501 适配：内核 6.6.118-android15-8-g93e223c276e7-abogki500782043-4k。
- Timer profile：timer_site 0xffffffc0801a49b0、copy_process 0xb858 等，由 boot.img 实测推导。
- 99491 profile 由 boot.img 标定生成（ok=true problems=[]）。
- 该构建目前提供 CVE-2026-99491 与 CVE-2026-98260 Timer 两条链。

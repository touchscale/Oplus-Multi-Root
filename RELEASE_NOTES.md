# 2.20-multi

- 新增 vivo Y500 适配：
  内核 6.1.145-android14-11-g02f12e7bde97。
- 新增 Timer profile（timer_site 0xffffffc0081a0d44、copy_process 0xad8d4）。
- 该构建当前仅提供 Timer 选项；99491 标定工具不支持 6.1 旧版 kallsyms 布局，
  暂无对应 profile。

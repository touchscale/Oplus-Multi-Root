# 1.29-multi

- Timer 引擎支持不同的 trace 记录字段偏移。
- 6.1.157 等内核的 mm_page_alloc 字段顺序与 6.6 不同，原固定偏移会报
  `page event ids not found`；现在会依次尝试 8/12/16/4/20/24，命中即用。
- 6.6 / 6.12 / 6.18 仍优先使用原来的 8，行为不变。
- 日志会打印实际命中的 `type_off`，便于判断该内核使用哪种布局。
- 管理器列表中的 ReSukiSU 校准为 BakaSU。

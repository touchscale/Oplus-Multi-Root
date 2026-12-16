# 1.31-multi

- Timer 引擎改为优先从 tracefs 的 `format` 文件读取 mm_page_alloc / mm_page_free 的事件 id，
  这是权威来源，不再依赖记录字段布局。
- 6.1.157 上原来的滑动窗口解析把 free id 读成了无意义的值，导致 base 校准失败；
  现在会直接用 tracefs 给出的 id。
- format 不可读时保留原有扫描，并继续按 8/12/16/4/20/24 尝试，6.6/6.12/6.18 仍优先用 8。

# 1.41-multi

- Timer 的事件 id 改为按 ring buffer 记录结构解析：从每条记录的头部取长度、
  从 trace_entry 取 type 与 pid，再只在该记录 payload 内找 pfn。
- 这修复了固定偏移扫描把 mm_page_free 的 id 读成 1885300067 这类垃圾值的问题，
  旧逻辑在 6.1.157 和 6.6.118-ge106 上都出现过。
- 记录解析失败时才回退到原来的偏移扫描（8/12/16/4/20/24），6.6/6.12/6.18 不受影响。
- 更新检查源的顺序按实测调整：raw / ghfast / ghproxy 经常超时，改为先请求
  gh.dpik.top 与 gh-proxy.com。

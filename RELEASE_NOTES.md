# 1.49-multi

- Timer 的 trace 事件解析改为按 ring buffer 页遍历：
  每页 +8 是 commit，记录从 +16 开始，读完 commit 长度后进入下一页。
- 之前把整段缓冲当平铺事件流，会从页头中间开始解析，6.1 上一直 pairs=0、
  records=8192、page event ids not found。
- 保留平铺记录扫描与偏移扫描作为回退。
- 6.6 上已验证的 99491 逻辑不变。

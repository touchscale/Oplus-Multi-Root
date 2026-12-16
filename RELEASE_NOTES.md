# 1.47-multi

- 回滚 Ace 6 的 `spray_len` 回 1584：实测 1632 会让 skb 全部落入 kmalloc-4k
  （own2k=0 own4k=67），根本进不了 input_dev 所在的 2k 缓存。
- 99491 oracle 只把本进程的分配记录当作命中依据，避免把 kworker 的 kfree
  记录误读成 alloc（之前 class=7346492957958099541 这类垃圾值即来自此）。
- 保留 slide 校验。

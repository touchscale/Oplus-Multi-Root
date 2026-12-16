# 1.44-multi

- 一加 Ace 6 / 13T / Reno17 所用的 ge106 profile，`spray_len` 由模板继承的 1584
  改为该内核实测的 `input_dev_size` 1632，使 skb 喷射的对象大小与目标结构对齐。
- 其它机型 profile 保持不变。
- 同时包含 ring buffer 控制记录修正（padding / time_extend / time_stamp 不再中断遍历）。

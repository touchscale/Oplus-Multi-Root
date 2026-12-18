# 2.01-multi

- 修复 2.00 的 6.6.118 Shark 回归（OPPO PKB110 等）：
  1.99 为了 reliability 调整重新编译了 libk66118.so，新二进制导致 gc4127 等
  构建不成功；现已恢复为 1.79 随附的已验证 libk66118.so。
- 同时撤回 1.99 对 gb1422 profile 的 reliability 标志修改，保持源码与二进制一致。
- 1.99 的 Timer 调整（trace buffer/spray）与 2.00 的 5.15 Timer profile 保留。

# 1.52-multi

- 6.6.118 原生 Shark 链的源码 profile 表加入 ge10635625ae9 条目
  （一加 13T / Ace 6 / Reno17，17.0.2.300）。
- 用该源码重新编译 libk66118_13t.so，包含 ge106 以及原有 b1422 等条目。
- 之前该 runner 在 Ace 6 上报 `FAIL=probe REASON=kernel mismatch`，
  即匹配表里没有这台设备的内核构建。

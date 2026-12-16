# 1.46-multi

- 99491 tool 在 oracle 之前加入 KASLR slide 校验：
  2MB 对齐、worker 落在内核镜像地址区间、低 21 位与 profile 符号一致。
- 校验不通过会直接中止，不再带着错误地址进入 oracle 甚至写入内核。
- 校验通过会打印 `slide check: aligned=yes low21=ok range=ok`。

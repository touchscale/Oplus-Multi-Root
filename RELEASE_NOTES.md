# 1.60-multi

- 为 6.1 内核加入 CVE-2026-99491 支持（一加 Ace 3 Pro、真我 GT5 Pro 120）。
- 实测得到 6.1 的 KCFI typeid 与 6.6 相同：handler->events=0xc9803d90、handler->event=0xf756b983。
- 用 boot.img 标定生成两份 6.1 profile，timer/符号/偏移由 BTF 与 kallsyms 推导；
  6.1 上 input_handle 没有 handle_events 字段，沿用 6.6 的路径。
- 标定器源码加入 6.1 家族与 KCFI 表，新增 templates/6.1.json。
- 注意：6.1 的 99491 链还需要真机实测，未验证前有失败风险。

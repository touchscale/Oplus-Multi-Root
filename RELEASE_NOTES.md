# 2.41-multi

- OPPO A6x 5G 99491 选项增加 CVE99491_ORACLE_ONLY=1，仅执行到 oracle hit，
  用于确认重启是否发生在随后的 pad trigger。
- 移除 A6x 的 CVE-2026-98260 Timer 选项（首次 fake_cred plant 会触发 WARN
  并在该内核重启），仅保留 99491。

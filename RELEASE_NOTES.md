# 2.22-multi

- 修复 vivo Y500 (6.1.145 g02f12e7bde97) Timer cred leak failed：
  cred_jar 的 bytes_req/bytes_alloc 与该 profile 原硬匹配不一致时，
  scan_cred_allocs 改为按 prepare_creds 分配点低 21 位 0xe9450 匹配。
  新字段 cred_site_low21 仅对 vivo Y500 设置，其他 profile 保持原逻辑。

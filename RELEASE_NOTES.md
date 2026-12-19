# 2.36-multi

- 修复 OPPO A6x 5G Timer 在 base calibration 成功后 cred leak failed：
  - A6x 6.18 profile 增加 cred_site_low21=0x133190，
    scan_cred_allocs 改为按 prepare_creds 调用点低 21 位识别 cred；
  - scan_task_allocs 不再要求 task_struct cache 的 bytes_req/bytes_alloc
    必须等于 0x1280，改为按 copy_process 调用点低 21 位 + 内核指针识别。

# 2.43-multi

- 新增 OPPO PLS120 17.0.0.100（6.18.21-android17-5-o-g22682f37bda8-4k）
  双链适配：
  - Timer profile（timer_site 0xffffffc080211170、copy_process 0xf4c10）；
  - 99491 real_cred 选项，使用完整 6.18 标定 profile 和无缓冲
    libk99491real.so 引擎，运行时部署 profile_a6x 同名外部 JSON。

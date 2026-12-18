# 2.07-multi

- 新增一加 Ace5 竞速版 17.0.x.101 适配（镜像文件名 17.0.0.101）：
  内核 6.1.157-android14-11-o-ga05da223fb30。
- 新增 CVE-2026-99491 uhidroot profile：由同版本 6.1.157 模板克隆，
  替换本内核 8 个符号地址和 prepare_creds 分配点，BTF 校验结构偏移一致。
- 新增 Timer profile（timer_site 0xffffffc00859ab50、copy_process 0x1cc10c）。
- 该构建提供 99491 与 Timer 两条链，无 Shark。

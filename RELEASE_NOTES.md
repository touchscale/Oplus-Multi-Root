# 2.33-multi

- OPPO A6x 5G 17.0.0.102（6.18.21-android17-5-o-g2e4dc058def9-4k）
  新增 CVE-2026-99491 real_cred 选项：
  - 使用 libk61821r.so --mode=real_cred；
  - 通过完整 6.18 kallsyms + BTF 标定生成
    profile_a6x_g2e4dc_99491.json；
  - App 启动前将 profile 部署到 /data/local/tmp/cve99491/profile.json，
    并设置 CVE99491_PROFILE 环境变量。
- Timer 选项继续保留。

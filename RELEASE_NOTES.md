# 1.27-multi

- 修复 SukiSU Nova v3.0.0+ 找不到 ksud 的问题。
- Nova 把 ksud 改成了随机命名的 lib*.so，现在通过 `--version` 输出识别，
  不再只依赖 libksud.so 文件名。
- CVE-2026-98260 Timer 与 CVE-2026-99491 uhidroot 两条链都支持该查找方式。
- 保留 lib/arm64 与 lib/arm64-v8a 两种目录以及 /data/adb 兜底路径。

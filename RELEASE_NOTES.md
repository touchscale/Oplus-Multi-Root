# 1.26-multi

- 修复 CVE-2026-98260 Timer 链忽略所选管理器的问题。
- Timer 脚本改为把管理器包名直接写入脚本，不再依赖会被丢弃的环境变量。
- ksud 查找支持 lib/arm64 与 lib/arm64-v8a 两种目录，并额外检查 /data/adb/ksud。
- 模块加载检测放宽到 kernelsu / suksiu / ksu 三种模块名。
- 排查日志会打印 ksud missing 对应的包名，便于定位。

# 2.14-multi

- 2.13 在无线 ADB 下 99491/Timer 都没有启动：
  命令用后台 & 启动后立即返回 __WADB_RC__，AdbClient 随即关闭连接，
  后台子进程在 setsid 完成前就被杀掉，所以 /data/local/tmp/timer98260.log
  和 tool.log 都不存在。
- 现在所有后台启动都改为 setsid + stdin=/dev/null，并在返回 marker 前
  sleep 1 秒，让子进程先脱离会话，再关闭通道。
- ksud 复制改为启动 Timer 前的独立短命令：优先复制管理器
  nativeLibraryDir/libksud.so 到 /data/local/tmp/ksud，失败再回退到
  App 随附的 libksud.so，移除 Timer 启动命令里的长 MGR_KSUD 参数。

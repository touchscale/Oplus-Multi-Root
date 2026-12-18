# 2.12-multi

- 管理器的 APK 其实带 libksud.so，但 Timer 子进程的 ksu_stage.sh 在
  最小 envp 下用 pm path 解析 APK 目录，在这台 ColorOS/Android 16
  上拿不到正确 PDIR，于是误报 "[ksu] ksud missing for ..."。
- App 现在直接把 PackageManager 里管理器的 nativeLibraryDir/libksud.so
  通过 MGR_KSUD 环境传入 Timer，脚本优先使用该路径，再回退到
  pm path、App 随附的 /data/local/tmp/ksud 等原有路径。

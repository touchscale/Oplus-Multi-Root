# 2.29-multi

- 移除 App 内置的 libksud.so（约 6.7MB）及 Timer 中对该内置文件的回退引用。
- Timer 仍优先使用当前已安装管理器 APK 自带的 lib/arm64/libksud.so；
  实测反馈系统分区未还原时 kernelsu 会开机预加载，恢复完整包后正常，
  因此不再随 APK 附带 ksud 作为兜底。

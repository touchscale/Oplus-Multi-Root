# Shark 2.6.28 源码分析 / 多机型移植笔记

## 对象

- APK：`Shark_2.6.28.apk`
- package：`com.shark.kty`，versionCode 131，minSdk 33，target/compileSdk 37
- 组成：单 `classes.dex` + 16 个 arm64 原生库，无独立 profile 资产
- 反编译：`jadx` 得到约 4463 个类、6774 个 Java 源文件；应用层主要源码在
  `com/shark/kty`，机型映射在白名单类 `defpackage/tg0.java`

## 多机型是如何实现的

不是“一个 exploit + 多个 JSON”，而是**每个精确内核构建一个原生 runner**：

1. `defpackage/tg0.java` 的静态 map 把完整 `uname -r` 映射到枚举
   `CVE61157` / `CVE61238` / `CVE61258` / `CVE61269` / `CVE61821` /
   `CVE66118` / `CVE66127` / `CVE61223` 等。
2. 枚举再映射到 `nativeLibraryDir` 下对应的可执行文件 `libk<版本>.so`；
   部分变体是单独文件（如 `libk61821r.so`、`libk61821w.so`、
   `libk61258x.so`）。
3. 原生库不是普通共享库，而是**直接可执行的 ELF PIE**。App 通过
   Shizuku/Stellar 的 `newProcess` 以 shell 身份启动它，传入：
   `PYB110_MANAGER`、`PYB110_MANAGER_PKG`、`PYB110_LATE_LOAD`、
   `PYB110_UNLOAD_GUARD`、`PYB110_GATE`、`PYB110_FILES_DIR` 等环境变量。
4. runner 自己包含该内核的静态地址/调用点表，严格比较 `uname -r`。
   不同哈希的构建即使版本号相同也拒绝运行，避免用错偏移。

因此，**新增一个内核构建需要同时有三处改动**：

- Java/Kotlin 的 `PROFILE_BY_RELEASE` 和 `ExploitKind`；
- App 的 runner 选择；
- 原生 runner 里的 profile 表（例如 `exploit/src/K61269_plant.c` 的数组）
  以及重新编译的 `libk*.so`。

只在白名单里加字符串不会得到支持；原生库的 `strings` 中必须也有该
完整 release，或者 runner 通过自身的精确选择逻辑支持它。

## 2.6.28 APK 核验结果

从 APK 提取的 16 个原生库与源码中的 Java 白名单逐项对比：

- 白名单：30 个完整 release；
- 原生库可识别的 release：20 个（另有若干通过短版本或内部选择支持的构建）；
- 没有发现“原生库已支持但 Java 未开放”的隐藏机型；
- 因此只改 2.6.28 的 Java 白名单，不能无来源地增加新内核。

## 开源同源与扩展空间

上游 `Yunnijian/Shark` 已移除源码；其英文分支
`kpgc10kai/Shark-en`（GPL-3.0，commit
`d50650c9dcffe3387d39025fad81d815f5dff43f`）保留了 `v2.5.1` 之后的源码，
并按上游 APK 继续补了更多机型。它的 2.6.2 README/映射包含 44 个内核构建，
比提供的 2.6.28 APK 多了若干欧加构建，例如：

- OnePlus 12（CPH2573 / PJD110）6.1.157 系列；
- OnePlus Ace5（PKG110）、OnePlus 13R（CPH2691）6.1.157；
- OPPO Find X9 Ultra（CPH2841）6.12.69 `gb1d12d482d76`（CVE-99491 链）；
- OnePlus 16（PYB110）6.18.21 系列（含 99491 real-cred 变体）。

Shark-en 的这些机型由独立 runner 承载：`libk61157.so`、`libkace5.so`、
`libcph2841.so`、`libk61821r.so` 等。直接把 release 字符串映射到旧 runner
不会生效，必须带对应 runner。

## 本次适配产物

利用 Shark-en 2.6.2 的原生 runner，重新做了一个**最小 Java/Shizuku 前端**：

- `apk-multi/`：我们的源码；
- `dist/Oplus-Multi-Root.apk`：成品；
- `apk-multi/jniLibs/arm64-v8a/`：来自 Shark-en 2.6.2 的 9 个 runner；
- 支持 16 个欧加内核构建（见 APK 内 `MainActivity.MAP`），覆盖：
  OnePlus 12/13/13R/15/15T/16、Ace5/6/6T/6 Ultra/7/Ace7 Pro、OPPO Find
  N5/X8 Ultra/X9/X9 Pro/X9 Ultra/X9s Pro/X10/X10 Pro Max、Find X9 JP、
  Pad2 Pro/Pad3 Pro/Pad5 Pro/Pad Mini/Pad4 Pro、K13 Turbo Pro/K15 Pro+、
  Reno15、Realme GT8/GT8 Pro/15 Pro/Neo8 等 README 所列构建。

这是一个“runner 复用 + 精确 uname 映射”的适配：runner 的验证记录来自
Shark-en，前端没有在每一台目标机上重新做 3/3 冷启动验证。目标机若不在
16 个 release 内，仍会明确显示未匹配，不会套用其他内核偏移。

## 真正新增一个内核构建的步骤

1. 取目标机当前固件的 boot/vendor_boot.img，提取未压缩 Image（6.12 常见
   LZ4 legacy 帧）；记录精确 `uname -r`。
2. 用 `Shark-en/ports/coloros-61269/recover.py` 或等价工具恢复 kallsyms，
   再从 BTF 取结构偏移；确定 `do_timer_create` / `copy_process`（或
   `dup_task_struct`）中的分配调用点 low21。
3. 在对应的 `exploit/src/K6xxxx_plant.c` 的 profile 数组新增一项，填入
   `selinux_state`、`panic_on_warn`、`root_user`、`init_user_ns`、
   `init_ucounts`、`init_groups` 以及 timer/task low21。
4. 用 Shark-en 的 `exploit/build-all.sh`（Rust + NDK）编译 `libk*.so`。
5. 在 App 的 `PROFILE_BY_RELEASE`、`ExploitKind` 和 runner 选择中加入映射，
   把新库放入 `jniLibs/arm64-v8a/`。
6. 先跑 `--probe`/只读检查，再做 3 次独立冷启动验证；记录 `RESULT=SUCCESS`、
   `uid=0(root)`、`u:r:ksu:s0` 和 Enforcing 恢复。

最关键的一条：**相似模型名不能作为共享 profile 的依据**；同版本号不同
build hash 也用各自 boot image 的 BTF/符号重新核验。

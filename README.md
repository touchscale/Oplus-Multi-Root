# Oplus CVE-2026-99491 → KernelSU 3.3.2 适配框架

面向 **OPPO / 一加 / 真我（欧加，常被写作“欧真加”）** 的本地提权研究项目。
当前包含两部分：

1. 通用档案工具链：把 [woshigenm/CVE-2026-99491](https://github.com/woshigenm/CVE-2026-99491)
   的 5.15 利用链改成“每机型/每内核一个档案”，并对接 KernelSU v3.3.2。
2. 已从网上找到并合入的实测档案：**realme GT8 Pro (RMX5200)**，
   Android 17，内核 `6.12.69-android16-6-g5fd39602326e-ab16372235-4k`，
   配 Shizuku 的一键 root APK。

> 结论先说：**没有一个二进制能直接通刷欧加全部机型**。这条链依赖 wacom HID
> 驱动、可写的 `/dev/uhid`、shell 可用的 tracefs kmem trigger，以及精确到
> `uname -r` 的内核符号/结构偏移。本项目把“全机型”实现为：自动采集 → 从
> 各机型固件提取 vmlinux → 生成档案 → 一机一档构建 → 运行时严格门禁。
> 没有对应档案的机型会在预检阶段停住，不会带错偏移硬跑。

## 它实际做什么

利用链（5.15 上游版与 6.12.69 RMX5200 移植版都已验证）：

1. CVE-2026-98499：wacom HID 越界读泄漏 KASLR slide。
2. CVE-2026-99491：wacom sibling `touch_input` UAF，用 UAF 写原语改 live cred。
3. 通过 AVC 缓存决策打开短暂 permissive 窗口，加载 KernelSU LKM。
4. 运行 KernelSU v3.3.2 的 `ksud install`、`GRANT_ROOT`，恢复 Enforcing，
   `su -c id` 得到 `uid=0` / `u:r:ksu:s0`。

这是 **临时 root**：不改分区、不写 boot.img，重启后需要重新运行。它的价值是给
KernelSU 3.3.2 做无 boot 镜像的临时验证；不是持久化刷机包。

参考实现和 CVE 细节：
- 5.15 上游：<https://github.com/woshigenm/CVE-2026-99491>
- RMX5200 6.12.69 实测移植：<https://github.com/miaocuijiaoo/CVE-2026-99491-Root>

RMX5200 版通过 **Shizuku** 以 `shell` 身份运行利用二进制，成功后加载
KernelSU v3.3.2 LKM。APK 已合入该实测档案。

## 目录

| 路径 | 作用 |
|---|---|
| `src/exp.c` | 利用主体，已改成读取机型档案宏并加 profile/env 预检 |
| `src/ksu_boot.c` | 适配 KSU 3.3.2：独立 `lkm-*.ko`、独立 `ksud`、GET_INFO 校验 |
| `src/ko_patch.c` | 按 boot slide 给 LKM 重定位 |
| `tools/mkprofile.py` | 从 `vmlinux` + KSU LKM 自动生成档案（ELF/BTF/反汇编） |
| `tools/gen_header.py` | `profile.json` → `device_profile.h` |
| `tools/add_profile.sh` | 一键建档 |
| `tools/extract_vmlinux.sh` | boot/vendor_boot 镜像 → vmlinux |
| `tools/device_probe.sh` | 设备只读预检采集 |
| `tools/run_device.sh` | adb 推送、预检、运行、验证 |
| `profiles/reference-redmi-k70-5.15.178.json` | 参考基线（不是欧加机型） |
| `profiles/oplus-template-5.15.json` | 欧加档案模板 |
| `profiles/rmx5200-6.12.69/` | 网上实测的 realme GT8 Pro 6.12.69 档案、符号表、exp 与源码 |
| `apk/` | Shizuku 一键 root APK 工程（新包名 `com.littlecodesauce.cve99491`） |
| `dist/CVE-99491-Root-RMX5200.apk` | 已编译、已签名的最终 APK |

## 适配 KSU v3.3.2 的具体改动

- v3.3.2 的发布资产改为
  `lkm-aarch64-<kmi>_kernelsu.ko` + `ksud-aarch64-linux-android`；
  旧的 `ksud debug extract-binary` 提取流程不再使用。
- 引导阶段固定读取推送进来的独立 LKM 与 ksud，并校验内核侧版本/UAPI。
- `allow_shell=1`、`GRANT_ROOT` ioctl、`ksud install` 保持 v3.3.2 可用。
- 运行时 `su -c id` 与 `ksud debug version` 做最终确认。

KMI 对照（v3.3.2 发布资产自带的 KMI）：

| 发布资产 KMI | 支持 |
|---|---|
| `android12-5.10` | 有官方 LKM |
| `android13-5.10` / `android13-5.15` | 有官方 LKM |
| `android14-5.15` / `android14-6.1` | 有官方 LKM |
| `android15-6.6` | 有官方 LKM |
| `android16-6.12` | 有官方 LKM |
| `android17-6.18` | 有官方 LKM |

设备的 `uname -r` 形如 `6.12.69-android16-6-g...`，对应 KMI `android16-6.12`。
如果某欧加机型落在 v3.3.2 资产表之外的 KMI（例如 `android15-6.1`），需要自己
用相同 KMI 的内核源码构建 v3.3.2 LKM；本项目不伪造不存在的模块。

## 快速流程

### 0. 依赖

- Android NDK r29（`/opt/android-ndk-r29`，或 `make NDK=...`）
- `adb`
- 提取固件用 `magiskboot` 或 `unpack_bootimg`
- Python 3（标准库即可）
- 反汇编调用点用 `llvm-objdump`（NDK 自带）

### 1. 采集设备与兼容性

```bash
adb push tools/device_probe.sh /data/local/tmp/
adb shell sh /data/local/tmp/device_probe.sh
```

重点看：

- `uhid_write=yes`
- `driver_dir` / `module_dir` 有 wacom
- tracefs 的 `rss_stat/trigger` 可写、`tracing_on` 可写
- `panic_on_warn=0`
- 页面大小（当前链按 4 KiB 验证）

任一项不满足，这个机型就不在这条链的适用范围内；工具会给出对应原因。

### 2. 从本机型固件得到 vmlinux

```bash
tools/extract_vmlinux.sh boot.img vmlinux
# 或工具链里的 unpack_bootimg 手工解包
```

必须使用**这台设备当前运行的固件**（最好与 `uname -r` 构建号完全一致）的
vmlinux；不能拿同版本号但不同构建号的镜像套符号。

### 3. 下载 KernelSU v3.3.2 资产

```bash
tools/fetch_ksu.sh android13-5.15 ./ksu-v3.3.2
# 需要管理器 APK 时加 --manager
```

也可以从 <https://github.com/tiann/KernelSU/releases/tag/v3.3.2> 手工下载：

- 与 KMI 匹配的 `lkm-aarch64-<kmi>_kernelsu.ko`
- `ksud-aarch64-linux-android`

### 4. 建档

```bash
tools/add_profile.sh \
  --vmlinux vmlinux \
  --ko lkm-aarch64-android13-5.15_kernelsu.ko \
  --release "$(adb shell uname -r | tr -d '\r')" \
  --device "$(adb shell getprop ro.product.device | tr -d '\r')" \
  --kmi android13-5.15 \
  --id oplus-<device>-<kernel> \
  --pick-first
```

`--pick-first` 只用于函数里有多个分配调用点的初筛；它会打印候选地址，最终必须以
设备实测为准。更稳妥的是看 `mkprofile.py` 报出的候选，用 `--cred-site` /
`--avc-site` 手工指定。

建档会生成：

- `profiles/<id>.json`
- `profiles/<id>.json.syms`（KSU v3.3.2 LKM 需要的全部导入符号）
- `profiles/<id>.hppreview.h`

如果 `mkprofile.py` 报缺符号，说明 LKM 与 vmlinux 不匹配，或该 KMI 的 vmlinux
缺少模块依赖的导出符号；不要用 `--allow-missing` 直接上机。

### 5. 构建

```bash
make PROFILE=oplus-<device>-<kernel>
# 产物：dist/exp-oplus-<device>-<kernel>
```

### 6. 运行

```bash
tools/run_device.sh oplus-<device>-<kernel> \
  --lkm lkm-aarch64-<kmi>_kernelsu.ko \
  --ksud ksud-aarch64-linux-android
```

脚本会先运行 `--check`（档案 + 环境），通过后执行完整链，最后输出：

```bash
/data/adb/ksud debug version
su -c id
```

## 网上找到并合入的 RMX5200 档案

来源仓库：[miaocuijiaoo/CVE-2026-99491-Root](https://github.com/miaocuijiaoo/CVE-2026-99491-Root)
（MIT License）。其 README 记录：

| 项 | 值 |
|---|---|
| 设备 | realme GT8 Pro，RMX5200 |
| 系统 | Android 17 / RMX5200_17.0.1.201(CN01) |
| 内核 | `6.12.69-android16-6-g5fd39602326e-ab16372235-4k` |
| 方式 | Shizuku 提供 shell 身份，再运行 exp + KernelSU v3.3.2 LKM |
| 结果 | 实测成功，临时 root，重启失效 |

已放入 `profiles/rmx5200-6.12.69/`：

- `profile.json`：该内核的 BTF 偏移、符号地址、调用点等
- `ko-syms.txt`：内核符号表
- `exp`：实测版本的 aarch64 利用二进制
- `exp.c` / `ko_patch.c` / `ksu_boot.c` / `profile.h`：对应 6.12 移植源码

同时，APK 的 `assets/` 直接取自该仓库 release APK 的实测资产。此前本项目
自动生成的 6.12 档案仍混用了 5.15 的利用调参，已从交付物中移除，避免误用。


## GitHub 自动构建

源码仓库：<https://github.com/touchscale/Oplus-Multi-Root>（private）

- 推送到 `main` 自动触发 `.github/workflows/android.yml`
- CI 使用 GitHub Actions Secrets 中的同一份 `multi.keystore` 签名
- 每次构建上传 `Oplus-Multi-Root-apk` artifact，并更新 `latest` Release
- 仓库不包含 keystore；本地 `apk-multi/multi.keystore` 仅用于本地构建

## 已编译 APK（修复安装问题）

- 产物：`dist/CVE-99491-Root-RMX5200.apk`
- 包名：`com.littlecodesauce.cve99491`
- 版本：`7.0-rmx5200`，minSdk 31，targetSdk 35
- 签名：RSA 测试密钥（`apk/rmx5200.keystore`）
- 构建：`D8_JAR=/path/to/r8.jar apk/build_apk.sh`

旧 APK 的包名是 `com.oplus.cve99491`。OPPO/一加/真我系统把 `com.oplus.*`
当作保留命名空间并做共享 UID 签名校验，所以安装时报：

```
INSTALL_FAILED_SHARED_USER_INCOMPATIBLE: oplus named app is not match signature
```

新包名完全避开 `com.oplus.*` 前缀，已重新构建并签名。

APK 内包含：

- `assets/exp`
- `assets/kernelsu.ko`（KernelSU v3.3.2，android16-6.12）
- `assets/ksud`
- `assets/ko-syms-6.12.69-android16-6-g5fd39602326e-ab16372235-4k.txt`
- `assets/profile.json`（RMX5200 实测档案）

### 使用步骤

1. 安装并启动 Shizuku（未 root 时按 Shizuku 官方说明用电脑 adb 启动服务）。
2. 安装 APK：`adb install -r dist/CVE-99491-Root-RMX5200.apk`
3. 打开 App，依次点：
   - `1. 检查 Shizuku 状态`
   - `2. 请求 Shizuku 授权`
   - `3. 开始提权`
4. 成功后 App 会尝试打开 KernelSU 管理器；验证：`adb shell su -c id`。

注意：

- 仅适用于表中所列的 **realme GT8 Pro / 6.12.69 构建**；其它欧加机型需要重新
  做对应内核的移植和档案。
- 一次开机只能运行一次，失败后重启再试。
- root 只对当前开机有效，重启后需重新执行。
- 利用内核 UAF 存在重启/崩溃风险，只在自有测试机上运行。


## 多机型 APK（复用 Shark-en runner）

在解包 Shark 2.6.28 并对照其开源分支
[Shark-en](https://github.com/kpgc10kai/Shark-en) 后，新增了一个最小
Shizuku 前端：

- 产物：`dist/Oplus-Multi-Root.apk`（1.6-multi，新增一加 Ace 6 17.0.2.300 的 99491 profile 与 98260 Timer/Shark 支持）
- 包名：`com.littlecodesauce.oplusroot`，minSdk 31，targetSdk 35
- 源码：`apk-multi/`
- 原理：按完整 `uname -r` 选 Shark-en 的原生 runner，再以 shell 身份传递
  相同 `PYB110_*` 环境变量；runner 内置该内核的地址/profile
- 内置 10 个 runner，覆盖 17 个欧加内核构建（OnePlus 12/13/13R/13T/15/15T/16、
  Ace5/6/6T/6 Ultra/7/Ace7 Pro、Find N5/X8 Ultra/X9 系列/X9 Ultra/X10、
  OPPO Pad/Realme GT8 系列等 README 所列构建）
- 前提：已安装 KernelSU 管理器（包名 `me.weishu.kernelsu`）并已启动 Shizuku
  授权；APK 不内置管理器
- 新增 OnePlus 13T ColorOS 17.0.2.300 支持：内核
  `6.6.118-android15-8-ge10635625ae9-abogki577807702-4k`，使用独立
  `libk66118_13t.so`。该 profile 从 13T 17.0.2.300 官方 OTA 的 boot 分区提取：
  timer site `0x1a6548`、copy site `0xacdb0`，数据符号与 6.6.118 gb1422 同布局。
- 当前映射是精确匹配，表外内核直接显示“不支持”，不会套用其它内核偏移


### 1.2 成功率优化

- 新增“内核漏洞”选择器：同一个内核支持多条链时可选不同漏洞实现。
  - g5fd 6.12.69：可选 99491 WACOM 链或 98260 Shark 链。
  - 一加 13T 的 6.6.118（g9bc / gb1422）：可选 Timer 独立实现或 Shark 原生链。
  - 6.12.69 g242：可选 Shark 或 Timer。
- 一加 13T 支持：已纳入 6.6.118 `g9bc34d5b0c79` 与
  `gb1422e39c313` 两个构建；并按 hash 子串兼容带/不带 `-4k` 后缀的 OTA
  变体（Timer 引擎按 hash 匹配）。如果设备内核仍显示未适配，请点日志区的
  “复制”按钮，把诊断信息（含完整 `uname -r` 和型号）发出来继续加 profile。
- 记录 `/proc/sys/kernel/random/boot_id`：同一开机再次点击会被阻止，除非
  显式勾选“允许同一开机重复执行（高风险）”。
- 执行前弹出确认框，提醒冷启动、只看一次执行。
- 检测到失败或中途重启（`last_result=fail/started` 且 boot_id 已变化）时，
  App 会在新开机自动把默认选项切换到另一个可用漏洞。
- 运行前检查 KernelSU 管理器、Shizuku 授权；运行后检查 `su -c id`。
- WACOM 99491 的 `exp`、`kernelsu.ko`、`ksud`、符号表和 g5fd profile 已
  打包在 `apk-multi/assets/`。

一加 15 出现黄屏/重启通常是内核 panic，属于 98260 race 链的内核风险；新版
已提供 99491 备选并在重启后自动切换。若内核是 `g242` 构建，目前只有
98260 链可用，无法提供 99491 备选。


### 1.4 漏洞选择规则

每个受支持的内核都会同时显示 **CVE-2026-99491** 和 **CVE-2026-98260**
条目。条目按当前内核是否有对应 profile 标注：

- 有 profile：可选并执行。
- 没有 profile：显示“当前内核未收录”，可查看但不能执行，避免套错地址。

当前 99491 profile 覆盖：
- 6.6.118 g9bc / gb1422 / gcfe96（一加13T、Ace6、Find N5 17.0.2.300）
- 6.12.69 g5fd（WACOM）
- 6.12.69 gb1d（CPH2841）
- 6.18.21 g7fcbff / g548（WACOM real_cred）
- 6.12.69 gb1d / g7fcbff 同时也新增了 98260 Shark 选项

98260 覆盖其余已收录 6.1/6.6/6.12/6.18 构建；其中 6.6.118 g9bc/gb1422
和一加13T 额外提供 Timer 实现。6.6.118 目前没有公开可用的 99491 profile，
因此一加 13T / Ace6 / Find N5 的 99491 条目会显示“未收录”，98260 可正常选。


### 1.5 Find N5 17.0.2.300 适配

用户提供的 `OPPO_Find_N5_17.0.2.300_boot.img`（卫星版同文件，SHA-256 `bee0ab11...`）
解出：

- 精确内核：`6.6.118-android15-8-gcfe96e1b603c-ab16683816-4k`
- kallsyms：106128 个符号，base `0xffffffc080000000`
- BTF：141514 个类型
- 99491 profile：由 uhidroot 的 WacomCalib 从该 boot 镜像自动推导，106 个键、无校验问题；`sym_uhid_worker=0xffffffc080c3029c`，`cred_site_low21=0xe4080`
- 98260 timer profile：`static_timer_site=0xffffffc080195d6c`，`copy_process_low21=0xab93c`

当前 Find N5 该构建会显示 99491 和 98260 两个可用选项；profile 仍标记为未实机验证，
建议先冷启动试 98260 Timer，再重启试 99491。


### 1.6 一加 Ace 6 适配

用户提供的 `一加_Ace_6_17.0.2.300_boot.img`（SHA-256 `46eb96ad...`）解出：

- 精确内核：`6.6.118-android15-8-ge10635625ae9-abogki577807702-4k`
- kallsyms：106462 个符号，BTF 141849 个类型
- 99491 profile：uhidroot WacomCalib 生成，106 键、`ok=true`；
  `sym_uhid_worker=0xffffffc080c4113c`，`cred_site_low21=0xe57b8`
- 98260：Timer profile（`timer_site=0xffffffc0801a6548`，
  `copy_process_low21=0xacdb0`），并保留 Ace 6 专用 Shark runner
  `libk66118_13t.so`

现在 Ace 6 该内核可以任选 99491、98260 Timer、98260 Shark 三种实现。

Runner 来自 Shark-en 2.6.2 的 release（GPL-3.0）。对应源码已附在
`third_party/Shark-en/`，多机型前端源码许可见 `apk-multi/LICENSE`。

详细分析/新增内核步骤：[SHARK_SOURCE_ANALYSIS.md](SHARK_SOURCE_ANALYSIS.md)

## “欧加全机型”的现实边界

本项目能把适配工作自动化到“**每个固件构建一条档案**”，但下面这些由机型/内核
决定，不能靠一个通用二进制解决：

1. **驱动面**：只有内核启用 `HID_WACOM` 且设备具备 wacom HID 路径才走得到
   99491。大量欧加手机使用其他触控 IC，预检会直接失败。
2. **内核面**：5.15 参考链验证到 `5.15.178`。6.1/6.6/6.12 可以自动从 BTF 取
   偏移、生成档案，但 `C_OFF_*`、`OFF_*`、`SPRAY_*`、`BLOB_REQ_*` 等利用
   调参仍来自 5.15 基线，必须逐 KMI 实机验证。工具在档案 `notes` 里会标明。
3. **SELinux 策略**：不同 ColorOS/realme UI 版本对 `tracefs`、`/dev/uhid`
   的授权不同；`env_gate` 会检查。
4. **KSU LKM**：每个 KMI 一个 LKM，且 `ko_patch` 需要该 vmlinux 的完整符号表。
5. **安全启动/模块签名**：链通过短暂 permissive 窗口加载模块；如果厂商额外
   启用模块签名校验而没有对应策略路径，这一步会失败，需要单独分析。

## 安全与验证建议

- 先跑 `--check`，确认输出无 mismatch。
- 首次测试选择可恢复的测试机；错误偏移可能导致内核 panic，最坏情况需要刷机恢复。
- 不要对不同构建号复用档案；`profile_gate` 会比较完整 `uname -r`，默认拒绝
  不匹配，`--force` 只应作为已知可用的调试开关。
- 成功后 `getenforce` 应为 `Enforcing`，`su -c id` 应包含
  `context=u:r:ksu:s0`。

## 许可

GPL-2.0-only。源文件保留了原作者版权；详见 `LICENSE` 和
`THIRD_PARTY_NOTICES.md`。

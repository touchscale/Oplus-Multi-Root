# Oplus Multi Root

面向 OPPO / 一加 / 真我的临时 root APK。通过 **Shizuku** 或 **应用内无线调试（ADB）**
以 `shell` 身份运行 `CVE-2026-99491` 或 `CVE-2026-98260` 利用链，再加载所选
Root 管理器的 LKM。支持 KernelSU 及其多个分支管理器，并可在 App 内手动选择。
**root 仅在当前开机有效，重启后失效。**

## 下载

- 最新版本与历史版本：[GitHub Releases](https://github.com/touchscale/Oplus-Multi-Root/releases)
- Actions 产物：[GitHub Actions](https://github.com/touchscale/Oplus-Multi-Root/actions)
- 仓库：[touchscale/Oplus-Multi-Root](https://github.com/touchscale/Oplus-Multi-Root)

包名 `com.littlecodesauce.oplusroot`，minSdk 31，targetSdk 35，当前版本 `3.02-multi`（versionCode 363）。
APK 文件名带版本号，例如 `Oplus Root_1.76-multi.apk`；Release 页面同时保留固定名
`Oplus-Multi-Root.apk` 供更新清单使用。检查更新优先读取蓝奏云文件夹 `https://wwavo.lanzouq.com/b00g4qq8eb` 中的
`Oplus Root_<版本>.apk` 文件名，蓝奏不可用时才回退到 update.json 多源汇总。
APK 下载同样优先解析蓝奏直链，失败再回退到 gh.dpik.top、GitHub 直链与
gh-proxy.com。

需要预先安装一个受支持的 Root 管理器，APK 不内置管理器。

## 使用

1. 安装一个受支持的 Root 管理器。
2. 准备一个授权通道（任选其一）：
   - **Shizuku**：启动 Shizuku 服务，在 App 内授权。
   - **无线调试**：点主界面“无线调试”，按下面步骤用通知输入配对码。
3. 在状态卡点击“管理器”，自动检测或手动选择要使用的管理器。
4. 在“内核漏洞”中选择一个可用条目，点击“一键提权”。
5. 成功后验证：`su -c id`；成功后 App 会自动打开管理器。

同一开机只执行一次。带漏洞的内核有概率黄屏、重启或 panic，仅在有备份的设备上使用。
失败或中途重启后请重启设备，App 会在新开机自动切换到另一个可用漏洞。

### 无线调试（通知配对）

参考 Shizuku 的实现，配对码直接在系统通知里输入：

1. 点“无线调试”，授予通知、附近设备，Android 16+ 还需“本地网络”权限。
2. App 打开开发者选项并发布“等待配对码”通知，同时在后台用 mDNS 发现
   `_adb-tls-pairing._tcp` 与 `_adb-tls-connect._tcp` 端口。
3. 在开发者选项里打开“无线调试”，点“使用配对码配对设备”，保持弹窗打开。
4. 在通知里输入 6 位配对码并发送。
5. App 自动完成 SPAKE2 配对，配对成功后重新发现连接端口并建立 TLS ADB。
6. 连接成功后撤回配对通知，界面状态变为“无线 ADB 已连接 / 就绪”，之后无需 Shizuku。

说明：

- 配对端口只在“使用配对码配对设备”弹窗打开时广播；弹窗关闭会导致 mDNS 服务消失。
- 配对完成后无线调试会重启连接服务，旧连接端口会失效，App 会自动重新发现。
- 长按“无线调试”按钮可以改用手动填写配对端口、配对码、连接端口。

### 日志与问题反馈

日志区点“导出”会把完整日志写到
`Download/OplusRootLogs/oplus-root-<时间>.txt`（失败时回退到 App 私有目录）。
导出头部包含 App 版本、内核、管理器、机型代号、设备名、Android/SDK 与系统版本，
同时附带 Timer、99491、Shark 链以及 `wadb.log` 的输出。日志过长时界面会截断，
排查问题时请使用“导出”。

## Root 管理器

应用会在获得授权通道后自动检测已安装的管理器，也可以点击状态卡的“管理器”手动选择。
选择结果保存在本地，诊断信息中会显示当前管理器。

| 管理器 | 包名 |
|---|---|
| KernelSU | `me.weishu.kernelsu` |
| KernelSU Next | `com.rifsxd.ksunext` |
| BakaSU（原 ReSukiSU） | `com.resukisu.resukisu` |
| SukiSU Ultra | `com.sukisu.ultra` |
| YukiSU | `org.rouyashiki.yukisu` |
| SukiSU Nova | `com.sukisu.nova` |
| FinaSU | `me.yuki.fina` |
| MilkSU | `io.milksu.manager` |
| 7kimisu | `com.sevenk.core` |

选择的管理器会传递给 Shark runner、CVE-2026-99491 uhidroot/WACOM 链和 Timer 引擎。
不同管理器的实际可用性仍取决于对应机型的 runner 与已安装的管理器版本。

已知差异：

- **SukiSU Nova v3.0.0+**：ksud 是随机命名的 `lib*.so`，App 用 `--version` 输出识别
- **BakaSU / ReSukiSU**：ksud 为 `lib/arm64-v8a/libksud.so`，自带内置 LKM，late-load 自行加载
- **KernelSU / KernelSU Next / SukiSU Ultra**：使用固定的 `libksud.so`
- **7kimisu**：内核模块名为 `sevenk`（`/proc/modules`），数据目录 `/data/adb/sevenk`，su 路径 `/data/adb/sevenk/bin/su`；ksud 为 `libksud.so`
- 模块加载成功但 su 尚未生成时，App 会自动拉起管理器并轮询 su；不会执行 `ksud install`

## 内核漏洞

界面会显示对应入口，按当前内核是否有 profile 标注可用性：

- **CVE-2026-98260**（POSIX CPU timer，Shark-en 原生 runner + Timer 独立实现）
  - **6.1 系列**：只提供 `CVE-2026-98260 · Timer`（`timerpf`），按《OplusRoot-98260-KernelSU》文档走两段式收尾：
    `timer_capfirst3 capfirst`（关 SELinux / 卸 guard / 一次性 uid=0）→ `timer_ksu2 fake`
    （full-cap fake cred）→ `oplus98260_stage.sh` 轮询 `/proc/modules` 出 `KSU_LOADED` + `ROOT_SHELL_OK`。
    已收录 6.1 内核：`6.1.57` gc85bab029513、`6.1.75` gdbbbe9ebaaa8、`6.1.118` gfc5804d837ba、
    `6.1.134` ge00e8c16c614、`6.1.141` gffc54a6d2287、`6.1.145` g02f12e7bde97、
    `6.1.157` gdc612721d560 / g51751622ada0 / gfa18a61ca1b1 / gdb34703cc893 / ga05da223fb30 /
    g7335883bfebb / g7aec5f0fcc25 / gb97151f644be / gc2dad16af736 / g80a775ace889 / g3d5d51510424 /
    g5f64f501685f / g9cea0a157758 / g8d67660c4543、`6.1.172` gf87ad508a2ff / gda8dce8b8555 / gf0e9dec45b4f
  - 其他：Shark-en 原生 runner（按完整 `uname -r` 匹配）与/或 Timer 独立实现，覆盖 6.6.118 / 6.12.69 / 6.18.21 等
  - 部分机型只提供 Timer 或只提供 Shark，以实际显示为准
- **CVE-2026-99491**（WACOM / uhidroot 链，仅非 6.1 内核）
  - `6.12.69`：g5fd、g242、gb1d 等
  - `6.6.118`：ge10635625ae9、gec30016c2cfd、gcfe96e1b603c、g93e223c276e7 等
  - `6.18.21`：g7fcbff、g5489049a8442
- **CVE-2026-43499 · GhostLock / BakaSU-PostLock**（仅部分非 6.1 机型）
  - OPPO A96 5G（PFUM10）5.4.254 · BakaSU-PostLock pfum10c48 链（LD_PRELOAD → late-load KernelSU）
  - 其它 4.x 机型（PJS110、PCAM00）等

6.1 系列已不再提供 99491 / 143204 / 43499 选项，统一走上面的 98260 两段式；对应的 6.1 profile 资产也已清理。
6.1 的 99491 KCFI typeid 实测：`0xc9803d90`（handler->events）与 `0xf756b983`（handler->event），与 6.6 相同（保留作资料）。

未收录的漏洞仍会显示，但标注“当前内核未收录”，不会执行。所有匹配都按完整 `uname -r`。

## GitHub 自动构建

推送到 `main` 会触发 [.github/workflows/android.yml](.github/workflows/android.yml)：

- 安装构建依赖（API 35、Shizuku API/Provider、R8）
- 从 Actions Secrets 还原 `multi.keystore`
- 构建并签名带版本号的 `dist/Oplus Root_<版本>.apk`，并复制一份固定名供发布清单
- 上传 artifact
- 按版本号创建独立 Release（含带版本号 APK、固定名 APK 与 update.json），旧 Release 保留
- 更新清单只提交 update.json（不再生成 apk-assets / jsDelivr 副本）

Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_PASSWORD`、`KEY_ALIAS`。
仓库不保存 keystore。CI 签名证书与本地 APK 一致，SHA-256：

`9d88211ac6b48a4c2ea3470a6a6a17f63b992cf3e9090d05deaa05776f6df9ee`

推送也可以使用仓库内的 `tools/push_api.py`（GitHub API，只上传变化文件）。

## 本地构建

```bash
D8_JAR=/path/to/r8.jar \
ANDROID_JAR=/path/to/android-35/android.jar \
SHIZUKU_API_JAR=/path/to/shizuku-api/classes.jar \
SHIZUKU_PROVIDER_JAR=/path/to/shizuku-provider/classes.jar \
apk-multi/build_apk.sh
```

默认输出 `dist/Oplus Root_<versionName>.apk`，可用 `OUT=...` 覆盖。
本地签名使用 `apk-multi/multi.keystore`（不入库）；可用 `KS_PASS`、`KEY_PASS`、
`KEY_ALIAS` 覆盖。

## 新增内核

需要目标机同一固件的 `boot.img`（或 `vendor_boot.img`）和完整 `uname -r`。

- 98260（6.1）：用 `bootprofile`（`third_party/CVE-2026-98260-timer/bootprofile.rs`）从 boot.img 生成
  timer profile，插入 `third_party/CVE-2026-98260-timer/profiles.h` 与 `...-capfirst/profiles.h`；
  重新编译文档版两段式引擎 `libtimer_capfirst3.so`（`third_party/CVE-2026-98260-doc/timer_capfirst3.c`）与
  `libtimer_ksu2.so`（`.../timer_ksu2.c`）以及 `libtimer98260.so`。
- 98260（非 6.1）：同样用 `bootprofile` 生成 profiles.h 条目并重编 Timer。
- 99491：用 `third_party/uhidroot` 的 WacomCalib 生成 profile（6.4+ 布局）；6.1 分支已不再提供 99491/143204。
- 完成后在 `MainActivity` 的 MAP / buildOptions 中加入映射并构建（6.1 分支用 `timerpf(...)` 选项）。

## 许可与致谢

- 本项目代码：GPL-2.0-only（部分组件为 GPL-3.0，见各目录 LICENSE）
- [Shark-en](https://github.com/kpgc10kai/Shark-en)：GPL-3.0
- [uhidroot](https://github.com/aapplle/uhidroot)：GPL-2.0
- [Zjns/CVE-2026-98260](https://github.com/Zjns/CVE-2026-98260)：MIT
- [woshigenm/CVE-2026-99491](https://github.com/woshigenm/CVE-2026-99491)：GPL-2.0
- Shizuku API：Apache-2.0

详见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

# Oplus Multi Root

面向 OPPO / 一加 / 真我的临时 root APK。通过 **Shizuku** 以 `shell` 身份运行
`CVE-2026-99491` 或 `CVE-2026-98260` 利用链，再加载所选 Root 管理器的 LKM。
支持 KernelSU 及其多个分支管理器，并可在 App 内手动选择。
**root 仅在当前开机有效，重启后失效。**

## 下载

- 最新版本与历史版本：[GitHub Releases](https://github.com/touchscale/Oplus-Multi-Root/releases)
- Actions 产物：[GitHub Actions](https://github.com/touchscale/Oplus-Multi-Root/actions)
- 仓库：[touchscale/Oplus-Multi-Root](https://github.com/touchscale/Oplus-Multi-Root)

APK：`com.littlecodesauce.oplusroot`，minSdk 31，targetSdk 35，当前版本 `1.41-multi`。
应用启动时会自动检查 GitHub 更新，也支持 jsDelivr、gh-proxy、ghfast、ghproxy、gh.dpik.top 等中转源；右上角可手动检查更新。
需要预先安装一个受支持的 Root 管理器，APK 不内置管理器。

## 使用

1. 安装一个受支持的 Root 管理器，并启动 Shizuku（未 root 时用 adb 启动 Shizuku 服务）。
2. 安装最新 APK，打开后检查 Shizuku 状态并授权。
3. 在状态卡点击“管理器”，自动检测或手动选择要使用的管理器。
4. 在“内核漏洞”中选择一个可用条目，点击“一键提权”。
5. 成功后验证：`adb shell su -c id`。

同一开机只执行一次。失败或中途重启后请重启设备，App 会在新开机自动切换到另一个可用漏洞。
内核 UAF 有概率导致黄屏、重启或 panic，仅在有备份的测试机上使用。

## Root 管理器

应用会在获得 Shizuku 权限后自动检测已安装的管理器，也可以点击状态卡的“管理器”手动选择。
选择结果会保存在本地，诊断信息中会显示当前管理器。

| 管理器 | 包名 |
|---|---|
| KernelSU | `me.weishu.kernelsu` |
| KernelSU Next | `com.rifsxd.ksunext` |
| BakaSU（原 ReSukiSU） | `com.resukisu.resukisu` |
| SukiSU Ultra | `com.sukisu.ultra` |
| YukiSU | `org.rouyashiki.yukisu` |
| SukiSU Nova | `com.sukisu.nova` |
| FinaSU | `me.yuki.fina` |

选择的管理器会传递给 Shark runner、CVE-2026-99491 uhidroot/WACOM 链和 Timer 引擎。
不同管理器的实际可用性仍取决于对应机型的 runner 与已安装的管理器版本。

几点已知差异：

- **SukiSU Nova v3.0.0+** 把 ksud 改成随机命名的 `lib*.so`，App 通过 `--version`
  输出识别，不再依赖固定文件名
- **BakaSU / ReSukiSU** 的 ksud 位于 `lib/arm64-v8a/libksud.so`，并自带
  `android*-*_kernelsu.ko`，late-load 时会自己加载内置模块
- **KernelSU / KernelSU Next / SukiSU Ultra** 使用固定的 `libksud.so`

## 内核漏洞

界面固定显示两条漏洞入口，按当前内核是否有 profile 标注可用性：

- **CVE-2026-99491**：WACOM HID UAF，当前有 profile 的构建：
  - `6.12.69` g5fd / gb1d
  - `6.6.118` gcfe96（Find N5 17.0.2.300）/ ge10635625ae9（Ace 6 17.0.2.300）/ gec30016c2cfd（Find X10 E / Reno17 Pro）
  - `6.18.21` g7fcbff / g548
- **CVE-2026-98260**：
  - Shark-en 原生 runner：覆盖其余已收录的 6.1 / 6.6 / 6.12 / 6.18 构建
  - Timer 独立实现：6.6.118 g9bc / gb1422 / ge10635625ae9 / gcfe96 / gec30016c2cfd，6.12.69 g242，6.18.21 g5489049a8442
  - 一加 Ace 6 有专用 `libk66118_13t.so`

未收录的漏洞仍会显示，但标注“当前内核未收录”，并且不会执行。
所有匹配都按完整 `uname -r`；表外内核会提示未适配。

## GitHub 自动构建

推送到 `main` 会触发 [.github/workflows/android.yml](.github/workflows/android.yml)：

- 安装构建依赖（API 35、Shizuku API/Provider、R8）
- 从 Actions Secrets 还原 `multi.keystore`
- 构建并签名 `dist/Oplus-Multi-Root.apk`
- 上传 artifact
- 按版本号创建独立 Release，旧版本 Release 会保留

Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_PASSWORD`、`KEY_ALIAS`。
仓库不保存 keystore。CI 签名证书与本地 APK 一致，SHA-256：

`9d88211ac6b48a4c2ea3470a6a6a17f63b992cf3e9090d05deaa05776f6df9ee`

日常更新只需要：

```bash
git add .
git commit -m "update"
git push origin main
```

## 本地构建

```bash
D8_JAR=/path/to/r8.jar \
ANDROID_JAR=/path/to/android-35/android.jar \
SHIZUKU_API_JAR=/path/to/shizuku-api/classes.jar \
SHIZUKU_PROVIDER_JAR=/path/to/shizuku-provider/classes.jar \
apk-multi/build_apk.sh
```

默认输出 `dist/Oplus-Multi-Root.apk`。本地签名使用
`apk-multi/multi.keystore`（不入库）；可用 `KS_PASS`、`KEY_PASS`、`KEY_ALIAS` 覆盖。

## 新增内核

需要目标机同一固件的 `boot.img`（或 `vendor_boot.img`）和完整 `uname -r`。
可用 `third_party/uhidroot` 的 WacomCalib 生成 99491 profile，或用
`third_party/CVE-2026-98260-timer/bootprofile.rs`（已支持 6.18 的
`kmem_cache_alloc_noprof` 调用点）生成 98260 profile，然后加入
`apk-multi` 的映射并构建。

## 许可与致谢

- 本项目代码：GPL-2.0-only（部分组件为 GPL-3.0，见各目录 LICENSE）
- [Shark-en](https://github.com/kpgc10kai/Shark-en)：GPL-3.0
- [uhidroot](https://github.com/aapplle/uhidroot)：GPL-2.0
- [Zjns/CVE-2026-98260](https://github.com/Zjns/CVE-2026-98260)：MIT
- [woshigenm/CVE-2026-99491](https://github.com/woshigenm/CVE-2026-99491)：GPL-2.0
- Shizuku API：Apache-2.0

详见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

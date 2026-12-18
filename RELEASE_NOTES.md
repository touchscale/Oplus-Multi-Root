# 1.90-multi

- 更新下载接入蓝奏云文件夹解析：
  检查更新仍读取 update.json（现增加 lanzou 字段），下载时优先在蓝奏文件夹中找到
  与版本号对应的 `Oplus Root_<versionName>.apk`，解析成直链后交给系统下载器。
- 蓝奏解析失败时自动回退到原有 jsDelivr / GitHub / gh-proxy 镜像。
- update.json 由 CI 生成时写入 lanzou 文件夹链接；App 内也保留默认链接。

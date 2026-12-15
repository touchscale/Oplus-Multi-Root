# 1.16-multi

- 更新清单改为读取 GitHub Releases 的 latest 重定向文件，避免 jsDelivr 分支缓存读到旧版本。
- 检查更新使用 GitHub raw、latest 重定向、gh-proxy、ghfast 并行，命中即返回。
- APK 仍优先从 cdn.jsdelivr 下载，文件名按版本区分，不受分支缓存影响。

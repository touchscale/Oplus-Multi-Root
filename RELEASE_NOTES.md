# 1.17-multi

- 更新检查完全改用 GitHub Releases 的 latest 重定向文件，避开 raw 与 jsDelivr 分支缓存。
- 并行请求 ghfast、gh-proxy、ghproxy 和 GitHub 直连，whoever 最快返回最新版本。
- APK 继续由 jsDelivr CDN 提供，版本文件名独立，不受缓存影响。

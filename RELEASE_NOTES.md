# 1.15-multi

- 自动构建后会清理 jsDelivr 的 update.json 缓存，避免读到旧版本信息。
- 检查更新只请求 cdn.jsdelivr、GitHub raw、ghproxy，减少无效等待。
- APK 继续优先使用 cdn.jsdelivr 下载，失败再切备用源。

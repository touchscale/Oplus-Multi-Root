# 1.13-multi

- 更新 APK 改由 jsDelivr CDN 分发，并提供 Fastly、Gcore 两个备用节点。
- GitHub Release 与 gh-proxy/ghfast 继续作为兜底下载源。
- 检查更新优先请求 jsDelivr，命中新版本后立即弹出结果。
- 无新版本时最多等待约 2.5 秒，收到最新数据后约 1.2 秒内返回。
- 旧版本 Release 继续保留。

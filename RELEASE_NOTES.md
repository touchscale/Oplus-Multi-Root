# 1.14-multi

- 下载源顺序改为 cdn.jsdelivr.net 优先，实测约 1.3 MB/s。
- 保留 gcore.jsdelivr、GitHub Release、gh-proxy、ghfast 作为备用。
- 移除对慢速 Fastly CDN 的优先依赖，仅作为最后备用。
- 更新检查继续并行请求，正常约 1 秒内返回结果。

# 1.73-multi

- 修复无线调试配对报 `ArrayIndexOutOfBoundsException: length=7; index=7`：
  AdbKey 生成自签证书时 OID 编码缓冲区按弧数量分配，其中 sha256WithRSAEncryption
  OID（7 段、编码超过 7 字节）越界，导致密钥证书生成失败、配对永远不成功。
- 现在 OID 缓冲区按 5 倍长度分配，证书可正常生成。

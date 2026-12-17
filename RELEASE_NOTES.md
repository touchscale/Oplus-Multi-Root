# 1.86-multi

- uhidroot 99491 工具加入调试日志：
  - pchain_first 记录 payload 参数、uhid_input2 返回值、pad 触发返回值、touch 地址与 oracle_live 状态
  - pchain_re 记录每次重试的目标、input2/pad 触发结果和 oracle 重确认结果
  - pc_write 记录每次写前后状态与 outq 高半部 priming 结果
- 这些日志用于判断事件是否真正进入伪造的 input_dev 链，不改变原有执行逻辑。

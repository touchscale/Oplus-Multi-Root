# 2.31-multi

- 真我 GT Neo6 16.0.5.1310（6.1.157-android14-11-o-gb97151f644be）
  新增 CVE-2026-99491 uhidroot 选项，使用通过 6.1 完整
  kallsyms + BTF 重新标定的 profile（verified=0）。
- 该内核首次 Timer fake_cred plant 会触发 WARN，在
  panic_on_warn=1 的厂商内核上直接 panic，因此隐藏该机型的 Timer 选项，
  默认只提供 99491 链。
- 99491 profile 关键值：
  sym_uhid_worker 0xffffffc008f07360、cred_site_low21 0x594fc、
  sym_selinux_state 0xffffffc00a29d320。

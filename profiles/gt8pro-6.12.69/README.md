# realme GT8 Pro 17.0.0.106 — 6.12.69 g242e1a07f878

- boot image: `真我_GT8_Pro_17.0.0.106_boot.img`
- exact release: `6.12.69-android16-6-g242e1a07f878-ab15865446-4k`
- boot SHA-256: see `boot.sha256`
- kallsyms: 126908 symbols, base 0xffffffc080000000
- BTF: 167557 types

## 99491

Generated from this boot image with uhidroot WacomCalib (106 keys, no problems):

- `sym_uhid_worker = 0xffffffc080f0af1c`
- `cred_site_low21 = 0xfc50c`
- `sym_selinux_state = 0xffffffc082888890`

The kernel has `uhid_device_add_worker`, so the uhid path exists.

## 98260

Timer profile for g242 was already present; re-derived from this boot image
and matched field by field, except `selinux_blob_off`:

- BTF says `task_security_struct.osid = 0`, `sid = 4`, so the correct value is
  `0x0` (writing sid at blob+0 / blob+4).
- The old entry had `0x8`; it is corrected to `0x0` in this change.

`timer_site = 0xffffffc0803718f4`, `copy_process_low21 = 0xe94a4`.

# OnePlus Pad Go 2 (OPD2504)

## Firmware

```text
OPD2504_16.0.5.1200(EX01C10P02)
Android 16
security patch 2026-08
```

Boot image extracted from the exact recovery OTA:

```text
SHA-256
F041AA97BBAB70B5D4CE885F87DA5B2F4D247F7BD16D42495DF7A98BD3088508
```

Kernel reported by the device (note the `-o-`):

```text
6.1.157-android14-11-o-g0d62917f9b14
```

The boot image's compile string omits `-o-`; the 6.1 core matches the device
string, so the profile and the app mapping must both use the `-o-` form.

## Profile

```text
selector        padgo2_61157
lib             libpadgo2.so
IC_PROFILE_NAME padgo2-6.1.157
timer low21     0x19c1dc
copy low21      0x1ce0dc
```

BTF from the boot image:

```text
cred size        0xb0
task->cred       0x838
task size        0x12c0
k_itimer.it      0x78
```

Static data:

```text
selinux_state    0xffffffc08227d0a8
panic_on_warn    0xffffffc08202b2c8
root_user        0xffffffc082050d40
init_user_ns     0xffffffc082050ab0
init_ucounts     0xffffffc0820525c8
init_groups      0xffffffc082052060
__tracepoint_sys_exit 0xffffffc0821d4540
```

## Test status

- `2.5.17-exp` / 9026, APK SHA-256
  `47E4F5AA668044C803D1C67FB7465FBD247A13E3715A61CFA2F5D95D7CB02464`
- Run 1 valid: `RESULT=SUCCESS`, `exploit exit=0`, PadGo2 profile,
  `KernelSU module loaded`, no reboot.
- Still **1/3**; two more clean boots with full logs are required.

Do not mark this device stable or reuse these offsets for another device.

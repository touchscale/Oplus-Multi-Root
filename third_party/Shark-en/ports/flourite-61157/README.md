# POCO M8 Pro 5G / Redmi Note 15 Pro+ 5G (flourite) 6.1.157

Status: **verified 3/3 on POCO M8 Pro 5G**. Stable in 2.5.11. The
Redmi Note 15 Pro+ 5G uses the same kernel but is not claimed by this result.

## Target

```text
model       POCO M8 Pro 5G / Redmi Note 15 Pro+ 5G
codename    flourite
kernel      6.1.157-android14-11-g14047afecd8b-ab16012876
build       CP2A.260605.016
fingerprint POCO/flourite_p_eea/flourite:17/CP2A.260605.016/OS4.0.9.0.XPREUXM:user/release-keys
OTA         flourite_eea_global-ota_full-OS4.0.9.0.XPREUXM-user-17.0-353ed87d14.zip
```

The boot image was extracted from the official full OTA without downloading
the 7.2 GB ZIP: the payload was read with HTTP Range, the XZ/BZ operations for
`boot` were decompressed, and the resulting `boot.img` was unpacked to a
37,637,760-byte ARM64 `Image`.

## Recovered values

```text
BTF task_struct.cred        0x838
BTF cred.uid                0x4
BTF cred size               0xb0
BTF k_itimer size           0x108
BTF tracepoint.funcs        0x40

do_timer_create site        0xffffffc008192b38  (low21 0x192b38)
copy_process return site    0xffffffc0080a9b00  (low21 0xa9b00)

selinux_state               0xffffffc00a25b820
panic_on_warn               0xffffffc00a00ae0c
root_user                   0xffffffc00a030780
init_user_ns                0xffffffc00a0304f0
init_ucounts                0xffffffc00a032008
init_groups                 0xffffffc00a031aa0
__tracepoint_sys_exit       0xffffffc00a1b1da0
```

## Implementation

The profile is `IC_PROFILE_FLOURITE_61157` in
`experiments/ic-timer-lpe/core/profiles.h`. The runner is
`libflourite.so`, selected only for the exact kernel release above.

## Test gate

1. Clean boot, Shizuku authorized.
2. One-click root exactly once.
3. Success requires `uid=0(root)` and `u:r:ksu:s0`.
4. If it reboots or parks, treat it as a failure and reboot before retrying.

Do not flash anything and do not publish a stable release from this profile
until 3/3 cold boots pass.


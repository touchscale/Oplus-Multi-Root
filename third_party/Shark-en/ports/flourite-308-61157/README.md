# POCO M8 Pro 5G / Redmi Note 15 Pro+ 5G (flourite) 6.1.157 — OS3.0.308

Status: **verified 3/3 on POCO M8 Pro 5G; stable in 2.5.21**. The Redmi Note
15 Pro+ 5G uses the same kernel string but is not claimed by this result.
This is a different build from the OS4.0.9.0 profile already stable in
2.5.11+; that profile must not be used here.

## Target

```text
model       POCO M8 Pro 5G / 2510EPC8BG
codename    flourite / flourite_p_global
kernel      6.1.157-android14-11-g78a0a76cd7b7-ab15497637
build       BP2A.250605.031.A3
firmware    OS3.0.308.0.WPRMIXM
fingerprint POCO/flourite_p_global/flourite:16/BP2A.250605.031.A3/OS3.0.308.0.WPRMIXM:user/release-keys
OTA         flourite_global-ota_full-OS3.0.308.0.WPRMIXM-user-16.0-41559f4835.zip
```

## Boot image extraction

The 6.76 GB OTA was not downloaded in full. `payload.bin` is stored in the
ZIP; the `boot` operations were read with HTTP Range from the Xiaomi CDN,
decompressed (XZ + BZ), and concatenated:

```text
boot.img   100,663,296 bytes  SHA-256 B20FB818BC245C72B8D44F6B993756A8CCB62A943598A121BB35B7F999718879
kernel      35,637,760 bytes  SHA-256 AC1B05FFB5CDB75DA34AC0F4066A24CB90F95DF979466E9BEDB0F22C55BA153B
kernel      Linux version 6.1.157-android14-11-g78a0a76cd7b7-ab15497637
```

## Recovered values

```text
BTF task_struct.cred        0x838
BTF cred.uid                0x4
BTF cred size               0xb0
BTF k_itimer size           0x108
BTF tracepoint.funcs        0x40

do_timer_create site        0xffffffc008193300  (low21 0x193300)
dup_task_struct return site 0xffffffc0080ac148  (low21 0xac148)

selinux_state               0xffffffc00a25b820
panic_on_warn               0xffffffc00a00ae0c
root_user                   0xffffffc00a030780
init_user_ns                0xffffffc00a0304f0
init_ucounts                0xffffffc00a032008
init_groups                 0xffffffc00a031aa0
__tracepoint_sys_exit       0xffffffc00a1b1d20
```

The static data addresses match the OS4.0.9.0 profile; only the two call
sites and the tracepoint moved with this build.

## Implementation

- profile `IC_PROFILE_FLOURITE_308_61157` in
  `experiments/ic-timer-lpe/core/profiles.h`
- runner `libflourite308.so`
- app enum `CVE61157_FLOURITE_308`, exact kernel match only

## Test build

```text
run       47085513395
version   2.5.20-exp / 9021
SHA-256   170F522945150985B5965F0788C2807F5F8B284397F50CC454C938ABBC94D002
state     3/3 success; promoted to stable 2.5.21
```

The successful boots waited about 2 minutes after boot, in Airplane mode with
Wi-Fi enabled and no background apps. The first three attempts without that
settle time produced two `plant1 burst missed` failures and one crash; those
are recorded as failures, not as stable evidence.

## Stable release

```text
version    2.5.21
versionCode 1069
APK SHA-256
8098FEE5B22F07C04A3C753E37BE92DC096ACFF9DC6FA0DEC25476C93B0B0AC2
```

## Test gate

1. Clean boot, Shizuku authorized.
2. One-click root exactly once.
3. Success requires `uid=0(root)`, `u:r:ksu:s0`, `RESULT=SUCCESS`,
   `exploit exit=0`, KernelSU loaded.
4. Any reboot/hang/post-run crash is a failure; reboot before retrying.
5. Three separate clean boots must pass before this can become stable.

Do not flash anything.


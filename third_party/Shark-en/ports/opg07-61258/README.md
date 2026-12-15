# OPPO Find X9 (OPG07, Japan / au) — 6.12.58 ab15898589

Second profile inside `libk61258.so`, selected by the full `uname -r` at probe time,
so the existing `g7704a1ae279b-ab15213644` build keeps working unchanged.

| Item | Value |
| --- | --- |
| Device | OPPO Find X9, Japanese au model (`OPG07`, `device=OP5E8BL1`, `product=OPG07_jp_kdi`, `prjname=24204`, SoC MT6993) |
| System | ColorOS 16 / Android 16, `OPG07_16.0.10.601(EX01)`, OTA `OPG07_11.A.17_1170_202610291446`, security patch 2026-09-01 |
| fingerprint | `OPPO/OPG07_jp_kdi/OP5E8BL1:16/BP2A.250605.015/B.R4T3.570451f-304f630-31aa299:user/release-keys` |
| Kernel | `6.12.58-android16-6-g925a103d123c-ab15898589-4k` |
| Build string | `#1 SMP PREEMPT Mon Jul 20 17:37:05 UTC 2026`, clang/LLD 19.0.1 |
| Bootloader | locked (`ro.boot.flash.locked=1`, `verifiedbootstate=green`, vbmeta `locked`) |

## Scope

This profile is for the Japanese OPG07 build only. Other models that happen to
report the same `uname -r` (OnePlus 15 `CPH2745`/`CPH2747`, 15R, global Find X9
`CPH2797`) are not covered by it; each needs its own extraction before it can be
claimed.

## Where the kernel image came from

The device is locked: `/proc/kallsyms`, `/proc/cmdline` and
`/proc/sys/kernel/kptr_restrict` all return `Permission denied`, and no OTA check
yields a package for this build (`component-ota-cn.allawntech.com` answers
`2004 artifactV1Result is empty`; the `allawnos` download-check links are expired).

Two independent sources carry the same kernel bytes:

- **The device itself.** With the temporary root up, the active slot is `_b`, so
  `boot_b` (`/dev/block/sdc80`) was read directly: 67,108,864 bytes, header v4,
  `kernel_size = 41,306,624`, kernel stored as an LZ4-legacy stream at `0x1000`
  (unlike the 6.12.69 ports, which are stored raw). Decompressing it gives the
  Image below.
- **A stock image of the same build.**
  `yuanluow/oneplus15-kernel-build`, release tag `stock-boot`, asset `boot.img`
  ("原厂 boot.img · 16.0.10.601(EX01)"), 100,663,296 bytes, SHA-256
  `15a9de8b7912e06d935880ef1a9cf568cc385595394b07de03f594a5e45fbbc2`, kernel at
  `boot.img[0x1000:]` uncompressed.

Both yield the same `arm64` Image, SHA-256
`6dda1af582313a9859c327cc037b9602862976099de8e10e7a42dcae8518c751`, banner
`Linux version 6.12.58-android16-6-g925a103d123c-ab15898589-4k (kleaf@build-host)`.
So the offsets below are the OPG07 kernel's own, not another device's.

## Recovery

`ports/coloros-61269/recover.py` on the extracted Image:

```
kallsyms: n=128887 names=0x14e2ff8..0x16d9fe3 offsets=0x16dad64 base=0xffffffc080000000 monotonic=OK shift=+1
```

## Constants

| Item | Value |
| --- | --- |
| `STATIC_TIMER_SITE` | `0xffffffc080517744` (site = `do_timer_create+0xa8` + 4) |
| `TIMER_SITE_LOW21` | `0x117744` |
| `COPY_PROCESS_LOW21` | `0x1d7440` (site = `copy_process+0x144` + 4) |
| `selinux_state` | `0xffffffc0827c69a0` |
| `panic_on_warn` | `0xffffffc08252afe0` |
| `root_user` | `0xffffffc082552370` |
| `init_user_ns` | `0xffffffc0825520f8` |
| `init_ucounts` | `0xffffffc082553d08` |
| `init_groups` | `0xffffffc082553838` |

- `do_timer_create = 0xffffffc080517698`; the `kmem_cache_alloc_noprof` call the
  tracepoint reports is `BL` at `+0xa8`, i.e. site `0x…744`. The second
  `kmem_cache_alloc_noprof` call at `+0x588` is not the `k_itimer` allocation point
  and is not used (same rule as the 6.12.69 ports).
- `copy_process = 0xffffffc0801d72f8`; `BL` to `kmem_cache_alloc_node_noprof` at
  `+0x144`, site `0x…440`.
- BTF is unchanged from the other 6.12.58/6.12.69 builds: `k_itimer 0x100`,
  `cred 0xb8`, `task_struct 0x1440` (`cred@0x900`), `tracepoint.funcs@0x48`.
- Data self-check on the image: `root_user.usage = 1` (`uid = 0`),
  `panic_on_warn = 0`, `init_groups = {0x2, 0x4}`.

## Verification performed

`tools/kernel_profile_check.py` against the stock boot image:

```
0xffffffc080517740 (site): insn=0x97f0cd8f BL -> 0xffffffc08014ad7c   (kmem_cache_alloc_noprof)
0xffffffc0801d743c (site): insn=0x97fdd10a BL -> 0xffffffc08014b864   (kmem_cache_alloc_node_noprof)
```

## Wiring

- `exploit/src/K61258_plant.c` — second entry in `k61258_profiles[]`
- `app/app/src/main/java/com/shark/kty/MainActivity.kt` — `PROFILE_BY_RELEASE`
  entry pointing at `ExploitKind.CVE61258`
- `libk61258.so` is rebuilt with
  `cargo build --release --target aarch64-linux-android --no-default-features --features k61258`
  (the Rust wrapper links the C plant compiled by NDK clang, see `exploit/build-all.sh`)

## Status

Constants verified statically against the official 16.0.10.601 kernel image, and the
real run completes on three consecutive clean boots (see "Real run" below).

## Device verification (2026-12-01, adb shell, uid 2000)

The rebuilt binary was pushed to `/data/local/tmp/sharkprobe/libk61258.so` and run
as the shell user (no APK, no manager).

- `./libk61258.so probe` — `PROBE_KERNEL` matches, `PROFILE_61258` resolves to
  the new release with `site=0xffffffc080517744`, page-event discovery
  (`[ids] page_alloc=330 page_free=328 pairs=1029 votes=1026`), timer site
  (`site=0xffffffdd86517744` -> `PROBE_SLIDE=0x1d06000000 aligned=1`), linear-map
  base `0xffffff7f80000000`, child `task_struct`, cred and the SELinux blob all
  reported `PROBE_OK`.
- `./libk61258.so fake` — full plant with a fake cred page (no privilege change):
  three plants (`fake_cred`, `selinux`, `fake_uid`) each reported
  `plant1 free_seen=1 burst hit=1`, the fake cred write landed, and the child
  woke with `uid=0 euid=0` (`PLANT_CRED_OK`, `PARKED=1`). This exercises every
  kernel write the real run performs except the target of the final write.
- A first `probe` run reported `page event ids not found (records=8192 pairs=192
  votes=0)`; that was a stale rss_stat trigger / trace ring left over from a
  manual tracefs experiment, not a profile problem. Re-running after the ring was
  cleaned up succeeded. Clean up (`tracing_on=0`, `rss_stat/enable=0`) between
  manual trace tests.
- The device is left with `tracing_on=0`, `rss_stat/enable=0` and no leftover
  processes.

## Real run (2026-12-02, APK 2.5.12, One-click, three clean boots)

The debug build of this branch was installed over the previous release (same
versionCode 1062). Each boot: `adb reboot`, wait for `sys.boot_completed`, start
`adb logcat -b all`, open the app, tap "One-click root", wait for `PLANT_OK`.

| boot | kernel | `[ids]` votes | plant1 bursts | `uid=0(root)` | `u:r:ksu:s0` | `SU_ID_RC` |
|---|---|---|---|---|---|---|
| 1 | `6.12.58-android16-6-g925a103d123c-ab15898589-4k` | 1026 | 3/3 | yes | yes | 0 |
| 2 | same | 1026 | 3/3 | yes | yes | 0 |
| 3 | same | 1026 | 3/3 | yes | yes | 0 |

Every boot reported `PROFILE_61258=... site=0xffffffc080517744`, `PROBE_OK`,
`[calib] timers=512 low_adj=0`, `[base] best=0xffffff7f80000000`,
`LATE_LOAD_RC=0`, `kernelsu.ko loaded successfully!` (KMI `android16-6.12`),
`MODULE_LOADED`, `KSUD_INSTALL_RC=0`, and
`uid=0(root) gid=0(root) groups=0(root) context=u:r:ksu:s0`.

Operational notes seen on this device:

- The app's update dialog ("New version ... available") can sit above the
  dashboard; a tap aimed at the One-click card hits the dialog instead and nothing
  starts (no exploit log at all). Dismiss it first.
- After a successful run the adb interface disappears until "Developer options /
  USB debugging" is switched on again; the root itself stays up (checked with
  `adb shell su -c id` in the same boot).
- A second run in the same boot can miss the ring: `page event ids not found
  (records=12288 pairs=42 votes=0)` after ~10 minutes of uptime. A fresh boot
  always worked.

Status: profile constants and the full write path are verified on the device;
three consecutive clean boots complete.
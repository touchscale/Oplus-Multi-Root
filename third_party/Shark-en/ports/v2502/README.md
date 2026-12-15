# vivo X300 Pro (PD2502) 6.12.58 CVE-2026-98260 Adaptation

This port adds a dedicated `v2502` runner for the vivo X300 Pro (PD2502 /
V2502A, MediaTek, Android 17 / OriginOS 7). It comes from the standalone
`x300p` timer PoC that was verified on this device.

### Target

- Model: vivo X300 Pro (PD2502, `V2502A`)
- System: OriginOS 7 (`PD2502_A_17.1.13.6.W10`), Android 17, security patch 2026-10-01
- Kernel: `6.12.58-android16-6-g7dd0640b94c9-abogki583693127-4k` (`#1 SMP PREEMPT Mon Nov 9 21:37:34 UTC 2026`, `kleaf@build-host, LLD 19.0.1`)
- SoC: MediaTek Dimensity 9500 (MT6993, `k6993v1_64`)
- KMI: `android16-6.12`
- Artifact: `libv2502.so` (Cargo feature `v2502`), app entry `CVE-2026-98260-6.12.58-vivoX300Pro`

## OTA source and extraction

The device build is the incremental OTA
`PD2502_A_16.0.30.32-to-17.1.13.6.W10.V000L1` (`payload.bin`).

- `boot` partition: reconstructed from the OTA delta and verified against
  the manifest's `new_partition_info.hash`, rebuilt image size 100,663,296
  bytes
- `boot.img` SHA-256
  `720EBA5F46E869BCF2EA18D47A5A0927CC131DCFAF4A4EF6AC0531C72FDECEB9`
- v4 header, `kernel_size=41,372,160`, `ramdisk_size=0`, kernel Image at
  `boot.img[0x1000:]`
- kernel Image SHA-256
  `5AEDD6212DE8C066AC417AB42918A6518447CCB79C1B0F8DA9D852C4885E70CF`
- banner matches the device exactly:
  `Linux version 6.12.58-android16-6-g7dd0640b94c9-abogki583693127-4k`

Same 6.12.58 / android16-6 KMI base as the previous `.28`/`.32` builds but
rebuilt (98.7 % of 4 KiB blocks differ due to LTO/BOLT/PGO layout).
Call-site instruction offsets inside `do_timer_create`, `copy_process` and
`prepare_creds` are unchanged.

### kallsyms and struct layouts

- kallsyms extracted from the kernel binary → 128,934 symbols.  Profile
  addresses (`timer_site`, `task_site`, `cred_low21`, `selinux_state`, …)
  resolved by function-name lookup and cross-checked against the `.28`/`.32`
  offsets.
- BTF struct layouts verified via the kernel's embedded BTF: `cred` (0xb8),
  `k_itimer` (0x100), `cpu_timer` (0x50), `timerqueue_node` (0x20),
  `timerqueue_head` (0x10) — identical to `.28`/`.32` →
  `TIMER_ALLOC` 0x100, `CRED_ALLOC` 0xc0 unchanged.
- Offline disassembly of `posix_cpu_timer_del` confirmed the pre-fix
  implementation (single `pid_task()` + `lock_task_sighand()`, no
  `timer_lock_sighand()` retry loop or `disarm_timer()` path).

### KernelSU module symbol table

The bundled `kernelsu.ko` has 227 undefined symbols. All 227 resolve against
the Pro's extracted kallsyms. `exploit/payload/v2502_syms.txt` has 232
entries: those 227 imports plus five extras used by other KernelSU-Next
builds (`close_fd`, `full_name_hash`, `init_cred`,
`security_release_secctx`, `security_secid_to_secctx`). `init_cred` is
synthesized by the `track_throne` rewrite, so a clean `ko_patch` run reports
`PATCHED=228 MISSING=0`; the other four are unused by this `.ko`.

### Trace event IDs

Boot-assigned (not derivable offline). The runtime probe (`trace_ids.h`)
recovers them on first boot; the profile was back-filled to
`324`/`325`/`328`/`330` after the first successful on-device run.

## Status

**Verified 3/3 on the device from Shark.** Three separate cold boots on
2026-12-02 (Shizuku, **Root once**) on the target image completed with:

```
[bsp] notify clear attempt 1 ok=1
[bsp] notify head check 1 = 0
[bsp] module_notify_list head VERIFIED=0
PLANT_CRED_OK
MODULE_LOADED
[ksu] finit child exit=0
SELINUX_RESTORE_RC=0 state=Enforcing
KSUD_INSTALL_RC=0
MANAGER_CROWN_RC=0 CROWNED
SU_ID_RC=0
DONE
```

| Boot | Start | Result | Duration | Log |
| --- | --- | --- | --- | --- |
| 1 | 2026-12-02 01:49:30 | SUCCESS | 26.5 s | [log](logs/boot-1-20261202-014930.log) |
| 2 | 2026-12-02 01:54:04 | SUCCESS | 29.6 s | [log](logs/boot-2-20261202-015404.log) |
| 3 | 2026-12-02 01:58:51 | SUCCESS | 24.4 s | [log](logs/boot-3-20261202-015851.log) |

All three runs used the pre-merge runner (`libv2502.so` SHA-256
`2CD73CC2B677E2E2E58D3B992C62A4B3381295D1104C4EC9B15F64504B6C23D9`,
1,008,248 bytes). Merging the V2562 chain moved shared runner code, so the
committed runner builds to
`8614B7D4DA12948FAE352B6FA8B01595308B4659255EC4EE9CCD9E69DFFA8A5`
(1,008,256 bytes).

The merged runner was retested on 2026-12-05 from `android-build` run
[47534600363](https://github.com/kpgc10kai/Shark-en/actions/runs/47534600363)
(`74cffc6`, APK `2.5.25` code `1073`): **3/3 clean cold boots**, one run per
boot, no retries. Installed `libv2502.so` raw SHA-256
`d65eb3cff244a805e2fd80fe6e14a6cd2e7f0633f0a3b0d89de0c88a51344d5a`
(canonical `8614b7d4…`) matches the packaged APK and the checked-in library.
Logs: [retest gist](https://gist.github.com/HieuTrungMc/058e4846ebb160929a9b0d00feec884c).

A source rebuild from the 2.5.27 tree moves three panic line numbers by
+15/+29/+66 (the X300 Ultra additions shifted them) and changes nothing else.
This build therefore keeps shipping the tested `8614B7D4…` runner and
`runner-build.yml` pins that artifact instead of a rebuild, which is still
compiled in CI to prove it builds. Ship a rebuilt `libv2502.so` only after
V2502 cold-boot 3/3 is reported on the new hash.

The runner embeds the 8,044-byte LF form of
`exploit/payload/v2502_syms.txt`; `runner-build.yml` rebuilds it on Linux,
canonicalizes both files with `llvm-objcopy` (LLD does not keep
`.shstrtab` in a stable order), and requires a byte-for-byte match.

In all three runs the module was live as `kernelsv`, `su -c id` returned
`uid=0(root) ... context=u:r:ksu:s0`, SELinux was back to Enforcing, and
KernelSU Next opened with kernel version `33355`.

The `BOOT_REASON=kernel_panic` header in the logs is the previous shutdown's
held-zombie panic (the keeper deliberately does not reap the planted timer
zombie); it is not a run failure. Each run itself completed with
`RESULT=SUCCESS` and did not hang or reboot.

The chain does **not** replay KernelSU boot stages automatically. After root,
open KernelSU Next and soft reboot once; Vector, Zygisk and Mountify then all
come up. The earlier auto-replay was removed because it restarted zygote
before Vector had registered.

## Why this needs a separate chain

The Pro image uses a MediaTek kernel and its own vendor defence stack. The
stock Shark 6.12.58 chain does not fit:

| Shark 6.12.58 chain | X300 Pro |
| --- | --- |
| fake cred, then `ksud late-load` | `hooks_defend.ko` registers a `module_notify_list` COMING notifier that returns `-EPERM` before `parse_args()` |
| one zero write to the `sys_exit` tracepoint | `vr.ko` arms a `sys_exit` probe that kills the uid-0 child; its tracepoint `funcs` qword must be zeroed first |
| no module signature gate | 17.1.13.6 enables `sig_enforce`; the patched LKM is unsigned after `ko_patch`, so the byte at `sig_enforce - 7` is zeroed |
| no module-name blacklist | `module_blacklist` points at a vendor name; the LKM is renamed to `kernelsv` and the blacklist qword is cleared |
| `ksud` loads the manager LKM | the forged-cred child calls `finit_module` on a symbol-baked LKM with `allow_shell=1` |

The `module_notify_list` head is also cleared as a fallback, because the
vendor notifier is the last gate before `parse_args()`.

## Ladder

1. `vr.ko` tracepoint disarm: `[__tracepoint_sys_exit + 0x48] = 0`.
2. Forge the child's `cred->cap_effective` with the timer-UAF write until both
   `CAP_SYS_MODULE` and `CAP_BPF` are set.
3. Clear `sig_enforce` (the LKM signature is stripped by `ko_patch`).
4. Clear `module_blacklist` (the module is also renamed, so either alone is
   enough; both are kept because the vendor checks differ by boot stage).
5. Plant `uid/gid = 0` on the exec child; the child derives `fsuid/fsgid`
   with `setfsuid(0)` / `setfsgid(0)`.
6. `kptr_restrict = 0` and `perf_event_paranoid = 0`, so the child can read
   `hooks_defend`'s module section addresses.
7. SELinux permissive (`selinux_state.enforcing = 0`), opened last so every
   step above that can fail leaves the device enforcing.
8. Child loads the gatekill BPF program, reads `kprobe_table`, and the parent
   zeroes the load-module kprobe `pre_handler` fields.
9. Parent zeroes `module_notify_list + 0x40` (chain head).
10. Grandchild calls `finit_module(fd, "allow_shell=1")` on
    `/data/local/tmp/v2502-patched.ko`.
11. The plant stops as soon as `/proc/modules` shows `kernelsv` live. Shark's
    runner owns the rest: SELinux restore, `ksud install`, manager crowning,
    and manager launch.

The permissive window covers only steps 8-10. The uid-0 loader child restores
enforcing itself on every failure exit (bad handshake, `finit_module` refused,
leak-only run), because it is the only process holding root at that point; the
runner also reports and retries the restore when the plant never reports back.

The notifier-head write is verified, not trusted: the child reads
`module_notify_list + 0x40` back after each attempt and the parent retries
until it reads zero. A write that reports success can still miss; leaving the
head armed makes `finit_module` return `-EPERM`. The plant also falls back to
`uname()` for the release string if the runner passes an empty `CVE_KREL`, so
the patched vermagic always carries the exact running kernel.

The plant is one run per boot. A failed plant can leave a held timer zombie;
reaping it panics this kernel, so cold reboot before retrying.

## Constants (`g7dd0640b94c9-abogki583693127`)

```
TIMER_SITE              0xffffffc080517bec   do_timer_create+0xa8
TIMER_LOW21             0x117bec
TASK_SITE               0xffffffc0801f27c8   copy_process+0x13c
TASK_LOW21              0x1f27c8
CRED_LOW21              0x19b1fc             prepare_creds+0x28
SELINUX_STATE           0xffffffc0827d6520
ROOT_USER               0xffffffc082562958
INIT_USER_NS            0xffffffc0825626e0
INIT_GROUPS             0xffffffc082563e20
INIT_UCOUNTS            0xffffffc0825642f0
VR_TP_SYS_EXIT_FUNCS    0xffffffc0826e9428
SIG_ENFORCE             0xffffffc0827acaf0
MODULE_CERT_SIZE        0xffffffc0824e6000
MODULE_BLACKLIST        0xffffffc0827ac280
KPTR_RESTRICT           0xffffffc08254c218
PERF_EVENT_PARANOID     0xffffffc08253b75c
MODULE_NOTIFY_LIST      0xffffffc0825e7d28
MODULE_NOTIFY_HEAD_OFF  0x40
```

These values live in `exploit/src/kernel_profile.h` and are selected by exact
`uname -r`. The profile also carries the boot-assigned trace event IDs.

## Symbol table and LKM

`exploit/payload/v2502_syms.txt` is the Pro's own 232-entry kallsyms extract.
The bundled `.ko` imports 227 of those names; the five extras are `close_fd`,
`full_name_hash`, `init_cred`, `security_release_secctx`, and
`security_secid_to_secctx`. `ko_patch` synthesizes `init_cred` for the
`track_throne` rewrite, so a clean patch reports `PATCHED=228 MISSING=0` and
leaves zero unresolved imports.

`ko_patch` turns every matching `SHN_UNDEF` symbol into `SHN_ABS` at
`link_addr + slide`, rewrites the `track_throne` `init_cred` `ADRP+LDR` into
`ADRP+ADD`, NOPs the `setenforce` call, renames the module to `kernelsv`,
strips the trailing module signature, and sets the vermagic.

The bundled LKM is the official KernelSU-Next v3.4.2 android16-6.12 release
asset, unmodified:

```
exploit/payload/v2502_ksu.ko
500,656 bytes
md5     8f16f514631b603686f18cca8b499289
sha256  67c5d9e9026c52ff4c9b2e681aa81d1884160282ecef71bfa72f53e7a8c211e7
contains version 33355 (not 32680)
```

The upstream DDK builds it for `6.12.76-4k`; the target is
`6.12.58-android16-6-...-4k`. `ko_patch` rewrites the `.modinfo` vermagic to
the exact running release, and the ELF has an empty `__versions` section, so
the kernel performs no symbol-CRC check. All 227 imports resolve by name
against this kernel. See [`LKM-PROVENANCE.md`](LKM-PROVENANCE.md) for the
pinned source tag, build recipe, license/source offer, and the full
`finit_module` rationale.

A host-side patch (the test used slide `0x1239a00000`) produces a
582,098-byte module with `PATCHED=228 MISSING=0`, zero undefined symbols, and
vermagic `6.12.58-android16-6-g7dd0640b94c9-abogki583693127-4k SMP preempt
mod_unload modversions aarch64`.

## Integration points

- New feature `v2502` in `exploit/rust-kplant` -> `libv2502.so`.
- `PROFILE_BY_RELEASE` maps the exact release to `ExploitKind.CVE61258_X300PRO`.
- The UI forces `KernelSU Next` (`com.rifsxd.ksunext`) and hides Oplus-only
  toggles, SUSFS, and manager switching.
- The runner stages the LKM and symbol table under `/data/local/tmp`, sets
  `CVE_KSU_*`, and passes `fast manager=<pkg>` to the plant.
- The Rust runner waits for `PLANT_CRED_OK`, then `/proc/modules` `kernelsv`.
- After the module is live it restores SELinux, runs `ksud install`, rewrites
  `/data/system/packages.list` to raise the crowning event, and launches the
  manager.
- It deliberately does **not** replay `post-fs-data` / `services` /
  `boot-completed`. The installed NyaZygisk/Vector/Mountify modules drive
  their own zygote state; replaying the stages in a live boot restarts zygote
  before Vector has registered, leaving Vector unloaded. Use the manual soft
  reboot (or Shark's own switch) instead.
- The grant store stays at `/data/adb/ksu/.allowlist`: this chain's finit
  cred is uid/fsuid 0, so the store is reachable without relocating it.

## Test checklist

1. Cold boot with KernelSU-Next installed (`com.rifsxd.ksunext`), no other
   KernelSU manager loaded.
2. Start Shizuku, open Shark, confirm the profile is
   `CVE-2026-98260-6.12.58-vivoX300Pro` and the manager is KernelSU Next.
3. Tap **Root once**. Expected key lines:
   ```
   V2502_PAYLOAD ko=500656 bytes syms=8276 bytes
   PLANT_CRED_OK
   PLANT_OK: caps ready (enforce=Permissive, gate wipe + direct finit running)
   MODULE_LOADED
   KSUD_INSTALL_RC=0
   SELINUX_RESTORE_RC=0 state=Enforcing
   MANAGER_CROWN_RC=0 CROWNED
   SU_ID_RC=0
   DONE
   ```
4. Open KernelSU-Next, then **soft reboot once** (or enable Shark's
   "Soft reboot after rooting"). The chain does not replay boot stages by
   itself; the manual soft reboot is what activates Vector, Zygisk and the
   module mounts.
5. In KernelSU-Next: kernel version `33355`, `su -c id` shows `u:r:ksu:s0`,
   re-grant the apps (the allowlist is manager-specific), and check modules.
6. If the plant fails, cold reboot before retrying; do not rerun in the same
   boot.

## Origin

- Device: vivo X300 Pro (PD2502 / V2502A), MediaTek, bootloader locked,
  SELinux Enforcing.
- Image: `PD2502_A_17.1.13.6.W10`, kernel
  `6.12.58-android16-6-g7dd0640b94c9-abogki583693127-4k`.
- Standalone chain: `x300p_timer`, verified from Shizuku as uid 2000.
- Manager: KernelSU-Next v3.4.2 (`com.rifsxd.ksunext`).

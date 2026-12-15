# Shark-en work queue

Active test-build index (run, SHA, version per device): `docs/test-builds.md`.

Own-side tasks only. Pick the first executable item; do not end a patrol with
only a status report while an item below is executable.

## Current stable

**2.6.0** — OnePlus 16 (PYB110) .301 / CVE-2026-99491. APK SHA-256
`891F9D994A1D2462914DD68E7AE67A4A1CAAB46F1BE885714582F8424BDB7C20`, versionCode 20600.
Previously stable: 2.5.27 (Redmi K80 stable-gate fix); 2.5.26 (vivo X300 Ultra V2562); 2.5.25 (profile identity); 2.5.24 (Redmi Note 14 4G).

OnePlus 12 6.1 profile: 3/3 clean boots on 9032; included in the stable
supported table (no new version/tag required; the profile is already in 2.5.24).

## Open PRs

None.

## Post-merge gates

- **#122 CVE61157 manager gate** — resolved. Official FinaSU 1.8.3 ships
  `lib/arm64/libksud.so`; the stage now tries `libsud.so` then `libksud.so`
  and falls back to `/data/app` when `pm path` is empty. 3/3 clean boots on the
  OP12 6.1.157 chain selected `libksud.so`, reported `ksud 1.8.3 (uapi: 6)`,
  loaded late-load and started the FinaSU manager. #122 closed as completed.

- **#108 vivo X300 Ultra all-manager support** — merged as `75295e3`. V2502 is
  not rebuilt: the build ships the tested `8614B7D4…` runner and CI pins that
  artifact, while still compiling the post-merge source. V2502 was retested
  3/3 on `8614B7D4…` (run 47534600363, logs in
  `ports/v2502/README.md`); do not ship a rebuilt `libv2502.so` until 3/3 is
  reported on the new hash. V2562 remains the tested route.

## Active test builds
  verified in the APK. Root/module reached `RESULT=SUCCESS`, but the device hit
  a post-run SELinux-context crash; testing stopped pending clean policy.
- **#74 OnePlus Pad Go 2** — `padgo2-6.1.157`, BTF `k_itimer.it=0x78`. Build
  2.5.17-exp / 9026 (`47E4F5AA...`) with `-o-` match; run 1 validated, two more
  clean boots with full logs requested.
  distinct from OP12. Test `46867978735` posted.
  `46868820903`; 1/3 success (KernelSU Working), two more clean boots + logs requested.
- **#85 POCO M8 Pro 5G (OS3.0.308)** — released as **2.5.21** after 3/3
  clean boots; no longer a test build. See `ports/flourite-308-61157/README.md`.
- **#76 / #41 Redmi Note 14 Pro 5G** — note14pro profile, test `46772464213`
  posted; exact boot SHA still needed from #41's tester.

## Blocked / waiting on external input



- **#96 Redmi Note 15 Pro 4G (charoite)** — closed 2026-12-06 as a new-device request under the current policy; no triage or profile work.

- **#106 OPPO Find X9 Pro (PLG110)** — closed 2026-12-06 after the reporter
  switched from KernelSU Next 3.4.2 to official KernelSU 3.3.1. The clean
  cold-boot log then showed `LATE_LOAD_RC=0`, `MODULE_LOADED`,
  `RESULT=SUCCESS`; ReZygisk and Vector-SR mounted. No code change was needed.




- **#93 OPPO Reno14 F 5G (CPH2743)** — closed 2026-12-06 as a new-device request under the current policy; no triage or profile work.

- **#90 HONOR Magic7 Pro (PTP-N49)** — kernel 6.6.118-android15-8-gc901ea41aa32-ab15981388-4k maps to CVE66118; 1 success reported, no Logs. Security patch + full uname + 2 more clean boots requested.
- **#91 Realme P4x 5G (RMX5108)** — kernel 6.1.157-android14-11-o-g3d06d91724c unmapped; full template/firmware/OTA/logs requested.



- **Honor Magic 7 Pro (Telegram lead)** — KernelSU-Next history shows CVE-2026-98260-6.6.118 successes, but exact uname -r, firmware, full logs and 3 separate cold boots are missing. Not stable.


- **#81 Xiaomi 15 (dada)** — 3/3 on stable 2.5.17, released as 2.5.18; closed. POCO C75 remains separate.
  older `16.0.5.1301` must not be used.
- **#26 iQOO 15 / X300 Ultra** — closed 2026-12-06; no 1/3 or 2/3 success was reported. Remains unsupported; no stable or partial-success claim.

- **#69 Xiaomi Pad Mini** — 48-hour closure on 2026-12-06; no reply and no 3/3 result after the 2.5.22-exp / 9025 test build. Remains unsupported/experimental; not listed as partial success.
- **#24 Xiaomi Pad 8** — closed 2026-12-06 after the 48-hour no-reply window; 1/3 result remains in README's Experimental devices with partial success as unstable/self-risk.
- **PR #68 Find X9** — merged (`2019d9c`); own OPG07 boot image, 3/3 logs, lib SHA verified. Released as 2.5.19.

## Recently closed`n`n- **#132 Redmi Note 15 4G** — closed 2026-12-10 as a new-device request; no support.
- **#84 POCO F7** — 3/3, released as 2.5.22.

- **#39 Xiaomi 14T Pro** — 3/3, released as 2.5.17.
- **#85 POCO M8 Pro 5G (flourite OS3.0.308)** — 3/3, released as 2.5.21.
- **#78 Redmi Note 15 Pro 5G** — 3/3, released as 2.5.16.
- **#42 REDMAGIC 12 Pro** — released as 2.5.15.
- **#58 vivo X300 Pro PR** — merged, released as 2.5.13. Merged runner retested 3/3 on 2026-12-05 (run `47534600363`, canonical `8614b7d4…`); no pending retest.
- **#45 Lenovo / #51 vivo X300 / #54 OPPO A6 5G / #56 / #62 / #63** — closed
  after failed or unsupported testing.

## OP16 gbl-root-hawi (2026-12-09)

- Full 22-byte loader patch and bootstate-only (0x23474/0x248E8/0x24A10) both
  end in `init_user0_failed` (`misc`: `--prompt_and_wipe_data
  --reason=init_user0_failed`).
- Fastboot-only (0x6AA4 `CBZ -> B`) boots Android normally with
  `verifiedbootstate=orange`, `flash.locked=0`, `vbmeta.device_state=unlocked`.
- Therefore the bootstate group alone breaks userdata initialization; ADRL,
  warning suppression and the fastboot branch are not required for that
  failure. FBE key derivation is the leading mechanism but is not directly
  logged yet.
- Active state: full hawi `uefisecapp/qmcs/persist` with the 22-byte
  `boot.efi`; Android boots `green/locked` and Key Attestation reports
  `T=TEE`. Physical fastboot is still `unlocked: yes`; BL was not re-locked.
  Keymaster is stock; userdata was recreated under this bootstate.
- Failure captures: `gbl-failure-capture/20261209-204608`,
  `gbl-failure-capture/20261209-210153`. Test package:
  `op16-gbl301-fastboot-only`.
- Individual bootstate edits: `0x23474` alone boots; `0x248E8`
  alone and `0x24A10` alone both reproduce `init_user0_failed`. B/C force the
  final bootstate to 0/locked, while A does not. This isolates the final
  bootstate value/sink as the userdata-breaking change. FBE key derivation is
  still the leading mechanism, without a direct key log.

- ADRL-only (`0x2A804..0x2A80A`) boots Android with
  `ro.boot.vbmeta.device_state=locked` while `verifiedbootstate=orange` and
  `flash.locked=0`; FBE/userdata remains intact. This is a partial, property
  level spoof only, not a Strong Integrity solution.

- ADRL+fastboot (`0x2A804..0x2A80A` + `0x6AA4`) boots normally
  with `vbmeta.device_state=locked`, `verifiedbootstate=orange`,
  `flash.locked=0`; no `init_user0_failed`. Useful partial-spoof plus stock
  fastboot build, still not Strong Integrity.




### hawi full bootstate spoof: success

- Full 22-byte boot.efi + **Skyward Recovery UI の手動 Format Data** で
  Android が起動。`mke2fs` を shell から叩く方式は feature 不足で失敗した。
- 起動後: `verifiedbootstate=green`, `flash.locked=1`,
  `vbmeta.device_state=locked`。
- Key Attestation 2.0.3: **Bootloader is locked**, certificate chain `T=TEE`,
  manufacturer OnePlus。TEE/KeyMaster まで locked に見えている。
- 物理 fastboot は `unlocked: yes` のまま。これは TEE attestation spoof で、
  物理再ロックではない。
- 現在の userdata は full hawi の bootstate で作成済み。boot.efi を別構成に
  変えると FBE が壊れるため、full hawi を維持する。
- 詳細: `docs/op16-gbl-bootstate-fbe.md`
### hawi Superfastboot: OEM unlock commands

- BDS was rebuilt from `gbl_root_hawi/submodules/uefi` with:
  `flashing get_unlock_ability` and `oem oem-unlock-toggle` registered.
- Tested in hawi Superfastboot on the unlocked OP16:
  - `fastboot flashing get_unlock_ability` -> `get_unlock_ability: 1`
  - `fastboot oem oem-unlock-toggle` -> OKAY
  - get_unlock_ability again -> 1 (FRP already enabled)
- qmcs images: unlock-test `A03E8A8D...`; first command test
  `FB2587D3...`. Old qmcs and FRP backed up under `bds-test-backup/`:
  qmcs `1EBF38EA...`, FRP `70E58739...`.
- `flashing unlock` handler added to hawi FastbootLib. It reads the
  DeviceInfo blob through `QCOM_VERIFIEDBOOT_PROTOCOL.VBRwDeviceState`
  (READ_CONFIG), checks the magic, and writes `is_unlocked=1` only when
  currently locked. Tested on the unlocked OP16:
  `fastboot flashing unlock` -> `FAILED (remote: 'Device already unlocked')`.
- qmcs test image: `A03E8A8D9AD3C11B17F889EF6A731A152EFADCA2E7A283D369728204DD9E21F4`.
  Android still boots with data intact; no format.
- Real locked-BL unlock remains untested; TEE acceptance is still unknown.
- hawi source for the unlock commands is pushed as branch
  `feat/fastboot-unlock-commands` (commit `fb63c56`), not merged to `main`.
  Files: `FastbootCmds.c`, `DeviceInfoBlob.h`.
- #127 root cause: V2514 used the V2562 engine (`6.12.58-android16-6-g09eda8c8505a-ab15950084-4k`). Kernel log shows `rb_erase / timerqueue_del` NULL deref and `kernel_panic`. Added a device gate so the V2562 profile resolves to `UNSUPPORTED` unless Build identity contains `V2562` (`07be199`). V2514 remains unsupported; no retry. #127 closed as not planned after the gate landed.
- #123: both `kunzite` kernel strings map to the generic CVE66118 entry; the engine is not for the Redmi Note 15 5G. Added a build-identity block so `kunzite` resolves to `UNSUPPORTED` before profile selection (`8b5f572`). Issue left open; no kunzite support promised.
- Locked-BL `flashing unlock` test plan:
  `docs/hawi-fastboot-unlock-testplan.md` (artifacts, stop conditions, no
  `flashing lock`).
- FinaSU OP12 runner committed: `libk61157.so` SHA-256
  `82C0C44010175608572981EB4CF9621D5BECBDD607D578FF40FC998F9A3AA2D3`,
  built with `IC_PROFILE_OP12_61157` and `PYB110_MANAGER_PKG` support
  (`4101eb6`).
- hawi mode1 port target: install the QCOM_VERIFIEDBOOT_PROTOCOL hook in
  `QcomModulePkg/Application/LinuxLoader/LinuxLoader.c` before
  `FastbootInitialize()` and before the default `boot.efi` `LoadImage`.
  READ_CONFIG clears is_unlocked/is_unlock_critical; WRITE_CONFIG and
  WRITE_RPMB_BOOT_INFO are swallowed. This is the same read-only overlay +
  write-swallow design as gbl-chainload mode1, and is preferred over the
  unsafe branch patch at stock ABL `0x1EE90`.
- Mode-1 hook implemented in `VbFakeLock.c`: BDS installs it after
  `SfbInitializeText()` and before the default `boot.efi` / fastboot.
  READ_CONFIG clears is_unlocked/is_unlock_critical; WRITE_CONFIG returns
  success without writing. Test qmcs:
  `qmcs-bds-mode1.img` SHA-256
  `4ED0A2F2F0A8A4CCEFC26434A45A7F67A503224B4C0C74D6690473C4C6A8DA3A`.
- PR #133 `feat(v2562): root the X300 Ultra on 17.1.7.6 with every manager`
  (neyako): checks `assemble-debug`, `rust-runners`, `apk-lib` all SUCCESS;
  mergeable. Adds the 17.1.7.6 V2562 profile, CVE-2026-99491 plant, FinaSU
  module and per-build symbol tables. Not merged; needs maintainer review.
  App diff: V2562 label -> CVE-2026-99491 and one new kernel map
  `6.12.58-android16-6-ga0924fec0959-ab16880834-4k`; it does not remove
  the V2562/kunzite gates. CI checks pass.
- #134 Redmi Note 14 Pro 5G (`note14pro`, supported profile): stage script
  creation fails before plant with `errno=13` (`create ksu_stage.sh failed`).
  Needs app versionCode, full clean-boot log and manager state; `needs-info`.
  Current source already falls back to `g_stage_inline` when the temp file
  cannot be created; the #134 log lacks the `using inline script` line,
  so that run was likely an older native library. Waiting for versionCode.
- #123 kunzite HyperOS 4: refused; new device support remains closed, no
  kunzite profile planned.
### Physical BL lock experiment: gate

- hawi boot path is `Stock UEFI -> patched UefiSecApp -> BDS -> boot.efi`.
  A physical `flashing lock` enables AVB verification of UefiSecApp; the
  patched image is not stock-signed, so BDS/Superfastboot cannot be assumed to
  run after a real lock.
- If stock UefiSecApp/qmcs/persist are restored before locking, the device can
  boot stock, but there is no hawi path left to issue `flashing unlock`.
- Therefore a physical lock cannot test hawi's `flashing unlock` unless a
  pre-lock exploit can load unsigned EFI while locked. That is a separate
  research problem.
- Prerequisites if it is ever attempted: full critical-partition raw backups,
  stock restore images, EDL/firehose access, data-wipe acceptance, and a spare
  device. Do not lock the current test unit without them.
### mode1 test result (2026-12-10)

- qmcs `4ED0A2F2...` with `VbFakeLock` installed. Android booted normally,
  `/data` intact, `verifiedbootstate=green`, `flash.locked=1`,
  `vbmeta.device_state=locked`.
- In stock FastBoot Mode: `getvar unlocked -> no`,
  `get_unlock_ability -> 1`; `fastboot flashing unlock` produced the real
  "By unlocking the bootloader..." warning screen with
  `DO NOT UNLOCK THE BOOTLOADER` selected.
- Cancelled with Power; no DeviceInfo write observed, data remained. The
  physical BL was not re-locked; mode1 is a read overlay + write swallow.
- Not tested: confirming UNLOCK (write swallow) and any wipe/RPMB side effect.
- UefiSecApp static audit: `uefisecapp.img` is a 192,512-byte AArch64
  ELF with no AVB footer, no PE certificate and no section headers;
  `uefi_a.img` is also ELF with no readable verification strings. No embedded
  signature, but external XBL/UEFI verification is still undetermined. Do not
  physical-lock the test unit yet.
- Lock-readiness prerequisite: keep a stock UefiSecApp on the inactive slot,
  verify the stock slot boots, and confirm the bootloader can fall back to it
  before any physical `flashing lock`. XBL contains generic Secure Boot /
  segment-hash strings but no readable `uefisecapp` verification path, so
  external UefiSecApp verification remains unproven.
- qc-hawi XDA-equivalent unlock design:
  `docs/op16-qc-hawi-unlock-flow.md` (UefiSecApp + qmcs + Superfastboot +
  keymaster RPMB patch; six gates, recovery/stop conditions).
- OP16 mode2-inspired unlock design:
  `docs/op16-mode2-inspired-unlock-design.md`. Cached stock ABL on qmcs for
  stock UnlockMenu; keymaster TA patch for actual RPMB unlock; no command
  continuity across fastboot servers.
- #123 third-party kunzite claim on HyperOS 4: noted, but policy unchanged.
  kunzite remains unsupported; gate stays; self-risk only.
- PR #133 remains MERGEABLE / CLEAN with all three checks SUCCESS; no merge
  performed.- #135 Xiaomi 18 Pro (Hongkong) closed as not planned per README policy.
- OP16 stock restore: critical partitions verified stock, then rebooted; unit is
  offline and waiting for boot/ADB. BL lock not executed.- oplusreserve1 backups differ: 20261120 SHA 8442DB4A..., 20261207 unit2
  24A7E0EF..., 112,893 differing bytes around 4.35 MB / 5.43 MB. Candidate
  DeepTest/unlock record region; need provenance (which dump was approved).
  No device write performed.- OTA unaffected-partition baselines (stock .301):
  uefi 3C5A5E3C..., android_esp B925EB10..., uefisecapp C751F54A...,
  keymaster ACFBE07B... . Current device hashes still need temp root;
  persist/frp/misc/oplusreserve1 are stateful and not hash-comparable.- Added `docs/op16-301-stock-restore-manifest.md` with OTA A/B hashes and
  the non-OTA qmcs/persist baselines.- gbl_root_hawi BLTools integration confirmed: `BLTools.inf` is in
  `AndroidToolsPkg.dsc`, `SuperFbText.c` has the "BL Tools" menu entry, and
  `bl_flasher.sh` installs `tools/BLTools.efi`. The write path is real; the
  remaining uncertainties are locked BDS execution and TEE write acceptance.- hawi unlocked test: 2号機 (SM8975, slot b) boots BDS; Android Tools >
  BL Tools reads `Unlock:on Crit:on`. No write performed. Next gate is the
  physically relocked run, then `Unlock Device` write.- PMA110 17.0.2.300 K61269 profile: code + native lib + signed 2.6.1 APK
  built; not device-tested.
- #139 Xiaomi 17T success report: no action needed; left open.- OP16 guard observation (2026-12-11): `oplus_secure_guard_new` loaded,
  refcnt 0, no oplus kprobe_events/events; loaded but idle on this boot.
- PMA110 2.6.1 APK hash 048C98DB... unchanged; no device test yet.- Backup helper repo published: https://github.com/kpgc10kai/android-partition-backup
  (public; by-name backup excluding userdata/cache/sd*, verify, PC pull).- qc-hawi customloader repo renamed to `qc-hawi-customloader-op16`
  (English README default, OP16 description/notes).- OP16 toolkit repaired: generic 30 MiB qmcs removed from the package;
  `qmcs-op16-152.img` is a demura-preserving 128 MiB FAT16 image.
  Added compose_qmcs.py, optional .152 patch11 ABL/boot artifacts, and
  regenerated checksums. Package: `op16-toolkit-20261212.zip`
  SHA-256 D411664C7C6FA77569D65C84AD068881C9565545E3D727593916A32A14EA79C8.
  Still not device-tested; qmcs build must match the target (the bundled image
  is .301, not .152).- 2.6.1 split build: stable (OP15 g5fd, PMA110 gated Unsupported)
  SHA-256 A972E482200D243FF4BB2D24678575ED253593A276BDF2C16C2C7F04132B0996;
  experimental 2.6.1-exp (PMA110 gb1d enabled)
  SHA-256 55991D23D730B865F4E0AE8DA1176C6CF1B7AB42397288368137D4FD9AB32E18.- #122 OP12 test APK rebuilt from current libk61157.so with `op12-6.1.157`
  profile: 2.6.1-op12 / 20603, SHA-256
  EF3764F01B59860726F9E56363A3F52C2BB2750E30CF5DB9EDD9708C28DB98A4.
  Awaiting 3/3 clean-boot logs; FinaSU selectable; no support promise.- PR #133 merged as `7680abd` (squash): X300 Ultra 17.1.7.6,
  CVE-2026-99491, seven managers; CI assemble-debug / rust-runners / apk-lib
  all SUCCESS. Branch deleted.- Shark-en 2.6.1 released: https://github.com/kpgc10kai/Shark-en/releases/tag/v2.6.1
  asset Shark-en_2.6.1.apk, SHA-256
  E1CBCF06A3EBAF7316C8DE36127EB559E45B53FEAC6B185FC98D175B033E40A1.
  Includes PR #133 V2562 17.1.7.6; PMA110 .300 stays experimental/disabled.## Rules

- Tester-facing comments: request/result only. Put technical analysis in docs/workqueue, not in the Issue.\n- When new evidence changes the ask, update the existing comment or state what changed; never append a contradictory conclusion.\n- Before replying to a device/kernel issue, complete the trace in
  `docs/profile-triage.md` (kernel -> enum -> gate -> runtime result).
- Verify profile identity (kernel string, Image SHA-256 and derived offsets/sites/symbols), not model name or region. Region/model aliases with the same verified image may share a profile; different builds need their own boot image check.
- Do not rely on a requester-provided link alone: resolve the exact OTA/boot image from an independent official or mirror source and verify its hash and kernel string before use.
- Stable requires 3/3 separate clean boots, one One-click per boot, no reboot,
  no post-run crash.
- Test builds are experimental pre-release APK assets and Actions artifacts, never stable Releases. Never mark them Latest.
- Reply to Issues with the required information only.
- If the current engine has no realistic path to stable support, close the request as not planned (cannot support) with the reason; reopen only for a new primitive or changed firmware.
- Close an issue when 48 hours have passed since its last comment, whoever
  wrote it; reopen only with the requested data.
- New device/kernel support requests are closed immediately. No new profiles beyond the already-registered issues; future kernel updates are limited to OnePlus 12, OnePlus 13, OnePlus 15, OnePlus 16, and Find X9 Ultra. Requests sent via Telegram are ignored and deleted.
































































































## #148 Redmi Note 15 4G (spinel) — plant misses

- Kernel 6.12.69-android16-6-g0a1dc0413ec7-ab16271006-4k.
- Shark-en 2.6.1 / KernelSU 3.3.1.
- Test 2: PROBE_OK, fake-cred failed, plant1 burst hit=0.
- Test 3: PROBE_OK, fake-cred succeeded, selinux failed on the second
  plant1 burst, hit=0 after ~3.2s.
- Same kernel profile in both runs; not a profile mismatch.
- plant1 waits up to 30s for the victim page to be reallocated; on a
  miss it holds the zombie and exits. A blind in-boot retry is unsafe
  because the stale node is still held.
- Next: review whether the spray can be re-armed after a miss, or whether
  the test gate should report this as a timing limitation.

## OTA snapshot space (2026-12-13)

- Skyward full OTA now reaches `update_engine_sideload` PreparePartitions.
- Stop point: `Cannot create update snapshots: No space left on device`,
  then `ErrorCode::kNotEnoughSpace (60)`.
- AOSP source path:
  `dynamic_partition_control_android.cc` ->
  `CheckSuperPartitionAllocatableSpace`.
- Next: capture the full Skyward engine log with the space/free lines,
  compare the snapshot required size with OPPO's local-update log.
- Do not retry on device until that comparison is done.

## COW space numbers (2026-12-14)

OPPO local updater, 15 COW partitions:

```text
sum cow partition size   5.38 GiB
sum cow file size        6.16 GiB
initial free for COW     5,778,640,896 bytes
```

Skyward's `--clear` removed `_b` partitions but left `_b-cow`
partitions in the cow group, consuming that free space. Fix: clear
`*_b-cow` as well before the OTA. Next device test must confirm the free
space after clearing.

## v0.1.1 boots stock recovery (2026-12-14)

Tester flashed v0.1.1 and `fastboot reboot recovery` entered stock
recovery; AERA worked. Suspects, in order:

1. `current-slot` is B but only `vendor_boot_a` was flashed.
2. `fastboot flash vendor_boot` without `_a` / `_b`.
3. vendor_boot rejected and the bootloader fell back to stock recovery.

Waiting for the tester's actual flash command, `getvar current-slot`,
model/build, and the image hash. Do not change the release yet.

## PR #157 (2026-12-14)

vivo X300 Pro V2502A / OriginOS 17.1.13.12 profile, 3939 additions.
High priority, keep open for review.

```text
apk-lib        pass
rust-runners   pass
assemble-debug fail: MavenRepo disabled while resolving
               org.bouncycastle:bcutil-jdk18on:[1.80,1.81)
```

CI comment asks for a re-run; no merge decision yet.

## #151 (2026-12-14)

Closed and locked (off-topic) after the banking-app thread drifted
away from the device report. No support is promised.

## Cred-gate lesson (2026-12-14)

The PMA110 `euid==0` gate used the pre-setuid snapshot. The child had
already reached `resuid=0/0/0` after setuid(0). This is recorded in
`docs/cred-gate-lessons.md` with the report contract, a table test for the
gate, and the release-matrix requirement.

Shipped test build: `2.6.1-exp-cred` (20603), SHA-256
`B771EFEB524813F4790D29B7D9ED462D3EDE0D7F07AB8448A5DB03EF7AF11582`.

## PR #157 CI green (2026-12-14)

Latest run 49238999519 / 49238999523:

```text
apk-lib         pass
rust-runners    pass
assemble-debug  pass
mergeStateStatus CLEAN
```

Keep open for review; no merge decision yet.

## Patrol (2026-12-14 20:00 UTC+9)

- #160 `Nothing happens`: no device/log details; commented requesting exact
  model, uname, fingerprint, app build, manager/backend and clean-boot log;
  labeled needs-info.
- #161 Redmi Turbo 4 (rodin): existing supported device, not a new-device
  request; commented requesting fingerprint/device ID, app build and
  region/firmware history; labeled needs-info.
- #149 POCO F7 Ultra (miro): new-device request; closed as not planned with
  README policy comment. Previous one-off exception is not continued.
- #158 PMA110 tester: paused at our request (own CPH2841 verification).
- #159, #148: leave needs-info. #152 feature request left open. #157 PR is
  mergeable/CLEAN; keep for review.

## Shark-en CPH2841 write primitive (2026-12-14)

- Built `2.6.1-exp-extra` (20609), SHA-256
  `2FE941E8C16A696F040DA5F4B8EE0033D2343386685CC3C1435E4098C1E92B32`.
- Fake-cred retry was made best-effort after the first success.
- With `oplus_secure_guard_new` unloaded and KASLR verified against root
  kallsyms (`selinux_state` profile+slide exactly matched actual), the
  native plant still left `enforce=1` after three selinux writes and
  `caps=0` after fake-cred writes. So guard is not the primary blocker; the
  write itself is not landing. Next: validate the timer-UAF write primitive
  independently of cred/SELinux.

## BTF/kernel-field verification (2026-12-14)

CPH2841 BTF confirms the timer/cred profile offsets are correct:
`k_itimer.it=0x78`, `task_struct.cred=0x900`, `cred` UID/caps layout.
Even with `oplus_secure_guard_new` blacklisted and no root, the native
plant still leaves `selinux_state.enforcing=1` after three write
attempts; the remaining issue is the timer-UAF write landing/reclaim, not
profile offsets, guard, SELinux policy, or KASLR.

## CPH2841 98260 public-check (2026-12-14 21:30)

- Both gb1d (.300) and g5fd boot images say vulnerable YES in timer-extract.
- Public TimerRoot on gb1d does NOT land the cred write; child exits 3 at wake
  (`uid=2000`); `resuid=0/0/0` was memset report data, not post-setuid.
- guardless and guardless+init_off tests also failed; exit_itimers and
  posix_cpu_timers_exit are identical to g5fd.
- Device restored to stock boot/init_boot; no root.
- Next: controlled g5fd run to see whether .300 has a runtime/kernel
  mitigation outside the extractor checks; do not flash further without a
  single-variable plan.

## 98260 CPH .300 mitigations (2026-12-14)

- gb1d `begin_new_exec` calls `posix_cpu_timers_exit` before
  `unshare_files`/`set_mm_exe_file`/`exec_task_namespaces`:
  `cleanup_first=true`. g5fd is `cleanup_first=false`.
- `timer-extract` still reports vulnerable because `posix_cpu_timer_del`
  leaves the node on NULL; that code is unchanged from g5fd, but the known
  exec-failure trigger is blocked by the early cleanup. Public TimerRoot and
  Shark-en both fail to land writes on .300.
- Conclusion: .300 is mitigated for this exploit chain; no 98260 temp root on
  CPH .300. Do not keep iterating vendor guard/profile/boot changes.
- 98260 remained unusable; 99491 became the working path (below). The options were old vulnerable firmware (rollback)
  or a different vulnerability; 99491 is not applicable to this device.

## 99491 (Wacom HID) success on CPH .300 (2026-12-14)

- CPH gb1d profile + CPH kallsyms table + fsnotify_destroy_group fix.
- workdir must be 0777 (fsuid 0, no CAP_DAC_OVERRIDE).
- OPPO guard `oplus_secure_guard_new` recognized; kprobes wiped.
- KernelSU LKM loaded; manager Working; ADB Root + ksud install.
- root verified: `uid=0`, `u:r:ksu:s0`, Enforcing.
- Remaining: integrate into Shark-en app (gb1d -> 99491, not 98260).


## CPH2841 engine / 99491 integration (2026-12-14 22:30)

- Added native feature `cph2841` (source `CPH2841_plant.c`) on top of the
  V2562 99491 plant; source uses CPH gb1d link addresses, CPH syms, OPPO
  `oplus_secure_guard_new` handling, and CPH-specific profile checks.
- Added `payload/cph2841_syms_all.txt` (V2562 table + fsnotify_destroy_group).
- Rust `cph2841` feature: CPH syms, staging dir 0777, POST_CMD runs
  `ksud install; ksud feature set adb_root 1` from the fake-cred agent, and
  CPH post-load uses normal `su` instead of the vivo ksud-only path.
- App: `ExploitKind.CPH2841`, gb1d -> CPH2841, `libcph2841.so`,
  KernelSU default, KernelSU Next allowed for the PMA110 tester; CPH engine
  excluded from SUSFS/universal paths.
- Built signed release APK:
  `Shark-en_2.6.1-exp-cph2841_20610.apk`
  SHA-256 `246598314de9fd5c41c9e0328321f68f6025c589b60b0569b4a8864e673e3531`
  Release: https://github.com/kpgc10kai/Shark-en/releases/tag/exp-20610-cph2841
- Posted PMA110 test request on #158 (comment 7700481709).
- CI `runner-build.yml` updated locally to build/check `cph2841`.
- Pending: PMA110 tester result; clean-boot CPH app test (app-level CPH2841
  engine not yet exercised on device); CI workflow change not pushed.

## CPH2841 app clean-boot test (2026-12-14 22:36)

Tested `Shark-en_2.6.1-exp-cph2841_20610.apk` on CPH2841 after a stock cold boot.

- Shizuku 13.6 start requires executing the APK's
  `lib/arm64/libshizuku.so` (the old start.sh is gone).
- App showed `Exploit: CVE-2026-99491-6.12.69 CPH2841`, manager KernelSU,
  and one-click root.
- Plant log: `PLANT_CRED_OK`, guard wipe, `finit rc=0`, `load rc=0`,
  manager launched.
- Post-load failed as shell: `SU_WAIT_TIMEOUT`, `KSUD_INSTALL_RC=-1`
  (permission), all `finish_manager` commands denied. KernelSU module was
  live and manager showed Working [Jailbreak mode].
- Toggling the KernelSU manager ADB Root off/on restarted adbd and yielded
  `uid=0`, `u:r:ksu:s0`, `/system/bin/su`, feature `adb_root=1`.
- Conclusion: app-level 99491 module load + manager working is verified on
  clean boot; automatic userspace/ADB-Root handoff is not. Next: make CPH
  post-load not depend on a shell-visible su (or prompt/toggle ADB Root
  automatically), then repeat clean boot.
- PMA110 note added on #158 (comment 7700722524).

## CPH2841 Next / V2562 post-load reference (2026-12-14 22:55)

- Ported V2562's `vivo_allowlist_prepare/probe` and `vivo_su` path to
  `cph2841` when manager is KernelSU Next (`CPH_NEXT_SU`).
- Built 20611 (`2.6.1-exp-cph2841`, SHA-256
  `361ce74597b504a291e640ca7bf81dff94dc488d55da94daf823f2710fa7f794`,
  release `exp-20611-cph2841-next`).
- CPH Next 3.4.2 test: 99491+LKM load succeeded, manager Working, but
  `ksud debug su` and `ksud profile set` are manager-gated (EPERM); allowlist
  migration failed. Next manager ADB Root toggle manually yields root.
- CPH KernelSU 3.3.2 has no `profile set`; `vivo_su` also EPERM. euid/uid
  direct zero patch works (uid=0) but post-exec CapEff=0 and adbd restart
  property/kill are denied; LOAD_DOMAIN=u:r:ksu:s0 alone does not permit
  ksuctl. So V2562's profile does not give a direct CPH automation path.
- PMA110 Next tester given 20611; awaiting result.
- Current CPH state: Next LKM loaded, ADB Root enabled, uid=0 u:r:ksu:s0,
  Enforcing; boot stock.

## CPH2841 Next clean-boot automation success (2026-12-14 23:10)

- 20612 (`2.6.1-exp-cph2841`, versionCode 20612) tested from a stock
  cold boot with KernelSU Next 3.4.2.
- The fake-cred agent is patched to uid/euid 0 (ROOT_EUID) before module
  load; it migrates `/data/adb/ksu/.allowlist` to `/data/local/tmp/.ksu`,
  symlinks it, and runs Next's `ksud profile set` as uid 0.
- Result: `KSUD_INSTALL_RC=0`, `ALLOWLIST_ACCESS rc=0`, `SU_ID_RC=0`,
  `uid=0`, `u:r:ksu:s0`, Enforcing, Next Manager launched.
- `adb shell` remains uid 2000, but `su -c id` returns uid=0 without
  enabling ADB Root. This is the first fully automatic CPH2841 post-load.
- `ALLOWLIST_PERSIST=fail` (profile store mtime did not move); the C agent
  replays profile set each boot, so current-session root works. KernelSU
  3.3.2 path still lacks `profile set` and remains manual-ADB-Root only.

## KernelSU 3.3.2 post-load investigation (2026-12-14 23:15)

- Next path 20612 is fully automatic: euid/uid0 agent + allowlist migration +
  `ksud profile set` gives root; shell `su -c id` works without ADB Root.
- KernelSU 3.3.2 has no `ksud profile set`; `ksud debug su` is
  manager-gated. Manual Manager ADB Root remains the working KernelSU route.
- Manager-UID experiment (Next): `su 10690 -c '<next ksud> debug su'`
  returns uid=0, so manager gating is UID/identity-based enough for Next.
  KernelSU manager UID is 10500.
- The C fake-cred agent cannot setuid to 10500: the fixed UAF cap write lacks
  CAP_SETUID. A shifted write at cred+0x45 (CAP_SHIFT) was attempted but
  produced CapEff=0 and setresuid failed; the shift technique needs more work.
- Current device restored to Next automatic root; KernelSU not loaded.

## KernelSU/manager-UID progress (2026-12-14 23:20)

- CAP_SETUID via shifted cap write at cred+0x45 failed (CapEff=0); direct
  setresuid to manager UID failed.
- Better route found: the manager's libksud binary can be copied to
  /data/local/tmp/su and executed by the root C agent as
  `/data/local/tmp/su <manager_uid> -c ...`. This switches to the manager
  UID using KernelSU's own su path, without CAP_SETUID.
- Verified on Next: `/data/local/tmp/su 10690 -c id` -> uid 10690;
  `su 10690 -c '<next ksud> debug su'` -> uid=0.
- KernelSU manager UID is 10500; `su 10500` switch verified, but KernelSU
  ksud debug su currently fails EPERM against the loaded Next module
  (expected). Needs a KernelSU-module clean-boot test.
- Next implementation: stage manager libksud as /data/local/tmp/su in C/Rust,
  have the uid0 agent run su <manager_uid> -c '<ksud> debug su', then run the
  manager setup. Current device remains Next automatic root.

## KernelSU 3.3.2 C-agent manager-UID attempt (2026-12-14 23:35)

- Implemented the su-based POST_CMD in 20613: copy KernelSU libksud to
  /data/local/tmp/su and run `su 10500 -c '<ksud> debug su'` from the uid0
  agent, then install/feature setup. app 20613 built and installed.
- Test from clean boot: KernelSU module loaded and manager launched, but
  `/data/local/tmp/su 10500` failed `setgroups` (no CAP_SETGID in the
  fake-cred cap word). KSU_SETUP_RC=1; SU_WAIT_TIMEOUT.
- LD_PRELOAD setgroups shim had no effect (su uses raw syscalls).
- seccomp returning 0 for setgroups/setgid allowed the next step to be
  reached, but it failed `setresuid 10500` (no CAP_SETUID).
- Setting `shell_su_adb_only=0` from the uid0 agent succeeded, but
  `ksud debug su` from uid=0 still returns EPERM (manager-gated).
- The fixed Wacom write word has no CAP_SETUID/CAP_SETGID bits and
  unaligned shifted writes produced CapEff=0. Next's `profile set` path
  works because it does not need manager-UID switching; KernelSU 3.3.2
  needs CAP_SETUID/SETGID, which this primitive cannot supply.
- Current device: KernelSU 3.3.2 module loaded, manager selected, Shizuku
  alive, no shell su; Manual Manager ADB Root remains the working route.

## KernelSU allow_shell solution (2026-12-14 23:40)

- GitHub research found the standard temp-root solution: KernelSU's LKM takes
  an `allow_shell` module parameter; `uid_policy_allow_su()` allows uid 2000
  when it is set. T3Ultra's 99491 chain calls
  `finit_module(fd, "allow_shell=1", 0)`. Official KernelSU has the check in
  kernel/policy/allowlist.c. BakaSU/ReSukiSU use the same parameter and
  `ksud late-load --allow-shell`.
- Other patterns: PicoBox gets uid0 + full caps and runs a root daemon; some
  chains call KernelSU's GRANT_ROOT ioctl; KsuLateLoad uses a root helper.
- CPH2841 20614: `PYB110_MODULE_PARAMS=allow_shell=1` is now passed for
  KernelSU/Next. KernelSU POST_CMD is back to plain `ksud install`.
- Clean-boot result with KernelSU 3.3.2: KSUD_INSTALL_RC=0, SU_ID_RC=0,
  `su -c id` = uid=0 / u:r:ksu:s0 / Enforcing, Shizuku alive, adbd shell.
  No manual ADB Root, no manager-UID switching, no CAP_SETUID.
- APK 20614 SHA-256: see release notes when published. Current device:
  KernelSU manager/module loaded, root shell available.

## Root-acquisition timing research (2026-12-14 23:45)

- CPH2841 20614 clean boot, KernelSU + allow_shell: tap -> DONE = 14.83s.
  - C timeline: cred/root at +3.4s; `agent_resolve` 3.2s
    (494 kprobe events, 397 resolved / 46 fallback); guard wipe 5.8s
    (685 modules, 96 kprobes, 9 wiped); ko_patch ~2.0s; finit/finish ~0.5s.
  - `SU_ID_RC=0` now immediate; the manager-gating wait is gone.
- Reference implementations:
  - T3Ultra: skb spray (24 socketpairs, SPRAY_LEN 1664, default 4096 /
    spread 300ms), direct `vals`, CPU pin, fsuid+caps only (no uid0 writes),
    embedded syms, `finit_module(..., "allow_shell=1", 0)`, GRANT_ROOT.
  - woshigenm original: same direct skb spray path, embedded syms.
  - PicoBox: 99491 gives uid0 + full caps, keeps a root daemon; KernelSU
    late-load from that root.
  - Yunnijian PYB110 (OP16): 99491 `real_cred` chain measured
    TOTAL_SECONDS=1.4 (chain ~0.75s, ksud late-load ~0.4s), full caps,
    no symbol table, manager ksud late-load. Speedups documented:
    cold settle 120s/500ms -> 45s/200ms; oracle close-watch 500ms ->
    adaptive 20ms/300ms; retrigger 4x8ms -> 2x4ms; CPU-local spray/scan;
    oracle kick 50->20ms, capture 50->20ms; /proc/modules poll 200->50ms;
    merge sepolicy patches.
- Proposed CPH speedups (not implemented yet):
  1. Replace UHID vendor spray (SPRAY_N=96, 90/90/150/30ms per write) with
     T3Ultra-style socketpair skb spray + direct vals.
  2. Use a complete precomputed CPH symbol table and skip 494 kprobe
     resolutions (3.2s); or adopt real_cred + manager ksud late-load.
  3. Optimize guard: use /proc/modules instead of 685-module kread walk;
     reduce uaf_write waits; consider manager/ksud late-load real_cred path.
  4. Remove ROOT_EUID uid/euid writes now that allow_shell works; fsuid0
     + caps + allow_shell is enough for shell root.
  5. Apply Yunnijian small-wait/poll/list-scan optimizations.

## License review: skb port reverted (2026-12-15)

- Shark is GPL-3.0. T3Ultra's agent/src/exp.c, ksu_boot.c and ko_patch.c
  carry SPDX GPL-2.0-only; woshigenm/CVE-2026-99491 is also GPL-2.0-only.
  GPL-2.0-only and GPL-3.0 are not combinable in one work, so a near-verbatim
  skb-spray port into CPH2841_plant.c was not acceptable.
- Reverted CPH2841_plant.c from the pre-skb 20616 backup. The #2 TRUST_SYMS
  optimization remains (own code). libcph2841.so was rebuilt from the
  restored source. 20617 was never installed/published; device remains 20616.
- Do not copy T3Ultra/woshigenm exploit code into Shark. Use a clean-room
  implementation of the public technique or obtain explicit permission /
  a GPL-3.0-compatible license. `allow_shell` is a module parameter name and
  interface use, not copied code.

## Clean-room skb implementation integrated (2026-12-15 00:16)

- Clean-room implementer (separate agent, no GPL reference access) wrote
  `Shark/exploit/src/cleanroom_skb.inc` and `cleanroom_skb_notes.md`.
  Inputs were only the spec, CPH2841_plant.c and public kernel ABI/headers;
  the GPL reference checkouts were removed from the workspace first.
- `cleanroom_skb.inc` uses AF_UNIX SOCK_DGRAM socketpair spraying with a
  1664-byte fake input_dev payload, 24 pairs / 4096 sends / 300 ms spread,
  CPU rotation, existing Wacom pair order, callbacks and cleanup.
- Integrated after `g_after_report` declarations; old `uaf_write` renamed
  `uaf_write_uhid` and normal calls route to `uaf_write_skb`.
- Host GCC/Clang, NDK arm64 and mocked end-to-end tests passed in the
  clean-room agent's environment. APK 20618 built successfully.
- Not installed or tested on device yet; device remains 20616/root.

## Clean-room skb 20618 device test (2026-12-15 00:22)

- Shizuku had stopped; restarted and force-restarted the app to clear "no backend".
- 20618 clean boot with KernelSU succeeded:
  - `PLANT_CRED_OK`, created=0/resolved=0 fallback=443, allow_shell module load,
    `su -c id` uid=0 u:r:ksu:s0, Enforcing, Shizuku alive.
- Timing: tap -> PLANT_AGENT_DONE ~13.85s (20616 was ~11.48s to DONE).
  The clean-room skb spray works but is currently slower than the UHID spray.
  The dominant costs remain guard/kprobe wipe (~7s) and ko_patch (~2.6s).
- 20618 is installed and rooted on the test device; not published/released.

## OP16 late-load / real_cred validation (2026-12-15 00:34)

- CPH KernelSU 3.3.2 `libksud.so late-load` supports --allow-shell,
  --kmi, --package-name.
- manager test with module already live returned LATE_RC=0 (module skipped).
- clean-boot C agent test: uid0 but CapEff=0; `rmmod kernelsu` and
  `rmmod oplus_secure_guard_new` returned EPERM; command then called
  `ksud late-load --allow-shell`, rc=0, but no `kernelsu` module was live.
  So the current fixed-cap cred path cannot drive the OP16 endgame.
- BTF (CPH 6.12.69) offsets: task_struct.real_cred=0x8f8,
  task_struct.cred=0x900; cred size 0xb8; uid=0x8, euid=0x18, fsuid=0x20,
  cap_permitted=0x38, cap_effective=0x40, cap_bset=0x48, cap_ambient=0x50.
  init_cred/init_task/prepare_creds/commit_creds/override_creds are in the
  CPH symbol table.
- Device recovered to 20618 root: su uid=0 u:r:ksu:s0, Enforcing, Shizuku
  alive, kernelsu module live.
- Next: clean-room full-capability real_cred implementation (OP16 technique)
  for CPH 6.12.69. Do not copy Yunnijian's GPL-2.0-only code.

## 20618 published to PMA110 tester (2026-12-15 00:37)

- Published `Shark-en_2.6.1-exp-cph2841_20618.apk` as experimental pre-release
  `exp-20618-cph2841` (not stable, not latest):
  https://github.com/kpgc10kai/Shark-en/releases/tag/exp-20618-cph2841
  SHA-256 5fd15e64c98696f6e1f04d0d66e304c761f5563d8bffebfb2644aa888c313eef
- PMA110 and CPH2841 share kernel gb1d; APK allows KernelSU (default) and
  KernelSU Next for that kernel.
- Commented on #158 (comment 7704462313) for tester RazC1TY: experimental
  build, PMA110 not yet tested with it, previous cred-stage failure not
  confirmed fixed, request cold-boot full log, no support promise.
- Updated `docs/pma110-300-exp-recruitment.md` to the current test build.

## PMA110 test build corrected to 20616 (2026-12-15 00:38)

- Withdrew the 20618 pre-release (clean-room skb variant is slower) and
  published `exp-20616-cph2841` instead:
  https://github.com/kpgc10kai/Shark-en/releases/tag/exp-20616-cph2841
  SHA-256 792bf053629c88c5bb3ab339f4bed453ea5b923c150cfbbc2dd67fcfb527c49f
- Edited #158 comment 7704462313 to point to 20616, not 20618.
- `pma110-300-exp-recruitment.md` updated to 20616.
- Device remained on 20618 locally; 20616 is the current test build for
  CPH2841/PMA110 because it is faster.

## CPH device restored to 20616 (2026-12-15 00:42)

- Android rejected the 20618 -> 20616 downgrade, including with
  DELETE_KEEP_DATA; full uninstall + install of 20616 was required.
- Re-granted Shizuku access after reinstall.
- Clean boot, one One-click: versionCode 20616, `su -c id` uid=0
  u:r:ksu:s0, Enforcing, kernelsu module Live, Shizuku alive.

## CPH2841 X9 Ultra engine / late-load daemon fix (2026-12-15 07:09)

- Root cause of the app-only late-load failure: KernelSU's `ksud late-load`
  calls `utils::daemonize(false)` before loading.  The launcher returns 0
  immediately, while a detached grandchild owns the actual module load and
  every post-load stage.  The old C agent restored SELinux to Enforcing right
  after the launcher exited, so that daemon's finit/stage work was denied.
  The standalone test that succeeded left SELinux permissive.
- Engine design for CPH2841 (X9 Ultra, gb1d profile):
  - `cph2841` feature / `libcph2841.so` keep the 99491 Wacom engine and the
    gb1d profile.  The app's CPH2841 mapping, experimental gate and default
    KernelSU choice are unchanged.
  - The app path uses only the manager's stock
    `ksud late-load --allow-shell --kmi ... --package-name ...`.  CPH no
    longer stages a v2562 module or per-build symbol table; the old payload
    blobs are gone from the binary (libcph2841.so 3,467,752 -> 469,568 bytes).
  - The uid 0 / full-cap child waits for the detached late-load daemon to
    exit (scans `/proc` for the manager ksud path plus `late-load`), then
    restores kptr_restrict and SELinux.  The Rust runner waits for that
    cleanup before `su`/manager setup and has a final Enforcing fallback.
  - Removed the old CPH Rust pieces: ROOT_EUID/POST_CMD, PYB110_TRUST_SYMS,
    CPH Next allowlist/profile staging and CPH_NEXT_SU enabling.  The vivo
    `use_ksud_su` bridge stays compiled but is never enabled for CPH.
  - Reverted unrelated CPH-98260 timer experiment changes in `plant_core.inc`
    and the rebuilt `libk61269.so`; CPH 99491 does not use plant_core.
  - Removed the old CPH-only 0777 chmod of the v2562 staging directory; the
    new CPH path stages nothing and the shared v2562 path keeps its previous
    behavior.
  - On `LATE_LOAD_FAIL`, the CPH runner now includes filtered manager logcat
    lines so a remote test can report why the detached daemon did not bring
    the module up.
- Built a candidate (Windows, Java 21, Gradle 9.7.1, Rust 1.100):
  `Shark-en_2.6.1-exp-cph2841_20619.apk`, size 31,898,126,
  SHA-256 `246670641D115E1F6D289CAC957C11EAEE74B26EE17AF0C16B28A09B309F5E9B`,
  versionCode 20619, versionName `2.6.1-exp-cph2841`,
  `ALLOW_EXPERIMENTAL_PROFILES=true`.  Signed v2 with the same certificate as
  20616 (certificate SHA-256 `6fdce1b179800cc1bd08149642913848b0c2f9db3f51e5daebdc9cd5fdaa9f36`),
  so an in-place update over 20616 is possible.
  APK `libcph2841.so` SHA-256
  `6209D263AA49A3E011FEC81B423C7CD3D96DF2356233D8BA102EBFEC5F0B25CF`;
  APK `libv2562.so` is byte-identical to 20616
  (`7C869448A5FB0F36232E4D31A5CF6D0ECA9ED88C57A62FCB88A55BA8A979EF0C`).
- Published as an experimental pre-release at the user's request (2026-12-15):
  https://github.com/kpgc10kai/Shark-en/releases/tag/exp-20619-cph2841
  asset: https://github.com/kpgc10kai/Shark-en/releases/download/exp-20619-cph2841/Shark-en_2.6.1-exp-cph2841_20619.apk
  The uploaded asset was downloaded and its SHA-256 matched the local file.
  It is not installed or device-tested yet.  Pending clean-boot one-tap:
  Shizuku permission survives the update, manager KernelSU, then
  `su -c id` uid 0, `getenforce` Enforcing, kernelsu Live, and the app log
  markers `LATE_LOAD_DAEMON=done`, `PLANT_CLEANUP=done`, `SU_ID_RC=0`,
  `SELINUX_STATE=Enforcing`, `DONE`.  Re-test KernelSU Next if it remains
  selectable.  The PMA110 tester (#158) and recruitment doc stay on 20616
  until this candidate is validated.
- App-side timing review after publication: `runStreaming` still waits at most
  120 s and treats `rc == 0` plus a live `kernelsu` module as success.  The
  expected success path is well inside that bound; the 15 s daemon gate and
  20 s plant cleanup run only after the module is live, and the 90 s module
  wait was already present.  No app-side timeout change is needed for this
  candidate; revisit if a future manager makes the detached daemon slower.
- CI note for a normal release: the checked-in libv2562.so and the hard-coded
  canonical hash in `runner-build.yml` were built from the pre-CPH main.rs.
  The CPH changes shift main.rs line structure, so a clean v2562 build will
  not match that pin.  Either reconcile/update the pinned (hardware-tested)
  v2562 artifact or move the CPH-only code out of the v2562 line layout
  before pushing the workflow change.  Also update `libcph2841.so` in jniLibs
  and the APK-lib check.  The 20619 candidate was published manually as an
  experimental pre-release without CI; the v2562 pin remains unresolved, so
  do not treat it as a stable or CI-gated release.

## CPH2841 20619 clean-boot KernelSU success (2026-12-15 07:31)

- CPH2841IN on 6.12.69-android16-6-gb1d12d482d76-ab16966461-4k, KernelSU
  3.3.2 (uapi 7), Shizuku, app 20619 (the log carries markers unique to this
  build).  BOOT_REASON=reboot,userrequested.  One One-click reached DONE in
  about 9 s.
- full caps, `guard_gone=1`, uid/gid `0 0 0 0`, `LATE_LOAD_STATUS=0`,
  `PLANT_CRED_OK`; `MODULE_STATE=Loading` then `MODULE_LOADED`.  The new
  agent saw and waited for the detached daemon
  (`LATE_LOAD_DAEMON=done ms=398 seen=1 left=0`), followed by
  `PLANT_CLEANUP=done`, `SU_ID_RC=0`, kernelsu Live, Enforcing,
  `exploit exit=0`, `KernelSU module loaded`, and ftrace restored.  This
  validates the late-load daemon/SELinux-hold fix for CPH2841 + KernelSU.
- Residual: `KPTR_RESTORE_FAIL`; kptr_restrict stays 0.  Root and the
  manager work, but this is weaker than the stock value and the cause is not
  yet isolated (likely the fake-cred shell cannot write `/proc/sys` in its
  namespace/context).  The next build should carry the original value to the
  Rust runner and restore it via su after root, and skip the generic
  `rmmod` now that the plant already removes the guard (`UNLOAD_GUARD_RC=1`
  followed by `UNLOAD_GUARD_GONE` is harmless but noisy).
- Still untested: KernelSU Next and PMA110.  The public 20619 release page
  still says the build is not device-verified; PMA110 #158 and the
  recruitment doc remain on 20616.  Decide whether to publish a 20620 cleanup
  build or update the 20619 page/tester with this CPH result.

## CPH2841 kptr cleanup build 20620 (2026-12-15)

- User selected the cleanup build.  The C plant now prints the original
  `KPTR_ORIG=<value>` line and reports the errno of its direct
  `/proc/sys/kernel/kptr_restrict` failure.  The Rust CPH path parses that
  value and restores the sysctl through the live manager's `su` after
  `finish_manager`, logging `KPTR_RESTORE_FALLBACK_RC` plus the inner write
  result and final value.  CPH also skips the generic `rmmod` for the guard
  (`UNLOAD_GUARD_SKIP: handled by CPH plant`).
- Built `Shark-en_2.6.1-exp-cph2841_20620.apk`, size 31,898,718, SHA-256
  `9B8FF0097C5D726460502DB83657F5D979D4C36B6FA8436CB42ACE243F1605E4`,
  versionCode 20620, same signing certificate as 20619/20616.  The embedded
  `libcph2841.so` is 470,656 bytes / SHA-256
  `51A6A9C73A565B0042E123E6FF7BB1DAC37902ACE96CF8E74E09893EDD46F883`;
  `libv2562.so` is unchanged.
- Published as experimental pre-release at the user's request:
  https://github.com/kpgc10kai/Shark-en/releases/tag/exp-20620-cph2841
  asset: https://github.com/kpgc10kai/Shark-en/releases/download/exp-20620-cph2841/Shark-en_2.6.1-exp-cph2841_20620.apk
  The uploaded asset was downloaded and its SHA-256 matched.  The 20619
  CPH2841 + KernelSU clean-boot success is recorded in the release notes as
  context for this follow-up.
- Not yet device-tested.  Needs a cold boot (the current device may still
  have the 20619 module live), install over 20619, KernelSU, one One-click.
  Expected new markers: `KPTR_ORIG=...`,
  `KPTR_RESTORE_FALLBACK_RC=0 KPTR_FALLBACK_WRITE_RC=0 <value>`,
  `UNLOAD_GUARD_SKIP: handled by CPH plant`, `SELINUX_STATE=Enforcing`,
  `DONE`.  A `KPTR_RESTORE_FAIL rc=-...` from the fake-cred child may still
  appear; the su fallback is the one that matters.
- 20619's release notes, PMA110 #158 and the recruitment doc were not
  changed.  KernelSU Next and PMA110 remain unvalidated.  The v2562 CI pin
  and uncommitted source remain a normal-release blocker.

## CPH2841 20620 clean-boot KernelSU success (2026-12-15 07:45)

- CPH2841IN on the gb1d kernel, KernelSU 3.3.2 (uapi 7), Shizuku, app
  20620.  BOOT_REASON=reboot,userrequested.  One One-click reached DONE in
  about 9 s, exploit exit=0, `KernelSU module loaded`, ftrace restored.
- `KPTR_ORIG=2`; the fake-cred shell's direct restore failed with EACCES
  (`KPTR_RESTORE_FAIL rc=-13`), then the Rust fallback through the live
  manager's su succeeded: `KPTR_FALLBACK_WRITE_RC=0`, final value `2`,
  `KPTR_RESTORE_FALLBACK_RC=0`.  The redundant generic guard rmmod is gone
  (`UNLOAD_GUARD_SKIP: handled by CPH plant`).
- `LATE_LOAD_DAEMON=done ms=497 seen=1 left=0`, `MODULE_STATE=Loading` then
  `MODULE_LOADED`, `PLANT_CLEANUP=done`, `SU_ID_RC=0`, uid=0
  u:r:ksu:s0, Enforcing, kernelsu Live.  CPH2841 + KernelSU is now verified
  with the kptr cleanup as well.
- The C-side direct write failure remains in the log as a harmless diagnostic
  because the su fallback corrects it.  Remaining work: KernelSU Next and
  PMA110 validation; update the 20619/20620 release notes, #158 and the
  recruitment doc; resolve the v2562 CI pin/source commit for a normal
  release.

## Test pages and PMA110 switch to 20620 (2026-12-15)

- Updated the release notes for both pre-releases:
  - `20619` now records the successful CPH2841 + KernelSU clean-boot test,
    notes the residual kptr restore failure, and points to 20620 for new
    testing.  It remains a pre-release.
  - `20620` records the full CPH2841 + KernelSU verification, including
    `KPTR_ORIG=2` and the su fallback restoring 2, the harmless C-side
    `KPTR_RESTORE_FAIL rc=-13` diagnostic, and the fact that PMA110 and
    KernelSU Next remain unverified.  It remains a pre-release.
- Posted #158 comment 7716550392 with the 20620 release link, SHA-256, and a
  cold-boot log request.  PMA110 remains unverified; no fix or support
  promise was made.
  https://github.com/kpgc10kai/Shark-en/issues/158#issuecomment-7716550392
- Updated `docs/pma110-300-exp-recruitment.md` to versionCode 20620,
  SHA-256 `9b8ff0097c5d726460502db83657f5d979d4c36b6fa8436cb42ace243f1605e4`,
  the exp-20620-cph2841 link, and the CPH2841 + KernelSU verification note.
  The documentation edit is in the local worktree and is not committed or
  pushed.  The old 20616 page remains as historical context.
- Remaining external input: the PMA110 tester's cold-boot log (if they test)
  and the optional KernelSU Next validation.  Normal release is still
  blocked by the v2562 CI pin/source reconciliation.

## Patrol 2026-12-14 23:00Z and PR #164 (2026-12-15)

- New issue #163 "Can't install" (Redmi 15C 4G, new/unsupported device): a
  brief policy comment (7716830425) and closed as not planned.  The comment
  says new-device support requests are closed and Redmi 15C 4G is not a
  listed supported device; no support is promised.  This follows the README
  new-device policy rather than opening an information request.
- New PR #164 by neyako, "feat(v2562): load FinaSU's stock module without a
  custom build": `assemble-debug`, `rust-runners`, and `apk-lib` checks all
  succeeded; mergeable is clean; no reviews yet.  The author reports a
  hardware run on vivo X300 Ultra 17.1.7.6 with FinaSU 2.0.4 (33428, UAPI 7),
  including extracted stock module, root, Enforcing, manager Working, and an
  allowlist re-save.  It removes the custom FinaSU module/symbol tables/lkm
  build scripts, changes FinaSU to the extracted stock module, adds
  `fsnotify_destroy_group` to the wide tables, adds a `/proc/kallsyms`
  fallback in ko_patch, and updates `libv2562.so` plus the canonical pin to
  `C1FF47AED881B529A61F73D482012C1A0036D77EEA813D2A2EE09588BE81956B`
  (16 files, +195/-776).  Not merged.
- Integration note: PR #164 touches `.github/workflows/runner-build.yml`,
  `exploit/rust-kplant/src/main.rs`, and `build.rs`, which are also modified
  by the uncommitted CPH work, and it updates the v2562 pin.  Do not push the
  CPH changes before deciding this PR.  The cleaner sequence is to integrate
  PR #164 first, rebase the CPH changes, then rebuild and pin libv2562 once
  for the combined source so the pin is not regenerated twice.
- Static review (2026-12-15): no leftover `v2562_finasu*` or
  `PYB110_KO_DIRECT` references in the PR tree; the workflow symbol counts
  and v2562 pin match the new binary; the changes are scoped to
  FinaSU/v2562.  No obvious correctness blocker.  Functional evidence is
  still the author's FinaSU 2.0.4 run; behavior with older FinaSU releases
  is not documented.  Merge decision remains with the user.
- Other open items had no new external activity in this patrol: #158 (our
  20620 comment is still latest; tester has not replied), #152, #148, #157,
  #159-#162.  The closed continuation issues (#127/#124/#123/#118/#122) had
  no new comments.  #163 was closed as not planned; no other issues or PRs
  were closed in this patrol.

## CPH2841 timing work and 20621 fast-root experiment (2026-12-15)

- The History screenshot showed CPH2841 + KernelSU successes at 07:31
  (9.4 s), 07:45 (9.6 s) and 08:30 (9.8 s), after an earlier 06:47 run at
  14.7 s.  The user asked to trim the remaining time.
- Analysis: about 6 s of the 9.4-9.8 s is `ph_patch_full`: 10 UAF writes
  (1 direct clear plus 9 `ph_chain_write` calls at roughly 0.5 s each).
  Each `uaf_write` does the 96-UHID spray with 90/90/150/30 ms fixed waits.
  The documented OP16 reference used a 0.75 s chain / 1.4 s total.
- Implemented in `CPH2841_plant.c` only (no Rust, app, or v2562 changes):
  - New `ph_patch_fast_root`: reads NoNewPrivs/TracerPid/CapBnd.  If not
    traced, it clears the cap_bset fuzz word, writes CAP_SYS_MODULE into
    cap_effective low, sets cap_bset full and securebits 0.  If NoNewPrivs
    is set, it also writes old cap_permitted full so the kernel does not
    treat execve as a permitted-capability gain and apply the no_new_privs
    downgrade.  Traced, missing-metadata, and chain-failure cases fall back
    to the existing `ph_patch_full` route.
  - The parent sets uid/gid 0 and releases with 'R' (fast) or 'B' (fallback).
    The child on 'R' re-execs `/proc/self/exe plant-agent-root`; the root
    agent verifies Uid 0 / full CapEff and runs the existing manager
    late-load.  The 'B' path keeps the in-process full-cap flow.
  - Verified against Linux 6.12 `handle_privileged_root`: euid/ruid 0 plus
    a full cap_bset recomputes permitted from bset|inheritable and, with
    euid 0, effective full, provided SECURE_NOROOT is clear.
  - Phase timing markers (`T_AGENT_MS`, `T_CAPS_MS`, `T_GUARD_MS`,
    `T_UID_MS`, `T_RELEASE_MS`) were added to the source after the 20621
    binary was copied, so they are in the source but not in the published
    20621 APK; use them in a later build.
  - Backup of the 20620 C source: `%TEMP%\CPH2841_plant.c.20620.bak`.
- Built and published 20621: size 31,899,682, SHA-256
  `2DA0BC3F570EB6BF30E907D6201EEBA39A2A49BD1F28E19E4E35B1766A5AC714`,
  embedded libcph2841.so size 472,704 / SHA-256
  `6A98C4370AA835EE6AFC15C110C4BE72E8C69A876135CC006879EFBE18258E1E`;
  libv2562.so unchanged.  Experimental pre-release:
  https://github.com/kpgc10kai/Shark-en/releases/tag/exp-20621-cph2841
  The release notes were corrected to remove the phase-marker claim that
  did not apply to this asset; the asset and its hashes were not changed.
- Not yet device-tested.  Pending clean-boot CPH2841 + KernelSU test with
  the History duration.  Expected: `FAST_ROOT_GATE nnp=...`, `FAST_ROOT=1`,
  `FAST_ROOT_EFF=0x10000` (the parent's mid-step CapEff is expected to be
  partial), then `ROOT_AGENT ... CapEff=0x1ffffffffff`, normal late-load
  markers, kptr su fallback, and DONE.  `FAST_ROOT=0 reason=...` means the
  known full-cap path was used.  On a fast-path failure, reboot before
  retrying and capture the log.
- 20620 remains the last fully verified build; PMA110 #158 and the
  recruitment doc remain on 20620.  Source is still uncommitted.

## CPH2841 20621 fast-root test success (2026-12-15 09:05)

- CPH2841IN on gb1d, KernelSU 3.3.2, Shizuku, app 20621;
  `BOOT_REASON=reboot,userrequested`.  The fast path was selected:
  `FAST_ROOT_GATE nnp=0 tracer=0 capbnd=0x8000c0`, `FAST_ROOT=1`,
  `FAST_ROOT_EFF=0x10000`.  The guard was gone, the parent's after-uid
  state was uid/gid 0 with CapPrm 0 / CapEff 0x10000, and the root agent
  then reported `ROOT_AGENT Uid=0 0 0 0 CapEff=0x1ffffffffff`.
  `LATE_LOAD_STATUS=0`, kernelsu Live, kptr restored to 2 via the su
  fallback, Enforcing, DONE; `exploit exit=0`.
- History: **8.7 s** at 09:05:28, versus 9.4 s / 9.6 s / 9.8 s for the
  previous 20619/20620 runs.  The root re-exec path works; the net gain is
  about 1 s, smaller than the roughly 2.5 s expected from removing five
  UAF writes.
- The 20621 asset was built before the `T_*` phase markers were added, so
  it has no millisecond phase data.  The second-resolution log shows
  `FAST_ROOT=1` at 09:05:32 and `[after uid]` at 09:05:36; that apparent
  gap (UID-write retries or run variance) is the first thing to measure
  with an instrumented build.
- 20621 release notes now mark the CPH2841 + KernelSU clean-boot
  verification and 8.7 s result; PMA110 and KernelSU Next remain
  unverified.  PMA110 #158 and the recruitment doc still point to 20620.
- If the user wants another speed iteration: build a 20622 that includes
  the source's `T_*` markers and reduce the fast-path UID writes from four
  to two (real uid + euid; execve sets suid/fsuid from euid), then verify
  the root agent still shows Uid 0 / full CapEff and measure again.  Do not
  stack unverified changes beyond that without a test.

## CPH2841 20622 speed build (2026-12-15)

- User selected 20622.  The fast path now writes only real uid + euid
  before the root self-exec; execve sets suid/fsuid from euid.  The fallback
  full-capability path still writes all four UID fields.  The parent's
  fast-path post-write check requires real/effective UID 0 only and logs
  `[after uid (pre-exec)]` so the still-shell saved/fs fields are not
  mistaken for failure.  The root agent still requires all four Uid fields
  0 and full CapEff after exec.
- The phase timing markers (`T_AGENT_MS`, `T_CAPS_MS`, `T_GUARD_MS`,
  `T_UID_MS`, `T_RELEASE_MS`, `T_UID_TRIES`) are now included in the built
  asset.  `T_UID_TRIES` records how many UID-patch attempts were needed.
- Built `Shark-en_2.6.1-exp-cph2841_20622.apk`, size 31,899,870, SHA-256
  `49B6C475CEAA25A54CE857B1007F35FF0E07D9B4C3CDDA0D8F01A91099C7E81D`,
  versionCode 20622, same signing certificate.  Embedded libcph2841.so is
  472,832 bytes / SHA-256
  `A9DAC7BEA2FEBBCD07433C1A05A87DA52F3897D59640502517D75CA1A8FF5870`;
  libv2562.so is unchanged.  T_* strings were verified in the APK.
- Published as experimental pre-release:
  https://github.com/kpgc10kai/Shark-en/releases/tag/exp-20622-cph2841
  asset: https://github.com/kpgc10kai/Shark-en/releases/download/exp-20622-cph2841/Shark-en_2.6.1-exp-cph2841_20622.apk
  Downloaded asset size and SHA-256 matched.  Release notes were corrected
  for a suid/fsuid typo.
- Not yet device-tested.  The expected fast-path sequence now includes
  `[after uid (pre-exec)]` with saved/fs still at shell values and CapEff
  0x10000, `T_UID_TRIES`, then `ROOT_AGENT Uid=0 0 0 0
  CapEff=0x1ffffffffff`.  A fallback prints `[after uid]` all-zero and
  `[i] full caps ok`.
- 20621 is still the last verified fast-root build (8.7 s); PMA110 #158 and
  the recruitment doc remain on 20620.  If 20622 succeeds, use its T_*
  values to choose any further wait/spray optimizations before stacking
  more changes.  Source remains uncommitted.

## CPH2841 20622 test failure / log still needed (2026-12-15 09:15)

- The user's History screenshot shows a new 20622 entry at 09:15:49:
  **Failed 96.1s**.  The previous 20621 entry at 09:05:28 remains Success
  8.7s.
- The attached `shark-en-live-log-1797293193001.txt` is byte-identical to
  the earlier 09:05:28 20621 success log (SHA-256
  `b604b41af252b393db557fd02725662a53fca252ed358e0a9ce2a6e4016a8960`),
  not the 09:15:49 failure log.  The actual failure log is still needed.
- 96.1 s is consistent with the runner's roughly 90 s module wait, so the
  failure could be in the new fast-path UID-2 handoff (parent UID check,
  child self-exec, root-agent UID/Cap check, or late-load), but the cause
  is not identified without the log.  Also confirm whether 20622 was run
  after a clean boot.
- 20622 release notes were updated to say one run reported Failed 96.1s,
  the log/cause are pending, and 20621 remains the verified build (8.7 s).
  No new build was made.  After a failed run the device should be rebooted
  to restore SELinux/kptr state before retrying.
- If the failure turns out to be the UID-2 optimization, the safe fallback
  is 20623 with the four UID writes restored plus the T_* markers only.

- App UI detail confirmed while waiting: `HistoryScreen` stores one log file
  per history entry and exports that entry via right-swipe
  (`HistoryEntryCard.onExport` -> `shareHistory(e)`).  The attached
  `shark-en-live-log-1797293193001.txt` is the 09:05:28 20621 success file;
  the 09:15:49 20622 failure has a separate stored log.  Export it by
  right-swiping the 09:15:49 History card (or share the latest Logs tab),
  not by sharing the 09:05 card.

## CPH2841 20622 failure diagnosed; 20623 cap handoff fix (2026-12-15)

- The correct 09:15:49 20622 failure log was received.  It shows
  `BOOT_REASON=reboot,userrequested`, `FAST_ROOT_GATE nnp=0 tracer=0
  capbnd=0x8000c0`, `FAST_ROOT=1`, `FAST_ROOT_EFF=0x10000`,
  `[after uid (pre-exec)]` Uid 0 0 2000 2000 / CapPrm 0 / CapEff 0x10000,
  `T_UID_TRIES=1`, and then `ROOT_AGENT Uid=0 0 0 0 CapEff=0` /
  `FAIL=root-agent-caps`.  The UID two-write optimization itself worked
  (the kernel set suid/fsuid correctly).  The kernel did not grant the
  expected full capabilities in the root exec.
- The fast path verified only effective CAP_SYS_MODULE (and, for NNP, the
  permitted writes) and never verified the cap_bset handoff, which is the
  source for the root-exec permitted/effective recomputation.  This is the
  missing check; the root agent's own CapEff=0 check correctly failed.
- 20623 changes:
  - fast-path child effective now includes CAP_SETPCAP (`0x10100`);
  - after the capability writes, read CapBnd and verify it is
    `0x1ffffffffff`; retry the effective/bset/securebits writes up to twice
    if not, then fall back to the known full-capability path;
  - the child checks securebits before the root exec and, when nonzero,
    clears them with `PR_SET_SECUREBITS` and verifies zero;
  - the root agent logs `ROOT_AGENT_META` with CapBnd, securebits,
    NoNewPrivs and TracerPid;
  - UID two-write handoff and T_* markers are retained.
- Built `Shark-en_2.6.1-exp-cph2841_20623.apk`, size 31,900,246, SHA-256
  `B6BF70A463D8E5CD2B4D597F684F794114AE76DE5C16FBFF9089084D2220B8A2`,
  versionCode 20623, same signer.  Embedded libcph2841.so is 473,728 bytes
  / SHA-256 `4260A7270C10C826785C6D481973F2EC1083DADCC27312B3675ABEB80FF9A5EE`;
  libv2562.so is unchanged.  T_* and the new verification strings were
  verified in the built library.
- Published as experimental pre-release:
  https://github.com/kpgc10kai/Shark-en/releases/tag/exp-20623-cph2841
  asset: https://github.com/kpgc10kai/Shark-en/releases/download/exp-20623-cph2841/Shark-en_2.6.1-exp-cph2841_20623.apk
  Downloaded asset size and SHA-256 matched.  The 20622 release notes were
  updated with the diagnosis and point to 20623.
- Not yet device-tested.  Expected success includes `FAST_ROOT_VERIFY
  attempt=0 capbnd=0x1ffffffffff capeff=0x10100`, `FAST_ROOT_EFF=0x10100`,
  `FAST_ROOT_BND=0x1ffffffffff`, `ROOT_AGENT_META capbnd=...
  securebits=0`, and `ROOT_AGENT ... CapEff=0x1ffffffffff`.  A retry prints
  `FAST_ROOT_RETRY attempt=1/2`; a failed bset check falls back with
  `FAST_ROOT=0 reason=chain`.
- The 20622 failure also exposed a UX issue: the C child failed at
  ~09:15:55 but the Rust runner still waited to 09:17:25 (the ~90 s module
  timeout) before reporting.  Fast-fail propagation from the C child exit /
  FAIL marker is a future improvement, not part of 20623.
- 20621 remains the last verified fast-root build (8.7 s); PMA110 #158 and
  the recruitment doc remain on 20620.  Source remains uncommitted.

## CPH2841 20623 success at 6.0 s (2026-12-15 09:43)

- CPH2841IN on gb1d, KernelSU 3.3.2, Shizuku, app 20623;
  `BOOT_REASON=reboot,userrequested`.  The fast path was selected and the
  capability verification passed on the first attempt:
  - `T_AGENT_MS=1728`
  - `FAST_ROOT_GATE nnp=0 tracer=0 capbnd=0x8000c0`
  - `FAST_ROOT_VERIFY attempt=0 capbnd=0x1ffffffffff capeff=0x10100`
  - `FAST_ROOT_EFF=0x10100`, `FAST_ROOT_BND=0x1ffffffffff`, `FAST_ROOT=1`
  - `T_CAPS_MS=4312`, `guard_gone=1`, `T_GUARD_MS=4312`
  - `[after uid (pre-exec)]` Uid 0 0 2000 2000 / Gid 0 0 2000 2000 /
    CapPrm 0 / CapEff 0x10100; `T_UID_TRIES=1`; `T_UID_MS=5164`
  - `ROOT_AGENT_META capbnd=0x1ffffffffff securebits=0 nnp=0 tracer=0`
  - `ROOT_AGENT Uid=0 0 0 0 CapEff=0x1ffffffffff`
  - `LATE_LOAD_STATUS=0`, `MODULE_STATE=Loading` then `MODULE_LOADED`,
    `LATE_LOAD_DAEMON=done ms=411`, kptr restored to 2 via the su
    fallback, `SU_ID_RC=0`, kernelsu Live, Enforcing, `DONE`;
    `T_RELEASE_MS=5220`, `exploit exit=0`.
- **History: 6.0 s** at 09:43:45.  Progress: 20620 9.6-9.8 s -> 20621 8.7 s
  -> 20623 6.0 s.  The UID two-write optimization is validated (the root
  agent's Uid is all zero after exec; the UID phase is 852 ms).  The 20622
  failure was the unverified cap handoff; 20623's CapBnd check passed on
  attempt 0 and no retry was needed.
- 20623 release notes now mark the CPH2841 + KernelSU verification and
  6.0 s result; 20622 notes point to 20623.  PMA110 #158 and the recruitment
  doc remain on 20620; KernelSU Next remains unverified; source is still
  uncommitted.
- Possible next speed step if requested: the parent still writes securebits
  via UAF even though the child now verifies and can clear it with
  PR_SET_SECUREBITS; dropping that parent write is the clearest ~0.5 s
  candidate.  The other large shares are pre-agent setup (~1.7 s) and the
  capability UAF chain/guard (~2.6 s); deeper improvement needs a different
  spray/primitive.  The 90 s failure-path wait is a separate UX issue.

## 2.6.2 stable release preparation (2026-12-15)

- CPH2841 3/3 clean-boot verification on the 20623 test build, KernelSU
  3.3.2, one One-Click per clean boot:
  1. 09:43:45: History 6.0 s; `FAST_ROOT_VERIFY attempt=0
     capbnd=0x1ffffffffff capeff=0x10100`; root agent Uid all-zero with
     full CapEff; module loaded; Enforcing restored; DONE.
  2. 09:58:32: `FAST_ROOT_VERIFY attempt=0 capbnd=0xffffffff` then
     `FAST_ROOT_RETRY attempt=1` and `FAST_ROOT_VERIFY attempt=1
     capbnd=0x1ffffffffff`; root and module still succeeded; DONE 09:58:41.
     This exercises the 20623 capability retry on hardware.
  3. 10:02:24: `FAST_ROOT_VERIFY attempt=0 capbnd=0x1ffffffffff`; root and
     module loaded; DONE 10:02:30.
  All three had `BOOT_REASON=reboot,userrequested`, different cold boots,
  `LATE_LOAD_STATUS=0`, `SU_ID_RC=0`, kernelsu Live, Enforcing, and
  `KPTR_RESTORE_FALLBACK_RC=0` restoring value 2.  The 3/3 stable criterion
  is satisfied for CPH2841; PMA110 and KernelSU Next remain separately
  untested.
- The user chose the source/CI path for the formal 2.6.2 release.  PR #164
  was not included because no merge decision was given; it remains open.
- Stable promotion in the app: removed the CPH gb1d `isExperimentalOnlyKernel`
  gate and the CPH-specific unsupported check, set default versionName 2.6.2
  / versionCode 20602, and made the updater strip a `Shark-en_` tag prefix
  for display.  `ALLOW_EXPERIMENTAL_PROFILES` remains false for stable; the
  other unverified profiles stay gated.
- CI v2562 pin reconciliation:
  - CPH Rust changes alter the v2562 runner, so a new Linux CI build was
    required.  A temporary branch `ci/cph2841-v2562-pin` (commit 7619c18)
    was dispatched through `runner-build.yml` with a temporary artifact
    upload.
  - Run 49434689788: `apk-lib` succeeded; `rust-runners` failed at the
    expected v2562 compare and uploaded the fresh binary.  Raw fresh
    `libv2562.so`: size 3,510,312, SHA-256
    `29C6DF701222FC4B37FB459B9C9C7856CBDB0F9C9B4E63FAB93243C86B5945C0`;
    canonicalized SHA-256
    `75F59630F297E5BCDAC83711DEBC925E626EA4FAD8198026660B55D242037E53`
    (identical when canonicalized locally with Windows NDK r28c).
  - The checked-in `libv2562.so` was replaced with the fresh artifact and
    the workflow expected hash updated to the canonical hash.  The CPH
    runner binary (`libcph2841.so`, 473,728 bytes,
    `4260A7270C10C826785C6D481973F2EC1083DADCC27312B3675ABEB80FF9A5EE`)
    remains the 20623-tested binary; the workflow still reports the fresh
    CPH rebuild only, as before.
- Final source branch `feat/cph2841-stable`, commit 983e3d3, was pushed and
  `runner-build.yml` run 49435060395 passed both `rust-runners` and
  `apk-lib`.  The branch contains the CPH source, stable gate/version
  changes, updater prefix fix, new v2562 library/pin, and no PR #164.
- This commit adds the 2.6.2 README/release-notes/badge/workqueue docs.  The
  intended stable tag is `Shark-en_2.6.2` so the repository's `release.yml`
  builds the signed APK with versionCode 20602 and publishes the release.
  A new test build is not needed; the final 2.6.2 APK uses the same CPH
  engine binary verified in 20623.

## 2.6.2 released; issue patrol 01:00Z (2026-12-15)

- PR #165 merged as `475ebba`; tag `Shark-en_2.6.2`; PR checks
  (rust-runners, apk-lib, assemble-debug) all passed.  Release:
  https://github.com/kpgc10kai/Shark-en/releases/tag/Shark-en_2.6.2
  - Final release workflow run 49436450788 succeeded; release is
    non-prerelease and Latest.
  - Final APK size 31,899,762; SHA-256
    `7F68F9D8DC0D4BAEAC5817C9C8580B0DC961F2449951216AB3067B6F4A6DFC60`;
    versionCode 20602 / versionName 2.6.2; signer certificate
    `6FDCE1B179800CC1BD08149642913848B0C2F9DB3F51E5DAEBDC9CD5FDAA9F36`.
  - Embedded libs: libcph2841.so 473,728 / `4260A727...` (the tested 20623
    binary); libv2562.so 3,510,312 / `29C6DF70...` (new CI artifact).
  - Signing incident: the first release run signed with the old v2.5.27
    key `46beebf0...`, which would have blocked in-place updates from
    v2.6.1.  The GitHub release secrets were updated to the v2.6.1/test key
    (`6FDCE1B1...`), the tag/release were deleted and recreated, and the new
    workflow signed correctly.  Future release workflow runs now use the
    correct key.
  - The local main tree was synced to origin/main; local `docs/` updates
    after the release (workqueue, PMA110 recruitment doc, README test-build
    note) were committed in a follow-up docs commit.  Temp pin/final
    branches and worktrees removed.
- Issue patrol 01:00Z: only external update was #158 from RazC1TY:
  - PMA110 + `exp-20620-cph2841` passed one clean-boot run with KernelSU
    (ksud 3.3.2) and one with KernelSU Next (ksud 3.4.2); both logs show
    `LATE_LOAD_STATUS=0`, `MODULE_LOADED`, Enforcing, DONE, exit=0.
    KernelSU log had `BOOT_REASON=reboot,speechassist`, Next had
    `reboot,userrequested`.  The accounts/logs were checked; the original
    cred-stage failure is resolved by 20620.
  - Replied and closed #158 as completed.  This is 2 PMA110 runs (one per
    manager) on 20620; the final 2.6.2/20623 engine has not separately
    completed PMA110 3/3.  CPH2841 KernelSU Next is also untested.
  - No new issues or new device-support requests.  No new comments on
    #127, #124, #123, #118, #122, #152, #159-#161.
  - PR #164 has no external update or comments; because #165 merged, it is
    now `CONFLICTING` (its old CI checks still pass).  PR #157 remains
    open/conflicting.  The merge/rebase decision for PR #164 is still with
    the maintainer.
  - Own-side remaining: PMA110 final-engine 3/3, KernelSU Next on CPH2841,
    X300 Ultra hardware validation of the rebuilt v2562 runner; these need
    external testing or a maintainer decision.

## Issue patrol 02:00Z: OnePlus 15T gb1d success report (#167)

- New issue #167 from AieXile: OnePlus 15T (PLZ110), ColorOS 17.0.2.301,
  kernel `6.12.69-android16-6-gb1d12d482d76-ab16966461-4k`, Shark-en
  2.6.1-exp-cph2841 (20620), KernelSU 3.3.2.
  - Attempt 1 on the post-OTA boot (`BOOT_REASON=reboot,ota`) failed at the
    cred stage (`agent recs=0 cred=0`, `FAIL=cred`, exit 13).
  - Attempt 2 after a plain user-requested reboot succeeded (`full caps ok`,
    uid=0, KernelSU module loaded, SELinux Enforcing, kptr restored to 2,
    DURATION 9969 ms).
- OnePlus 15T is already in the supported device list for the g242/g5fd
  kernels; gb1d is the shared CPH profile, so this is not a new-device
  request. Replied asking for three separate plain clean boots on 20623
  (final engine, same as 2.6.2) with KernelSU, one One-Click each, full
  logs; the post-OTA boot is not counted and Next is separate. Issue left
  open pending the logs. No support or fix is promised.
- No other new issues/comments since the 01:00Z patrol. PR #164 and #157
  remain open/conflicting. PR #166 (post-release docs) merged as ad01647.
- Own-side remaining now also includes OnePlus 15T + gb1d final-engine 3/3,
  alongside PMA110 final-engine 3/3, KernelSU Next on CPH2841, and X300
  Ultra validation of the rebuilt v2562 runner. These require external
  testing; PR #164 requires a maintainer decision.
- The README OnePlus 15T row now records the gb1d test status (20620: one
  plain clean-boot success with KernelSU; post-OTA boot failed at cred;
  3/3 on 20623 pending).  This is explicitly not a stable claim.

## KernelSU Next 3/3 on CPH2841 (2026-12-15)

- User-supplied logs, KernelSU Next (`MANAGER=next`, ksud 3.4.2, uapi 5),
  CPH2841 / gb1d final engine, three separate plain clean boots:
  - 14:59:46-14:59:52: FAST_ROOT_VERIFY attempt 0 full, root agent Uid all
    zero / full CapEff, LATE_LOAD_STATUS=0, Next module loaded, Enforcing,
    kptr restored to 2, exit 0.
  - 15:02:16-15:02:22: same, attempt 0 full, exit 0.
  - 15:04:07-15:04:16: attempt 0 CapBnd `0x1ff00000000`, automatic
    FAST_ROOT_RETRY attempt 1 reached full, root/module/Enforcing/kptr
    succeeded, exit 0.
- All three had `BOOT_REASON=reboot,userrequested`, `[2/4] wait for next
  late-load`, `KSUD_INSTALL_RC=0`, `SU_ID_RC=0`, and
  `KPTR_RESTORE_FALLBACK_RC=0` restoring 2.  This satisfies the 3/3
  verification for KernelSU Next on CPH2841; PMA110 and OnePlus 15T remain
  at 3/3 pending on the final engine.
- README, the 2.6.2 release notes, and the PMA110 recruitment doc now mark
  KernelSU Next as verified 3/3 on CPH2841; the GitHub 2.6.2 release note is
  updated to add the post-release verification.
- Remaining external waits: PMA110 final-engine 3/3, OnePlus 15T + gb1d
  final-engine 3/3, X300 Ultra validation of the rebuilt v2562 runner, and
  the PR #164 merge/rebase decision.

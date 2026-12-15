Shark-en is the English derivative of [Yunnijian/Shark](https://github.com/Yunnijian/Shark).
It is an independent fork, not an official upstream build.

- English documentation and English UI strings (Chinese kept in `values-zh`)
- Signed with the fork's own release key, so future releases update in place
- Package `com.shark.kty` (installs alongside the old `com.pyb110.onekey` build)

Root is temporary and disappears after a reboot. The kernel build must match
one of the versions below **exactly**; anything else is rejected.

## What's new in 2.6.2

**Stable: OPPO Find X9 Ultra (CPH2841) — ColorOS 17, kernel `6.12.69-android16-6-gb1d12d482d76-ab16966461-4k`.**

- New CPH2841 chain for CVE-2026-99491 6.12.69, with the manager's late-load
  handoff. KernelSU is the verified default. KernelSU Next is selectable and
  completed CPH2841 verification after release (see below).
- Three separate clean cold boots (one One-Click per boot) reached
  `uid=0(root)` with `context=u:r:ksu:s0`, loaded the KernelSU module,
  restored SELinux to Enforcing, and restored `kptr_restrict=2`. One run
  needed the automatic CapBnd handoff retry and still succeeded; the fastest
  measured History was 6.0 s.
- The gb1d CPH2841 profile is no longer experimental-only and is enabled in
  stable builds.
- PMA110 shares this kernel profile but has not separately completed the 3/3
  test. Use one run per clean boot; the chain is a use-after-free trigger and
  can panic the kernel, so cold reboot before retrying.

### Other devices and changes

- OnePlus 15 / Find X9 Pro (g5fd), OnePlus 16 (PYB110), and vivo X300 Ultra
  (17.1.7.6) remain supported. The shared v2562 runner was rebuilt from the
  same Rust source after the CPH2841 additions and its CI pin was updated;
  the X300 Ultra chain logic is unchanged.
- OP12 CVE-2026-98260 6.1.157: FinaSU 1.8.3 manager handoff fixed. The stage
  resolves the official `libksud.so`, keeps the `libsud.so` fallback for
  repacked APKs, and falls back to `/data/app` when `pm path` is empty.
  Verified 3/3 clean boots with `ksud 1.8.3 (uapi: 6)` and the FinaSU manager
  starting. This is specific to FinaSU 1.8.3.
- About: removed the Telegram community link. New-device requests stay closed.

### Post-release verification (2026-12-15)

- KernelSU Next: three separate user-requested clean boots on CPH2841 with
  the final engine (ksud 3.4.2, uapi 5) reached `uid=0(root)`, loaded the
  KernelSU Next module, restored SELinux Enforcing, and restored
  `kptr_restrict=2`. One run needed the automatic CapBnd retry and still
  succeeded. PMA110 remains at 3/3 pending.

versionCode 20602.

## What's new in 2.6.0

**Stable: OnePlus 16 (PYB110), ColorOS 17.0.2.301.**

- Kernel `6.18.21-android17-5-g5489049a8442-ab16881216-4k`.
- New upstream `CVE-2026-99491-6.18 real_cred` engine via `libk61821r.so`.
- Three consecutive cold-boot runs reached `uid=0(root)` with
  `context=u:r:ksu:s0`; `late-load rc=0` and KernelSU module loaded.
- SELinux is restored to Enforcing after the handoff.
- No bootloader re-lock and no partition writes are performed by the app.

``text
versionCode 20600
``
## What's new in 2.5.27

**Stable fix: Redmi K80 (zorn) is enabled again in stable builds.**

- 2.5.26's stable build disabled every profile behind
  `ALLOW_EXPERIMENTAL_PROFILES`. K80 was still listed in that gate even though
  it had been promoted to stable in 2.5.23, so the stable APK mapped the kernel
  and then reset it to `UNSUPPORTED`.
- K80 is no longer gated. Its profile, native runner, and manager path are
  unchanged; other unverified profiles remain gated.
- Existing K80 validation: 3/3 separate clean boots on `2.5.22-exp`, promoted
  to stable `2.5.23` with `uid=0(root)` and `context=u:r:ksu:s0`.
- K80 uses KernelSU. One One-click per clean boot; no flashing is required.
- On 2026-12-07, three separate 2.5.27 clean boots completed with
  `root confirmed`, `exploit exit=0`, and `KernelSU module loaded`, with no
  reboot. The logs show SELinux `Permissive` and no `context=u:r:ksu:s0` line;
  K80 remains stable from 2.5.23, so this is a gate-only regression fix rather
  than a new stable promotion.

```text
versionCode 20527
```

## What's new in 2.5.26

**Stable: vivo X300 Ultra (V2562), OriginOS 16 / 17.**

- Kernel `6.12.58-android16-6-g09eda8c8505a-ab15950084-4k` (SM8750).
- Final build completed **10/10 app-driven cold boots** (5.5-7.8 s from tap to
  `kernelsu module live`, 10-13 s until `su` answered).
- Separate `v2562` chain: vivo blocks `ksud late-load`, so the chain clears the
  vendor hooks/notifier, loads the selected manager's own LKM directly, and
  restores SELinux. KernelSU-Next stays the default. Every manager was proven
  on-device on 2026-12-06 with the wide table: 3/3 cold boots each, plus one
  app-driven run each (FinaSU last).
- The adb soak had 27/30 roots; 3 landed zero-write plants panicked in
  `release_task`. This is a known class documented in `ports/v2562/README.md`;
  cold reboot before retrying.
- The existing V2502 (X300 Pro) stable chain was retested on the merged runner:
  3/3 clean cold boots on 2026-12-05, canonical `libv2502.so`
  `8614b7d4…`. No pending V2502 retest remains.
- No flashing required. One One-click per clean boot.

```text
versionCode 20526
APK SHA-256
b486884fb4d19acad505b152e8cf1a4cde9bc734314366b6652561d285be2b59
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```

## What's new in 2.5.25

**Profile-identity release: OnePlus 12 PJD110 and OnePlus 13 regional aliases.**

- OnePlus 12 CPH2573: 3/3 separate clean boots on 9032
  (`RESULT=SUCCESS`, `uid=0 ... context=u:r:ksu:s0`, `Enforcing`).
- OnePlus 12 PJD110: the CP2A.260605.016 boot image was extracted from the
  full OTA and compared with CPH2573. All derived offsets, call sites and data
  symbols match, so PJD110 maps to the same `CVE61157` profile. Its own 3/3
  run is still pending.
- OnePlus 13 PJZ110: `6.6.118-android15-8-gb1422e39c313-abogki552867473-4k`
  matches the existing `CVE66118` profile. 3/3 pending.
- OnePlus 13 CPH2653 GLO/EU: both boot images share the same kernel Image
  SHA-256 as CPH2649; treated as one profile alias.
- OnePlus 15 CPH2745 / CPH2747: GLO and EU builds use the already mapped
  g5fd and g242 profiles; the GLO 17.0.1.201 boot image is identical to
  CPH2745, and EU 17.0.0.102 matches g242.
- OPPO Find X9 Ultra CPH2841 IN/MY: g5fd profile; both boot images share the
  same Image SHA-256.
- OnePlus 16 PYB110 and Find X9 Ultra PMA110 remain on their existing
  K61821 / K61269 profiles; no new offsets were introduced.
- Region/model aliases are accepted only after boot-image and profile
  comparison. No offsets are borrowed from a model name alone.

```text
versionCode 1073
APK SHA-256
E10E839015C24AD3640066824D251BDF65ED409F3CE72E044C0F6AA576AEAFDF
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```

## What's new in 2.5.24

**Stable: Redmi Note 14 4G (tanzanite), HyperOS 3 OS3.0.303.0.WOGMIXM.**

- Kernel `6.12.30-android16-5-g6e872b4863d6-ab13847919-4k`: 3/3 separate
  clean boots (5, 6, 7) with `RESULT=SUCCESS`, `exploit exit=0`,
  `uid=0(root)`, `context=u:r:ksu:s0`, KernelSU late-load, and SELinux
  Enforcing. No reboot, hang, or post-run crash.
- The profile was derived from the exact boot image extracted from the
  official recovery ROM:
  - ROM MD5 `8fd3c45ff687d38ff884deef46aa762c`
  - boot.img SHA-256
    `A5DB10906AA5790720C099EB4E5DD7399DCE8D6D0092CE3E56038BECDBF926D9`
- Uses the dedicated 6.12.30 profile with `task.cred=0x900`,
  `cred.uid=0x8`, and `k_itimer.it=0x78`.
- No flashing required.

```text
versionCode 1072
APK SHA-256
ACCD0402796F68017E40344579A014708F1F57DD32586ECE105BD0C17D013249
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```

## What's new in 2.5.23

**Stable: Redmi K80 (zorn), HyperOS 4 OS4.0.3.0.XOKCNXM.**

- Kernel `6.1.157-android14-11-g2de7246565ac-mi`: 3/3 separate clean boots
  with `RESULT=SUCCESS`, `exploit exit=0`, `uid=0(root)`,
  `context=u:r:ksu:s0`, KernelSU late-load, and SELinux Enforcing. No reboot,
  hang, or post-run crash.
- K80 uses the dedicated `CVE61157_K80` profile. It was derived from the
  exact boot image extracted from the official full OTA, not reused from
  another 6.1.157 device.
- No flashing required.

```text
versionCode 1071
APK SHA-256
B16D8FA74E821AF6756920FA0B4DA22D098E92AA8351477CE2BD845E811A5787
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```

## What's new in 2.5.22

**Stable: POCO F7 (onyx), HyperOS 4 OS4.0.2.0.XOLMIXM.**

- Kernel `6.6.118-android15-8-g0908354dac1b-ab16143355-4k`: 3/3 separate
  clean boots with `RESULT=SUCCESS`, `exploit exit=0`, `uid=0`,
  `u:r:ksu:s0`, KernelSU late-load, and SELinux Enforcing. No reboot, hang,
  or post-run crash.
- F7 uses the `CVE66118_F7` variant. It shares the kernel string with the
  POCO X7 Pro but remains a separate device and was verified separately.
- No flashing required.

```text
versionCode 1070
APK SHA-256
2F0D77DBE8ECAA84568915D7C3F84CB22E65370838789BC967C09EAE5D805A17
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```

## What's new in 2.5.21

**Stable: POCO M8 Pro 5G (flourite), HyperOS 3.0.308.0.WPRMIXM.**

- Kernel `6.1.157-android14-11-g78a0a76cd7b7-ab15497637`: 3/3 separate
  clean boots with `RESULT=SUCCESS`, `exploit exit=0`, `uid=0`, KernelSU
  late-load, and SELinux Enforcing after the handoff. No reboot, hang, or
  post-run crash.
- This is a **different build** from the OS4.0.9.0 flourite profile already
  supported; the two kernels do not share call sites and are mapped
  separately.
- Wait about **2 minutes after boot** before One-click. The successful 3/3
  runs were made in Airplane mode with Wi-Fi enabled and no background apps.
- Boot image recovered from the official full OTA
  `flourite_global-ota_full-OS3.0.308.0.WPRMIXM-user-16.0-41559f4835.zip`
  (SHA-256 `B20FB818BC245C72B8D44F6B993756A8CCB62A943598A121BB35B7F999718879`).
- No flashing required.

```text
versionCode 1069
APK SHA-256
8098FEE5B22F07C04A3C753E37BE92DC096ACFF9DC6FA0DEC25476C93B0B0AC2
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```

## What's new in 2.5.20

**Stable: Redmi Note 14 Pro 5G / POCO X7 (malachite).**

- Kernel `6.1.157-android14-11-g22bc711aead3-ab15897457`: 3/3 separate
  clean boots with `RESULT=SUCCESS`, `exploit exit=0`, KernelSU late-load,
  `uid=0`, and SELinux Permissive during handoff.
- Wait about **2 minutes after boot** before One-click. Running immediately
  after boot previously froze one attempt; all delayed attempts succeeded.
- No flashing required.

```text
versionCode 1068
APK SHA-256
584725AD5D64F2296B2743BFD0748D99B47ACF473BFF1C03F8D20E992DDF835C
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```
## What's new in 2.5.19

**Stable: OPPO Find X9 OPG07 (Japanese au model).**

- Find X9 OPG07, `OPG07_16.0.10.601(EX01)`, kernel
  `6.12.58-android16-6-g925a103d123c-ab15898589-4k`: 3/3 separate clean
  boots with `uid=0(root)`, `u:r:ksu:s0`, KernelSU Next late-load,
  SELinux Enforcing, no reboot/hang.
- Profile constants were recovered from the device's own boot image
  (`Image` SHA-256 `6dda1af5...`), not from a sibling model.
- OnePlus 15/15R/global Find X9 share the uname string but are **not covered**
  by this profile; each needs its own extraction.

```text
versionCode 1067
APK SHA-256
5640011804CE5883E4C6B8BB1C8C7BBFF9268D1A0E5454E706BF103324430124
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```
## What's new in 2.5.18

**Stable: Xiaomi 15 (dada).**

- Xiaomi 15, kernel
  `6.6.118-android15-8-ge56cf6b09cca-ab15511674-4k`: 3/3 separate clean
  boots on the 2.5.17 stable APK with `RESULT=SUCCESS`, `exploit exit=0`,
  `uid=0(root)`, `u:r:ksu:s0`, BakaSU manager, no reboot/hang.
- The kernel string is shared with the POCO C75, but this validation is for
  the Xiaomi 15 only; the C75 remains a separate device.

```text
versionCode 1066
APK SHA-256
14E82D5875268F93DE4D1E1197F99119F6D0AA8C6FEFDB6827698CF575667E76
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```
## What's new in 2.5.17

**Stable: Xiaomi 14T Pro (rothko).**

- Xiaomi 14T Pro, kernel
  `6.1.157-android14-11-g0baf70f2581d-ab15659624`: 3/3 separate clean
  boots with `uid=0(root)` / `u:r:ksu:s0`, KernelSU late-load, SELinux
  Enforcing, no hang or reboot during the run.

```text
versionCode 1065
APK SHA-256
B8FA6CFB569CC528C8C12F2DE6318CEFB226FEA59333480681918DFFB87DFA96
Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```
## What's new in 2.5.16

**Stable: Redmi Note 15 Pro 5G (lapis).**

- Redmi Note 15 Pro 5G, kernel
  `6.1.157-android14-11-gb3d4cdadf339-ab16160610`:
  3/3 separate clean boots with `uid=0(root)` / `u:r:ksu:s0`, KernelSU
  late-load, SELinux Enforcing, no hang or reboot during the run.
## What's new in 2.5.15

**Stable: REDMAGIC 12 Pro (NX819J).**

- REDMAGIC 12 Pro, kernel
  `6.18.21-android17-5-gedb80646c73d-ab16663371-4k`:
  6/6 separate clean boots with `uid=0(root)` / `u:r:ksu:s0`, KernelSU
  late-load, SELinux Enforcing, no hang or reboot during the run.
- Removes the shared OnePlus 12 / 13R `g00d` mapping from 2.5.14; 13R remains
  unsupported on that build.
## What's new in 2.5.14

**Hotfix: remove the OnePlus 12 `g00d81d97d759` mapping from stable.**

- That kernel string is shared with the OnePlus 13R, so the 2.5.13 mapping
  selected the OP12 profile on a 13R and failed with a profile mismatch.
- 2.5.14 no longer maps this kernel in the stable build. The vivo X300 Pro
  support from 2.5.13 is unchanged.
## What's new in 2.5.13

**Stable: vivo X300 Pro (V2502A).**

- vivo X300 Pro, kernel
  `6.12.58-android16-6-g7dd0640b94c9-abogki583693127-4k`:
  3/3 clean boots with `uid=0(root)` / `u:r:ksu:s0`, KernelSU Next LKM live,
  SELinux Enforcing, no hang or reboot during the run.
- Dedicated `v2502` chain, separate from the OPlus 6.12.58 profiles.
  The bundled KernelSU-Next LKM is patched on-device for the target vermagic;
  see `ports/v2502/LKM-PROVENANCE.md`.
- After root, open KernelSU Next and soft reboot once to activate modules.
## What's new in 2.5.12

**Stable: POCO M8 5G.**

- POCO M8 5G (`gc4127`), kernel
  `6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k`:
  3/3 clean boots succeeded with `uid=0(root)` / `u:r:ksu:s0` and
  `exploit exit=0` (13.8 s, 13.9 s, 29.6 s).
- Accept a derived KASLR slide of 0 instead of treating it as a failure.
- Extend the reliability spray from 3 to 6 rounds after a page-free hit.
## What's new in 2.5.11

**Stable: POCO M8 Pro 5G.**

- POCO M8 Pro 5G (`flourite`), kernel
  `6.1.157-android14-11-g14047afecd8b-ab16012876`:
  3/3 clean boots succeeded with One-click once per boot and no soft reboot
  during the run. `uid=0(root)` / `u:r:ksu:s0`, SELinux Enforcing.
- The `flourite` kernel is shared with the Redmi Note 15 Pro+ 5G, but only
  the POCO M8 Pro result is claimed here. The Redmi sibling remains untested.
## What's new in 2.5.10

**Stable: Realme 15 Pro 5G.**

- Realme 15 Pro 5G (`RMX5101`), kernel
  `6.6.118-android15-8-gc4127a25dcf3-ab15863337-4k`:
  3/3 clean boots succeeded with `uid=0(root)` / `u:r:ksu:s0` and
  `exploit exit=0` (10.9 s, 11.8 s, 13.1 s).
- This device shares the 6.6.118 family profile but was tested separately;
  no other device inherits this result.

## What's new in 2.5.9

**Stable: Redmi Turbo 5 Max.**

- Redmi Turbo 5 Max (`dash`), kernel
  `6.6.118-android15-8-gb9cc6ec16bc8-abogki536571621-4k`:
  3/3 clean boots succeeded with KernelSU late-load (5.0 s, 5.3 s, 6.2 s).
- Enabled the 6.6.118 reliability mode for this build after the first
  attempts failed in the reclaim stage.
- POCO X8 Pro Max reports the same firmware target but is a separate device
  and remains experimental; only Redmi Turbo 5 Max is enabled by this release.

## What's new in 2.5.8

**Stable: Redmi Note 15 4G and POCO F8 Pro.**

- Redmi Note 15 4G (`spinel`), kernel
  `6.12.69-android16-6-g0a1dc0413ec7-ab16271006-4k`:
  3/3 clean boots succeeded with `uid=0(root)` / `u:r:ksu:s0`.
- POCO F8 Pro (`annibale`), kernel
  `6.6.118-android15-8-g0908354dac1b-ab16143355-4k`:
  3/3 clean boots succeeded with KernelSU late-load.
- POCO F7, Xiaomi Pad 8, and POCO X8 Pro Max remain separate experimental
  devices and are still hidden in this stable build.
- Redmi K90 shares the `annibale` firmware target but has not been tested
  separately; only POCO F8 Pro is enabled by this release.

## What's new in 2.5.7

**Stable: OnePlus Ace5 support.**

- Ace5 (`PKG110_17.0.0.105`, kernel `6.1.157-android14-11-o-g7cdd565ce1ed`)
  verified 3/3 cold boots with KernelSU v3.3.1 and Wireless ADB:
  8.3 s, 7.1 s, 7.4 s.
- OnePlus 13R and POCO X7 Pro remain stable.
- POCO F7, POCO X8 Pro Max, and Redmi Note 15 4G remain experimental/test and
  are disabled in this stable build.

## What's new in 2.5.6-exp1

**Redmi Note 15 4G (spinel) tester build.**

- Added the 6.12.69 profile
  `6.12.69-android16-6-g014ca48a80ee-ab15889839-4k` (HyperOS 3.0.302.0.WPGIDXM).
- Offline analysis from the official OTA boot image reports the vulnerable
  98260 stale-node path.
- Not yet tested on hardware; this profile is disabled in stable builds.
- Test once on a clean boot and attach the full Logs export.

## What's new in 2.5.6

- Kept **POCO X7 Pro** stable.
- Split the **POCO X8 Pro Max** from the OnePlus 13 profile. It reports the
  same `g4127` kernel string, but it is a different device; its fake-cred test
  failed, so it is disabled in the stable build (experimental only).
- **POCO F7** remains separate and disabled in stable; use exp1 for F7 tests.
- No other device behavior changed.

## What's new in 2.5.5

**Stable: POCO X7 Pro support.**

- Added the POCO X7 Pro (`rodin`) 6.6.118 profile for
  `6.6.118-android15-8-g0908354dac1b-ab16143355-4k`, HyperOS 4
  `OS4.0.1.0.XOJEUXM`.
- Verified on-device: 3/3 cold boots (5.6 s, 4.9 s, 9.5 s), KernelSU
  late-load, `uid=0 ... u:r:ksu:s0`, SELinux Enforcing.
- **POCO F7 is kept separate.** It reports the same kernel string but is a
  different device and remains unverified; the stable build therefore disables
  the F7 profile. Test builds are available as workflow artifacts, not releases.
- The OnePlus 13R, OnePlus 12 6.1, and previous profiles are unchanged.

## What's new in 2.5.4-exp1

**POCO X7 Pro / F7 HyperOS 4 tester build.**

- Added the 6.6.118 profile
  `6.6.118-android15-8-g0908354dac1b-ab16143355-4k` to `libk66118.so`.
- The profile was derived from the POCO X7 Pro `OS4.0.1.0.XOJEUXM` boot image;
  `timer-extract` reports the vulnerable 98260 stale-node path.
- **Verified on the POCO X7 Pro:** KernelSU late-load rc=0,
  `kernelsu 180224 1 - Live`, `uid=0(root) context=u:r:ksu:s0`, SELinux
  Enforcing, 3/3 runs (5.6 s, 4.9 s, 9.5 s).
- POCO F7 reports the same kernel string but has not reported separately.
- This experimental profile is disabled in stable builds; use this pre-release
  to test. Ace5 remains test-only as well.
- Please attach the full Logs export and report success/reboot/hang.

## What's new in 2.5.4

**Log export for testers.**

- Added a **Share / Export log** action to the top-right of the Logs tab.
  It exports the complete live log as `shark-en-live-log-*.txt` through the
  system share sheet.
- History entries already support export by swiping the entry to the left.
- No device profile or root behavior changed from 2.5.3. The OnePlus 13R
  remains verified (3/3 cold boots); Ace5 remains disabled in the stable build.

## What's new in 2.5.3

**Stable release: OnePlus 13R support.**

- Added the OnePlus 13R (CPH2691) 6.1.157 profile for firmware
  **CPH2691_17.0.0.105**, kernel
  `6.1.157-android14-11-o-gaf313efe1149`.
- Verified on-device with KernelSU v3.3.1: `Working [Jailbreak mode]`,
  SELinux Enforcing, **3/3 successful cold boots** (7.2 s, 8.4 s, 8.2 s).
- Fixed the exp1 packaging bug where the Ace5/13R build accidentally shipped
  the PD2571 runner. Stable 2.5.3 ships the corrected `libkace5.so`.
- **Ace5 remains experimental.** It is not enabled in the stable build; use
  test builds are available as workflow artifacts until a hardware report exists.
- The OnePlus 12 6.1 profile and the previous 6.6/6.12/6.18 profiles remain
  included.

## What's new in 2.5.3-exp2

**Tester build — OnePlus Ace5 / 13R, 6.1.157.** This is a pre-release, not a
stable device recommendation.

> **exp2 fix:** exp1 accidentally shipped the PD2571 runner
> (`profile pd2571-6.1.145`). Use exp2 for Ace5/13R. Exp1 cannot load KSU on
> either device.

- Added a separate `6.1.157` runner for:
  - OnePlus Ace5 (PKG110), firmware **PKG110_17.0.0.105**,
    kernel `6.1.157-android14-11-o-g7cdd565ce1ed`
  - OnePlus 13R (CPH2691), firmware **CPH2691_17.0.0.105**,
    kernel `6.1.157-android14-11-o-gaf313efe1149` — **verified on-device**
    with KernelSU v3.3.1 (`Working [Jailbreak mode]`, SELinux Enforcing);
    tester reported 3/3 successful runs (7.2–8.4 s)
- **Firmware is exact.** Only testers already on ColorOS 17 with
  `PKG110_17.0.0.105` or `CPH2691_17.0.0.105` are needed. Other builds are
  out of scope for this round.
- Both boot images were analyzed with `timer-extract`; both are vulnerable
  (`posix_cpu_timer_del` stale-node path), with the same task/cred layout as
  the OP12 6.1 chain. The Ace5 and 13R timer/copy-process constants are
  identical to each other and differ from the OP12, so they use `libkace5.so`.
- The OP12 mapping is unchanged.
- The OnePlus 13R build is verified on-device with KernelSU v3.3.1. The Ace5
  is still awaiting a hardware report. Use a clean boot, install KernelSU,
  start Shizuku, run One-click root, and attach the full log.
- Do not run this build on OP12 or any other kernel. A failed fake plant can
  require a reboot.
- Tester reports and logs: <https://github.com/kpgc10kai/Shark-en/issues/19>

## What's new in 2.5.2


- **Renamed the project and app to Shark-en.** The repository, app label and
  release naming now use `Shark-en`.
- **OnePlus 12 (CPH2573) 6.1 support**: the `6.1.157-android14-11-o-g3d5d51510424`
  chain is verified on-device with KernelSU late-load. This is a separate 6.1
  runner; the profile and validation notes are in `ports/op12-61157/`.
- **Community links now use Telegram**:
  <https://t.me/kpgc10kai>
- **Feedback** now points to the Shark-en GitHub page:
  <https://github.com/kpgc10kai/Shark-en>
- **Donation links and QR assets were removed.**
- The previous en.8 device support remains included (OnePlus 13, Xiaomi 18 Pro
  Max, HONOR 600, and the existing 6.6/6.12/6.18 profiles).

## Fork features

- **Wireless ADB pairing** (experimental): pair from Settings, auto-grant
  `WRITE_SECURE_SETTINGS`, and run the root flow over the loopback ADB
  connection — no PC or separate Stellar/Shizuku app
- **Auto root on boot** with an English UI
- All upstream kernel profiles, including the Xiaomi 18 Pro / 18 Fold builds

## Supported devices

### 6.1.157 (Android 16)
- OnePlus 12 (CPH2573) — experimental 6.1 chain, verified on-device
- OnePlus Ace5 (PKG110) — **tester build**, not yet verified
- OnePlus 13R (CPH2691) — **verified on-device**, experimental 6.1 chain

### 6.18.21 (Android 17)
- OnePlus 16 (PYB110)
- Xiaomi 18 Pro Max (madrid) — verified on-device
- Xiaomi 18 Pro (M610BB)
- Xiaomi 18 Fold (lhasa) — experimental, offsets taken from upstream and not verified against the matching firmware
- Xiaomi Pad 7S Pro (violin) — experimental, offsets taken from upstream 2.5.1
- Xiaomi Pad 9 Pro Max (yingtian) — experimental, offsets taken from upstream 2.5.1
- OPPO Find X10 Pro Max (PMX110)

### 6.12.69 (Android 16)
- OnePlus 15 (PLK110), OnePlus 15T (PLZ110)
- OnePlus Ace7 Pro (PMS110), OnePlus Ace7 (PYF110)
- OnePlus Ace6T (PLR110), OnePlus Ace6 Ultra (PMB110)
- OnePlus Pad3 Pro (OPD2513)
- OPPO Find X9 Ultra (PMA110), Find X9 Pro (PLG110), Find X9 (PLJ110)
- OPPO Find X9s Pro (PME110EX), Find X10 (PMW110)
- OPPO Pad Mini (OPD2515), OPPO Pad 5 Pro (OPD2511)
- Realme GT8 Pro (RMX5200), Realme Neo8 (RMX8899)

### 6.12.58 / 6.12.38 (Android 16)
- OnePlus Pad3 Pro (OPD2513), OPPO Pad Mini (OPD2515)
- OnePlus Ace6T (PLR110), Realme Neo8 (RMX8899)
- vivo X300 Ultra (V2562) — **verified 10/10 app-driven cold boots, stable**;
  separate `v2562` chain because vivo blocks `ksud late-load`. The adb soak had
  3/30 zero-write plant panics, documented in `ports/v2562/README.md`.

### 6.6.118 (Android 15)
- OnePlus 13 (CPH2649) — verified on-device
- OnePlus Ace6 (PLQ110), OnePlus Ace5 Pro (PKR110)
- OnePlus Pad2 Pro (OPD2413)
- OPPO Find X8 Ultra (PKJ110), OPPO Find N5 (PKH110)
- OPPO Pad4 Pro (OPD2409)
- Realme GT8 (RMX6699)
- OPPO K13 Turbo Pro (PLE110)
- HONOR 600 (VKJ-NX9) — MagicOS 11 / Android 17, verified on-device

The complete kernel-version table is in the
[README](https://github.com/kpgc10kai/Shark-en#supported-devices).

## Release policy

Starting with `2.5.1-en.6`, published APKs are retained as release assets. Older superseded or intermediate builds keep a notice page as a pre-release with the APK removed, so old links point to https://github.com/kpgc10kai/Shark-en/releases/latest.


















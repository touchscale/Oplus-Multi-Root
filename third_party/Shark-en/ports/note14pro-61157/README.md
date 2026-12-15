# Redmi Note 14 Pro 5G / POCO X7 (malachite)

- Kernel: `6.1.157-android14-11-g22bc711aead3-ab15897457`
- Profile: `note14pro-6.1.157` / `CVE61157_NOTE14PRO`
- Status: **verified 3/3, stable as of 2.5.20**
- Bootloader unlocked, KernelSU Next manager, Shizuku backend.

## Result

Three separate clean boots on 2026-12-03 produced:

```text
RESULT=SUCCESS
EXIT=0
[ksu] late-load rc=0
KSU_LOADED
[child] woke uid=0 euid=0
```

Runs: 03:26, 03:40, 03:58 JST. Full logs are in
[#41](https://github.com/kpgc10kai/Shark-en/issues/41).

## Important timing

Wait about **2 minutes after boot** before One-click. A run started
immediately after boot froze once and required a forced reboot; every
delayed run succeeded. This is a boot-scoped settling window, not a
kernel mismatch.

## Repro

1. Cold boot, unlock, confirm Shizuku is running.
2. Wait ~2 minutes.
3. One-click once. Do not retry in the same boot.
4. Expect `RESULT=SUCCESS`, `exploit exit=0`, `uid=0`, KernelSU loaded.

No flashing is required. The exploit's own log recommends a reboot after
success to clear boot-scoped driver state.

## Release

`Shark-en_2.5.20`, versionCode 1068, APK SHA-256
`584725AD5D64F2296B2743BFD0748D99B47ACF473BFF1C03F8D20E992DDF835C`.

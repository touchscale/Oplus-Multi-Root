# Shark-en 2.6.0

## Added

- OnePlus 16 (PYB110), ColorOS 17.0.2.301
- Kernel `6.18.21-android17-5-g5489049a8442-ab16881216-4k`
- Upstream `libk61821r.so` integration
- Exploit `CVE-2026-99491-6.18 real_cred`

## Validation

- 3/3 cold-boot root success with the 2.5.30 integration build.
- `late-load rc=0`, KernelSU module loaded, `uid=0` in `u:r:ksu:s0`.
- SELinux is restored to Enforcing after the handoff.

## Install

1. Uninstall any previous debug build.
2. Install `Shark-en-2.6.0-stable.apk`.
3. Authorize Shizuku or Wireless ADB.
4. Run One-click root.

Never re-lock the bootloader.

# Xiaomi 15 (dada)

## Status

**3/3. Stable as of 2.5.18.**

## Device

```text
Xiaomi 15 Global
codename dada / 24129PN74G
BP2A.250605.031.A3
OS3.0.303.0.WOCMIXM
Android 16, security patch 2026-08-01
```

Kernel:

```text
6.6.118-android15-8-ge56cf6b09cca-ab15511674-4k
```

## Profile

The kernel string is shared with the POCO C75 (#77), so the app currently
selects the existing `CVE66118` / lake profile. This is a kernel-string match,
not a Xiaomi 15-specific profile.

Three separate clean boots succeeded on the stable 2.5.17 APK (`b8fa6cfb...`) with BakaSU:

```text
RESULT=SUCCESS
exploit exit=0
uid=0(root)
context=u:r:ksu:s0
SELinux Enforcing
KernelSU module loaded
```

## What is still missing

- No Xiaomi 15-specific `boot.img` has been obtained yet; the public
  `OS3.0.303.0.WOCMIXM` package found so far is firmware-only (modem/dsp/abl).
  The profile remains the shared `CVE66118` one, validated on this device 3/3.
- POCO C75 is a separate device; its result does not validate this one, and
  vice versa.
- Release: `Shark-en_2.5.18`, APK SHA-256
  `14E82D5875268F93DE4D1E1197F99119F6D0AA8C6FEFDB6827698CF575667E76`.

Custom manager requests need verifiable provenance; BakaSU is already
supported and does not need a custom addition.


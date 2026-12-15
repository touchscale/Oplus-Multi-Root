# Manager handoff package selection

The 6.1 timer core (`experiments/ic-timer-lpe/core/timer98260.c`) launches the
root manager after the KernelSU late-load handoff.

## Problem

The original code hard-coded `me.weishu.kernelsu` for `am force-stop` and
`am start`. KernelSU Next, SukiSU, FinaSU and the other managers use different
package names, so `am force-stop` returned rc=5120 and the core aborted the
handoff even though root and `kernelsu.ko` were already live (#35).

## Required behavior

1. Read the selected package from `PYB110_MANAGER_PKG`.
2. Fall back to `KSU_PKG` (`me.weishu.kernelsu`) when it is unset.
3. Run `am force-stop '<pkg>'`.
4. Do not fail the handoff when the stop fails; log it and continue.
5. Launch with
   `monkey -p '<pkg>' -c android.intent.category.LAUNCHER 1`.
6. Only fail when the launch itself fails.

The Android app must export the selected manager package:

```kotlin
"PYB110_MANAGER_PKG=${initialManager.pkg}"
```

## Verified test build

#35 Reno16F, APK SHA-256
`E811518C2F7E0FED8998423DDE4550A044458F80A321CE36F8084A6C2C962BCF`:
the APK contains `oppo-reno16f-6.1.157`, `PYB110_MANAGER_PKG`, and the
`am force-stop failed ... trying manager launch anyway` fallback string.

Do not reuse this fix as evidence that the Reno16F profile is stable; its
post-run SELinux context crash is still under investigation.

## Supported manager packages

| Manager | Package |
|---|---|
| KernelSU | `me.weishu.kernelsu` |
| KernelSU Next | `com.rifsxd.ksunext` |
| FinaSU | `me.yuki.fina` |
| BakaSU | `com.resukisu.resukisu` |
| SukiSU Ultra | `com.sukisu.ultra` |
| YukiSU | `org.rouyashiki.yukisu` |
| SukiSU Nova | `com.sukisu.nova` |

The app passes the selected package as `PYB110_MANAGER_PKG`. The core must not
assume that every manager uses `me.weishu.kernelsu`.

## Arbitrary / custom manager

A custom manager is not auto-detected. Adding one requires its exact package,
launcher activity, `libksud.so` (or ksud binary) path, version/UAPI, and
confirmation that its late-load interface matches the loaded KernelSU driver.
Without those, the manager opens with a dead driver handle and support cannot
be claimed. Collect the APK/link and the details before changing the app.

Provenance is mandatory. Do not adopt a manager from an unknown upload, a
re-uploaded APK, or a link without a verifiable official source. Require the
official repository/release page, the source commit/tag, and the signing
certificate; if those cannot be established, decline the request. A manager
APK runs with root and can silently replace the payload, so an unverifiable
APK is not a test candidate.


# PMA110 .300 experimental recruitment

Target device:

```text
OnePlus 16 / Find X9 Ultra PMA110
ColorOS 17.0.2.300
```

Required kernel:

```text
6.12.69-android16-6-gb1d12d482d76-ab16966461-4k
```

Validation build:

```text
Shark-en 2.6.2
versionCode 20602
SHA-256 7f68f9d8dc0d4baeac5817c9c8580b0dc961f2449951216ab3067b6f4a6dfc60
https://github.com/kpgc10kai/Shark-en/releases/tag/Shark-en_2.6.2
```

Managers: KernelSU (default) and KernelSU Next (selectable for gb1d).
CPH2841 + KernelSU and KernelSU Next passed 3/3 clean-boot verification with
the 2.6.2 engine (20623 test build). On PMA110, exp-20620-cph2841 passed one
clean-boot run with KernelSU (ksud 3.3.2) and one with KernelSU Next
(ksud 3.4.2). The final 3/3 verification on the 2.6.2 engine (20623/2.6.2)
is still pending.
Testers coming from 20620 must uninstall it before installing 2.6.2 because
the 2.6.2 versionCode is lower. No support or fix is promised.

## Requirements

```text
- PMA110 / .300
- exact uname -r above
- temporary root is available
- full partition backup can be taken before testing
- clean boot log can be provided
- tester accepts that this is experimental and may brick the device
```

## Required report

```sh
uname -r
getprop ro.product.device
getprop ro.product.model
getprop ro.build.fingerprint
getprop ro.build.version.incremental
```

App:

```text
versionName
versionCode
manager / backend
```

Logs:

```text
- clean boot logcat from boot to app launch
- the app status shown before pressing start
- the full output after the run
```

## Warning

```text
2.6.2 is stable for CPH2841, but PMA110 is not yet 3/3-verified.
Test PMA110 with a backup and do not use it as a daily driver without one.
```

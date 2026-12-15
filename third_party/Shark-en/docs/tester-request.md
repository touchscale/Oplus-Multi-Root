# Tester information request template

Use this when a report is missing the device, kernel, or firmware. The tester
may be new to ADB, so give commands that can be pasted into a PC terminal
exactly as written.

## Rules

- Put `adb shell` in front of every on-device command.
- Start with `adb devices`; explain `device` vs `unauthorized`.
- Never ask the tester to extract `boot.img` if a full OTA link is enough.
- Never ask the tester to flash anything.
- Ask for the complete Logs export, not a screenshot of the last lines.
- One test per clean boot; on failure, reboot before retrying.

## Copy-paste request

```text
Please connect the phone by USB, enable USB debugging, authorize the PC,
and run these from a terminal / Command Prompt on the PC (not on the phone):

adb devices
adb shell uname -a
adb shell getprop ro.build.fingerprint
adb shell getprop ro.build.version.security_patch
adb shell getprop ro.build.version.release
adb shell getprop ro.build.display.id

If `uname` prints your PC's kernel, the `adb shell` prefix is missing.
`adb devices` must show the phone as `device`, not `unauthorized`.

Also attach:

1. The complete Shark-en log (Logs -> Share / Export log).
2. A screenshot of the Shark-en Home card / Unsupported message.
3. Manager name/version and backend (Shizuku / Stellar / Wireless ADB).
4. The exact boot.img or full OTA/firmware for this build.
   A download link is enough; do not flash anything.

No support is promised until the exact kernel image is analyzed and the
result is verified on the device.
```

## Firmware

Prefer the exact full OTA for the reported build. If the tester cannot download
it, ask for the page/direct link only; the maintainer can extract it.

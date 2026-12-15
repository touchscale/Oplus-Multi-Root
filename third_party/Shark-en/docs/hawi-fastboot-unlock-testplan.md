# hawi Superfastboot: locked-device unlock test plan

Date: 2026-12-10
Target: OnePlus 16 PYB110, hawi BDS + `flashing unlock` handler

## Current verified state

On the unlocked OP16:

```text
fastboot flashing get_unlock_ability -> 1
fastboot oem oem-unlock-toggle       -> OKAY
fastboot flashing unlock             -> FAILED (Device already unlocked)
```

The handler reads DeviceInfo through `QCOM_VERIFIEDBOOT_PROTOCOL.VBRwDeviceState`
and only writes when `is_unlocked` is 0. It does not implement `flashing lock`.

## Artifacts to keep

```text
qmcs-bds-unlock.img
SHA-256 A03E8A8D9AD3C11B17F889EF6A731A152EFADCA2E7A283D369728204DD9E21F4

bds-test-backup/qmcs-current.img
SHA-256 1EBF38EA030A90FEC8CACF44735E9D6499E6821945E20FDEBF2F1E92A04E2F59

bds-test-backup/frp-current.img
SHA-256 70E58739BD66593CB5FAFC3F55D6CF908C87CF4722C8749696925291CB116311
```

## Locked-device prerequisites

- A spare locked PYB110, or explicit acceptance that userdata may be wiped.
- FRP and qmcs backups from that exact device.
- A way back to stock: UEFI/uefisecapp, qmcs, persist/efisp, and Android loader.
- Never run `flashing lock`.

## Test sequence

```text
1. Boot hawi Superfastboot on the locked device.
2. fastboot flashing get_unlock_ability
   - record 0 or 1
3. If 0: fastboot oem oem-unlock-toggle
   - record OKAY / FAILED
4. fastboot flashing get_unlock_ability
   - if still 0, stop: FRP path is not usable
5. fastboot flashing unlock
   - record OKAY / FAILED (remote: ...)
6. If OKAY, the handler reboots. Do not interrupt.
7. After reboot, record:
   - fastboot getvar unlocked
   - Android boot / init state
   - whether userdata was wiped
```

## Acceptance

```text
PASS only if:
  oem-unlock-toggle writes FRP
  get_unlock_ability reflects it
  flashing unlock writes DeviceInfo and survives a reboot
  Android still boots or the expected wipe/recovery flow is documented
```

## Stop conditions

- Any TEE / DeviceInfo write failure.
- `init_user0_failed` with data that must be kept.
- Fastboot/BDS hang, or qmcs corruption.
- Any need for `flashing lock`.

Do not use EDL or re-lock the bootloader as part of this test.

## C route: stock ABL warning (validated 2026-12-10)

Use this when the stock FastBoot Mode is reachable. It shows the genuine
stock ABL warning, not a Superfastboot replica.

```text
1. Keep qmcs-bds-mode1.img (VbFakeLock installed) and full hawi boot.efi.
2. Boot Android, then:
     adb reboot bootloader
   (or hardware key combo if adb is unavailable)
3. Confirm:
     fastboot getvar product      -> art
     fastboot getvar unlocked     -> no   (mode1 overlay)
     fastboot flashing get_unlock_ability -> 1
4. Run:
     fastboot flashing unlock
5. The stock ABL warning appears. Select DO NOT UNLOCK THE BOOTLOADER
   with Power.
6. Reboot Android and verify data.

Validated result:
  - warning screen shown
  - DeviceInfo write not observed
  - Android booted, data intact
  - physical BL remained unlocked
```

Do not select UNLOCK. The write-swallow path after confirmation is not yet
validated.
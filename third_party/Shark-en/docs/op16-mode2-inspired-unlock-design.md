# OP16 BL Unlock design (mode2-inspired, qc-hawi)

Date: 2026-12-10
Status: design only. Nothing written to the test unit.
Scope: physically locked PYB110, qc-hawi path, no EDL.

## 1. What gbl-chainload actually does

`CmdFlashingUnlock` in `gbl-chainload/edk2/.../FastbootCmds.c`:

```c
CmdFlashingUnlock -> SetDeviceUnlock(UNLOCK, TRUE)
SetDeviceUnlock    -> IsAllowUnlock check
                   -> SetDeviceUnlockValue(UNLOCK, TRUE)
                   -> "WARNING: data wipe skipped"
                   -> FastbootOkay("")
```

`SetDeviceUnlockValue` writes:

```text
DeviceInfo.is_unlocked = TRUE
ReadWriteDeviceInfo(WRITE_CONFIG)
```

It does **not**:

```text
write RPMB
wipe userdata
show an unlock UI
```

So GBL's `flashing unlock` is a **DeviceInfo unlock**, not a full stock
wipe/record flow. That is the primary unlock mechanism to copy.

## 2. Where the stock warning comes from

GBL FastbootLib's `CmdFlashingUnlock` has no UI. The stock warning is
`DisplayUnlockMenu` in the stock ABL:

```text
QcomModulePkg/Library/BootLib/UnlockMenu.c
  DO NOT UNLOCK THE BOOTLOADER
  UNLOCK THE BOOTLOADER
  Volume / Power
```

The GBL payload can carry a cached stock ABL; when the cached ABL is the
fastboot server, `flashing unlock` reaches the stock `UnlockMenu`.

```text
GBL FastbootLib
  = DeviceInfo unlock, no UI

cached stock ABL
  = UnlockMenu, then DeviceInfo write
```

## 3. OP16 mapping

No efisp / GBL loader exists. The delivery is:

```text
XBL / UEFI
  -> TZ loads patched UefiSecApp
  -> BootNext -> qmcs
  -> BootMenu.efi
  -> cached stock ABL or Superfastboot
```

qmcs layout:

```text
qmcs/EFI/Boot/BootMenu.efi
qmcs/efisp/MemPatchDrv.efi
qmcs/abl/stock-abl.efi            cached .301 LinuxLoader
qmcs/payload/keymaster-301-permanent-critical.img   optional
qmcs/payload/keymaster-stock.img                    recovery
qmcs/payload/mode2-profile.bin                      optional GM2P
```

## 4. Flow A: stock warning (XDA-equivalent)

```text
[device]
1. temp root
2. backup keymaster_a (10 MB), qmcs, uefisecapp_a
3. compose qmcs with BootMenu + MemPatchDrv + cached stock ABL
4. write qmcs first, then patched uefisecapp
5. reboot
6. BootMenu -> "Exit to stock ABL"
7. BootMenu stops USB / returns
8. cached stock ABL starts its fastboot server
```

```text
[PC]
9. fastboot devices
10. fastboot oem oem-unlock-toggle
11. fastboot flashing unlock
12. stock ABL shows DO NOT UNLOCK / UNLOCK
13. user selects with Volume, confirms with Power
14. stock handler writes DeviceInfo
```

Command continuity:

```text
The command is NOT transferred from Superfastboot.
The stock ABL receives it as its own fastboot command.
The host may need to reconnect/re-send.
```

Limits:

```text
- DeepTest may block stock ABL fastboot
- if stock ABL cannot be reached while locked, Flow A is unavailable
- no same-USB-session command handoff
```

## 5. Flow B: Superfastboot DeviceInfo unlock

If Flow A is unavailable:

```text
[PC in Superfastboot]
fastboot oem oem-unlock-toggle
fastboot flashing unlock        -> DeviceInfo write (GBL-equivalent)
fastboot reboot
```

This has **no stock warning UI**. It is the same mechanism as GBL's
`CmdFlashingUnlock`, not a fake "OK".

Then:

```text
- format data if FBE key mismatch
- verify DeviceInfo/ABL state
```

## 6. Flow C: RPMB keymaster patch (optional)

```text
fastboot flash keymaster_a keymaster-301-permanent-critical.img
  -> TZ fail-open loads patched Keymaster
  -> RPMB[0xD]=1 / [0xE]=1
```

This is a separate persistent state change. It is not required if the
DeviceInfo unlock is sufficient for the target device/firmware.

## 7. Command surface

```text
oem oem-unlock-toggle      FRP OEM-unlock-allowed
flashing get_unlock_ability
flashing unlock            DeviceInfo write; no wipe; no UI
flash keymaster_a          optional RPMB route
reboot
```

`flashing unlock` semantics:

```text
IsAllowUnlock must be 1
IsUnlocked must be 0
SetDeviceUnlockValue(UNLOCK, TRUE)
no wipe
OKAY
```

If stock warning is required, use Flow A.

## 8. Gates

```text
Gate 1  patched UefiSecApp loads while physically locked
Gate 2  BootMenu reaches cached stock ABL / Superfastboot
Gate 3  stock ABL fastboot reachable (Flow A)
Gate 4  stock UnlockMenu accepts Volume/Power
Gate 5  DeviceInfo write survives reboot
Gate 6  ABL reports unlocked without fake-lock overlay
Gate 7  unsigned boot flash / boot succeeds
Gate 8  FBE/data state documented
```

Gate 1 remains the largest unknown.

## 9. Verification

```text
1. getvar unlocked -> yes from a build without fake-lock overlay
2. remove qmcs/UefiSecApp hooks -> stock state still unlocked
3. reboot -> still unlocked
4. unsigned boot flash -> boot
5. stock ABL or real Superfastboot state
6. FBE/data explanation
```

## 10. Recovery

```text
- stock keymaster image in qmcs (if Flow C used)
- stock qmcs / uefisecapp backups
- BootMenu / Superfastboot reachable for restore
- no EDL: broken UefiSecApp or keymaster can strand the unit
- permanent RPMB write is not undone by restoring keymaster partition
```

## 11. Non-goals

```text
- no flashing lock
- no EDL
- no claim that a UI-only warning equals an unlock
- no claim that keymaster RPMB patch equals the stock wipe/record flow
```

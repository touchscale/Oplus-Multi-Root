# OP16 qc-hawi unlock flow (XDA-equivalent design)

Date: 2026-12-10
Status: design only. Nothing written to the test unit.

## XDA mapping

```text
XDA / Find X9 Ultra                 OP16 / qc-hawi
----------------------------------  ----------------------------------
temporary root                      temporary root (Shark-en)
patched ABL + EFI on efisp          patched UefiSecApp + qmcs EFI
GBL bootloader / GBL FastbootLib    BootMenu / Superfastboot FastbootLib
mode2 KeyMaster spoof               optional (not required for RPMB)
oem-unlock-toggle                   oem oem-unlock-toggle
flashing unlock                     flashing unlock (DeviceInfo)
format data                         format data
RPMB unlock                         keymaster-patcher TA (RPMB)
```

Important: the GBL `flashing unlock` is handled by the **GBL fastboot
implementation**, not by the stock ABL. In
`gbl-chainload/edk2/QcomModulePkg/Library/FastbootLib/FastbootCmds.c`:

```c
{"flashing unlock", CmdFlashingUnlock},
```

```c
CmdFlashingUnlock -> SetDeviceUnlock(UNLOCK, TRUE)
SetDeviceUnlock    -> IsAllowUnlock, SetDeviceUnlockValue, no wipe
```

So the XDA flow is:

```text
GBL bootloader
  fastboot oem oem-unlock-toggle
  fastboot flashing unlock       (GBL FastbootLib -> DeviceInfo)
  format data
```

The stock ABL is not the screen that handles that command.

The essential OP16 substitution is:

```text
patched UefiSecApp BootNext -> qmcs BootMenu
```

which runs before the stock ABL, like GBL does on the X9 Ultra.

## Required fastboot surface

```text
oem oem-unlock-toggle      FRP OEM-unlock-allowed bit
flashing get_unlock_ability
flashing unlock            DeviceInfo is_unlocked (no wipe/FBE work)
flash keymaster_a          patched keymaster TA (RPMB)
```

`flashing unlock` alone does not update RPMB. GBL's handler writes DeviceInfo
and explicitly skips the wipe. The actual persistent bootloader state change
comes from the patched Keymaster TA writing RPMB[0xD]=1 / [0xE]=1.


## Payloads

```text
qmcs/EFI/Boot/BootMenu.efi       rebuilt with the commands above
qmcs/efisp/MemPatchDrv.efi       existing qc-hawi AVB hook
qmcs/payload/keymaster-301-permanent-critical.img
qmcs/payload/keymaster-stock.img
uefisecapp-301-patched.img       BootNext -> qmcs
```

The `.301` permanent/critical keymaster was reproduced offline:

```text
stock SHA-256   ACFBE07B66AC6A592D53A3999754AF88F8D26A9281D0E38CEC22AD7D79B71790
patched SHA-256 10FB594215850DB3FC194AC8DCE8D9587DC54501994C039645742EFEE4B63B19
effect          rpmb[0xD]=1, rpmb[0xE]=1
```

## Flow

### Phase 1: device setup (root shell, before reboot)

```text
1. temp root on the locked unit
2. back up keymaster_a (full 10 MB), qmcs, uefisecapp_a
3. compose qmcs with BootMenu/MemPatchDrv and keymaster payloads
4. write qmcs, then patched uefisecapp (never the reverse)
5. reboot
6. wait for BootMenu / Superfastboot to appear
```

At this point the device is **already inside Superfastboot**. Nothing below is
a boot-chain stage.

### Phase 2: host commands while the device is in Superfastboot

```text
[PC] fastboot oem oem-unlock-toggle
     fastboot flashing get_unlock_ability
     fastboot flashing unlock
     fastboot flash keymaster_a keymaster-301-permanent-critical.img
```

`oem-unlock-toggle` runs **inside Superfastboot** and only sets the FRP
OEM-unlock-allowed bit. It does not unlock by itself.

`flashing unlock` is the DeviceInfo-side unlock. The actual RPMB unlock is the
`flash keymaster_a` step.

### Phase 3: reboot and verify

```text
7. reboot
8. Keymaster TA writes RPMB; verify fastboot getvar unlocked
9. if Android data fails, format data only after accepting the loss
```


## Gates

```text
Gate 1  patched UefiSecApp loads while physically locked
Gate 2  BootMenu reaches Superfastboot
Gate 3  fastboot flash keymaster_a works
Gate 4  TZ fail-open loads patched Keymaster
Gate 5  patched Keymaster writes RPMB
Gate 6  ABL reports unlocked and Android boots
```

Gate 1 is unproven. TZ fail-open covers the TA hash/segment check, but UEFI may
verify UefiSecApp separately.

## Recovery

```text
- keymaster stock image on qmcs
- qmcs / uefisecapp stock backups
- no EDL assumed
- keep Superfastboot reachable to restore keymaster
- permanent RPMB write is not reversed by restoring the keymaster partition
```

## Stop conditions

```text
- patched UefiSecApp does not load when locked
- no Superfastboot after reboot
- keymaster write fails or Android stops booting
- need for EDL
```

Never run `flashing lock` as part of this flow.

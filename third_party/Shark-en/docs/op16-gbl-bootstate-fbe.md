# OP16 gbl-root-hawi: bootstate spoof / FBE notes

Date: 2026-12-09
Device: OnePlus 16 PYB110, ColorOS 17.0.2.301, slot `_a`, BL unlocked

## Working states

- `fastboot-only` (`0x6AA4` CBZ -> B): Android boots.
  `verifiedbootstate=orange`, `flash.locked=0`,
  `vbmeta.device_state=unlocked`.
- `ADRL-only` (`0x2A804..0x2A80A`): Android boots.
  `vbmeta.device_state=locked`, `verifiedbootstate=orange`,
  `flash.locked=0`.
- `ADRL + fastboot`: Android boots with the same properties.

## Failing states

- Full 22-byte patch.
- bootstate-only group (`0x23474`, `0x248E8`, `0x24A10`).
- `0x248E8` alone.
- `0x24A10` alone.

All end in `misc`:

```text
--reason=init_user0_failed
--prompt_and_wipe_data
```

`0x23474` alone boots, so the final bootstate value/sink is the
userdata-breaking change.

## TEE / KeyMaster observations

`gbl-chainload` Qseecom hook source documents:

```text
0x201  SET_ROT
0x208  SET_BOOT_STATE  IsUnlocked @16, Color @52
0x218  FBE_SET_SEED    DO NOT MUTATE
0x219  GENERATE_FRS_AND_UDS
```

The source explicitly notes that spoofing KeyMaster verified-boot state can
prevent previously wrapped FBE keys from unwrapping, requiring a `/data`
format.

## What format can and cannot fix

A format can only help if the new userdata/metadata FBE keys are created under
the same boot state that will be used afterwards.

- Formatting in Skyward recovery or via stock `fastboot -w` creates keys under
  the real unlocked state; booting the full locked-spoof later can mismatch
  again.
- Formatting/creating userdata from the full gbl-root-hawi Android init under
  the spoofed state is the only configuration with a plausible match.
- Even then, the same spoof must remain fixed on every boot.

## Next experiment

Build a Qseecom **observer** EFI (no mutation) and log:

```text
0x201, 0x208, 0x218, 0x219
```

The observer must be loaded before ABL, via the customloader/BDS path. It must
not write userdata or change the bootstate.

## Successful full-hawi boot after manual format (2026-12-09)

Sequence that worked:

```text
1. Write full hawi: uefisecapp B0EB, qmcs 1EBF, boot.efi 0F8E, MENU.ID
2. Boot Skyward recovery
3. Manually format userdata/metadata from the recovery UI
   (do NOT use mke2fs from the shell)
4. Clear BCB and boot with the full hawi boot.efi
5. Android boots; userdata is created fresh under the locked/bootstate
   spoof, so the FBE keys match this state
```

Do not change the bootstate build afterwards without another format; a
different state can make the freshly-created FBE keys fail to unwrap again.

ADB is unavailable immediately after the format because USB debugging was
reset with userdata. Re-enable Developer options/USB debugging if needed.
## Verified after successful boot

```text
ro.bootmode               normal
ro.boot.verifiedbootstate green
ro.boot.flash.locked      1
ro.boot.vbmeta.device_state locked
build                     C.545fbdf-2d227cf-2d27968
```

This is the Android property view. Physical bootloader state is not changed by
this build; TEE/Strong attestation still needs a separate check.
## TEE attestation verified

Key Attestation 2.0.3 on the booted full-hawi system:

```text
Bootloader is locked
Certificate chain: T=TEE
manufacturer: OnePlus
Google remote key provisioning
```

So the full bootstate patch reaches KeyMaster/TEE, not only Android
properties. Physical fastboot still reports `unlocked: yes`; this is a TEE
attestation spoof, not a physical re-lock.
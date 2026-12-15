# OP16 .301 stock restore manifest

Date: 2026-12-10
Build: C.545fbdf-2d227cf-2d27968
Source OTA: `D:\Users\jntm1-2\Downloads\6ea9429e7ba24119b5e83402c2bf92f6.zip`
Extracted: `ota-6ea9\extracted2\`

## OTA images (slot-agnostic)

| Image | SHA-256 | Flash target |
|---|---|---|
| boot.img | EF143C10C71324E27A5A9B27AA79C3C06C7441B0A06E0C746EE22BC5BFA33783 | boot_a / boot_b |
| init_boot.img | 47289F1E9914A0F96C915A4AD9D5C657C8B3384CC0AED596C0B5E7F4C03D40C6 | init_boot_a / init_boot_b |
| vendor_boot.img | AB2537CB2F97F2E6D33713DF472CE152156AECBD776930D2817423AEC81044FB | vendor_boot_a / vendor_boot_b |
| vbmeta.img | 9A69512FA829F43A66A0557EBDB2752357390D4CE60D28A7E7698A1694E586E9 | vbmeta_a / vbmeta_b |
| vbmeta_system.img | D015A75626C419E40541EA5A575A4F1FE58AA501727360E0901F8E9C5410C7D4 | vbmeta_system_a / vbmeta_system_b |
| vbmeta_vendor.img | D0D95E269A4F5FB6A29D836B884CBFA15C10184E6A259C519E11A00D3BD7E40C | vbmeta_vendor_a / vbmeta_vendor_b |
| dtbo.img | D902A2813E20B195B18636295D68AC664DE94DA90EBC2417A52EF99FC66B5D33 | dtbo_a / dtbo_b |

## OTA images for non-slot partitions

| Image | SHA-256 | Target |
|---|---|---|
| keymaster.img | ACFBE07B66AC6A592D53A3999754AF88F8D26A9281D0E38CEC22AD7D79B71790 | keymaster_a / keymaster_b |
| uefisecapp.img | C751F54A16FBAF82C3BAC238D4248396AD60AA8200FEE32A60DB4791C14B1184 | uefisecapp_a / uefisecapp_b |
| uefi.img | 3C5A5E3C7F964B4693BA8C479B3B7F0A6331D535158A13920E61667899050D29 | uefi_a / uefi_b |
| android_esp.img | B925EB10C8858B860D321F3A8E9ADEA8157FA3756F68741652B062105B456E5C | android_esp_a / android_esp_b |

## Not in OTA

```text
qmcs
persist
oplusreserve1
frp
misc
metadata / userdata
```

Stock baselines:

```text
op16-gbl301-test-v2\rollback\qmcs-stock.img       0FD4FEE0D83DF2E4248572753953888F6D1AB86F716AEE3237F3BF66AAE42673
op16-gbl301-test-v2\rollback\persist-stock.img    144737AAFE81627561C97433C0FEEFC1D39A8D9B0FC4CD7D4D2E83C154E9DA8B
```

These are stock baselines, not the state immediately before the last hawi
write.

## Flash order

```text
1. boot / init_boot / vendor_boot / dtbo  a,b
2. vbmeta / vbmeta_system / vbmeta_vendor a,b
3. keymaster / uefisecapp / uefi / android_esp
4. qmcs / persist if returning to stock
5. misc: leave zero / clear BCB
```

Do not run `fastboot flashing lock` until all hashes and boot are verified.

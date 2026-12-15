# Redmi K80 (zorn) — 6.1.157

Stable since **Shark-en 2.5.23**.

## Device / firmware

- Model: Redmi K80 `24117RK2CC`
- Codename: `zorn` (China)
- Firmware: HyperOS 4 `OS4.0.3.0.XOKCNXM`, Android 17
- Kernel: `6.1.157-android14-11-g2de7246565ac-mi`
- Manager: KernelSU, Shizuku backend

## Verified images

```text
OTA SHA-256
A9B8A3AFD3D8384EB0273FCBF5B4B3A3D8790832A5CC8E50D23E61E6ECBABF99

boot.img SHA-256
B0C005BEF433CCF00709526F2B3BA7FFFD33D1D795274F3042AF024FF0935DD1
```

The boot image was extracted from the official full OTA; the kernel string was
matched exactly before deriving the profile.

## Profile

Dedicated `CVE61157_K80` / `k80-6.1.157` profile. It is not reused from another
6.1.157 device.

```text
k_itimer.it            0x78
timer site             0xffffffc0081b11b8  (low21 0x1b11b8)
copy_process site      0x0b79e4            (dup_task_struct alloc return)
task_struct.cred       0x838
task_struct.real_cred  0x830
cred.uid               0x4
selinux_state          0xffffffc00a36b4f8
panic_on_warn          0xffffffc00a11ae0c
root_user              0xffffffc00a141c20
init_user_ns           0xffffffc00a141990
init_ucounts           0xffffffc00a1434d8
init_groups            0xffffffc00a142f40
```

The runner is `libk61157k80.so`, built from the 6.1 core with
`-DIC_PROFILE_K80_61157`.

## Verification

Test build `2.5.22-exp / 9028` (run `47335053972`,
APK SHA-256 `4613F72BACAD418BCE6B9A2325526CFB72C52A064BE95D0AABC6E195F50E1C46`).

3/3 separate clean boots:

- `uid=0(root)`, `context=u:r:ksu:s0`
- KernelSU late-load, `KSU_LOADED`
- SELinux Enforcing after the run
- `exploit exit=0`, no reboot/hang/post-run crash

## Stable release

Shark-en **2.5.23**, versionCode `1071`.

```text
APK SHA-256
B16D8FA74E821AF6756920FA0B4DA22D098E92AA8351477CE2BD845E811A5787

Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```

https://github.com/kpgc10kai/Shark-en/releases/tag/Shark-en_2.5.23

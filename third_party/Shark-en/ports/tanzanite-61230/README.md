# Redmi Note 14 4G (tanzanite) — 6.12.30

Stable since **Shark-en 2.5.24**.

## Device / firmware

- Model: Redmi Note 14 4G `24117RN76G`
- Codename: `tanzanite` (Global)
- Firmware: HyperOS 3 `OS3.0.303.0.WOGMIXM`, Android 16
- Kernel: `6.12.30-android16-5-g6e872b4863d6-ab13847919-4k`
- Manager: KernelSU, Shizuku backend

## Verified images

```text
recovery ROM MD5
8fd3c45ff687d38ff884deef46aa762c

boot.img SHA-256
A5DB10906AA5790720C099EB4E5DD7399DCE8D6D0092CE3E56038BECDBF926D9
```

The boot image was extracted from the official recovery ROM; the kernel
string was matched exactly before deriving the profile.

## Profile

The existing 6.12 core was extended with a tanzanite profile:

```text
k_itimer.it            0x78
timer site             0xffffffc0801e1a14  (low21 0x1e1a14)
copy_process site      0xd1598             (dup_task_struct alloc return)
task_struct.cred       0x900
cred.uid               0x8
selinux_state          0xffffffc0826784b8
panic_on_warn          0xffffffc0823eafe0
root_user              0xffffffc0824117a0
init_user_ns           0xffffffc082411528
init_ucounts           0xffffffc082413138
init_groups            0xffffffc082412c68
```

The runner is `libk61269.so`, selected by the exact kernel string.

## Verification

Test build `2.5.23-exp / 9030` (run `47370055157`,
APK SHA-256 `71C6A41FDE377BA11FFAA9755F7A9568E7FFC4D23C903C91C2DFD221841C2CD3`).

Three consecutive clean boots (5, 6, 7):

- `BOOT_REASON=reboot`
- `uid=0(root)`, `context=u:r:ksu:s0`
- KernelSU late-load, module resident
- SELinux Enforcing
- `exploit exit=0`, no reboot/hang/post-run crash

Boot 4 was excluded because it was a `kernel_panic` boot.

## Stable release

Shark-en **2.5.24**, versionCode `1072`.

```text
APK SHA-256
ACCD0402796F68017E40344579A014708F1F57DD32586ECE105BD0C17D013249

Signer certificate SHA-256
46beebf04ca1e4675b4a1db9f00a8eadcce82450362750d46efba3a6e2bf02c1
```


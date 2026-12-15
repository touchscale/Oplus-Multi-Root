# realme GT8 Pro (RMX5200) CVE-2026-99491 profile

- Source: https://github.com/miaocuijiaoo/CVE-2026-99491-Root (MIT)
- Device: realme GT8 Pro (RMX5200)
- OS: Android 17 / RMX5200_17.0.1.201(CN01)
- Kernel: 6.12.69-android16-6-g5fd39602326e-ab16372235-4k
- Method: Shizuku shell -> exp --mode=real_cred --ksu -> KernelSU v3.3.2 LKM

Files:

- `profile.json`: BTF offsets and symbol addresses for this build.
- `ko-syms.txt`: kernel symbol table used by ko_patch.
- `exp`: compiled aarch64 exploit from the source release APK.
- `exp.c`, `ko_patch.c`, `ksu_boot.c`, `ksu_boot.h`, `profile.h`,
  `parked.h`: the corresponding 6.12 port sources.

The LKM, ksud, long-name symbol table and profile.json copies used by the APK
are under `apk/assets/`.  The APK package is `com.littlecodesauce.cve99491`
to avoid the Oplus `com.oplus.*` reserved-name signature check.

Only the exact kernel build above is covered by this profile.

# Third-party notices

- `src/exp.c`, `src/ko_patch.c`, `src/ksu_boot.c/.h`, `src/vuln_precheck.h`,
  `src/ko_syms_5.15.178.txt` and the baseline profile are derived from
  [woshigenm/CVE-2026-99491](https://github.com/woshigenm/CVE-2026-99491)
  (GPL-2.0-only).
- `profiles/rmx5200-6.12.69/*`, `apk/assets/*` and the 6.12 port sources are
  from [miaocuijiaoo/CVE-2026-99491-Root](https://github.com/miaocuijiaoo/CVE-2026-99491-Root)
  (MIT License).
- The APK embeds Shizuku API/Provider 13.1.5 classes
  ([RikkaApps/Shizuku-API](https://github.com/RikkaApps/Shizuku-API), Apache-2.0).
- `tools/extract-vmlinux` is from the Linux kernel (GPL-2.0-only).
- KernelSU protocol/constants follow [tiann/KernelSU v3.3.2](https://github.com/tiann/KernelSU)
  (runtime interface only; no KernelSU source is vendored).
- The whole project is distributed under GPL-2.0-only; see `LICENSE`.

- `apk-multi/jniLibs/arm64-v8a/lib*.so` are unmodified native runners from
  [kpgc10kai/Shark-en](https://github.com/kpgc10kai/Shark-en) at commit
  `d50650c9dcffe3387d39025fad81d815f5dff43f` (GPL-3.0).  The corresponding
  source is vendored under `third_party/Shark-en/`; the multi-model wrapper in
  `apk-multi/` is distributed under GPL-3.0 (see `apk-multi/LICENSE`).

- `apk-multi/jniLibs/arm64-v8a/libtimer98260.so` is built from
  [Zjns/CVE-2026-98260](https://github.com/Zjns/CVE-2026-98260) `timer/`
  (MIT License); source is vendored under `third_party/CVE-2026-98260-timer/`.

- `apk-multi/assets/uhidroot_tool`, `late-load.sh` and the Find N5 profile
  calibrator are from [aapplle/uhidroot](https://github.com/aapplle/uhidroot)
  (GPL-2.0). Source is vendored under `third_party/uhidroot/`.

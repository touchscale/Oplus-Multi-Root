# Active test builds

Stable baseline: **2.6.0** (`891f9d994a1d2462914dd68e7ae67a4a1caab46f1be885714582f8424bdb7c20`, versionCode 20600). The stable source also contains the Pad Go 2 (`g0d62917f9b14`) profile; it is not 3/3-verified and must not be treated as stable support.

Experimental test builds are pre-release APK assets and Actions artifacts;
stable support is published separately and is never represented by these
pre-releases. One row per device/firmware. A region or
model alias may share a row only after the kernel image and derived profile are
verified identical; never infer it from the model name or kernel string alone.

| Issue | Device | Kernel | Run | APK SHA-256 | Version | State |
|---|---|---|---|---|---|---|
| #122 | OnePlus 12 (CPH2573) FinaSU prototype | `6.1.157-android14-11-o-g3d5d51510424` | release | `D68F383862A18240E0AE05F0FC5947348BD4A980700D058143D56A80657EBAD3` | 2.6.0-finasu-release / 20600 | untested on OP12; needs 3/3 clean boots |
| #95 | Redmi Note 14 4G (tanzanite) | `6.12.30-android16-5-g6e872b4863d6-ab13847919-4k` | 47370055157 | `71C6A41FDE377BA11FFAA9755F7A9568E7FFC4D23C903C91C2DFD221841C2CD3` | 2.5.23-exp / 9030 | 3/3; released as stable 2.5.24 |
| #97 | Redmi K80 (zorn) | `6.1.157-android14-11-g2de7246565ac-mi` | 47335053972 | `4613F72BACAD418BCE6B9A2325526CFB72C52A064BE95D0AABC6E195F50E1C46` | 2.5.22-exp / 9028 | 3/3; released as stable 2.5.23 |
| #82 | iQOO Neo 10 (I2405) | `6.6.127-android15-8-g94150e51ff28-ab16242081-4k` | 47241997313 | `21A03091F94ED1BEF8BBBDF488A566B979A24F6BC2DAC359B2A115C16A8F910B` | 2.5.22-exp / 9026 | 0/1; `child report missing (n=0)`; code-side fix needed |
| #69 | Xiaomi Pad Mini (turner) | `6.6.118-android15-8-g0908354dac1b-ab16143355-4k` | 47230764758 | `7236E5389A87D5C1BF9703DF1007C06CA45079AB5CF4F5E0D0CA636C67A4F0AE` | 2.5.22-exp / 9025 | experimental; 3/3 needed |
| #84 | POCO F7 (onyx, OS4.0.2.0) | `6.6.118-android15-8-g0908354dac1b-ab16143355-4k` | 47105735970 | `7C2588504B0F715CCE9410FF82D11555CA9F6ED495DDAB3D4F1C7D79FCD55F59` | 2.5.21-exp / 9022 | promoted to stable 2.5.22 (3/3) |
| #83 | Samsung A56 5G (a56x) | `6.6.127-android15-8-abA566BXXSFDZK1-4k` | 47202037731 | `DC5CCA3B26445C6CDD212840C1C71170632E4512D6A1EDF0FC0A686752481951` | 2.5.22-exp / 9024 | 0/3; child still uid=2000; task cred layout unresolved |
| #85 | POCO M8 Pro 5G (flourite, OS3.0.308) | `6.1.157-android14-11-g78a0a76cd7b7-ab15497637` | 47085513395 | `170F522945150985B5965F0788C2807F5F8B284397F50CC454C938ABBC94D002` | 2.5.20-exp / 9021 | promoted to stable 2.5.21 (3/3) |
| #35 | OPPO Reno16F (CPH2859) | `6.1.157-android14-11-o-g480d2ac7ac4f` | 46866432337 | `E811518C2F7E0FED8998423DDE4550A044458F80A321CE36F8084A6C2C962BCF` | 2.5.16-exp / 9016 | stopped: post-run SELinux context crash |
| #74 | OnePlus Pad Go 2 (OPD2504) | `6.1.157-android14-11-g0d62917f9b14` | 46888782736 | `47E4F5AA668044C803D1C67FB7465FBD247A13E3715A61CFA2F5D95D7CB02464` | 2.5.17-exp / 9026 | 1/3 validated (`RESULT=SUCCESS`, `exit=0`); two more clean boots requested |
| #75 | OnePlus 13R (CPH2691) | `6.1.157-android14-11-o-g00d81d97d759` | 46867978735 | `2FB11E822E131E1E7A1C852D9B3A4478B5C70E4EBB3D777A97A633F5EF30766C` | 2.5.16-exp / 9016 | waiting for tester |
| #66 | OnePlus 12 (CPH2573) | `6.1.157-android14-11-o-g00d81d97d759` | 47407495240 | `E2869C148E3890DE1D4DDD87A4BCB41C89D58BFED4DDC96EAC713AD076858F81` | 2.5.23-exp / 9032 | 3/3 clean boots; added to the stable supported table |
| #87 | Xiaomi 18 Pro (M610BB) | `6.18.21-android17-5-g805aa6adea19-abogki576585092-4k` | 47332238410 | `F56E81966A46DCEA3A7E274B046DF518D09FF58A58411F3B87946EF5B8B6FCC8` | 2.5.22-exp / 9027 | 2/3; third boot blank/restart; closed, no fix planned |
| #24 | Xiaomi Pad 8 (yupei) | `6.6.118-android15-8-g0908354dac1b-ab16143355-4k` | 46192360824 | `cbdb49ccc1c3c6fa80ee9d552e22db521a90594ff0aed9f4fdbbf9b1a0355955` | 2.5.7-exp1 | 1/3; older build; full clean-boot logs still needed |
| #77 | POCO C75 (lake) | `6.6.118-android15-8-ge56cf6b09cca-ab15511674-4k` | 46791274131 | `59FB902783C925EDFB2786F642AD02E6C02726B8018417FD52FDBF53378AB3D1` | 2.5.15-exp / 9015 | waiting for tester |
| #76 / #41 | Redmi Note 14 Pro 5G (malachite) | `6.1.157-android14-11-g22bc711aead3-ab15897457` | 46772464213 | `7FE8E302082B871E4BFBC415F733D1270D2F7C06DBCF904178471BB80FED0E9A` | 2.5.15-exp / 9015 | waiting for tester |
| #73 | Redmi Turbo 4 (rodin) | `6.6.118-android15-8-gf72a02f47f4b-abogki551678766-4k` | 46751727813 | `104D0B790654BC2E2DB14682062EC88159468016AA2D0D82DEC460ABD1E8762C` | 2.5.13-exp / 9013 | waiting for tester |

## Notes

- V2502 (vivo X300 Pro) is stable; the merged runner was retested 3/3 on
  2026-12-05 (run 47534600363, canonical `8614b7d4…`). Its original
  pre-merge 3/3 is recorded in `ports/v2502/README.md`.
- All cached APKs above were checked on 2026-12-02: `classes.dex` contains the
  exact kernel string for the listed device, and versionCode matches the run.
- `2.5.16-exp` is shared by several test builds; verify the run URL or SHA, not
  just the version string. Pad Go 2 was given a unique versionCode (9024) to
  avoid this ambiguity.
- #75 and #66 were verified to contain `CVE61157_CPH2691` and `CVE61157_OP12G00D` respectively, so the shared kernel string does not select the same enum.\n- #75 (13R) has its own profile because BTF `k_itimer.it` is `0x78`; do not map
  it to #66's OP12 profile.
- #74 BTF also uses `k_itimer.it=0x78`.
- #35 is stopped until the tester restores a clean SELinux policy and cold boots. Its APK was verified to contain `oppo-reno16f-6.1.157`, `PYB110_MANAGER_PKG`, and the manager-launch fallback.



























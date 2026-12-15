# Profile triage checklist

Use this before answering any device/kernel issue. The goal is to prevent
model-name or region inference from replacing an exact trace. A region/model
alias is acceptable only after the boot image and derived profile are verified
identical.

## Mandatory trace

For the exact `uname -r` string, record all five lines:

```text
uname -r (verbatim):
PROFILE_BY_RELEASE entry:
ExploitKind / profile:
BuildConfig gate (ALLOW_EXPERIMENTAL_PROFILES):
expected runtime result:
```

If any line is missing, do not claim supported/unsupported. Ask for the missing
evidence or mark it unverified.

## Where to check

1. `app/app/src/main/java/com/shark/kty/MainActivity.kt`
   - `PROFILE_BY_RELEASE`
   - `resolveExploit()` and `resolveHyperOs4Variant()`
   - `ALLOW_EXPERIMENTAL_PROFILES` / `UNSUPPORTED` branch
   - the runner selection (`lib*.so`) for the enum
2. The actual APK, not only source:
   - About/versionCode from a screenshot or video
   - `classes*.dex` strings for the kernel and enum
   - the release workflow's `SHARK_ALLOW_EXPERIMENTAL` value
3. Logs:
   - `PROFILE_*`, `site`, `low21`, `[cred]`, `RESULT`, `EXIT`

A kernel string present in an APK is not proof of support. The string must reach
a mapped enum and survive every runtime gate.

## Known families (do not mix)

| Kernel prefix | Family | Example |
|---|---|---|
| `6.1.157` | CVE61157 | Ace5 / X7 Pro / F8 Pro / flourite |
| `6.6.118` | CVE66118 | F7 / X7 Pro HyperOS 4 / X8 Pro Max |
| `6.12.69` | CVE61269 | Note 15 / Xiaomi 17 |
| `6.18.21` | CVE61821 | Xiaomi 18 Pro / Pad 9 Pro Max |
| `6.6.127` | 6.6 probe | iQOO Neo 10 / Samsung A56 (unverified) |

Similar model names are not evidence. POCO F7 is `CVE66118_F7`; it is not
`CVE61157` and is not the X7 Pro/F8 Pro family.

## F7 incident

- The F7 kernel was mapped correctly to `CVE66118_F7`.
- The stable APK had the string and enum, but `ALLOW_EXPERIMENTAL_PROFILES`
  converted it to `UNSUPPORTED` at runtime.
- The first reply incorrectly called it `CVE61157` and blamed an old APK.
- The screenshot/video showed `2.5.20 (1068)`, which already disproved the
  "old APK" theory.

## Before posting

- Does the reply contain the exact `uname -r`?
- Does it name the enum and the gate, not just the model?
- If saying "old APK", is there an About/versionCode screenshot or log?
- Is a hypothesis labeled as a hypothesis?
- Is the required input (boot.img / OTA / full Logs) explicit?

# FinaSU versions and the manager handoff

The manager native library name changed between releases.

| release | manager | UAPI | native library |
|---|---|---|---|
| 1.8.3 | 33245 | 6 | `lib/arm64-v8a/libksud.so` |
| 2.0.2 | 33394 | 7 | `lib/arm64-v8a/libksud.so` |

Both official APKs use `libksud.so`. A repacked 1.8.3 APK seen in #122 had
`libsud.so` instead, with the same byte size as the official `libksud.so`.
The manager looks up `nativeLibraryDir/libksud.so`, so a repack that only
renames the file leaves the manager unable to find its own daemon.

## Shark-en resolution

The stage now tries, for `me.yuki.fina`:

```text
libsud.so  (repacked 1.8.3)
libksud.so (official 1.8.3 and 2.0.2)
/data/adb/ksu/bin/ksud (fallback)
```

`libsud.so` first keeps the known repacked layout working; `libksud.so` covers
the official APK.

## UAPI

1.8.3 is UAPI 6 and therefore matches the KernelSU 3.3.1 module used by the
current OP12 chain. 2.0.2 is UAPI 7 and needs a matching FinaSU kernel module;
updating the manager alone is not enough.

## Verified on #122

With the official 1.8.3 APK (`cd2d620a...ba75`) and the dual-name stage:

```text
pkg=me.yuki.fina
apk=/data/app/.../base.apk
direct=.../lib/arm64/libsud.so file=no
direct=.../lib/arm64/libksud.so file=yes
selected=.../libksud.so
ksud=... version=ksud 1.8.3 (uapi: 6)
late-load rc=0
starting KSU manager after verified handoff
```

The manager opened with root. Three clean boots then passed with the same
result (`pkg=me.yuki.fina`, `selected=libksud.so`, `version=ksud 1.8.3
(uapi: 6)`, `late-load rc=0`). #122 is closed as resolved.

## Remaining

No further build is needed for the FinaSU 1.8.3 handoff. FinaSU 2.0.2 is UAPI 7
and still needs its matching kernel module before it can be supported.

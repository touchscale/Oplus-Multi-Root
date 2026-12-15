# Bundled KernelSU-Next LKM: provenance and 6.12.58 load path

This note answers the two questions about `exploit/payload/v2502_ksu.ko`:
where the binary comes from, and why a module built for `6.12.76-4k` loads
on the `6.12.58-android16-6-...-4k` target.

## Source

| Item | Value |
| --- | --- |
| Project | [KernelSU-Next/KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next) |
| Tag | `v3.4.2` |
| Tag commit | `4c706b5938665866ebe16944a481a7b91e3396af` |
| Release asset | `aarch64_android16-6.12_kernelsu.ko` |
| Asset URL | <https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.4.2/aarch64_android16-6.12_kernelsu.ko> |
| SHA-256 | `67c5d9e9026c52ff4c9b2e681aa81d1884160282ecef71bfa72f53e7a8c211e7` |
| MD5 | `8f16f514631b603686f18cca8b499289` |
| Size | 500,656 bytes |
| Module version | 33355 |
| License | GPL-2.0 (`license=GPL` in `.modinfo`) |

`v2502_ksu.ko` is that release asset byte for byte. It is not rebuilt or
modified in this repository; `ko_patch` runs on the device at load time.

## How the asset is built upstream

KernelSU-Next builds the release LKMs with
`.github/workflows/ddk-lkm-ksu.yml` at the same tag. The `android16-6.12`
matrix entry runs in the DDK container
`ghcr.io/ylarod/ddk-min:android16-6.12-20260828` and executes:

```sh
cd kernel
CONFIG_KSU=m CC=clang make
llvm-strip -d kernelsu.ko
```

The DDK image for this KMI carries the 6.12.76 source tree, so the module's
`.modinfo` says:

```text
vermagic=6.12.76-4k SMP preempt mod_unload modversions aarch64
```

That is the upstream build target, not a claim that the module was compiled
against the vivo 6.12.58 tree.

## Why it still loads on 6.12.58

The vivo target is also an `android16-6.12` KMI kernel. The compatibility
argument has four concrete parts, and the CI workflow checks each one:

1. **The vermagic string is rewritten.** `ko_patch` replaces the old
   `vermagic=` entry with `zermagic=` (so the kernel ignores it) and appends
   a new `vermagic=<uname -r> SMP preempt mod_unload modversions aarch64`
   entry. The new string is exactly the target release. This is the only
   6.12.76-specific metadata in the file.
2. **There are no symbol CRCs to mismatch.** The bundled ELF has an empty
   `__versions` section (0 bytes) and a 1-byte `__version_ext_names`. With no
   `module_layout` or per-symbol CRC entries, `CONFIG_MODVERSIONS` does not
   reject the module on a different build.
3. **Every import resolves by name.** The module has 227 undefined symbols.
   `exploit/payload/v2502_syms.txt` is the Pro's own kallsyms extract; all
   227 names are present in it, and the patched module has zero unresolved
   imports. The five extra table entries are `close_fd`, `full_name_hash`,
   `init_cred`, `security_release_secctx`, and
   `security_secid_to_secctx`. `init_cred` is synthesized by the
   `track_throne` rewrite, which is why a clean patch reports
   `PATCHED=228 MISSING=0`; the other four are unused by this `.ko`.
4. **The module is fully relocatable.** It contains no linked addresses from
   the 6.12.76 build. `ko_patch` rewrites every import to `SHN_ABS` at
   `link_addr + slide`, so the loaded code uses this boot's addresses.

The on-device result is the final check: the module loads, `/proc/modules`
shows `kernelsv`, `su -c id` returns `u:r:ksu:s0`, and SELinux returns to
Enforcing. A target-KMI rebuild would need the exact vivo 6.12.58 kernel
tree and config, which are not published; the verified path is the official
asset plus the documented, CI-checked rewrite.

## Why `finit_module` instead of `ksud` late-load

The normal Shark path lets the manager's `ksud` late-load the LKM. On this
vendor image that path is blocked before the module parser runs:

- `hooks_defend.ko` registers a `module_notify_list` COMING notifier that
  returns `-EPERM` before `parse_args()`.
- `vr.ko` arms a `sys_exit` tracepoint that kills the uid-0 loader child
  unless its `funcs` qword is cleared first.
- `sig_enforce` rejects the unsigned patched module.
- `module_blacklist` can reject the module name.

The chain therefore clears those gates, forges a uid-0 child with
`CAP_SYS_MODULE`, and calls `finit_module` directly on the patched file with
`allow_shell=1`. `ksud` is still used after the module is live for `install`,
the su shim, and manager crowning, but it is not the loader.

## License and source offer

The bundled binary is the unmodified GPL-2.0 KernelSU-Next release asset.
The complete corresponding source is the upstream repository at tag
`v3.4.2` (commit `4c706b59`), including the `kernel/` directory and the
`ddk-lkm-ksu.yml` build recipe linked above. The local patch tool is
`exploit/src/v2502/ko_patch.c` in this repository, GPL-2.0 like the rest of
Shark-en. No proprietary blobs are added.

## Reproduce the checks

```sh
# 1. The bundled file is the official asset.
curl -fL -o /tmp/kernelsu-next.ko \
  https://github.com/KernelSU-Next/KernelSU-Next/releases/download/v3.4.2/aarch64_android16-6.12_kernelsu.ko
cmp exploit/payload/v2502_ksu.ko /tmp/kernelsu-next.ko

# 2. All 227 imports are covered.
readelf -Ws exploit/payload/v2502_ksu.ko \
  | awk '$7 == "UND" && $8 != "" { print $8 }' | sort -u > /tmp/imports
awk '{ print $1 }' exploit/payload/v2502_syms.txt | sort -u > /tmp/syms
comm -23 /tmp/imports /tmp/syms   # empty

# 3. The patch produces the target vermagic and no imports.
cc -O2 -D_GNU_SOURCE -o /tmp/ko_patch exploit/src/v2502/ko_patch.c
/tmp/ko_patch exploit/payload/v2502_ksu.ko /tmp/patched.ko \
  exploit/payload/v2502_syms.txt 0x0 \
  6.12.58-android16-6-g7dd0640b94c9-abogki583693127-4k
# PATCHED=228 MISSING=0 VERMAGIC=6.12.58-...
readelf -p .modinfo /tmp/patched.ko | grep vermagic
```

The `runner-build` workflow runs these checks on every pull request,
canonicalizes the clean build and the checked-in `libv2502.so` with
`llvm-objcopy` (LLD does not keep `.shstrtab` in a stable order), requires a
byte-for-byte match, and checks that the APK packages that file byte for byte.

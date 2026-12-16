# 1.24-multi

- 真我 GT8 Pro 17.0.0.106（`6.12.69-android16-6-g242e1a07f878`）新增 CVE-2026-99491 标定 profile。
- 该构建现在同时提供 99491、98260 Timer、98260 Shark 三个入口。
- 修正 g242 的 Timer profile：`selinux_blob_off` 由 0x8 改为 BTF 实测的 0x0。

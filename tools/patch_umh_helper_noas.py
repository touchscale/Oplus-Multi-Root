#!/usr/bin/env python3
"""Create the allow_shell-off variant of the UMH helper.

libumh_helper.so is a static C binary whose two execl() paths hardcode
`--allow-shell`.  When the app's checkbox is off we need the same helper
without that argv element.  Patch the argument registers instead of
shipping a second source tree.

Two call sites:
  0x401804: ksud late-load --allow-shell --kmi KMI --package-name PKG
  0x401844: ksud late-load --allow-shell --package-name PKG
The patched sequences drop --allow-shell and shift the remaining args.
"""
import os
import struct
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "apk-multi", "jniLibs", "arm64-v8a", "libumh_helper.so")
DST_LIB = os.path.join(ROOT, "apk-multi", "jniLibs", "arm64-v8a", "libumh_helper_noas.so")
DST_ASSET = os.path.join(ROOT, "apk-multi", "assets", "umh_ksu_helper_noas")

BASE = 0x400000
# va: (expected old word, new word)
PATCHES = {
    0x40180C: (0xAA0503E7, 0xAA0503E6),  # mov x7,x5      -> mov x6,x5
    0x401810: (0xD0000486, 0xD0000485),  # adrp x6        -> adrp x5
    0x401814: (0xD0000484, 0xD0000483),  # adrp x4        -> adrp x3
    0x401818: (0xD0000483, 0xD503201F),  # adrp x3        -> nop
    0x401820: (0xAA1503E5, 0xAA1503E4),  # mov x5,x21     -> mov x4,x21
    0x401824: (0x913A00C6, 0x913A00A5),  # add x6,#0xe80  -> add x5,#0xe80
    0x401828: (0x913A4084, 0x913A4063),  # add x4,#0xe90  -> add x3,#0xe90
    0x40182C: (0x913A6063, 0xAA1F03E7),  # add x3,#0xe98  -> mov x7,xzr
    0x401848: (0xD0000484, 0xD0000483),  # adrp x4        -> adrp x3
    0x40184C: (0xD0000483, 0xAA0503E4),  # adrp x3        -> mov x4,x5
    0x401850: (0x913A0084, 0x913A0063),  # add x4,#0xe80  -> add x3,#0xe80
    0x401854: (0x913A6063, 0xAA1F03E5),  # add x3,#0xe98  -> mov x5,xzr
}

def main():
    d = bytearray(open(SRC, "rb").read())
    for va, (old, new) in PATCHES.items():
        off = va - BASE
        got = struct.unpack_from("<I", d, off)[0]
        if got != old:
            raise SystemExit(f"{hex(va)}: expected {hex(old)}, got {hex(got)}")
        struct.pack_into("<I", d, off, new)
    for dst in (DST_LIB, DST_ASSET):
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        open(dst, "wb").write(d)
        print("wrote", dst)

if __name__ == "__main__":
    main()

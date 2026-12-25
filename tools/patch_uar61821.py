#!/usr/bin/env python3
"""给 143204 引擎 (uar61821) 打两个补丁：

1) aux L 准备失败（"leak aux L preparation failed" / "filter state ambiguous"）
   原来直接 distinct_quarantine() —— 打印一行后 pause() 永久卡死，App 只能干等
   840s 超时。改成 mov w20,#0; b <函数收尾> 即"本阶段失败、直接返回 0"，
   主循环会继续跑后面还没试过的阶段。

2) aux 线程就绪等待 2s → 4s（40b89c: movk x0,#0x7735,lsl 16 → #0xEE6B）。
   等的是 aux 线程置位的 ctx+0x98；线程刚 pin 完 CPU 就置位，正常几百微秒，
   2s 对满载的 8 核来说偏紧，翻倍不影响失败时的总时长太多。
"""
import struct, sys

BASE = 0x400000
PATCHES = {
    0x40B89C: 0xF2BDCD60,  # movk x0, #0xEE6B, lsl #16  (4s)
    0x40CBE8: 0x52800014,  # mov w20, #0
    0x40CBEC: 0x17FFFB84,  # b 0x40b9fc (stage 收尾)
    0x40CBF0: 0xD503201F,  # nop
    0x40CBF4: 0x52800014,  # mov w20, #0
    0x40CBF8: 0x17FFFB81,  # b 0x40b9fc
    0x40CBFC: 0xD503201F,  # nop
}
ORIG = {
    0x40B89C: 0xF2AEE6A0,
    0x40CBE8: 0xF00000A0,
    0x40CBEC: 0x911F8000,
    0x40CBF0: 0x97FFDEDC,
    0x40CBF4: 0xF00000A0,
    0x40CBF8: 0x911F0000,
    0x40CBFC: 0x97FFDED9,
}

def patch(path):
    d = bytearray(open(path, 'rb').read())
    for va, want in PATCHES.items():
        off = va - BASE
        cur = struct.unpack_from('<I', d, off)[0]
        if cur == want:
            continue
        if cur != ORIG[va]:
            raise SystemExit('%s: unexpected word at %#x: %#x' % (path, va, cur))
        struct.pack_into('<I', d, off, want)
    open(path, 'wb').write(d)
    print('patched', path)

for p in sys.argv[1:]:
    patch(p)

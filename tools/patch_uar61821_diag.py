#!/usr/bin/env python3
"""143204 引擎 (uar61821) 补丁：
  A) aux 线程就绪等待 2s -> 4s（40b89c movk 立即数）
  B) aux L 准备失败不再 distinct_quarantine()（原来打印后 pause() 永久卡死），
     改成打印诊断后返回 0，让主循环继续后面的 stage
  C) 诊断日志：失败时向 stderr 打印
       stubA(40cbf4): PREPFAIL wait=%d aux=%d errno=%d
       stubB(40cbe8): PREPFAIL io=%d fio=%d errno=%d
     stub 放在新增的 PT_LOAD 段（文件 0x40000 -> VA 0x470000，R|X）。
     新段占用原 GNU_RELRO 的 phdr 槽位（内核不处理 RELRO，静态程序无影响），
     e_phoff/e_phnum 不变，AT_PHDR 仍指向已映射的 0x40。
用法: patch_uar61821_diag.py <原始 uar61821> <stub.bin>
"""
import struct, sys

BASE = 0x400000
STUB_OFF = 0x40000
STUB_VA = 0x470000
SEG_SIZE = 0x1200

ORIG = {
    0x40B89C: 0xF2AEE6A0,   # movk x0,#0x7735,lsl16
    0x40CBE8: 0xF00000A0,   # adrp x0, 423000
    0x40CBEC: 0x911F8000,   # add x0,x0,#0x7e0
    0x40CBF0: 0x97FFDEDC,   # bl distinct_quarantine
    0x40CBF4: 0xF00000A0,
    0x40CBF8: 0x911F0000,
    0x40CBFC: 0x97FFDED9,
}

def b_word(va_from, va_to):
    return 0x14000000 | (((va_to - va_from) // 4) & 0x03FFFFFF)

def main(orig_path, stub_path, out_paths):
    d = bytearray(open(orig_path, 'rb').read())
    stub = open(stub_path, 'rb').read()
    for va, w in ORIG.items():
        got = struct.unpack_from('<I', d, va - BASE)[0]
        assert got == w, 'unexpected word at %#x: %#x' % (va, got)

    struct.pack_into('<I', d, 0x40B89C - BASE, 0xF2BDCD60)          # 4s
    struct.pack_into('<I', d, 0x40CBE8 - BASE, b_word(0x40CBE8, STUB_VA + 0x64))
    struct.pack_into('<I', d, 0x40CBEC - BASE, 0xD503201F)
    struct.pack_into('<I', d, 0x40CBF0 - BASE, 0xD503201F)
    struct.pack_into('<I', d, 0x40CBF4 - BASE, b_word(0x40CBF4, STUB_VA))
    struct.pack_into('<I', d, 0x40CBF8 - BASE, 0xD503201F)
    struct.pack_into('<I', d, 0x40CBFC - BASE, 0xD503201F)

    if len(d) < STUB_OFF + SEG_SIZE:
        d += b'\0' * (STUB_OFF + SEG_SIZE - len(d))
    d[STUB_OFF:STUB_OFF + len(stub)] = stub
    ph = struct.pack('<IIQQQQQQ', 1, 5, STUB_OFF, STUB_VA, STUB_VA,
                     SEG_SIZE, SEG_SIZE, 0x10000)
    d[0x40 + 3 * 56: 0x40 + 4 * 56] = ph          # 替换 GNU_RELRO
    for p in out_paths:
        open(p, 'wb').write(d)
        print('patched', p, len(d))

if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3:])

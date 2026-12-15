#!/usr/bin/env python3
"""Create one profile per line of a CSV manifest (for mass Oplus collection).

CSV header (comma-separated):
  id,device,release,kmi,vmlinux,ko,pick_first

Example:
  findx8,OP5D0B,6.6.50-android15-8-g...,android15-6.6,/fw/findx8/vmlinux,/ksu/lkm-aarch64-android15-6.6_kernelsu.ko,1

Each line must point at the vmlinux and KSU v3.3.2 LKM for that exact build.
Failures are reported per row; successful rows are never silently rewritten.
"""
import csv
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)


def main():
    if len(sys.argv) != 2:
        raise SystemExit('usage: batch_profiles.py manifest.csv')
    ok = fail = 0
    with open(sys.argv[1], newline='', encoding='utf-8') as f:
        for row in csv.DictReader(f):
            rid = (row.get('id') or '').strip()
            if not rid:
                continue
            out = os.path.join(ROOT, 'profiles', rid + '.json')
            args = [sys.executable, os.path.join(HERE, 'mkprofile.py'),
                    '--vmlinux', row['vmlinux'].strip(),
                    '--ko', row['ko'].strip(),
                    '--release', row['release'].strip(),
                    '--device', row['device'].strip(),
                    '--kmi', row['kmi'].strip(),
                    '--id', rid, '--out', out]
            if (row.get('pick_first') or '').strip() not in ('', '0', 'no'):
                args.append('--pick-first')
            print(f'=== {rid} ===')
            r = subprocess.run(args)
            if r.returncode != 0:
                fail += 1
                print(f'[-] {rid}: profile generation failed', file=sys.stderr)
                continue
            hdr = os.path.join(ROOT, 'profiles', rid + '.hppreview.h')
            r = subprocess.run([sys.executable, os.path.join(HERE, 'gen_header.py'),
                                out, hdr])
            if r.returncode != 0:
                fail += 1
                print(f'[-] {rid}: header generation failed', file=sys.stderr)
                continue
            ok += 1
    print(f'[=] done: ok={ok} failed={fail}')
    return 0 if fail == 0 else 1


if __name__ == '__main__':
    sys.exit(main())

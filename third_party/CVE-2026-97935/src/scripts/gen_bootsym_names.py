#!/usr/bin/env python3
"""Regenerate ksymtab_names.h from ksymtab.h for the bootsym helper."""
import re
from pathlib import Path

here = Path(__file__).resolve().parent
engine = here.parent / "engine"
txt = (engine / "ksymtab.h").read_text(encoding="utf-8")
names = re.findall(r'\{"([^"]+)",\s*0x[0-9a-f]+UL\}', txt)
if not names:
    raise SystemExit("no KSYM_TAB entries found in ksymtab.h")
out = ["/* auto-generated from ksymtab.h by gen_bootsym_names.py; do not edit. */",
       "static const char *KSYM_NAMES[] = {"]
out += ['\t"%s",' % n for n in names]
out += ["};", "#define KSYM_NAMES_N (sizeof KSYM_NAMES / sizeof KSYM_NAMES[0])"]
(engine / "ksymtab_names.h").write_text("\n".join(out) + "\n", encoding="utf-8")
print(f"{len(names)} symbols -> ksymtab_names.h")

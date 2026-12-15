# Oplus (OPPO / OnePlus / realme) CVE-2026-99491 + KernelSU 3.3.2 adapter
# Build one exploit binary per device/kernel profile.
#   make PROFILE=oplus-findx8-xxx
#   make headers
#   make build-all

NDK        ?= /opt/android-ndk-r29
API        ?= 24
PROFILE    ?= reference-redmi-k70-5.15.178
SRC        := src
BUILD      := build
DIST       := dist
CC         := $(NDK)/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android$(API)-clang
CFLAGS     ?= -O2 -g -Wall -Wextra -Wno-unused-parameter -fPIE -fstack-protector-strong
LDFLAGS    ?= -pie
PROFILE_JSON := profiles/$(PROFILE).json
HDRDIR      := $(BUILD)/headers/$(PROFILE)
HEADER      := $(HDRDIR)/device_profile.h
TARGET      := $(DIST)/exp-$(PROFILE)
SYMS_OUT    := $(DIST)/ko-syms-$(PROFILE).txt

.PHONY: all header headers build-all clean hostcheck help

all: $(TARGET)

$(HEADER): $(PROFILE_JSON) tools/gen_header.py
	@mkdir -p $(HDRDIR)
	python3 tools/gen_header.py $(PROFILE_JSON) $(HEADER)

header: $(HEADER)

$(TARGET): $(SRC)/exp.c $(SRC)/ksu_boot.c $(SRC)/ksu_boot.h $(SRC)/ko_patch.c $(HEADER)
	@mkdir -p $(DIST)
	@test -x "$(CC)" || { echo "[-] NDK compiler not found: $(CC)"; \
		echo "    set NDK=/path/to/android-ndk-r29"; exit 1; }
	$(CC) $(CFLAGS) -I$(HDRDIR) -I$(SRC) $(LDFLAGS) -o $@ \
		$(SRC)/exp.c $(SRC)/ksu_boot.c $(SRC)/ko_patch.c

syms: $(PROFILE_JSON)
	@if [ -f "$(PROFILE_JSON).syms" ]; then \
		cp "$(PROFILE_JSON).syms" "$(SYMS_OUT)"; \
		echo "[+] $(SYMS_OUT)"; \
	else \
		echo "[!] $(PROFILE_JSON).syms missing: run tools/mkprofile.py --ko <lkm>"; \
	fi

build-all:
	@for f in profiles/*.json; do \
		case "$$f" in *template*) continue;; esac; \
		id=$$(basename "$$f" .json); \
		echo "=== $$id ==="; \
		$(MAKE) --no-print-directory PROFILE=$$id header $(DIST)/exp-$$id || exit 1; \
		$(MAKE) --no-print-directory PROFILE=$$id syms; \
	done

headers:
	@for f in profiles/*.json; do \
		id=$$(basename "$$f" .json); \
		$(MAKE) --no-print-directory PROFILE=$$id header || exit 1; \
	done

hostcheck:
	clang -fsyntax-only -Wall -Wextra -Wno-unused-parameter -I$(SRC) $(SRC)/exp.c
	clang -fsyntax-only -Wall -Wextra -Wno-unused-parameter -I$(SRC) $(SRC)/ksu_boot.c
	clang -fsyntax-only -Wall -Wextra -I$(SRC) $(SRC)/ko_patch.c

clean:
	rm -rf $(BUILD) $(DIST)

help:
	@echo "PROFILE=<id> make             build dist/exp-<id>"
	@echo "make headers                  regenerate all device_profile.h"
	@echo "make build-all                build every non-template profile"
	@echo "make hostcheck                syntax-check the C on the host"

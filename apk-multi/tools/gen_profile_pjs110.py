#!/usr/bin/env python3
"""Generate the GhostLock 4.19 PRIV1 profile for OPPO A2x 5G (PJS110).

Source kernel: PJS110_14.0.0.3100(CN01) boot.img, Linux 4.19.191+
(build date Tue Sep 8 21:39:11 CST 2026).  The kernel has the vulnerable
remove_waiter() (it still clears current->pi_blocked_on), FUTEX_PI and
CONFIG_RANDOMIZE_BASE, and its DRAM base is 0x40000000.

The native side's compiled KIMAGE_TEXT_BASE is 0xffffffc080000000 while this
4.19 image is linked at 0xffffff8008080000.  All offset sections are relative
to _text and therefore portable; the three absolute credential reference
images are emitted as (native KIMAGE_TEXT_BASE + true offset), because
ResolvedAddresses::data_alias() subtracts that compiled base before building
the physical direct-map alias.
"""

import argparse
import pathlib
import struct

ENGINE_KIMAGE_TEXT_BASE = 0xFFFFFFC080000000
RELEASE = b"4.19.191+"
ROUTE_SELECT_STACK = 2


def add(sections, name, fields):
    sections.append((name, fields))


def build(dst):
    sections = []

    add(sections, "meta", [
        ("kernel_major", 4),
        ("recommend_shizuku", 0),
        ("fallback_route", 0),
        ("safe_mode", 0),
    ])

    # Offsets read from the PJS110 4.19.191+ vmlinux (kallsyms + disassembly):
    # pi_lock 0x84c / pi_waiters 0x858 / pi_blocked_on 0x870 are visible in
    # remove_waiter(); prio/normal_prio in __sched_setscheduler(); comm 0x770
    # in __set_task_comm(); seccomp.mode 0x828 in prctl_get_seccomp();
    # real_cred 0x760 in get_task_cred(); tasks 0x4b8 in show_state_filter();
    # sched_task_group 0x340 in sched_move_task(); pid 0x5b8 in sched_show_task().
    add(sections, "task_struct", [
        ("prio", 0x8C),
        ("normal_prio", 0x94),
        ("sched_task_group", 0x340),
        ("pi_lock", 0x84C),
        ("pi_waiters", 0x858),
        ("pi_top_task", 0x868),
        ("pi_blocked_on", 0x870),
        ("pid", 0x5B8),
        ("tgid", 0x5BC),
        ("atomic_flags", 0x580),
        ("real_cred", 0x760),
        ("cred", 0x768),
        ("comm", 0x770),
        ("tasks", 0x4B8),
        ("seccomp", 0x828),
    ])

    # struct cred is 0xa8 bytes.  init_cred has caps 0x3fffffffff at offsets
    # 0x30..0x40 (permitted/effective/bset), user/user_ns/group_info at
    # 0x80/0x88/0x90.  The reference images are linked offsets translated to
    # the native engine's compiled image base (see module docstring).
    add(sections, "cred", [
        ("copy_size", 0xA8),
        ("usage_offset", 0),
        ("usage_value", 0x100),
        ("caps_offset", 0x30),
        ("caps_count", 3),
        ("caps_value", 0x3FFFFFFFFF),
        ("ref_count", 3),
        ("ref0_offset", 0x80),
        ("ref1_offset", 0x88),
        ("ref2_offset", 0x90),
        ("ref3_offset", 0),
        ("ref0_image", ENGINE_KIMAGE_TEXT_BASE + 0x2A7C098),  # root_user
        ("ref1_image", ENGINE_KIMAGE_TEXT_BASE + 0x2A7BEA8),  # init_user_ns
        ("ref2_image", ENGINE_KIMAGE_TEXT_BASE + 0x2A7CF70),  # init_groups
        ("ref3_image", 0),
    ])

    # _text = 0xffffff8008080000.  selinux_enforcing is selinux_state+1
    # (sel_read_enforce loads ldrb [state+1]); selinux_blob_sizes is N/A on 4.19.
    add(sections, "offset", [
        ("init_task", 0x2A725C0),
        ("init_cred", 0x2A7CF78),
        ("empty_zero_page", 0x2DCC000),
        ("root_task_group", 0x2E06380),
        ("selinux_enforcing", 0x3138BD9),
        ("selinux_blob_sizes", 0),
        ("security_hook_heads", 0x27B2F18),
        ("slide_nfulnl_logger", ENGINE_KIMAGE_TEXT_BASE + 0x29DEA28),
        ("slide_loggers_0_1", ENGINE_KIMAGE_TEXT_BASE + 0x29E8CD8),
        ("slide_boot_id", ENGINE_KIMAGE_TEXT_BASE + 0x32F12C4),
    ])

    # boot.img header kernel_addr = 0x40080000; DTB /memory reg starts at
    # 0x40000000.  sizeof(struct mm_struct) was emitted by proc_caches_init's
    # kmem_cache_create_usercopy("mm_struct", 0x3c8, ...).
    add(sections, "kernel", [
        ("kernel_phys_load", 0x40080000),
        ("kernel_phys_offset", 0x40000000),
        ("compact_waiter", 1),
        ("kernelsnitch_collisions", 8),
        ("mm_struct_sz", 0x3C8),
    ])

    # Same execution defaults as the 4.9 PCAM00 profile; these are advisory.
    add(sections, "execution.recommended_cpus", [("main", 0), ("consumer", 1)])
    add(sections, "execution.heap", [
        ("prepare_max_attempts", 4),
        ("prepare_timeout_ms", 240000),
        ("kernelsnitch_timeout_ms", 60000),
    ])
    add(sections, "execution.race", [
        ("route_wait_ms", 1000),
        ("route_done_timeout_ms", 300000),
        ("setup_settle_us", 50000),
        ("state_poll_interval_us", 1000),
    ])
    add(sections, "execution.stages", [
        ("w1_attempts", 15),
        ("w1_settle_us", 100000),
        ("w1_scratch_repair_attempts", 3),
        ("w2_attempts", 15),
        ("w2_settle_us", 100000),
        ("w3_chain_rounds", 3),
        ("w3_attempts", 6),
        ("w3_settle_us", 50000),
    ])
    add(sections, "execution.handoff", [
        ("pre_dispatch_settle_ms", 2000),
        ("module_poll_attempts", 30),
        ("module_poll_interval_ms", 100),
        ("enforce_poll_attempts", 200),
        ("enforce_poll_interval_ms", 100),
    ])
    add(sections, "execution.consumer", [("max_calls", 1), ("burst_calls", 1)])

    # 4.19 uses the pselect/select-stack route (the public 4.19.191 port uses
    # target_419.h PSELECT with waiter_shift=0 and waiter_compact=1).  The
    # select-stack execution defaults are from execution-select-stack.conf.
    add(sections, "route.select_stack", [
        ("waiter_shift", 0),
        ("compact_waiter", 1),
        ("enter_delay_us", 50000),
        ("timeout_us", 200000),
    ])

    body = bytearray()
    body += struct.pack("<IHHHHH", 0x0D000721, 2, 1, 1,
                        ROUTE_SELECT_STACK, len(RELEASE))
    body += b"\x00\x00"
    body += RELEASE
    body += struct.pack("<H", len(sections))
    for name, fields in sections:
        nb = name.encode("ascii")
        body += bytes([len(nb)]) + nb + struct.pack("<I", len(fields))
        for key, value in fields:
            kb = key.encode("ascii")
            body += bytes([len(kb)]) + kb + struct.pack("<Q", value & 0xFFFFFFFFFFFFFFFF)

    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_bytes(body)
    print(f"wrote {dst} ({len(body)} bytes, {len(sections)} sections)")


def main():
    here = pathlib.Path(__file__).resolve().parent
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", type=pathlib.Path,
                        default=here.parent / "assets" / "profile_pjs110_4.19.191.priv1")
    args = parser.parse_args()
    build(args.out)


if __name__ == "__main__":
    main()

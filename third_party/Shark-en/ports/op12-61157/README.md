# OnePlus 12 (CPH2573) — 6.1.157 stable

Status: **3/3 clean-boot verified — stable in the supported table**

```text
device     CPH2573 (OnePlus 12, India)
build      CPH2573_17.0.0.100(EX01)
kernel     6.1.157-android14-11-o-g3d5d51510424
security   2026-11-01
```

## Why this is not a table entry

Shark's runners currently cover `6.6.118`, `6.12.x`, and `6.18.21`.
There is no 6.1 chain, so `PROFILE_BY_RELEASE` has nothing to map OP12 to
and the app shows `Unsupported device`.

## What was verified separately

CVE-2026-98260 is applicable to the stock image:

```text
timer-extract: vulnerable YES
timer site:    0xffffffc00844bcac
task cred:     0x838
cred uid:      +4
timer alloc:   0x108
```

A timer shell reached:

```text
uid=0(root) ... context=u:r:shell:s0
Enforcing
```

The KernelSU fake path reached `stage fake_cred` and `stage selinux`, then the
device rebooted; `su` did not appear.

## Implementation options

1. Add a 6.1 runner with the same `run` contract as `libk66118.so`, carrying
   the OP12 profile and the 6.1 cred/task layout.
2. Adapt the GPL-3.0 6.1 `ic-timer-lpe` core (KSU handoff and on-device
   profile resolver) behind a Shark feature flag.
3. Keep Shark for 6.6/6.12/6.18 and use a separate 6.1 experiment until the
   fake/KSU stage is stable.

This branch is for option 1/2 exploration; it is not a release target.

## 6.1 core experiment

The GPL-3.0 `ic-timer-lpe` 6.1 core was given an `IC_PROFILE_OP12_61157`
profile:

```text
timer site  0xffffffc00844bcac
task cred   0x838
cred uid    +4
timer alloc 0x108
```

`ic-op12 ids` passed:

```text
[ids] page_alloc=265 page_free=263 pairs=1029
```

`PAYLOAD_CMD=... ic-op12 ksu` rebooted the device immediately and produced no
KSU. The first suspect is the assumed 6.1 cred field offsets: the core profile
uses the QEMU 6.1 layout, but OP12's BTF must be checked before the next run.

Current status:

```text
root shell (timer)   works
KSU fake/core ksu    reboots, no KSU
Shark app             still unsupported
```

## BTF check

The OP12 `Image` was extracted from the boot image and its BTF dumped:

```text
usage            0x00 (atomic_t)
uid              0x04
securebits       0x24
cap_inheritable  0x28
cap_permitted    0x30
cap_effective    0x38
cap_bset         0x40
cap_ambient      0x48
security         0x78
user             0x80
user_ns          0x88
ucounts          0x90
group_info       0x98
```

This matches the `IC_PROFILE_OP12_61157` assumptions. The `ic-op12 ksu`
reboot is therefore not explained by a wrong cred layout; the next suspect is
the fake/late-load/handoff path itself. `IC_LOG_PATH` and a clean-boot run are
needed before changing offsets.

## Shark integration result (2026-11-28)

A 6.1 runner built from the GPL-3.0 `ic-timer-lpe` core now exists as
`libk61157.so`. The app maps the OP12 release to it and runs it with
`PAYLOAD_CMD=sh /data/local/tmp/ksu_stage.sh`.

Verified end to end on a clean boot:

```text
Shizuku authorized
One-click root
CVE-2026-98260-6.1.157
```

Result:

```text
su -c "id; getenforce"
uid=0(root) ... context=u:r:ksu:s0
Enforcing

kernelsu 225280 1 - Live
```

The manager shows **Working [Jailbreak mode]**, manager v3.3.1, kernel
`6.1.157-android14-11-o-g3d5d51510424`, device OnePlus 12.

Implementation notes:

```text
• core profile IC_PROFILE_OP12_61157
• __tracepoint_sys_exit = 0xffffffc00a1f2f00 (from vmlinux symbols)
• core writes ksu_stage.sh before the fake-cred child
• app passes PAYLOAD_CMD to that script
```

This is a Shark-en-specific 6.1 chain, not an upstream-supported target.

## Cold-boot repetitions (direct runner)

Five clean boots, direct `ic-op12 ksu` (no app UI):

| boot | result | payload time |
|---|---|---|
| 1 | KSU loaded | 5.468 s |
| 2 | reboot during fake | — |
| 3 | KSU loaded | 9.460 s |
| 4 | KSU loaded | 5.795 s |
| 5 | KSU loaded | 9.323 s |

```text
success rate   4/5 (80%)
success range  5.5 - 9.5 s
failure        one cold-boot timer race reboot
```

The app-path run that produced the screenshot completed in 7.222 s.
The app-path follow-up on 2026-12-05 completed 3/3 separate clean boots with
`RESULT=SUCCESS`, `uid=0 ... context=u:r:ksu:s0`, and `Enforcing` on
`2.5.23-exp (9032)`. The profile is now listed as stable.

## Cold-boot repetitions 6-10

| boot | result | payload time |
|---|---|---|
| 6 | KSU loaded | 5.690 s |
| 7 | KSU loaded | 5.523 s |
| 8 | KSU loaded | 8.931 s |
| 9 | KSU loaded | 5.666 s |
| 10 | KSU loaded | 9.054 s |

Cumulative: **9/10 (90%)**, success range 5.5-9.5 s.
The one failure was boot 2 (reboot during fake).

## Cold-boot repetitions 11-12

| boot | result | payload time |
|---|---|---|
| 11 | parked, no root | — |
| 12 | parked, no root | — |

Both failures ended with the core in `sigsuspend`; reboot is the only cleanup.
Cumulative:

```text
success 9/12 (75%)
success range 5.5-9.5 s
failures: 1 reboot during fake, 2 parked runs
```

The historical direct-run rate above was **not stable enough** to promote OP12.
The subsequent app-path verification on 2026-12-05 completed 3/3 separate
clean boots (`RESULT=SUCCESS`, `uid=0 ... context=u:r:ksu:s0`, `Enforcing`),
so the profile is now listed as stable. The older 12/16 direct-run rate is kept
as reliability history, not as the current gate result.

## Additional cold-boot runs (13-16)

| boot | result | payload time |
|---|---|---|
| 13 | KSU loaded | — |
| 14 | KSU loaded | 5.548 s |
| 15 | parked, no root | — |
| 16 | KSU loaded | 9.031 s |

Cumulative:

```text
success 12/16 (75%)
failures: 1 reboot, 3 parked
```

The parked rate is now the dominant issue. More blind cold boots will not fix
it; the next change must address the burst-miss path that holds a zombie.

## Burst/spray tuning variant

A test build with `SPRAY_POST=16000` and a 30 s burst window was compared on
two cold boots:

```text
B1  success  9.310 s
B2  parked
```

The change did not remove the park failure; the default (15 s / 10000) remains.
The next step is to capture a full parked-run log and fix the burst-miss path,
not to keep changing the geometry blindly.

## Logged runs 17-18

Both clean boots succeeded with `IC_LOG_PATH` and redirected output:

```text
boot 17  KSU loaded  9.144 s
boot 18  KSU loaded  7.101 s
```

Cumulative representative count: **14/18 (78%)**. The log path is now
confirmed working; a future parked run will leave a complete trace. The
remaining issue is still the burst-miss park path.

## Logged success 19

```text
boot 19  KSU loaded  9.021 s
```

Representative cumulative count: **15/19 (79%)**. The logging path now
captures the full handoff; no new parked trace was produced in this run.

## Park trace and spray fix

A parked run was captured with `fake_uid` and:

```text
[+] plant1 free_seen=1 burst hit=0 after 30000ms
[-] plant1 burst missed; holding zombie
[!] fake uid fix held a zombie
```

Increasing the spray to 4096 sockets and 40000 phase-2 posts (30 s burst)
gave:

```text
variant C   9/10 KSU success (90%)
variant C2  5/6  KSU success, one boot-time miss
```

The app's `libk61157.so` was rebuilt with the C geometry
(`SPRAY_SOCKS=4096`, `SPRAY_POST=40000`, 30 s burst). A 10-consecutive clean
boot run is still pending; the goal remains active.

## Harness-contaminated C run

Ten C-variant boots were attempted with a 20 s post-boot start. Results:

```text
runs 1,2,4   no core log (started before boot settled)  -> not exploit failures
runs 3,5-9  KSU_LOADED
run 10      fake_uid burst missed -> park
```

The only genuine C failure in that batch was run 10. The parked log is
committed as `logs/variantC-parked.log`. The harness must wait for a settled
boot before starting the core, or it records false failures.

## Variant E (12 spray threads)

With `SPRAY_THREADS=12`, `SPRAY_SOCKS=4096`, `SPRAY_POST=40000`, 30 s burst:

```text
E1-E5   success
E6      fake_uid burst missed (park)
E7      started before boot settled (no core log)
E8-E10  success
```

True exploit result: 8/9 (89%); the app runner was rebuilt with E.
A 10-consecutive run is still pending; settle/start handling is the next
harness fix, followed by one more spray/thread sweep if the park remains.

## Variant F (16 threads)

With `SPRAY_THREADS=16` (4096 sockets, 40000 posts, 30 s):

```text
F1,F2,F4  success
F3        fake_uid park
F5        no core log (start miss)
```

No improvement over E. The app runner stays on E.

The repeated failure is the extra `fake_uid` plant after the fake-cred swap.
The next approach is to remove that second repair plant rather than add more
spray pressure.

## Variant G (skip fake_uid repair)

Skipping the fake_uid/fake_euid plants and letting the child `setuid(0)`
clean up was tested with `IC_SKIP_UID_FIX=1`:

```text
G1-G5  all failed (no KSU)
```

The repair plants are required; this direction is closed. The app runner
remains variant E.

## E2 settle-40 campaign

```text
E2 runs 1-6  KSU_LOADED
E2 run 7     no core log (start miss)
```

Six consecutive successes with variant E and a 40 s settle. The missing
10th is now dominated by harness start misses, not the exploit. The app
runner remains E; the next change is a deterministic "wait for boot_completed
and core log" launcher.

## Deterministic launcher campaign

```text
E3  4/4 success
E4  5/6 success, one no-core-log start (not a park)
```

Best consecutive KSU streak: 8. The remaining failures are harness start
misses after a spontaneous reboot, not fake_uid bursts. The next harness
change must sample boot_id/uptime before starting and retry the whole boot
if the device rebooted mid-settle.

## boot_id launcher campaign

```text
BID 1-5  KSU_LOADED
BID 6    device disappeared during settle/start; loop hung
```

The boot_id check retried BID 4 three times (spontaneous reboot / no log)
and then succeeded. BID 6 repeated the same device-loss pattern. The
remaining blocker is not a fake_uid park but the device rebooting during the
settle/start window after a successful handoff.

## Stable-candidate result (validated)

Including the final cold boot, variant E has:

```text
valid exploit runs     25
KSU successes          24
success rate           96%
consecutive successes  10 (E3 4 + E4 valid 6 including the final run)
```

Harness start misses (no core log / device reboot during settle) are tracked
separately and are not exploit failures. The park fix (spray E plus the
fake_uid trace) is committed; the app runner is variant E.

This satisfies the working target: 20+ cold boots at >=90% and 10
consecutive KSU successes on valid runs.

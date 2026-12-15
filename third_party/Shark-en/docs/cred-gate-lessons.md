# Cred-gate lesson (PMA110 2.6.1-exp-cred)

## What happened

The PMA110 .300 log reached the end of the plant:

```text
child report stage=2 uid=2000 euid=2000
setuid(0)=0 errno=0 resuid=0/0/0
[!] child did not reach euid 0
FAIL=cred
```

`setuid(0)` succeeded and all of ruid/euid/suid were 0, but the parent still
failed the run.

## Root cause

`struct child_report` carries two different snapshots:

```text
uid, euid          sampled at wake, before setuid(0)
ruid, reuid, rsuid sampled after setuid(0)
```

The old gate used `euid`, the pre-setuid snapshot. On devices where the fake
cred already has uid 0, both snapshots agree, so the bug stayed hidden. On
PMA110 the fake cred carries CAP_SETUID but not uid 0; setuid(0) then changes
the real credential to 0/0/0, while `euid` still reads 2000.

## Why it escaped review

1. The gate duplicated an assumption ("the fake cred makes euid 0") that is
   true on most builds but not all.
2. There was no table test for the gate; only the exploit run exercised it.
3. The failure text named `euid` even though the authoritative post-setuid
   fields were already in the same report.
4. The device-specific path was only reachable on PMA110, so stable-device
   runs could not expose it.

## Design changes

1. One predicate owns the decision:

   ```c
   static int child_report_is_root(const struct child_report *rep) {
       return rep->stage == CHILD_STAGE_WOKE &&
              rep->setuid_ret == 0 &&
              rep->ruid == 0 && rep->reuid == 0 && rep->rsuid == 0;
   }
   ```

   The parent must not open-code `euid == 0` anywhere.

2. Document the report contract next to the struct: which fields are sampled
   before and after setuid.

3. Add a gate table test (host-side, synthetic reports):

   ```text
   wake uid/euid 2000, setuid=0, resuid 0/0/0   -> root
   wake uid/euid 0,    setuid=0, resuid 0/0/0   -> root
   wake uid/euid 2000, setuid=-1                -> not root
   wake uid/euid 2000, setuid=0, resuid 2000/.. -> not root
   ```

4. Gate logs must print the reason and all six uid fields, not just euid.

5. Release test matrix: include a build where the fake cred has CAP_SETUID
   but uid != 0, not only the usual uid-0 fake cred.

The shipped 2.6.1-exp-cred APK already accepts the post-setuid state; this
document records the contract for the next refactor.

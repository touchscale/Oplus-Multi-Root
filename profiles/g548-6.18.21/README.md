# OnePlus 16 / OPPO Find X10 Pro Max — 6.18.21 g5489049a8442

- exact release: `6.18.21-android17-5-g5489049a8442-ab16881216-4k`
- boot SHA-256:
- ef143c10c71324e27a5a9b27aa79c3c06c7441b0a06e0c746ee22bc5bfa33783
- 78578add319ccc1b0165e0ded5c35549e4997872f1646a0091edd02c631e80cc

- 99491: existing `libk61821r.so` real_cred profile.
- 98260: Timer profile, using 6.18 `kmem_cache_alloc_noprof` call sites:
  - timer_site `0xffffffc0803d8944`
  - copy_process_low21 `0x89d8`
  - timer_alloc `0x180`
  - off_task_cred `0x908`
  - task_alloc_bytes `0x1280`

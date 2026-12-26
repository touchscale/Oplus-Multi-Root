/*
 * Per-build link-time symbols for the six 6.18.21 kernels the app carries
 * 99491 profiles for.  The struct offsets in common.h are identical across
 * that family (input_dev 1600, cred 184, uhid 78/4464/4484/4488/9200/9224,
 * task cred 2312 / real_cred 2304, rq 3664/3680 ...), only these eight
 * addresses change with the build (verified from each vmlinux ELF).
 *
 * gf957's input_handle_events_default was read back as 0xffffffc080e1bc08:
 * the profile asset carried 0xffffffc080e180b8 (input_handle_event, the
 * wrong function for handler->event).
 */
#include "common.h"

#include <sys/utsname.h>

unsigned long long koz_sym_ihe_default, koz_sym_inject_event,
    koz_sym_uhid_worker, koz_sym_selinux_state, koz_sym_init_cred,
    koz_sym_input_dev_list, koz_sym_per_cpu_offset, koz_sym_runqueues;

struct koz_symset {
    const char *match;              /* substring of uname -r */
    unsigned long long ihe_default;
    unsigned long long inject_event;
    unsigned long long uhid_worker;
    unsigned long long selinux_state;
    unsigned long long init_cred;
    unsigned long long input_dev_list;
    unsigned long long per_cpu_offset;
    unsigned long long runqueues;
};

static const struct koz_symset koz_syms[] = {
    /* OnePlus 16 / Find X10 Pro Max, PMX110 (the original calibrated build) */
    { "g5489049a8442",
      0xffffffc080e1f028ULL, 0xffffffc080e1baccULL, 0xffffffc080f811ecULL,
      0xffffffc08299a630ULL, 0xffffffc082712a50ULL, 0xffffffc082851480ULL,
      0xffffffc0826ec360ULL, 0xffffffc0826bedc0ULL },
    /* OnePlus 16 PYB110 17.0.1.201 */
    { "g7fcbffcad3e1",
      0xffffffc080e1e10cULL, 0xffffffc080e1abb0ULL, 0xffffffc080f801bcULL,
      0xffffffc082999630ULL, 0xffffffc082712a50ULL, 0xffffffc082851448ULL,
      0xffffffc0826ec360ULL, 0xffffffc0826bee00ULL },
    /* OnePlus 16 PYB110 17.0.0.157 */
    { "gf957accaf563",
      0xffffffc080e1bc08ULL, 0xffffffc080e186acULL, 0xffffffc080f7d918ULL,
      0xffffffc082979630ULL, 0xffffffc0826f2a50ULL, 0xffffffc082831228ULL,
      0xffffffc0826cc360ULL, 0xffffffc08269ee00ULL },
    /* realme V70 17.0.1.100 */
    { "gc3fe2bc1b709",
      0xffffffc080ce27d0ULL, 0xffffffc080cde23cULL, 0xffffffc080e50840ULL,
      0xffffffc0829d8658ULL, 0xffffffc082752b50ULL, 0xffffffc082891d38ULL,
      0xffffffc08272c360ULL, 0xffffffc0826fee40ULL },
    /* OPPO A6x 5G 17.0.0.102 (shares the V70 layout) */
    { "g2e4dc058def9",
      0xffffffc080ce27d0ULL, 0xffffffc080cde23cULL, 0xffffffc080e50840ULL,
      0xffffffc0829d8658ULL, 0xffffffc082752b50ULL, 0xffffffc082891d38ULL,
      0xffffffc08272c360ULL, 0xffffffc0826fee40ULL },
    /* OPPO A6 5G PLS120 17.0.0.100 (shares the V70 layout) */
    { "g22682f37bda8",
      0xffffffc080ce27d0ULL, 0xffffffc080cde23cULL, 0xffffffc080e50840ULL,
      0xffffffc0829d8658ULL, 0xffffffc082752b50ULL, 0xffffffc082891d38ULL,
      0xffffffc08272c360ULL, 0xffffffc0826fee40ULL },
};

int koz_sym_select(void) {
    struct utsname u;
    unsigned i;

    if (uname(&u) != 0)
        return -1;
    for (i = 0; i < sizeof(koz_syms) / sizeof(koz_syms[0]); i++) {
        if (!strstr(u.release, koz_syms[i].match))
            continue;
        koz_sym_ihe_default = koz_syms[i].ihe_default;
        koz_sym_inject_event = koz_syms[i].inject_event;
        koz_sym_uhid_worker = koz_syms[i].uhid_worker;
        koz_sym_selinux_state = koz_syms[i].selinux_state;
        koz_sym_init_cred = koz_syms[i].init_cred;
        koz_sym_input_dev_list = koz_syms[i].input_dev_list;
        koz_sym_per_cpu_offset = koz_syms[i].per_cpu_offset;
        koz_sym_runqueues = koz_syms[i].runqueues;
        return 0;
    }
    return -1;
}

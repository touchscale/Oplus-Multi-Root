/*
 * /system/bin/sh 版的 system()/popen().
 *
 * The chain was built with the NDK (bionic) where system() runs
 * /system/bin/sh.  This in-tree build is a static glibc binary, whose
 * system()/popen() exec /bin/sh -- which does not exist on Android, so
 * every shell-out (pm path, unzip -p, am force-stop, sepolicy patch) would
 * fail silently.  Same interface, explicit interpreter.
 */
#include "common.h"

#include <sys/wait.h>

int koz_system(const char *cmd) {
    pid_t p;
    int st = 0;

    if (!cmd)
        return -1;
    p = fork();
    if (p < 0)
        return -1;
    if (p == 0) {
        execl("/system/bin/sh", "sh", "-c", cmd, (char *)NULL);
        _exit(127);
    }
    while (waitpid(p, &st, 0) < 0 && errno == EINTR)
        ;
    return WIFEXITED(st) ? WEXITSTATUS(st) : -1;
}

static pid_t koz_popen_pid = -1;

FILE *koz_popen(const char *cmd, const char *mode) {
    int pfd[2];
    pid_t p;
    FILE *f;

    if (!cmd || !mode || mode[0] != 'r')
        return NULL;
    if (pipe(pfd) != 0)
        return NULL;
    p = fork();
    if (p < 0) {
        close(pfd[0]);
        close(pfd[1]);
        return NULL;
    }
    if (p == 0) {
        close(pfd[0]);
        if (dup2(pfd[1], 1) < 0)
            _exit(127);
        if (pfd[1] != 1)
            close(pfd[1]);
        execl("/system/bin/sh", "sh", "-c", cmd, (char *)NULL);
        _exit(127);
    }
    close(pfd[1]);
    f = fdopen(pfd[0], "r");
    if (!f) {
        close(pfd[0]);
        kill(p, SIGKILL);
        return NULL;
    }
    koz_popen_pid = p;
    return f;
}

int koz_pclose(FILE *f) {
    int st = 0;
    pid_t p = koz_popen_pid;

    koz_popen_pid = -1;
    if (f)
        fclose(f);
    if (p > 0) {
        while (waitpid(p, &st, 0) < 0 && errno == EINTR)
            ;
    }
    return WIFEXITED(st) ? WEXITSTATUS(st) : -1;
}

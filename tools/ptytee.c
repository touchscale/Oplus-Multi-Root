/*
 * ptytee: 用伪终端跑一个子进程，把它的 stdout/stderr 逐块写进日志并 fsync。
 *
 * 为什么要 pty：libk61821r.so 是静态链接的 C 程序，stdout 接管道时 glibc
 * 走全缓冲（4KB），内核 panic 一炸缓冲区里的日志就没了（重启后文件大小还在、
 * 内容全 0）。接到 tty 上 glibc 自动改成行缓冲，每行都会立刻 write 出来。
 *
 * 用法: libptytee.so /data/local/tmp/shark_last.log PROG [ARGS...]
 * 子进程的 stdin 接 /dev/null；stdout/stderr 接 pty 从端；本进程从主端读，
 * 写日志（fsync）并原样转发到自己的 stdout（给 App 的 Shz.exec 抓）。
 */
#define _GNU_SOURCE
#include <errno.h>
#include <fcntl.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/ioctl.h>
#include <poll.h>
#include <sys/wait.h>
#include <termios.h>
#include <unistd.h>

static void write_all(int fd, const char *p, ssize_t n)
{
    ssize_t off = 0;

    while (off < n)
    {
        ssize_t w = write(fd, p + off, (size_t)(n - off));

        if (w <= 0)
        {
            if (w < 0 && errno == EINTR)
                continue;
            break;
        }
        off += w;
    }
}

int main(int argc, char **argv)
{
    if (argc < 3)
    {
        fprintf(stderr, "usage: %s LOGFILE PROG [ARGS...]\n", argv[0]);
        return 2;
    }
    const char *logpath = argv[1];
    int logfd = open(logpath, O_WRONLY | O_CREAT | O_TRUNC, 0644);
    int outfd = dup(1);
    int master = posix_openpt(O_RDWR | O_NOCTTY);

    if (master < 0)
    {
        fprintf(stderr, "ptytee: posix_openpt: %s\n", strerror(errno));
        return 1;
    }
    if (grantpt(master) != 0 || unlockpt(master) != 0)
    {
        fprintf(stderr, "ptytee: grant/unlock: %s\n", strerror(errno));
        return 1;
    }
    const char *sname = ptsname(master);

    if (!sname)
    {
        fprintf(stderr, "ptytee: ptsname failed\n");
        return 1;
    }
    int slave = open(sname, O_RDWR | O_NOCTTY);

    if (slave < 0)
    {
        fprintf(stderr, "ptytee: open %s: %s\n", sname, strerror(errno));
        return 1;
    }
    {
        struct termios tio;

        if (tcgetattr(slave, &tio) == 0)
        {
            cfmakeraw(&tio);   /* 不翻译 \n，日志保持原样 */
            tio.c_oflag &= ~(tcflag_t)OPOST;
            tcsetattr(slave, TCSANOW, &tio);
        }
    }
    pid_t pid = fork();

    if (pid == 0)
    {
        setsid();
        (void)ioctl(slave, TIOCSCTTY, 0);
        dup2(slave, 1);
        dup2(slave, 2);
        {
            int dn = open("/dev/null", O_RDONLY);

            if (dn >= 0)
                dup2(dn, 0);
        }
        if (slave > 2) close(slave);
        close(master);
        if (logfd >= 0) close(logfd);
        if (outfd >= 0) close(outfd);
        execv(argv[2], &argv[2]);
        _exit(127);
    }
    close(slave);
    /*
     * Old code read the master until EOF.  On a pty EOF only arrives once
     * EVERY process holding the slave has exited, so a long-lived child
     * left behind by the exploit (ksud late-load supervisor, a parked
     * holder, ...) kept the pty open and ptytee never exited: the App's
     * Shz.exec then blocked forever although the chain had succeeded.
     * Poll the pty and watch our own child instead: as soon as the child
     * exits, drain what is already buffered and return.
     */
    {
        int st = 0;
        int child_done = 0;
        int st_valid = 0;
        char buf[8192];

        while (!child_done) {
            struct pollfd pf;

            pf.fd = master;
            pf.events = POLLIN;
            pf.revents = 0;
            (void)poll(&pf, 1, 100);
            if (pf.revents & POLLIN) {
                ssize_t n = read(master, buf, sizeof(buf));

                if (n > 0) {
                    if (logfd >= 0) {
                        write_all(logfd, buf, n);
                        (void)fsync(logfd);
                    }
                    if (outfd >= 0)
                        write_all(outfd, buf, n);
                }
            } else if (pf.revents & (POLLHUP | POLLERR | POLLNVAL)) {
                /* No writer left: consume whatever is still queued. */
                ssize_t n = read(master, buf, sizeof(buf));

                if (n > 0) {
                    if (logfd >= 0) {
                        write_all(logfd, buf, n);
                        (void)fsync(logfd);
                    }
                    if (outfd >= 0)
                        write_all(outfd, buf, n);
                } else {
                    /* child may still be running with the slave closed */
                    (void)usleep(10000);
                }
            }
            {
                pid_t w = waitpid(pid, &st, WNOHANG);

                if (w == pid) {
                    child_done = 1;
                    st_valid = 1;
                }
            }
        }
        /* Drain the tail the child wrote just before exiting. */
        for (int i = 0; i < 20; i++) {
            struct pollfd pf;

            pf.fd = master;
            pf.events = POLLIN;
            pf.revents = 0;
            if (poll(&pf, 1, 20) <= 0)
                break;
            if (!(pf.revents & POLLIN))
                break;
            ssize_t n = read(master, buf, sizeof(buf));

            if (n <= 0)
                break;
            if (logfd >= 0) {
                write_all(logfd, buf, n);
                (void)fsync(logfd);
            }
            if (outfd >= 0)
                write_all(outfd, buf, n);
        }
        if (logfd >= 0)
            (void)fsync(logfd);
        if (st_valid) {
            if (WIFEXITED(st))
                return WEXITSTATUS(st);
            if (WIFSIGNALED(st))
                return 128 + WTERMSIG(st);
        }
    }
    return 1;
}

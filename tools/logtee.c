/*
 * logtee: 把 stdin 同时写到文件和 stdout，每块写完立刻 fsync。
 *
 * 用途：内核 panic 会导致页缓存里的日志整块丢失（重启后文件大小还在、
 * 内容全是 0），引擎崩了以后什么都看不到。经这个小 tee 转发后，即使
 * panic 也能在重启后看到最后一行。
 *
 * 用法: liblogtee.so /data/local/tmp/shark_last.log
 */
#include <fcntl.h>
#include <unistd.h>

#define BUF_LEN 8192

static void write_all(int fd, const char *p, ssize_t n)
{
    ssize_t off = 0;

    while (off < n)
    {
        ssize_t w = write(fd, p + off, (size_t)(n - off));

        if (w <= 0)
            break;
        off += w;
    }
}

int main(int argc, char **argv)
{
    const char *path = argc > 1 ? argv[1] : "/data/local/tmp/run.log";
    int fd = open(path, O_WRONLY | O_CREAT | O_TRUNC, 0644);
    char buf[BUF_LEN];
    ssize_t n;

    while ((n = read(0, buf, sizeof(buf))) > 0)
    {
        if (fd >= 0)
        {
            write_all(fd, buf, n);
            (void)fsync(fd);
        }
        write_all(1, buf, n);
    }
    if (fd >= 0)
        close(fd);
    return 0;
}

// VM only. The console and session supervisor run outside the user cgroup.
#define _GNU_SOURCE
#include <errno.h>
#include <fcntl.h>
#include <grp.h>
#include <linux/input.h>
#include <poll.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/prctl.h>
#include <sys/wait.h>
#include <termios.h>
#include <time.h>
#include <unistd.h>

static void check(int ok) {
    if (!ok) _exit(70);
}

// Keys only cross a no-echo virtual terminal and a root-only tmpfs file.
static int secret(const char *path) {
    int tty = open("/dev/tty2", O_RDWR | O_NOCTTY);
    struct termios mode;
    check(tty >= 0 && tcgetattr(tty, &mode) == 0);
    mode.c_lflag &= ~(ECHO | ECHONL | ISIG);
    check(tcsetattr(tty, TCSAFLUSH, &mode) == 0);
    char buf[130];
    ssize_t n = read(tty, buf, sizeof buf);
    check(write(tty, "\n", 1) == 1);
    if (n < 13 || n > 129 || buf[n-1] != '\n') return 1;
    int file = open(path, O_CREAT|O_EXCL|O_WRONLY|O_NOFOLLOW, 0600);
    check(file >= 0 && write(file, buf, n-1) == n-1);
    explicit_bzero(buf, sizeof buf);
    return close(file) != 0;
}

static void launch(int uid, int in, int out) {
    check(dup2(in, 0) == 0 && dup2(out, 1) == 1);
    // Descendants cannot escape the group even by starting a new session.
    int fd = open("/sys/fs/cgroup/customers/cgroup.procs", O_WRONLY);
    check(fd >= 0 && write(fd, "0", 1) == 1);
    check(setgroups(0,NULL) == 0 && setgid(uid) == 0 && setuid(uid) == 0);
    check(prctl(PR_SET_PDEATHSIG, SIGKILL) == 0);
    if (uid == 1002) {
        check(chdir("/home/ledger") == 0);
        check(clearenv() == 0);
        execl("/bin/confine","confine","/intent-os/intent","desktop",NULL);
    } else {
        execl("/bin/confine","confine","/intent-os/home",NULL);
    }
    _exit(70);
}

static long now(void) {
    struct timespec t;
    check(clock_gettime(CLOCK_BOOTTIME, &t) == 0);
    return t.tv_sec * 1000 + t.tv_nsec / 1000000;
}

int main(int argc, char **argv) {
    if (argc == 2) return secret(argv[1]);
    check(argc == 1);
    int req[2], reply[2];
    check(pipe(req) == 0 && pipe(reply) == 0);
    pid_t broker = fork();
    check(broker >= 0);
    if (!broker) launch(1002, req[0], reply[1]);
    pid_t home = fork();
    check(home >= 0);
    if (!home) launch(1000, reply[0], req[1]);
    check(close_range(3, ~0U, 0) == 0);
    struct pollfd fds[32];
    int count = 0;
    for (int i = 0; i < 32; i++) {
        char path[64];
        snprintf(path,sizeof path,"/dev/input/event%d",i);
        int fd = open(path,O_RDONLY|O_NONBLOCK|O_CLOEXEC);
        if (fd >= 0) fds[count++] = (struct pollfd){fd, POLLIN, 0};
    }
    check(count > 0);
    // Report only the identity and capability masks, never the command line.
    fprintf(stderr, "Session processes Home=%d broker=%d\n", home, broker);
    long deadline = now() + 300000;
    int status = 0;
    while (now() < deadline) {
        pid_t ended = waitpid(-1,&status,WNOHANG);
        if (ended != 0) {
            // A normal Home exit can close the request pipe before waitpid
            // observes its status. Give the JVM a bounded window to finish.
            if (ended == broker && WIFEXITED(status) && WEXITSTATUS(status) == 0) {
                usleep(100000);
                ended = waitpid(home, &status, WNOHANG);
            }
            if (ended == home && WIFEXITED(status) && WEXITSTATUS(status) == 42)
                check(close(open("/run/shutdown", O_CREAT|O_EXCL,0600)) == 0);
            fprintf(stderr,"Session child exit %s status=%d\n",ended==home?"Home":"broker",status);
            break;
        }
        int n = poll(fds,count,100);
        check(n >= 0 || errno == EINTR);
        if (now() >= deadline) break;
        for (int i = 0; i < count; i++) {
            if (!(fds[i].revents & POLLIN)) continue;
            struct input_event events[32];
            ssize_t bytes = read(fds[i].fd, events, sizeof events);
            for (int j = 0; j < bytes/(ssize_t)sizeof(*events); j++) {
                struct input_event e = events[j];
                if ((e.type == EV_KEY && e.value == 1) || e.type == EV_REL || e.type == EV_ABS)
                    deadline = now() + 300000;
            }
        }
    }
    if (now() >= deadline) fprintf(stderr,"IDLE LOCK 300s\n");
    int fd = open("/sys/fs/cgroup/customers/cgroup.kill",O_WRONLY);
    check(fd >= 0 && write(fd,"1",1) == 1);
    while (wait(NULL) > 0) {}
    return 0;
}

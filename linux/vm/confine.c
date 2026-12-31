// x86-64 only. Install after dropping uid, before starting Home or any child.
// Keep local X11 sockets. Do not inherit host pipes beyond standard I/O.
#define _GNU_SOURCE
#include <errno.h>
#include <linux/audit.h>
#include <linux/filter.h>
#include <linux/seccomp.h>
#include <stddef.h>
#include <string.h>
#include <sys/prctl.h>
#include <sys/resource.h>
#include <sys/socket.h>
#include <sys/syscall.h>
#include <unistd.h>

#define FIELD(f) BPF_STMT(BPF_LD | BPF_W | BPF_ABS, offsetof(struct seccomp_data, f))
#define IF_EQ(v, yes, no) BPF_JUMP(BPF_JMP | BPF_JEQ | BPF_K, v, yes, no)
#define RETURN(v) BPF_STMT(BPF_RET | BPF_K, v)
#define DENY RETURN(SECCOMP_RET_ERRNO | EPERM)
int main(int argc, char **argv) {
    struct sock_filter rules[] = {
        FIELD(arch),
        IF_EQ(AUDIT_ARCH_X86_64, 1, 0),
        RETURN(SECCOMP_RET_KILL_PROCESS),
        FIELD(nr),
        BPF_JUMP(BPF_JMP | BPF_JGE | BPF_K, 0x40000000, 0, 1), // x32
        DENY,
        IF_EQ(SYS_io_uring_setup, 0, 1),
        DENY,
        IF_EQ(SYS_socket, 1, 0),
        IF_EQ(SYS_socketpair, 0, 4),
        FIELD(args[0]),
        IF_EQ(AF_UNIX, 1, 0),
        DENY,
        RETURN(getuid() == 1002 ? SECCOMP_RET_ERRNO | EPERM : SECCOMP_RET_ALLOW),
        RETURN(SECCOMP_RET_ALLOW)
    };
    struct sock_fprog program = {sizeof(rules)/sizeof(*rules), rules};
    struct rlimit limit = {0, 0};
    int supervised = getuid() == 1002 && argc == 3 &&
        !strcmp(argv[1], "/intent-os/intent") && !strcmp(argv[2], "supervised");
    if (argc < 2 || !getuid() || close_range(supervised ? 4 : 3, ~0U, 0) ||
        setrlimit(RLIMIT_CORE, &limit) ||
        prctl(PR_SET_NO_NEW_PRIVS, 1, 0, 0, 0) ||
        syscall(SYS_seccomp, SECCOMP_SET_MODE_FILTER, SECCOMP_FILTER_FLAG_LOG, &program))
        return 70;
    execv(argv[1], argv + 1);
    return 70;
}

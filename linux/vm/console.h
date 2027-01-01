// Home can only request a switch. X and its clients have already terminated.
// Retain keyboard supervision on a separate VT. The child inherits no pipes.
static int console(void) {
    tty = open("/dev/tty4", O_RDWR | O_NOCTTY | O_CLOEXEC);
    check(tty >= 0);
    inputs();
    switch_to(4);
    private_vt(1);
    clear_screen();
    struct termios saved;
    check(tcgetattr(tty, &saved) == 0 && tcflush(tty, TCIOFLUSH) == 0);
    pid_t child = fork();
    check(child >= 0);
    if (!child) {
        check(setsid() >= 0 && ioctl(tty, TIOCSCTTY, 0) == 0);
        check(dup2(tty, 2) == 2);
        launch(1004, tty, tty, -1);
    }
    long deadline = now() + 300000;
    while (now() < deadline && waitpid(child, NULL, WNOHANG) == 0) {
        if (active() != 4) break;
        int n = poll(devices, count, 80);
        if (n < 0 && errno == EINTR) continue;
        if (n < 0) break;
        for (int i = 0; i < count; i++) {
            if (devices[i].revents & ~POLLIN) goto lock;
            if (!devices[i].revents) continue;
            struct input_event e;
            if (read(devices[i].fd, &e, sizeof e) != sizeof e) goto lock;
            if (e.type == EV_SYN && e.code == SYN_DROPPED) goto lock;
            if (e.type != EV_KEY) continue;
            if (e.code == KEY_LEFTCTRL || e.code == KEY_RIGHTCTRL) {
                int mask = e.code == KEY_LEFTCTRL ? 1 : 2;
                if (e.value) ctrl |= mask;
                else ctrl &= ~mask;
            }
            if (ctrl && e.code == KEY_L && e.value) goto lock;
            if (e.value == 1) deadline = now() + 300000;
        }
    }
lock: ;
    int fd = open("/sys/fs/cgroup/customers/cgroup.kill", O_WRONLY);
    check(fd >= 0 && write(fd, "1", 1) == 1);
    while (wait(NULL) > 0) {}
    check(tcsetattr(tty, TCSAFLUSH, &saved) == 0);
    clear_screen();
    return 0;
}

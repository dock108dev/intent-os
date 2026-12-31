// Offline VT2 only. Each prompt consumes one new physical press after release.
// The invoking archive process owns the immutable selection and the mapping.
static int gesture(long deadline) {
    long after = -1;
    while (now() < deadline) {
        check(active() == 2);
        if (after < 0 && released()) {
            struct timespec t;
            check(clock_gettime(CLOCK_MONOTONIC, &t) == 0);
            after = t.tv_sec * 1000 + t.tv_nsec / 1000000;
        }
        int n = poll(devices, count, 30);
        check(n >= 0 && active() == 2);
        for (int i = 0; i < count; i++) {
            if (!devices[i].revents) continue;
            check(devices[i].revents == POLLIN);
            struct input_event e;
            check(read(devices[i].fd, &e, sizeof e) == sizeof e);
            check(e.type != EV_SYN || e.code != SYN_DROPPED);
            if (e.type != EV_KEY || e.value != 1) continue;
            long stamp = e.time.tv_sec * 1000 + e.time.tv_usec / 1000;
            if (after < 0 || stamp <= after || now() >= deadline) return -1;
            return e.code;
        }
    }
    return -1;
}

// Only the offline report supplies this bounded, fixed-label summary.
// No path from this input loop reaches a decision or opens Home.
static int report(void) {
    tty = open("/dev/tty2", O_RDWR | O_NOCTTY | O_CLOEXEC);
    check(tty >= 0 && active() == 2);
    private_vt(1);
    inputs();
    grab(1);
    check(tcflush(tty, TCIFLUSH) == 0);
    char body[2048];
    size_t n = fread(body, 1, sizeof body, stdin);
    check(n && n < sizeof body && feof(stdin));
    for (size_t i = 0; i < n; i++)
        check(body[i] == '\n' || (body[i] >= 32 && body[i] <= 126));
    clear_screen();
    check(active() == 2 && dprintf(tty,
        "\033[1;36mINTENT OS   /   RECOVERY CHECK   /   READ ONLY\033[0m\n\n%.*s\n"
        "Enter, Esc or L to lock and power off. Idle lock in 5 minutes.\n"
        "This check changes nothing. Run report again to recheck.\n", (int)n, body) > 0);
    fprintf(stderr, "REPORT READY\n");
    long deadline = now() + 300000;
    for (;;) {
        int key = gesture(deadline);
        if (key < 0 || key == KEY_ENTER || key == KEY_ESC || key == KEY_L) break;
        deadline = now() + 300000;
    }
    clear_screen();
    check(tcflush(tty, TCIFLUSH) == 0);
    private_vt(0);
    return 0;
}

static int restore(const char *comparison) {
    tty = open("/dev/tty2", O_RDWR | O_NOCTTY | O_CLOEXEC);
    check(tty >= 0 && active() == 2);
    private_vt(1);
    inputs();
    grab(1);
    check(tcflush(tty, TCIFLUSH) == 0);
    long deadline = now() + 120000;
    int match = !strcmp(comparison, "match");
    int missing = !strcmp(comparison, "missing");
    check(match || missing || !strcmp(comparison, "different"));
    check(dprintf(tty, "\n\033[1;33m%s\033[0m\nRecency unknown. Later activity may exist.\n"
                  "Enter, Esc or L cancels. Timeout in 2 minutes.\n%s\n",
                  match ? "Matches your reference." :
                  missing ? "No reference. Check the history independently before continuing." :
                            "Different checkpoint. Import blocked. Choose another backup.",
                  match ? "R to review importing into this unused profile." :
                  missing ? "U to review importing WITHOUT a reference." : "Press Enter to exit.") > 0);
    fprintf(stderr, "RESTORE PREVIEW\n");
    int key = gesture(deadline);
    int confirmed = 0;
    if ((match && key == KEY_R) || (missing && key == KEY_U)) {
        check(dprintf(tty, "\n%s\nAfter Y you cannot cancel.\n"
                      "This consumes the unused profile. Its passphrase stays the same.\n",
                      match ? "Import this checkpoint?" : "Import without a reference? Recency unknown.") > 0);
        struct prompt p = ask_confirmation(0, "import");
        enum answer result;
        do {
            result = advance(&p, gesture(deadline));
        } while (result == MORE);
        confirmed = result == CONFIRM;
    }
    clear_screen();
    check(active() == 2 && tcflush(tty, TCIFLUSH) == 0);
    private_vt(0);
    return confirmed && now() < deadline ? 0 : 2;
}

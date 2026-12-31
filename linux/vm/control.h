// Guard owns the keyboard and a text VT. Never parse Home messages here.
#include <linux/vt.h>
#include <sys/ioctl.h>
#include <sys/socket.h>

enum screen { HOME, WAITING, REVIEW, ARMED, RESULT };
static struct pollfd devices[33]; // Up to 32 input devices and the broker
static int count, tty, channel, ctrl;
static enum screen screen;
static char request[33];
static int ready, locking;
static long fresh, reply_by;

static int active(void) {
    struct vt_stat state;
    check(ioctl(tty, VT_GETSTATE, &state) == 0);
    return state.v_active;
}

// A switch away and back between two polls must not preserve consent.
// Ask the kernel to signal the guard before releasing a private VT. On
// unexpected release the guard dies and the parent clears and seals.
static void private_vt(int on) {
    struct vt_mode mode = {.mode = on ? VT_PROCESS : VT_AUTO,
                           .relsig = SIGUSR1, .acqsig = SIGUSR2};
    if (on) check(signal(SIGUSR1, SIG_DFL) != SIG_ERR);
    check(ioctl(tty, VT_SETMODE, &mode) == 0);
}

static void switch_to(int vt) {
    check(ioctl(tty, VT_ACTIVATE, vt) == 0);
    for (int i = 0; i < 100; i++) {
        if (active() == vt) return;
        usleep(20000);
    }
    _exit(70);
}

static void clear_screen(void) {
    check(dprintf(tty,"\033[0m\033[2J\033[H\033[3J") > 0);
}

static int released(void) {
    for (int i = 0; i < count; i++) {
        unsigned char keys[KEY_CNT / 8] = {0};
        check(ioctl(devices[i].fd, EVIOCGKEY(sizeof keys), keys) >= 0);
        for (unsigned j = 0; j < sizeof keys; j++)
            if (keys[j]) return 0;
    }
    return 1;
}

static void grab(int on) {
    for (int i = 0; i < count; i++)
        check(ioctl(devices[i].fd, EVIOCGRAB, on) == 0);
}

// A short bounded round trip. The first line is a public reference, never
// a bearer token. Render only broker text, with no terminal control bytes.
static void show(const char *verb) {
    char command[40];
    int n = snprintf(command, sizeof command, "%s%s%s", verb,
                     request[0] ? " " : "", request);
    check(n > 0 && n < (int)sizeof command && active() == 3);
    check(send(channel, command, n, MSG_NOSIGNAL | MSG_DONTWAIT) == n);
    screen = WAITING;
    reply_by = now() + 2000;
}

// Poll the peer alongside input. A lock always takes priority over a reply.
static void receive_review(void) {
    char reply[1024];
    int n = recv(channel, reply, sizeof reply, MSG_TRUNC | MSG_DONTWAIT);
    check(active() == 3 && now() < reply_by);
    check(n > 2 && n < (int)sizeof reply);
    reply[n] = 0;
    for (int i = 0; i < n; i++)
        check(reply[i] == '\n' || (reply[i] >= 32 && reply[i] <= 126));
    char *body = strchr(reply, '\n');
    check(body && (body - reply == 32 || body - reply == 1));
    *body++ = 0;
    screen = strlen(reply) == 32 ? REVIEW : RESULT;
    strcpy(request, screen == REVIEW ? reply : "");
    clear_screen();
    check(dprintf(tty, "\033[1;36mINTENT OS    /    SYSTEM REVIEW    /    F12\033[0m\n\n%s\n\n"
                  "L or Ctrl+L   Lock now\n%s\n", body, screen == REVIEW ?
                  "Enter / Esc / left click   Cancel     A / right click   Review approval" :
                  "Enter / Esc / left click   Back to Home") > 0);
    fprintf(stderr,"SYSTEM REVIEW ready\n");
}

// A new gesture is required after every screen transition. Ignore events
// queued before focus, key repeats and input held across the transition.
static void control(struct input_event e) {
    if (e.type == EV_SYN && e.code == SYN_DROPPED) _exit(70);
    if (e.type != EV_KEY) return;
    // Track both modifiers even while waiting for the broker.
    if (e.code == KEY_LEFTCTRL || e.code == KEY_RIGHTCTRL) {
        int mask = e.code == KEY_LEFTCTRL ? 1 : 2;
        if (e.value) ctrl |= mask;
        else ctrl &= ~mask;
        return;
    }
    if (e.value != 1) return;
    if ((ctrl || screen != HOME) && e.code == KEY_L) {
        clear_screen();
        locking = 1;
        return;
    }
    if (ctrl || screen == WAITING) return;
    if (screen == HOME) {
        if (e.code != KEY_F12 && e.code != BTN_RIGHT) return;
        grab(1);
        clear_screen();
        switch_to(3);
        private_vt(1);
        show("view");
    } else {
        long stamp = e.time.tv_sec * 1000 + e.time.tv_usec / 1000;
        if (!ready || stamp <= fresh) return;
        check(active() == 3);
        if (screen == RESULT) {
            if (e.code != KEY_ENTER && e.code != KEY_ESC && e.code != BTN_LEFT) return;
            clear_screen();
            private_vt(0);
            switch_to(1);
            grab(0);
            screen = HOME;
            fprintf(stderr,"SYSTEM REVIEW returned\n");
        } else if (e.code == KEY_ESC || e.code == KEY_ENTER || e.code == BTN_LEFT) {
            show("no");
        } else if (screen == REVIEW && (e.code == KEY_A || e.code == BTN_RIGHT)) {
            check(dprintf(tty, "\nRelease keys. Press Y or middle click to approve once.\n") > 0);
            screen = ARMED;
        } else if (screen == ARMED && (e.code == KEY_Y || e.code == BTN_MIDDLE)) {
            show("yes");
        } else {
            show("no");
        }
    }
    ready = 0;
}

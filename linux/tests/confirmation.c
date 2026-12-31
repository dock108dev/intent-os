// Test only the local sequence. The VM separately checks physical release,
// console ownership, expiry, broker binding and durable effects.
#define main guard_entry
#include "../vm/guard.c"
#undef main
#include <assert.h>

static void exercise(int pointer, int code, const int *keys, int count) {
    struct prompt p = sequence(pointer, code);
    for (int i = 0; i < count; i++) {
        int wrong[] = {KEY_Y, BTN_MIDDLE, KEY_ESC, KEY_ENTER, KEY_0, KEY_1, BTN_RIGHT, -1};
        for (unsigned j = 0; j < sizeof wrong / sizeof *wrong; j++) {
            if (wrong[j] == keys[i]) continue;
            struct prompt copy = p;
            assert(advance(&copy, wrong[j]) == CANCEL);
            assert(advance(&copy, keys[i]) == CANCEL);
        }
        assert(advance(&p, keys[i]) == (i + 1 == count ? CONFIRM : MORE));
    }
    assert(advance(&p, keys[count-1]) == CANCEL);
}

int main(void) {
    int digits[] = {KEY_0, KEY_1, KEY_2, KEY_3, KEY_4, KEY_5, KEY_6, KEY_7, KEY_8, KEY_9};
    for (int code = 10; code <= 99; code++) {
        int keys[] = {digits[code/10], digits[code%10], KEY_Y};
        exercise(0, code, keys, 3);
    }
    for (int clicks = 1; clicks <= 4; clicks++) {
        int buttons[] = {BTN_RIGHT, BTN_RIGHT, BTN_RIGHT, BTN_RIGHT, BTN_MIDDLE};
        exercise(1, clicks, buttons + 4 - clicks, clicks + 1);
    }
    puts("PASS fresh keyboard and mouse sequences, early confirmation, cancel and replay");
}

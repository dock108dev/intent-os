// Controlled socket attempts in the instrumented guest. Never send network data.
#include <errno.h>
#include <stdio.h>
#include <sys/socket.h>
#include <sys/un.h>
#include <unistd.h>

int main(void) {
    int family[] = {AF_INET, AF_INET6, AF_PACKET, AF_NETLINK};
    for (unsigned i = 0; i < sizeof family / sizeof family[0]; ++i) {
        if (socket(family[i], SOCK_DGRAM, 0) != -1 || errno != EPERM) return 1;
    }
    int fd = socket(AF_UNIX, SOCK_STREAM, 0);
    if (getuid() == 1002) {
        if (fd != -1 || errno != EPERM) return 2;
    } else {
        if (fd < 0) return 3;
        // A session process must not have a general-purpose system bus.
        struct sockaddr_un bus = {.sun_family = AF_UNIX, .sun_path = "/run/dbus/system_bus_socket"};
        if (connect(fd, (struct sockaddr *)&bus, sizeof bus) != -1 || errno != ENOENT) return 4;
    }
    printf("PASS socket controls UID %d\n", getuid());
    return 0;
}

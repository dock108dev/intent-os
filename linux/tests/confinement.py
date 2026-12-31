"""Positive controls for the same filter used before exec in the VM."""
import errno
import resource
import socket
import subprocess
import sys

assert resource.getrlimit(resource.RLIMIT_CORE) == (0, 0)
for family in (socket.AF_INET, socket.AF_INET6, socket.AF_PACKET, socket.AF_NETLINK):
    try:
        socket.socket(family, socket.SOCK_DGRAM)
    except OSError as e:
        assert e.errno == errno.EPERM, e
    else:
        raise AssertionError(family)
a, b = socket.socketpair()
a.sendall(b"local")
assert b.recv(5) == b"local"
if len(sys.argv) == 1:
    subprocess.run([sys.executable, __file__, "child"], check=True)
    print("Local IPC works. Non-local socket creation denied in parent and child.")

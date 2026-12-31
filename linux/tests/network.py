"""Summarize guest tracefs metadata from one serial log per boot."""
import collections
import re
import sys
from pathlib import Path

families = {1: "unix", 2: "ipv4", 10: "ipv6", 16: "netlink", 17: "packet"}
counts = collections.Counter()
for path in sys.argv[1:]:
    pending = {}
    capacity = None
    parsed = 0
    for line in Path(path).read_text().splitlines():
        if " NET " not in line:
            continue
        header = re.search(r"entries-in-buffer/entries-written: (\d+)/(\d+)", line)
        if header:
            capacity = tuple(map(int, header.groups()))
            continue
        event = re.search(r"NET\s+(.+?)-(\d+)\s+.*?: sys_(socket|connect)(.*)", line)
        if not event:
            continue
        task, tid, call, data = event.groups()
        parsed += 1
        key = tid, call
        if data.startswith("("):
            family = re.search(r"family: ([^,]+)", data)
            label = "connect"
            if family:
                number = int(family[1], 0)
                label = families.get(number, f"family-{number}")
            if key in pending:
                counts[*pending[key], "missing exit"] += 1
            pending[key] = task, label
        elif "->" in data:
            # Seccomp can suppress entry before tracefs observes the family.
            task, label = pending.pop(key, (task, "unknown " + call))
            result = int(data.split("->")[-1].strip(), 0)
            if result >= 2**63:
                result -= 2**64
            status = "success" if result >= 0 else "EPERM" if result == -1 else f"errno {-result}"
            counts[task, label, status] += 1
    for task, label in pending.values():
        counts[task, label, "missing exit"] += 1
    if capacity != (parsed, parsed):
        print("Trace incomplete", path, capacity, parsed, file=sys.stderr)

for key, count in sorted(counts.items()):
    print(*key, count, sep="\t")

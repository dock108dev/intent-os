"""Omit zero regions of the install image. The guest first checks every target byte."""
from pathlib import Path

size = 1024 * 1024
zero = bytes(size)
with open("disk", "rb") as disk:
    out = None
    for i in range(1024):
        block = disk.read(size)
        if len(block) != size:
            raise ValueError("short disk")
        if block == zero:
            if out:
                out.close()
                out = None
        else:
            if not out:
                out = (Path("iso") / f"block-{i}").open("xb")
            out.write(block)
    if out:
        out.close()
    if disk.read(1):
        raise ValueError("oversized disk")

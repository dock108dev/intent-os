"""Bring the ELF dependencies from the pinned Debian packages, never from the host."""
from pathlib import Path
import re
import shutil
import subprocess
import sys

root = Path(sys.argv[1])
libs = Path("usr/lib/x86_64-linux-gnu")
source = Path("base") / libs
target = root / libs
target.mkdir(parents=True, exist_ok=True)
queue = [p for p in root.rglob("*") if p.is_file() and
         (".so" in p.name or p.parent.name == "bin" or p.name in ("Xorg", "intent"))]
needed = ["ld-linux-x86-64.so.2", "libnss_files.so.2", "libfontconfig.so.1",
          "libfreetype.so.6", "libXrender.so.1", "libXtst.so.6", "libXi.so.6"]
while queue or needed:
    if queue:
        path = queue.pop()
        with path.open("rb") as f:
            if f.read(4) != b"\x7fELF":
                continue
        dyn = subprocess.check_output(["readelf", "-d", path], text=True)
        needed.extend(re.findall(r"\(NEEDED\).*?\[(.*?)\]", dyn))
    while needed:
        name = needed.pop()
        if (target / name).exists() or (root / "intent-os/jre/lib" / name).exists() or name == "libjvm.so":
            continue
        src = source / name
        if not src.exists():
            src = source / "systemd" / name
        if not src.resolve().is_relative_to(source.resolve()):
            raise ValueError(src)
        shutil.copyfile(src, target / name)
        queue.append(target / name)

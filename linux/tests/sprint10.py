"""Disk-free tests of the exact partition filter used on the USB."""
import re
import subprocess
import unittest

EFI = "C12A7328-F81F-11D2-BA4B-00A0C93EC93B"
APFS = "7C3457EF-0000-11AA-AA11-00306543ECAC"


def factory(sector):
    # Include a non-MiB-aligned 4Kn factory start.
    first = 6 if sector == 4096 else 40
    esp = 300 * 1048576 // sector
    return f"""label: gpt
label-id: 12345678-ABCD-1234-1234-123456789ABC
device: /dev/nvme0n1
unit: sectors
first-lba: {first}
last-lba: {250000000000 // sector}
sector-size: {sector}

/dev/nvme0n1p1 : start= {first}, size= {esp}, type={EFI}, uuid=AAAAAAAA-1111-2222-3333-444444444444, name="EFI System Partition"
/dev/nvme0n1p2 : start= {first+esp}, size= {249000000000 // sector}, type={APFS}, uuid=BBBBBBBB-1111-2222-3333-444444444444, name="Macintosh HD"
"""


def bounds(line):
    return tuple(map(int, re.search(r"start= *(\d+), size= *(\d+)", line).groups()))


class MacLayout(unittest.TestCase):
    def plan(self, data):
        return subprocess.run(["linux/mac/layout"], input=data, capture_output=True, text=True, timeout=2)

    def test_preserve_efi_and_apfs_extent(self):
        for sector in (512, 4096):
            source = factory(sector)
            result = self.plan(source)
            self.assertEqual(result.returncode, 0, result.stderr)
            lines = result.stdout.splitlines()
            self.assertEqual(lines[-3], source.splitlines()[-2])
            start, size = bounds(source.splitlines()[-1])
            boot = 1073741824 // sector
            self.assertEqual(bounds(lines[-2]), (start, boot))
            self.assertEqual(bounds(lines[-1]), (start + boot, size - boot))

    def test_refuse_ambiguous_or_unsupported_layout(self):
        data = factory(4096)
        for bad in [
            "", data.split("p2 :")[0], data + "third partition\n",
            data.replace("gpt", "dos"), data.replace("4096", "1024"),
            data.replace("nvme0n1", "nvme1n1"), data.replace(APFS, EFI),
            data.replace(EFI, APFS), data.replace("p2 :", "p3 :"),
            data.replace("start= 76806", "start= 7"),
            data.replace("size= 60791015", "size= 100"),
            data.replace("size= 60791015", "size= 90000000"),
            data.replace("Macintosh HD", "macos, type=U"),
        ]:
            with self.subTest(layout=bad):
                self.assertNotEqual(self.plan(bad).returncode, 0)


if __name__ == "__main__":
    unittest.main()

# Install and review Intent Home in QEMU

> **Sprint 3 private evaluation.** Use the [qualified source revision and walkthrough](SPRINT3.md) and disposable virtual storage only. The supplied ordinary ISO runs the [local word classifier](../controller/model/README.md). Only separate `--regression` media can run `linux/vm/check`.

Use a private Linux x86-64 host. The guest boots directly into Home as user `intent` (UID 1000). Rust runs as a local child over pipes. All model assets, effects and saved synthetic stories are in the guest. There is no account, host planner, first-boot download or guest network. Use only invented data. Anyone with the console or a copy of the disk can read the profile.

## Start with the supplied ISO

Use the matching source checkout for the launcher. Run commands from the repository root as an ordinary user. You need Python 3.12, GNU coreutils, QEMU x86 with GTK, SeaBIOS VGA ROMs and the OVMF 4M firmware pair. The automated check also uses Bash and debugfs. On Debian 13 the relevant packages include `qemu-system-x86 qemu-system-gui seabios ovmf e2fsprogs`. Ensure the tools, including /usr/sbin, are on PATH. Set `OVMF_DIR` if the firmware is outside /usr/share/OVMF. For a user-local QEMU, `QEMU_DATA` can point to the share directory containing qemu/ and seabios/.

Place the ISO and checksum under `.cloud/linux/`. Compare the digest with [the recorded build](SPRINT3.md) before executing the installer. Start with an unused name.

```bash
(cd .cloud/linux && sha256sum -c intent-vm.iso.sha256)
linux/vm/run install trial
linux/vm/run boot trial
```

Install creates a **new** private directory, empty 1 GiB raw file and private firmware variables. It refuses to reuse the name. The CD is read-only. Its initramfs requires the VM product and install marker, checks the virtio disk serial and size and compares the entire target with zeros. It copies the nonzero regions of a GPT image, syncs and compares each written extent with the CD, then powers down. Wait for `INSTALL VERIFIED` and process exit.

Boot starts a new VM process using the same disk and UEFI variables. It has no CD, NIC, USB passthrough, shared directory or TCP monitor. The EFI fallback path loads GRUB, the T2 kernel and a separate disk initramfs. The 64 MiB ESP and 957 MiB ext4 root are on that disk. This is a small evaluation system assembled from T2 Ubuntu components with BusyBox as the early userspace, direct Xorg and one full-screen application. It omits GNOME, the graphical Ubuntu installer, package management and other desktop applications.

To shut down, choose **System → Shut down**. Wait for `POWER OFF` and QEMU exit, then run `linux/vm/run boot trial` again. Closing the host window can lose unsaved data. Use a different name to start over. If a check fails, inspect the private serial log in the printed directory. The automated installer and demo each have a ten-minute timeout. A failed run is incomplete.

## Build a candidate from source

Use a fresh checkout of the revision identified in [Sprint 3](SPRINT3.md), with at least 20 GiB free. The build host needs Internet access for upstream downloads. The VM itself runs disconnected.

- Use JDK 21 with the compiler module, Rust 1.88, a C linker, curl, Python 3.12, Playwright 1.62.0 and sandbox-capable Chromium. The [reference setup](../README.md) provides Rust via `scripts/setup --build-only` if needed. An existing Cargo toolchain also works.
- On Debian 13 use libc6-dev for static linking, libfaketime (set `FAKETIME_LIB` to the absolute libfaketime.so.1 path if installed locally), binutils, cpio, gzip, tar, busybox-static, gdisk, grub-common, grub-efi-amd64-bin, dosfstools, mtools, e2fsprogs 1.47.2 with tar input support, squashfs-tools, xorriso, Xvfb and xauth. Use the distribution's standard mke2fs configuration. User-local installations can specify `MKE2FS_CONFIG` and `GRUB_DIR` (the x86_64-efi module directory).
- The builder uses regular files without loop mounts or elevated privileges. It checks the pinned upstream ISO, JRE and JSON jar. The installer uses the T2 kernel and selected drivers, Ubuntu Xorg, input stack, fonts, ALSA and ELF dependencies from that ISO. The host supplies static BusyBox and GRUB.

```bash
source scripts/env
cargo run --release --locked --manifest-path controller/Cargo.toml --example evaluate -- --train >.cloud/retrained.json
cmp .cloud/retrained.json controller/model/words.json
linux/build
linux/vm/prepare
linux/vm/image
(cd .cloud/linux && sha256sum -c intent-vm.iso.sha256)
```

Prepare once per clean checkout. Rebuild Home and the image after source changes. Only use `linux/build --reuse` with unchanged recordings. The recorder derives window IDs from content. The VM builder fixes archive times, disk and partition IDs, the ext4 hash seed, FAT dates and ISO dates. Keep each VM isolated because the disk identifiers repeat. Compare two builds with the same source, payload and toolchain. Build paths, tool versions, architecture and changes to inputs may change the digest.

```bash
cp .cloud/linux/intent-vm.iso .cloud/linux/first-build.iso
linux/vm/image
cmp .cloud/linux/first-build.iso .cloud/linux/intent-vm.iso
```

After powering off through Home, run `linux/vm/inspect trial` to inspect the ordinary installed files. It creates a temporary partition copy without mounting the disk. It checks the pinned model, package profile, file permissions and marker traces. Follow the exact [ordinary walkthrough](SPRINT3.md#ordinary-walkthrough) if using `linux/vm/inspect trial --story` from the review branch. It checks the saved note, pin, ledger, game receipts and selected posts directly. The post-build inspection and fresh prompt suite are host tools added after the ISO revision. They never run in the ordinary guest.

Keep the exact ISO alongside its checksum. The image is unsigned and private. Redistribution requires upstream license, source and branding review.

## Repeat the disk test

The following build replaces the local ISO and checksum. Keep your ordinary ISO and checksum together in a separate directory first. The regression media contain in-guest test classes, extra copies and screenshots. Rebuild with plain `linux/vm/image` to return to the ordinary profile.

```bash
linux/vm/image --regression
linux/vm/check proof
linux/vm/inspect proof --regression
```

This requires a **fresh name**, separate from the manual session. It boots the installer once, then starts two disk-only graphical sessions with display output hidden. The opt-in walkthrough runs inside the guest on the same Home startup path, with the same session lock and user permissions. It fills the actual Swing composer and fires Enter actions, activates buttons, checks displayed text, and captures the X framebuffer with Java Robot. It deliberately interrupts the JVM on the first boot. A supervisor relaunches it. Both shutdown requests use Home's System page. No host input script, network or guest shell is needed.

After power-off the checker reads a copy of the ext4 partition through debugfs, validates the installed broker against the VM-only build and the Home class against the payload and retrieves 19 named PNGs. Inspect `.cloud/linux/vm-proof/captures/`, `first.log`, `second.log` and the installation log. The extraction step assumes the matching build payload exists. For a supplied ISO alone, use the manual commands above.

Run the complementary checks from the same checkout. Source `scripts/env` first when using the repository toolchain.

```bash
cargo fmt --manifest-path controller/Cargo.toml --check
cargo test --locked --manifest-path controller/Cargo.toml
cargo test --locked --manifest-path controller/Cargo.toml --features vm --target-dir .cloud/linux/vm-target
python3 -B linux/tests/vm-broker.py .cloud/linux/vm-target/debug/intent
scripts/rover
scripts/sources
xvfb-run -a linux/test browser
xvfb-run -a linux/compare
```

## Walk through the stories

Type your own English request and press Enter. Examples also offers editable prompts. Use explicit amounts with dollars and percentages with units. The ordinary VM has three standard saved windows. Only the automated regression exercises alternate coverage, corrections and backdating. For the same actions with scene controls on a build host, use the separate desktop development tests. Keep that session away from real audio hardware.

1. Ask “give me the Yankees highlights”. Check the two-run double from 1–1 to 3–1 and the solo homer to 3–2.
2. Ask “what have friends posted recently”. Choose **Since 6:30 PM**, open the two meetups and ask again. Four remain.
3. Ask “resume the rover puzzle”. Rotate right on the board, ask “hide my rover board”, “go ahead one square” and “show the rover board please”. Verify B2 east with one move remaining. A retry should spend nothing.
4. Request local bulletins, open A and return. An overlapping B counts once. Marking a full window caught up acknowledges the displayed window.
5. Try a note, pinned dashboard, cancellation and single approval using the exact amounts and order in the report. System shows a separate mixer query and offers Restart Home, Clear saved activity and Shut down. There is no battery in this VM.

When finished, shut down and delete only your disposable test directories. These commands discard all state in the two example VMs. Keep evidence you need first.

```bash
rm -r -- .cloud/linux/vm-trial .cloud/linux/vm-proof
```

# Install and recover Intent OS in QEMU

Use a **new disposable x86-64 UEFI VM** on a private Linux host. Use synthetic information and invented passphrases only. Read the [candidate record and trust boundaries](SPRINT4.md) before starting. No hardware installation is qualified.

## Install and enroll offline

Use the matching source checkout for the launcher. Run commands from the repository root as an ordinary user. You need Python 3.12, GNU coreutils, QEMU x86 with GTK, SeaBIOS VGA ROMs and OVMF 4M firmware. On Debian 13 install `qemu-system-x86 qemu-system-gui seabios ovmf e2fsprogs`. Include /usr/sbin on PATH for debugfs. Set OVMF_DIR for firmware outside /usr/share/OVMF. For user-local QEMU, QEMU_DATA can point to the share directory containing qemu/ and seabios/.

Place the private ordinary ISO and its checksum in `.cloud/linux/`. Compare with the digest in the report over a trusted channel. Choose unused names. The paths below represent separate virtual media. Keep the key files private, detached and separate from their respective disks. The shared host can read everything in this lab.

```bash
umask 077
mkdir -p .cloud/media .cloud/archives
(cd .cloud/linux && sha256sum -c intent-vm.iso.sha256)
linux/vm/run install trial
linux/vm/run enroll trial --key-disk .cloud/media/trial.raw
linux/vm/run boot trial
```

1. Install creates a private directory, new 1 GiB raw file and fresh firmware variables. The read-only installer checks the VM product, mode, disk serial, size and every byte for zeros. It writes and compares the image extents, syncs and powers off. Wait for `INSTALL VERIFIED` and QEMU exit.
2. Enroll on the first disk boot. Type a new 12–128 byte synthetic passphrase twice at the hidden console prompt. Use the VM keyboard layout. The guest checks blank media, generates a separate recovery key, provisions encrypted storage, verifies both unlock methods and powers off. Wait for `ENROLLMENT COMPLETE`. Keep the new 1 MiB recovery medium secure. Never share it or attach it on a normal boot.
3. Boot starts a new process without CD, NIC, shared directory or passthrough. Enter the passphrase. Failed unlocks retry after a delay. Wait through display startup. In Home, press **Lock now** or **Ctrl+L**. Input inactivity locks after five minutes. Unsaved input and pending approvals are discarded. Wait for the locked prompt before leaving. To shut down, choose **System → Shut down** and wait for `POWER OFF` and exit. Repeat the boot command to return.

The launcher refuses reused install names and existing output media. A failed setup can leave partially written files. Start again with new names. Never reformat a disk containing activity. Keep private serial logs under the printed directory. An interrupted unlock requires authentication again. A missing profile, failed mount or missing enrollment marker stops startup. Stop using damaged media and restore into a new installation.

## Forgotten passphrase

Power off. Attach the matching recovery medium for one boot.

```bash
linux/vm/run recover trial --key-disk .cloud/media/trial.raw
linux/vm/run boot trial
```

After key verification, choose and confirm a replacement. Wait for `RECOVERY COMPLETE` and power-off. The recovery key remains valid. If interrupted during replacement, retry recovery with that key. Verify that the former passphrase fails and the replacement succeeds. Old disk copies retain the earlier key slots. Loss of both unlock methods loses access to this disk. Keep a separate verified backup.

## Backup and independent restore

Shut down Home. Run each command after the previous VM exits. For backup enter the source passphrase. For restore enter the newly enrolled destination passphrase. Each report is an authenticated, short-lived console readback outside Home. Compare cents, file digests and move receipts privately. Use report after saving activity.

```bash
linux/vm/run report trial
linux/vm/run backup trial --archive .cloud/archives/checkpoint.raw --archive-key .cloud/media/checkpoint.raw
linux/vm/run install replacement
linux/vm/run enroll replacement --key-disk .cloud/media/replacement.raw
linux/vm/run restore replacement --archive .cloud/archives/checkpoint.raw --archive-key .cloud/media/checkpoint.raw
linux/vm/run report replacement
linux/vm/run boot replacement
```

Wait for `BACKUP VERIFIED` and `RESTORE VERIFIED`. The 320 MiB archive uses a new key on a separate 1 MiB medium. Keep that pair identifiable by date and version, store them apart, and retain a known-good generation until the new one restores. Both are required. Restore checks the encrypted bytes before opening the archive. It requires a freshly enrolled, unused destination. A failed digest leaves it unused. An interrupted import can require a fresh installation. A valid old pair can reproduce outdated balances and review progress on a **new** disk. Reconcile the checkpoint with later activity before continuing. Never resume two branches of the same ledger.

## Build a candidate from source

Use a fresh checkout of the revision identified in [Sprint 4](SPRINT4.md), with at least 20 GiB free. The build host needs Internet access for upstream downloads. The VM itself runs disconnected.

- Use JDK 21 with the compiler module, Rust 1.88, a C linker, curl, Python 3.12, Playwright 1.62.0 and sandbox-capable Chromium. The [reference setup](../README.md) provides Rust via `scripts/setup` if needed. An existing Cargo toolchain also works.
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

After a clean shutdown, run `linux/vm/inspect trial --marker-file .cloud/marker` with a file containing only your distinctive invented note text. This checks the OS partition through debugfs, package exclusions, model and profile header, then scans every disk byte and serial log. Its positive control must match. Use the authenticated report for state. A negative scan alone cannot establish confidentiality.

## Separate regression build

Preserve the ordinary ISO and checksum elsewhere first. The following replaces both local files. Use a fresh name and keep the generated test recovery medium private.

```bash
linux/vm/image --regression
linux/vm/check proof
linux/vm/inspect proof --regression
```

The checker enrolls with disposable keyboard input, reauthenticates after a deliberate process exit and verifies two disconnected boots. Only this image contains the automated driver, alternate stories, probes, family tracing with strace and Robot tests. Captures and test copies stay inside its encrypted profile. Never use this image for ordinary qualification. Rebuild with plain `linux/vm/image` to return to the ordinary profile.

Run the complementary checks from the same checkout. Source `scripts/env` first when using the repository toolchain.

```bash
cargo fmt --manifest-path controller/Cargo.toml --check
cargo test --locked --manifest-path controller/Cargo.toml
cargo test --locked --manifest-path controller/Cargo.toml --features vm --target-dir .cloud/linux/vm-target
cargo build --release --locked --manifest-path controller/Cargo.toml --features vm --target-dir .cloud/linux/vm-target
python3 -B linux/tests/vm-broker.py .cloud/linux/vm-target/release/intent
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

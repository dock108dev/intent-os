# Original T2 Ubuntu live USB

> **For Sprint 3 use the [VM installation guide](VM.md) and [offline qualification report](SPRINT3.md).** The steps below concern a separate, older USB prototype. No physical installation has been validated or authorized. Never write the VM ISO to hardware.

[Mac trial, replacement installation and recovery](INSTALL.md) · [Paired tasks](../docs/comparison.md) · [Source decisions](../docs/sources.md)

This private test image adds a desktop session to [T2 Ubuntu 24.04 release v7.3.4-2](https://github.com/t2linux/T2-Ubuntu/releases/tag/v7.3.4-2). It uses GNOME, the existing manual Ubuntu installer and a local Swing Home window at login. Close Home for desktop apps. Launch it again from Activities by name or with `/intent-os/home`. Use the standard Ubuntu boot menu.

## Boundaries

- Rust still owns fixture planning, the closed action list, validation and single-use fictional approvals. The Android loopback transport stays separate. A Linux user session runs its broker as a private child over pipes with no listener or Android key. There is no Codex login, local model, real sports/social coverage or banking integration in this build.
- Linux compiles the existing Java review store and rover engine directly. Trackpad and chat share the same local game. Review transactions use the account, source, scope, item and revision. A session lock guards the state directory under `$XDG_STATE_HOME/intent-os` or `~/.local/state/intent-os`. State is ordinary private user data, unencrypted. A nonpersistent live reboot discards it.
- At build time, sandboxed Playwright reads 36 windows from the merged fixtures. USB mode reads those files through Rust's source and schema checks. “Complete” and timestamps refer to the synthetic check. The slow control delays a recording for cancellation testing. On a developer checkout only, the browser mode invokes the same worker as Android for each check. Closing its control pipe cancels work. In both modes, the view ignores stale replies and serializes new reads. All scenarios are deliberately selectable, including combinations that leave a story unchanged.
- The battery adapter reads Linux power supply data. The volume example asks PipeWire's wpctl to set the default output and reads the resulting level. Both depend on hardware and drivers. Never run the volume command as a hardware test until low volume is safe. This is a fixture app inside an Ubuntu installation. It is not a replacement window manager or a privileged system service.
- Build and signing checks for the existing Android app are independent. Do not use the Android mirror to claim Linux coverage. Keep the previous sprint's account and verification record untouched.

## Build on an isolated Linux x86-64 host

Use the repo root, a non-root user, a fresh checkout, 4 CPU cores, 16 GiB RAM and at least 20 GiB free. The tested toolchain used Debian 13, Bash, curl, coreutils, tar, a C compiler, JDK 21, Rust 1.88, Python 3.12, Playwright 1.62.0, sandboxed Chromium at /usr/bin/chromium, Xvfb, xauth, squashfs-tools 4.6.1 with zstd and pseudo-file support, and xorriso 1.5.6. Use system Cargo or the toolchain already prepared by scripts/setup. Build on Ubuntu 24.04 or a compatible glibc host. The Ubuntu target provides glibc 2.39.

```bash
linux/build
xvfb-run -a linux/test browser
xvfb-run -a linux/compare
linux/base
linux/image
xvfb-run -a linux/verify
```

The first build downloads checksum-pinned Temurin 21 and the Android-compatible org.json jar. `linux/base` joins and verifies four upstream ISO parts, then rebuilds the live filesystem with two launchers using a pseudo-file stream to preserve existing owners, modes, devices and capabilities. `linux/image` appends the clean application tree, updates media checks and recreates the UEFI, BIOS, GPT and Apple partition entries. The volume label, installer preseed, kernel, initrd and EFI boot image come from T2 Ubuntu. Never point these commands at a device. Outputs are `.cloud/linux/intent-os-t2.iso` and `.cloud/linux/intent-os-t2.iso.sha256`. Build timestamps, partition IDs and generated fixture window IDs can change between builds. Reuse the prepared base for app iterations and use `linux/build --reuse` only for an unchanged fixture catalog.

`linux/verify` checks the SHA-256 and boot records, extracts the app and launchers directly from the ISO, compares them to the build inputs and exercises the extracted Home under X. For a hardware-independent UEFI boot check run `linux/boot-test` with QEMU x86 and OVMF installed. It offers a read-only emulated USB with no NIC or internal disk. Use `--headless` for a private monitor socket under the printed directory. Boot can take many minutes under software emulation. Look for GRUB, Ubuntu and the desktop, then compare the Home window. This does not exercise Apple firmware or prove a successful SSD installation.

To use the app without booting the ISO, run the following on a graphical Linux development host. Omit the last argument to replay the recordings.

```bash
state=$(mktemp -d "$PWD/.cloud/linux/manual.XXXXXXXX")
XDG_STATE_HOME="$state" .cloud/linux/payload/intent-os/home browser
```

Run the existing broker and source regression checks separately.

```bash
source scripts/env
cargo fmt --manifest-path controller/Cargo.toml --check
cargo test --locked --manifest-path controller/Cargo.toml
scripts/rover
scripts/sources
```

Keep this candidate private. Before public redistribution, review Ubuntu branding, all upstream license notices and corresponding-source obligations, update ownership, secure-boot implications and the unsigned image distribution path.

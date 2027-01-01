# Intent OS on the 2018 Intel MacBook Pro

Sprint 10 targets **MacBookPro15,2 only**. This is an experimental, unsigned Debian 13 image with a community [T2 kernel](https://github.com/t2linux/T2-Debian-and-Ubuntu-Kernel/releases/tag/v6.18.71-xanmod1). Start with a USB trial. The [hardware trial](https://github.com/dock108dev/intent-os/issues/57) is open. No physical Mac has been qualified.

**Keep macOS if anything essential fails.** The optional replacement path permanently removes macOS, your files and local Recovery. There is no dual boot or rollback. A successful virtual installation cannot predict whether Apple firmware will boot the internal SSD.

## Prepare while macOS works

1. Check `sysctl -n hw.model` and `uname -m` in Terminal. Expect `MacBookPro15,2` and `x86_64`. Update macOS and firmware. Plug in power.
2. Make a full external backup and test restoring files. Check Apple account and Activation Lock access. Test Option-Command-R Internet Recovery to the utilities screen, then quit. Keep separate macOS installation media. Reinstalling macOS may be necessary to recover, change boot security or update firmware.
3. Save the Mac's Wi-Fi and Bluetooth firmware privately using [T2 Linux method 2](https://wiki.t2linux.org/guides/wifi-bluetooth/) while macOS is present. Store it with the disconnected backup. This image supports wired DHCP for Codex. Bring a USB Ethernet adapter, keyboard and mouse. It has no wireless setup, real speaker audio, Touch ID, tested sleep, automatic updates or Mac backup tool. Do not depend on the Touch Bar or store irreplaceable work here.
4. Use the **Sprint 10** `intent-mac.img` and matching `intent-mac.img.sha256`. Extract the ZIP first if supplied. In that folder run `shasum -a 256 -c intent-mac.img.sha256`. Check the digest against the private handoff. Stop on any mismatch. The Sprint 9 VM ISO and historical Ubuntu image are different products.
5. Disconnect backups. In [Etcher](https://etcher.balena.io/) choose **Flash from file**, select the IMG, then select **only a spare USB stick** (1 GB or larger). Verify its model and capacity. Flashing erases that stick. Wait for validation. Decline any macOS prompt to initialize the disk.
6. With macOS installed, restart holding Command-R. In Recovery open Utilities → Startup Security Utility, authenticate, choose **No Security** and allow external/removable boot. This reduces protection against malicious boot software. Keep the machine and boot media physically secure. See [Apple's instructions](https://support.apple.com/en-us/102522). If abandoning the trial, restore your previous settings in Recovery.

## Try Home first

- Shut down. Disconnect other storage. Connect the stick, power on holding Option (⌥), and choose the external **EFI Boot**. Wait for **INTENT OS / USB trial**. A missing menu or black screen is a reason to stop.
- Press **Enter**. Home runs in memory. Check display, keyboard, trackpad and right click or F12 for System Review. Ask Home to save a test note. Use invented data only. USB Home offers no account setup. Lock or shut down to exit. Nothing should persist.
- Cold boot the USB again. Type `check`. Check the displayed Apple SSD model and capacity. Wait for **Read-only check complete**. This checks the layout, EFI filesystem, free space, fallback boot path and USB payload without modifying the SSD. If a check fails, record the last visible step and stop. Do not delete EFI files or repartition to work around it.
- Try Home again from cold, then remove the stick and confirm that macOS still starts. Review [T2 hardware limitations](https://wiki.t2linux.org/state/). Record the outcome in #57 before deciding whether the compromises are acceptable.

## Optional full replacement

**Only the owner should take this step.** Require two successful trials, the read-only check, verified recovery, a tested backup and AC power. Disconnect all storage except the USB. Keep an external keyboard handy. The console uses US keys.

1. Boot the USB, type `install` and read the checks. Only a single internal Apple NVMe on the expected model, one EFI partition and one APFS partition are supported. Check the target again. Cancel with Enter at either confirmation.
2. Confirm the backup only if tested. Enter and repeat a strong new local passphrase, then a different strong recovery passphrase (12–128 bytes each). Keep the recovery passphrase offline. Either unlocks Home. Losing both loses access. Never submit them in Home, chat or GitHub.
3. Review the final disk and loss warning. Only proceed by typing the exact phrase and random number shown. This is the last decision before writes. Keep power connected until **Installed**. A failure after writing may require Internet Recovery and restoration of the entire Mac from backup. Never assume cancellation is possible after this point.
4. Press Enter for shutdown, remove the USB, then power on holding Option and choose the **internal EFI Boot**. If necessary, use Control while selecting it in Startup Manager to set the default. If it is missing, stop and preserve the disk. Use the recovery plan if necessary.
5. Unlock locally. With compatible wired Ethernet attached before startup, first setup offers Codex CLI sign-in with ChatGPT. Confirm privately on your own device or press Enter to continue offline. Ctrl+K opens the console later. Home uses the local classifier. No GitHub runner is registered automatically.
6. Save a synthetic note. Shut down from System, cold boot without USB, verify the note and test Ctrl+L. Verify recovery unlock separately. Report only the step reached and sanitized failures. Keep device codes, credentials, serials and personal screens private.

## Build on Debian 13 amd64

Use the [build prerequisites](VM.md#build-a-candidate-from-source) plus `fdisk` and `zstd`. Include /usr/sbin on PATH. From a clean checkout, run as a regular user.

```bash
scripts/setup
source scripts/env
linux/build
linux/vm/prepare
linux/mac/image
(cd .cloud/linux && sha256sum -c intent-mac.img.sha256)
```

Prepare the base only once. The build verifies pinned downloads and assembles a 512 MiB regular file without mounting host devices. GRUB loads a RAM-based system from the same drive it booted from. The USB adds a separate installer archive. The installed system uses a 1 GiB FAT partition in the former APFS extent, and LUKS2 with ext4 for the remainder. The existing EFI partition gains EFI/BOOT/BOOTX64.EFI. Existing fallback loaders cause a refusal. The boot files are unencrypted and unsigned. No protection against boot-file tampering or secure erasure of previous disk contents is claimed.

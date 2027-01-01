# Historical Mac trial and recovery notes

For the Debian USB candidate, follow the [Sprint 10 Mac guide](MAC.md).

> **For Sprint 5 use the [VM installation and recovery guide](VM.md) and [qualification report](SPRINT5.md).** The steps below concern a separate, older USB prototype. No physical installation has been validated or authorized. Never write the VM ISO to hardware.

**USB trial first. Linux as the only installed OS after the checks below.** This is a development image built on community T2 Ubuntu 24.04 with kernel 7.3.4-2-t2-noble and GNOME. Home is configured to open after sign-in. In the software VM, GNOME timed out and a direct graphical session worked. Keep this build at the USB trial stage until the normal desktop works on your Mac. Close it to reach the ordinary desktop or installer. No automatic disk erasure or partitioning was added.

## Before writing the USB

1. On the Mac, run `sysctl -n hw.model`. The expected identifier for this 13-inch 2018 Touch Bar model with four Thunderbolt ports is `MacBookPro15,2`. Pause if different. Keep power connected.
2. Update macOS and Apple firmware first. Back up the entire Mac externally and verify that files restore. Confirm access to your Apple account and Activation Lock recovery. Keep a separate macOS installer or recovery plan. Test Option-Command-R Internet Recovery through the utilities screen and quit without making changes. Losing the APFS container removes local recovery, your files, and the macOS path for firmware updates. Some startup-security changes may require reinstalling macOS.
3. Save the Mac's Wi-Fi and Bluetooth firmware **before** removing macOS. Follow [T2 Linux firmware method 2](https://wiki.t2linux.org/guides/wifi-bluetooth/) on macOS. Review the linked script, create `~/Downloads/firmware.tar`, copy it to separate removable storage, check that the archive is readable, and keep it private. Bring USB-C Ethernet, an external keyboard and mouse. The image does not include your Mac's firmware.
4. In the download folder, run `shasum -a 256 -c intent-os-t2.iso.sha256` with the ISO beside the checksum file. Continue only on OK. Use a raw image writer such as [Etcher](https://etcher.balena.io/) to flash **only an expendable USB stick** of at least 8 GB. Verify the selected model and capacity. Flashing replaces that stick's contents. Wait for validation. If macOS offers to initialize the disk, decline.
5. With macOS still present, restart holding Command-R. In Recovery open Utilities → Startup Security Utility, authenticate, select **No Security** under Secure Boot and allow booting from external or removable media. This lowers protection against untrusted boot software. Use trusted media only. See [Apple's guide](https://support.apple.com/en-us/102522) and the [T2 boot guide](https://wiki.t2linux.org/guides/preinstall/). Skip the latter's dual-boot partition preparation.

## Boot and test without installing

Shut down. Disconnect backups and other disks. Connect the USB, turn on while holding Option (⌥), and choose the external **EFI Boot**.

**For a first trial with the internal drive hidden, choose Ubuntu (NVMe blacklisted).** This upstream menu entry asks Linux to skip the NVMe driver. You can test Home, the display and input this way. Use your saved firmware or wired networking if needed. Verify the internal disk is absent in the live session.

For the SSD visibility check and subsequent manual installation, reboot the USB and choose **Try or Install Ubuntu**. In this mode the upstream `get-apple-firmware.service` attempts to mount macOS volumes temporarily to copy wireless firmware. It does not repartition the disk. If you want to skip that step, highlight the entry, press **e**, append `systemd.mask=get-apple-firmware.service` to the Linux kernel line before `---`, then boot with Ctrl-X. This change lasts one boot. These are hardware trial instructions. The actual Mac has not been tested.

Choose **Try Ubuntu** if prompted. Leave the installer closed. In Activities search for **Intent Home** if it doesn't open automatically. The standard Ubuntu boot and installer labels are intentional.

If the display stays black, try the other USB EFI entry or Safe Graphics. [T2 Ubuntu documents a GRUB issue](https://wiki.t2linux.org/distributions/ubuntu/installation/) on some Macs. Stop and investigate the documented rEFInd path while macOS still works. The NVMe-blacklisted option hides the SSD and cannot validate installation. **Do not erase macOS to fix a failed boot.**

### If GNOME fails after Linux starts

In the disposable QEMU guest, the first GNOME Shell start timed out and displayed “Oh no! Something has gone wrong.” The live system was still responsive. To test Home without relying on GNOME, press Ctrl-Alt-F3 (an external keyboard may help), log in to the live console as `ubuntu`, and run the following on **tty3**. It uses a separate temporary profile.

```bash
XDG_STATE_HOME=/tmp/demo startx /intent-os/home -- :2 vt3
```

This bypasses the window manager. The desktop installer is unavailable in this test session. Shut down the live system when done. A successful direct session by itself is **insufficient to proceed with installation**. If the normal desktop fails on your Mac, keep macOS and stop after the USB evaluation.

### Hardware checklist

Check these items twice, including after a cold USB boot.

- Open Terminal. Use `uname -r`, `cat /sys/class/dmi/id/product_name` and `lsblk -o NAME,MODEL,SIZE,TRAN,TYPE,FSTYPE,MOUNTPOINTS`. Expect a T2 kernel, the correct model, a USB device and the internal Apple SSD. Leave the SSD unmounted in the desktop. Stop if identification is uncertain.
- Type in Home with the built-in keyboard. Test the trackpad, Escape, Touch Bar, display, brightness, USB ports, battery and charging. Test Wi-Fi using the saved firmware if needed, Bluetooth, camera, low-volume audio, lid sleep/wake, restart and shutdown. The [T2 support matrix](https://wiki.t2linux.org/state/) lists limitations including suspend, Bluetooth, palm rejection and Force Touch. Assume no Touch ID.
- Try the stories below. Closing and reopening Home in one live session should preserve progress. A live reboot discards it. Keep personal data and accounts off this prototype.
- Reboot into macOS once with the USB disconnected. Confirm the backup, firmware archive and Internet Recovery still work. Stop here if any essential check failed.

## Replace macOS only after the trial passes

**The next section is destructive.** Return to the tested USB desktop with power connected and backups disconnected. Close Intent Home. Open the Ubuntu installer. Choose manual partitioning (**Something else**). Never use an automatic erase option or install alongside. Check the device model and capacity again. The nominal 256 GB internal drive may show about 233–238 GiB.

1. On the internal Apple SSD, identify the existing EFI System Partition and the macOS APFS container. Keep EFI intact, mounted at `/boot/efi` without formatting. Keep unrelated firmware partitions intact. If the layout differs, the disk is missing, or the installer cannot reuse EFI, cancel.
2. Only when ready to lose macOS and its data, remove the confirmed macOS APFS partition in the installer's pending layout. Create a single ext4 root filesystem mounted at `/` in the released space. This simple layout is unencrypted. If disk encryption is required, stop before committing changes.
3. Target the internal drive for the bootloader. Review every pending change. Cancel if EFI will be formatted or anything will be written to another disk. Only the owner should confirm writing the changes. Keep the USB until installation finishes.
4. Shut down, remove the USB and start the Mac. If necessary hold Option and choose the internal EFI Boot. Verify the T2 kernel, networking and Home again. If Home is missing, check `/intent-os/home`. If Wi-Fi is missing, follow the firmware guide's Linux instructions for the saved archive. With wired internet, T2 Ubuntu also provides `get-apple-firmware get_from_online`. Review that helper and its external downloads before use. Apply security updates while retaining a known-good T2 kernel.
5. Restart again and confirm rover and review history persist. If startup fails, boot the external USB for diagnosis. Internet Recovery or a macOS installer and your verified backup are the fallback. Reinstalling macOS can erase Linux.

## Five-minute Home walkthrough

The USB runs **recorded synthetic fixtures**. The scene selector affects the next request only. Select **standard** again before each story. Use the shortcuts or select a prompt in Examples and press Enter.

- **Replay** → Since 6:30 PM → open A → Done. Reopen for B and C. Select Full window and switch Next check to late before marking caught up. Close and reopen Home. Select late again and check for D alone. Acknowledge D and check again for verified empty. Partial, denied and stale scenes are read only. Use slow to test Stop.
- **Yankees** → see both scoring plays. Check P1 and P2 against the 3–2 lead at 9:04 PM. Mark caught up, then try quiet and correction. The new P1 revision reappears.
- **Selected posts** → Since 6:30 PM → two meetup updates → Done. Return for the four unseen posts. Saved reviews shows dated cached copies. This covers four fictional accounts.
- **Rover** → hint → Rotate right → Play here in chat. Type “Move forward one tile.” and then “Show the board”. Expect B2, East, one move left. Reopen Home and retry without spending that move. Forward docks at C2.
- **Examples** also provides local notes, pinning, device status and Bank ABC with a fictional $500 balance. The volume example changes the real Linux output level. All other story data is synthetic.

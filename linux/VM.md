# Install and recover Intent OS in QEMU

Use a **new disposable x86-64 UEFI VM** on a private Linux host. Use synthetic information and invented passphrases only. Read the [candidate record and trust boundaries](SPRINT8-FOLLOWUP.md) before starting. No hardware installation is qualified.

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

## Verify a withdrawal outside Home

1. After unlocking, press **F12** yourself, even if Home seems frozen. An alternative on this VM is a right click. Look for the plain **INTENT OS / SYSTEM REVIEW / F12** console. Never approve on the strength of a picture in Home. If the switch fails or the facts differ, lock with **Ctrl+L**. Never type your passphrase into Home.
2. Check Bank ABC, fictional funds, $500.00 (50000 cents) on a fresh disk. Enter returns to Home when there is no request. Ask “please withdraw 12.34 dollars”. Press F12 again. Compare all 32 characters of the request ID, the debit of 1234 cents and $500.00 → $487.66. A pending request has spent nothing. The remaining time shown is sampled at entry.
3. Enter, Escape or a left click cancels a pending withdrawal. Read the outcome and press Enter to return. The Home card is a snapshot. Choose **Check this request** for a matching last receipt. Another language request replaces any pending one.
4. For a fresh request you intend to approve, press **A**. Read the new prompt. Use the top number row to type the two displayed digits, then press **Y**. Release between presses. With a three-button mouse, right click to enter, then right click to review approval. Read the number of **extra** right clicks. Make exactly that many, releasing each time. Middle click once to approve. A wrong sequence cancels. Start over with a fresh request if needed. Enter still cancels before approval. The broker checks the two-minute deadline again before publishing. **L** or **Ctrl+L** ends the session during review. Wait for the locked prompt.
5. If the reply disappears, **do not repeat the request**. Unlock if needed and press F12. Match the last committed ID, sequence, before and after amounts. Another request for the same amount has a different ID. Cancelling it leaves the earlier receipt intact. Only the latest commit is retained. A missing, older or uncertain receipt cannot establish the outcome. Stop and compare the authenticated report and known checkpoints before any more activity. An unreadable ledger can prevent Home opening.

**If interrupted before Y or the middle click**, stop pressing keys. A private console switch or guard failure ends the decision. Wait for the locked prompt or power-off. After unlocking, check F12 before submitting a fresh request. If F12 opened before Home finished presenting the request, return and enter F12 again. Stop in Home discards an unfinished response. Once the request appears, use Cancel or enter F12 to cancel.

**Use the guest display to pace input.** Wait for the new instruction before pressing a confirmation key. A VM host can queue two presses and deliver them separately after a release. Losing host window focus is invisible to the guest. Explicitly lock before switching away. The guest cannot recall input still waiting on the host. The prompt changes between attempts but can repeat by chance. It helps reject queued input. The host still controls the console. Home suppresses draft export when selecting text. Other X clients with access to the display can still observe it or imitate Home. Keep private data out of Home.

## Forgotten passphrase

Power off. Attach the matching recovery medium for one boot.

```bash
linux/vm/run recover trial --key-disk .cloud/media/trial.raw
linux/vm/run boot trial
```

After key verification, choose and confirm a replacement. Wait for `RECOVERY COMPLETE` and power-off. The recovery key remains valid. If interrupted during replacement, retry recovery with that key. Between removal and publication neither local passphrase may work. Preserve the disk and the separate recovery medium. Never enroll over it. Verify that the former passphrase fails and the replacement succeeds. Old disk copies retain the earlier key slots. Loss of both unlock methods loses access to this disk. Keep a separate verified backup.

<a id="backup-and-independent-restore"></a>

## Back up and compare a checkpoint

Shut down Home and wait for QEMU to exit. A **backup** uses the source passphrase. A **restore** uses the newly enrolled destination’s passphrase. These are separate offline operations. Never send keys, passphrases, reports or comparison references to Home or GitHub.

1. Choose three unused paths. Run the authenticated report and record the full receipt ID, sequence, exact fictional cents and progress privately. Run backup and wait for `BACKUP VERIFIED`, `PROFILE SEALED`, power-off and process exit. Discard incomplete outputs. Keep the previous good backup until the new one restores.
2. Store the 320 MiB archive, its 1 MiB key and the private 1 MiB reference separately. The reference contains a version label and the full SHA-256 of this encrypted export. Keep it independently with your record of the work. Anyone with it can recognize a copy. It cannot unlock the backup or authorize import. A second export of the same activity normally has a different reference.
3. Install a fresh VM. Enroll with a new local passphrase and separate recovery disk. **Do not start Home on the destination.** Even an empty Home session consumes eligibility. Use `report` to check for “Unused enrollment”. Keep only one VM attached to any given disk.

```bash
umask 077
mkdir -p .cloud/references
linux/vm/run report trial
linux/vm/run backup trial --archive .cloud/archives/B.raw \
  --archive-key .cloud/media/B.raw --reference .cloud/references/B.raw
linux/vm/run install replacement
linux/vm/run enroll replacement --key-disk .cloud/media/replacement.raw
linux/vm/run restore replacement --archive .cloud/archives/B.raw \
  --archive-key .cloud/media/B.raw --reference .cloud/references/B.raw
```

The directory names illustrate separate media in this private lab. The host can inspect or replace all of them. Supply the reference for the checkpoint you **want**, even when the selected pair might be older. For example, to test A against B, change both archive and key paths to A and keep the reference path at B. Filename and modification time play no role.

### At the private preview

Check that the locked prompt says **Restore preview** before typing a destination passphrase. If it says **Open Home**, power off. Read the bank balance and last withdrawal, note and pin presence, unseen count across saved review windows and Rover position. The console also shows the full reference. Never rely on a screenshot in Home. No user text from the archive appears here. The review count covers saved revisions only. A missing receipt cannot rule out earlier activity.

| Guest result | What to do |
|---|---|
| Different checkpoint | Import is blocked. Enter exits. Wait for sealing and shutdown, then try another pair on this same destination. |
| Matches your reference | This is the identified export. Compare the facts with your own record. Press **R**, release it, read the consequence, use the top number row to type the two displayed digits, then press **Y** only if certain. |
| No reference | Sprint 5 pairs are supported. If you have lost the reference, omit the entire `--reference` argument. Independently reconcile the history. If you knowingly accept the uncertainty, press **U**, release it, use the top number row to type the two displayed digits, then press **Y**. Never remove a mismatching reference just to get past the warning. |
| Invalid archive, key, activity or reference | Nothing imported. Verify the media. A damaged archive and a swapped key can look identical. An unsupported reference or invalid saved state cannot be used. |
| Destination unavailable | Use `report` with media detached. Do not reset a used profile. |

**Recency is unknown in every case.** A valid old pair still opens, even if a newer withdrawal exists. An old reference replayed with its own pair will match. Do not resume two branches of a fictional ledger.

This screen uses the keyboard. Enter, Esc or L cancels before Y. Release keys between steps. A wrong digit or early Y cancels. Two minutes without completing the decision cancels it. Rechecking also has to finish within the deadline. **Y ends the cancellation window.** Keep the VM running. The guest checks the selection and unused profile again before copying. A refusal or cancellation exits the launcher unsuccessfully by design. Wait for `PROFILE SEALED` and exit. A changed input requires a new preview. If confirmation expires during rechecking after Y, no import takes place. The filesystem may already have updated its metadata. Use the detached report to check eligibility before retrying.

## Check an interrupted restore

**Leave Home closed.** Opening it on a fresh enrollment ends restore eligibility. If the final message vanished, or even after `RESTORE VERIFIED`, wait for the VM to exit. Keep the source and all backup media. Do not submit the withdrawal again.

1. Detach everything except the destination disk. Run the first command. Before entering the destination passphrase, look for **Recovery check only** and **Disk only** in the guest. The keyboard report shows the last receipt or its absence, exact cents, note and pin presence, unseen revisions in saved windows, and Rover moves. An absent receipt leaves earlier activity uncertain.
2. Press **Enter**, **Esc** or **L** to clear, seal and power off. The report also closes after five idle minutes. Wait for exit. Run it again as needed.
3. To compare with B, use the second command with the intended independent reference. Confirm **Compare with attached backup** in the guest. Keep the recovery disk detached. Wait for the result on the guest screen. The host cannot tell you which work survived.

```bash
linux/vm/run report replacement
linux/vm/run report replacement --archive .cloud/archives/B.raw \
  --archive-key .cloud/media/B.raw --reference .cloud/references/B.raw
```

| Guest result | Safe next action |
|---|---|
| Unused enrollment | Exit with eligibility intact. Verify the backup choice and start a [separate restore](#back-up-and-compare-a-checkpoint). Review and confirm again. |
| Saved work matches | Verify receipt and progress. Exit, detach all media and run `linux/vm/run boot replacement`. Continue from disk. Never repeat import. |
| Saved work differs | Preserve disk, source and backup. Investigate the named categories. Neither history is known to be newer. |
| Intended backup unconfirmed | Preserve the disk. Check the pair, key and independent reference, then rerun the comparison. Agreement with a different export still leaves the intended backup unverified. |
| Recovery required or unreadable profile | Stop. Preserve the media. Restore a verified backup onto another newly enrolled destination. Never reset the ledger. |

The report attaches the disk read-only. It can replay committed filesystem changes on a private RAM copy. Allow 4096 MiB guest RAM. A failed or interrupted check establishes no result. If the prompt stalls, preserve the stopped disk and restart the same read-only check in a fresh VM process. Never interpret elapsed time as success or failure. If a medium is missing, run the first command to see disk facts. An invalid pair or reference can leave those facts visible while the launcher reports an incomplete comparison. An absent reference cannot establish identity. The comparison checks exact saved bytes including optional file absence. It cannot prove that an import happened, exclude later work elsewhere or recover deleted history.

After a match, use F12 and compare the full receipt with your private record. Reopen the pin and selected posts. At B2 east with one move left, Retry must spend nothing. Forward once should dock at C2. Shut down through System and verify after another disk-only cold boot.

## Build a candidate from source

Use a fresh checkout of `9e63818e55feb60457bcbc174a48c42166445075` for the [ordinary Sprint 8 candidate](SPRINT8-FOLLOWUP.md), with at least 20 GiB free. The build host needs Internet access for upstream downloads. The VM itself runs disconnected.

- Use JDK 21 with the compiler module, Rust 1.88, a C linker, curl, Python 3.12, Playwright 1.62.0 and sandbox-capable Chromium. The [reference setup](../README.md) provides Rust via `scripts/setup` if needed. An existing Cargo toolchain also works.
- On Debian 13 use libc6-dev for static linking, libfaketime (set `FAKETIME_LIB` to the absolute libfaketime.so.1 path if installed locally), binutils, cpio, gzip, tar, busybox-static, gdisk, grub-common, grub-efi-amd64-bin, dosfstools, mtools, e2fsprogs 1.47.2 with tar input support, squashfs-tools, xorriso, Xvfb and xauth. Use the distribution's standard mke2fs configuration. User-local installations can specify `MKE2FS_CONFIG` and `GRUB_DIR` (the x86_64-efi module directory).
- The builder uses regular files without loop mounts or elevated privileges. If downloading the JSON jar fails, the builder tries the alternate Maven Central hostname. Both require the same pinned SHA-256. A hash mismatch stops the build. It checks the pinned upstream ISO, JRE and JSON jar. The installer uses the T2 kernel and selected drivers, Ubuntu Xorg, input stack, fonts, ALSA and ELF dependencies from that ISO. The host supplies static BusyBox and GRUB.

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

Wait for all installers to exit. Keep the ISO and checksum unchanged throughout each install. The Linux launcher checks the digest of a sealed in-memory copy and passes that same copy to QEMU. Allow about 315 MiB extra host memory during installation. A compromised host can still replace both the expected hash and payload. Preserve the ordinary ISO and checksum elsewhere first. The following replaces both local files. Use a fresh name and keep the generated test recovery medium private.

```bash
linux/vm/image --regression
linux/vm/check proof
linux/vm/inspect proof --regression
```

The checker enrolls with disposable keyboard input, reauthenticates after a deliberate process exit and verifies two disconnected boots. The checker also locks manually and samples both X selections from a separate client. The regression guard prints the synthetic challenge to its private test log for the keyboard driver. Ordinary media exclude this instrumentation. Only this image contains the automated driver, alternate stories, probes, family tracing with strace and Robot tests. Captures and test copies stay inside its encrypted profile. Never use this image for ordinary qualification. Rebuild with plain `linux/vm/image` to return to the ordinary profile.

Run the complementary checks from the same checkout. Source `scripts/env` first when using the repository toolchain.

```bash
cargo fmt --manifest-path controller/Cargo.toml --check
cargo test --locked --manifest-path controller/Cargo.toml
cargo test --locked --manifest-path controller/Cargo.toml --features vm --target-dir .cloud/linux/vm-target
cargo build --release --locked --manifest-path controller/Cargo.toml --features vm --target-dir .cloud/linux/vm-target
python3 -B linux/tests/vm-broker.py .cloud/linux/vm-target/release/intent
linux/tests/recovery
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

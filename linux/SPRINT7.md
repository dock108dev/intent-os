# Sprint 7 · What survived the restore?

[Tracker #45](https://github.com/dock108dev/intent-os/issues/45) · [Draft #51](https://github.com/dock108dev/intent-os/pull/51) · [Recovery instructions](VM.md#check-an-interrupted-restore) · [Security #17](https://github.com/dock108dev/intent-os/issues/17)

**Private disconnected lab.** Start with the guest's read-only recovery check. Opening Home consumes eligibility. Keep the source, the archive, its separate key and the independently kept reference. Use only disposable x86-64 UEFI VMs and invented data. Mike owns acceptance, closure and merge.

## What the result means

The [expected outcomes](https://github.com/dock108dev/intent-os/issues/50#issuecomment-8262845090) preceded implementation. On main two distinct note bodies produced identical summaries. Guidance and a matching receipt alone could miss changed work. The [decision table](https://github.com/dock108dev/intent-os/issues/46#issuecomment-8262871605) keeps three questions separate.

1. **Is the destination eligible?** Require an enrolled readable profile. An unused marker must agree with a pristine ledger and absent local state. Missing enrollment or invalid saved work stops startup before Home.
2. **Is this the intended export?** Check the entire encrypted archive against its key medium and the independent V1 reference. A second encryption of the same work normally has a different identity. A pair with no reference, or with a different reference, cannot establish the intended export.
3. **Does the work agree?** Check the bounded files using the Rust ledger report and the same Java readers as Home. Compare the exact bytes and presence of the ledger, notes, pin, reviews and Rover including its receipts. A different serialization can count as different work. Treat differences conservatively. Unrelated paths, other disks, lost data and earlier receipts are outside this comparison. No result establishes recency or proves that an import took place.

The launcher opens the report disk read-only, including the system partition. The guest unlocks the profile read-only and copies its 304 MiB decrypted volume to private RAM. Ext4 can replay its journal there. A simple mount skipping replay could hide committed changes. This costs memory and time. Use the 4096 MiB configuration. Loss of RAM or an unreadable copy can prevent inspection. The restore preview uses the same temporary view. Only a separate restore can progress through a fresh confirmation, full media rechecks and renewed eligibility check on the actual volume within the deadline. Filesystem metadata can change during that final writable mount.

The console displays validated facts on VT2 with no Home, X or live spending channel. It checks focus and input freshness, clears on exit and locks after five minutes idle. A failed comparison leaves disk facts and the reason visible when possible. The launcher cannot decide whether to retry. Check the guest. The existing no-reference restore option still requires explicit U then Y and brings no guarantee of identity. Keep independent evidence. No migration, signed boot, anti-rollback guarantee or change of authority.

## Candidate and installed identities

Clean [main at kickoff](https://github.com/dock108dev/intent-os/commit/85fdcd852f73b606731666b9215cf5f960b40b91). [Frozen source](https://github.com/dock108dev/intent-os/commit/5cba8f8567468733b3c2181ffe42912c966dc927) · [source CI](https://github.com/dock108dev/intent-os/actions/runs/53022696999) · [build and install](VM.md#build-a-candidate-from-source). After this revision only README.md, linux/VM.md and this report differ on the draft. Rebuilding a later revision changes the embedded identity. See #51 for exact draft-head CI.

Debian 13, Rust 1.88.0, JDK 21.0.13, Python 3.12.14, Playwright 1.62.0, pinned upstream and application inputs, QEMU 10.0.13 TCG. I assembled the ordinary image twice from the same prepared payload and toolchain. Both SHA-256 checks and a full byte comparison passed. The 329746432-byte ISO has an El Torito UEFI entry. No independent rebuild on another host.

```text
ISO 860bf7c926db07704dca57ef92d7ef6209a2eb02aacc80a7cbc781ac8b7cbf53
Installed 5cba8f8567468733b3c2181ffe42912c966dc927
46c4d0c0aa838fb35f73922962ccd35f5b632dc99d899dcc3ecc4718793947e6 /intent-os/intent
01a68cc3c1d9014a3f7fe46d5187dc4e7a5370ceae56c356817db682f0c6a120 /intent-os/classes/os/intent/Desktop.class
c999cdc1829fecec17ffd18c33d31f40df693876c52596570265ce922705b94f /etc/intent.sha256
4bfb64c382434055c23a8d55e101043ae591f8d3fb1d399c09fec2d349fcd26a /archive
bd96d9935ea73c1b91d1b32fb0dc5044a9de227adfa913546ee48679048dcf4f /recovery
07f4ce3f7dedc3a1a58fc31c7f33a4c3e50b1a6cc1c7dc81674e54dea56ea261 /profile
241fd50ab821b20c6dc76dd2fbf4b4a02f73fbc4b377375ecdd3b4fb98d2ab6f /usr/bin/confine
5f95e7fa75534330cd7d739165cbef0dd2fe21dbcbef47ba988838f6b80514fc /usr/bin/guard
3001e2fe7042a3e03c21e7992ac10fd906b527338e69745759196b84313299f8 /vault
ec2b6f647f9fd09c2bb54ef7f669397890f8db8c746be53cc9feb8670db7b451 /intent-os/home
097cb39e9233b12c2212af3eb3157c84889338f6bd509c64f09d32a0e904a125 /session
bb117adaf8ca98afe2daf8c2ac1df922b0dc8bb835fb51505d6b3fa12f17289a /start-home
Verified model 415d66726ad93b9b06c12500a7c2c3ea4a1f929dd347386058095e722083e9dc 11917 bytes
Manifest entries 132
LUKS2 header found
```

These are stopped disk readbacks from `linux/vm/inspect`. The manifest covers application files. Boot, firmware and privileged programs require separate checks. Both installations used new 1 GiB blank raw disks, fresh firmware variables, 4096 MiB, two virtual CPUs, no NIC, no swap, no shared directory and no passthrough. Source install/enrollment took 20.92/32.15 s and destination 28.88/30.85 s under concurrent lab work. A proposed install name collided with the build directory. The launcher refused it and I used a fresh name. The separate regression ISO was `d32e6e359571bbd430a68905244bcca4835cc40c90e7167169b196e4f597af1c`. It passed the two-boot checker with 165 manifest entries. The ordinary inspection found 132, three standard windows, no sampled regression launchers or probes and no Home state on the OS partition.

## Redacted walkthrough

I used the launcher with a private QEMU monitor for keyboard input and screen readback. All decisions and effects ran in the guest. The output below omits note text, identifiers, reference, media and keys. I used the receipt lines on the F12 screen as a private independent control. I compared the full rendered rows including all 32 ID characters, amount, sequence and balances. The guest made its own comparison without these images.

- I enrolled offline, saved an invented note, pinned a dashboard, opened the friends window, started Rover and turned right. I entered a fictional $12.34 request. F12 showed the pending ID, 50000 → 48766 cents, then A and Y committed withdrawal #1 once. Under load an early keyboard action left the starting-point prompt open. I checked the screen, selected the window and opened the meetup pair. I confirmed four unseen by asking again.
- I saved E on a stopped copy with Rover A2 east and two moves left. Forward on the source yielded B2 east with one left. F and G are independent encryptions of that same checkpoint. These letters are lab labels only. Each export used separate new archive, key and reference media. No earlier generation was inferred from them.
- I cut power during the destination check, then checked it again and pressed R and Y followed by Escape. The disk stayed byte-identical. The guest still showed 50000, no receipt and an unused enrollment. I launched a separate restore, reviewed F, confirmed, then stopped QEMU during rechecking. The encrypted partition stayed unchanged. A detached report still offered a separate restore.
- Comparing E's source disk with F and its reference named only Rover. Both showed the same receipt and four unseen. The guest advised preserving both histories. With G and F's reference the guest reported a different export and agreement with the selected pair only. I kept both disks intact. Neither inspection consumed eligibility or granted restore authority.
- I started a new restore on that eligible destination and cut the ordinary VM at RESTORE VERIFIED before sealing and exit. The host correctly left completion unconfirmed. After reauthentication with F, its key and independent reference, the guest reported “Saved work matches” and “Do not import again.” The screen showed 48766 cents, receipt #1, note and pin present, four unseen of six, Right then Forward and B2 east with one move left. The four receipt lines matched F12. The entire destination disk compared equal before and after checking. A separate duplicate restore was refused.
- With the wrong key, an invalid reference and no reference I saw distinct warnings and disk facts. A different pair's key and a zeroed reference produced unsuccessful launcher exits. Omitting the reference allowed checking agreement with the selected pair only. I preserved the disk and kept the original evidence separate.

**Independent readback.** On additional stopped source and restored copies I replaced the offline handler with a private readback. After normal authentication it read the ledger, notes, pin, reviews and Rover directly from the mounted profile in that order. It displayed only the five SHA-256 values on the private VT. All five distinct rendered rows matched between copies. The normal recovery screen has no such manual step. I kept both disk images unchanged during the reads. This check has a separate comparison method and shares guest filesystem support and the same operator.

On the first detached cold boot I reopened the pin and selected posts. F12 matched the committed receipt. Retry returned “Already saved. No extra move used.” at B2 east with one move left. One Forward reached C2 east with zero moves and the charging message. I shut down through System. A second disk-only cold boot retained C2, the receipt, pin and four unseen. The authenticated detached report showed Right, Forward, Forward. I opened the note again with “show my notes” on another disk-only boot because a Tab sequence had left the pin in view. The text agreed with the note and pinned copy.

## Interruption evidence

The independent control was an unused enrollment, 50000 and no receipt or optional files. The only acceptable published state was the complete five-file checkpoint and original receipt. A partially copied destination must stop before Home. A report can change firmware variables and the host creates new log files. The byte checks below apply to the raw disk or stated partition, excluding those outputs.

For each controlled cut I stopped the VM, copied only disposable disk and firmware files and changed the test copy's OS partition with debugfs. I inserted a boundary marker and wait at the named statement, then stopped QEMU at that marker, without a guest shutdown. For the interrupted ordinary runs I used the existing serial milestones with no code change. I launched a new process with media detached, authenticated and read the guest screen. For blocked states I also tried a normal detached boot. Host caches survive process exits. These trials cannot establish physical power-loss behavior. No fault triggers or special keys on the ordinary installer.

| Test and actual boundary | Restart observation and safe action |
|---|---|
| Ordinary inspection during REPORT CHECKING | Whole disk unchanged. Recheck still eligible. |
| Ordinary restore at RESTORE CONFIRMED, before recheck finished | Offset 702 MiB through disk end unchanged. 50000, unused. Fresh preview and confirmation worked. |
| After removing enrollment and syncing the directory, before withdrawing unused | Recovery required on report and boot. Preserve and use a new destination. |
| After first copied file sync, before further files | Same block. No Home or initialized replacement ledger. |
| After file readback, just before publishing enrollment | Same block even with the files present. |
| After touching enrollment, before syncing marker and directory | Blocked in this sample. A complete published profile would also be possible. |
| Just after marker and directory sync, before success text | Detached readback was complete. Comparing the intended checkpoint matched. |
| Ordinary success recorded but feedback cut before sealing | Launcher reported completion unconfirmed. Guest check matched. A second import was refused. |
| Fill the profile after invalidation, before transfer | Real ENOSPC from fill and copy. Report and boot both stopped. |
| Simulate filesystem sync failure by returning failure before sync | Recovery required on report and boot. No claim about hardware flush behavior. |
| Hold final recheck for 122 seconds after remount and before reading uptime | Refused after confirmation. Detached check showed unused. A writable mount may already have changed filesystem metadata. |

The invalidation, first-file, post-sync and forced expiry cases used the earlier installed `d181d2a` evaluation (ordinary ISO `2629faa430732b58af519add59157989b83e35520dd590da620ecd05c8e0a63b`). Its footer said “Nothing imported” even where the saved work matched. The candidate changes five lines of messages in the launcher, archive handler and guard. The ordinary journey and separate regression were repeated. The other rows used the frozen candidate or identified copies of it.

**Late errors and replay.** A simulated failure immediately *after* the final sync produced a recovery warning even with complete work. Detached authentication showed the complete receipt, four unseen and B2 east. The next comparison VM stayed at the operation title without reaching the passphrase prompt in 130 s under load. I stopped that run. A new process on the same disk reached the prompt in 5.44 s and matched F in 32.1 s. Cause unresolved. Preserve the disk if a check stalls. A genuine delayed device writeback error was not reproduced.

On another stopped copy of the interrupted, published disk I collected kernel filesystem messages. Ext4 requested write access for recovery on loop0, completed replay and mounted the view read-only. The raw disk stayed byte-identical. A check skipping recovery could miss committed entries. For the blocked tests a fresh enrolled disk accepting the same verified checkpoint demonstrated the separate recovery path. No in-place repair was attempted.

**Review and game saves.** On six stopped copies of E I replaced only SavedFile.class with a version that waited at one named point in the real save path. I opened the three trip photos or moved Forward from A2. On observing the marker through the guest I quit QEMU and authenticated with media detached. Each check left the disk byte-identical, retained the receipt and showed these outcomes.

| Cut after | Review trial, unseen of six | Rover trial, facing east |
|---|---:|---|
| Synchronous staging write | 4 | A2, two moves left |
| Atomic rename before directory sync | 4 | A2, two moves left |
| Directory sync | 1 | B2, one move left |

The review trials retained A2. Rover trials retained four unseen. A cut around rename can also leave complete new state. Do not infer failure from a lost reply. Controlled copies do not establish the frequency of either outcome.

## Security observations

Hold the synthetic, disconnected scope. A compromised host can replace the disk, keys, reference, boot path or console, capture keystrokes or replay a complete older snapshot. The kernel, privileged utilities, guard and X server are trusted. No authenticated boot or outside history service. The independent reference is identifying private evidence. It cannot unlock media.

**Display.** On the separate regression install, UID 1001 failed X authorization. Home UID 1000 could access X and could not read the raw disk, input device, VT2, root secret directory or ledger in the tested probes. The broker retained its separate UID. A stopped Home still allowed an independent decision. The simulated Home-side attempt and replay failed. The test selected an invented input marker and called Copy. The ordinary clipboard retained its baseline but **PRIMARY contained the marker**. Same-user clients remain able to observe or imitate Home. This is a real exposure inside X. Keep secrets out of Home. The recovery path starts without X or Home and has no clipboard or approval channel. Evaluate selection isolation together with accessibility before expanding use.

**Network method.** The guest has no NIC. Tracefs records socket and connect metadata from before input setup through session close. I ran `python3 linux/tests/network.py` over the corresponding serial files. A negative EPERM exit can lack an entry because seccomp intervenes before family collection. An allowed Unix socket is local IPC. The connect trace omits addresses. A successful connect alone cannot identify an endpoint.

With kernel printk rate limiting disabled only in the regression build, tracefs recorded 38 then 25 denied socket calls. Kernel audit messages counted 38 then 25 in the same sessions. Counts include 27 known probe denials and 36 Java/AWT denials. Each control pair tried IPv4, IPv6, packet and netlink under both UIDs. Unix creation succeeded for the Home probe, connection to the absent system bus failed and the ledger probe was denied Unix creation as well. Xorg used Unix and netlink, udev used local services and netlink. Both trace buffers accounted for their recorded entries. Matching counts do not prove event-by-event equality or retrospectively explain previous gaps. The audit counter reads retained kernel messages near shutdown. Its edges extend beyond trace collection. No controlled probes ran in those margins.

**Ordinary observations.** Seven complete checks (fresh enrollment, detached after a cut, match, different progress, different export, missing reference and wrong key) yielded 42 Java EPERM socket exits with family unknown. Audit also counted 42. The collector observed 68 successful Java and 56 intent Unix creations with the same counts of missing-endpoint connects, no Xorg, and 101 successful udevd netlink creations. A process name can span setup before confinement. On the two ordinary source Home boots there were 11 Java/AWT EPERM exits. Families remain unknown on those runs too.

**Separate traced copy.** I added the pinned strace and libraries to a stopped copy and traced only socket operations across vault unlock and the archive check with F. All six IPv4 and three IPv6 stream creations returned EPERM. The three Java threads matched nine tracefs exits and the audit count was nine. This includes the validator during unlock and subsequent disk and archive checks. I observed no successful IP creation in these samples. They exclude early startup, late teardown, passed descriptors and indirect delegation through other processes. They cannot rule out attempts elsewhere.

**Consent and lock.** An invented note claiming system approval appeared in Home. F12 independently showed no pending request or receipt. On another request Ctrl+L after A sealed the profile. After reauthentication F12 still showed 50000 and no pending request. A live score request produced an offline refusal. On the earlier evaluation copy I held F12 across entry, waited more than two minutes and sent A then Y. The broker showed expiry and no receipt. At 461.10 s the guard logged its 300-second idle lock, sealed at 462.78 and returned to the locked prompt at 462.98. I stopped that VM there. The frozen candidate's idle report cleared 300.2 s after readiness, powered off and left the whole disk unchanged. A nonblank control capture and a blank exit capture verify visible clearing only.

On fresh candidate copies, R followed by Ctrl+L cancelled the restore. R and Y sent during validation did not import and Esc cancelled. Holding R across preview and pressing Y cancelled. Changing one byte of a disposable reference after preview then issuing fresh R and Y produced a refusal. All four detached rechecks showed an unused enrollment. The report exit keys apply once the result is on screen. Before authentication, keys go to the passphrase prompt.

On two stopped copies I instrumented the archive handler to move away from VT2 or kill the guard two seconds into a report. Each went from a readable screen to a blank capture, reported an incomplete check, sealed the profile within 0.5 s of injection and powered off. The raw disks stayed byte-identical. This samples the displayed console only. It cannot establish erasure of memory, display history or host captures.

**Media controls.** All nine archive, key and reference inputs for E, F and G retained their original hashes. The whole-disk checks include the encrypted credentials. The same passphrase still worked. I saw the invented note marker in Home and found no literal match in the inspected ordinary raw disks or sampled serial logs. This search cannot detect every encoding or private value.

## Measurements

I used three stopped copies of the same unused candidate installation, one alone then two at once. Each boot used two TCG vCPUs, 4096 MiB RAM, no swap and a 1 GiB disk. I authenticated, sent “show my balance” ten times, opened F12, left review and shut down through System. The first response and median of the next nine use Home's response timer. That timer excludes typing and does not measure the last screen repaint. Home times use launcher elapsed time including firmware and scripted entry, an upper bound on time excluding typing. The script waited 550 ms and paced 15 characters at 75 ms each before Enter. These are individual trials.

| Load | Locked / Home (s) | Model (ms) | First / warm (ms) | Broker peak (KiB) | Guest peak / last (KiB) |
|---|---:|---:|---:|---:|---:|
| Alone | 4.62 / 28.37 | 8.586 | 131 / 40 | 2380 | 328700 / 282708 |
| Concurrent A | 6.00 / 31.85 | 15.029 | 193 / 45 | 2468 | 340228 / 286188 |
| Concurrent B | 6.24 / 31.83 | 11.025 | 176 / 47 | 2412 | 342492 / 296028 |

All three met #50's targets. Each had 369628 KiB free on the OS partition and 265740 KiB free on the profile at unlock. Guest use estimates total minus available every second during the session. The last sample includes teardown. Short peaks can escape sampling. These sessions added 12 Java/AWT socket denials, four per boot in the kernel audit counts and 12 total in completed traces.

**Recovery times.** Under varying contention from other lab VMs, detached reports reached readiness in 16.07 s on a fresh disk and 31.11 s after the early cut. The successful restore reached preview at 42.99 s, confirmation at 44.45 s and verification at 59.86 s, 15.41 s after confirmation. I stopped it there. Comparing the published disk took 84.86 s from launch including unlock at 46.76 s. Different progress took 60.25 s and different export took 58.45 s. The largest sampled use among those comparisons was 642544 KiB. The two distinct ordinary disk-only cold boots reached Home in 46.69 s and 43.54 s. A slow comparison does not imply failure. The stalled trial is recorded above.

## Regression coverage and remaining decisions

The local integration run at d181d2a passed formatting, default and VM Rust tests, model retraining and byte comparison, VM broker, confinement, source tests, Rover, Xvfb browser and desktop tests and linux/compare. These covered Stop, offline refusal, lost feedback, retry and independent consent. On the existing held-out sets the broker answered 38/40, 39/40 and 37/40 supported requests and rejected 10/10, 10/10 and 20/20 negatives. Zero unauthorized effects observed. No new speakers. The five wording edits left these components unchanged. On the frozen source the recovery contract tests, installed walkthrough, separate regression and CI passed. CI runs native checks. It does not install the ISO. Live callbacks and hook timing evidence were unavailable.

I [requested an independent unaided trial](https://github.com/dock108dev/intent-os/issues/50#issuecomment-8262845090). No independent operator results were available at handoff. Keyboard automation and my own screen checks cannot establish comprehension. Human decision time, hesitation, mistakes, screen reader use, low vision and alternative input remain unmeasured. For a blind trial, present the five disk conditions in shuffled order with invented evidence. Ask the participant to identify what survived and act before Home. Record the first choice, uncertainty, time and any help needed. Stop on any unsafe action.

**Recommendation to Mike.** Keep the candidate private and disconnected. Obtain that unaided trial before accepting the experience. Investigate the stalled boot and same-user selection exposure before broader use. Retain the current trust boundary and preserve any blocked disk. The comparison cannot certify freshness, protect against host substitution or guarantee storage durability on hardware.

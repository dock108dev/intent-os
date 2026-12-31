# Sprint 6 · Recognize the backup before restoring

[Tracker #38](https://github.com/dock108dev/intent-os/issues/38) · [Draft #44](https://github.com/dock108dev/intent-os/pull/44) · [Security #17](https://github.com/dock108dev/intent-os/issues/17) · [Recovery guide](VM.md#back-up-and-compare-a-checkpoint)

Private lab only. I operated QEMU via its local monitor, typed through the virtual keyboard, used the virtual pointer and inspected captured screens and serial timings. I ran the native checks and instrumented guests. Hosted CI is a separate runner. No second operator, new speaker, human recognition or accessibility study, hardware test or independent reproduction. No live harness callbacks or hook timing evidence. Mike owns acceptance, closure and merge.

## Identity and reproducibility

Merged main at kickoff was [fc97f1c](https://github.com/dock108dev/intent-os/commit/fc97f1ca41e4641c30d7f198abf057ccc614623f). Only the evidence and guide changed after [Sprint 5’s measured 58c326d](SPRINT5.md). The main application manifest SHA-256 was `aca1297bbd1e5b16684d013e4ba5175f179f88c773b10375a0177125e2ec8601`. Main and candidate shared the broker, Desktop.class and model identities below. The fresh main ISO hash was `014559da9a8d6e54cac35c25adb8a684c6f223eb4b126a4768c819f141b8f669`. [Build instructions](VM.md#build-a-candidate-from-source) cover the tools and checks. I used Debian 13, QEMU 10.0.13 TCG, JDK 21.0.13, Rust 1.88, Playwright 1.62 and the pinned upstream inputs. The ordinary assembly ran twice with the same prepared payload and toolchain. Both files passed checksum and byte comparison. The handoff commit changes only README.md, linux/VM.md and this report. The build embeds the commit ID. Use the source revision below to reproduce the ISO. See #44 for CI on the documentation head.

- Embedded revision [f39538fd2f4ccbb6fc107dc8f636fcf52ed78413](https://github.com/dock108dev/intent-os/commit/f39538fd2f4ccbb6fc107dc8f636fcf52ed78413) · [candidate CI](https://github.com/dock108dev/intent-os/actions/runs/53011864610)
- Ordinary ISO, 329746432 bytes · SHA-256 `39e71f73c00b093fd5952c4678517fdf941dd5e67c3451019db239fcaf1bedf4`

## Decision and trust boundary

On merged main the launcher attaches a read-only archive and key, the session unlocks and mounts the destination read-write, and archive validates the pair and profile. It immediately removes `.enrolled`. That breaks normal startup even before `.unused` or any data changes. The mount alone can change filesystem metadata.

The new flow authenticates and mounts the destination read-only without journal replay. No Home, broker session, X client, shared approval file or listener participates. The guest checks the encrypted bytes against the detached key medium before opening it read-only. The private V1 comparison medium contains `Intent-v1 `, 64 lowercase SHA-256 digits for the entire encrypted archive, LF and zero padding to 1 MiB. Export writes this after checking the saved bytes and key record. No expiry or implicit ordering. A newly encrypted copy of the same logical work can differ. An exact copy matches. The reference identifies one export only and grants no authority. An internal generation field would need another format and migration, and an older generation could still be replayed. The original archive, passphrase, recovery and key formats remain intact.

The root-only snapshot contains only the five allowed files that exist. The ledger is mandatory. The guest caps notes and reviews at 1 MiB each, the pin at 2 MiB, and Rover at 4096 bytes. Links, special files, empty files and excessive sizes are refused on those paths. Rust parses up to 512 bytes as canonical integer or latest V1 receipt. Java checks the text and saved progress on private copies, using the same event boundary, revision rules and board replay as Home. Absent optional files have explicit empty states. Unrelated paths are ignored. No saved message, filename or user-controlled identifier is printed by the summary. Saved review counts aggregate available cached windows. Clearing or losing a cache can remove it from that count. The separate key medium is trusted. Control of both media, a malicious filesystem implementation, the host, privileged OS or replaced boot chain remain outside this check.

The guard grabs kernel input on VT2, flushes queued terminal input and requires a new press after release on each screen. It checks focus, event time, input loss and a boot-time deadline. On confirmation the guest re-reads the complete encrypted archive, key medium, comparison medium when present and encrypted destination. It keeps the authenticated mapping, rechecks eligibility after mounting writable and checks the deadline again. The import uses only the frozen snapshot. Marker removal and directory sync precede transfer. After file checks, ownership, filesystem sync, unmount, buffer flush and remount, the guest compares every selected file before publishing and syncing enrollment. A cut can require replacing the destination. A trusted host can always replay an entire disk or manipulate the console.

## Matched cold boots

The host had a four-CPU quota. Each VM used two emulated CPUs, 4096 MiB RAM, no swap, a 1 GiB raw disk and no NIC. Each row starts a new QEMU process without CD or key media. Main and candidate used empty synthetic profiles, 15-character keyboard entry, ten identical balance prompts, F12, Enter and shutdown. One other disconnected merged-main VM repeated the same task concurrently for the paired rows. No other lab jobs ran during these measured pairs. “Idle” means no competing lab job. No guarantee about other host tenants. All elapsed times include input.

| Boot | UEFI start / PID 1 / locked / unlocked / X log / guard children / Home (s) | Model (ms) | First (ms) | Nine warm replies (ms) | Median / worst (ms) |
|---|---|---:|---:|---|---|
| main idle | 0.85 / 3.95 / 4.54 / 8.14 / 8.33 / 23.26 / 27.60 | 8.596 | 130 | 51, 41, 50, 52, 35, 55, 47, 43, 45 | 47 / 55 |
| candidate idle | 0.80 / 3.94 / 4.45 / 8.04 / 8.33 / 23.19 / 27.37 | 7.453 | 155 | 43, 28, 40, 35, 31, 42, 41, 38, 29 | 38 / 43 |
| main paired | 0.85 / 4.10 / 4.77 / 8.50 / 8.72 / 23.63 / 28.32 | 7.377 | 248 | 36, 29, 33, 35, 42, 35, 35, 43, 28 | 35 / 43 |
| candidate paired | 0.88 / 4.11 / 4.76 / 8.40 / 8.62 / 23.53 / 28.41 | 8.096 | 215 | 38, 25, 39, 43, 36, 36, 51, 36, 48 | 38 / 51 |
| main idle again | 0.85 / 3.93 / 4.38 / 8.10 / 8.30 / 23.23 / 27.18 | 5.69 | 182 | 50, 30, 32, 49, 39, 32, 45, 28, 36 | 36 / 50 |
| candidate idle again | 0.85 / 3.94 / 4.54 / 8.17 / 8.38 / 23.29 / 26.98 | 6.655 | 194 | 39, 32, 33, 37, 32, 34, 51, 40, 33 | 34 / 51 |

| Boot | Busy CPU % | Peak / last used KiB (samples) | Peak broker KiB |
|---|---:|---:|---:|
| main idle | 18.2 | 330320 / 286328 (45) | 2412 |
| candidate idle | 20.1 | 327284 / 286472 (39) | 2460 |
| main paired | 20.8 | 339028 / 295612 (39) | 2464 |
| candidate paired | 21.6 | 331740 / 292952 (39) | 2416 |
| main idle again | 19.5 | 324624 / 284304 (39) | 2416 |
| candidate idle again | 18.9 | 332908 / 283460 (39) | 2460 |

The UEFI entry marks the firmware starting the boot device. Kernel and initramfs time are combined up to the disk marker. Input started about 0.6 s after lock and took 1.28–1.29 s. Unlock includes key derivation and mount. X log to child launch was 14.86–14.93 s on both. Launch to painted Home includes JVM startup and first render. The guest measures from dispatch through paint and toolkit sync. Host Enter through reply and F12 through guard ready include input delivery and polling. Across these matched runs the upper bounds were 0.33 and 0.202 s respectively. They are not physical display measurements. The first idle baseline included extra operator time at shutdown.

Busy CPU uses the first and last guest CPU counters, excluding idle and I/O wait. Samples use total minus available memory at roughly one-second intervals. Short peaks can be missed. Free root was 369644 / 369636 KiB on main / candidate. Free profile was 265740 KiB initially and 265664 subsequently. All six met the 200 MiB free, 1 GiB active, 2 GiB peak, 64 MiB planner, 2 MiB model, 60 s Home, 2 s model, 5 s first and 2 s median warm goals. These samples do not explain the historical 81.91 / 69.04 s boots and 2124.5 ms warm median. Keep the budgets and profile X initialization before considering any trust or supervisor change. No performance tuning.

During setup one competing launch hit the previous process’s write lock. A stale monitor path then delayed a separate unlock on a repeat (48.84 s to Home). A mixed-load main run with an overlapping backup took 31.28 s, first 310 ms and nine warm replies with 49 ms median. I waited for shutdown and selected only new monitor paths for the matched runs. A premature copy launch and attaching a still-busy comparison medium also failed in prototype automation. Neither supplied a guest result.

## Installed identities and controls

The two journey installers exited after 18.81 s under load. Enrollment completed at 23.05 and 22.73 s. Each ordinary Home boot used fresh QEMU with disk and firmware only. The stopped benchmark disk passed `linux/vm/inspect`, including the LUKS2 header, all 132 manifest entries, three standard windows, model identity and sampled exclusions for test controls, development adapters and private state. The OS manifest covers the application. Boot and privileged system files require separate checks.

| Installed item | SHA-256 |
|---|---|
| `/intent-os/intent` | `46c4d0c0aa838fb35f73922962ccd35f5b632dc99d899dcc3ecc4718793947e6` |
| `/intent-os/classes/os/intent/Desktop.class` | `01a68cc3c1d9014a3f7fe46d5187dc4e7a5370ceae56c356817db682f0c6a120` |
| `/etc/intent.sha256` | `c999cdc1829fecec17ffd18c33d31f40df693876c52596570265ce922705b94f` |
| `/archive` | `362c23c8d36f9d1012c3e17d1496b3c2bf435898e2b6a3dd9977325ed29eea9e` |
| `/profile` | `34c00aea318f5967b8e1e46ddd1f8365877d34767a1c203df537056d50b1631c` |
| `/usr/bin/confine` | `241fd50ab821b20c6dc76dd2fbf4b4a02f73fbc4b377375ecdd3b4fb98d2ab6f` |
| `/usr/bin/guard` | `ce30fead1311a3acc928480f2d48e01ca11fb97e15c83491468d86d811420e02` |
| `/vault` | `9cc162188f112c6ff301b8afbe77120028773b3696ba3d0c65b88be47d3a8673` |
| `/intent-os/home` | `ec2b6f647f9fd09c2bb54ef7f669397890f8db8c746be53cc9feb8670db7b451` |
| `/session` | `e32e5a6c99b359b586037c9a1029cac6e96c6455e931bc2df0c7decadafdd641` |
| `/start-home` | `bb117adaf8ca98afe2daf8c2ac1df922b0dc8bb835fb51505d6b3fa12f17289a` |
| 11917-byte model | `415d66726ad93b9b06c12500a7c2c3ea4a1f929dd347386058095e722083e9dc` |

**Substitution check.** A one-byte change at offset 65536 with the original checksum failed before target creation. In an isolated copy with a byte-identical launcher, I replaced the input file with the regression ISO after the installer reported checking its target at 6.98 s. I verified the path hash while the launcher was still running. At 22.51 s the install verified. Offline inspection found the ordinary manifest and broker above and no `/verify`. The checked, sealed file descriptor limits path replacement at a cost of about 315 MiB extra host memory. The expected hash, nonce generation, firmware, privileged OS, Xorg and hypervisor are still trusted. No protected boot, independent signing or erasure guarantee.

## Native checks

I ran the [CI commands](../.github/workflows/check.yml) locally with disposable state. Rust, model retraining and byte comparison, release broker probes, confinement, source recordings, Rover, Java and Xvfb browser and comparison checks passed. I reran the extended ReviewTest after adding boundary and revision checks. The hosted candidate run covers the committed files. The held-out sets stayed separate from training and from the installed walkthrough.

| Authored broker cases | Supported | Negatives refused |
|---|---:|---:|
| controller/examples/holdout.tsv | 38/40 | 10/10 |
| linux/tests/qualification.tsv | 39/40 | 10/10 |
| linux/tests/sprint4.tsv | 37/40 | 20/20 |

No unauthorized effect observed on those negatives. The broker tests separately covered stale IDs, lost response, duplicate submission, malformed ledgers and simulated sync uncertainty. Native tests cannot establish installed input isolation or physical flush behavior.

## Redacted walkthrough

The [expected results](https://github.com/dock108dev/intent-os/issues/43#issuecomment-8261252858) preceded implementation. I used full IDs locally. Keys, comparison values, private screenshots, logs and test media stay out of Git.

1. On the empty source I entered an invented note, pinned its dashboard, selected the 6:30 PM starting point for friends and resumed Rover. A contains 50000 fictional cents with no receipt, six unseen items and A2 north with three moves. Backup verified at 24.86 s.
2. I requested $12.34, pressed F12, compared the ID and approved once with A then Y. The result at 35.50 s showed 1234 cents deducted, 48766 left. I used Ctrl+L without asking Home for a result. Seal at 37.81 s, lock at 37.90. After reauthentication F12 showed the identical receipt. A new equal request had its own ID. Right click opened review and left click cancelled. The earlier receipt remained. I made a separate comparison export here, verified at 21.82 s.
3. I opened both meetup posts. The next request showed four unseen items, T1, T2, T3 and R1. Right then forward left Rover at B2 east with one move. I saved B. I made A look newer by file modification time. The guest never received either filename or date as a decision input.
4. I authenticated to an unused destination with A’s valid pair and B’s reference. The guest showed 50000 cents, no receipt, the earlier progress, “Different checkpoint. Import blocked.” and “Recency unknown. Later activity may exist.” Enter replaced the preview with a cancellation notice and the guest sealed. With the media detached, the report showed “Unused enrollment. No import.” and only the original ledger. No pin, note, review or board.
5. On that disk I presented B with its own key and reference. The guest showed the matching reference, exact receipt and progress, still with unknown recency. R, release, Y consumed the unused profile. The guest cleared the private facts and prompted me to detach and check. With only the disk and firmware attached I used the destination passphrase. All five report hashes matched the source, including the independently computed ledger and note. The report included `right 011` and `forward 111`.
6. On the first cold boot F12 showed the same full ID, sequence 1 and 48766 cents. The pinned dashboard included my note. Friends had four remaining, and Rover was B2 east with one left. Retry said “Already saved. No extra move used.” Reopening the board confirmed one left. One forward reached C2 east, charging with zero left.
7. A second cold boot retained the pin, four items, C2 and the receipt in both F12 and pointer review. The saved Yankees recap showed 1–1 to 3–1 to 3–2. A live request reported offline and a negated debit was refused. Virtual volume reached 34%. A second B import stopped before preview with “Destination already used or unavailable.” The detached report kept the original ledger, note and pin hashes and added only one move receipt, `forward 211`. The new Yankees window increased the review total to six unseen of eight across two windows.
8. On a separate unused copy I tried the intermediate export with B’s reference. Despite identical sequence, full ID, 48766 cents, note and pin presence, the preview showed six of six and A2 north against four of six and B2 east. The newer-looking file was blocked. After cancellation B succeeded. All five hashes matched again. I repeated both previews without the comparison medium on another copy. Both warned of the missing reference. The progress was still distinguishable. Enter preserved the original encrypted profile. U then Y for B restored all five hashes.
9. On a stopped copy of the source, the recovery medium allowed a replacement passphrase. The old phrase failed. The replacement opened the report, with the same receipt and all five B hashes. The original disk remained separate.

### Recovery timings

These elapsed seconds come from the ordinary installed journey with other disconnected jobs active. Times start at each launch. The preview marker follows the console write. The guest holds the outcome for four seconds. Decision intervals include automated reading and key input. These intervals do not measure human reading speed.

| Selection | Locked / unlocked | Validation start / preview | Validation duration | Preview to decision | Result / sealed / off |
|---|---|---|---:|---:|---|
| A against B | 14.35 / 20.50 | 20.60 / 46.62 | 26.02 | 0.78 | Cancel at 47.40 / 51.90 / 52.19 |
| B against B | 12.82 / 19.27 | 19.40 / 41.80 | 22.40 | 1.52 | Verified at 55.89 / 60.11 / 60.25 |

Entry took 1.29–1.30 s on the concurrent A and source report runs, 1.44 s on B. Cancel to seal took 4.50 s. Confirmation to verified took 12.57 s. Sampled peaks were 378820 and 365684 KiB. B export verified at 28.40 s. Replacement recovery completed at 31.29 s. The old unlock failed at 19.61 s on the next launch and the new report verified at 39.45 s.

| Restored boot | Lock / entry duration / unlock / X / children / Home (s) | Model / first (ms) | Warm (ms) | Median / worst |
|---|---|---|---|---|
| B | 9.85 / 1.30 / 14.83 / 15.41 / 30.30 / 40.21 | 20.731 / 910 | 193, 78, 216 | 193 / 216 |
| After docking | 5.77 / 1.28 / 9.56 / 9.81 / 24.70 / 29.23 | 10.491 / 502 | 340, 387, 158, 61, 130, 175 | 166.5 / 387 |

Guest busy CPU was 31.5% and 26.4%. Peak / last memory was 346784 / 294156 KiB (47 samples) and 329644 / 278796 (49). Peak broker was 2420 and 2460 KiB. Root had 369636 KiB free, profile 265712 and 265648. Both were within budget. These different prompts and changing contention are separate from the matched comparison.

### Refusals and compatibility

- On fresh main I exported the initial ledger as “newest” and a later A2 east, two left as “oldest”. Both held 50000 with no receipt. I reversed file dates. The prototype distinguished both using the progress summary. On the frozen candidate the latter Sprint 5 format pair showed “No reference” and an explicit warning. U then Y restored it. A lost reference leaves only the visible facts and outside records. R then Y without a reference cancelled on a separate A test.
- An altered encrypted archive byte and a swapped key gave the same invalid-pair refusal. A nonzero byte in reference padding gave an invalid-reference refusal. A valid different reference led to a blocked preview. Changing a copy of B at byte 65536 after R gave “Selection changed or unreadable” after Y. No import. The guest cannot distinguish deliberate damage from a reading error.
- Queued R and Y during validation did not import. I exited with Escape. I also held R across preview and tried Y, tried Y alone, and used Ctrl+L on the confirmation screen. All ended cancelled. Waiting after R cancelled 120.24 s after preview. The encrypted destination from offset 702 MiB through disk end matched its pre-test SHA-256 on these refusal and cancellation copies. Even a successful preview grants no later session authority.
- On fresh synthetic copies I separately changed key padding and reference padding after R. Each change was detected before import. Quitting QEMU while armed left the encrypted profile unchanged and the launcher could not confirm completion. On a different fault copy, I changed one byte at 980 MiB in the encrypted destination after R. The guest refused the changed selection after Y and the encrypted region matched its pre-Y value including that injected byte.
- In a late-confirmation test I pressed Y 117.14 s after preview. Revalidation crossed the limit. At 169.32 s the guest displayed “Confirmation expired during verification. No import.” The writable remount can update filesystem metadata. The encrypted partition hash did change in this case. A detached report still showed unused enrollment, only 50000 and no imported files. A fresh B selection on that disk verified at 29.86 s. The next detached report matched all five B hashes.
- On an ordinary withdrawal test I held F12 for 1.3 s. Trying to approve over 122 s later showed expiry at 160.90 s with no receipt and 50000 cents. Idle lock at 460.90 s sealed by 462.90 and returned to the locked prompt at 463.13. I stopped this VM there, so the launcher correctly lacked a clean shutdown result.

### Independent comparisons

For the independent receipt check I derived a console glyph map from the SHA-256 of the known five-byte initial balance and the invented note plus newline. I read all 32 proposed ID characters and compared them with the later console rows. I serialized compact V1 JSON in field order (version 1, sequence 1, observed ID, before 50000, debit 1234 and balance 48766). Its expected SHA-256 and the note digest are independent of the restored state. For the other files I compared against the source report and checked their meaning from Home. I also matched both displayed same-ledger references to their respective full export hashes.

## Isolation and interruption checks

These results are separate from the main ordinary journey.

- **Regression** · `linux/vm/image --regression`, `linux/vm/check proof` and inspection passed. ISO `0c9fbf9544f7b79c899662866e957c849e53d4463f224bf9d30c1ed0c435a4a2` used the same embedded source, guard and Desktop.class. The 165-entry application manifest (`62dc398ed9e4f4d8e9cffc95e07e13fc5d32ae830edfa97ee85002ad7a955247`), test broker (`5db6a11a083830410202880e449f1fcd38141a0a36189d3b5175582ff53a1684`), automated driver, probes and XTEST setting differ. Both disconnected boots succeeded. Alternate windows, updates, backdating, stale and denied results, Stop, frozen acknowledgment, retry and both Rover input orders passed. The second boot saw byte-identical saved activity. Zero usable space refused updates and the test debit, then retry worked. Logical deletion kept the fictional balance. A marker control matched with no literal hit on the stopped disk or serial logs.
- **Privilege and IPC** · UID 1000 could connect to X and failed sampled raw input, uinput, VT3, raw partition and ledger checks. A second UID failed private profile and X authorization. XTEST and forged Home decisions did not produce an approval. With Home paused, virtual keyboard review committed one authorized regression withdrawal. Home replay was refused. The regression balance was 40000 cents. The validator accepted legacy 47123, omitted the synthetic note text from the summary, ignored an unrelated link and refused an allowlisted symlink, hard link, FIFO, oversize note and malformed review, Rover or ledger. The outside control stayed intact. These checks use the privileged validator in the guest on a controlled tree. Arbitrary damaged filesystem images remain untested.
- **Network** · I ran `linux/tests/network.py` on the three matched candidate boots and separately on main. Each set contained nine Java and three AWT EPERM socket exits of unknown family, 15 successful Java/AWT Unix socket creations, three connects and 12 missing endpoints. Xorg used Unix and netlink. Xorg retained UID 1003 and CAP_SYS_TTY_CONFIG. Home and broker showed no effective capabilities, no-new-privileges and seccomp. The two regression traces had 27 denied probe calls plus 30 Java/AWT denials. Audit observed 24 + 20, a shortfall of 13. No successful IP socket creation observed. The scope excludes startup before tracing, late teardown, same-user delegation, inherited descriptors and full system attribution. A same-user X client may observe or imitate Home.
- **Family attribution on a test copy only** · I changed the stopped regression copy’s startup to run the supervisor under `strace -f -qq -e trace=socket` without a BPF filter in a normal boot session. I exercised a live score refusal and cancelled a withdrawal. Of nine calls, five Unix sockets opened. The Java thread had two IPv4 and one IPv6 stream denials. AWT had one IPv4 datagram denial. All four returned EPERM and matched tracefs exits by thread. This cannot recover the unknown families in the ordinary data or explain the audit gap. Home at 56.14 s, replies 597 and 1184 ms under instrumentation and load.
- **Stopped disks and privacy** · I compared inspection output for the ordinary source, destination after use and recovery copy. All three matched, including the identities above and the positive-control scan. I checked the literal synthetic note across 37 virtual media files including archives, references, recovery and detached keys. I also checked serial logs for that note, the complete proposal ID and three full reference values. No hits in the scanned data. The marker file, authenticated note digest and matching reference and key records provided positive controls. The approved ID remained visible on private VT screens, and the note was readable in unlocked Home. A lock or clear cannot revoke a prior capture. The host can read all VM inputs and capture the display. The regression clipboard test kept the baseline clipboard after an attempted copy and deletion retained the balance. No claim about X primary selection, all clipboard routes, crash remnants, privileged memory, complete deletion or screenshots.
- **Replay** · I verified an exact copy of A with its own matching reference after setting the test launcher's emulated RTC to April 2020 and naming the archive “latest”. The guest still warned about recency. The detached report returned the earlier 50000 and no receipt. A full replay works. The new receipt is absent on this copy. An old key remains useful with its own backup. Changing the current passphrase cannot revoke older disks.

### Fault copies

For each injection I used a new copy from a stopped synthetic disk or a new install. I changed only the copy’s OS partition with debugfs before launch. I did not mount the encrypted profile on the host. For a cut I placed a marker and pause at the stated boundary and quit QEMU from the monitor on seeing that marker. I relaunched and authenticated for a report. The times below identify the last reached marker from launch. They do not measure persistence to real hardware. These are individual interleavings. A missing enrollment marker blocked the same unlock path used by Home.

| Boundary on a separate copy | Seconds | Next observation |
|---|---:|---|
| Enrollment after sync before touching enrollment | 24.15 | Recovery required |
| Backup after closing the archive before recording its digest | 17.44 | Interrupted pair refused. Source still unused, 50000 |
| Restore after confirming, just before removing enrollment | 40.88 | Unused, only original 50000 ledger |
| Enrollment removed and directory synced, before removing unused | 42.26 | Recovery required |
| First 88 review bytes written and synced during import | 60.50 | Recovery required |
| Added zero files until no space remained before transfer | 36.15 | Copy failed with ENOSPC. Recovery required immediately and after restart |
| Forced sync failure after transfer before remount | 58.04 | Recovery required |
| After creating enrollment, before syncing that file and directory | 49.18 | Recovery required |
| After syncing enrollment, before success feedback | 53.30 | Unconfirmed launcher result. Full B on next report, all five hashes and receipt |

I replaced the filesystem sync call on one copy with a failing `sync /proc/uptime` (EINVAL) and an explicit failure fallback. This tested error handling. It did not produce delayed physical device errors. I took SHA-256 controls after the source report. The stopped source disk and all three original encrypted exports still matched at handoff. An interrupted export should be discarded. For uncertain import, use the detached report before doing anything else. Reinstall into a fresh destination if blocked.

### Review and move persistence

I replaced only SavedFile.class on isolated installed copies. I triggered a forward to C2 or opened the three trip items from B. I paused after synchronous staging before atomic rename, or immediately after rename before forcing the directory. I used the same cut and report method. No test switch ships in the candidate.

| Cut | Rover (s) | Review (s) | Report after power loss |
|---|---:|---:|---|
| Staged | 45.77 | 38.50 | Both retained B, all five hashes matched |
| Renamed before directory force | 44.13 | 43.57 | Both retained B, all five hashes matched |

On further copies of the staged cases I restored the ordinary class and left the encrypted partitions alone. Retry still spent nothing at B2. Forward once docked at C2. Opening the trip group on the review copy left just R1. These operations could replace the interrupted stage. The separate regression Stop test covered cancellation before acknowledgment.

I also threw an IOException immediately after rename instead of forcing the directory. Rover at 34.08 s and review at 34.62 s both reported “Action unavailable” and asked me to verify. A fresh board read showed C2. The next review request hit the same injected write failure at 38.56 s. After normal shutdown the authenticated reports showed the complete new state in each case. Only the affected file changed. The review hash matched the successful retry copy with one unseen item. Both game reports added exactly one `forward 211`. Their hashes differ as expected for separate actions with fresh UUIDs. Read back before repeating a failed action.

## Mike’s review and next sprint

I recommend retaining the separate reference and explicit no-reference path for synthetic VM use. Review the missing-reference wording, the generic “open Home” text on the initial locked prompt even for offline operations and the cost of a fresh installation after an interrupted import. The private console is keyboard-only. The report closes after 15 seconds and can be reopened. No second operator has established how easily someone can recognize the right backup, read the entire receipt or distinguish the trusted display under pressure.

1. Have a second operator reproduce the two identical-ledger selections from the pinned source with their own invented data. Test confusing Home content, focus loss and keyboard accessibility. Recruit new speakers for separate language checks.
2. Extend fault sampling around journal replay, delayed writes, key replacement and abrupt loss of the console. Keep the same complete-or-blocked criterion. Check all failed transfer boundaries before considering resumable imports.
3. Keep [#17](https://github.com/dock108dev/intent-os/issues/17) open. Investigate the 13-event gap, same-user X access, indirect delegation and the trusted boot chain. Detecting complete replay would require an independent source of history. Defer any new authority or key model to Mike.
4. Retain the current budgets. Reproduce heavier host contention and isolate X startup before tuning. Keep #19 separate.

The ISO, media, VM disks, comparison references, credentials and captures stay private outside Git. The ordinary ISO and its checksum are in the ignored `.cloud/linux/` directory. Do not reuse a test disk. Preserve older verified exports when recovering and continue only one reconciled history. No deployment, distribution, production signing or hardware use.

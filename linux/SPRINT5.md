# Sprint 5 · Check a fictional withdrawal outside Home

[Tracker #32](https://github.com/dock108dev/intent-os/issues/32) · [Draft #37](https://github.com/dock108dev/intent-os/pull/37) · [Security #17](https://github.com/dock108dev/intent-os/issues/17) · [Installation, controls and recovery](VM.md)

Private lab candidate for disposable disconnected x86-64 UEFI VMs. Use only invented data. Mike owns review, acceptance, closure and merge. No hardware, real accounts, distribution, signing or deployment.

## Build and comparison

The ordinary image embeds **58c326d90a877f6e012f71239074bf08b6c7fc58**. Follow [the build guide](VM.md#build-a-candidate-from-source) at that revision. A later checkout changes the embedded identity. I built twice from the same prepared inputs on one host, checked the pinned inputs and compared all bytes. Independent cross-host reproduction is open.

| Input or output | SHA-256 |
|---|---|
| Ordinary ISO, 329746432 bytes | `f737340539579d50a534ab55a8b082717d2c57165a788b903886cac321e80a46` |
| VM Rust executable | `46c4d0c0aa838fb35f73922962ccd35f5b632dc99d899dcc3ecc4718793947e6` |
| Desktop.class | `01a68cc3c1d9014a3f7fe46d5187dc4e7a5370ceae56c356817db682f0c6a120` |
| Word model | `415d66726ad93b9b06c12500a7c2c3ea4a1f929dd347386058095e722083e9dc` |

I operated QEMU through its local monitor, supplying keyboard and pointer input and reading the virtual display and serial timings. All laptop functions ran inside the guest. I ran the separate native component tests. No independent speaker or second operator was available. CI covers the host checks.

[Sprint 4](SPRINT4.md) measured 0586ed3. My new build at merged main 282125c reproduced its installed broker and Home class hashes. The ISO differed as expected with the embedded revision. In a fresh installed baseline Home could approve $12.34. The authenticated report showed 48766 and a digest. The native lost-reply test left the five bytes 47655 after $23.45. Neither identifies the action.

## Boundary and failure contract

The user invokes F12 or right click. The existing guard watches kernel input, grabs all enumerated event devices, switches from X on VT1 to a cleared VT3 and verifies foreground ownership. It ignores repeats, waits for release and checks event timestamps after each transition. Only a second deliberate step can approve. Enter cancels. Loss of input, VT ownership, broker channel or supervised processes ends the session. A stalled broker has a bounded response window. The original 300-second inactivity clock continues through review.

A second X window shares focus, screen and same-user clients. Separate trusted graphics would still require isolated input, display ownership and independent authorization plus a second rendering stack. Only the console was prototyped. It uses no extra daemon, login or listener. Xorg retains CAP_SYS_TTY_CONFIG and owns input and display nodes. Treat it as trusted. Home can imitate a screen, change its own saved files and cause denial of service. Enter review yourself. The host and privileged guest can observe or change everything.

Each unlock creates one broker, fresh pipes and an inherited Unix packet pair. Only guard and Rust keep the pair. Home can submit a plan, abandon it or look up a receipt. Legacy positive decisions on its pipe fail. Rust validates the whole plan and literals. One random public ID identifies one pending Bank ABC withdrawal against the broker's current record. Replacement, cancellation, lock, session loss and 120 seconds of boot time invalidate consent. A decision consumes the exact displayed ID. A late replacement cannot substitute another amount.

The record is capped at 512 bytes. A canonical Sprint 4 integer from 0 through 50000 carries no receipt. V1 means one committed fictional Bank ABC withdrawal with sequence, public ID, prior cents, debit and remaining cents. Only the latest receipt survives. Under a directory lock Rust compares the entire prior record, syncs a new file, checks expiry, publishes by rename, syncs the directory and reads back. A decision already published may survive a racing lock. After uncertain sync or reply loss, reauthenticate and match the receipt before requesting anything else. A transactional database would also need recovery, sync and checkpoint policy. One bounded record avoids another runtime and journal for one operation.

Offline validation runs without a concurrent user session. It checks paths, single-link regular files and bounded sizes. Private temporary copies go to the existing application and broker readers under their respective unprivileged identities. The fixed export includes only notes, pin, reviews, Rover and ledger. Restore requires an unused destination and a matching encrypted archive and separate key. The enrollment marker is removed and synced before import. A partial destination may require fresh installation. Logical deletion preserves the ledger and last receipt. Old ciphertext, copies, backups and diagnostic captures may remain.

## Trust and rollback

The host-side checksum accepted the ordinary ISO and refused a copy with one byte changed at offset 65536. The host also controls the expected hash. OVMF, GRUB, the kernel, initramfs, OS partition, session, guard and broker lack an authenticated chain to an independent root. Installed manifest checks detect differences against the supplied manifest. They cannot defeat substitution of both. LUKS protects offline confidentiality with detached keys, without general data integrity or freshness. Valid older images, headers, archives and VM snapshots can undo decisions, restore prior passphrases or fork history. Never resume two copies. Check the checkpoint date and last ID against independent records first.

Before any expansion, require independently pinned verification keys, signed versioned metadata, payload and migration checks before writing an inactive slot, authenticated boot, protected rollback counters, bounded trial boot and recovery that preserves current receipts. Key rotation, revocation, stale clocks and interrupted updates remain design work. Keep #17 open and #19 separate.

## Installed walkthrough

I used the [ordinary steps](VM.md#verify-a-withdrawal-outside-home) with fresh virtual disks, UEFI variables, two TCG vCPUs, 4096 MiB RAM, no swap, 1 GiB storage and no NIC. The installer exited after 89.12 s and enrollment after 123.77 s including input. Neither installer nor key disk was present on either Home boot. Times below are elapsed host seconds from launch, including emulation. This is a redacted transcript. The public request IDs are shortened here only.

| Ordinary action | Observed at the console |
|---|---|
| Save an invented note and pin its dashboard. Enter with F12. | Bank ABC showed fictional funds, 50000 cents, no receipt and no pending request. |
| Ask “please withdraw 12.34 dollars”. Press F12. | Pending 1234 cents, $500.00 → $487.66. Enter cancelled. The result still showed 50000. |
| Ask again. Press Ctrl+L during review. Try a wrong passphrase, then the right one. | Locked, rejected, reopened. F12 showed 50000 with no request. The pin opened the original text. |
| Propose again. Press F12, A and Y separately. Lock from the result without returning to Home. | Review switched to the result at 306.59 s, X disconnected at 307.03 and the profile sealed at 308.86. No Home result was requested or shown. After authentication F12 showed commit 1, ID 6d991c…21c8, 1234 cents and 48766 remaining. |
| Propose another $12.34. Right click, then left click. | The old receipt remained above a distinct pending ID 28db… and $487.66 → $475.32. Cancellation left the original receipt and 48766. |
| Change virtual volume, ask for Yankees highlights and friends' posts. | Mixer read 34% again in System. Saved scores went 1–1 → 3–1 → 3–2. Six items since 6:30 PM became four after reading M1 and M2. |
| Resume Rover, turn right, hide the board, move forward in chat and show the board. | B2 east, one move left. “do not withdraw 9 dollars” was refused. “fetch the latest baseball score” explained the offline limit. |
| Shut down and start a new disk boot. | F12 showed the same receipt. The pin and B2 survived. My scripted “retry last move” attempt returned a clarification. I did not capture the submitted characters. Showing the board and clicking Retry reported “Already saved. No extra move used.” |

The ID glyphs matched exactly across the requested action, receipt after lock, same-amount review, cancellation and cold boot. I compared the full 32-character rows because OCR confused several characters. Home uses an explicit lookup. The interrupted ordinary journey tests missing feedback. I separately discarded a real response at the native packet boundary and retried the old decision. Only the latter is an injected lost reply.

## Package and verification methods

I used Debian 13 tools, QEMU 10 TCG, the pinned upstream inputs, Rust 1.88, JDK 21, Temurin runtime 21.0.13.1+2, JSON-java, Python 3.12, Playwright 1.62 and Chromium. The Sprint 4 merge rebuild produced ISO SHA-256 `fbefefd03ac3484b2878609acf082c211d5a3033fe9133ee9638db2f449b1228`. It reached Home in 58.72 s here. Sprint 4's 29.99 and 28.91 s on the original lab host are historical.

Stopped-disk inspection verified the 132 installed application manifest entries, three standard recordings, the 11917-byte model and LUKS2 header. The installer, OS and privilege boundary require separate trust. The checks exclude known demo launchers, regression probes, alternate recordings, browser, Python, fixture and development reader markers. They are not a general secret or supply chain audit.

| Additional installed identity | SHA-256 |
|---|---|
| /etc/intent.sha256 | `aca1297bbd1e5b16684d013e4ba5175f179f88c773b10375a0177125e2ec8601` |
| guard | `25c9d207068b52a088db567ee954cbb079a20e4feb76b7c3fc53cc4701e72bf6` |
| confine | `241fd50ab821b20c6dc76dd2fbf4b4a02f73fbc4b377375ecdd3b4fb98d2ab6f` |
| session | `558789ea5d265bfacf4548623ff808152b07e7316716ff44658554949ddad162` |
| vault | `5374fbca7a4d1742f66f9d4767218d01691f6786a6253bfcb8de7dbc2c6732c0` |

### Native components and language

I ran the [CI checks](../.github/workflows/check.yml) locally, including Rust with and without VM features, matching retrained weights, the native Home comparison under Xvfb and the Rover restart check. The broker tests cover stale concurrent writers, missing and malformed ledgers, cancellation, failed writes, simulated failed directory sync and expiry. Directory sync uncertainty blocks subsequent confirmation until reopening. [VM broker probes](tests/vm-broker.py) exercised the release executable on the host, including a partial Home line, forged approval, replacement while displayed, malformed control, lost reply, restart, replay, two independently approved 2345-cent requests (47655 then 45310), damaged model, bounded reads and hostile recorded text. These checks use test peers. They do not simulate physical write-cache loss.

| Existing authored set | Typed supported | Abstentions | Negatives refused |
|---|---:|---|---:|
| controller/examples/holdout.tsv | 38/40 | notes, resume | 10/10 |
| linux/tests/qualification.tsv | 39/40 | left | 10/10 |
| linux/tests/sprint4.tsv | 37/40 | status, resume, hide | 20/20 |

Each exceeded 90% with no observed unauthorized negative effect. These are reused broker cases, separate from the console observations. The word model and examples stayed fixed. An earlier console request with “could you” abstained. Free phrasing is limited.

## Measured source boots

The timing source below is the launcher's host stopwatch. I intentionally retain runs that overlapped other TCG jobs on a four-CPU quota. The virtual mixer reset to 33% on the second boot. The 34% readback was within the first session.

| Measure | Boot 862c73b0 | Boot 9ee0ccd9 |
|---|---:|---:|
| Locked prompt / unlocked / Home ready, seconds | 34.18 / 42.39 / 81.91 | 26.24 / 35.16 / 69.04 |
| Model initialization at first unlock, ms | 21.773 | 81.355 |
| First Home response, ms | 804 | 1179 |
| Subsequent median / max, ms (count) | 522 / 2512 (16) | 2124.5 / 2315 (2) |
| Peak broker RSS, KiB | 2468 | 2416 |
| Sampled used memory peak / last, KiB | 375132 / 290160 | 319572 / 269800 |
| Samples / approximate busy CPU | 361 / 34.7% | 82 / 43.1% |
| Free root / profile at final unlock, KiB | 369644 / 265656 | 369644 / 265648 |

**Misses for Mike's review.** Even excluding roughly 2.7 seconds of scripted wait and typing, both missed 60 seconds to Home. Boot two also exceeded the two-second warm median with a very small sample. Retain both targets. Repeat in isolation and profile the gap between unlock, X startup and JVM readiness before changing either budget. Memory uses total minus available sampled about once a second in guest time. Peaks can be missed. CPU uses deltas from the first and last aggregate CPU lines, excluding idle and I/O wait. It includes waiting for the operator. These observations do not predict an Intel MacBook's performance.

F12 to the guard ready marker took at most 0.364 s on boot one, including controller polling and virtual key duration. Pointer entry took at most 0.567 s. Measured Enter cancel and return each took at most 0.111 s. The complete pending display through A, screen capture, OCR, Y and result took 3.62 s. On regression media, Y was scheduled 4 s after the keyboard signal and the completed screen was ready 4.11 s after that signal. These are combined UI bounds, not isolated sync latency. Receipt lookup took at most 0.36 s after reauthentication and 0.844 s on boot two. During the pending lock, X disconnected at 127.03 s, seal completed at 128.94 and the prompt appeared at 129.29. An earlier build sometimes treated a short chord as cancellation alone. I changed modifier handling and repeated the short 45 ms chord successfully.

## Instrumented qualification and security

The separate 58c326d [regression procedure](VM.md#separate-regression-build) used ISO SHA-256 `c2dffa22e96fcf67733bbee56ea32bfa20d1146ef605d61f64806812e4898a5c`. Its Home class and guard matched ordinary. The executable, driver, alternate windows, XTEST and 165-entry manifest differ. I verified both boots, including the following checks.

- A controlled X client could access the same user's display. An unrelated UID failed X authorization and private profile access. Home failed sampled permission checks for event0, uinput, the raw partition, tty3 and ledger. Home and Rust used UIDs 1000 and 1002 with no effective capabilities, no-new-privileges and seccomp filtering. Xorg remained UID 1003 with effective mask 04000000 as in Sprint 4. Hotplug and arbitrary display-server failure remain outside this fixed seat.
- Home sent a forged positive decision, synthesized F12/A/Y through XTEST and stopped its JVM for 12 s. The guard saw one keyboard entry following the host signal. After one authorized $100 withdrawal the resumed Home replay failed. Offline balance was 40000 through the second boot. XTEST is disabled on ordinary media.
- The [walkthrough](tests/Walkthrough.java) exercised saved Yankees and social windows, A/B/C, duplicate B and backdated D, partial and stale data, corrections, access revocation, Stop, retry, both Rover input orders, invalid turns and a stale command race. Deliberate JVM halt with incomplete staging preserved all four original files byte for byte after unlocking. At zero usable bytes a review update and debit failed without consuming progress or funds. Space recovery allowed retry. Clipboard copy and cancellation preserved activity. Logical deletion removed activity and kept the balance. Diagnostic captures, unallocated plaintext inside an open mapping, clipboard history, X selection and privileged access still matter.
- The [driver](tests/driver) passed a legacy 47123-cent profile and rejected a note symlink, hard link, FIFO, oversized file and malformed review, game and ledger inputs while checking an outside control. This covers the fixed allowlist. It does not prove safety against an attacker who controls the filesystem implementation or both archive and key.
- On an earlier c3c5349 copy I injected SIGKILL during console review. Guard death at 114.47 s led to seal at 117.52 and lock at 117.95. After authentication no pending decision remained. Xorg death at 216.21 led to seal at 218.15 and lock at 218.62. The final modifier fix postdates those two injections. Exact simultaneous supervisor failure at each write boundary and every lock race remain unverified.

### Attribution and host trust

I ran `python3 linux/tests/network.py .cloud/linux/vm-trial/boot-*/serial.log` with the actual source name. Across both boots Java and AWT had 12 and 4 denied socket exits respectively, 20 successful Unix socket creations, four successful connects and 16 missing endpoints. Xorg and udev created Unix and netlink sockets, xinit used Unix. The authenticated report and backup each added three Java denials. Tracefs often sees only an exit after seccomp. No successful IP creation was observed.

In a separate stopped copy I added the packaged strace and unwind libraries and wrapped guard with `strace -f -qq -e trace=socket`. For launch, a live-score refusal, proposal, cancel and shutdown, I matched thread IDs to tracefs. Java attempted two IPv4 streams and one IPv6 stream. AWT attempted one IPv4 datagram. All four returned EPERM. Five Unix sockets were created. The faster regression trace using seccomp BPF showed only Unix creations. Its two tracefs logs counted 27 controlled probe denials and 30 Java/AWT denials. Audit counted 51 total, six fewer. The test probes exercise IP, packet and netlink denial under both identities, Unix denial under Rust and the absent system bus for Home. Inherited descriptors, unobserved startup and shutdown, indirect local services, selection ownership and all same-user clients need further review.

I changed the launcher ISO path while a regression installer was still running. It passed preflight but installed the ordinary broker and refused demo mode. I discarded that install, repeated both regression boots with fixed media and only then restored the ordinary launcher path and compared both ordinary copies again. Pin the bytes through QEMU exit. An earlier pre-freeze guest also ended without a seal marker for an undetermined reason. Subsequent authentication recovered its pin and balance.

## Recovery and retention

For the ordinary [backup and recovery commands](VM.md#backup-and-independent-restore) I used a separate unused destination, a stopped copy for passphrase loss and a different copy for corruption. The three authenticated report displays had identical content across all 14 rows through the closing notice, compared as pixels. I excluded the blinking cursor. The source report was ready at 52.71 s. Backup verified at 56.78 s, fresh import at 49.89 s and the destination report at 31.45 s. Repeat import failed after authentication. The report below is from **after** that refusal. One altered byte at archive offset 65536 on a copy caused a digest mismatch before import. An unrelated recovery key failed. Replacement with the correct key completed in 48.09 s. The old passphrase failed and the replacement opened the recovered report at 46.08 s.

I prepared the expected first transaction from the public ID and 50000 − 1234 = 48766, serialized it as compact V1 JSON in field order and independently hashed it. I also hashed the exact invented note plus one newline. For the other three files the source digest is the checkpoint. I checked their meaning from the pin, M1/M2 read with T1/T2/T3/R1 remaining since 6:30 PM and right 011 then forward 111 in Rover. The destination displayed the same four remaining IDs, pin and B2 east with one move left. Retry used no extra move. A balance request returned $487.66.

| Source, replacement passphrase and fresh restore | SHA-256 |
|---|---|
| Ledger | `7e010eb4e78e4c56ccceab617e68ed19ac66c5bb776d36f8535df2f3ef54b8db` |
| Note | `c685db40458d1473becfb6822e06b1bf0469642cfd4d73aa952b9c2ef5cb70b3` |
| Pin | `e32e63bbc15a3eb450b659272e9f86a65cba01ef6f15a7524bf62777720ea4ee` |
| Reviews | `cc27830804e07e19fe4247add6146ac3661878be7176cf2f3a1665976ece4fff` |
| Rover | `a14c3b922e6b46f391f51d438f18f8655e1f2526792329fabe38e46b0b3732ee` |

The source disk hash matched after the separate tests. Whole stopped raw media scans, including unallocated ciphertext, found the synthetic note control in the reference and no literal match on source, recovered copy, corrupted-archive destination, original archive, damaged archive or associated serial logs. Negative scans cannot establish erasure. A user with the keys, a mounted profile, host access, saved screen captures or a prior copy can still recover sensitive material. The archive key and digest are trusted together. An old valid pair remains acceptable on a new destination. Record a generation and last ID independently, compare before proceeding and retire superseded copies. I tested repeat refusal, without replaying a distinct older valid generation.

On a separate ordinary copy I held F12 for 1.5 seconds. The proposal remained pending. After over 124 seconds A and Y produced expiry, no receipt and 50000. From the result at 210.15 s I observed idle lock at 510.16, seal at 512.11 and the locked prompt at 512.35. I quit this test at the prompt, so its launcher reported no clean shutdown.

### Two additional restored disk boots

| Measure | d033e076 | 9963aec9 |
|---|---:|---:|
| Locked / unlocked / ready, s | 14.18 / 21.10 / 53.33 | 13.67 / 20.75 / 49.66 |
| Receipt entry upper bound, s | 0.359 | 0.355 |
| Initialization, ms | 45.661 | 24.944 |
| First / warm median / max warm, ms | 649 / 586 / 979 | 806 / 474 / 2189 |
| Peak broker / sampled guest, KiB | 2384 / 331296 | 2404 / 337484 |
| Approximate busy CPU | 38.0% | 39.5% |

The same receipt row matched on both. Each had three warm replies. Startup contention was lower. The second was alone for most of startup and overlapped fault jobs after reaching Home. Both met the boot and warm median targets without subtracting typing. Both shut down cleanly. The stopped destination passed the same manifest, exclusion and whole-disk marker checks as the source. Keep the slower source outcomes in the comparison.

### Additional fault copies

I repeated supervision failures on a 58c326d disk copy with a disposable start script watching for the integer ledger to change size. From pressing Y to detecting the publication marker took at most 0.359 s. The result was ready at 74.47 s. The watcher killed guard at 74.50, followed by seal at 76.73 and lock at 77.17. After authentication F12 showed exactly the original ID, 1234 cents deducted and 48766 left. I compared the two ID rows. A second watcher killed Xorg during that review at 119.15. The profile sealed at 119.84 and locked at 120.01. I quit at the locked prompt without a normal shutdown. This targeted the interval after publication, without claiming a precise failure between rename and sync.

I used a disposable archive script with a stop marker after removing and syncing the enrollment and unused flags, before file transfer. A pre-freeze instrumentation run stalled after the digest read and never reached the marker within 160 s of input. On the final copy the first modified script was truncated to its former file length and failed shell parsing. I verified the truncation on the stopped copy, fit the injection into the same length and checked the shell syntax. Neither failed attempt establishes interruption safety.

The corrected injection reached the marker at 52.56 s. I cut power via QEMU at 52.64 s. On the next report boot the correct destination passphrase led to session failure at 22.07 s and power-off. No report or Home opened. Discard the interrupted destination and start with a new install. This checks the unpublishable interval before transfer. Mid-file and device write-cache failures still need coverage.

## Review and next sprint

Only the qualification report and VM guide changed after 58c326d. Build from that exact commit for the recorded ISO. [CI for the embedded revision](https://github.com/dock108dev/intent-os/actions/runs/52995263272) covers the native suite. See [draft #37](https://github.com/dock108dev/intent-os/pull/37) for final head checks and [#17](https://github.com/dock108dev/intent-os/issues/17) for the security record. My observations use manual supervision and explicit test logs. Live harness callbacks and hook timing evidence were unavailable.

1. **Mike** can assess whether the fixed VM seat and latest-only retention meet the narrow milestone. Keep this private, synthetic and offline. A safe next action after missing feedback is to match F12 against the known request ID and stop on disagreement.
2. **Qualification** should repeat the paired baseline and candidate on an otherwise idle host, with another operator and fresh independently authored language. Record a human recognition test, pointer-only approval, accessibility and spoofed-screen handling. Investigate the two boot misses and warm outlier before any budget change.
3. **Session and security** should investigate reducing Xorg privileges, reliably signalling trusted entry, broader input enumeration and focus failures, same-user delegation and complete network attribution. Test failures at finer points in lock, commit and storage flushes.
4. **Storage** should fault individual review, game and enrollment writes across abrupt power loss. Compare explicitly different valid generations and design external checkpoint freshness, authenticated media through install and safe updates before adding capabilities. A Sprint 4 reader cannot consume V1. Never downgrade a populated profile in place.

No production signing, migration of existing disks, physical installation or hardware result. Leave #19 separate. Mike decides acceptance, closure and merge.

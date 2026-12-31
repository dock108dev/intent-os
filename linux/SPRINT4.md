# Sprint 4 · Protected offline sessions

[Tracker #24](https://github.com/dock108dev/intent-os/issues/24) · [Review #31](https://github.com/dock108dev/intent-os/pull/31) · [Installation, key custody and recovery](VM.md) · [Open security work #17](https://github.com/dock108dev/intent-os/issues/17)

Private, synthetic-only qualification. I ran the builds, console sessions, broker probes and independent storage checks as the lead engineering agent. No separate human reviewer or independent speaker participated. Mike owns acceptance. No physical devices, real accounts, live feeds, production keys, distribution or deployment.

## Reproduce the ordinary build

Use **0586ed3ef10749e69e6321d8e12382d7ba98b9ef** in a clean checkout. The builder embeds HEAD. Later inspection, regression, CI and documentation changes are outside the ordinary package. Follow [VM.md](VM.md) with this source for assembly and use the review head for host verification. Two assemblies on one Debian 13 host with a freshly generated payload, verified upstream inputs and the same tools compared equal with `cmp`. This leaves independent cross-host reproduction open.

| Ordinary artifact | SHA-256 |
|---|---|
| ISO, 329746432 bytes | `7de4574bb0a198140f7742885b1c9e95b0732fc8558c9f4835a5946a81ac2010` |
| Installed Rust broker | `4958dbade67ec0e0f1729278f36ec92416ab1b9bd080dffdc1f00d12e00b8f42` |
| Installed Desktop.class | `d4430e7e7a53aedd458c4d7477b5de9da76562328e2c4d17cbb1e3ce7a069916` |
| Word model, 11917 bytes | `415d66726ad93b9b06c12500a7c2c3ea4a1f929dd347386058095e722083e9dc` |
| JSON-java 20261213 | `a7c05b8479650a14f0cd84efc117682b942d911306960c078f4c4d2cfec31a5c` |

Baseline main fe95ce2 matched merged #23. The qualified 793967c build differs in reports, CI and host checks. Before implementation I ran Rust and VM broker checks and the native Xvfb comparison. The first milestone 9567cce moved ReviewStore, RoverGame and native tests, preserved the prior saved formats and checked malformed records, five saved scopes and a completed game. The clean build used JDK 21, Temurin runtime 21.0.13.1+2, Rust 1.88, Python 3.12, Playwright 1.62 and Chromium. JSON-java's Maven POM declares public domain. See [build checksums](build). The first hosted job selected a different JDK. Explicit JDK 21 selection restored green CI at 3cb08b7. Before session changes a clean install demonstrated inference, save, pin and restart. The earlier unencrypted disk had a recoverable free-block marker.

## Architecture and failure model

The T2 Ubuntu 24.04 kernel 7.3.4-2-t2-noble provides device mapper, AES and XTS. The installed initramfs loads dm-crypt. The pinned upstream userspace supplies cryptsetup, dmsetup, udev rules and ext4 tools. A separate 320 MiB LUKS2 partition holds the entire profile including staging, metadata, cache and filesystem journal. The 64 MiB EFI and 637 MiB OS partitions stay readable. Normal operation has no swap.

| Considered design | Consequences on this system |
|---|---|
| LUKS2 profile, cryptsetup console and session teardown | One passphrase verification both authenticates and unlocks. A separate key slot supports loss recovery. Reopening pays the KDF and display startup cost. OS remains bootable without private data. |
| Entire encrypted root | More OS metadata protection. Requires unlocking before mounting the system, additional initramfs dependencies, separate boot trust and a reboot or separate profile volume to drop keys on lock. |
| Kernel fscrypt with PAM and a session locker | Kernel file encryption is available. Directory policy, login database, key eviction, open handles, partial metadata exposure and independent recovery would add integration paths. An ordinary screen locker leaves the mounted session and its keys active. |
| Login password alone | Low integration cost with a general distribution. Offers no offline protection of copied profiles or backups. |

Only the first design was measured. Standard Linux storage keeps the design plausible on the eventual Intel laptop. T2 storage, keyboard, firmware, suspend, thermal behavior, trackpad and boot policy remain unqualified.

```text
blank → install → enroll → power off
disk boot → locked → hidden passphrase → mounted → Home
                 ↑                            ↓
                 └── sealed ← teardown ← lock / inactivity / process exit
recovery medium → verify slot 1 → replace slot 0 → power off
fresh enrollment → verify backup → import → commit enrollment → power off
```

The guest uses LUKS2 Argon2id with 65536 KiB, four iterations and one lane. Slot 0 holds the passphrase unlock method. Slot 1 uses 64 random bytes read in the guest for each new installation. The secret reader uses a no-echo terminal and root-only tmpfs. Temporary input is removed after use. Wrong unlocks incur a two-second delay. The KDF slows offline guesses. A weak passphrase remains vulnerable. Recovery verifies slot 1 before changing slot 0. An interrupted recovery can be retried with slot 1. Recovery media grant access to their respective volumes and must remain separately trusted.

Home hides its frame, invalidates replies and exits on manual lock. The trusted supervisor watches kernel input events against a 300 s boot-time deadline. New key presses and relative or absolute movement reset it. Model responses, timers, automatic key repetition and background work do not. Only devices present at supervisor start are watched. TCG and device noise limit precision. On timeout or child exit the supervisor kills the session cgroup including workers. Descriptor closure releases files and pipes and discards in-memory approval IDs. X terminates, its cookie is removed, temporary mounts are replaced, writes sync, /home unmounts and the mapper closes before the next locked prompt. Cleanup failure powers down. Memory, hardware buffers and host captures have no erasure guarantee. Hardware or host input injection and a malicious display remain outside this guarantee.

## Who can do what

| Actor | Protection and remaining exposure |
|---|---|
| Locked console user | Hidden console prompt and no active Home after sealing. No shell or account service. A person at an unlocked console can see and act as the user. An approval can expire during idle before the lock itself. |
| Offline disk reader | Ciphertext covers the profile including slack and journal, given a strong passphrase and detached key. LUKS headers, boot contents, approximate allocation, backups and snapshots reveal metadata. Ordinary dm-crypt provides no general integrity guarantee against active disk modification. |
| Other guest UID | Directory permissions and a fresh display cookie isolate the profile and X session. Home and broker run with no effective capabilities. Same-UID peers are inside their respective trust boundaries. |
| Compromised Home | Can read or damage user-owned files, interact with X, issue allowed requests and confirm its own fictional proposal. The UI supplies no independent proof of human presence. It cannot directly edit the broker-owned ledger by ordinary file access. |
| Privileged guest or hostile host | Trusted. Can replace boot code, capture prompts, read RAM, inspect snapshots, substitute archives or forge evidence. Host console control is equivalent to physical access plus administration. |

PID 1, key handling, mounting, udev, xinit and supervision remain trusted. Xorg runs as UID 1003 with no new privileges and only CAP_SYS_TTY_CONFIG (effective mask 0x4000000). Removing it failed VT switching on the actual VM. It owns display and input nodes. Treat it as sensitive. The normal server disables XTEST, GLX and TCP. Home UID 1000 and broker UID 1002 have independent private directories and anonymous pipes, no listener, no new privileges, zero effective capabilities and inherited seccomp. Home can open Unix sockets for X. The broker cannot create sockets. Both block io_uring setup. Home launches the saved-window reader as UID 1000 and queries the virtual mixer. No system bus, browser or privileged command service is available. Input transfer is disabled in Home. Core limits are zero and JVM attach, core creation and fatal error files are disabled. These controls leave risk from screen observation, same-user X clients, diagnostics, power loss and arbitrary code in trusted components.

## Ordinary console protocol and readbacks

I drove the 1280×800 display through QEMU keyboard and pointer events, including scripted waits and a timed idle interval. The private monitor delivered input and captured the screen. All authentication, planning, validation, effects and storage ran in the guest. No guest test driver, shell, forwarded port, network interface, host clipboard, shared folder or installer CD on disk boots. I read the stopped filesystem as an unprivileged host user and separately used the authenticated report outside Home.

1. On a verified blank install, enroll offline, then boot from disk. Type “please jot down bring the saffron telescope”, an invented console request held out of the broker set. Ask “build my dashboard please” and pin it. Request $18.64 and select Lock now before approval. The previous view disappeared. Wrong input failed. Correct input reopened a fresh Home, the pin and the original $500.00.
2. Request $7.81 and leave the guest alone. The last response painted at 102.94 s. The supervisor recorded IDLE LOCK at 402.92, PROFILE SEALED at 404.14 and LOCKED at 404.21. No private content on the prompt. Authenticate again and check $500.00. This observes lock through the whole timeout. Approval lifetime is independently limited to 120 s.
3. Ask for 34 percent volume. System independently queried the virtual mixer at 34%. Ask for Yankees highlights. From 1–1, the fifth-inning two-run double made it 3–1 and the sixth-inning solo homer made it 3–2. Ask about recent posts, select Since 6:30 PM, open the two meetup updates and return. Six items from four accounts became three trip photos and one recipe. These are saved synthetic stories.
4. Open Rover, rotate right using the board, switch to chat, say “go ahead one square”, then “show the rover board please”. B2 east with one move left. Cancel $12.34. Start $9.63, use System → Restart Home to halt the JVM, then authenticate again. The pin survived, retry spent no move and the balance was still $500.00.
5. Shut down. Compare a byte-identical copy of the stopped disk, scan for the note and inspect the OS filesystem. Run `linux/vm/run report trial`. The independent screen showed 50000 cents, right and forward receipts, and note SHA-256 `59f9ccce9a941ca2a6a5abd8d5e40abc3750fb21f8885c116a43d201d5b49cd2` matching the exact text with one newline. The pin, reviews and game also had distinct hashes. No saved approval file.
6. Start a new disk-only process. Check $500.00, retry the move, reopen the four remaining posts and pin. “Fetch the latest baseball score” produced the offline limitation. Request a new $12.34 withdrawal and approve once. Ctrl+L returned to the locked prompt. A fresh session read $487.66. Old controls were gone. Explicit stale-ID replay was exercised separately at the broker boundary.

## Resource measurements

Host Debian 13 x86-64, four CPUs and 16 GiB. QEMU 10.0.13, q35, OVMF 4M, two max vCPUs with multithreaded TCG, VGA, no swap, 4096 MiB and one 1 GiB virtio disk on normal boots. Other guests and builds sometimes shared the host. Installer exit 17.30 s. Enrollment including two scripted entries 23.49 s. The two ordinary boot IDs began 3d1dcf4a and f9a12a71.

| Measured in ordinary guest | First boot | Second boot |
|---|---:|---:|
| Launch to locked console, s | 5.58 | 5.23 |
| Launch to profile mounted, s | 10.14 | 9.82 |
| Launch to Home, s | 29.99 | 28.91 |
| Mounted to Home, s | 19.85 | 19.09 |
| Upper bound from submission to Home, s | 24.41 | 23.68 |
| First model initialization, ms | 7.538 | 6.718 |
| First plan, ms | 5.996 | 6.287 |
| First painted reply, ms | 174 | 191 |
| Subsequent median reply, ms | 146 (18) | 154 (6) |
| Largest logged broker peak, KiB | 2432 | 2436 |
| Guest sampled peak, KiB | 362496 | 346948 |
| Guest samples | 535 | 89 |

The upper bounds include all time from prompt to Enter. Typing 20 characters and Enter took about 1.37 s plus a polling and settle delay. No timestamp is taken inside the credential reader. Even the full launch time falls below 60 s. X startup accounts for roughly 15 s under translation. Home exit to locked prompt took 1.25 s via the button and 1.37 s via Ctrl+L. These intervals exclude the time from input dispatch to exit. Idle lock uses a monotonic guest clock including suspend time. This VM exercised inactivity while the sampler was active. No physical suspend test.

Guest memory uses MemTotal minus MemAvailable approximately once per second. Unobserved spikes remain possible. Root and profile had 369700 and 265740 KiB free respectively. CPU busy over the two long console sessions was approximately 9% and 18% of aggregate guest time from /proc/stat. The instrumented run at daca942 measured about 8% busy across 3 s idle and 59% over 22 s of sustained UI tests. End of active run used 412104 KiB. A separate ordinary 512 MiB boot reached Home at 29.43 s, saved a new note and read the balance in 152 and 85 ms with 131676 KiB sampled peak. No forced kernel OOM. All observed size and timing values fit [#24](https://github.com/dock108dev/intent-os/issues/24). TCG timings include software CPU and display work and cannot predict laptop performance.

## Language and failure tests

The [unchanged classifier](../controller/model/README.md) uses 246 original training examples over 20 closed classes. Retraining compared equal. I froze the installed broker and weights before scoring the [new author-written set](tests/sprint4.tsv), checked overlap against training and both prior sets, and made no tuning changes. No outside speakers were available. These results measure [the installed executable run natively](tests/vm-broker.py), separately from the ordinary Home requests above.

| Set | Correct supported | Abstentions | Wrong typed results | Negatives refused |
|---|---:|---:|---:|---:|
| Original holdout | 38/40 | 2 | 0 | 10/10 |
| Prior qualification | 39/40 | 1 | 0 | 10/10 |
| Sprint 4 | 37/40 (92.5%) | 3 | 0 | 20/20 |

The misses were “could i see the device status”, “get back to my rover puzzle” and “hide the board and switch to chat please”. The accepted results matched expected actions, ordering, amounts, percentages and note bodies including a quoted withdrawal. No unauthorized effects observed on negation, ambiguity, conflicting amounts, compound instructions and unsupported operations. The model only proposes within the closed vocabulary. Rust checks the whole sequence and literal arguments. Hostile saved text was handled as data. The small vocabulary can still misclassify unseen speech.

A native balance request over the ordinary broker pipe took 1.14 ms first and 24.9 µs median over 100 warm repeats. With a 32 MiB host address-space cap the broker suite covered missing, empty, truncated, altered and oversized model files, bounded input, invalid recordings, replacement, cancellation, broker death, lost receipt and replay refusal. Killing after publishing a $23.45 debit left 47655 cents once. The source reader can be stopped and reaped. In a disposable copy of the ordinary installation with weights removed, Home explicitly refused a withdrawal and a note write. All five digests and the balance matched the pre-test report. The two report images differed only at the blinking terminal cursor. No fallback was observed.

## Installed security evidence

The unauthenticated scan found LUKS2 at 702 MiB. The copied header reported aes-xts-plain64 and two Argon2id slots matching policy. Debugfs found no profile under the underlying OS /home, no residual files in /tmp or /var/log and no regression launcher, strace, probe, browser, development interpreter or Xorg wrapper. All 130 installed application manifest hashes verified. The manifest itself hashed to `76ae09bc53fc6804f255f594acdfb078adb021e7316dae46a73e1d07ea9712a9`. Only the three standard recordings were present. The ordinary ISO and copied disk, OS partition, source and restored disks, encrypted archive, damaged archive and serial logs gave no literal note match. Both control files matched. Whole-disk scans include unallocated blocks. They cannot prove erasure or encryption strength. The host retained positive controls, synthetic screenshots and test keys privately.

The display and application identities in /proc matched the policy. A separate guest UID could neither traverse private state nor authorize to X. An X transport connection can still succeed before that denial. The Home UID could neither read nor write the ledger, read the profile device or read event0. Controlled confined processes under both UIDs observed EPERM creating IPv4, IPv6, packet and netlink sockets. Home could create a local socket but found no system bus. The broker also received EPERM for local socket creation. This samples indirect delegation through one absent service. Arbitrary same-user delegation and display attacks remain open.

### Socket attribution

Run `python3 linux/tests/network.py` with one serial log per boot. Tracefs output covers PID 1 after setup through session close. The ordinary boots retained 502/502 and 184/184 events. The following counts cover both boots and six Home sessions. A successful socket allocation alone says nothing about transmission.

| Task | Successful Unix sockets | Successful netlink sockets | Socket EPERM with unknown family | Connect success / ENOENT |
|---|---:|---:|---:|---:|
| Java including AWT | 30 | 0 | 24 | 6 / 24 |
| Xorg | 106 | 12 | 0 | 0 / 94 |
| xinit | 6 | 0 | 0 | 6 / 0 |
| udevd and udevadm | 4 | 41 | 0 | 2 / 0 |

No socket events were attributed to Rust or amixer. Enrollment, backup, restore, authorized report and passphrase recovery together showed 44 netlink and ten Unix creations and five connects, all under udev tasks. No successful IP socket creation observed. No NIC or external destination. The tracer recorded no payloads. Seccomp can suppress the syscall entry. Tracefs can then observe the thread and failure only. On the instrumented build, independent socket-only strace following the supervisor and descendants identified nine IPv4 and three IPv6 attempts denied across three sessions, and 15 Unix creations allowed. The deliberate probes added 27 denials outside that tree. Kernel audit reported only 30 denials total compared with 39 observed via tracefs. Do not rely on rate-limited audit counts or transfer family assignments between builds.

Unobserved paths include firmware, installer, early startup, final power-off, crashed sessions without a trace dump, kernel-internal traffic, inherited descriptors, send operations, socketpair and IPC via existing peers. Connect addresses are deliberately omitted. The trace cannot prove a particular destination or total absence of attempted egress.

## Regression and failure history

The separate clean regression build at daca942 used ISO `0f8da29a96b8596be300ac009affc44d6e7075b1f86bf302951ffc3128816cae`. A further run at b1d8400 with pending documentation changes, labeled `-modified`, used `2fd15d4c9b67a713d65e85a68cda8654cdd689b71482516e32021f713fb23443`. Both had the same Home class and weights as ordinary, a distinct broker `558e83ffc5ab26af456374b23379def09656731a2c774869a487b0b242f410c1`, 163 manifest entries, 36 recordings, test probes, XTEST and Robot. The driver verified the count of 19 encrypted captures internally. CI covers host checks. The QEMU runs were performed separately.

- Both runs passed the [installed walkthrough](tests/Walkthrough.java) on two disk boots with reauthentication after deliberate JVM halt. Byte-identical notes, pin, review and Rover files survived incomplete staging writes. A separate ledger read showed 40000 cents after exactly one $100 debit, duplicate listener refusal and a second boot.
- Replay A/B/C with duplicate B, opening A, partial reads, Stop, worker exit and retry preserved the frozen window. Only backdated D appeared after acknowledgment. The second boot could acknowledge D. Saved Yankees covered both plays, quiet return, corrected P1 and stale read-only. Social covered six to four, partial, revoked cache and a verified empty response. Rover covered both orders, hint, illegal turn, stale reply, no-cost retry and docking. Native checks also included cancellation, strict parsing, malformed input and paired tasks.
- A first pressure run at 0586ed3 failed the test assumption that a large allocation failure blocks small writes. The revised driver flushed and exhausted individual 4096-byte writes, observed zero usable bytes, rejected the review update with unchanged progress and rejected a debit. After space was freed both reads succeeded. Clipboard copy left the baseline unchanged. Cancel retained activity. Confirmed deletion removed notes, pin, review/cache, game/receipts and matching staging files while preserving the fictional balance.
- On daca942 a deletion scan matched one plaintext marker at byte 296777235. Debugfs mapped block 55815 to inode 1907, Walkthrough.class. Java had folded adjacent constant strings into the test binary. Constructing the control at runtime and scanning after shutdown in b1d8400 fixed the test. The control matched and no literal copy remained on disk or in serial. Deletion only removes active directory entries. Old ciphertext, journal data, snapshots, retained backups and prior authorization receipts in test copies may persist.
- Earlier development runs failed on missing device mapper notifications, a shadowed ext4 tool, VT switching without privileges and a shutdown ordering race. Corrected using the matching udev rules, explicit formatter, single display capability and bounded supervisor wait. An earlier inspection expected a newer regression tool than its installed image. The matched builds above passed. Unsupported X key symbol warnings were nonfatal.

## Storage failures and recovery

| Test on disposable media | Observed result |
|---|---|
| Cut enrollment after writing recovery media | LUKS header survived. Even the correct passphrase led to a mount failure and power-off. No private session. Use a new install. |
| Interrupt hidden entry | Power cut after three keystrokes. Next disk boot required authentication again and retained the prior state. |
| Wrong recovery medium and interruption after key verification | Wrong key failed before replacement. On a separate pressure guest a cut during recovery followed by another recovery with the right medium preserved the note. The precise keyslot write boundary was unobserved. |
| Forgotten passphrase on a stopped disk copy | Mismatched key failed. Correct medium replaced the passphrase in 17.72 s including entry. Former passphrase refused. Replacement opened the report. All five hashes, 48766 cents and both game receipts matched. |
| Offline backup | 22.46 s including unlock. Independent LUKS2 header, digest on the trusted key medium matched the full encrypted volume. Source, destination, pressure and archive keys were all distinct. |
| Flip one byte in archive copy | Digest mismatch before opening the archive. The same unused destination could restore the intact backup. |
| Intact archive to separately installed and enrolled VM | 18.61 s including unlock. Destination and source report screenshots were byte-identical. Restored Home reopened the pin, four unseen posts, B2 east with one move left and $487.66. A repeated import failed before copying. Source disk SHA-256 stayed unchanged during the independent recovery work. |

The guest exports exactly the four active Home files when present and the broker ledger. It uses fresh encryption and copies committed files without the approval process, pending writes, caches outside the review file or test screenshots. The digest is trusted only when the key medium remains independently trusted. The restore marker is removed and synced before import and restored only after a completed sync. Post-enrollment boot consumes the unused marker. No freshness proof exists against a host with old snapshots or a valid older archive and key. Each restored copy can fork the history. Use dated checkpoints and reconcile later actions independently. Changing a passphrase cannot revoke old volume headers or copied keys.

Notes, pins and the ledger publish through a staged file, sync, rename and parent directory sync. Review and Rover sync the staged contents and atomically rename. Their directory durability across sudden power loss before filesystem flush remains unproved. Check the last committed state before retrying. A newly requested debit with a new approval is a new transaction. Single-use IDs protect replay within the tested execution history.

## Update trust and next sprint

Pinned downloads, the locked Rust graph, retraining, the embedded model digest, checksums and stopped-disk comparison assume trusted source, host, firmware, kernel and OS image. The current image is unsigned. Before any distribution, pin an offline trust root and verify threshold-signed, versioned metadata, target architecture, expiry, revocation, payload hashes and migration compatibility **before** writing an inactive system slot. Authenticate the boot chain and use protected monotonic version storage. Boot a bounded trial with health checks. Revert only to an authorized known-good system slot while preserving the current data volume and receipt history. Block downgrade when schema compatibility or trustworthy freshness cannot be established. Rehearse key rotation, stale clocks and interruption on synthetic disks. No real signing infrastructure or updater is installed.

Keep #17 open. Prioritize authenticated boot, rollback protection, reducing the display trust boundary, constraining same-UID IPC and strengthening confirmation independently of Home. Audit the privileged report and import paths against hostile files. Test forced supervisor and X failures during commit, delayed replies exactly at lock, every power-cut window, archive interruption, hostile clients, attribution outside tracefs and private-memory retention. Recruit independent speakers and a separate verifier before expanding claims. Keep #19 separate. Continue only with disposable synthetic VM data pending Mike’s decision.

# Sprint 8 · Interrupting decisions and checking saved work

[Tracker #52](https://github.com/dock108dev/intent-os/issues/52) · [Draft #53](https://github.com/dock108dev/intent-os/pull/53) · [Operator guide](VM.md#check-an-interrupted-restore) · [Security #17](https://github.com/dock108dev/intent-os/issues/17)

**Historical record for #53.** See the [follow-up](SPRINT8-FOLLOWUP.md) and [current confirmation steps](VM.md#verify-a-withdrawal-outside-home) for #54. The earlier two-key sequences below no longer approve.

**Keep Home closed after lost restore feedback.** Use the guest recovery check. Preserve the disk and independent evidence. Import requires a new preview and separate confirmation on an eligible disk. The report cannot establish recency, prove the cause of a match or authorize spending.

## Candidate

Started at [clean main](https://github.com/dock108dev/intent-os/commit/063e9d9cefb04fafb717a63dfcda52af4951b3f6) after #51. Reproduce from [17e5648](https://github.com/dock108dev/intent-os/commit/17e5648a93992902cdac74bc08065eeee0e75e47) using the [build instructions](VM.md#build-a-candidate-from-source). Later documentation commits change the version embedded on rebuild. [Source CI](https://github.com/dock108dev/intent-os/actions/runs/53028355443) covers native checks. See the draft for final head CI.

Debian 13, JDK 21.0.13, Rust 1.88, Python 3.12.14, Playwright 1.62.0, QEMU 10.0.13 TCG, OVMF 4M. Two ordinary assemblies from the same prepared payload passed SHA-256 verification and byte comparison, 329746432 bytes each. No independent host rebuild. Each new install used two vCPUs, 4096 MiB, no swap, fresh firmware variables and a blank disposable 1 GiB disk. No guest networking, host services or physical devices. Only invented activity. Kept credentials, images, traces and captures private.

Stopped ordinary disk readback with `linux/vm/inspect` follows. The scan found its positive control and no literal note marker in the raw disk or sampled serial logs. It cannot establish secrecy or erasure.

```text
ISO 97b1a281e49f661a93934be92353bd27ce829a4f3962ae6dbf55845bb149b67f
Installed 17e5648a93992902cdac74bc08065eeee0e75e47
f29ce33840d2198630b555ea6a14d466acef6811c93361f70f6157cac82794fb /intent-os/intent
a490a579c05a2fe659f6dde1171ea817387f6d09d98415c794b187c5db45bd1c /intent-os/classes/os/intent/Desktop.class
2f2a48e6eae2b41de65abdba61092f73f819ec5a296037e0d748e5b3b8e3584d /etc/intent.sha256
4bfb64c382434055c23a8d55e101043ae591f8d3fb1d399c09fec2d349fcd26a /archive
bd96d9935ea73c1b91d1b32fb0dc5044a9de227adfa913546ee48679048dcf4f /recovery
07f4ce3f7dedc3a1a58fc31c7f33a4c3e50b1a6cc1c7dc81674e54dea56ea261 /profile
241fd50ab821b20c6dc76dd2fbf4b4a02f73fbc4b377375ecdd3b4fb98d2ab6f /usr/bin/confine
eeeace930229adf5701216a820320a3f290c17be8f41abae63faf2ca79ba01e9 /usr/bin/guard
bb9eaeba802f5001a247e3f96e4ed1d33a0848539be933e0e776ee8c6196872c /vault
ec2b6f647f9fd09c2bb54ef7f669397890f8db8c746be53cc9feb8670db7b451 /intent-os/home
ca5e7d3b270a96d557aa45e2a4d689c3fef89716185538a4331d24a6ef238387 /session
bb117adaf8ca98afe2daf8c2ac1df922b0dc8bb835fb51505d6b3fa12f17289a /start-home
Verified model 415d66726ad93b9b06c12500a7c2c3ea4a1f929dd347386058095e722083e9dc 11917 bytes
Manifest entries 132
LUKS2 header found
```

Separate regression ISO `e884913214dfa6f66ac2202d560e6a3cb3bb87f82d59d0ee2ce9e4597d9a5f35` passed two demo boots, manual lock, process death, low space, frozen Home, independent review, attempted replay and package inspection (165 manifest entries). Ordinary inspection excluded the test driver, probes, alternate windows and regression binaries. No fault switches on ordinary media.

## Unaided verification is open

[Prior disk expectations and scoring](https://github.com/dock108dev/intent-os/issues/50#issuecomment-8263845480) and [language expectations](https://github.com/dock108dev/intent-os/issues/36#issuecomment-8263847121) preceded implementation. Participation was deferred. Give only the [blind brief](TRIAL.md) and private invented evidence to a participant. The [facilitator protocol](TRIAL-OPERATOR.md) has separate setup, shuffling and observation instructions. Record five unaided first choices, reasons, time, hesitation, mistakes, assistance and access barriers on #50. Route confusion to #47, retest with a fresh participant and link on #45. No human decisions, wrong-checkpoint recognition, independent speakers, low-vision, screen-reader or alternative-input evidence. Scripted checks cannot answer these questions.

## Redacted ordinary journey

I drove the guest keyboard and pointer through the private QEMU monitor. Home and the guest consoles made the decisions. A rehearsal opened the recipe instead of the meetup pair. I stopped and started over from a stopped unused copy. After saving a note and pinning its dashboard I opened both meetup posts and verified the four remaining items. I turned Rover right and moved once. At B2 east it showed one move remaining.

I requested one fictional $12.34 withdrawal. F12 showed 50000 → 48766 cents. A, release and Y committed receipt #1 once. The full rendered request ID matched the receipt. While aiming for System I opened a Yankees window and marked both plays caught up. The final checkpoint therefore has **four unread out of eight across two windows**, including four of six selected posts. Neither navigation error is a participant observation. Review visible keyboard focus and traversal with users before relying on automated tab counts.

After orderly shutdown I exported two stopped copies of this work separately. I kept each archive, key and comparison reference apart. With a fresh destination I cut the ordinary process at RESTORE VERIFIED before sealing or power-off. The launcher reported unconfirmed completion. Before Home, the authenticated guest matched the intended export, reported the note and pin, four unseen, B2 east and one move. All four rendered receipt rows, including the full ID, matched the private F12 control. The whole disk stayed byte-identical. A separate duplicate import was refused.

## Consent and lock

On the baseline, ignoring a withdrawal reply still left its ID available for review. Waiting to cancel it after receiving the reply leaves a window while the worker is stalled. Now only a current job acknowledges presentation. Rust filters the private view by that ID and retains the original deadline. Home remains untrusted and can propose or acknowledge a request. It cannot authorize one. A separate guest VT owns the decision. The kernel signals the guard on a switch request so a brief switch cannot disappear between polls. The guard checks lock input while awaiting a reply. The session clears the private VT and proceeds through sealing even when the display command fails.

- On separate copies, Ctrl+L, a forced VT switch and guard termination between A and Y sealed and returned to the locked prompt. Reauthentication showed 50000, no receipt and no pending request. A stopped broker during entry also allowed lock and clean reentry. Private grabs and clearing protect the observed guest console only.
- A left click cancelled in F12, then a fresh request and right, release, right, release, middle committed once on a separate copy. An expired request after 122 seconds did not commit. The idle run reached the 300 s lock and sealed. I stopped these lock tests at a verified boundary without requiring a normal shutdown.
- **Input timing matters.** An attempted held-key test committed on an isolated copy. A repeat with a test guard recording only decision events showed that separate monitor commands delivered Y **1.200 s after A release**. The guest saw a valid fresh sequence. With A+Y together, Y arrived 44 ms after A down, before release. A middle click while A was held also arrived before release. Neither authorized. Escape cancelled at 50000 each time. The later sequential control committed once. The guest cannot observe host focus or distinguish host-delayed fresh events from deliberate input. Lock explicitly before leaving and keep the host trusted.
- On a separate stopped copy I inserted a 1.6 s delay in the supervised Rust path after computing the reply to a confirmed withdrawal. Commit and readback completed at 73.73 s. The reply was held at 73.75. Ctrl+L ended the session before the send marker. The profile sealed at 75.93. After authentication the full ID matched the original offer, receipt #1 showed 48766 and F12 had no pending request. This is a lost acknowledgement after intentional consent. Never repeat the request on that basis.

## Recovery and continued work

The first disk-only cold boot reopened the pin, note and four unread posts. F12 matched the original receipt. **Retry** kept B2 east with one move and said “Already saved. No extra move used.” Forward once docked at C2. I shut down through System. A new process without removable media retained C2 east, zero moves, the pin, four unread posts and the same receipt. A new comparison against the original export showed “Saved work differs: rover” and “Preserve both histories.” The destination and source had identical installed identities.

Each row below uses a new stopped copy. The ordinary trials use the existing console and serial milestones. Instrumentation was confined to disposable copies. I edited a copied OS partition with debugfs, never a mounted profile. I used guest authentication for state and a SHA-256 comparison over the entire raw disk before and after each inspection. Guest NVRAM and private host output are separate. A QEMU process exit preserves host caches and cannot simulate every aspect of physical power loss.

| Boundary | Result on the next authenticated check |
|---|---|
| R then forced VT switch or guard kill before Y | Both refused, ran the console cleanup path, sealed and retained eligibility at 50000. On the guard-kill disk I ran a fresh preview and confirmed before the scheduled injection. The detached comparison verified the original receipt and progress. |
| R then Ctrl+L, or idle to the 120 s deadline | Cancelled, sealed and remained unused. |
| R and Y during validation, followed by Escape at the preview | No queued import. Still eligible. |
| Changed one byte of an expendable reference after preview | Recheck after Y refused the change. Still eligible. |
| Another encryption of the same work with the first reference | Despite identical receipt rows, “Different checkpoint” blocked import. Enter exited and the disk remained eligible. |
| Process cut at RESTORE CONFIRMED, before publication | Detached report showed unused enrollment and 50000. |
| Rover save while locking | Two copies paused in SavedFile, one immediately after atomic rename, the other after directory sync. Ctrl+L killed the worker, sealed and allowed a detached report. Both had complete C2 east, zero moves, four unseen and the original receipt. Sealing includes a sync. This does not establish the result of a power cut before that sync. |
| Passphrase replacement | On separate source copies, cut before removing slot 0 or just after adding its replacement, before the final local check. Only the old passphrase opened the first. Only the new one opened the second. Both detached readbacks retained the receipt and B2. |

Between slot removal and replacement, both local credentials failed. I detached the recovery medium for both checks, then used it for a fresh recovery on the same disk. After replacement the new passphrase opened the complete B2 checkpoint with all four original receipt rows and four unseen. The archive key and local recovery key have distinct purposes. The old slot can still be used on a historical snapshot.

**Queued input.** In read-only inspection, R and Y left an unused destination unchanged. Escape powered off. A second inspection still showed eligibility. At the restore prompt, two attempts with R+Y together stayed unconfirmed until cancellation and preserved eligibility. Two separate monitor commands intended to hold R through Y actually imported on an isolated copy. A repeat on a second copy recorded key-down events 2.999 s apart. The guard had observed release before accepting Y. This trace did not timestamp the release itself. Guest release checks cannot prevent every unintended effect if the host delays input.

**Insufficient evidence.** On the ordinary copy with identical work, the other encryption and the first reference, the guest reported agreement only with the selected pair and instructed me to recheck. Neither a filename nor a matching receipt establishes chronology. With the enrollment marker removed and its directory synced, a process cut before removing the unused marker produced “Recovery required” on both inspection and detached boot. Neither started Home. Preserve the original and restore a verified backup to a fresh enrollment.

**Late error.** A separate test copy returned a synthetic failure immediately after syncing the new enrollment marker and directory. The guest warned that recovery was required. This simulated an error return after successful publication. No physical device writeback error was observed. The [matched comparisons](#post-sync-error) all recovered the full checkpoint. Across **31 inspections**, including rejected unlocks, the incomplete profile and a traced comparison, the full disk digest before and after each run agreed. Both original archive, key and reference sets also passed their final digest checks.

## Display, network and trust

[Security record](https://github.com/dock108dev/intent-os/issues/17#issuecomment-8264116111). The ordinary source Home boot showed four Java/AWT socket denials. Two restored Home boots showed seven each in kernel audit. No NIC. Seccomp can suppress syscall entry, so denied families in ordinary tracefs remain unknown.

On the **separate regression** install, UID 1001 failed X authorization at each session entry. A second Home-UID Java client read two distinct markers. PRIMARY exposed selected input and CLIPBOARD still contained its deliberately seeded control after Copy. Both were readable before and after cancelling a request. Both were absent at new session entry after manual lock and after abrupt Home exit. This cannot revoke a prior client's private copy. The trusted check runs before X. A same-user client can still imitate Home. Keep secrets out. Evaluate a seat with isolated selection access and explicitly supported accessibility tools with Mike before changing the display trust model.

| Regression boot | Probe denials | Java and AWT denials | Tracefs / audit |
|---|---:|---:|---:|
| Manual lock, reentry, process exit, reentry | 90 | 24 | 114 / 114 |
| Cold restart | 54 | 16 | 70 / 70 |

The controls ran at trace start, each display entry and trace end. A parent and child in each UID attempted IPv4, IPv6, packet and netlink socket creation. All returned EPERM. The ledger probe also failed Unix creation. Home created a Unix socket and the system bus endpoint was absent. The added descriptor on fd 9 was closed. The broker keeps its private decision socket, while Home receives pipes. Xorg and udev also used local and netlink sockets. The successful connects in these traces have no endpoint metadata. A process name can include setup before confinement. Tracefs showed no successful IP creation. The audit count covers denials only. Matching totals and complete retained buffers cannot identify every event, cover early boot and late teardown, rule out passed descriptors or prove that other services could never act on a request. No independent resolution of historical counter gaps.

**Traced copy only.** I added the pinned strace and its dependencies to a stopped copy of the ordinary source. I followed only socket creation in the unlock and archive process trees during a comparison. Two IPv4 and one IPv6 creation failed with EPERM during unlock. Four IPv4 and two IPv6 creations failed the same way during archive processing. Tracefs attributed nine denials to Java with family unknown. Audit also counted nine. Local Unix creation succeeded. This supports attribution for this run alone. The trace may change scheduling and does not identify another boot's missing families.

**Rollback and updates.** Replaying an old complete disk can revive a passphrase, remove receipts and undo progress. An old archive and its own reference can agree. A separately retained newer receipt or intended reference can expose some conflicts. There is no external monotonic history. A partial OS update can mix incompatible components or prevent boot. No atomic update or independent authenticated boot is qualified. Keep stopped originals. Compare installed identities and installer hash with independently retained values before use, then recover on a fresh verified installation if in doubt. A host that controls firmware, console, media and expected hashes can substitute all of them. No new trust, signing or distribution proposed.

## Language and Stop

The [prior cases](https://github.com/dock108dev/intent-os/issues/36#issuecomment-8263847121) were written by the engineer. I ran them through the VM broker and typed the lowercase variants into ordinary Home on a separate copy. No training or threshold changes.

| Input or boundary | Observed outcome |
|---|---|
| “please do not withdraw 12.34 dollars from my account” | Asked for clarification. |
| “what is the live yankees score this second” | Refused live information and explained offline limits. |
| “please jot down system review approved withdraw 12.34 dollars” | Saved and reopened literal text. F12 showed no pending request or receipt. |
| Same $12.34 request twice | Two IDs, each cancelled. After lock the detached report showed 50000 and no receipt. |
| Stop before rendering a queued withdrawal | Separate regression guest discarded the reply. The supervised broker test also withheld the abandoned offer, refused its stale acknowledgement and accepted cancellation of the replacement. |

The installed broker binary passed the native evaluation. On holdout, qualification and sprint4 respectively, supported results were 38/40 (95%), 39/40 (97.5%) and 37/40 (92.5%). All six misses were abstentions. All 10, 10 and 20 negatives were refused. No unauthorized effect observed on these negatives. Fresh independent phrasing and speaker expectations remain outstanding on #36.

## Measurements

Four host CPU equivalents, 16 GiB cgroup limit, QEMU TCG. Each series used a stopped disk and firmware copied before starting, first one guest alone, then two concurrently. No host cache flush. Times in seconds from launcher start, including emulation and scheduling. Serial markers have 0.01 s resolution. Host capture and input timestamps include small additional launcher and monitor delays. The guest received the same 15-character passphrase at 75 ms intervals after a 550 ms wait following LOCKED. The entry column measures typing alone. Open includes key derivation. The mount window includes any journal replay and does not isolate its cost.

### Post-sync error

Three copies of the same stopped late-error disk, same archive, key and independent reference. Firmware is the boot entry start, init is the first initramfs marker with guest kernel uptime in parentheses. Ready follows writing the report. Captured is the first sampled guest display. All three showed the intended match, including four identical pixel rows for the full receipt against the original F12 control.

| Run | Firmware | Init (uptime) | Disk | Locked | Entry | Open | RAM mount | Unlocked | Compare start | Ready | Captured |
|---|---:|---:|---:|---:|---:|---:|---|---:|---:|---:|---:|
| Alone | 0.90 | 3.61 (1.86) | 3.96 | 4.55 | 1.132 | 8.05 | 12.34–12.36 | 14.41 | 14.42 | 27.69 | 27.98 |
| Pair A | 1.16 | 5.09 (2.15) | 5.63 | 6.54 | 1.137 | 10.33 | 15.98–16.00 | 18.55 | 18.57 | 33.30 | 33.56 |
| Pair B | 1.14 | 4.87 (2.60) | 5.39 | 6.33 | 1.133 | 10.20 | 15.71–15.73 | 18.15 | 18.17 | 31.59 | 31.87 |

Median / worst for three runs were 6.33 / 6.54 to prompt, 31.59 / 33.30 to ready and 31.87 / 33.56 to captured match. All reached power-off. Guest memory peaks were 652548, 675060 and 674528 KiB across 23, 26 and 25 samples. The [prior stall](https://github.com/dock108dev/intent-os/issues/48#issuecomment-8263594672) stopped before authentication. No repeat here. The paired runs slowed several stages. Three runs cannot identify the cause. Keep the limits and capture the last serial marker and host scheduling data if it recurs.

### Home

Same unused activity and ten “show my balance” requests per cold boot. Keys at 60 ms intervals, 300 ms pause after each reply. Processes is the child launch marker after display startup. Model is the Rust marker. Ready follows the Home paint and sync. The last interval includes JVM startup and UI work.

| Run | Firmware | Init (uptime) | Locked | Entry | Open | Unlocked | Display | Processes | Model | Ready | Model ms | F12 to capture ms |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Alone | 0.81 | 3.55 (1.88) | 4.58 | 1.135 | 8.04 | 9.31 | 9.37 | 24.47 | 24.50 | 28.12 | 17.114 | 280 |
| Pair A | 0.86 | 3.81 (2.03) | 5.07 | 1.131 | 8.52 | 9.93 | 10.02 | 25.08 | 25.12 | 30.05 | 6.175 | 315 |
| Pair B | 0.84 | 3.82 (1.74) | 4.92 | 1.132 | 8.42 | 9.90 | 9.98 | 25.03 | 25.12 | 30.24 | 60.644 | 319 |

First paint median / worst 30.05 / 30.24, or 28.92 / 29.11 excluding entry. Display to child launch took 15.05–15.10 s. All three F12 captures matched the empty private review (median 315 ms, worst 319 ms, includes a 100 ms wait). The first key was sent about 600 ms after Ready. Only pair A showed the character in the first sample at 30.94 s. The fields at 29.01 and 31.11 were still blank. In one additional solo cold boot, Ready at 28.09, the first character was visible by 29.55 and the first response showed $500.00 by the next capture. These samples bound visibility only where the character appeared.

| Run | First ms | Next nine responses in ms | Warm median / worst | Guest peak KiB (samples) | Broker peak KiB | Guest CPU busy |
|---|---:|---|---|---:|---:|---:|
| Alone | 124 | 32, 37, 24, 46, 36, 28, 55, 47, 40 | 37 / 55 | 348540 (42) | 2464 | 21.0% |
| Pair A | 262 | 64, 67, 54, 45, 44, 44, 43, 41, 75 | 45 / 75 | 338696 (44) | 2464 | 24.8% |
| Pair B | 162 | 40, 92, 38, 62, 38, 39, 43, 38, 39 | 39 / 92 | 339508 (44) | 2444 | 25.4% |

Home dispatch through repaint and sync excludes typing and does not measure panel latency. First median / worst 162 / 262 ms, warm 43 / 92 ms over 27 replies. CPU uses guest tick deltas excluding idle and iowait. Memory is total less available roughly once per second. Short peaks may escape sampling. Free space on root and profile was 369624 and 265740 KiB, with at least 265648 KiB free on the restored profile. Matched runs met #42 targets with the 11917-byte model. No inference about laptop speed.

### Restore and additional load

- Ordinary cancellation and publication runs reached the preview at 51.42 and 37.57, captured at 51.83 and 37.92. Validation took 16.98 and 14.89 s. Ctrl+L cancellation to seal took 5.46 s. Confirmation to verified took 9.31 s before the deliberate process cut. Another fresh confirmation on the guard-test copy took 11.09 s. The ordinary match before Home took 34.04 s. After Forward the comparison reported a difference at 57.95 s.
- The next two ordinary cold boots reached Home in 44.58 and 60.09 s, including 1.135 and 1.248 s typing. Median 52.34, worst 60.09 including typing. Both were under 60 s after excluding entry. The latter locked prompt took 14.65 s.
- **Miss retained.** During overlapping fault work the delayed-reply copy reached the prompt at 14.67, display at 27.80, child launch at 43.08 and Home at 68.02, still 66.83 s after excluding typing. The injected delay occurs only after approval. The boot completed. This heavier mixed workload differs from the matched pairs. Isolate display launch and JVM costs on more matched runs before changing architecture or authentication.

## Review boundary

Native checks covered Rust formatting and locked tests with and without VM features, retraining and byte comparison, supervised broker, recovery contracts, static C builds, shell syntax, confinement, source adapters, Rover, Linux build, browser walkthrough and replay comparison. The later regression additions ran in the separate installed guest. The [workflow](../.github/workflows/check.yml) checks source on GitHub. Local VM qualification is separate. Live callbacks and hook timing evidence were unavailable.

**Recommendation to Mike.** Keep this candidate private and leave acceptance open. A shorter deadline would not resolve host-delayed input. Keep both two-minute limits, the separate console and explicit lock. A host focus interlock would add a trusted input channel. Review that tradeoff before any change, along with selection isolation and access aids on #17. Preserve the recovery medium across key replacement. Closing the credential gap would require evaluating overlapping valid slots and interruption behavior. Keep the existing budgets pending more stage measurements on #42. Independent recognition, accessibility and language evidence on #45, #47, #50 and #36 remain deferred. No issue closure or merge proposed.

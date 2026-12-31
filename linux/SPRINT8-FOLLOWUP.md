# Sprint 8 · Engineering follow-up

[Tracker #52](https://github.com/dock108dev/intent-os/issues/52) · [Draft #54](https://github.com/dock108dev/intent-os/pull/54) · [Operator guide](VM.md) · [Earlier measurements and failures](SPRINT8.md)

**Use only synthetic data on disposable, disconnected x86-64 UEFI guests.** The old A/Y and R/Y sequences could authorize when an upstream queue separated the events. Now read the two digits on the private guest console, type them and press Y. For pointer approval use the number of extra right clicks shown before the middle click. If feedback disappears, check the receipt or run the read-only comparison before trying anything again.

## Build and identity

Based on [#53 merged at f4b833e](https://github.com/dock108dev/intent-os/commit/f4b833e0ab40d74ab58950fe01c2f35d7b83337c). Two [ordinary builds](VM.md#build-a-candidate-from-source) at [9e63818](https://github.com/dock108dev/intent-os/commit/9e63818e55feb60457bcbc174a48c42166445075) on one prepared host compared byte for byte at 329746432 bytes. Use that commit to reproduce the image. The regression-only focus correction and documentation came later. A rebuild embeds its own revision.

The stopped source and restored destination yielded identical installed identities. The full raw disk and sampled logs passed the synthetic marker check with positive control. This scan cannot prove erasure. The private images, keys, references, full receipts and captures stay outside Git.

```text
ISO 299bc989d1ad0e92f91a95679a808e30e6b54f71cbec656713cae977f894937e
Installed 9e63818e55feb60457bcbc174a48c42166445075
f29ce33840d2198630b555ea6a14d466acef6811c93361f70f6157cac82794fb /intent-os/intent
43c4db0fa98db4dcb892048974f7b7ca37368db8b7fe3b5efec3dbbf556d09a5 /intent-os/classes/os/intent/Desktop.class
bc515ece83eb3d324533344e283046ee21602e00c9134313efc2d7cd33ec9cf6 /etc/intent.sha256
4bfb64c382434055c23a8d55e101043ae591f8d3fb1d399c09fec2d349fcd26a /archive
bd96d9935ea73c1b91d1b32fb0dc5044a9de227adfa913546ee48679048dcf4f /recovery
07f4ce3f7dedc3a1a58fc31c7f33a4c3e50b1a6cc1c7dc81674e54dea56ea261 /profile
241fd50ab821b20c6dc76dd2fbf4b4a02f73fbc4b377375ecdd3b4fb98d2ab6f /usr/bin/confine
1866d0ca9edee16072b9e0ac55f96de1ed1c37f81341b18e2ae46b732d181454 /usr/bin/guard
bb9eaeba802f5001a247e3f96e4ed1d33a0848539be933e0e776ee8c6196872c /vault
ec2b6f647f9fd09c2bb54ef7f669397890f8db8c746be53cc9feb8670db7b451 /intent-os/home
ca5e7d3b270a96d557aa45e2a4d689c3fef89716185538a4331d24a6ef238387 /session
8d979d2bc6842d22519ac04492fed05a7795610924869abccee109ba5789ae29 /display
bb117adaf8ca98afe2daf8c2ac1df922b0dc8bb835fb51505d6b3fa12f17289a /start-home
Verified model 415d66726ad93b9b06c12500a7c2c3ea4a1f929dd347386058095e722083e9dc 11917 bytes
Manifest entries 133
LUKS2 header found
```

## Interruption checks

On separate installed copies I repeated the original host commands. A held for 1200 ms with Y requested after 250 ms cancelled the withdrawal. R held for 1500 ms with Y requested after 300 ms cancelled restore. The profile sealed and a detached inspection showed 50000 cents and retained eligibility. These are monitor commands. The [prior event trace](SPRINT8.md#consent-and-lock) explains why host timing can differ from guest delivery.

- Ctrl+L after A sealed. After unlocking, F12 showed 50000 cents, no receipt and no pending proposal.
- An initial mouse harness used reversed middle and right masks and ran ahead of the review. A subsequent L locked the session. I discarded that run. On a separate copy, with QEMU right button mask 2 and middle mask 4, early middle click cancelled. A fresh request requiring four extra right clicks committed once after middle click. Its detached report matched all four private receipt rows.
- On the ordinary journey I enrolled offline, saved an invented note, pinned its dashboard, read the meetup pair and saved Rover at B2 east with one move. The source F12 approval committed exactly one fictional $12.34 withdrawal. An optical character recognition script missed a space in “4 unseen” and misread a repeated confirmation digit. I checked the guest display directly before continuing. This was an engineering run.
- I confirmed restore on a separate enrollment, terminated QEMU at RESTORE VERIFIED and saw an unconfirmed exit. Before Home, the authenticated check matched the intended export at 48766 cents with the note, pin, four unseen and B2 east. All four rendered receipt rows matched the original F12 control. Duplicate import was refused. Retry spent no move. Forward docked at C2. Both disk-only boots showed the original receipt. The second also showed C2, the note, pin and four unseen. A new comparison correctly reported different work and advised preserving both histories. All five completed follow-up reports left their respective raw disk hashes unchanged. Home took 19.20 and 17.76 s including 1.146 and 1.171 s of entry.
- The restore preview took 12.81 s from validation start. Confirmation to verification took 10.24 s. The delayed-input cancellation took 4.38 s to seal. Rechecking after QEMU exits does not model a physical device losing power.

The prompt adds a deliberate step inside the existing console and deadline. Wrong sequences cancel. Guest release checks still apply. Neither the amount nor the target can be changed by answering. The number is a visible prompt, never an authentication factor. A matching delayed sequence remains possible, especially for the four pointer counts. A host that can read or inject events remains trusted. The guest cannot observe host focus. A host interlock would change this boundary and needs separate review. Lock before leaving.

## Startup and visible results

A disposable traced copy recorded Xorg trying to send SIGUSR1 to the root xinit process. The kernel returned EPERM. At 12.01 s xinit was waiting in sigsuspend. Display start was 9.97 s and child launch 25.13 s. An auxiliary readiness probe called the wrong setpriv binary and produced no usable result. On a separate copy, relaying the Xorg display number through a one-shot pipe reduced this interval to 0.90 s. Only display 0 can wake xinit. The display user retained UID 1003 and its existing capability mask. xinit still authenticates to X.

Matched tests used the [previous ISO](SPRINT8.md#candidate) and this candidate on the same four-CPU, 16 GiB host. QEMU 10.0.13 TCG, two guest vCPUs, 4096 MiB RAM, no swap, 1 GiB disk, fresh firmware for each enrollment. Each series used stopped copies of its empty enrollment, one alone then two concurrently. No host cache flush. Times from launch in seconds, including typing except where specified. Processes marks Home and broker launch. JVM and UI mark Java main entry and the start of event-thread construction. These stages overlap broker startup.

| Run | Firmware | Init | Locked | Typing | Open | Unlocked | Display | Processes | Model | JVM | UI | Paint | First visible character |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Prior solo | .82 | 3.59 | 4.64 | 1.133 | 8.14 | 9.55 | 9.62 | 24.69 | 24.72 | – | – | 28.78 | 29.768 |
| Prior pair A | .85 | 3.70 | 4.85 | 1.131 | 8.40 | 9.94 | 10.02 | 25.14 | 25.16 | – | – | 29.59 | 30.478 |
| Prior pair B | .87 | 3.78 | 4.95 | 1.132 | 8.42 | 10.06 | 10.14 | 25.22 | 25.30 | – | – | 29.87 | 30.791 |
| New solo | .86 | 3.65 | 4.58 | 1.132 | 8.19 | 9.55 | 9.62 | 10.57 | 10.59 | 11.23 | 11.83 | 14.47 | 15.462 |
| New pair A | .89 | 3.69 | 4.89 | 1.131 | 8.40 | 10.12 | 10.19 | 11.14 | 11.16 | 12.08 | 12.86 | 16.08 | 16.964 |
| New pair B | .89 | 3.67 | 4.84 | 1.133 | 8.36 | 9.89 | 9.99 | 11.00 | 11.08 | 11.92 | 12.71 | 15.62 | 16.686 |

Median display-to-process time fell from 15.08 to 0.95 s. Median first paint excluding typing fell from 28.46 to 14.49 s. Worst was 28.74 then 14.95 s. Median first visible character including entry was 30.478 then 16.686 s, worst 30.791 then 16.964 s.

Start entry 550 ms after the locked prompt. After typing the same 15 characters at 75 ms intervals, wait 600 ms after paint and send “s”. Sample the input until the glyph is visible. Finish “show my balance” at 60 ms per character. Check the populated field, press Enter and wait for both the new Home response marker and guest pixels showing the cleared input and expected balance. Repeat nine times with 300 ms between replies and subsequent input. Use F12 after the tenth. All six F12 captures matched the empty review. The F12 measurements include a 100 ms wait before capture. The timings below include host capture and polling delays. They bound observed visibility in this VM.

| Run | First key ms | First reply ms | Nine warm replies in ms | Warm median / worst | F12 ms | Peak KiB (samples) | Guest busy |
|---|---:|---:|---|---|---:|---:|---:|
| Prior solo | 330 | 260 | 82,120,119,124,78,129,79,77,126 | 119 / 129 | 286 | 327968 (44) | 22.0% |
| Prior pair A | 229 | 257 | 117,113,125,116,118,76,75,117,77 | 116 / 125 | 282 | 339004 (45) | 23.0% |
| Prior pair B | 262 | 257 | 77,120,76,117,77,75,78,117,122 | 78 / 122 | 281 | 337716 (45) | 23.3% |
| New solo | 307 | 245 | 119,118,122,119,77,77,77,147,77 | 118 / 147 | 281 | 328896 (31) | 30.1% |
| New pair A | 232 | 276 | 117,76,119,116,77,75,76,119,76 | 77 / 119 | 244 | 342904 (32) | 32.3% |
| New pair B | 409 | 217 | 121,117,127,118,118,124,76,117,77 | 118 / 127 | 283 | 327832 (31) | 32.0% |

First reply median / worst was 257 / 260 ms before and 245 / 276 ms after. F12 was 282 / 286 then 281 / 283 ms. The new worst first key took 409 ms. The speedup came from removing the display wait. No consistent improvement in interactive latency is established. CPU is the guest tick share excluding idle and iowait, over a shorter run after the change. Guest memory uses total less available roughly once per second. Short peaks may be missed. New model initialization took 10.140, 6.629 and 14.582 ms. Peak planner RSS was 2444 KiB. Root and profile had 369620 and 265740 KiB free on the empty profile. All matched runs met the existing budgets.

### Additional load and interruptions

Six simultaneous starts on the same host gave these first paints in seconds. These runs overlapped one another. Keep them separate from the matched comparison.

| Copy | Locked | Display | Processes | Paint | Paint less typing |
|---|---:|---:|---:|---:|---:|
| Ordinary 1 | 10.69 | 22.03 | 26.63 | 53.76 | 52.62 |
| Ordinary 2 | 9.13 | 17.08 | 21.13 | 48.90 | 47.72 |
| Ordinary 3 | 10.21 | 18.80 | 22.53 | 41.35 | 40.21 |
| Ordinary 4 | 16.23 | 31.22 | 36.15 | 58.97 | 57.75 |
| Guard exit probe | 10.45 | 20.65 | 23.75 | 49.03 | 47.89 |
| Guest VT probe | 11.28 | 23.13 | 26.36 | 57.21 | 56.06 |

Each ordinary copy displayed the expected balance. Two altered copies injected a fault three seconds after switching to the private console. Both had reached the digit prompt. Killing the guard and switching to another guest VT sealed in 1.47 and 1.26 seconds respectively from the injection marker. After reauthentication, all six F12 rows on each matched the empty control. No receipt, proposal or debit survived.

The [earlier 66.83 s miss](SPRINT8.md#restore-and-additional-load) remains in the record. Different concurrent activity can still exhaust the margin. The [130 s stall](https://github.com/dock108dev/intent-os/issues/48#issuecomment-8263594672) happened before authentication, before X could start. It did not recur here. Its cause remains unknown. If it recurs, keep the last serial stage and collect concurrent host scheduling and I/O data before retrying. Retain the 60 s budget.

## Build checks and offline language

The [merged main run](https://github.com/dock108dev/intent-os/actions/runs/53049806147) passed on its first attempt. An [earlier PR job](https://github.com/dock108dev/intent-os/actions/runs/53031370157/job/164208351694) got HTTP 429 fetching the JSON jar four times in roughly seven seconds. On transfer failure the build now tries the alternate Maven Central hostname with the same pinned hash. Both hosts may fail together. Any digest mismatch stops the build. Only verified temporary files are renamed into the cache. The alternate download matched the original bytes. The offline test covers a partial failed transfer, successful fallback, cache reuse, corruption and both transfers failing.

[Ordinary source CI](https://github.com/dock108dev/intent-os/actions/runs/53051544639) passed. Local checks included setup, Rust formatting and locked tests, retrained model comparison, VM broker, recovery, static C builds, confinement, shell syntax, sources, Rover, Linux build, browser replay and comparison. The sequence test covered all 90 keyboard codes and four click counts, including wrong, early and repeated answers. The [draft](https://github.com/dock108dev/intent-os/pull/54) records final head CI.

The broker matched the installed executable hash. Supported scores were 38/40, 39/40 and 37/40. All 40 negatives were rejected. On an ordinary copy, negation led to clarification, a live score request stayed offline and saved approval language remained literal. F12 was empty. Two equal requests had distinct ID rows. Both were cancelled. The sealed disk report showed 50000 cents and no saved receipt. These checks used engineering prompts. The [independent protocol](SPRINT8.md#unaided-verification-is-open) is deferred. No participant, independent speaker or accessibility result is claimed.

## Selection privacy and display trust

A separate client running as the Home user could read a deliberately seeded X PRIMARY marker. When the same text was selected in the focused Home input, the client could no longer read the draft. A distinct CLIPBOARD marker remained readable after Copy. This held before lock, on both sides of cancellation and before abrupt exit. Selecting and replacing text locally still worked. The first two regression attempts failed the focus precondition after Rover's modal dialog. Asking for focus inside the window alone was insufficient. The final driver clicks the visible field and still requires focus before testing selection.

Swing's caret can publish selected text without invoking the normal copy handler. The VM field now returns empty text for a selection. Tools that call this method, including access aids, may receive empty text too. The control only covers export of this field. A client with X access can still see the display, imitate Home or keep earlier copies. An independent guest VT is still required for decisions. No host focus channel was added.

## Separate regression and remaining risks

[Regression source 6429e20](https://github.com/dock108dev/intent-os/commit/6429e205d19fd2a965c5fcc9897e0aea5b67dc82) produced test ISO `dc6a3fa8fd1645cca6b0c3b69771c9de911104b3087280e8a429ee1ae6550958`. Its two disconnected boots passed manual lock, forced exit and reauthentication, Stop on a late response, frozen Home, a separately authorized debit, replay refusal, full storage with unchanged progress and debit refusal, deletion and continued use. Neither marker appeared at entry after lock, process exit or reboot. Another UID was denied display access at every entry. The regression harness uses XTEST and logs its synthetic prompt for the driver. Installed inspection verified 166 manifest entries on this build and 133 on the ordinary installation. The ordinary guard lacked the test marker, and ordinary inspection excluded the test driver and probes.

Tracefs and audit agreed on 114 socket denials in the first boot (90 probe, 24 Java/AWT) and 70 in the second (54 probe, 16 Java/AWT). Both confined UIDs passed parent and child socket controls at start, display entries and end. No successful IP creation appeared in the retained traces. The family of a denied call can be missing. These totals cannot resolve historical gaps or exclude local delegation, inherited descriptors and unobserved boot intervals. The earlier [comparison trace and rollback findings](SPRINT8.md#display-network-and-trust) still apply only within their recorded scope.

**Review recommendation.** Keep the private offline limit, existing deadlines and explicit lock. A replayed disk can revive old credentials or omit later work. Retain independent references, the recovery medium and the original stopped disk. A hash match cannot establish freshness or trusted boot. The [earlier storage and credential cuts](SPRINT8.md#recovery-and-continued-work) and idle-lock checks remain evidence for #53. This follow-up did not rerun the entire fault matrix. A real-device writeback fault, independent use and access aids remain unverified.

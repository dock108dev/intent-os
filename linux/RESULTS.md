# Installed Home · Sprint 2.5

> Historical fixture baseline. See [Sprint 3](SPRINT3.md) for the offline model, ordinary installation and separate regression results.

[Reproduce in QEMU](VM.md) · [Tracker #14](https://github.com/dock108dev/intent-os/issues/14) · [Draft #22](https://github.com/dock108dev/intent-os/pull/22)

## Candidate

Private VM evaluation of [6026098](https://github.com/dock108dev/intent-os/commit/602609875527757db30f59e730aa7b738350d7a1) built on the recovered `917d35a` and `991d3c4` over Sprint 2 `de81a4b`. The ISO contains an El Torito UEFI image. The installed root contains the application, JRE, broker and 36 synthetic recordings under `/intent-os`. The serial record identifies the build via `/etc/intent-version`.

| Artifact | SHA-256 |
|---|---|
| Upstream T2 Ubuntu 24.04 v7.3.4-2 | `028975c0dd9bb79118c38818d623a384cb6a9e0912c7be1f9479ccdeed4a3525` |
| intent-vm.iso · 327,606,272 bytes | `4bfcd015c7be63b9913967917f7ef87e2e06a423dbaf9c2943e5a55d1d408639` |
| Installed Desktop.class | `72cfc5b19ac6891863055626c8464492f2f76ecc368403cba8a995fb37d1da10` |
| Installed Rust broker | `d88e2e23ce3093df393b08018e7dcfc0e929336d00a3ba825f0934fba49014c5` |

## One measured installation

The Debian 13 build host had a four-CPU quota, 16 GiB RAM and no KVM. QEMU 10.0.13 ran q35, two x86-64 vCPUs (`max`), multithreaded TCG, 4096 MiB, standard VGA, a private OVMF 4M variable store and a 1 GiB file-backed virtio disk with serial `INTENT-DISPOSABLE`. No host share, NIC, controller connection or physical drive. Linux 7.3.4-2-t2-noble on the selected Ubuntu 24.04 userspace ran Xorg 1.21.1.11 and Home as user `intent`. Only the installer invocation attached the CD.

| Observation | Measured value |
|---|---|
| Start installer → power off and exit | 42.58 s including full zero check and written extent verification |
| First cold boot → Home painted / composer enabled with broker alive | 30.19 / 30.42 s |
| Forced JVM exit → Home painted again | 12.09 s |
| Second cold boot → Home painted / composer enabled with broker alive | 21.73 / 21.98 s |
| Root filesystem | `/dev/vda2` ext4 rw, 205,608 KiB used initially, 206,428 KiB used at second boot |
| Whole guest memory, idle / active | 311 / 382 MiB |
| Guest CPU, idle / active | 7.5% / 59.0% across both vCPUs |
| 27 initial composer requests | 426 ms median, 157–1,114 ms range |
| First Yankees / social / rover / bulletin requests | 733 / 612 / 852 / 190 ms |

Boot timings use the host monotonic clock from QEMU launch through guest serial markers, including firmware. The guest sampled MemTotal minus MemAvailable at the end of a 3 s post-launch idle interval and after the first sequence of actions. CPU is the change in /proc/stat busy ticks divided by total ticks, excluding idle and I/O wait from busy. The 38.65 s active interval includes screenshots. These are short samples without peak or long-idle tracking. The table uses guest request timings from composer submission through asserted Swing content, paint and toolkit sync. It excludes typing, reading, button-only actions, the stopped request and recovery checks. Rover chat deliberately waits 350 ms to allow board races. The first retry after process death took 1,962 ms. These figures describe one emulated run. The memory footprint leaves room within 8 GiB for this fixture workload. It establishes no hardware speed, full desktop or model budget.

## Recovery and scope

- **Yankees** went from 1–1 to 3–1 on the fifth-inning double and 3–2 on the sixth-inning homer. After acknowledgment a quiet half-inning returned no new plays. P1 revision 2 alone returned on correction. Stale coverage left the review file unchanged.
- **Selected posts** grouped six posts from four accounts into two meetup updates, three photos and a recipe. Opening the meetup pair and leaving returned T1/T2/T3/R1. Partial coverage preserved the file, revocation removed the scoped cache and the complete empty fixture verified nothing new. Four remained on standard.
- **Bulletins** collapsed duplicate B. Viewing A left B/C. A partial response and Stop during a slow read left the file byte-identical. The worker exited and retry returned B/C. Acknowledging the frozen full A/B/C window with late selected left only backdated D.
- **Rover** reached B2 east with one move in both orders. An illegal turn, retry and stale chat racing a tap consumed no extra moves. The hint kept the initial three moves. The VM had no battery and its ALSA dummy mixer reported 30%. Cancelling the fictional debit left $500. Approving once left $400. Replaying the original approval listener was refused.
- The walkthrough saved the five files, left incomplete review and rover staging files plus a stray ledger staging file, and halted the JVM without shutdown hooks. On relaunch and again before acting on boot two, the notes, dashboard, review history, rover and balance matched byte for byte. This simulates interruption before rename. Torn storage, power loss during filesystem writes and concurrent clients remain untested.
- The first boot ID was `dfdf9f90-de8b-4812-902c-02979fee1346`. System → Shut down powered off the VM. A new process with the same disk and private firmware variables reported `7f766599-797e-4f37-99ac-065cdcd498f2`. The second session returned $400 and only D. Acknowledging D yielded a verified empty replay. The corrected Yankees window stayed quiet and four posts remained. The note and pin reopened. Rover retry remained B2 east with one move, then Forward docked at C2. Both sessions powered off cleanly.
- The checker compared the installed class and broker against the payload after shutdown and exported 19 guest screenshots. See the [walkthrough and reproduction steps](VM.md). A third cold boot with walkthrough mode disabled painted Home in 20.96 seconds. Typing “show my balance” using the virtual keyboard and pressing Enter returned $400. The virtual pointer opened System and shut down the guest. The private handoff includes an HTML gallery and original PNGs. The ISO, disk, logs, state and images stay outside Git.

## Failures and checks

The upstream `org.gnome.Shell@x11.service` uses `Type=notify` and routes failure to `gnome-session-failed.target`, which starts the lockdown screen. The earlier live session reached Home's process but timed out waiting for Shell. A separate X session worked. This explains why a running Home process alone did not establish a usable desktop. No original journal or rendering trace establishes the cause of the timeout. TCG and software graphics are possible contributors. A direct Xorg session removes the Shell dependency instead of increasing its timeout. The original GNOME path remains unqualified.

During development OVMF fell through to its shell after CD removal. Explicit disk boot priority and GRUB selection of the GPT ESP fixed that path. The minimal root also needed a shared-memory mount point, an executable ELF loader, the full privilege-drop tool and the broker's libgcc dependency. A visible window with a dead broker prompted a separate composer and broker check. The walkthrough initially missed navigation inside the scroll pane. The final run started from a fresh empty disk and needed no rescue input. Nonfatal XKB warnings for uncommon special keys remain.

Local reference checks passed for the signed debug APK, Rust formatting and five default tests. Of two ignored tests, the Chromium disconnect and retry case passed separately in `scripts/sources`. The account isolation check was left out. Sandbox browser fixtures, two-JVM rover checks, Xvfb Home smoke, browser cancellation, interrupted writes and the four comparison cases passed. Hosted Android fixture jobs are separate from VM proof. Both passed at the recovered tip. In [the implementation run](https://github.com/dock108dev/intent-os/actions/runs/52906684248), API 28 found the partial result but timed out waiting for Done to disappear after the tap. No Android code or tests changed between those runs. The private failure image was not uploaded, so the cause is unresolved. See the draft PR checks for the current head.

## Sprint 3 handoff · [#4](https://github.com/dock108dev/intent-os/issues/4)

The starting point is one unprivileged fixture session, a Rust child broker over stdin/stdout and a root-started X server. Private state under `/home/intent/.local/state/intent-os/` includes notes, dashboard.txt, reviews, rover, balance.json and session.lock. Demo mode adds comparison copies, incomplete staging files, a phase marker and screenshots. Anyone with VM storage or console access should be considered privileged. The profile has automatic entry, plaintext storage and no production retention policy.

Before real use, threat-model the VM boundary, X and IPC access, prompt and plan handling, approval replay and storage durability, logs, deletion, snapshots and backups. Remove test controls and captures from any production image. Qualify offline behavior with negative egress tests, select and verify model provenance, license and packaging, then repeat memory and latency measurements with local inference. No live integrations, signed-in runtime, physical Mac tests, distribution approval or owner acceptance are implied.

---

# Historical live USB candidate checks

The image uses the merged Sprint 2 code at `de81a4b4928e7100174fc764a37266759119b552` plus the Linux changes on `linux/t2-home`. This is a private evaluation build. No account was connected, no physical Mac was accessed and no internal installation was performed.

| File | Bytes | SHA-256 |
|---|---:|---|
| intent-os-t2.iso | 2,500,483,072 | `85d9cbf86f53d52d4b43931feaed769bf7b49993bbd28738d8b7ef4045d1059e` |
| intent-home-linux-x86_64.tar.gz | 53,204,327 | `484f62fbf33c65a263b65b92775339d0bd7f1f368dd8785bc3d684049a5deb62` |

The optional smaller archive contains the same application as the USB. On an existing compatible Linux x86-64 graphical desktop with glibc 2.39, extract it to a fresh directory and run `./intent-os/home` as an ordinary user. It cannot boot a Mac. Both packages use recorded synthetic inputs.

## Scripted comparison

The [paired goals](../docs/comparison.md) were fixed before measuring. The scoring answer requires both plays and the seventh-inning score, outs, runner and update time. The social answer requires all six posts from the selected accounts, classified as two meetup updates, three trip photos and one recipe. Both paths use the same recordings. The linear feed shows each author. Only the catch-up summary explicitly states coverage.

| Task | First complete answer | Actions through Done | Missed IDs | Repeated IDs |
|---|---:|---:|---:|---:|
| Score plus scoring log | 786 ms | 3 | 0 | 0 |
| Yankees catch-up | 412 ms | 2 | 0 | 0 |
| Ordinary feed | 352 ms | 7 | 0 | 0 |
| Selected posts | 378 ms | 3 | 0 | 0 |

One run per case in a fresh JVM and empty state directory under Xvfb on a shared Linux host during virtual boot. `linux/compare` starts at Send with a composed prompt, includes reply polling and stops timing when the native component tree contains the required facts. Exit is counted separately. It does not time pixels, reading or comprehension. The social summary took 26 ms longer despite four fewer actions. No reliable speed or human preference estimate follows from these runs. No participant confidence data was collected.

## Evidence boundaries

- The upstream image matched the release SHA-256. The candidate contains UEFI, GPT and Apple partition entries, a T2 kernel, the Ubuntu installer, two Home launchers and root-owned executables. The extracted application matched both the development payload and the standalone archive byte for byte.
- In an isolated X display the extracted Home passed A/B/C → B/C → D → verified empty, scope changes, partial and stale results, revocation, sports correction, quiet/final/new games and the social return with four unseen posts. In a separate JVM test an abrupt exit with incomplete temporary files retained D and the B2 retry receipt.
- Rover checks cover both input orders, hints, hidden-board chat, a racing tap, rejected turns and restart. Local notes, pinned snapshots, cancellation and fictional approval were exercised. A missing battery reports unavailable. Physical battery and audio effects remain unverified.
- Locked Rust checks, deterministic rover tests, sandboxed Playwright source tests and both cancellation paths passed. The signed-out account check was intentionally skipped. Browser mode was tested in the checkout only. There is no hosted CI run or owner acceptance for this local candidate.
- A read-only emulated USB on x86-64 QEMU with OVMF, two virtual CPUs, 3.5 GiB RAM, no network and no internal disk booted the T2 kernel. The guest reported SSSD dependency warnings and a GNOME Shell startup timeout. Its Home and broker processes started, but the default session showed an error. After dismissing the failed-session process in the VM, a separate X session on tty3 launched Home, displaying the live USB warning. Clicking Rotate right, hiding the board, moving by chat and reopening showed B2, East, one move left. The same guest showed A/B/C, P1/P2 and six selected posts grouped 2/3/1. This does not establish normal graphical startup on the Mac.
- The Android APK built and verified. The optional Android mirror regression did not pass on this rerun. The software API 35 emulator returned a 0×0 framebuffer before the test window ended and was stopped. No new Android acceptance is claimed.
- Physical Apple boot selection, internal SSD installation, post-install persistence, Wi-Fi, Bluetooth, wake, Touch Bar and speaker behavior all require the actual Mac. Follow the [trial and recovery checklist](INSTALL.md) before deciding whether to remove macOS.

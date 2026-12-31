# Linux USB candidate checks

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

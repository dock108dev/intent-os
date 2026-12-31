# Intent OS

## Linux Home · Sprint 3 owner review

[Owner decision and evidence](https://github.com/dock108dev/intent-os/issues/4) · [Local evaluation and security boundaries](linux/SPRINT3.md)

The installed, disconnected Linux VM runs a [small English word classifier](controller/model/README.md) inside the Rust broker. Try “please jot down pack the indigo lantern” or “check my available balance please”. The broker validates the proposed action and its arguments. Recorded stories are labeled synthetic. The ordinary installation has no test driver or fixture fallback. Use only disposable virtual disks and invented data. Automatic login and plaintext state remain.

### Disposable Linux VM

Linux is the primary target. [Build and install the VM](linux/VM.md) to try the native Home composer, local Rust broker and synthetic stories on a disposable x86-64 UEFI disk. [Installed measurements](linux/SPRINT3.md) · [Sprint tracker](https://github.com/dock108dev/intent-os/issues/4) · [Previous baseline](linux/RESULTS.md)

The [older live USB experiment](linux/README.md) is separate. Keep the VM installer away from physical devices. Android remains the reference implementation.

## Android Home

An optional Android Home activity turns a prompt into typed capabilities. Android owns device operations, notes and native views. A Rust process on the cloud host validates plans and owns the fictional Bank ABC ledger. [Sprint status and acceptance](https://github.com/dock108dev/intent-os/issues/1).

## Try the cloud prototype

Use a **private disposable Linux x86_64 cloud machine**. The first run used Debian 13, a four-CPU quota, 16 GiB RAM and 30 GiB free disk. It had Java 21 with the compiler module, keytool, curl, zip, unzip, a C toolchain, Python 3 and Bash. No Android Studio or physical device is involved. Review the [Android SDK terms](https://developer.android.com/studio/terms) before downloading.

From the checkout root, run these commands in one Cloud terminal.

```bash
scripts/setup
scripts/build
scripts/emulator start
```

Keep the emulator running. In another Cloud terminal run the following.

```bash
scripts/emulator wait
scripts/install
scripts/controller fixture
```

Setup installs checksum-pinned Android archives and Rust 1.88 under ignored `.cloud/`. Build uses Android API 35, Build Tools 35.0.0 and a disposable signing key. The emulator uses Platform Tools 37.0.3, Emulator 35.2.10, a stock API 28 x86_64 image and a generic 540 × 1080 phone. This older image is for synthetic tests only. The VM lacked KVM. The pinned emulator supports [software CPU mode](https://developer.android.com/studio/run/emulator-acceleration) with `-accel off` and SwiftShader. First boot took 184 seconds. Allow extra time for the stock launcher to settle and select **Wait** if System UI prompts. The wait command captures `.cloud/boot.png`.

Install targets the named AVD on emulator-5554, provisions a private per-checkout key, sets up [ADB reverse](https://developer.android.com/tools/adb), selects Intent OS as Home and starts it. The controller uses authenticated AES-GCM frames on loopback port 38761. Keep all ports private. Never forward the controller, emulator console or ADB externally.

### View and interact

In a Cloud Desktop terminal run `scripts/view` with the emulator running. The optional viewer uses Chromium and Python Playwright (tested with 156 and 1.62 respectively). Open **Desktop** in a supported Codex client and take control. The private page shows live emulator frames and passes taps to the emulator. There is no HTTP service. For direct keyboard interaction, start the emulator with `scripts/emulator start --window` from the Cloud desktop instead of starting the headless instance.

Tap **Examples**, choose a request, then tap the arrow. Fixture mode accepts the six examples verbatim. Try saving a note and requesting the dashboard. Pin saves a timestamped snapshot. The note icon works even with the controller stopped. The gear opens Android Settings, including the Home app selection.

Bank ABC starts with a fictional $500.00. A $100.00 request pauses for approval. Cancel leaves the balance intact. Confirming once produces a receipt. Approvals expire in two minutes or on controller restart. They cannot be replayed. The ledger persists under `.cloud/`. Stop the foreground controller with Ctrl+C, retry a prompt, restart the controller and retry again to see recovery. Stop the AVD with `scripts/emulator stop`.

This debug prototype needs its cloud host for planning. Only the [separate Codex mode](controller/CODEX.md) uses an authorized account. It has no automatic fallback. Keep private information out of prompts and this public repository.

## Verify

```bash
source scripts/env
cargo fmt --manifest-path controller/Cargo.toml --check
cargo test --locked --manifest-path controller/Cargo.toml
scripts/view --check
scripts/headless 'Show my device status and saved notes in a simple dashboard.'
scripts/emulator adb shell dumpsys battery
scripts/emulator adb shell dumpsys audio
```

Headless instrumentation starts a fresh app process, calls the same controller and adapters, and declines withdrawals. It can interrupt a visible task. It provides no always-on background service.

`scripts/acceptance --fixture` exercises the visible launcher on a fresh disposable fixture instance. It changes volume, writes a synthetic note, restarts Home, tests cancellation and a $100 fictional debit, and checks pinning and dismissal. Captures go to `.cloud/evidence/`. CI also builds and signs the APK and checks the final balance through instrumentation. Live account tests stay separate.

## Sprint 2 · Synthetic stories

Use a fresh disposable Linux checkout and AVD. Follow the setup above. Install Python Playwright 1.62.0 and a sandbox-capable system Chromium or Google Chrome. No browser sign-in, account, real feed or live score is involved. Keep the controller in **fixture** mode. Open **Stories**, choose a request and tap Send. The existing **Examples** remain separate.

1. **Review the replay.** Choose **Since 6:30 PM**. Open A and tap **Done**. Send again for B and C. Open **Full window**. In another terminal run `echo late > .cloud/scenario` while the card is open. **Mark caught up** saves A B C. Tap Done and relaunch. D is still new despite its earlier event time. Acknowledge it, then check again for a verified empty window. Return to `echo standard > .cloud/scenario` for the other stories.
2. **Catch me up on the live Yankees game. What did I miss since I last checked?** The synthetic starting position is the fourth, tied 1–1. Open the two scoring plays, mark the window and leave. Replay with `quiet`, then `correction`. The corrected play has the same event ID and a higher revision.
3. **Any posts I missed since I was last on Instagram?** Choose **Since 6:30 PM**. Four fictional accounts shared six posts. Open the meetup pair and leave with Done. The other four remain available. Marking a group acknowledges just those revisions. The group never represents an Instagram home feed.
4. **Resume my game. What was I trying to do?** Get a hint. Show the board, rotate right, hide it and send **Move forward one tile.** Reopen at B2 heading east with one move left. Turning on loose ground is illegal. **Stories → Local board** and **Saved reviews** work without the controller. Saved source data is dated and read-only.

The optional `.cloud/scenario` file is a local fixture control. Remove the file you created after manual testing. It selects a fixed synthetic log, with no URL, selector or script arguments. The browser uses a disposable home and offline intercepted origins. A check reads at most two pages and twelve distinct events. Partial, stale and unavailable data cannot advance review progress. Home stores one complete snapshot per scope and separate check, view and acknowledgment records under app-private storage. These bounded demo histories have no production retention policy.

### Repeatable verification

Run from the root. For the paired replay use a **fresh** installation with only the provisioned key in the app files directory and no scenario file. Keep `scripts/controller fixture` running. The replay temporarily removes and restores its own reverse mapping. Retain captures only under ignored `.cloud/evidence/`.

```bash
source scripts/env
cargo fmt --manifest-path controller/Cargo.toml --check
cargo test --locked --manifest-path controller/Cargo.toml
scripts/rover
scripts/sources
scripts/replay --fixture
scripts/acceptance --fixture
scripts/headless 'Show my balance.'
scripts/view --check
```

On a clean synthetic API 28 run, `python3 -B sources/walkthrough.py` lays out five sets of named captures with the status and navigation bars excluded. The PR check retains just these fixture panels for seven days. Raw originals, account directories, keys and app data stay outside the artifact.

The source suite includes a broker disconnect and retry. The viewer check covers only the emulator mirror. See [paired tasks](docs/comparison.md), [source decisions](docs/sources.md) and [Sprint 2](https://github.com/dock108dev/intent-os/issues/3). The changed planner and schema require fresh signed-out isolation verification before any separately authorized Mac use. Keep cold offline phone control and inference in [Sprint 3](https://github.com/dock108dev/intent-os/issues/4).

For Android 15 use another fresh disposable environment. Set `export INTENT_API=35` before setup, then boot and install as above. Run `scripts/clearance` to compare the bottom of the composer and controls with the navigation bar and software keyboard. CI runs this separately from the stock API 28 replay.

After either run, restore the stock launcher confirmed by `cmd package query-activities`, remove only the mapping installed by this demo and stop the disposable emulator. The pinned stock images use Launcher3.

```bash
stock=$(scripts/emulator adb shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME |
    tr -d '\r' | awk '/com.android.launcher3\// {print $1}')
test -n "$stock" && scripts/emulator adb shell cmd package set-home-activity "$stock"
scripts/emulator adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
scripts/emulator adb reverse --remove tcp:38761
scripts/emulator stop
```

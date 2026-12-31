# Intent OS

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

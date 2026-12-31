# Sprint 3 · Linux engineering checkpoint

[Owner decision](https://github.com/dock108dev/intent-os/issues/4#issuecomment-8245576224) · [Draft #23](https://github.com/dock108dev/intent-os/pull/23) · [Install in QEMU](VM.md)

**Offline language acceptance is blocked.** Mike’s decision on model, budgets and trust boundary is pending. This checkpoint includes two private **fixture** builds, a build-host inference comparison and independent readbacks. Neither ISO contains a trained model. Never use these images with private information or on physical storage.

## Which image was tested

Code revision [3a8165a](https://github.com/dock108dev/intent-os/commit/3a8165a00f832044a4111c9d32cda9b7155beec1) on merged [767f59b](https://github.com/dock108dev/intent-os/commit/767f59b8a751d5e882b064ebb1b99b9ab24aee74). Subsequent inspection, CI changes and documentation run outside the image. Use that code revision for matching input identity. The builder records Git HEAD, so a later documentation commit also changes the digest.

| Artifact | SHA-256 |
|---|---|
| Ordinary VM, 328654848 bytes | `ebe8653f630076fccf0e57c3ee182fe560f5cbfb0ce14b95b32a9dc0b8938584` |
| Regression VM with test driver | `626499c7d0da779f16e002a4f38553aac134216112ec4685ba847488db53ae30` |
| Installed VM Rust executable, both profiles | `71dffe2bd846d72e795491c4c11e4c28125946c3676a0e9dee294143f315de70` |
| Installed Desktop.class, both profiles | `6c0c8b8b7c1463589e10685f788a180d6feb4d79518feb5771366cbd4093064c` |
| Installed socket filter | `f7170182703c0c893440a035425f9e1dfa8b3d9e8b2736e978a82913bac1dbf7` |

Two ordinary ISO assemblies with the same payload and tools matched with `cmp`. Another machine, fresh dependency resolution and an independent rebuild of all inputs remain unverified. The original T2 Ubuntu image, JRE and JSON jar passed the repository checksums. The local Debian tools came from a verified trixie archive index. The boot media have no authenticated boot chain. Keep checksums and media private.

Debian 13 host, four-CPU quota, 16 GiB RAM, QEMU 10.0.13, no KVM. Each fresh x86-64 q35 guest used two max vCPUs, multithreaded TCG, 4096 MiB, standard VGA, private OVMF 4M variables and one new 1 GiB file-backed virtio disk. No NIC, shared folder, guest agent, forwarded port or account. Only installation attached the read-only CD. Host interaction used the private virtual console, serial output and stopped disk copies. Installation checked the full blank target and compared written extents.

| Elapsed time in seconds | Install through exit | Cold boot to Home | Second cold boot |
|---|---:|---:|---:|
| Rebuilt merged baseline, scripted | 39.92 | 29.40 | 25.88 |
| Ordinary | 32.94 | 24.63 | 21.57 |
| Regression | 42.44 | 22.13 | 23.90 |

Timers start at QEMU launch. Home reports after the frame paints. The regression composer separately reported readiness at 22.32 and 24.15 s. Some runs shared host resources with builds or another VM. TCG translates CPU instructions. These measurements cannot predict Mac performance or isolate the cost of any change.

### Ordinary walkthrough

1. Install and boot using [VM.md](VM.md). Verify the Home rail says **Fixture**. The clean profile has no saved note or pin. The stopped image inspection confirmed no test directory, demo launcher, Android key path in the broker, browser worker marker or Xorg wrapper.
2. Type “how much cash have I got”. Home replies that fixture mode supports only Examples. “show my balance” displays $500.00. This is a failed paraphrase check.
3. Type “remember that i need to finish the ssd cleanup.” Home matches the example and saves its canonical text. Open System to see the build identity. Shut down. The ordinary disk had a 34-byte note and no balance file, pin, reviews or rover. Default funds are implicit until the first debit.
4. Boot again. “show my saved notes” shows the SSD cleanup note. Shut down. Both boots used distinct boot IDs. The note matched the expected 34 bytes including newline using `debugfs`. A private offline partition copy and its restored copy matched byte for byte. The restored copy also yielded the expected note. No restored-system boot was attempted.

### Separate automated regression

`linux/vm/check` ran both boots on `--regression` media and recovered the JVM after abrupt exit. The first boot used 321 MiB idle and 381 MiB at the end of activity, calculated from MemTotal minus MemAvailable. Active CPU was about 61% of both vCPUs combined from /proc/stat deltas, including software rendering and screenshots. The ordinary root used 206004 KiB with 674388 KiB available. Among 40 timed **fixture** replies, the first took 785 ms, the remaining median was 487 ms and the slowest took 2146 ms. This includes restart requests. No continuous peak memory or guest inference measurements are available.

- Yankees went from 1–1 to 3–1 on the fifth-inning two-run double, then 3–2 on a sixth-inning solo homer. Acknowledgment, quiet return, a revised P1 and stale read-only coverage passed.
- Six posts from four fictional accounts grouped as two meetup updates, three trip photos and one recipe. Opening the meetup pair left four unseen. Partial, revoked and complete empty windows remained distinct.
- Both Rover input orders reached B2 east with one move left. Hint, hidden board, stale race, illegal turn, retry, process recovery and reboot passed.
- A/B/C across overlapping pages counted B once. Opening A left B/C. Partial read and Stop preserved progress. Changing the selected recording before acknowledging the frozen window left backdated D unseen. Incomplete pending files did not replace committed state. D was acknowledged on reboot.
- A separate ALSA query verified 30% on the dummy mixer. No battery was available. The pinned note survived process death and reboot. Cancellation left $500, one approved debit yielded $400 and replay failed. The stopped disk showed 40000 fictional cents after activity deletion.

## First decision · #15

The proposed planner is a small supervised English intent classifier, strict literal extraction and a separately validating Rust broker. The proposal assumes a narrow action vocabulary. It cannot provide general conversation. Do not ship the raw classifier. It misread a negated withdrawal and an ambiguous direction.

```bash
source scripts/env
cargo run --release --locked --manifest-path controller/Cargo.toml --example evaluate
```

The build-host [experiment](../controller/examples/evaluate.rs) learns class centroids from 135 original labeled phrases across 20 classes. It downweights features shared between classes, normalizes the vectors and abstains on low similarity or a close runner-up. The evaluation disallows exact training duplicates. Each label has two positive probes. Ten negative probes separately measure abstention. The same author supplied both sets. Reserve new prompts for independent acceptance.

| Native x86-64 host | Serialized bytes | Parse | First classification | Warm p50 / p95 | Right class | Negative abstention |
|---|---:|---:|---:|---:|---:|---:|
| Words | 10639 | 57 µs | 5 µs | 1.4 / 2.4 µs | 36/40 | 4/10 |
| Words and character trigrams | 54140 | 309 µs | 39 µs | 14 / 28 µs | 37/40 | 3/10 |

Times exclude loading from disk, extracting arguments, plan validation, execution, UI and TCG. Warm samples repeat each input 100 times. A single process running both experiments used 0.12 CPU seconds and reported 8448 KiB peak RSS via child resource accounting, including process startup. The scores measure classification alone. Neither run emits effectful plans. The independent Linux broker tests reject mismatched cents, negation, multiple numbers, wrong note text and contradictory turns. They do not prove arbitrary language is safe.

**Recommendation for Mike.** Start with the word model plus independent argument checks and abstention. It missed one additional supported phrase but rejected one more negative, with a smaller asset and lower latency. The test set is too small to establish a general accuracy difference. Require a new end-to-end test set. Use an encoder if the language coverage falls short. A 22M parameter MiniLM encoder at int8 needs roughly 22 MB of raw weights, plus a tokenizer and ONNX Runtime. It could improve semantic matching but still requires calibrated abstention and typed arguments. Qwen2.5-0.5B-Instruct with llama.cpp at 4 bits starts around 250 MB before metadata, cache and runtime. Constrained generation can enforce syntax but still produce the wrong operation. Autoregressive CPU cost and additional native dependencies make it the least attractive first experiment. Neither third-party model was benchmarked. Hugging Face access was denied on this host.

**Provenance.** No external weights, tokenizer, pretrained runtime or model license was imported. The original [training data](../controller/examples/intents.tsv) at this revision hash to `470afeea18f8ffb727eb18ec1fdb85664df001b98b96cdeb547c6a78ab4bc57a`. [Evaluation inputs](../controller/examples/holdout.tsv) hash to `d558450a74acea96720341c64567640cfbb8432faf3c7a4a40df264fc1291c14`. The experiment serializes f64 weights in memory. No separate redistribution grant is asserted. For any future third-party choice verify the exact upstream model revision, conversion and tokenizer hashes and notices, including Apache-2.0 model and MIT runtime terms where applicable. For a local model, bind the asset digest to the trusted binary, reject missing or corrupt weights and never retry through fixtures.

## Security and data flow · #16 and #17

Treat the host, firmware, root, Xorg and active Home user as trusted for **synthetic use only**. The VM grants immediate console access without a lock or password. No encryption protects files from disk readers, snapshots or backups. A same-UID peer can access local state and the X cookie. Xorg still starts as root. The UI and broker share a UID, so this boundary does not isolate a compromised UI. Never use real data.

| Data | Path and retention | Checks and residual exposure |
|---|---|---|
| Prompt and plan | Swing memory → private stdin → Rust → stdout JSON. The planner receives the prompt, never the review cache. | 2048-byte prompt and 16384-byte pipe frame bounds. Unknown fields and invalid sequences fail before effects. No generated shell, script or HTML. Heap memory and host console remain visible. |
| Approval | Random ID, exact cents, creation time and pending state live in one broker. | Explicit decision, 120-second lifetime, single use, replacement and cancellation. Restart drops pending approvals. A fresh approval is a new transaction. |
| Balance | Private integer file, locked parent directory, synced staging file, rename, directory sync and readback. | The real pipe test kills a child before commit and discards the reply after commit. Replay cannot debit twice. An uncertain write instructs the user to check the balance. Power-loss durability on real hardware is untested. |
| Notes and pin | Separate private files, synced staging and atomic replacement. A pinned snapshot duplicates the note. | System → Clear saved activity asks for confirmation. Deleting activity keeps the ledger. Interrupted multi-file deletion can leave a subset. |
| Reviews and Rover | Bundled recordings → bounded Rust validation → plain Swing views. Per-scope revisions and cached data live in reviews. Rover stores session and move receipts. | Only complete fresh synthetic windows advance history. A revoked scope drops its cache. Local disk tampering is outside this trust boundary. |
| Backups, display and logs | No automatic backup service. Root and the host can copy the disk or screen. Regression builds deliberately retain extra files and captures. | Prompt copy left the standard clipboard unchanged. The marker did not appear in serial logs or the current X log. X primary selection, other X clients, kernel crash memory and host captures remain exposed or untested. Core size is zero and JVM attach and crash-file output are disabled. |

UID 1000 runs Home with cleared groups, no new privileges and a 0700 home and state directory. The regression driver tested UID 1001 on each boot. It could not traverse the profile, read the ledger or X cookie, or connect to X. A synthetic marker was still readable in **one unallocated ext4 block** after confirmed deletion. The regression class also includes the marker constant, so an allocated match alone would be inconclusive. Treat deletion as logical only. Discard the entire disposable storage and any copies after review.

### Network observation

The VM feature compiles out the Android listener, account planner and external browser worker. The launcher closes extra descriptors, prevents core dumps and installs an inherited x86-64 seccomp filter. It allows Unix sockets for X, denies other socket families and blocks io_uring setup. The VM has no NIC. Xorg uses `-nolisten tcp`.

```bash
mkdir -p .cloud
cc -static -Os -Wall -Wextra -Werror -o .cloud/confine linux/vm/confine.c
.cloud/confine "$(command -v python3)" linux/tests/confinement.py
cargo test --locked --manifest-path controller/Cargo.toml --features vm --target-dir .cloud/linux/vm-target
python3 -B linux/tests/vm-broker.py .cloud/linux/vm-target/debug/intent
```

Run the same Python test with `.cloud/linux/vm-target/release/intent` after building the VM for the packaged executable. The test caps the broker address space at 32 MiB, tries malformed and oversized inputs, and verifies that hostile recording text remains data. This is a broker pressure test. Model memory and failure behavior remain open.

The probe verified local IPC and denied IPv4, IPv6, packet and netlink sockets in parent and child. A separate Xvfb regression under `strace -ff -e trace=socket,connect` during development counted 14 IPv4, four IPv6 and three netlink attempts, all denied. It included the harness, JVMs and desktop helpers. The guest kernel logged four socket denials per ordinary boot and eight then four on regression boots. Counts include runtime probes. They do not imply payload transmission. Rate limiting, log truncation, system processes outside the Home filter and delegation through allowed Unix sockets limit observation. No complete machine-wide egress claim is justified.

## Owner review and Sprint 4 handoff

1. Mike decides the model, proposed budgets and synthetic-only trust boundary on #4. Keep the current 4 GiB guest and 1 GiB disk for the small classifier. The footprint suggests room on an 8 GB machine, subject to actual model and peak measurements.
2. Still in Sprint 3, integrate the approved runtime, remove fixture planning and scenario controls from acceptance media, test corrupt and missing assets, resource exhaustion, cancellation and failure recovery. Repeat independent ordinary-input qualification on a clean disk including new paraphrases, actual effect readbacks, process death, reboot and approval replay. Recheck network attempts and model data handling. Leave merge and acceptance to Mike.
3. For Sprint 4, resolve authenticated entry, lock behavior, encrypted storage and recovery, backup retention, root display privileges, same-user isolation, authenticated updates and broader traffic observation before private data. Keep connected work under #19 separate. Any Mac validation requires its own authorization.

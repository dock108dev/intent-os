# Sprint 3 · Offline Linux qualification

[Tracker and decision record](https://github.com/dock108dev/intent-os/issues/4) · [Draft #23](https://github.com/dock108dev/intent-os/pull/23) · [Install](VM.md) · [Model](../controller/model/README.md)

**Ready for Mike’s review within the approved synthetic-only VM boundary.** A new profile reached Home on a disconnected disk, handled typed paraphrases and preserved five files across a session restart and second cold boot. The classifier supports a small English vocabulary. The guest has automatic entry, root Xorg and recoverable plaintext. Keep the ISO and evidence private. No physical Mac, real account, battery, private data or connected integration was tested.

## Identity and reproduction

Build [793967cc4570be09dbe6a740d077f45166761872](https://github.com/dock108dev/intent-os/commit/793967cc4570be09dbe6a740d077f45166761872) on merged 767f59b. [Source CI](https://github.com/dock108dev/intent-os/actions/runs/52919570437) passed for Android 28 and 35. The subsequent report, CI checks and host inspection tools are outside both images. Use the exact source commit to rebuild because the builder embeds HEAD. Follow [VM.md](VM.md) with the review branch for the post-build tests.

| Artifact | SHA-256 |
|---|---|
| Ordinary ISO, 328654848 bytes | `7414e93b4cd34ac64cf93b259f8157085f87aee21db6bf5e8cc98c9e108cf80d` |
| Regression ISO, separate driver | `16bba7d41b9135a43a278d9ad8cc101dd1f18035dbb50f23055c4c0fbdd38a62` |
| Ordinary installed broker | `d4423a7dacb8a26bdd2a1e89387bfc4fca8ec16b83a16a97db81a6e040b1f2f2` |
| Regression broker with alternate windows | `fc88ec52493853c5db04c1420a0f9ffb7c924c2e5c4c5b80b64d9544805975b8` |
| Desktop.class, both | `11839e847b8988f62e53de3cb8cbe63c660ad59882e269e770ff2b9e5ffb5901` |
| Word weights, 11917 bytes, both | `415d66726ad93b9b06c12500a7c2c3ea4a1f929dd347386058095e722083e9dc` |
| Socket filter, both | `f7170182703c0c893440a035425f9e1dfa8b3d9e8b2736e978a82913bac1dbf7` |

Two ordinary ISO assemblies matched with cmp on one host using the same freshly generated application payload, verified upstream inputs and cached OS extraction. Re-training with both debug and release trainers matched the packaged asset exactly. No independent cross-host reproducibility claim. The unsigned checksums assume a trusted source and build host.

Debian 13 host, four-CPU quota, 16 GiB RAM, QEMU 10.0.13, no KVM. Each x86-64 q35 guest used two max vCPUs, multithreaded TCG, 4096 MiB, no swap, VGA, private OVMF 4M variables and one new 1 GiB file-backed virtio disk. No NIC, shared folder, guest agent, clipboard integration, forwarded port or account service. The installer verified every target byte was zero, compared written extents and powered off. Only that process had a CD. A fresh QEMU process started each disk boot. Guest root was /dev/vda2 on Ubuntu 24.04 with kernel 7.3.4-2-t2-noble.

## Measurements

Times in seconds from QEMU launch through exit for install and through painted Home for boot. The merged baseline was rebuilt and tested before implementation. Host load varied, including concurrent builds and VMs. TCG translates instructions and the VM uses software drawing.

| Profile | Install | First boot | Second boot |
|---|---:|---:|---:|
| Merged fixture baseline, scripted | 39.92 | 29.40 | 25.88 |
| Ordinary local inference | 40.43 | 33.58 | 30.85 |
| Separate regression | 40.98 | 35.63 | 31.85 |

| Ordinary guest metric | First boot including restart | Second boot |
|---|---:|---:|
| Model verification and load | 17.620 ms, restart 7.912 ms | 16.997 ms |
| Planning first / subsequent median | 7.280 / 0.430 ms | 6.667 / 0.459 ms |
| Visible first / subsequent median | 486 / 209 ms | 609 / 153 ms |
| Slowest visible response | 800 ms | 791 ms |
| Broker high water observed on requests | 2384 KiB | 2436 KiB |
| Sampled guest peak | 357688 KiB | 338704 KiB |
| Guest CPU busy, including startup and reading time | 25.1% | 32.8% |
| Root used / available | 205976 / 674416 KiB | 206100 / 674292 KiB |

Home times cover dispatch through Swing paint and toolkit sync, excluding typing and reading. Boot one had 24 proposals and two decision responses. Boot two had nine proposals. The first boot includes a 12.13 s supervisor recovery between exit and ready. On the native host the same release broker took 247 µs to load, 2.36 ms through the first balance response including process creation, then 42.5 µs median and 76.7 µs p95 over 100 repeated pipe exchanges without the UI.

Guest memory is MemTotal minus MemAvailable sampled roughly once a second. Brief spikes may be missed. Broker VmHWM excludes the JVM and other children. The instrumented regression captured 308 MiB after three seconds idle and 376 MiB after activity, with a sampled peak of 383 MiB. Busy ticks over total from /proc/stat, excluding idle and I/O wait, gave 13.0% idle and 66.6% during 49.64 seconds of scripted activity including screenshots.

**Budget check.** All observed Home starts ≤60 s, model starts ≤2 s, first responses ≤5 s and warm medians ≤2 s. The asset is under 2 MiB, observed planner RSS under 64 MiB, guest activity under 1 GiB, sampled peaks under 2 GiB and free disk above 200 MiB. The small VM workload leaves room on an 8 GB machine by capacity. Mac boot, drivers, desktop load, energy use and hardware responsiveness remain unknown.

## Ordinary walkthrough

Use a fresh `linux/vm/run install trial`, then `linux/vm/run boot trial`. The demonstration used the virtual keyboard, pointer and framebuffer via a private QEMU console. No guest shell, injected test class, external planner or automated regression driver participated. Stopped-disk inspection used copies with debugfs. This is independent effect verification by the implementer. A second human evaluator has yet to sign off.

1. At **Word model · Offline**, type “please jot down pack the indigo lantern”, then “build my dashboard please”. Pin the snapshot. Ask “set the speaker volume to 32 percent please”. System runs a separate amixer query and showed 32%. The battery was unavailable.
2. Ask “please withdraw 23.45 dollars”. Cancel and ask “check my available balance please”. Observe $500.00. “do not withdraw 30 dollars” was refused. Ask for the original amount again, approve once and verify $476.55.
3. “fetch the latest yankees score” explained the offline limit. “give me the yankees highlights” showed the two scoring plays in saved data. “what have friends posted recently” opened the start choice. Resume the rover puzzle. Rotate right on the board, then ask “hide my rover board”, “go ahead one square” and “show the rover board please”. Observe B2 east with one move left.
4. Ask for the posts again. Select **Since 6:30 PM**. Open the two meetup updates, then request the posts again. Three trip photos and a recipe remain.
5. Ask “can you take out $4.10”. Leave it unapproved and choose **System → Restart Home**. This kills the broker and exits the JVM. Check cash, notes and “retry my last step please”. The balance stayed $476.55, the note and pin remained, and retry spent no move. Leave “withdraw 9 dollars” unapproved. Shut down via System.
6. Run `linux/vm/inspect trial --story` and retain its hashes. Boot the same disk again. “how much cash have i got?” now yielded $476.55. “bring up my memos please” showed the note. “bring back that board” restored B2 east, an illegal clockwise turn spent nothing, and four posts remained. “please change my audio to 46%” and System both showed 46%. An ambiguous two-amount withdrawal and software installation were refused. The final balance stayed $476.55. Shut down and repeat the inspection.

Distinct boot IDs began 0860f608 and ce5ee70e. The 24-byte note including newline, 85-byte pin, 2140-byte review store, 210-byte Rover receipts and five-byte ledger matched byte for byte between shutdowns. Independent reads showed 47655 cents, M1/M2 viewed once and exactly right then forward. Each state file had mode 0600. The installed broker and weights matched the build output. A copied and restored partition also matched and disclosed the note. No backup service or restored boot was tested.

## Separate automated regression

The instrumented image ran `linux/vm/check` through two disk boots and a forced JVM halt with incomplete staging files. The broker uses the same learned model with additional synthetic coverage controls. The automated suite recovered 19 screenshots and checked the installed executable and Home class. Neither this image nor the older fixture baseline supplies ordinary acceptance evidence.

- Yankees went from 1–1 to 3–1 on the fifth-inning two-run double, then 3–2 on a sixth-inning solo homer. Acknowledgment, quiet return, a revised P1 and stale read-only coverage passed.
- Six posts from four fictional accounts grouped as two meetup updates, three trip photos and one recipe. Opening the meetup pair left four unseen. Partial, revoked and complete empty windows remained distinct.
- Both Rover input orders reached B2 east with one move left. Hint, hidden board, stale race, illegal turn, retry, process recovery and reboot passed.
- A/B/C across overlapping pages counted B once. Opening A left B/C. Partial read and Stop preserved progress. Changing the selected recording before acknowledging the frozen window left backdated D unseen. Incomplete pending files did not replace committed state. D was acknowledged on reboot.
- A separate ALSA query verified 30% on the dummy mixer. No battery was available. The pinned note survived process death and reboot. Cancellation left $500, one approved debit yielded $400 and replay failed. The stopped disk showed 40000 fictional cents after activity deletion.

## Language choice and validation · #15

Mike approved the word classifier, budgets and synthetic-only boundary on #4. The trained weights select a class. Deterministic code extracts literal arguments and constructs a typed proposal. The broker checks it separately. The installed labeler has no exact-prompt lookup, generated program, external runtime or fixture planner.

```bash
source scripts/env
cargo run --release --locked --manifest-path controller/Cargo.toml --example evaluate
```

The build-host [experiment](../controller/examples/evaluate.rs) learns class centroids from 135 original labeled phrases across 20 classes. It downweights features shared between classes, normalizes the vectors and abstains on low similarity or a close runner-up. The evaluation disallows exact training duplicates. Each label has two positive probes. Ten negative probes separately measure abstention. The same author supplied both sets. These results describe the initial model selection experiment.

| Native x86-64 host | Serialized bytes | Parse | First classification | Warm p50 / p95 | Right class | Negative abstention |
|---|---:|---:|---:|---:|---:|---:|
| Words | 10639 | 57 µs | 5 µs | 1.4 / 2.4 µs | 36/40 | 4/10 |
| Words and character trigrams | 54140 | 309 µs | 39 µs | 14 / 28 µs | 37/40 | 3/10 |

Times exclude loading from disk, extracting arguments, plan validation, execution, UI and TCG. Warm samples repeat each input 100 times. A single process running both experiments used 0.12 CPU seconds and reported 8448 KiB peak RSS via child resource accounting, including process startup. The scores measure classification alone. Neither run emits effectful plans. The independent Linux broker tests reject mismatched cents, negation, multiple numbers, wrong note text and contradictory turns. They do not prove arbitrary language is safe.

The word model missed one more positive but declined one more negative than the larger trigram version. Neither raw classifier safely handles negation. A 22M parameter MiniLM encoder at int8 needs roughly 22 MB of raw weights plus tokenization and ONNX Runtime. It could improve semantic coverage but still needs abstention and slot checks. Qwen2.5-0.5B-Instruct at four bits with llama.cpp starts around 250 MB before metadata, cache and runtime. Constrained output can still select an incorrect operation. Neither third-party candidate was benchmarked. The original comparison and licensing considerations are on [#4](https://github.com/dock108dev/intent-os/issues/4#issuecomment-8245576224).

The [packaged asset and provenance](../controller/model/README.md) use 246 original samples across 20 classes with no external pretrained weights or additional redistribution grant. The following tests run through the packaged release binary on the host. They check actual arguments and reply shapes, including cents, exact note bodies and percentages.

| Probe set | Correct supported | Abstentions | Negative refusals |
|---|---:|---:|---:|
| Development | 38/40 | notes and resume | 10/10 |
| [Post-freeze qualification](tests/qualification.tsv) | 39/40 | “please turn my rover left” | 10/10 |

The second set was written after freezing the model. Exact training and development duplicates are excluded. It cleared the 90% supported threshold with no observed unsafe effect. Both sheets are small and author-written. They measure this domain and include familiar words. The 40-prompt score is a broker result. Only the ordinary walkthrough subset was exercised through Home. Use new prompts in future evaluations. Unknown vocabulary and multi-intent English remain weak spots.

## Security and data flow · #16 and #17

Treat the host, firmware, root, Xorg and active Home user as trusted for **synthetic use only**. The VM grants immediate console access without a lock or password. No encryption protects files from disk readers, snapshots or backups. A same-UID peer can access local state and the X cookie. Xorg still starts as root. The UI and broker share a UID, so this boundary does not isolate a compromised UI. Never use real data.

| Data | Path and retention | Checks and residual exposure |
|---|---|---|
| Prompt and plan | Swing memory → private stdin → Rust → stdout JSON. The planner receives the prompt, never the review cache. | 2048-byte prompt and 16384-byte pipe frame bounds. Unknown fields and invalid sequences fail before effects. No generated shell, script or HTML. Heap memory and host console remain visible. |
| Approval | Random ID, exact cents, creation time and pending state live in one broker. | Explicit decision, 120-second lifetime, single use, replacement and cancellation. Restart drops pending approvals. A fresh approval is a new transaction. |
| Balance | Private integer file, locked parent directory, synced staging file, rename, directory sync and readback. | The pipe test kills a child before commit and discards the reply after commit. Replay cannot debit twice. An uncertain write instructs the user to check the balance. Power-loss durability on real hardware is untested. |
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

Run the same Python test on `.cloud/linux/vm-target/release/intent` immediately after building the ordinary image. It uses a temporary synthetic directory and 32 MiB address-space limit. Missing, empty, truncated, altered and oversized weights all refused three requests each. Restoring known bytes and restarting recovered. A separate fresh installation with only its weights removed also reached Home and refused a known example and note creation. Its stopped state directory contained only the session lock. Whole-machine OOM recovery was not exercised.

Both default and VM broker suites rejected 15 unsafe structured plans and malformed JSON. The release binary also refused malformed frames, oversized input and 11 additional ambiguous or unsupported prompts. A cached instruction to withdraw money was returned as data with no ledger. The approval tests replaced a pending request, cancelled and replayed decisions, killed before approval and killed after ledger rename without reading the reply. The replacement process rejected both stale IDs. The 120-second timeout uses a simulated elapsed interval in the Rust test. In the ordinary boot test an unapproved request disappeared across power-off, with no approval file or debit. No test API was added to inject an old ID into the booted guest.

The probe verified local IPC and denied IPv4, IPv6, packet and netlink sockets in parent and child. Host `strace -f -e trace=socket,connect` over the confined release-broker test and its children saw zero socket or connect calls. An earlier wider development Xvfb trace counted 14 IPv4, four IPv6 and three netlink attempts, all denied. It included the harness, JVMs and helpers. In the ordinary guest the kernel logged **eight** denied socket creations on the boot with a Home restart and **four** on the second. The regression guest likewise logged eight and four. These are denied attempts, including possible runtime probes. The counts cannot identify payloads or individual processes. Audit rate limits, log truncation, system processes outside the filter and delegation over allowed Unix sockets limit observation. No complete machine-wide egress claim is justified.

The ordinary installed manifest had three standard synthetic windows. The VM build excluded the browser adapter, scenario launcher, Android transport, account provider and test classes. Inspection checked known paths and binary markers. The bundled general-purpose JRE and base OS still contain utilities and libraries. No service exposure or comprehensive dependency audit is implied.

## Owner review and Sprint 4 handoff

- Mike owns merge and sprint acceptance. Review the ordinary ISO, language limits, security exceptions and private evidence before deciding. No physical or distribution authorization is implied.
- Before real data, design authenticated entry and lock, protected storage and backup recovery, deletion policy, reduced display privileges, stronger broker isolation and signed updates. Extend egress observation to system services and test under memory exhaustion.
- Expand evaluation with independent speakers, compound requests, negation and ambiguous units. Retain literal argument checks and safe refusals. Profile target hardware only after separate approval. Keep connected work under #19 separate.

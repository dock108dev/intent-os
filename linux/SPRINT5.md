# Sprint 5 · Check a fictional withdrawal outside Home

[Tracker #32](https://github.com/dock108dev/intent-os/issues/32) · [Draft #37](https://github.com/dock108dev/intent-os/pull/37) · [Security #17](https://github.com/dock108dev/intent-os/issues/17) · [Installation, controls and recovery](VM.md)

Private lab candidate for disposable disconnected x86-64 UEFI VMs. Use only invented data. Mike owns review, acceptance, closure and merge. No hardware, real accounts, distribution, signing or deployment.

## Build and comparison

The ordinary image embeds **c3c534901f17cbb49158f16c2cc37c223d196e31**. Follow [the build guide](VM.md#build-a-candidate-from-source) at that revision. A later checkout changes the embedded identity. I built twice from the same prepared inputs on one host, checked the pinned inputs and compared all bytes. Independent cross-host reproduction is open.

| Input or output | SHA-256 |
|---|---|
| Ordinary ISO, 329746432 bytes | `be9a754d864bcd888a3eb921f17586176cff4c9f8938ec18c671884919428fda` |
| VM Rust executable | `46c4d0c0aa838fb35f73922962ccd35f5b632dc99d899dcc3ecc4718793947e6` |
| Desktop.class | `01a68cc3c1d9014a3f7fe46d5187dc4e7a5370ceae56c356817db682f0c6a120` |
| Word model | `415d66726ad93b9b06c12500a7c2c3ea4a1f929dd347386058095e722083e9dc` |

I operated QEMU through its local monitor, supplying keyboard and pointer input and reading the virtual display and serial timings. All laptop functions ran inside the guest. I ran the separate native component tests. No independent speaker or second operator participated. CI covers the host checks.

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

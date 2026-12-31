# Intent OS

Work from the repository root on a scoped branch off current main. Keep one sprint tracker and one linked draft PR. Mike owns acceptance, issue closure and merge.

Intent OS is a Unix operating system for laptops. Use only isolated x86-64 UEFI VMs and synthetic data. Never pass through credentials, host disks, networking or other host services. Keep local tools, VM disks, evidence and build products under ignored `.cloud/`.

Rust owns offline planning, whole-plan validation, literal argument checks and the fictional ledger. Treat proposals, browser output and cached data as untrusted. Home owns the native interface and local effects. Keep regression controls off ordinary installations.

Read [the VM instructions](linux/VM.md). Run `scripts/setup`, source `scripts/env` and use the native checks in [CI](.github/workflows/check.yml). Verify affected paths with disposable state. Distinguish desktop tests, instrumented boots and independent ordinary disk readbacks. Keep the model and its held-out data separate.

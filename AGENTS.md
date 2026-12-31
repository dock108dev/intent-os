# Intent OS

- Work from the repository root on a scoped branch off main. Keep one sprint issue and a linked draft PR. Leave merge and sprint acceptance to the owner.
- Sprint 1 targets only the disposable cloud Android emulator. Use scripts/env and the explicit emulator serial. Keep SDK, keys, account home, ledger and evidence under ignored .cloud/. Never pass through task credentials or expose bridge/ADB ports.
- Rust owns planning, the closed capability vocabulary, validation and fictional ledger approval. Android owns device effects, private notes and typed views. Keep model output untrusted. No generated code, shell tools or financial integrations.
- Run scripts/setup and scripts/build. Source scripts/env for cargo test --locked --manifest-path controller/Cargo.toml. Run scripts/acceptance --fixture for emulator changes on a disposable fixture instance. Review actual Android readbacks, including cancellation, before reporting. Identify fixture and authorized Codex results separately.

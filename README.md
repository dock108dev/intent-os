# Intent OS

Intent OS boots a minimal Debian 13 system into Intent Home after local unlock. Type a request into Intent Home, then use the keyboard or pointer to review the result. A local Rust broker runs a [small English classifier](controller/model/README.md), validates the entire proposed action sequence and checks the arguments before effects.

[MacBook Pro USB trial](linux/MAC.md) · [Sprint 10](https://github.com/dock108dev/intent-os/issues/58) · [Install in a disconnected VM](linux/VM.md) · [Sprint 9](linux/SPRINT9.md) · [Tracker](https://github.com/dock108dev/intent-os/issues/55) · [Security findings](https://github.com/dock108dev/intent-os/issues/17)

The experimental USB image targets the 2018 Intel MacBookPro15,2. Start with the non-destructive trial. No physical installation is qualified. For development use fresh disposable x86-64 UEFI VMs and invented data only. [Sprint 5](linux/SPRINT5.md) requires local enrollment. Keep the recovery medium offline. Use **Lock now** or **Ctrl+L** before leaving the console. Five minutes of inactivity also ends the session and seals the encrypted profile.

**Missing restore confirmation?** [Check the disk before opening Home](linux/VM.md#check-an-interrupted-restore). The [Sprint 8 candidate](linux/SPRINT8-FOLLOWUP.md) compares saved work privately and explains the next safe action. Keep the private comparison reference apart from the backup and its key. A match identifies one export. Later activity may exist.

## Try Home

- Select **Codex CLI** or press **Ctrl+K** to open the private console. The disconnected VM shows the installed CLI version. The [owner candidate](linux/SPRINT9.md) offers ChatGPT device sign-in during first setup when connected. The Home text box still uses the local classifier.

- Ask “please jot down pack the indigo lantern”, then “build my dashboard please”. Pin the snapshot and reopen it from Home.
- Ask for Yankees highlights or recent posts. The dated stories are synthetic. Open the meetup pair, choose Done and ask again for the four remaining posts. Mark caught up applies only to the displayed revisions.
- Resume the Rover puzzle, rotate right, hide the board and ask to move forward one tile. Reopen at B2 facing east with one move left.
- Request a fictional withdrawal of $12.34. Press **F12** yourself to compare the request ID, account and amounts on System Review. Enter cancels. To approve once within two minutes, press A, type the two digits shown on that console, then press Y. Release between presses. Use F12 again for the last receipt, including after a lost reply.

## Build and check

Follow [host prerequisites and reproduction](linux/VM.md). Run `scripts/setup` for Rust 1.88, then `source scripts/env`. The [native checks](.github/workflows/check.yml) cover Linux Home, the broker, offline fixtures and the model. Development scenes are described in [the Linux guide](linux/README.md).

[Installed baseline](linux/RESULTS.md) · [Sprint 3 qualification](linux/SPRINT3.md) · [Paired tasks](docs/comparison.md) · [Source decisions](docs/sources.md)

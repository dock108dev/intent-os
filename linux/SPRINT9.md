# Sprint 9 · Debian, Codex and the runner trial

[Tracker #55](https://github.com/dock108dev/intent-os/issues/55) · [Draft #56](https://github.com/dock108dev/intent-os/pull/56) · [Installation and recovery](VM.md)

## Choose the image

Both images install a small Debian 13 system in a fresh 1 GiB x86-64 UEFI virtual disk. It boots into Intent Home after local unlock. The guest has a fixed set of programs and drivers, a BusyBox init, Xorg, the Home JRE and the Rust broker. There is no general desktop, package manager or hardware installer. The separate T2 Ubuntu live USB is historical.

Build the ordinary image with the [VM guide](VM.md#build-a-candidate-from-source). For a first-run walkthrough, build the owner candidate from the same prepared inputs. Use new names and invented local passphrases. The launcher keeps both images disconnected. Do not share a signed-in disk or reuse developer credentials.

```sh
umask 077
mkdir -p .cloud/media
linux/vm/image --owner
(cd .cloud/linux && sha256sum -c intent-owner.iso.sha256)
linux/vm/run install owner-test --owner-image
linux/vm/run enroll owner-test --key-disk .cloud/media/owner-test.raw
linux/vm/run boot owner-test
```

Enrollment creates the encrypted profile and recovery disk. Detach recovery media before the first normal boot. The owner image opens Codex setup on that first unlock. Without connectivity, press Enter to continue to Home. Ctrl+L ends setup and seals the profile. If interrupted, setup returns on the next unlock. Once through setup, later unlocks open Home directly. The ordinary lab image skips account setup entirely.

The VM builder checks each Debian package against [the lock file](vm/debian.lock). Hashes come from the amd64 Packages index in the signed Debian 13.8 trixie release. Its compressed index SHA-256 is `be3d7d96a040eda0505c1808cccc67f183bbc05dff0842c50f88e6c396557412`. Revalidate the archive signatures, index and package hashes together when updating. The kernel, its module dependencies and userspace come from these packages. Static BusyBox and GRUB come from the build host. The [preparation script](vm/prepare) pins the official Linux x64 Codex CLI 0.180.0 archive separately. Use fresh inputs for changes to either pin set.

## Private account setup

Live sign-in needs an owner-controlled environment with isolated Internet egress. Development VMs have no NIC. The owner build includes a virtio network driver and expects a dedicated eth0 with IPv4 DHCP, gateway and DNS. It brings up the link only for the private console and takes it down afterwards. A lease alone does not establish connectivity. No host network, shared disk, developer session or credentials are passed through by the launcher.

In a qualified connected installation, type **yes** at the first sign-in prompt and follow the official device authorization instructions privately. Keep device codes and links off recordings, chat and issue threads. Setup checks for ChatGPT authentication before reporting success. A successful model response is a separate test. Skipping or failing sign-in leaves local features available.

- Use **Ctrl+K → Open private console** to sign in later or launch Codex. Enter opens the CLI, **R** sends the [first runner request](vm/runner-request), and **L** signs out of a recognized session. Ctrl+L and the five-minute input timeout lock the machine. Exit returns to unlock.
- Home's text field stays local. It never forwards a draft to the CLI. Home and the offline broker exit before the console runs. The CLI uses a separate user, a cleared environment, an encrypted private home and the CLI workspace sandbox with on-request approval. No automatic API key fallback is configured. Review commands before granting wider access.
- Home activity backups exclude the assistant directory. **Clear saved activity** only clears the listed Home data. It does not sign out of Codex. A VM host with access to the console or memory must be trusted.

## First assignment

The [four targets](vm/runner-repositories) belong to a personal GitHub account. Each needs its own registration. All four are public. Run untrusted code only in a fresh, single-use worker with no access to the Home disk, private networks, cloud metadata, host sockets or account material. A label routes jobs and cannot restrict which workflows may claim a runner. Review repository Actions policy and eligible workflows before exposing any worker. A successful job cannot establish isolation by itself.

### Disconnected development checks

Run `python3 -B linux/tests/sprint9.py` after setup. It uses a fake CLI and synthetic paths to exercise account decisions, cancellation, routing and smoke-job refusals. After VM preparation, run `linux/tests/runner-vm` as an ordinary user. It checks pinned downloads and boots a separate diskless UEFI guest with no NIC. The guest runs the official GitHub runner listener's version command and executes the manual workflow's shell body as an unprivileged user with a synthetic job ID. It repeats with a mismatched worker name and expects refusal. The local shell supplies those variables. GitHub neither schedules nor observes this check.

### Live acceptance still required

1. In a private owner installation, verify a fresh ChatGPT device sign-in, one genuine response, relock and resume. Confirm sign-out and retry. Keep all account details private.
2. Use **R** to start the request in Codex. The target list is context for the agent. A prompt grants no GitHub permissions and provisions no workers.
3. Start with `dock108dev/intent-os`. After owner review and the [manual workflow](../.github/workflows/runner-trial.yml) reaching the default branch, use a disposable Linux x64 worker registered for that repository only. It needs the normal self-hosted, Linux and X64 labels plus `intent-s9`. Use an unpredictable `intent-s9-` name followed by 16 lowercase hex characters. Keep registration credentials outside Home and the job environment.
4. As repository owner, dispatch **Intent OS runner trial** on main with the exact assigned worker name. It has no checkout or requested token permissions. Compare the run ID and assigned runner in GitHub with the independent provisioning record. Verify the worker is removed and its disk destroyed on success, cancellation, timeout or unexpected assignment.
5. Qualify separate workers for `dock108-engineering`, `predict` and `game-store-sim` under their own policies. Leave their workflows unchanged until individually authorized. Do not enable automatic routing of pull requests to these workers.

## Candidate and evidence

The guest build revision is [cd1c4e9](https://github.com/dock108dev/intent-os/commit/cd1c4e988f3692421742b8eca50243697aab3d0a). Compare the matching image digest through a trusted channel. These values identify private artifacts built in one environment. Source identifiers and host tool versions affect the resulting hashes.

| Image | SHA-256 |
|---|---|
| Ordinary VM | `eaebd8abccdf58ca30cf3e161bd60054444af597a77d3333e1f5f05d71218d6d` |
| Owner candidate | `c08db1f8d377eef0de80a83a2690d6c9d0d3863e6354b66a1ffb8dcc1d2f6408` |

The isolated worker check loaded GitHub Actions Runner 2.339.1. The supplied Bash step wrote and read back a synthetic ID as UID 1001 and refused a mismatched name. No listener connected, no repository received access and no external job was dispatched. Tests of successful login and account-based routing used a stand-in CLI. Live authentication, model availability, unrestricted-duration use, network policy, actual runner isolation and teardown remain unverified.

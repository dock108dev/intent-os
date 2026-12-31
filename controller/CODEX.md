# Personal Codex provider

Use the [official CLI](https://github.com/openai/codex#using-codex-with-your-chatgpt-plan) for a single structured planning turn. This avoids a persistent server or a second app registration. The CLI supports [device login](https://github.com/openai/codex/blob/main/codex-rs/cli/src/login.rs) and [noninteractive execution](https://developers.openai.com/codex/noninteractive). The account must have Codex access, available usage and permission for device sign-in. This uses the owner's plan limits. No API key fallback or automatic purchase is configured.

## Enable only after owner approval

1. On a private, single-user Cloud instance, a source configuration editor can add `auth.openai.com` and `chatgpt.com` under Internet access for this chat. Use **Apply to this chat**. If the published policy prevents that, request a reviewed private environment with these destinations. Keep the managed proxy and TLS checks. No inbound port is needed.
2. In a **private Cloud terminal**, from the repository root, run the following. Complete the CLI's device confirmation yourself. Never paste a code, link, token or credentials into chat. If device authorization is disabled, check ChatGPT security settings and workspace policy with the owner.

```bash
export INTENT_CODEX_HOME="$PWD/.cloud/provider/account"
mkdir -p -m 700 "$INTENT_CODEX_HOME"
intent_login() (
    cd "$INTENT_CODEX_HOME" || exit 1
    env -i PATH=/usr/bin:/bin HOME="$PWD" CODEX_HOME="$PWD" \
        HTTPS_PROXY="$HTTPS_PROXY" HTTP_PROXY="$HTTP_PROXY" NO_PROXY="$NO_PROXY" \
        /opt/codex/bin/codex "$@"
)
intent_login login --device-auth
intent_login login status
```

3. Verify **Logged in using ChatGPT**. Keep the dedicated account directory private. Never copy it, publish it in an environment snapshot or reuse the engineering task's home. Stop the fixture controller and run `scripts/controller codex` in the same terminal. Try two different phrasings of the battery and volume request. Verify Android readbacks and the Codex provider label. Stop the controller and run `intent_login logout` when finished.

## Boundaries and evidence

The Cloud adapter expects Linux, Bubblewrap with unprivileged user namespaces, GNU timeout and a static CLI at `/opt/codex/bin/codex`. It mounts an empty working directory, dedicated login home, output schema, DNS and CA files. The CLI shares the host network for service access. The model has no shell, ADB binary, checkout, plugin configuration or task credentials. The request goes to Codex on stdin. A read-only, ephemeral turn proposes typed actions. The broker must still reject invalid results, enforce approvals and verify outcomes. Cancellation may discard a turn already sent to the service.

On the initial Cloud VM, CLI `0.172.0-alpha.2` recognized the flags and the isolated home reported signed out. The proxy denied CONNECT with HTTP 403 for both runtime hosts and the developer docs. The owner account, service-side schema acceptance, usage limits and live Android turn remain unverified. Recheck isolation without an account using `source scripts/env` then `cargo test --locked --manifest-path controller/Cargo.toml signed_out_in_isolated_home -- --ignored`.

## Local Apple silicon verification for #6

The macOS controller uses Docker Desktop on the local Unix socket. The Linux branch still uses Bubblewrap. Use a private single-user machine with the Apple developer tools, Python 3, Rust and Docker Desktop running. The recorder uses the pinned amd64 Python image below under emulation. Only the offline test needs it. It never receives the persistent volume.

From the checkout root, before signing in, prepare the image once and run verification. Skip the pull when the pinned recorder image is already present.

```bash
docker pull --platform linux/amd64 python@sha256:9d944bbbe74e157fd2489f44c5217fdf29c5edde90a11f1a99626570ae0ce193
scripts/codex-mac setup
cargo build --locked --manifest-path controller/Cargo.toml
cargo test --locked --manifest-path controller/Cargo.toml
cargo test --locked --manifest-path controller/Cargo.toml verify_mac_runtime -- --ignored --nocapture
export INTENT_CODEX_HOME="$PWD/.cloud/provider/account"
scripts/codex-mac "$INTENT_CODEX_HOME" login status
```

Expect a nonzero exit and `Not logged in` on that final check. With the AVD bridge already provisioned, `scripts/controller codex` should make Home show the dedicated sign-in message. An unavailable runtime indicates a separate setup, isolation or Docker failure. Never switch a failed Codex turn to fixture mode.

The host directory must be canonical, owned by the current user and mode 0700. Its mode 0600 manifest pins the local image and dedicated volume. The actual CLI home lives at `/state/.cloud/provider/account` inside that volume, owned by UID 10001 with mode 0700. Treat Docker administration and backups as privileged. Do not publish or export the volume. Preserve the binding across restarts. No project, user home, Docker socket, shell, code host or ADB is mounted into the CLI container. Status runs without networking. The live CLI would use Docker bridge networking with no published ports. This does not provide a destination allowlist.

Setup checks the official Linux ARM64 CLI 0.180.0 binary by SHA-256. It derives a one-model catalog from the bundled default, removes tool registrations and disables the shell. A signed-out recorder receives the Rust planner arguments with a synthetic local endpoint on an isolated loopback interface. The control omits the restricted catalog and must expose nested tools. The restricted runs must send only messages, zero tools and the exact strict schema. The broker accepts a synthetic device status action and rejects a synthetic shell action. The recorder is never selected by the running controller. Rebuild and reverify after changing the CLI, schema or catalog. Reverify adapter and planner changes before use. This test requires a signed-out account.

**Owner checkpoint.** Stop here unless the owner separately approves account use. The private terminal entry points for that later step are `scripts/codex-mac owner-login` (official device sign-in) and `scripts/codex-mac owner-logout`. Keep codes, URLs and account information out of chat, logs and screenshots. The broker never initiates sign-in. The test does not establish authenticated model availability, usage, service acceptance of the schema or live device effects.

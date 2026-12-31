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

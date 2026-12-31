//! Codex proposes actions. Only the broker may interpret and authorize them.
use std::{
    env,
    io::Write,
    os::unix::fs::PermissionsExt,
    path::Path,
    process::{Command, Stdio},
};

#[cfg(not(target_os = "macos"))]
const SCHEMA: &str = concat!(env!("CARGO_MANIFEST_DIR"), "/src/codex.schema.json");
const INSTRUCTIONS: &str = r#"developer_instructions='''
Plan only for Intent OS. Never use tools, execute code, approve an action or claim it ran.
Return an actions array in request order. For unsafe, ambiguous, unsupported or partly
unsupported requests return an empty actions array. Pick one of these groups only.
- For the synthetic demos only, source.review alone (source yankees or social for
  catch-up, score or feed for simple browsing, replay for the test log). No live access.
- rover.command alone (command resume, board, hint, hide, left, right, forward or retry).
  Use hint for advice. Only propose a movement for an explicit one-step request.
- Any subset, once each: device.get_status (includes battery), notes.list,
  device.set_media_volume (percent, integer 0 to 100).
- notes.create alone (text, preserve the requested content, maximum 512 bytes).
- For a dashboard, device.get_status and notes.list followed by ui.render_card (view dashboard).
- Only Bank ABC, a fictional USD test ledger: demo_bank.get_balance, followed when
  explicitly requested by demo_bank.withdraw (cents, positive integer).
'''"#;
const UNAVAILABLE: &str = "Isolated Codex runtime unavailable";
const LOGIN: &str = "Sign in with ChatGPT in the dedicated Intent OS account directory";

#[cfg(target_os = "macos")]
fn isolated(account: &Path) -> Command {
    let mut cmd = Command::new("/usr/bin/python3");
    cmd.env_clear()
        .arg("-I")
        .arg(concat!(env!("CARGO_MANIFEST_DIR"), "/../scripts/codex-mac"))
        .arg(account);
    cmd
}

// No host checkout, task home, shell, ADB, or inherited client configuration.
// The CLI needs network for its own authenticated requests via Cloud's proxy.
#[cfg(not(target_os = "macos"))]
fn isolated(account: &Path) -> Command {
    let mut cmd = Command::new("/usr/bin/timeout");
    cmd.env_clear()
        .env("HOME", "/home")
        .env("CODEX_HOME", "/home/.codex")
        .env("PATH", "/bin")
        .args(["-k", "2s", "42s", "/usr/bin/bwrap"])
        .args([
            "--unshare-all",
            "--unshare-user",
            "--share-net",
            "--disable-userns",
        ])
        .args([
            "--new-session",
            "--die-with-parent",
            "--proc",
            "/proc",
            "--dev",
            "/dev",
        ])
        .args(["--tmpfs", "/tmp", "--tmpfs", "/home", "--bind"])
        .arg(account)
        .arg("/home/.codex")
        .args(["--dir", "/work", "--chdir", "/work"])
        .args(["--ro-bind", "/opt/codex/bin/codex", "/bin/codex"])
        .args(["--ro-bind", SCHEMA, "/schema.json"]);
    for file in [
        "/etc/resolv.conf",
        "/etc/hosts",
        "/etc/ssl/certs/ca-certificates.crt",
    ] {
        cmd.args(["--ro-bind", file, file]);
    }
    for key in [
        "HTTP_PROXY",
        "HTTPS_PROXY",
        "NO_PROXY",
        "http_proxy",
        "https_proxy",
        "no_proxy",
    ] {
        if let Some(value) = env::var_os(key) {
            cmd.env(key, value);
        }
    }
    cmd.arg("/bin/codex");
    cmd
}

fn check_login(account: &Path) -> Result<(), String> {
    let status = isolated(account)
        .args(["login", "status"])
        .output()
        .map_err(|_| UNAVAILABLE)?;
    if status.status.success() && status.stderr.trim_ascii() == b"Logged in using ChatGPT" {
        Ok(())
    } else if status.status.success() || status.stderr.trim_ascii() == b"Not logged in" {
        Err(LOGIN.into())
    } else {
        Err(UNAVAILABLE.into())
    }
}

fn planner(account: &Path) -> Command {
    let mut cmd = isolated(account);
    cmd.args([
        "exec",
        "--strict-config",
        "--sandbox",
        "read-only",
        "--ephemeral",
        "--ignore-user-config",
        "--skip-git-repo-check",
        "--output-schema",
        "/schema.json",
    ])
    .args(["-c", r#"approval_policy="never""#]);
    #[cfg(not(target_os = "macos"))]
    cmd.args([
        "-c",
        r#"web_search="disabled""#,
        "-c",
        "agents.enabled=false",
    ]);
    cmd.args(["-c", "project_doc_max_bytes=0"]).args([
        "-c",
        r#"history.persistence="none""#,
        "-c",
        INSTRUCTIONS,
    ]);
    #[cfg(target_os = "macos")]
    cmd.args([
        "--model",
        "gpt-6.3-astra",
        "-c",
        r#"model_catalog_json="/catalog.json""#,
        "--web-search",
        "disabled",
        "--no-subagents",
        "--no-read-memories",
        "--ignore-rules",
        "-c",
        "tools.update_plan.enabled=false",
        "-c",
        "tools.experimental_request_user_input.enabled=false",
        "--disable",
        "goals",
        "--disable",
        "sleep_tool",
        "--disable",
        "multi_agent",
        "--disable",
        "tool_suggest",
    ]);
    for feature in [
        "shell_tool",
        "unified_exec",
        "shell_snapshot",
        "code_mode",
        "code_mode_host",
        "apps",
        "plugins",
        "hooks",
        "plugin_hooks",
        "browser_use",
        "computer_use",
        "view_image",
        "image_generation",
        "multi_agent_v2",
    ] {
        cmd.args(["--disable", feature]);
    }
    cmd.arg("-");
    cmd
}

pub fn plan(prompt: &str) -> Result<String, String> {
    let path = env::var_os("INTENT_CODEX_HOME").ok_or(LOGIN)?;
    let account = Path::new(&path);
    if !account.ends_with(".cloud/provider/account")
        || account.canonicalize().map_err(|_| LOGIN)? != account
        || account.metadata().map_err(|_| LOGIN)?.permissions().mode() & 0o077 != 0
    {
        return Err(LOGIN.into());
    }
    check_login(account)?;
    let mut child = planner(account)
        .stdin(Stdio::piped())
        .stdout(Stdio::piped())
        .stderr(Stdio::null())
        .spawn()
        .map_err(|_| UNAVAILABLE)?;
    let sent = child.stdin.take().unwrap().write_all(prompt.as_bytes());
    let result = child.wait_with_output().map_err(|_| UNAVAILABLE)?;
    if sent.is_err()
        || !result.status.success()
        || result.stdout.is_empty()
        || result.stdout.len() > 16_384
    {
        return Err(
            "Codex could not return a plan. Check sign-in, network and account limits.".into(),
        );
    }
    String::from_utf8(result.stdout).map_err(|_| "Invalid Codex output".into())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn planner_has_no_inherited_credentials_or_user_args() {
        let cmd = planner(Path::new("/test"));
        assert!(cmd.get_envs().all(|(name, _)| matches!(
            name.to_str(),
            Some(
                "PATH"
                    | "HOME"
                    | "CODEX_HOME"
                    | "HTTP_PROXY"
                    | "HTTPS_PROXY"
                    | "NO_PROXY"
                    | "http_proxy"
                    | "https_proxy"
                    | "no_proxy"
            )
        )));
        let args: Vec<_> = cmd.get_args().map(|arg| arg.to_str().unwrap()).collect();
        assert_eq!(args.last(), Some(&"-"));
        assert!(args
            .windows(2)
            .any(|args| args == ["--disable", "shell_tool"]));
        assert!(args
            .windows(2)
            .any(|args| args == ["--sandbox", "read-only"]));
    }

    #[cfg(target_os = "macos")]
    #[test]
    #[ignore = "requires scripts/codex-mac setup and the offline recorder image"]
    fn verify_mac_runtime() {
        let account = Path::new(env!("CARGO_MANIFEST_DIR"))
            .parent()
            .unwrap()
            .join(".cloud/provider/account");
        let cmd = planner(&account);
        let args = cmd.get_args().skip_while(|arg| *arg != "exec");
        let check = isolated(&account)
            .arg("verify")
            .args(args)
            .stderr(Stdio::inherit())
            .output()
            .unwrap();
        assert!(check.status.success());
        let [valid, invalid]: [serde_json::Value; 2] =
            serde_json::from_slice(&check.stdout).unwrap();
        let mut broker = crate::broker::Broker::open("target/no-ledger".into()).unwrap();
        assert_eq!(
            broker.authorize(&valid.to_string()).unwrap()["actions"][0]["name"],
            "device.get_status"
        );
        assert!(broker.authorize(&invalid.to_string()).is_err());
        assert_eq!(check_login(&account), Err(LOGIN.into()));
    }

    #[test]
    #[cfg(not(target_os = "macos"))]
    #[ignore = "requires cloud CLI and bubblewrap, no account needed"]
    fn signed_out_in_isolated_home() {
        let root = Path::new(env!("CARGO_MANIFEST_DIR")).join("../.cloud/provider");
        std::fs::create_dir_all(&root).unwrap();
        let dir = root.join(format!("probe-{}", std::process::id()));
        std::fs::create_dir(&dir).unwrap();
        assert_eq!(check_login(&dir), Err(LOGIN.into()));
        std::fs::remove_dir_all(dir).unwrap();
    }
}

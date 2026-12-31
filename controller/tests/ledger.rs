// Exercise the real private pipe protocol without adding fault controls to the broker.
use serde_json::{json, Value};
use std::{
    fs,
    io::{BufRead, BufReader, Write},
    process::{Command, Stdio},
    time::{Duration, Instant},
};

#[test]
fn death_before_commit_and_unread_receipt() {
    let dir = std::env::current_dir()
        .unwrap()
        .join(format!("target/death-{}", std::process::id()));
    fs::create_dir_all(&dir).unwrap();
    #[cfg(feature = "vm")]
    {
        fs::copy(env!("CARGO_BIN_EXE_intent"), dir.join("intent")).unwrap();
        fs::copy("model/words.json", dir.join("words.json")).unwrap();
    }
    let ledger = dir.join("balance.json");
    fs::write(&ledger, "50000").unwrap();
    let start = || {
        #[cfg(feature = "vm")]
        let executable = dir.join("intent");
        #[cfg(not(feature = "vm"))]
        let executable = env!("CARGO_BIN_EXE_intent");
        Command::new(executable)
            .arg("desktop")
            .current_dir(&dir)
            .stdin(Stdio::piped())
            .stdout(Stdio::piped())
            .spawn()
            .unwrap()
    };
    let ask = |child: &mut std::process::Child, request: Value| {
        writeln!(child.stdin.as_mut().unwrap(), "{request}").unwrap();
        let mut line = String::new();
        BufReader::new(child.stdout.as_mut().unwrap())
            .read_line(&mut line)
            .unwrap();
        serde_json::from_str::<Value>(&line).unwrap()
    };
    let request =
        json!({"op":"plan","prompt":"Connect to Bank ABC and make a withdrawal of $100."});
    let confirm = |v: Value| json!({"op":"decide","id":v["approval"]["id"],"approve":true});
    let mut child = start();
    let stale = confirm(ask(&mut child, request.clone()));
    child.kill().unwrap();
    child.wait().unwrap();
    assert_eq!(fs::read(&ledger).unwrap(), b"50000");
    let mut child = start();
    assert!(ask(&mut child, stale)["error"].is_string());
    let commit = confirm(ask(&mut child, request));
    if cfg!(feature = "vm") {
        assert!(ask(&mut child, commit)["error"].is_string());
        assert_eq!(fs::read(&ledger).unwrap(), b"50000");
        drop(child.stdin.take());
        assert!(child.wait().unwrap().success());
        fs::remove_dir_all(dir).unwrap();
        return;
    }
    writeln!(child.stdin.as_mut().unwrap(), "{commit}").unwrap();
    let deadline = Instant::now() + Duration::from_secs(5);
    while fs::read(&ledger).unwrap() == b"50000" && Instant::now() < deadline {
        std::thread::sleep(Duration::from_millis(1));
    }
    // Simulate a lost reply. Never read the receipt, even if buffered.
    child.kill().unwrap();
    child.wait().unwrap();
    let saved = fs::read(&ledger).unwrap();
    let receipt: Value = serde_json::from_slice(&saved).unwrap();
    assert_eq!(receipt["id"], commit["id"]);
    assert_eq!(receipt["balance"], 40000);
    let mut child = start();
    assert!(ask(&mut child, commit)["error"].is_string());
    assert_eq!(
        ask(&mut child, json!({"op":"plan","prompt":"Show my balance."}))["balance"],
        40000
    );
    drop(child.stdin.take());
    assert!(child.wait().unwrap().success());
    assert_eq!(fs::read(ledger).unwrap(), saved);
    fs::remove_dir_all(dir).unwrap();
}

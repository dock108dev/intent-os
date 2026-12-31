mod broker;
#[cfg(not(feature = "vm"))]
mod codex;
mod source;
#[cfg(feature = "vm")]
mod words;

use broker::{Broker, Request};
#[cfg(not(feature = "vm"))]
use ring::{
    aead::{Aad, LessSafeKey, Nonce, UnboundKey, AES_256_GCM},
    rand::{SecureRandom, SystemRandom},
};
use serde_json::{json, Value};
use std::{
    env,
    io::{self, Read, Write},
};
#[cfg(not(feature = "vm"))]
use std::{
    fs,
    net::{TcpListener, TcpStream},
    time::Duration,
};

#[cfg(not(feature = "vm"))]
type Provider = fn(&str) -> Result<String, String>;

fn dispatch(
    broker: &mut Broker,
    provider: impl FnOnce(&str) -> Result<String, String>,
    data: &[u8],
    local: bool,
) -> Result<Value, String> {
    let request: Request = serde_json::from_slice(data).map_err(|_| "Invalid request.")?;
    match request {
        Request::Plan { prompt } => {
            broker.invalidate();
            if prompt.trim().is_empty() || prompt.len() > 2048 {
                return Err("Enter a shorter, nonempty request.".into());
            }
            let raw = provider(&prompt)?;
            if local {
                broker.authorize_local(&prompt, &raw)
            } else {
                broker.authorize(&raw)
            }
        }
        Request::Decide { id, approve } => broker.decide(&id, approve),
    }
}

// One exchange per reverse-forwarded loopback connection. The server challenge
// prevents request replay. The request nonce binds the reply to this client.
#[cfg(not(feature = "vm"))]
fn exchange(
    mut stream: TcpStream,
    key: &LessSafeKey,
    broker: &mut Broker,
    provider: Provider,
    mode: &str,
) -> io::Result<()> {
    let timeout = Some(Duration::from_secs(3));
    stream.set_read_timeout(timeout)?;
    stream.set_write_timeout(timeout)?;
    let rng = SystemRandom::new();
    let fail = |_| io::Error::other("Bridge authentication failed");
    let mut challenge = [0; 16];
    rng.fill(&mut challenge).map_err(fail)?;
    stream.write_all(&challenge)?;
    let mut length = [0; 4];
    stream.read_exact(&mut length)?;
    let len = u32::from_be_bytes(length) as usize;
    if !(28..=16384).contains(&len) {
        return Err(io::ErrorKind::InvalidData.into());
    }
    let mut nonce = [0; 12];
    stream.read_exact(&mut nonce)?;
    let mut frame = vec![0; len - 12];
    stream.read_exact(&mut frame)?;
    let data = key
        .open_in_place(
            Nonce::assume_unique_for_key(nonce),
            Aad::from(challenge),
            &mut frame,
        )
        .map_err(fail)?;
    let mut result =
        dispatch(broker, provider, data, false).unwrap_or_else(|msg| json!({"error":msg}));
    if let Some(view) = result["review"].as_str() {
        result = source::read(&stream, view, mode == "Fixture")
            .unwrap_or_else(|msg| json!({"error":msg}));
    }
    result["mode"] = json!(mode);
    let mut out = serde_json::to_vec(&result)?;
    if out.len() + 28 > 16384 {
        out = serde_json::to_vec(
            &json!({"mode":mode,"error":"Result truncated. Review progress unchanged."}),
        )?;
    }
    let mut reply = [0; 12];
    rng.fill(&mut reply).map_err(fail)?;
    key.seal_in_place_append_tag(
        Nonce::assume_unique_for_key(reply),
        Aad::from(nonce),
        &mut out,
    )
    .map_err(fail)?;
    stream.write_all(&((out.len() + 12) as u32).to_be_bytes())?;
    stream.write_all(&reply)?;
    stream.write_all(&out)
}

// One private child of Linux Home. No listener, Android key, or Codex account.
fn desktop() -> io::Result<()> {
    use io::BufRead;
    let mut broker = Broker::open("balance.json".into())?;
    #[cfg(feature = "vm")]
    let planner = broker::local::Planner::open();
    let mut input = io::stdin().lock();
    let mut line = Vec::new();
    loop {
        line.clear();
        if input.by_ref().take(16385).read_until(b'\n', &mut line)? == 0 {
            break;
        }
        if line.len() > 16384 || !line.ends_with(b"\n") {
            return Err(io::ErrorKind::InvalidData.into());
        }
        #[cfg(feature = "vm")]
        let provider = |text: &str| planner.propose(text);
        #[cfg(not(feature = "vm"))]
        let provider = broker::fixture;
        let result =
            dispatch(&mut broker, provider, &line, true).unwrap_or_else(|msg| json!({"error":msg}));
        writeln!(io::stdout(), "{result}")?;
    }
    Ok(())
}

fn main() -> io::Result<()> {
    match env::args().nth(1).as_deref() {
        Some("desktop") => return desktop(),
        Some("window") => {
            let args: Vec<_> = env::args().skip(2).collect();
            let [view, scene, mode] = args.as_slice() else {
                return Err(io::ErrorKind::InvalidInput.into());
            };
            let window =
                source::desktop(view, scene, mode).unwrap_or_else(|msg| json!({"error":msg}));
            if window.to_string().len() + 28 > 16384 {
                return Err(io::ErrorKind::InvalidData.into());
            }
            println!("{window}");
            return Ok(());
        }
        #[cfg(not(feature = "vm"))]
        mode => reference(mode),
        #[cfg(feature = "vm")]
        _ => Err(io::ErrorKind::InvalidInput.into()),
    }
}

#[cfg(not(feature = "vm"))]
fn reference(arg: Option<&str>) -> io::Result<()> {
    let (mode, provider): (&str, Provider) = match arg {
        Some("fixture") => ("Fixture", broker::fixture),
        Some("codex") => ("Codex", codex::plan),
        _ => return Err(io::Error::other("Select fixture or codex")),
    };
    let listener = TcpListener::bind("127.0.0.1:38761")?;
    let key = LessSafeKey::new(
        UnboundKey::new(&AES_256_GCM, &fs::read(".cloud/key")?)
            .map_err(|_| io::ErrorKind::InvalidData)?,
    );
    let mut broker = Broker::open(".cloud/balance.json".into())?;
    fs::write(".cloud/mode", mode.to_lowercase())?;
    eprintln!("Intent OS · {mode} · loopback only");
    // One terminal, serialized approvals and ledger writes.
    for stream in listener.incoming().flatten() {
        if exchange(stream, &key, &mut broker, provider, mode).is_err() {
            eprintln!("Rejected or interrupted bridge exchange");
        }
    }
    Ok(())
}

#[test]
fn request_does_not_accept_action_or_approval_injection() {
    let mut b = Broker::open("target/missing".into()).unwrap();
    for raw in [
        r#"{"op":"plan","prompt":"Show my balance.","approve":true}"#,
        r#"{"op":"decide","approve":true}"#,
        r#"{"op":"shell"}"#,
        r#"{"op":"plan","prompt":"delete all files"}"#,
    ] {
        assert!(dispatch(&mut b, broker::fixture, raw.as_bytes(), false).is_err())
    }
}

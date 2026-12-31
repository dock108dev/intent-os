mod broker;
mod source;
#[cfg(feature = "vm")]
mod supervised;
#[cfg(feature = "vm")]
mod words;

use broker::{Broker, Request};
use serde_json::{json, Value};
use std::{
    env,
    io::{self, Read, Write},
};
fn dispatch(
    broker: &mut Broker,
    provider: impl FnOnce(&str) -> Result<String, String>,
    data: &[u8],
) -> Result<Value, String> {
    let request: Request = serde_json::from_slice(data).map_err(|_| "Invalid request.")?;
    match request {
        Request::Lookup { id } => broker.lookup(&id),
        #[cfg(feature = "vm")]
        Request::Presented { id } => broker.presented(&id),
        Request::Plan { prompt } => {
            broker.invalidate();
            if prompt.trim().is_empty() || prompt.len() > 2048 {
                return Err("Enter a shorter, nonempty request.".into());
            }
            let raw = provider(&prompt)?;
            broker.authorize_local(&prompt, &raw)
        }
        #[cfg(feature = "vm")]
        Request::Decide { approve: true, .. } => Err("Use F12 for a system decision.".into()),
        Request::Decide { id, approve } => broker.decide(&id, approve),
    }
}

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
            dispatch(&mut broker, provider, &line).unwrap_or_else(|msg| json!({"error":msg}));
        writeln!(io::stdout(), "{result}")?;
    }
    Ok(())
}

fn main() -> io::Result<()> {
    match env::args().nth(1).as_deref() {
        #[cfg(feature = "vm")]
        Some("supervised") => return supervised::run(),
        #[cfg(feature = "vm")]
        Some("report") => {
            let broker = Broker::open("balance.json".into())?;
            print!("{}", broker.report());
            return Ok(());
        }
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
        _ => Err(io::ErrorKind::InvalidInput.into()),
    }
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
        assert!(dispatch(&mut b, broker::fixture, raw.as_bytes()).is_err())
    }
}

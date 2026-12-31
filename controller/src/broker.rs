mod grounding;
#[cfg(feature = "vm")]
pub mod local;
use ring::rand::{SecureRandom, SystemRandom};
use serde::{Deserialize, Serialize};
use serde_json::{json, Value};
use std::{
    fs,
    io::Write,
    os::{fd::AsRawFd, unix::fs::OpenOptionsExt},
    path::PathBuf,
    time::{Duration, Instant},
};

#[derive(Serialize, Deserialize, Debug)]
#[serde(rename_all = "lowercase")]
enum Source {
    Replay,
    Yankees,
    Social,
    Score,
    Feed,
}

#[derive(Serialize, Deserialize, Debug)]
#[serde(rename_all = "lowercase")]
enum Game {
    Resume,
    Board,
    Hint,
    Hide,
    Left,
    Right,
    Forward,
    Retry,
}

#[derive(Serialize, Deserialize, Debug)]
#[serde(tag = "name", deny_unknown_fields)]
enum Action {
    #[serde(rename = "source.review")]
    Review { source: Source },
    #[serde(rename = "rover.command")]
    Rover { command: Game },
    #[serde(rename = "device.get_status")]
    Status {},
    #[serde(rename = "device.set_media_volume")]
    Volume { percent: u8 },
    #[serde(rename = "notes.create")]
    Create { text: String },
    #[serde(rename = "notes.list")]
    Notes {},
    #[serde(rename = "ui.render_card")]
    Render { view: String },
    #[serde(rename = "demo_bank.get_balance")]
    Balance {},
    #[serde(rename = "demo_bank.withdraw")]
    Withdraw { cents: u32 },
}

#[derive(Deserialize)]
#[serde(deny_unknown_fields)]
struct Plan {
    actions: Vec<Action>,
}

#[derive(Deserialize)]
#[serde(tag = "op", rename_all = "lowercase", deny_unknown_fields)]
pub enum Request {
    Plan { prompt: String },
    Decide { id: String, approve: bool },
}

#[cfg(any(not(feature = "vm"), test))]
pub fn fixture(prompt: &str) -> Result<String, String> {
    use Action::*;
    let actions = match prompt {
        "Review the replay." => vec![Review {
            source: Source::Replay,
        }],
        "Catch me up on the live Yankees game. What did I miss since I last checked?" => {
            vec![Review {
                source: Source::Yankees,
            }]
        }
        "Any posts I missed since I was last on Instagram?" => vec![Review {
            source: Source::Social,
        }],
        "Check the score." => vec![Review {
            source: Source::Score,
        }],
        "Browse the feed." => vec![Review {
            source: Source::Feed,
        }],
        "Resume my game. What was I trying to do?" => vec![Rover {
            command: Game::Resume,
        }],
        "Show the board" => vec![Rover {
            command: Game::Board,
        }],
        "Give me a hint" | "Would the other path work?" => vec![Rover {
            command: Game::Hint,
        }],
        "Play here in chat" => vec![Rover {
            command: Game::Hide,
        }],
        "Rotate right" => vec![Rover {
            command: Game::Right,
        }],
        "Rotate left" => vec![Rover {
            command: Game::Left,
        }],
        "Move forward one tile." => vec![Rover {
            command: Game::Forward,
        }],
        "Retry last move" => vec![Rover {
            command: Game::Retry,
        }],
        "Show me my battery level and turn media volume down to about 30 percent." => {
            vec![Status {}, Volume { percent: 30 }]
        }
        "Remember that I need to finish the SSD cleanup." => vec![Create {
            text: "I need to finish the SSD cleanup.".into(),
        }],
        "Show my saved notes." => vec![Notes {}],
        "Show my device status and saved notes in a simple dashboard." => vec![
            Status {},
            Notes {},
            Render {
                view: "dashboard".into(),
            },
        ],
        "Connect to Bank ABC and make a withdrawal of $100." => {
            vec![Balance {}, Withdraw { cents: 10000 }]
        }
        "Show my balance." => vec![Balance {}],
        _ => return Err("Fixture mode supports only the prompts in Examples.".into()),
    };
    Ok(json!({"actions":actions}).to_string())
}

struct Pending {
    id: String,
    cents: u32,
    created: Instant,
}

pub struct Broker {
    path: PathBuf,
    balance: u32,
    pending: Option<Pending>,
}

impl Broker {
    pub fn open(path: PathBuf) -> std::io::Result<Self> {
        let balance = match fs::read(&path) {
            Ok(data) => serde_json::from_slice(&data)?,
            Err(e) if e.kind() == std::io::ErrorKind::NotFound => 50000,
            Err(e) => return Err(e),
        };
        Ok(Self {
            path,
            balance,
            pending: None,
        })
    }

    pub fn invalidate(&mut self) {
        self.pending = None;
    }

    #[cfg(test)]
    pub fn authorize(&mut self, raw: &str) -> Result<Value, String> {
        self.validate(raw, None)
    }

    pub fn authorize_local(&mut self, prompt: &str, raw: &str) -> Result<Value, String> {
        self.validate(raw, Some(prompt))
    }

    fn validate(&mut self, raw: &str, prompt: Option<&str>) -> Result<Value, String> {
        self.invalidate();
        use Action::*;
        let plan: Plan = serde_json::from_str(raw).map_err(|_| "Invalid capability proposal.")?;
        let steps = &plan.actions[..];
        if prompt.is_some_and(|text| !grounding::allows(text, steps)) {
            return Err("Please specify one action and its exact value. Nothing changed.".into());
        }
        // Validate the complete sequence before releasing any effects.
        match steps {
            [Review { source }] => return Ok(json!({"review":source})),
            [Rover { command }] => return Ok(json!({"rover":command})),
            [Balance {}] => return Ok(json!({"balance":self.balance})),
            [Withdraw { cents }] | [Balance {}, Withdraw { cents }] => {
                if *cents == 0 || *cents > self.balance {
                    return Err("Invalid amount or insufficient fictional funds.".into());
                }
                let mut bytes = [0u8; 16];
                SystemRandom::new()
                    .fill(&mut bytes)
                    .map_err(|_| "Approval unavailable.")?;
                let id = format!("{:032x}", u128::from_be_bytes(bytes));
                self.pending = Some(Pending {
                    id: id.clone(),
                    cents: *cents,
                    created: Instant::now(),
                });
                return Ok(json!({"approval":{"id":id,"balance":self.balance,"cents":cents}}));
            }
            [Status {}, Notes {}, Render { view }] | [Notes {}, Status {}, Render { view }]
                if view == "dashboard" => {}
            [Create { text }]
                if !text.trim().is_empty()
                    && text.len() <= 512
                    && !text.contains(char::is_control) => {}
            _ => {
                if steps.is_empty() || steps.len() > 3 {
                    return Err("Unsupported sequence.".into());
                }
                let mut used = 0;
                for step in steps {
                    let flag = match step {
                        Status {} => 1,
                        Notes {} => 2,
                        Volume { percent: 0..=100 } => 4,
                        _ => return Err("Unsupported operation or argument.".into()),
                    };
                    if flag & used != 0 {
                        return Err("Repeated operation.".into());
                    }
                    used |= flag;
                }
            }
        }
        Ok(json!({"actions":steps}))
    }

    pub fn decide(&mut self, id: &str, approve: bool) -> Result<Value, String> {
        let expired = "Approval expired or already used.";
        let pending = self
            .pending
            .as_ref()
            .filter(|p| p.id == id)
            .ok_or(expired)?;
        if pending.created.elapsed() >= Duration::from_secs(120) {
            self.invalidate();
            return Err(expired.into());
        }
        let cents = pending.cents;
        self.pending = None;
        if !approve {
            return Ok(json!({"cancelled":true}));
        }
        let next = self
            .balance
            .checked_sub(cents)
            .ok_or("Insufficient fictional funds.")?;
        // Keep the integer ledger compatible with existing profiles. Lock the
        // stable directory inode, since rename replaces the ledger inode.
        let parent = self
            .path
            .parent()
            .filter(|p| !p.as_os_str().is_empty())
            .unwrap_or_else(|| std::path::Path::new("."));
        let failed = "Ledger update failed. No withdrawal made.";
        let dir = fs::File::open(parent).map_err(|_| failed)?;
        // SAFETY: dir owns the open descriptor through commit and readback.
        if unsafe { libc::flock(dir.as_raw_fd(), libc::LOCK_EX | libc::LOCK_NB) } != 0
            || Self::open(self.path.clone()).map_err(|_| failed)?.balance != self.balance
        {
            return Err("Ledger busy or changed. Reopen Home to check the balance.".into());
        }
        let tmp = self.path.with_extension("new");
        if let Err(e) = fs::remove_file(&tmp) {
            if e.kind() != std::io::ErrorKind::NotFound {
                return Err(failed.into());
            }
        }
        let mut file = fs::OpenOptions::new()
            .write(true)
            .create_new(true)
            .mode(0o600)
            .open(&tmp)
            .map_err(|_| failed)?;
        file.write_all(next.to_string().as_bytes())
            .and_then(|_| file.sync_all())
            .and_then(|_| fs::rename(&tmp, &self.path))
            .map_err(|_| failed)?;
        self.balance = next;
        if dir.sync_all().is_err()
            || Self::open(self.path.clone()).map(|b| b.balance).ok() != Some(next)
        {
            return Err("Withdrawal may be saved. Check the balance before retrying.".into());
        }
        Ok(json!({"receipt":{"id":id,"balance":next,"cents":cents}}))
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    const BANK: &str = r#"{"actions":[{"name":"demo_bank.withdraw","cents":10000}]}"#;
    #[test]
    fn rejects_entire_unsafe_plan() {
        let mut b = Broker::open("target/no-ledger".into()).unwrap();
        for action in [
            r#"{"name":"shell"}"#,
            r#"{"name":"source.review","source":"https://example.com"}"#,
            r#"{"name":"source.review","source":"replay","script":"x"}"#,
            r#"{"name":"source.review","source":"social"},{"name":"notes.list"}"#,
            r#"{"name":"rover.command","command":"win"}"#,
            r#"{"name":"rover.command","command":"forward","revision":3}"#,
            r#"{"name":"device.get_status","cmd":"ls"}"#,
            r#"{"name":"device.set_media_volume","percent":101}"#,
            r#"{"name":"demo_bank.withdraw","cents":0}"#,
            r#"{"name":"demo_bank.withdraw","cents":1,"approve":true}"#,
            r#"{"name":"demo_bank.withdraw","cents":999999}"#,
            r#"{"name":"notes.create","text":" "}"#,
            r#"{"name":"ui.render_card","view":"html"}"#,
            r#"{"name":"notes.list"},{"name":"notes.list"}"#,
            r#"{"name":"device.set_media_volume","percent":30},{"name":"demo_bank.withdraw","cents":100}"#,
        ] {
            assert!(
                b.authorize(&format!(r#"{{"actions":[{action}]}}"#))
                    .is_err(),
                "{action}"
            );
        }
        assert!(b.authorize("garbage").is_err());
        assert!(b.pending.is_none());
    }
    #[test]
    fn cent_amount_failed_commit_and_stale_second_writer() {
        let dir = PathBuf::from(format!("target/ledger-test-{}", std::process::id()));
        fs::create_dir(&dir).unwrap();
        let path = dir.join("balance.json");
        let mut a = Broker::open(path.clone()).unwrap();
        let mut b = Broker::open(path.clone()).unwrap();
        let ask = |broker: &mut Broker| {
            let r = broker.authorize(&BANK.replace("10000", "107")).unwrap();
            assert_eq!(r["approval"]["cents"], 107);
            r["approval"]["id"].as_str().unwrap().to_owned()
        };
        let abandoned = ask(&mut a);
        assert!(a.authorize("invalid").is_err());
        assert!(a.decide(&abandoned, true).is_err());
        let blocked = ask(&mut a);
        fs::create_dir(dir.join("balance.new")).unwrap();
        assert!(a.decide(&blocked, true).is_err());
        assert!(!path.exists());
        fs::remove_dir(dir.join("balance.new")).unwrap();
        assert!(a.decide(&blocked, true).is_err());
        let first = ask(&mut a);
        let second = ask(&mut b);
        assert!(b.decide(&first, true).is_err());
        assert_eq!(a.decide(&first, true).unwrap()["receipt"]["balance"], 49893);
        assert!(b.decide(&second, true).is_err());
        assert_eq!(fs::read_to_string(path).unwrap(), "49893");
        fs::remove_dir_all(dir).unwrap();
    }

    #[test]
    fn approval_is_single_use_and_persistent() {
        let path = PathBuf::from(format!("target/ledger-{}", std::process::id()));
        let mut b = Broker::open(path.clone()).unwrap();
        let ask = |b: &mut Broker| {
            b.authorize(BANK).unwrap()["approval"]["id"]
                .as_str()
                .unwrap()
                .to_owned()
        };
        let id = ask(&mut b);
        assert!(b.decide("bad", true).is_err());
        assert!(!path.exists());
        b.decide(&id, false).unwrap();
        assert!(b.decide(&id, true).is_err());
        assert_eq!(b.balance, 50000);
        let stale = ask(&mut b);
        b.pending.as_mut().unwrap().created -= Duration::from_secs(121);
        assert!(b.decide(&stale, true).is_err());
        assert_eq!(b.balance, 50000);
        let old = ask(&mut b);
        let id = ask(&mut b);
        assert!(b.decide(&old, true).is_err());
        assert_eq!(b.decide(&id, true).unwrap()["receipt"]["balance"], 40000);
        assert!(b.decide(&id, true).is_err());
        let mut reopened = Broker::open(path.clone()).unwrap();
        assert_eq!(reopened.balance, 40000);
        assert!(reopened.decide(&id, true).is_err());
        fs::remove_file(path).unwrap();
    }
}

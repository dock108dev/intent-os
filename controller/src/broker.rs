#[cfg(feature = "vm")]
mod console;
mod grounding;
#[cfg(feature = "vm")]
pub mod local;
use ring::rand::{SecureRandom, SystemRandom};
use serde::{Deserialize, Serialize};
use serde_json::{json, Value};
use std::{
    fs,
    io::{self, Read, Write},
    os::{
        fd::AsRawFd,
        unix::fs::{MetadataExt, OpenOptionsExt},
    },
    path::PathBuf,
    time::Duration,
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
    Plan {
        prompt: String,
    },
    Decide {
        id: String,
        approve: bool,
    },
    Lookup {
        id: String,
    },
    #[cfg(feature = "vm")]
    Presented {
        id: String,
    },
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

// V1 represents only a committed Bank ABC withdrawal. Legacy integers
// carry no evidence about how the balance was reached.
#[derive(Serialize, Deserialize, Clone, PartialEq, Debug)]
#[serde(deny_unknown_fields)]
struct Receipt {
    version: u8,
    sequence: u32,
    id: String,
    before: u32,
    cents: u32,
    balance: u32,
}

impl Receipt {
    fn valid(&self) -> bool {
        self.version == 1
            && self.id.len() == 32
            && self
                .id
                .bytes()
                .all(|b| b.is_ascii_digit() || (b'a'..=b'f').contains(&b))
            && self.before <= 50000
            && self.cents > 0
            && self.before.checked_sub(self.cents) == Some(self.balance)
            && (1..=50001 - self.before).contains(&self.sequence)
    }
}

fn boot_time() -> Duration {
    let mut ts = libc::timespec {
        tv_sec: 0,
        tv_nsec: 0,
    };
    // SAFETY: ts is writable. Never accept decisions on an unknown clock.
    assert_eq!(
        unsafe { libc::clock_gettime(libc::CLOCK_BOOTTIME, &mut ts) },
        0
    );
    Duration::new(ts.tv_sec as u64, ts.tv_nsec as u32)
}

struct Pending {
    id: String,
    cents: u32,
    deadline: Duration,
    #[cfg(feature = "vm")]
    presented: bool,
}

pub struct Broker {
    path: PathBuf,
    balance: u32,
    last: Option<Receipt>,
    pending: Option<Pending>,
    uncertain: bool,
    #[cfg(test)]
    fail_sync: bool,
}

impl Broker {
    pub fn open(path: PathBuf) -> io::Result<Self> {
        let invalid = io::ErrorKind::InvalidData;
        let mut data = Vec::new();
        match fs::OpenOptions::new()
            .read(true)
            .custom_flags(libc::O_NOFOLLOW | libc::O_NONBLOCK)
            .open(&path)
        {
            Ok(file) => {
                let meta = file.metadata()?;
                if !meta.is_file() || meta.nlink() != 1 || meta.len() > 512 {
                    return Err(invalid.into());
                }
                file.take(513).read_to_end(&mut data)?;
                if data.len() > 512 {
                    return Err(invalid.into());
                }
            }
            // Only the development fixture may create a starting balance.
            #[cfg(any(not(feature = "vm"), test))]
            Err(e) if e.kind() == io::ErrorKind::NotFound => data.extend(b"50000"),
            Err(e) => return Err(e),
        }
        let (balance, last) = if data.first() == Some(&b'{') {
            let r: Receipt = serde_json::from_slice(&data)?;
            if !r.valid() {
                return Err(invalid.into());
            }
            (r.balance, Some(r))
        } else {
            let cents: u32 = serde_json::from_slice(&data)?;
            if cents > 50000 || data != cents.to_string().as_bytes() {
                return Err(invalid.into());
            }
            (cents, None)
        };
        Ok(Self {
            path,
            balance,
            last,
            pending: None,
            uncertain: false,
            #[cfg(test)]
            fail_sync: false,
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
        if self.uncertain
            && steps
                .iter()
                .any(|s| matches!(s, Balance {} | Withdraw { .. }))
        {
            return Err("Outcome uncertain. Lock and check the saved receipt.".into());
        }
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
                    deadline: boot_time() + Duration::from_secs(120),
                    #[cfg(feature = "vm")]
                    presented: false,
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

    pub fn lookup(&self, id: &str) -> Result<Value, String> {
        if !self.current() {
            return Err("Evidence unavailable. Lock and verify the profile.".into());
        }
        if let Some(r) = self.last.as_ref().filter(|r| r.id == id) {
            return Ok(json!({"receipt":r}));
        }
        if self
            .pending
            .as_ref()
            .is_some_and(|p| p.id == id && boot_time() < p.deadline)
        {
            return Err("Still pending. Press F12 to review.".into());
        }
        Err("No matching last receipt. Check F12 before another request.".into())
    }

    pub fn decide(&mut self, id: &str, approve: bool) -> Result<Value, String> {
        let expired = "Approval expired or already used.";
        let pending = self
            .pending
            .as_ref()
            .filter(|p| p.id == id)
            .ok_or(expired)?;
        if boot_time() >= pending.deadline {
            self.invalidate();
            return Err(expired.into());
        }
        let cents = pending.cents;
        let deadline = pending.deadline;
        self.pending = None;
        if !approve {
            return Ok(json!({"cancelled":true}));
        }
        let next = self
            .balance
            .checked_sub(cents)
            .ok_or("Insufficient fictional funds.")?;
        let receipt = Receipt {
            version: 1,
            sequence: self.last.as_ref().map_or(1, |r| r.sequence + 1),
            id: id.to_owned(),
            before: self.balance,
            cents,
            balance: next,
        };
        // Lock the stable directory inode. Rename replaces the ledger inode.
        let parent = self
            .path
            .parent()
            .filter(|p| !p.as_os_str().is_empty())
            .unwrap_or_else(|| std::path::Path::new("."));
        let failed = "Ledger update failed. No withdrawal made.";
        let dir = fs::File::open(parent).map_err(|_| failed)?;
        // SAFETY: dir owns the open descriptor through commit and readback.
        if unsafe { libc::flock(dir.as_raw_fd(), libc::LOCK_EX | libc::LOCK_NB) } != 0
            || !self.current()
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
        file.write_all(&serde_json::to_vec(&receipt).map_err(|_| failed)?)
            .and_then(|_| file.sync_all())
            .map_err(|_| failed)?;
        if boot_time() >= deadline {
            return Err(expired.into());
        }
        fs::rename(&tmp, &self.path).map_err(|_| failed)?;
        self.balance = next;
        self.last = Some(receipt.clone());
        let synced = dir.sync_all().is_ok();
        #[cfg(test)]
        let synced = synced && !self.fail_sync;
        if !synced || !self.current() {
            self.uncertain = true;
            return Err(
                "Outcome uncertain. Reopen and check the receipt before any new request.".into(),
            );
        }
        Ok(json!({"receipt":receipt}))
    }

    fn current(&self) -> bool {
        !self.uncertain
            && Self::open(self.path.clone())
                .is_ok_and(|b| b.balance == self.balance && b.last == self.last)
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
        assert_eq!(Broker::open(path).unwrap().last.unwrap().id, first);
        fs::remove_dir_all(dir).unwrap();
    }

    #[test]
    fn failed_directory_sync_never_confirms_or_retries() {
        let dir = PathBuf::from(format!("target/sync-{}", std::process::id()));
        fs::create_dir(&dir).unwrap();
        let path = dir.join("balance.json");
        fs::write(&path, b"50000").unwrap();
        let mut b = Broker::open(path.clone()).unwrap();
        let id = b.authorize(BANK).unwrap()["approval"]["id"]
            .as_str()
            .unwrap()
            .to_owned();
        b.fail_sync = true;
        assert!(b.decide(&id, true).unwrap_err().contains("uncertain"));
        assert!(b.lookup(&id).is_err());
        assert!(b.authorize(BANK).is_err());
        let mut reopened = Broker::open(path.clone()).unwrap();
        assert_eq!(reopened.lookup(&id).unwrap()["receipt"]["balance"], 40000);
        assert!(reopened.decide(&id, true).is_err());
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
        b.pending.as_mut().unwrap().deadline = Duration::ZERO;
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

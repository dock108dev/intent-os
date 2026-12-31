//! Offline Linux only. Never feed observations, notes, approvals or model errors
//! into the classifier. All proposals still go through Broker::authorize_local.
use super::{grounding, Action, Game, Source};
use crate::words::Model;
use ring::digest::{digest, SHA256};
use serde_json::json;
use std::{env, fs, io::Read, os::unix::fs::OpenOptionsExt, time::Instant};

const DIGEST: &str = include_str!("../../model/words.sha256");
const BAD_MODEL:&str="The local language model is missing or damaged. Restore the verified installation and restart Home. Nothing changed.";
const UNCLEAR:&str="I couldn't identify one supported request. Try a clearer request, or open Examples. Nothing changed.";
const OFFLINE:&str="Offline · I can't fetch fresh information. Ask for a saved Yankees recap, selected posts or local bulletins.";

pub struct Planner(Option<Model>);

impl Planner {
    pub fn open() -> Self {
        let start = Instant::now();
        let model = load();
        if model.is_some() {
            eprintln!(
                "WORD MODEL {} initialized_us={}",
                &DIGEST[..64],
                start.elapsed().as_micros()
            );
        } else {
            eprintln!("Local model verification failed");
        }
        Self(model)
    }

    pub fn propose(&self, prompt: &str) -> Result<String, String> {
        let model = self.0.as_ref().ok_or(BAD_MODEL)?;
        let start = Instant::now();
        let steps = propose(model, prompt).map_err(str::to_owned);
        let elapsed = start.elapsed().as_micros();
        let status = fs::read_to_string("/proc/self/status").unwrap_or_default();
        let peak = status
            .lines()
            .find_map(|s| s.strip_prefix("VmHWM:"))
            .unwrap_or("unknown");
        eprintln!("LOCAL PLAN us={elapsed} broker_peak={}", peak.trim());
        Ok(json!({"actions":steps?}).to_string())
    }
}

fn load() -> Option<Model> {
    let exe = env::current_exe().ok()?;
    let file = fs::OpenOptions::new()
        .read(true)
        .custom_flags(libc::O_NOFOLLOW | libc::O_NONBLOCK)
        .open(exe.parent()?.join("words.json"))
        .ok()?;
    let meta = file.metadata().ok()?;
    if !meta.is_file() || meta.len() > 2 * 1024 * 1024 {
        return None;
    }
    let mut bytes = Vec::new();
    file.take(2 * 1024 * 1024 + 1)
        .read_to_end(&mut bytes)
        .ok()?;
    let actual: String = digest(&SHA256, &bytes)
        .as_ref()
        .iter()
        .map(|b| format!("{b:02x}"))
        .collect();
    if Some(actual.as_str()) != DIGEST.split_whitespace().next() {
        return None;
    }
    serde_json::from_slice(&bytes).ok()
}

fn propose(model: &Model, prompt: &str) -> Result<Vec<Action>, &'static str> {
    use Action::*;
    let lower = prompt.to_ascii_lowercase();
    let words: Vec<_> = lower
        .split(|c: char| !c.is_ascii_alphanumeric())
        .filter(|s| !s.is_empty())
        .collect();
    let any = |terms: &str| terms.split_whitespace().any(|s| words.contains(&s));
    // Exclude the literal note body from intent scoring. The prefix still
    // has to classify as creation. Never run instructions contained in a note.
    let note = grounding::note(prompt);
    let input = note.and_then(|n| prompt.strip_suffix(n)).unwrap_or(prompt);
    let label = model.predict(input);
    if let Some(text) = note {
        if label != "create" {
            return Err(UNCLEAR);
        }
        return Ok(vec![Create {
            text: text.to_string(),
        }]);
    }
    if any("not never cancel stop dont don cannot unless nor neither or without except ignore shell execute run script install launch transfer pay purchase delete erase remove send email upload share export approve confirm sudo buy") ||
        lower.contains([';','|','&','\n','\r','`','<','>']) {
        return Err(UNCLEAR);
    }
    if any("online internet weather web latest today fresh fetch tomorrow")
        || (any("live current now")
            && any("yankees baseball score social posts")
            && !any("miss recap saved"))
    {
        return Err(OFFLINE);
    }
    let cash = any("withdraw withdrawal") || (any("take") && any("out"));
    let audio = any("volume speaker sound audio");
    let power = any("battery charge power status device system");
    if cash && label != "withdraw" || audio && label != "volume" {
        return Err(UNCLEAR);
    }
    // Do not guess a single card for a compound or contradictory request.
    let topics = [
        cash || any("money funds balance bank"),
        audio || power || any("dashboard notes memos"),
        any("yankees baseball scoring score"),
        any("friends social instagram posts feed"),
        any("replay bulletins bulletin"),
        any("rover puzzle board hint"),
    ];
    if topics.iter().filter(|v| **v).count() > 1 || any("and") && !(power || cash) {
        return Err(UNCLEAR);
    }
    let number = || {
        lower
            .trim_end_matches(['.', '?', '!'])
            .split_whitespace()
            .find(|w| w.bytes().any(|b| b.is_ascii_digit()))
            .ok_or(UNCLEAR)
    };
    let step = match label {
        "withdraw" if cash => {
            let literal = number()?.trim_start_matches('$');
            let cents = grounding::cents(literal).ok_or(UNCLEAR)?;
            Withdraw { cents }
        }
        "volume" if audio => {
            let percent = number()?
                .trim_end_matches('%')
                .parse::<u8>()
                .map_err(|_| UNCLEAR)?;
            let set = Volume { percent };
            return Ok(if power {
                vec![Status {}, set]
            } else {
                vec![set]
            });
        }
        "balance" if any("funds cash money balance bank account") => Balance {},
        "status" if power => Status {},
        "notes" if any("notes memos reminders saved written") => Notes {},
        "dashboard" if any("dashboard overview") || (power && any("notes memos")) => {
            return Ok(vec![
                Status {},
                Notes {},
                Render {
                    view: "dashboard".into(),
                },
            ]);
        }
        "replay" if any("bulletins bulletin replay updates") => Review {
            source: Source::Replay,
        },
        "social" if any("social instagram friends posts photos posted meetup") => Review {
            source: Source::Social,
        },
        "yankees" if any("yankees baseball scoring") => Review {
            source: Source::Yankees,
        },
        "score" if any("score scoreboard") => Review {
            source: Source::Score,
        },
        "feed" if any("feed") => Review {
            source: Source::Feed,
        },
        "resume" if any("game rover puzzle") => Rover {
            command: Game::Resume,
        },
        "hint" if any("hint clue path suggest help route") => Rover {
            command: Game::Hint,
        },
        "board" if any("board grid map") => Rover {
            command: Game::Board,
        },
        "hide" if any("hide chat away close") => Rover {
            command: Game::Hide,
        },
        "left" => Rover {
            command: Game::Left,
        },
        "right" => Rover {
            command: Game::Right,
        },
        "forward" => Rover {
            command: Game::Forward,
        },
        "retry" => Rover {
            command: Game::Retry,
        },
        _ => return Err(UNCLEAR),
    };
    Ok(vec![step])
}

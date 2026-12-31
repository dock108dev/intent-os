// Extra Linux policy. Typed arguments must also be supported by the user's
// literal request. A plausible class or a well-formed plan alone is insufficient.
use super::{Action, Game};

pub(super) fn note(prompt: &str) -> Option<&str> {
    let lower = prompt.to_ascii_lowercase();
    let skip = if lower.starts_with("please ") { 7 } else { 0 };
    for prefix in [
        "remember that",
        "remember",
        "make a note that",
        "make a note",
        "save a note",
        "save note",
        "write a note",
        "add a note",
        "take note",
        "keep a note",
        "make a memo",
        "note down",
        "save this note",
        "jot down",
        "note that",
        "write down",
        "take a note",
        "record a memo",
        "note",
    ] {
        if let Some(rest) = lower[skip..].strip_prefix(prefix) {
            if rest.starts_with([' ', ':']) {
                return Some(prompt[skip + prefix.len()..].trim_start_matches([' ', ':']));
            }
        }
    }
    None
}

// Accept a single decimal literal without signs, exponents or grouping.
// Reject precision loss rather than rounding what was requested.
pub(super) fn cents(amount: &str) -> Option<u32> {
    let (whole, fraction) = amount.split_once('.').unwrap_or((amount, "00"));
    if whole.is_empty()
        || !whole.bytes().all(|b| b.is_ascii_digit())
        || !(1..=2).contains(&fraction.len())
        || !fraction.bytes().all(|b| b.is_ascii_digit())
    {
        return None;
    }
    let minor = fraction.parse::<u32>().ok()? * if fraction.len() == 1 { 10 } else { 1 };
    whole
        .parse::<u32>()
        .ok()?
        .checked_mul(100)?
        .checked_add(minor)
}

fn request_words(prompt: &str) -> Vec<String> {
    prompt
        .trim()
        .trim_end_matches(['?', '!', '.'])
        .to_ascii_lowercase()
        .split_whitespace()
        .map(String::from)
        .collect()
}

pub(super) fn allows(prompt: &str, actions: &[Action]) -> bool {
    use Action::*;
    if let [Create { text }] = actions {
        return note(prompt) == Some(text.as_str());
    }
    let words = request_words(prompt);
    let has = |s: &str| words.iter().any(|w| w == s);
    let only = |vocab: &str| {
        words
            .iter()
            .all(|w| vocab.split_whitespace().any(|s| s == w))
    };
    let only_with_number = |literal: &str, vocab: &str| {
        words
            .iter()
            .all(|w| w == literal || vocab.split_whitespace().any(|s| s == w))
    };
    let numbers: Vec<_> = words
        .iter()
        .filter(|s| s.bytes().any(|b| b.is_ascii_digit()))
        .collect();
    for step in actions {
        match step {
            Withdraw { cents: proposed } => {
                let [literal] = numbers.as_slice() else {
                    return false;
                };
                let amount = literal.strip_prefix('$').unwrap_or(literal);
                let vocabulary = "please i would like to can you withdraw withdrawal from my \
                    fictional bank abc take out dollars make a of connect and cash get demo";
                let requested = has("withdraw") || has("withdrawal") || (has("take") && has("out"));
                if !requested
                    || !(literal.starts_with('$') || has("dollars"))
                    || cents(amount) != Some(*proposed)
                    || !only_with_number(literal, vocabulary)
                {
                    return false;
                }
            }
            Volume { percent } => {
                let [literal] = numbers.as_slice() else {
                    return false;
                };
                let value = literal.strip_suffix('%').unwrap_or(literal);
                let vocabulary="show me my battery level and turn media volume down up to about \
                    percent please set change adjust bring the speaker sound output audio can you we lower raise music at put";
                if !(has("volume") || has("audio") || has("sound"))
                    || !(literal.ends_with('%') || has("percent"))
                    || !value.bytes().all(|b| b.is_ascii_digit())
                    || value.parse::<u8>() != Ok(*percent)
                    || !only_with_number(literal, vocabulary)
                {
                    return false;
                }
            }
            Rover { command } => {
                let allowed = match command {
                    Game::Left | Game::Right => {
                        let (side, turn) = if matches!(command, Game::Left) {
                            ("left", "counterclockwise")
                        } else {
                            ("right", "clockwise")
                        };
                        let turns = format!(
                            "please can you the rover rotate turn face steer \
                            pivot spin point make a to {side} {turn}"
                        );
                        (has(side) || has(turn)) && only(&turns)
                    }
                    Game::Forward => {
                        let forward = "please can you move the rover forward ahead advance \
                            drive go roll take straight one a single step tile square space";
                        (has("forward") || has("ahead") || has("advance") || has("straight"))
                            && only(forward)
                    }
                    Game::Retry => {
                        let retry = "please can you retry try repeat redo my the that last \
                            move previous command step again";
                        (has("retry") || has("again") || has("repeat") || has("redo"))
                            && only(retry)
                    }
                    _ => true,
                };
                if !allowed {
                    return false;
                }
            }
            _ => {}
        }
    }
    true
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn bind_proposed_writes_to_literals() {
        for (action, valid, bad) in [
            (
                Action::Withdraw { cents: 1237 },
                "I would like to withdraw $12.37",
                [
                    "do not withdraw $12.37",
                    "withdraw $12.376",
                    "withdraw $12.73",
                    "withdraw $12.37 or $4",
                    "transfer $12.37",
                ],
            ),
            (
                Action::Volume { percent: 27 },
                "Please set the volume to 27%",
                [
                    "volume -27%",
                    "set volume to 27 or 85 percent",
                    "don't set volume to 27%",
                    "27%",
                    "set volume to 72%",
                ],
            ),
            (
                Action::Create {
                    text: "amber sail".into(),
                },
                "Jot down: amber sail",
                [
                    "save a note: blue",
                    "delete amber sail",
                    "do not remember amber sail",
                    "amber sail",
                    "remember amber sail and pay",
                ],
            ),
            (
                Action::Rover {
                    command: Game::Right,
                },
                "pivot to the right",
                [
                    "move left or right",
                    "turn left",
                    "don't turn right",
                    "right then forward",
                    "turn right twice",
                ],
            ),
        ] {
            let steps = [action];
            assert!(allows(valid, &steps), "{valid}");
            for text in bad {
                assert!(!allows(text, &steps), "{text}");
            }
        }
    }
}

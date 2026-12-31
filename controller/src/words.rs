//! Shared feature extraction and sparse nearest-centroid inference.
use serde::{Deserialize, Serialize};
use std::collections::{BTreeMap, BTreeSet};

pub type Vector = BTreeMap<String, f64>;
#[derive(Serialize, Deserialize)]
pub struct Model {
    pub weights: BTreeMap<String, Vector>,
    pub idf: Vector,
    pub chars: bool,
}

pub fn features(text: &str, chars: bool) -> BTreeSet<String> {
    let mut out = BTreeSet::new();
    for w in text
        .to_ascii_lowercase()
        .split(|c: char| !c.is_ascii_alphabetic())
    {
        if w.len() < 2
            || matches!(
                w,
                "the"
                    | "my"
                    | "and"
                    | "to"
                    | "can"
                    | "you"
                    | "is"
                    | "please"
                    | "me"
                    | "what"
                    | "how"
                    | "of"
                    | "in"
                    | "on"
                    | "that"
                    | "do"
                    | "show"
                    | "could"
                    | "it"
                    | "this"
                    | "for"
            )
        {
            continue;
        }
        out.insert(w.into());
        if chars {
            let s = format!("^{w}$");
            for i in 0..s.len() - 2 {
                out.insert(format!(":{}", &s[i..i + 3]));
            }
        }
    }
    out
}

pub fn normalize(v: &mut Vector) {
    let norm = v.values().map(|n| n * n).sum::<f64>().sqrt();
    for value in v.values_mut() {
        *value /= norm;
    }
}

impl Model {
    pub fn predict(&self, text: &str) -> &str {
        let mut v = Vector::new();
        for key in features(text, self.chars) {
            if let Some(n) = self.idf.get(&key) {
                v.insert(key, *n);
            }
        }
        normalize(&mut v);
        let mut scores: Vec<_> = self
            .weights
            .iter()
            .map(|(label, w)| {
                let similarity = v
                    .iter()
                    .map(|(k, x)| x * w.get(k).unwrap_or(&0.))
                    .sum::<f64>();
                (similarity, label)
            })
            .collect();
        scores.sort_by(|a, b| b.0.total_cmp(&a.0));
        if scores[0].0 < 0.15 || scores[0].0 - scores[1].0 < 0.05 {
            "reject"
        } else {
            scores[0].1
        }
    }
}

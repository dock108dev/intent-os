// Build-host experiment only. No authorization or effects.
// Compare two learned nearest-centroid models on identical prompts.
use serde::{Deserialize, Serialize};
use std::{
    collections::{BTreeMap, BTreeSet},
    hint::black_box,
    time::Instant,
};

type Vector = BTreeMap<String, f64>;
#[derive(Serialize, Deserialize)]
struct Model {
    weights: BTreeMap<String, Vector>,
    idf: Vector,
    chars: bool,
}

fn rows(data: &str) -> impl Iterator<Item = (&str, &str)> {
    data.lines().flat_map(|line| {
        let (label, samples) = line.split_once('\t').unwrap();
        samples.split('|').map(move |s| (label, s))
    })
}

fn features(text: &str, chars: bool) -> BTreeSet<String> {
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

fn normalize(v: &mut Vector) {
    let norm = v.values().map(|n| n * n).sum::<f64>().sqrt();
    for value in v.values_mut() {
        *value /= norm;
    }
}

impl Model {
    fn train(chars: bool) -> Self {
        let mut weights = BTreeMap::<String, Vector>::new();
        for (label, text) in rows(include_str!("intents.tsv")) {
            let v = weights.entry(label.into()).or_default();
            for key in features(text, chars) {
                *v.entry(key).or_default() += 1.;
            }
        }
        let mut idf = Vector::new();
        for v in weights.values() {
            for key in v.keys() {
                *idf.entry(key.clone()).or_default() += 1.;
            }
        }
        for (key, n) in &mut idf {
            *n = (weights.len() as f64 / *n).ln() * if key.starts_with(':') { 0.4 } else { 1. };
        }
        for v in weights.values_mut() {
            for (key, n) in v.iter_mut() {
                *n = n.sqrt() * idf[key];
            }
            normalize(v);
        }
        Self {
            weights,
            idf,
            chars,
        }
    }
    fn predict(&self, text: &str) -> &str {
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

fn main() {
    for chars in [false, true] {
        let model = Model::train(chars);
        let data = serde_json::to_vec(&model).unwrap();
        let start = Instant::now();
        let model: Model = serde_json::from_slice(&data).unwrap();
        let load = start.elapsed();
        let mut first = None;
        let mut count = [0; 2];
        let mut correct = [0; 2];
        let mut times = vec![];
        let train: BTreeSet<_> = rows(include_str!("intents.tsv")).map(|(_, s)| s).collect();
        for (expected, text) in rows(include_str!("holdout.tsv")) {
            assert!(!train.contains(text));
            let i = usize::from(expected == "reject");
            count[i] += 1;
            let started = Instant::now();
            let actual = model.predict(text);
            first.get_or_insert(started.elapsed());
            if expected == actual {
                correct[i] += 1;
            } else {
                println!("{expected} -> {actual} | {text}");
            }
            for _ in 0..100 {
                let start = Instant::now();
                black_box(model.predict(black_box(text)));
                times.push(start.elapsed());
            }
        }
        let first = first.unwrap();
        times.sort();
        println!("chars={chars} training={} bytes={} parse={load:?} first={first:?} p50={:?} p95={:?} supported={}/{} rejected={}/{}",rows(include_str!("intents.tsv")).count(),data.len(),times[times.len()/2],times[times.len()*95/100],correct[0],count[0],correct[1],count[1]);
    }
}

// Build-host experiment only. No authorization or effects.
// Compare two learned nearest-centroid models on identical prompts.
#[path = "../src/words.rs"]
mod words;
use std::{
    collections::{BTreeMap, BTreeSet},
    hint::black_box,
    time::Instant,
};
use words::{features, normalize, Model, Vector};
const BASE: &str = include_str!("intents.tsv");
const EXTRA: &str = include_str!("../model/additional.tsv");
fn rows(data: &str) -> impl Iterator<Item = (&str, &str)> {
    data.lines().filter(|s| !s.is_empty()).flat_map(|line| {
        let (label, samples) = line.split_once('\t').unwrap();
        samples.split('|').map(move |s| (label, s))
    })
}

impl Model {
    fn train(chars: bool, data: &str) -> Self {
        let mut weights = BTreeMap::<String, Vector>::new();
        for (label, text) in rows(data) {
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
}
fn main() {
    if std::env::args().nth(1).as_deref() == Some("--train") {
        let trained = Model::train(false, &format!("{BASE}\n{EXTRA}"));
        let bytes = serde_json::to_vec(&trained).unwrap();
        std::io::Write::write_all(&mut std::io::stdout(), &bytes).unwrap();
        return;
    }
    for chars in [false, true] {
        let model = Model::train(chars, BASE);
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

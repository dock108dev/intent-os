# Intent OS word classifier

Mike approved the local word model for the synthetic Linux VM on [#4](https://github.com/dock108dev/intent-os/issues/4). This is supervised English intent classification for 20 closed classes. The model cannot answer general questions or fetch information.

The inputs are original synthetic phrases written for this repository. The trainer uses 135 samples in [intents.tsv](../examples/intents.tsv) and 111 additional samples in [additional.tsv](additional.tsv), including deliberate repetitions that weight domain terms. Holdouts are excluded from training. The two original feature experiments use only the first set. Training, the runtime and the JSON weights import no third-party model, corpus, tokenizer or model server. No separate license or redistribution grant is asserted. Existing Rust dependencies remain under their respective terms in the locked dependency graph. Keep the entire VM private pending a separate distribution review.

From the repository root, with the pinned toolchain available, reproduce the unquantized f64 asset and check its identity.

```bash
source scripts/env
cargo run --release --locked --manifest-path controller/Cargo.toml --example evaluate -- --train >.cloud/retrained.json
cmp .cloud/retrained.json controller/model/words.json
(cd controller/model && sha256sum -c words.sha256)
```

[Training](../examples/evaluate.rs) normalizes inverse-class-frequency weighted centroids. [Prediction](../src/words.rs) scores word overlap by cosine similarity, abstaining below 0.15 or when the runner-up is within 0.05. Unknown words carry no weight. A [local adapter](../src/broker/local.rs) checks the asset against the binary's embedded digest before parsing anything, classifies the request outside a literal note body and extracts typed slots. [Independent argument checks](../src/broker/grounding.rs) constrain writes. A valid digest assumes a trusted binary. A missing or damaged asset disables language requests until repaired and restarted. No automatic training, network or fallback is available.

This vocabulary is small. Numeric dollars and percentages need explicit units. Negation, synonyms, punctuation, compound requests and ambiguity can trigger rejection or misclassification. Preserve independent policy and use new probes for future model changes.

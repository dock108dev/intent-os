// Only the supervisor has this peer. Never accept a plan, amount, account,
// arbitrary display text or credential over the decision channel.
use super::{boot_time, Broker};
use std::fmt::Write;

fn money(cents: u32) -> String {
    format!("${}.{:02}", cents / 100, cents % 100)
}

impl Broker {
    pub fn report(&self) -> String {
        let mut text = format!(
            "BANK ABC   /   Fictional funds     Balance {} ({} cents)\n",
            money(self.balance),
            self.balance
        );
        if let Some(r) = &self.last {
            writeln!(
                text,
                "\nLast committed withdrawal #{}   {} cents\n{}\n{} -> {}",
                r.sequence,
                r.cents,
                r.id,
                money(r.before),
                money(r.balance)
            )
            .unwrap();
        } else {
            text.push_str("\nNo saved receipt. Earlier activity cannot be inferred.\n");
        }
        text
    }

    // A stopped Home job can discard a late plan. Only expose a proposal
    // after the current job accepts it. This cannot grant consent, change
    // its amount or restart its clock. Home itself remains untrusted.
    pub fn presented(&mut self, id: &str) -> Result<serde_json::Value, String> {
        let p = self
            .pending
            .as_mut()
            .filter(|p| p.id == id && !p.presented && boot_time() < p.deadline)
            .ok_or("Request unavailable.")?;
        p.presented = true;
        Ok(serde_json::json!({"presented":true}))
    }

    // Each view offers at most one immutable request. A refusal never
    // substitutes another proposal, even when Home races a replacement.
    pub fn console(&mut self, command: &str, shown: &mut Option<String>) -> String {
        let mut status = String::new();
        let prior = shown.take();
        if command == "view" {
            if let Some(p) = self.pending.as_ref().filter(|p| p.presented) {
                let left = p.deadline.saturating_sub(boot_time());
                if left.is_zero() {
                    self.invalidate();
                    status = "Expired. No withdrawal made.".into();
                } else {
                    *shown = Some(p.id.clone());
                    status=format!("Pending withdrawal   {} ({} cents)\n{}\n{} -> {}     Expires in {} s at entry",
                        money(p.cents),p.cents,p.id,money(self.balance),money(self.balance-p.cents),left.as_secs());
                }
            } else {
                status = "No pending request.".into();
            }
        } else if let Some((verb, id)) = command.split_once(' ') {
            if matches!(verb, "yes" | "no") && prior.as_deref() == Some(id) {
                status = match self.decide(id, verb == "yes") {
                    Ok(_) if verb == "yes" => "Committed. Match the receipt above.".into(),
                    Ok(_) => "Cancelled. No withdrawal made.".into(),
                    Err(e) => e,
                };
            }
        }
        if status.is_empty() {
            status = "Decision refused. Check the last receipt.".into();
        }
        if !self.current() {
            self.invalidate();
            *shown = None;
            return "-\nEvidence unavailable. Lock and check the saved profile.".into();
        }
        format!(
            "{}\n{}\n{}",
            shown.as_deref().unwrap_or("-"),
            self.report(),
            status
        )
    }
}

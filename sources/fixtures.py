"""Synthetic source logs. All times are local to the fictional game and group."""


def at(clock):
    return f"2026-06-13T{clock}:00-04:00"


def event(key, time, author, kind, text, revision=1, observed="21:04"):
    return dict(id=key, revision=revision, time=at(time), observed=at(observed),
                author=author, kind=kind, text=text)


def snapshot(source, scenario):
    late = scenario == "late"
    observed = "21:12" if late or scenario in ("quiet", "correction") else "21:04"
    if source == "replay":
        scope = "bulletins"
        summary = "Local bulletins"
        rows = [event("A", "18:40", "Park", "update", "Gate open"),
                event("B", "19:00", "Park", "update", "Meet at the pond"),
                event("C", "19:10", "Park", "update", "Walk begins")]
        if late:
            rows.append(event("D", "18:50", "Park", "update", "Late notice: west gate closed",
                              observed=observed))
    elif source == "social":
        scope = "friends"
        summary = ("Three of four selected accounts were available. Sol could not be checked."
                   if scenario == "partial" else "4 of 4 selected accounts · Kai, Jules, Bea, Sol")
        rows = [event("M1", "18:37", "Kai", "meetup", "Saturday meetup at the lake"),
                event("M2", "18:52", "Jules", "meetup", "Bring a picnic at noon"),
                event("T1", "19:15", "Bea", "trip", "Trip photo · Forest trail"),
                event("T2", "19:52", "Kai", "trip", "Trip photo · Stone bridge"),
                event("T3", "20:05", "Bea", "trip", "Trip photo · Sunset"),
                event("R1", "20:35", "Sol", "recipe", "Recipe · Lemon and mint sorbet")]
        if late:
            rows.append(event("M3", "19:05", "Jules", "meetup", "Bring chairs", observed=observed))
    else:
        assert source == "yankees"
        scope = "game-1"
        summary = ("Fourth, tied 1–1 → seventh, Yankees lead 3–2. "
                   "Two outs, runner on second. Updated 9:04 PM.")
        rows = [event("P1", "20:15", "Yankees", "play", "Fifth · Two-run double → 3–1"),
                event("P2", "20:43", "Visitors", "play", "Sixth · Solo homer → 3–2")]
        if scenario == "correction":
            rows[0] = event("P1", "20:15", "Yankees", "play",
                            "Fifth · Scoring correction: two-run single and error → 3–1",
                            revision=2, observed=observed)
            summary = "Seventh · Yankees lead 3–2. Scoring correction at 9:12 PM."
        elif scenario == "quiet":
            summary = "Quiet half-inning · Yankees still lead 3–2 after seven · 9:12 PM."
        elif scenario == "final":
            observed = "22:00"
            summary = "Final · Yankees win 3–2 · 10:00 PM."
        elif scenario == "newgame":
            observed = "22:30"
            scope = "game-2"
            summary = "New game · First, Yankees lead 1–0. One out, bases empty · 10:30 PM."
            rows = [event("P1", "22:28", "Yankees", "play", "First · Solo homer → 1–0",
                          observed=observed)]
    if scenario == "empty":
        rows = []
    return dict(account="guest" if scenario == "switch" else "demo", scope=scope,
                observed=at(observed), summary=summary, events=rows)

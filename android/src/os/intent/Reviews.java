package os.intent;

import android.widget.LinearLayout;
import java.io.IOException;
import java.util.*;
import org.json.*;

/** Each Review owns exactly one immutable broker reply, including its scope and revisions. */
final class Reviews {
    private final Home home;
    private final ReviewStore store;
    private LinearLayout panel;

    Reviews(Home home) {
        this.home = home;
        store = new ReviewStore(home.getFilesDir());
    }

    private void start(String title) { panel = home.card("Synthetic · " + title); }
    private void text(String body) { panel.addView(home.label(body, 17, 0xfff1f9fc)); }
    private void caption(String body) { panel.addView(home.label(body, 14, 0xffacc4ce)); }
    private void button(String title, Runnable click) {
        panel.addView(home.action(title, false, v -> click.run()));
    }
    private void done() { button("Done", home::dismissCard); }
    private void failure() {
        start("Review unavailable");
        text("Could not read or save history. Reopen to check your progress.");
        done();
    }

    void saved() {
        start("Saved reviews");
        caption("Offline copies · No fresh check");
        try {
            JSONObject root = store.all();
            int count = 0;
            for (Iterator<String> keys = root.keys(); keys.hasNext();) {
                JSONObject data = root.getJSONObject(keys.next()).optJSONObject("cache");
                if (data == null) continue;
                count++;
                String source = data.getString("source");
                button(source + " · " + data.getString("account") + " · " + data.getString("scope")
                        + "\n" + stamp(data), () -> open(source, data, true));
            }
            if (count == 0) text("No saved reviews yet.");
            done();
        } catch (IOException | JSONException error) { failure(); }
    }

    private static String stamp(JSONObject w) { return w.optString("observed").replace("T", " "); }

    void open(String view, JSONObject data, boolean cached) {
        try {
            new Review(view, data, cached).begin();
        } catch (IOException | JSONException error) { failure(); }
    }

    private final class Review {
        final JSONObject window;
        final boolean cached, writable, sports;
        final String view;
        final List<JSONObject> all = new ArrayList<>(), pending = new ArrayList<>(), unseen = new ArrayList<>();
        JSONObject state;

        Review(String view, JSONObject window, boolean cached) {
            this.window = window;
            this.view = view;
            this.cached = cached;
            sports = "yankees".equals(view);
            writable = !cached && ReviewStore.complete(window);
        }

        void begin() throws IOException, JSONException {
            JSONArray rows = window.getJSONArray("events");
            for (int i = 0; i < rows.length(); i++) {
                JSONObject event = rows.getJSONObject(i);
                if ("yankees".equals(window.getString("source"))
                        || event.getString("time").compareTo("2026-06-13T18:30:00-04:00") >= 0)
                    all.add(event);
            }
            if (writable && view.equals("score")) {
                start("Score lookup");
                text(window.getString("summary"));
                button("Scoring log", () -> detail(all));
                done();
                return;
            }
            if (writable && view.equals("feed") && !all.isEmpty()) {
                post(0);
                return;
            }
            state = store.state(window);
            if (writable || (!cached && "denied".equals(window.getString("coverage"))))
                store.save(window, "check", all);
            if (writable && !sports && !state.optBoolean("start")) {
                start("Choose a starting point");
                text("No prior visit available for " + window.getString("account") + " · "
                        + window.getString("scope") + ".");
                caption("This device remembers only your local reviews.");
                button("Since 6:30 PM", () -> {
                    if (save("start", all)) summary(false);
                });
                done();
                return;
            }
            summary(false);
        }

        private void post(int index) {
            start("Feed · Since 6:30 PM");
            caption(window.optString("summary"));
            item(all.get(index));
            caption((index+1) + " of " + all.size());
            if (index+1 < all.size()) button("Next post", () -> post(index+1));
            done();
        }

        private boolean save(String field, List<JSONObject> rows) {
            try {
                store.save(window, field, rows);
                state = store.state(window);
                return true;
            } catch (IOException | JSONException error) { failure(); return false; }
        }

        private void heading() {
            start((sports ? "Yankees" : view.equals("social") ? "Selected posts" : "Replay")
                    + " · " + window.optString("account") + " / " + window.optString("scope"));
            String coverage = window.optString("coverage");
            if (cached) caption("Cached offline · No fresh check · " + stamp(window));
            else if (writable) caption("Complete · " + stamp(window));
            else {
                text(("stale".equals(window.optString("freshness")) ? "stale · " : "")
                        + coverage + (window.optString("reason").isEmpty() ? "" : " · " + window.optString("reason")));
                JSONArray missing = window.optJSONArray("missing");
                if (missing.length() > 0) caption("Missing " + missing.optString(0));
                caption("As of " + stamp(window) + "\nLast successful check · " + state.optString("check", "none"));
            }
        }

        private void summary(boolean full) {
            pending.clear();
            unseen.clear();
            for (JSONObject e : all) {
                if (!ReviewStore.includes(state, "ack", e)) {
                    pending.add(e);
                    if (!ReviewStore.includes(state, "viewed", e)) unseen.add(e);
                }
            }
            List<JSONObject> shown = !writable || full ? all : unseen;
            heading();
            if (!sports && !view.equals("score") && (writable || cached || state.optBoolean("start")))
                caption("Since 6:30 PM · Selected scope only");
            if (!window.optString("summary").isEmpty()) text(window.optString("summary"));
            if (!writable) caption("Read only · Progress unchanged");
            if (writable && !full && pending.isEmpty()) {
                if (!sports || !window.optString("summary").startsWith("Quiet"))
                    text("Verified · Nothing new in this scope.");
            } else if (shown.isEmpty() && writable) {
                text("All viewed · Not marked caught up");
            } else if (!shown.isEmpty()) {
                if (sports || view.equals("score")) {
                    for (JSONObject e : shown) text(e.optString("text"));
                    button("See the scoring plays", () -> detail(shown));
                } else {
                    text(shown.size() + (full ? " in full window" : writable ? " unseen" : " available")
                            + " · " + ids(shown));
                    if ("social".equals(view)) {
                        List<JSONObject> meet = group(shown, "meetup");
                        text(meet.size() + " meetup updates · " + group(shown, "trip").size()
                                + " trip photos · " + group(shown, "recipe").size()
                                + (group(shown, "recipe").size() == 1 ? " recipe" : " recipes"));
                        if (!meet.isEmpty()) button("Open meetup posts", () -> detail(meet));
                        button("See all " + shown.size(), () -> detail(shown));
                    } else {
                        for (JSONObject e : shown)
                            button("Open " + e.optString("id"), () -> detail(Collections.singletonList(e)));
                    }
                }
            }
            if (!full && writable && all.size() > unseen.size()) button("Full window", () -> summary(true));
            if (writable && !shown.isEmpty()) acknowledge(shown);
            else done();
        }

        private List<JSONObject> group(List<JSONObject> rows, String kind) {
            List<JSONObject> found = new ArrayList<>();
            for (JSONObject row : rows) if (kind.equals(row.optString("kind"))) found.add(row);
            return found;
        }

        private String ids(List<JSONObject> rows) {
            List<String> ids = new ArrayList<>();
            for (JSONObject e : rows) ids.add(e.optString("id"));
            return String.join(" ", ids);
        }

        private void item(JSONObject e) {
            caption(e.optString("id") + " v" + e.optInt("revision") + " · " + e.optString("author")
                    + " · " + e.optString("time").substring(11,16));
            text(e.optString("text"));
        }

        private void detail(List<JSONObject> rows) {
            if (writable && !view.equals("score") && !save("viewed", rows)) return;
            if (view.equals("score")) start("Scoring log");
            else heading();
            for (JSONObject e : rows) item(e);
            caption("End of selection");
            if (writable && !view.equals("score")) {
                button("Back to summary", () -> summary(false));
                acknowledge(rows);
            } else done();
        }

        private void acknowledge(List<JSONObject> displayed) {
            List<JSONObject> frozen = new ArrayList<>(displayed);
            LinearLayout row = home.row();
            row.addView(home.action("Mark caught up", true, v -> {
                if (save("ack", frozen)) {
                    start("Marked caught up");
                    text("Saved on this device · " + ids(frozen));
                    done();
                }
            }));
            row.addView(home.action("Done", false, v -> home.dismissCard()), home.flexible());
            panel.addView(row);
        }
    }
}

package os.intent;

import java.io.*;
import java.nio.file.Files;
import java.util.*;
import org.json.*;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Bounded fixture catalog. One private file, re-read for every transaction on Home's UI thread. */
final class ReviewStore {
    private final File file;

    ReviewStore(File parent) { file = new File(parent, "reviews"); }

    JSONObject all() throws IOException, JSONException {
        if (!file.exists()) return new JSONObject();
        if (Files.size(file.toPath()) > 1024 * 1024) throw new IOException();
        JSONObject root = parse(Files.readString(file.toPath(), UTF_8));
        for (String scope : root.keySet()) {
            JSONArray parts = new JSONArray(scope, STRICT);
            require(parts.length() == 3 && parts.toString().equals(scope));
            for (int i = 0; i < 3; i++) require(!parts.getString(i).isBlank());
            JSONObject row = root.getJSONObject(scope);
            for (String field : row.keySet()) {
                switch (field) {
                    case "start" -> require(row.get(field) instanceof Boolean);
                    case "check" -> require(!row.getString(field).isBlank());
                    case "viewed", "ack" -> {
                        JSONObject revisions = row.getJSONObject(field);
                        for (String id : revisions.keySet()) {
                            require(!id.isBlank());
                            revision(revisions.get(id));
                        }
                    }
                    case "cache" -> {
                        JSONObject w = row.getJSONObject(field);
                        validateCache(w);
                        require(scope.equals(key(w)) && w.getString("observed").equals(row.getString("check")));
                    }
                    default -> throw new JSONException("Unknown review field");
                }
            }
        }
        return root;
    }

    private static final JSONParserConfiguration STRICT = new JSONParserConfiguration()
            .withStrictMode().withMaxNestingDepth(12).withOverwriteDuplicateKey(false);

    static JSONObject parse(String value) {
        return new JSONObject(value, STRICT);
    }

    private static void require(boolean valid) {
        if (!valid) throw new JSONException("Invalid saved review");
    }

    private static void revision(Object value) {
        require(value instanceof Integer n && n > 0);
    }

    private static void validateCache(JSONObject w) {
        var strings = Set.of("account", "scope", "source", "window", "observed", "summary",
                "coverage", "freshness", "reason");
        require(w.length() == strings.size() + 2);
        for (String name : strings) w.getString(name);
        require(w.getJSONArray("missing").isEmpty() && complete(w));
        JSONArray events = w.getJSONArray("events");
        require(events.length() <= 12);
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < events.length(); i++) {
            JSONObject e = events.getJSONObject(i);
            require(e.length() == 7 && seen.add(e.getString("id")));
            for (String name : List.of("id", "time", "observed", "kind", "author", "text"))
                require(!e.getString(name).isBlank());
            revision(e.get("revision"));
        }
    }

    private static String key(JSONObject window) throws JSONException {
        return new JSONArray().put(window.getString("source")).put(window.getString("account"))
                .put(window.getString("scope")).toString();
    }

    JSONObject state(JSONObject window) throws IOException, JSONException {
        JSONObject found = all().optJSONObject(key(window));
        return found == null ? new JSONObject() : found;
    }

    static boolean complete(JSONObject window) {
        return "complete".equals(window.optString("coverage")) && "fresh".equals(window.optString("freshness"))
                && window.optJSONArray("missing").length() == 0;
    }

    // The offline preview counts exactly the revisions Home would offer.
    static List<JSONObject> items(JSONObject window) {
        List<JSONObject> items = new ArrayList<>();
        JSONArray events = window.getJSONArray("events");
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.getJSONObject(i);
            if ("yankees".equals(window.getString("source")) ||
                    event.getString("time").compareTo("2026-06-13T18:30:00-04:00") >= 0)
                items.add(event);
        }
        return items;
    }

    static boolean unseen(JSONObject state, JSONObject event) {
        return !includes(state, "ack", event) && !includes(state, "viewed", event);
    }

    static boolean includes(JSONObject state, String field, JSONObject event) {
        JSONObject revisions = state.optJSONObject(field);
        return revisions != null && revisions.optInt(event.optString("id")) >= event.optInt("revision");
    }

    // An earlier page cannot lower the revision already committed. No timestamp watermark.
    void save(JSONObject window, String field, List<JSONObject> displayed) throws IOException, JSONException {
        JSONObject root = all();
        String key = key(window);
        JSONObject state = root.optJSONObject(key);
        if (state == null) state = new JSONObject();
        if ("denied".equals(window.getString("coverage"))) {
            state.remove("cache");
        } else {
            if (!complete(window)) throw new IOException();
            if ("check".equals(field)) {
                if (window.getString("observed").compareTo(state.optString("check")) >= 0)
                    state.put("check", window.getString("observed")).put("cache", window);
            } else if ("start".equals(field)) {
                state.put("start", true);
            } else {
                JSONObject revisions = state.optJSONObject(field);
                if (revisions == null) revisions = new JSONObject();
                for (JSONObject event : displayed) {
                    if (!includes(state, field, event))
                        revisions.put(event.getString("id"), event.getInt("revision"));
                }
                state.put(field, revisions);
            }
        }
        root.put(key, state);
        SavedFile.save(file.toPath(),root.toString());
    }
}

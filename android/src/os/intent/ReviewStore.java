package os.intent;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import org.json.*;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Bounded fixture catalog. One private file, re-read for every transaction on Home's UI thread. */
final class ReviewStore {
    private final File file;

    ReviewStore(File parent) { file = new File(parent, "reviews"); }

    JSONObject all() throws IOException, JSONException {
        if (!file.exists()) return new JSONObject();
        return new JSONObject(new String(Files.readAllBytes(file.toPath()), UTF_8));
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
        File tmp = new File(file.getParentFile(), "reviews.pending");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(root.toString().getBytes(UTF_8));
            out.getFD().sync();
        }
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE);
    }
}

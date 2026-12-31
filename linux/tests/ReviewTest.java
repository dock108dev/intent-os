package os.intent;

import java.nio.file.*;
import org.json.*;

public final class ReviewTest {
    public static void main(String[] args) throws Exception {
        var store = new ReviewStore(Path.of(".").toFile());
        Path file = Path.of("reviews");
        String key = "[\"replay\",\"demo\",\"bulletins\"]";
        String prefix = "{" + JSONObject.quote(key) + ":";
        String valid = prefix + "{\"start\":true,\"ack\":{\"A\":2},\"viewed\":{\"B\":1}}}";
        Files.writeString(file, valid);
        var state = store.all().getJSONObject(key);
        assert ReviewStore.includes(state, "ack", new JSONObject().put("id","A").put("revision",2));
        assert !ReviewStore.includes(state, "ack", new JSONObject().put("id","A").put("revision",3));
        JSONObject seen = new JSONObject().put("id", "B").put("revision", 1);
        assert !ReviewStore.unseen(state, seen);
        assert ReviewStore.unseen(state, new JSONObject().put("id", "B").put("revision", 2));
        assert !ReviewStore.unseen(state, new JSONObject().put("id", "A").put("revision", 2));
        JSONObject earlier = new JSONObject().put("time", "2026-06-13T18:29:59-04:00");
        JSONObject boundary = new JSONObject().put("time", "2026-06-13T18:30:00-04:00");
        JSONObject window = new JSONObject().put("events", new JSONArray().put(earlier).put(boundary));
        assert ReviewStore.items(window.put("source", "social")).equals(java.util.List.of(boundary));
        assert ReviewStore.items(window.put("source", "yankees")).size() == 2;
        for (String bad : new String[]{"null", "{}", "true", "0", "-1", "1.5", "2147483648", "\"1\""})
            reject(store, file, valid.replace(":2", ":" + bad));
        for (String bad : new String[]{"{} more", "{'x':1}", "{x:1}", "{,}", "{\"x\":1,\"x\":2}",
                prefix + "{\"extra\":1}}", prefix + "{\"start\":null}}", prefix + "{\"cache\":{}}}"})
            reject(store, file, bad);
        Files.delete(file);
        System.out.println("Saved history and invalid records checked");
    }

    static void reject(ReviewStore store, Path file, String bad) throws Exception {
        Files.writeString(file, bad);
        try {
            store.all();
            throw new AssertionError("Invalid history accepted");
        } catch (JSONException expected) {
            assert Files.readString(file).equals(bad);
        }
    }
}

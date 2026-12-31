package os.intent;

import org.json.JSONObject;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reuse the application readers on an isolated copy before export or import. */
public final class ProfileCheck {
    public static void main(String[] args) throws IOException {
        JSONObject reviews = new ReviewStore(new File(".")).all();
        int windows = 0, total = 0, unseen = 0;
        for (String scope : reviews.keySet()) {
            JSONObject state = reviews.getJSONObject(scope);
            JSONObject cache = state.optJSONObject("cache");
            if (cache == null) continue;
            windows++;
            for (JSONObject item : ReviewStore.items(cache)) {
                total++;
                if (ReviewStore.unseen(state, item)) unseen++;
            }
        }
        File rover = new File("rover");
        RoverGame game = rover.exists() ? RoverGame.open(rover) : null;
        for (String name : new String[]{"notes","dashboard.txt"}) {
            Path file = Path.of(name);
            if (!Files.exists(file)) continue;
            String data = Files.readString(file);
            if (data.isBlank() || data.chars().anyMatch(c -> c != '\n' && Character.isISOControl(c)))
                throw new IOException("Invalid saved text");
        }
        // Fixed labels, numbers and reconstructed board only. Never echo saved text.
        System.out.println("Notes: " + presence("notes") + "    Pin: " + presence("dashboard.txt"));
        System.out.println("Saved review windows: " + windows + "    Unseen: " + unseen + " of " + total);
        System.out.println("Rover: " + (game == null ? "none" : game.state().replace("·", "/")));
    }

    private static String presence(String name) {
        return Files.exists(Path.of(name)) ? "present" : "none";
    }
}

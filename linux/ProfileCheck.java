package os.intent;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reuse the application readers on an isolated copy before export or import. */
public final class ProfileCheck {
    public static void main(String[] args) throws IOException {
        new ReviewStore(new File(".")).all();
        File rover = new File("rover");
        if (rover.exists()) RoverGame.open(rover);
        for (String name : new String[]{"notes","dashboard.txt"}) {
            Path file = Path.of(name);
            if (!Files.exists(file)) continue;
            String data = Files.readString(file);
            if (data.isBlank() || data.chars().anyMatch(c -> c != '\n' && Character.isISOControl(c)))
                throw new IOException("Invalid saved text");
        }
    }
}

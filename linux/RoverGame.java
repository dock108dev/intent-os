package os.intent;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** One local puzzle. All input is serialized on Home's UI thread. */
final class RoverGame {
    private static final String[] HEADINGS = {"North", "East", "South", "West"};
    private static final int[] DX = {0, 1, 0, -1}, DY = {-1, 0, 1, 0};
    private final String session;
    private final List<String> receipts = new ArrayList<>();
    private int x = 0, y = 1, heading = 0;

    private RoverGame(String session) {
        this.session = session;
    }

    int x() { return x; }
    int y() { return y; }
    int heading() { return heading; }
    int remaining() { return 3 - receipts.size(); }
    boolean charged() { return x == 2 && y == 1; }
    boolean finished() { return charged() || remaining() == 0; }

    String state() {
        return "" + (char)('A' + x) + (y + 1) + " · " + HEADINGS[heading] + " · "
                + remaining() + (remaining() == 1 ? " move left" : " moves left");
    }

    String goal() {
        if (charged()) return "Docked at C2. Charging!";
        if (finished()) return "Out of moves. Try another route.";
        int tiles = 2 - x + Math.abs(y - 1);
        return "Charging pad C2 is " + tiles + (tiles == 1 ? " tile" : " tiles")
                + " away. No turning on loose ground (B2).";
    }

    String hint() {
        if (finished()) return goal();
        if (y != 1 || 2 - x + (heading == 1 ? 0 : 1) > remaining())
            return "Too few moves to dock. Start a new game to try again.";
        if (heading == 1) return "Go straight east to C2. You can cross the loose ground.";
        return "Rotate right, then drive straight twice. A detour needs at least four steps.";
    }

    // Never sent to the planner. Capture before starting a turn, including chat latency.
    private String version() { return session + ":" + receipts.size() + ":"; }
    String snapshot() { return version() + UUID.randomUUID(); }

    private boolean current(String token) {
        if (!token.startsWith(version())) return false;
        String id = token.substring(version().length());
        try {
            if (!UUID.fromString(id).toString().equals(id)) return false;
        } catch (IllegalArgumentException invalid) {
            return false;
        }
        for (String saved : receipts)
            if (saved.contains(":" + id + " ")) return false;
        return true;
    }

    private String step(String action) {
        if (finished()) return "Game over. Start a new game to move.";
        switch (action) {
            case "left":
            case "right":
                if (x == 1 && y == 1) return "No turning on loose ground.";
                heading = (heading + (action.equals("right") ? 1 : 3)) % 4;
                return null;
            case "forward":
                int nx = x + DX[heading], ny = y + DY[heading];
                if (nx < 0 || nx > 2 || ny < 0 || ny > 2) return "Edge of the board. Turn first.";
                x = nx;
                y = ny;
                return null;
            default: return "Unknown move.";
        }
    }

    private String receipt(String token, String action) {
        return token + " " + action + " " + x + y + heading;
    }

    private static final String STALE = "Board changed. Choose a fresh move.";
    String play(File file, String action, String token) throws IOException {
        if (token == null) return STALE;
        for (String saved : receipts) {
            if (saved.startsWith(token + " ")) {
                if (!saved.startsWith(token + " " + action + " ")) return STALE;
                return "Already saved. No extra move used.";
            }
        }
        if (!current(token)) return STALE;
        if (action.equals("retry")) {
            if (receipts.isEmpty()) return "No move to retry.";
            String[] last = receipts.get(receipts.size() - 1).split(" ");
            return play(file, last[1], last[0]);
        }
        String error = step(action);
        if (error != null) return error;
        receipts.add(receipt(token, action));
        save(file);
        return action.equals("forward") ? "Moved forward one tile." : "Rotated " + action + ".";
    }

    // At most three receipts. A single rename publishes the move and its retry result.
    private void save(File file) throws IOException {
        File pending = new File(file.getParentFile(), file.getName() + ".pending");
        String data = session + "\n" + String.join("\n", receipts);
        try (FileOutputStream out = new FileOutputStream(pending)) {
            out.write(data.getBytes(StandardCharsets.UTF_8));
            out.getFD().sync();
        }
        Files.move(pending.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE);
    }

    static RoverGame start(File file) throws IOException {
        RoverGame game = new RoverGame(UUID.randomUUID().toString());
        game.save(file);
        return game;
    }

    static RoverGame open(File file) throws IOException {
        if (!file.exists()) return start(file);
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        if (lines.isEmpty() || lines.size() > 4) throw new IOException();
        try {
            if (!UUID.fromString(lines.get(0)).toString().equals(lines.get(0))) throw new IOException();
        } catch (IllegalArgumentException invalid) {
            throw new IOException("Invalid game identity");
        }
        RoverGame game = new RoverGame(lines.get(0));
        for (int i = 1; i < lines.size(); i++) {
            String[] fields = lines.get(i).split(" ");
            if (fields.length != 3 || !game.current(fields[0])
                    || game.step(fields[1]) != null
                    || !lines.get(i).equals(game.receipt(fields[0], fields[1]))) throw new IOException();
            game.receipts.add(lines.get(i));
        }
        return game;
    }
}

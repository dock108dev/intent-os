package os.intent;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public final class RoverTest {
    public static void main(String[] args) throws IOException {
        File save = new File(args[0]);
        RoverGame game = RoverGame.open(save);
        if (args[1].equals("restart")) {
            assert game.state().equals("B2 · East · 1 move left");
            assert game.play(save, "retry", game.snapshot()).contains("Already saved");
            assert game.play(save, "left", game.snapshot()).contains("No turning");
            assert game.remaining() == 1;
            game.play(save, "forward", game.snapshot());
            assert game.charged() && game.remaining() == 0;
            assert game.play(save, "forward", game.snapshot()).contains("Game over");
            System.out.println("Offline retry, illegal move and docking passed in a fresh JVM");
            return;
        }

        assert game.state().equals("A2 · North · 3 moves left");
        assert game.goal().contains("2 tiles");
        assert game.hint().contains("Rotate right");
        assert game.remaining() == 3;
        String chat = game.snapshot(), pointer = game.snapshot();
        game.play(save, "right", pointer);
        assert game.play(save, "forward", chat).contains("Choose a fresh move");
        assert game.play(save, "right", pointer).contains("Already saved");
        assert game.play(save, "left", pointer).contains("Choose a fresh move");
        String reusedId = pointer.replace(":0:", ":1:");
        assert game.play(save, "forward", reusedId).contains("Choose a fresh move");
        assert game.play(save, "forward", reusedId.substring(0, reusedId.lastIndexOf(':') + 1))
                .contains("Choose a fresh move");
        assert game.state().equals("A2 · East · 2 moves left");
        game = RoverGame.open(save); // board hidden
        String fresh = game.snapshot();
        game.play(save, "forward", fresh);
        assert RoverGame.open(save).state().equals("B2 · East · 1 move left");
        assert game.play(save, "right", pointer).contains("Already saved");
        assert game.remaining() == 1;

        game = RoverGame.start(save);
        assert game.play(save, "right", pointer).contains("Choose a fresh move");
        game.play(save, "forward", game.snapshot());
        assert game.play(save, "forward", game.snapshot()).contains("Edge");
        assert game.play(save, "warp", game.snapshot()).contains("Unknown");
        assert game.state().equals("A1 · North · 2 moves left");

        game = RoverGame.start(save);
        chat = game.snapshot();
        game.play(save, "right", chat);
        game = RoverGame.open(save);
        pointer = game.snapshot();
        game.play(save, "forward", pointer);
        assert game.state().equals("B2 · East · 1 move left");
        // Death after writing the temporary file must still expose the previous complete move.
        Files.write(new File(args[0] + ".pending").toPath(), new byte[]{1, 2});
        System.out.println("Pointer/chat order, stale command, hints, session and retry checks passed");
    }
}

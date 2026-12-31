package os.intent;

import java.nio.file.*;

/** Exit the disposable client without closing Swing. Reopen over the same files. */
public final class Restart extends Smoke {
    public static void main(String[] args) throws Exception {
        app=args[0];
        launch("recording");
        try {
            if(args[1].equals("interrupt")) {
                ask(0);
                click("Since 6:30 PM");
                scene("late");
                click("Mark caught up");
                expect("A   B   C");
                ask(3);
                ask(7);
                click("Forward");
                expect("B2 · East · 1 move left");
                Files.writeString(Path.of("reviews.pending"),"{");
                Files.writeString(Path.of("rover.pending"),"incomplete");
                Runtime.getRuntime().halt(0);
            }
            scene("late");
            ask(0);
            expect("1 unseen   /   D");
            ask(10);
            expect("No extra move");
            expect("B2 · East · 1 move left");
            System.out.println("Abrupt exit, incomplete writes and chat-first retry passed in a new JVM");
        } finally {ui(d::close);}
    }
}

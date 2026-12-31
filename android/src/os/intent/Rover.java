package os.intent;

import android.app.AlertDialog;
import android.graphics.*;
import android.view.View;
import android.widget.LinearLayout;
import java.io.File;
import java.io.IOException;

final class Rover {
    private static final int MINT = 0xff76f0ce, WHITE = 0xfff1f9fc, GOLD = 0xffffc39e;
    private final Home home;
    private final File file;

    Rover(Home home) {
        this.home = home;
        file = new File(home.getFilesDir(), "rover");
    }

    String snapshot() {
        try {
            return file.exists() ? RoverGame.open(file).snapshot() : null;
        } catch (IOException error) {
            return null;
        }
    }

    void show(String action, String token) {
        display(action, token, action.equals("board"));
    }

    private void display(String action, String token, boolean board) {
        try {
            RoverGame game = RoverGame.open(file);
            String message;
            switch (action) {
                case "resume":
                case "board":
                    message = game.goal();
                    break;
                case "hide": message = "Try “Move forward one tile.”"; break;
                case "hint": message = game.hint(); break;
                default:
                    message = game.play(file, action, token);
                    if (game.finished()) message += " " + game.goal();
            }
            LinearLayout panel = home.card("Rover · Saved on device");
            panel.addView(home.label(game.state(), 20, WHITE));
            panel.addView(home.label(message, 16, WHITE));
            if (board) {
                panel.addView(new Board(game), -1, home.dp(176));
                if (!game.finished()) {
                    LinearLayout moves = home.row();
                    button(moves, "Rotate left", game, "left", true);
                    button(moves, "Forward", game, "forward", true);
                    button(moves, "Rotate right", game, "right", true);
                    panel.addView(moves);
                }
            }
            LinearLayout options = home.row();
            button(options, board ? "Hide board" : "Show the board", game, board ? "hide" : "board", !board);
            if (!game.finished()) button(options, "Give me a hint", game, "hint", board);
            panel.addView(options);
            if (action.equals("resume"))
                panel.addView(home.action("Play here in chat", false, v -> show("hide", null)));
            if (game.remaining() < 3) {
                String retry = game.snapshot();
                panel.addView(home.action("Retry last move", false, v -> display("retry", retry, board)));
            }
            LinearLayout end = home.row();
            end.addView(home.action("New game", false, v -> confirmRestart()), home.flexible());
            end.addView(home.action("Done", false, v -> home.dismissCard()), home.flexible());
            panel.addView(end);
        } catch (IOException error) {
            unavailable();
        }
    }

    private void unavailable() {
        LinearLayout panel = home.card("Rover · Save unavailable");
        panel.addView(home.label("Reopen the board to check your last move.", 16, GOLD));
        panel.addView(home.action("Done", false, v -> home.dismissCard()));
    }

    private void button(LinearLayout row, String label, RoverGame game, String action, boolean board) {
        String token = game.snapshot();
        row.addView(home.action(label, action.equals("forward") || action.equals("board"),
                v -> display(action, token, board)), home.flexible());
    }

    private void confirmRestart() {
        new AlertDialog.Builder(home).setMessage("Replace this saved game?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Start over", (dialog, which) -> {
                    try {
                        RoverGame.start(file);
                        show("board", null);
                    } catch (IOException error) {
                        unavailable();
                    }
                }).show();
    }

    private final class Board extends View {
        private final RoverGame game;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Board(RoverGame game) {
            super(home);
            this.game = game;
            setContentDescription("Rover " + game.state() + ". Loose ground B2. Charger C2.");
        }

        @Override protected void onDraw(Canvas canvas) {
            float tile = Math.min(getWidth(), getHeight()) / 3.5f;
            canvas.translate((getWidth() - 3 * tile) / 2, .4f * tile);
            canvas.scale(tile, tile);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(.26f);
            for (int i = 0; i < 3; i++) {
                paint.setColor(0xffacc4ce);
                canvas.drawText("" + (char)('A' + i), i + .5f, -.09f, paint);
                canvas.drawText("" + (i + 1), -.18f, i + .59f, paint);
                for (int j = 0; j < 3; j++) {
                    paint.setColor(j == 1 && i == 1 ? 0xff68513b :
                            j == 1 && i == 2 ? 0xff175d58 : 0xff243e50);
                    canvas.drawRoundRect(i+.04f, j+.04f, i+.96f, j+.96f, .12f, .12f, paint);
                }
            }
            paint.setColor(GOLD);
            for (int i = 0; i < 12; i++)
                canvas.drawCircle(1.17f + .21f*(i%4), 1.24f + .23f*(i/4) + .06f*(i%2), .05f, paint);
            paint.setColor(MINT);
            Path bolt = new Path();
            bolt.moveTo(2.60f, 1.14f);
            bolt.lineTo(2.26f, 1.54f);
            bolt.lineTo(2.48f, 1.54f);
            bolt.lineTo(2.40f, 1.86f);
            bolt.lineTo(2.74f, 1.42f);
            bolt.lineTo(2.52f, 1.42f);
            bolt.close();
            canvas.drawPath(bolt, paint);
            canvas.translate(game.x()+.5f, game.y()+.5f);
            canvas.rotate(game.heading()*90);
            paint.setColor(0xff08151f);
            canvas.drawRoundRect(-.33f, -.20f, .33f, .26f, .1f, .1f, paint);
            paint.setColor(WHITE);
            canvas.drawRoundRect(-.19f, -.22f, .19f, .29f, .06f, .06f, paint);
            paint.setColor(0xff136373);
            canvas.drawCircle(0, .05f, .1f, paint);
            paint.setColor(MINT);
            Path nose = new Path();
            nose.moveTo(0, -.43f);
            nose.lineTo(-.19f, -.24f);
            nose.lineTo(.19f, -.24f);
            nose.close();
            canvas.drawPath(nose, paint);
        }
    }
}

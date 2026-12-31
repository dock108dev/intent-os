package os.intent;

import android.app.Activity;
import android.app.Instrumentation;
import android.os.Bundle;
import android.util.Base64;
import java.nio.charset.StandardCharsets;

/** Debug instrumentation uses the same adapter and cannot approve withdrawals. */
public final class Headless extends Instrumentation implements Bridge.Listener {
    private Bridge bridge;
    private final StringBuilder output = new StringBuilder();

    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        bridge = new Bridge(getTargetContext(), this);
        bridge.submit(new String(Base64.decode(args.getString("request"), Base64.DEFAULT), StandardCharsets.UTF_8));
    }

    public void review(String view, org.json.JSONObject window) {
        output.append("Synthetic · ").append(window).append("\n");
    }

    public void rover(String command) {
        output.append("Open Home to play. No turn spent.\n");
    }

    public void progress(String message) {}

    public void result(String type, String title, String body) {
        output.append(title).append("\n").append(body).append("\n");
    }

    public void approval(String detail, String label) {
        output.append("Declined. Use the launcher to approve.\n");
        bridge.decide(false);
    }

    public void done(String error) {
        Bundle report = new Bundle();
        report.putString("stream", "\n" + Bridge.mode(getTargetContext()) + "\n" + output +
            (error == null ? "" : error + "\n"));
        bridge.close();
        finish(error == null ? Activity.RESULT_OK : Activity.RESULT_CANCELED, report);
    }
}

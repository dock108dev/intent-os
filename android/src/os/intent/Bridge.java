package os.intent;

import android.content.*;
import android.media.AudioManager;
import android.os.*;
import java.util.Locale;
import java.util.concurrent.*;
import org.json.*;

final class Bridge {
    interface Listener {
        void progress(String message);
        void review(String view, JSONObject window);
        void rover(String command);
        void result(String type, String title, String body);
        void approval(String description, String approveLabel);
        void done(String error);
    }

    private final Context context;
    private final Listener listener;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Channel channel = new Channel();
    private volatile int generation;
    private String pending;
    private boolean settling;

    Bridge(Context context, Listener listener) {
        this.context = context.getApplicationContext();
        this.listener = listener;
    }

    private static SharedPreferences store(Context context) {
        return context.getSharedPreferences("local", Context.MODE_PRIVATE);
    }

    static String mode(Context context) {
        return store(context).getString("mode", "Ready");
    }

    static String notes(Context context) {
        return store(context).getString("notes", "No notes yet.");
    }

    void submit(String prompt) {
        request(prompt, null, false);
    }

    void decide(boolean approve) {
        if (pending == null) return;
        String id = pending;
        pending = null;
        settling = true;
        request(null, id, approve);
    }

    void cancel() {
        if (settling) return;
        if (pending != null) { decide(false); return; }
        generation++;
        channel.stop();
        listener.done("Stopped. Completed steps are kept.");
    }

    void close() {
        generation++;
        channel.stop();
        worker.shutdownNow();
    }

    private void post(int task, Runnable update) {
        ui.post(() -> { if (task == generation) update.run(); });
    }

    private void finish(int task, String error) {
        post(task, () -> {
            settling = false;
            listener.done(error);
        });
    }

    private void request(String prompt, String id, boolean approve) {
        int task = ++generation;
        worker.submit(() -> {
            if (task != generation) return;
            JSONObject response;
            try {
                JSONObject message = id == null
                    ? new JSONObject().put("op", "plan").put("prompt", prompt)
                    : new JSONObject().put("op", "decide").put("id", id).put("approve", approve);
                response = channel.call(context, message);
                String provider = response.getString("mode");
                post(task, () -> store(context).edit().putString("mode", provider).apply());
            } catch (Exception error) {
                post(task, () -> store(context).edit().putString("mode", "Offline").apply());
                finish(task, approve ? "Receipt unavailable. Check the fictional balance before retrying."
                        : "Controller unavailable. Saved notes are still on this device.");
                return;
            }
            if (task != generation) return;
            try {
                if (response.has("error")) { finish(task, response.getString("error")); return; }
                if (response.has("approval")) {
                    JSONObject details = response.getJSONObject("approval");
                    String token = details.getString("id");
                    String amount = money(details.getInt("cents"));
                    String balance = money(details.getInt("balance"));
                    post(task, () -> {
                        pending = token;
                        listener.approval("Available " + balance + "\nWithdraw " + amount +
                            " from the test ledger?", "Withdraw " + amount);
                    });
                    return;
                }
                if (response.has("window")) {
                    String view = response.getString("view");
                    JSONObject window = response.getJSONObject("window");
                    post(task, () -> listener.review(view, window));
                } else if (response.has("rover")) {
                    String command = response.getString("rover");
                    post(task, () -> listener.rover(command));
                } else if (response.has("balance")) {
                    show(task, "balance", "Bank ABC · Fictional balance", money(response.getInt("balance")));
                } else if (response.has("receipt")) {
                    JSONObject receipt = response.getJSONObject("receipt");
                    show(task, "receipt", "Receipt · Bank ABC (fictional)",
                        "Withdrew " + money(receipt.getInt("cents")) + "\nBalance " +
                        money(receipt.getInt("balance")) + "\nRef " + receipt.getString("id").substring(0, 8));
                } else if (response.optBoolean("cancelled")) {
                    show(task, "cancelled", "Cancelled", "No withdrawal made.");
                } else {
                    execute(task, response.getJSONArray("actions"));
                }
                finish(task, null);
            } catch (Exception error) {
                finish(task, "Could not verify the operation. Check device state before retrying.");
            }
        });
    }

    private static String money(int cents) {
        return String.format(Locale.US, "$%.2f", cents / 100.0);
    }

    private void show(int task, String type, String title, String body) {
        post(task, () -> listener.result(type, title, body));
    }

    private void progress(int task, String message) {
        post(task, () -> listener.progress(message));
    }

    private void execute(int task, JSONArray actions) throws Exception {
        boolean dashboard = actions.getJSONObject(actions.length()-1).getString("name").equals("ui.render_card");
        boolean adjusting = false;
        for (int i = 0; i < actions.length(); i++) {
            adjusting |= actions.getJSONObject(i).getString("name").equals("device.set_media_volume");
        }
        String status = null, saved = null;
        for (int i = 0; i < actions.length(); i++) {
            if (task != generation) return;
            JSONObject step = actions.getJSONObject(i);
            switch (step.getString("name")) {
                case "device.get_status":
                    progress(task, "Reading device status…");
                    status = status(!adjusting);
                    if (!dashboard) show(task, "status", "Device status", status);
                    break;
                case "device.set_media_volume":
                    progress(task, "Adjusting media volume…");
                    int percent = step.getInt("percent");
                    AudioManager audio = context.getSystemService(AudioManager.class);
                    if (percent < 0 || percent > 100 || audio.isVolumeFixed()) throw new IllegalArgumentException();
                    int target = Math.round(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC) * percent / 100f);
                    if (task != generation) return;
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
                    if (audio.getStreamVolume(AudioManager.STREAM_MUSIC) != target) throw new IllegalStateException();
                    show(task, "volume", "Media volume", volume(audio));
                    break;
                case "notes.create":
                    progress(task, "Saving on device…");
                    String text = step.getString("text");
                    String prior = store(context).getString("notes", "");
                    String next = "• " + text + (prior.isEmpty() ? "" : "\n" + prior);
                    if (task != generation) return;
                    if (next.length() > 16384 || !store(context).edit().putString("notes", next).commit()
                            || !next.equals(notes(context))) throw new IllegalStateException();
                    show(task, "note", "Saved on device", text);
                    break;
                case "notes.list":
                    progress(task, "Reading saved notes…");
                    saved = notes(context);
                    if (!dashboard) show(task, "notes", "Saved notes", saved);
                    break;
                case "ui.render_card":
                    if (!"dashboard".equals(step.getString("view")) || saved == null || status == null)
                        throw new IllegalArgumentException();
                    show(task, "dashboard", "Dashboard", status + "\n\nSaved notes\n" + saved);
                    break;
                default: throw new IllegalArgumentException();
            }
        }
    }

    private String status(boolean includeVolume) {
        Intent battery = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level < 0 || scale <= 0) throw new IllegalStateException();
        return "Battery  " + Math.round(100f * level / scale) + "%" +
            (battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0 ? " · Plugged in" : "") +
            (includeVolume ? "\nMedia volume  " + volume(context.getSystemService(AudioManager.class))
                           : "\nAndroid " + Build.VERSION.RELEASE + " · " + Build.SUPPORTED_ABIS[0]);
    }

    private static String volume(AudioManager audio) {
        int current = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        return Math.round(current * 100f / max) + "% (" + current + "/" + max + ")";
    }
}

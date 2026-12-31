package os.intent;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.DateFormat;
import java.util.Date;
import java.util.TreeSet;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

public final class Home extends Activity implements Bridge.Listener {
    private static final int NIGHT = 0xff08151f, PANEL = 0xff142733, EDGE = 0xff2b4350;
    private static final int WHITE = 0xfff1f9fc, SOFT = 0xffacc4ce, MINT = 0xff76f0ce;
    private static final String[] EXAMPLES = {
        "Show me my battery level and turn media volume down to about 30 percent.",
        "Remember that I need to finish the SSD cleanup.",
        "Show my saved notes.",
        "Connect to Bank ABC and make a withdrawal of $100.",
        "Show my balance.",
        "Show my device status and saved notes in a simple dashboard."
    };

    private static final String[] STORIES = {
        "Review the replay.",
        "Catch me up on the live Yankees game. What did I miss since I last checked?",
        "Any posts I missed since I was last on Instagram?",
        "Resume my game. What was I trying to do?",
        "Move forward one tile.", "Would the other path work?", "Rotate right",
        "Check the score.", "Browse the feed."
    };

    private Rover game;
    private Reviews reviews;
    private String gameToken;
    private View stories;
    private Bridge bridge;
    private SharedPreferences snapshots;
    private ScrollView scroll;
    private LinearLayout results, pinned, task, composer;
    private View hero, examples;
    private TextView mode;
    private EditText prompt;
    private boolean busy, deciding, settling;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(NIGHT);
        getWindow().setNavigationBarColor(NIGHT);
        bridge = new Bridge(this, this);
        game = new Rover(this);
        reviews = new Reviews(this);
        snapshots = getSharedPreferences("pinned", MODE_PRIVATE);
        LinearLayout screen = column();
        screen.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{NIGHT, 0xff0c202d, NIGHT}));
        screen.setFocusableInTouchMode(true);
        // Android 15 lays Home out behind system bars. Keep both docks tappable.
        if (android.os.Build.VERSION.SDK_INT >= 35) {
            screen.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets safe = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return insets;
            });
        }

        LinearLayout header = row();
        pad(header, 12, 6);
        header.addView(icon("Intent", MINT, null));
        TextView name = label("Intent OS", 18, WHITE);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        header.addView(name, flexible());
        header.addView(icon("Saved notes", SOFT, v -> showSheet(false)));
        header.addView(icon("Android settings", SOFT,
                v -> startActivity(new Intent(Settings.ACTION_SETTINGS))));
        screen.addView(header);

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = column();
        hero = clock();
        content.addView(hero, new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1));
        task = column();
        task.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        content.addView(task);
        results = column();
        content.addView(results);
        pinned = column();
        content.addView(pinned);
        scroll.addView(content);
        screen.addView(scroll, new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1));
        screen.addView(input());
        setContentView(screen);
        loadPins();
        update();
    }

    private View clock() {
        LinearLayout clock = column();
        clock.setGravity(Gravity.CENTER);
        TextClock time = new TextClock(this);
        time.setTextColor(WHITE);
        time.setTextSize(76);
        time.setIncludeFontPadding(false);
        time.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        time.setLetterSpacing(-0.05f);
        time.setFormat12Hour("h:mm");
        time.setFormat24Hour("HH:mm");
        clock.addView(time, WRAP_CONTENT, WRAP_CONTENT);
        TextClock date = new TextClock(this);
        date.setTextColor(SOFT);
        date.setTextSize(16);
        date.setFormat12Hour("EEEE, MMMM d");
        date.setFormat24Hour("EEEE, MMMM d");
        clock.addView(date, WRAP_CONTENT, WRAP_CONTENT);
        clock.addView(new View(this) {
            @Override protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight();
                Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
                light.setShader(new RadialGradient(.55f*w, .5f*h, .5f*h,
                        0x3c12e1c2, 0x0012e1c2, Shader.TileMode.CLAMP));
                canvas.drawPaint(light);
                light.setStyle(Paint.Style.STROKE);
                light.setStrokeWidth(dp(1));
                light.setShader(new LinearGradient(0, 0, w, 0,
                        new int[]{0x605c98ff, MINT, 0xff1fbddb, 0x504b7dfe},
                        null, Shader.TileMode.CLAMP));
                Path wave = new Path();
                for (int i = 0; i <= 48; i++) {
                    float t = i / 48f;
                    wave.rewind();
                    wave.moveTo(0, h*(.47f + .25f*t));
                    wave.cubicTo(w*.31f, h*(1.24f - t), w*.62f, h*(-.57f + t), w, h*(.52f + .16f*t));
                    light.setAlpha(28 + (int)(115 * t*t*t));
                    canvas.drawPath(wave, light);
                }
            }
        }, MATCH_PARENT, dp(180));
        return clock;
    }

    private View input() {
        LinearLayout dock = column();
        pad(dock, 18, 6);
        composer = row();
        pad(composer, 8, 8);
        composer.setBackground(box(PANEL, 32, 0xff416165));
        prompt = new EditText(this);
        prompt.setHint("What would you like to do?");
        prompt.setHintTextColor(SOFT);
        prompt.setTextColor(WHITE);
        prompt.setTextSize(17);
        prompt.setBackground(null);
        pad(prompt, 12, 4);
        prompt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        prompt.setMaxLines(4);
        prompt.setImeOptions(EditorInfo.IME_ACTION_SEND);
        prompt.setOnEditorActionListener((v, id, event) -> {
            if (id != EditorInfo.IME_ACTION_SEND) return false;
            send();
            return true;
        });
        composer.addView(prompt, flexible());
        View submit = icon("Send", NIGHT, v -> send());
        submit.setBackground(tappable(MINT, 24));
        composer.addView(submit);
        dock.addView(composer);
        LinearLayout tools = row();
        pad(tools, 10, 0);
        mode = label("", 13, SOFT);
        tools.addView(mode, flexible());
        examples = action("Examples", false, v -> showSheet(true));
        stories = action("Stories", false, v -> showSheet(true, true));
        tools.addView(stories);
        tools.addView(examples);
        dock.addView(tools);
        return dock;
    }

    private void showSheet(boolean choose) {
        showSheet(choose, false);
    }

    private void showSheet(boolean choose, boolean demo) {
        Dialog sheet = new Dialog(this);
        sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout list = column();
        pad(list, 20, 14);
        LinearLayout title = row();
        title.addView(label(demo ? "Synthetic stories" : choose ? "Examples" : "Saved on device", 21, WHITE), flexible());
        title.addView(icon("Close", SOFT, v -> sheet.dismiss()));
        list.addView(title);
        if (choose) {
            if (demo) {
                LinearLayout local = row();
                local.addView(action("Local board", false, v -> {
                    sheet.dismiss();
                    game.show("board", null);
                }), flexible());
                local.addView(action("Saved reviews", false, v -> {
                    sheet.dismiss();
                    reviews.saved();
                }), flexible());
                list.addView(local);
            }
            for (String example : demo ? STORIES : EXAMPLES) {
                TextView item = label(example, 16, WHITE);
                pad(item, 8, demo ? 10 : 16);
                item.setMinHeight(dp(48));
                item.setBackground(tappable(Color.TRANSPARENT, 10));
                item.setOnClickListener(v -> {
                    sheet.dismiss();
                    prompt.setText(example);
                    prompt.setSelection(example.length());
                });
                list.addView(item);
            }
        } else {
            TextView body = label(Bridge.notes(this), 17, WHITE);
            pad(body, 0, 12);
            list.addView(body);
        }
        ScrollView page = new ScrollView(this);
        page.addView(list);
        sheet.setContentView(page);
        sheet.getWindow().setBackgroundDrawable(box(PANEL, 24, EDGE));
        sheet.getWindow().setGravity(Gravity.BOTTOM);
        sheet.show();
        sheet.getWindow().setLayout(MATCH_PARENT, WRAP_CONTENT);
    }

    private void send() {
        String request = prompt.getText().toString().trim();
        if (busy || request.isEmpty()) return;
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(prompt.getWindowToken(), 0);
        prompt.clearFocus();
        busy = true;
        gameToken = game.snapshot();
        if (!boardVisible) dismissCard();
        progress("Contacting controller…");
        bridge.submit(request);
    }

    private void update() {
        String provider = Bridge.mode(this);
        if ("Offline".equals(provider)) mode.setText("Controller offline");
        else if ("Ready".equals(provider)) mode.setText("Ready");
        else mode.setText("Last run · " + provider);
        composer.setVisibility(busy ? GONE : VISIBLE);
        stories.setVisibility(busy ? GONE : VISIBLE);
        examples.setVisibility(busy ? GONE : VISIBLE);
        hero.setVisibility(task.getChildCount() + results.getChildCount() + pinned.getChildCount() == 0
                ? VISIBLE : GONE);
    }

    @Override public void progress(String message) {
        progress(message, !settling);
    }

    private void progress(String message, boolean canCancel) {
        task.removeAllViews();
        LinearLayout line = row();
        pad(line, 18, 6);
        line.addView(label(message, 15, WHITE), flexible());
        if (canCancel) line.addView(action("Cancel", false, v -> cancel()));
        task.addView(line);
        update();
        scroll.scrollTo(0, 0);
    }

    private void cancel() {
        if (settling) return;
        settling = true;
        progress("Cancelling…", false);
        bridge.cancel();
    }

    @Override public void approval(String description, String approveLabel) {
        dismissCard();
        deciding = true;
        task.removeAllViews();
        LinearLayout panel = panel(task);
        panel.addView(label("Bank ABC · Fictional service", 15, MINT));
        TextView detail = label(description, 18, WHITE);
        pad(detail, 0, 14);
        panel.addView(detail);
        LinearLayout options = row();
        options.addView(action("Cancel", false, v -> decide(false)));
        TextView approve = action(approveLabel, true, v -> decide(true));
        approve.setFilterTouchesWhenObscured(true);
        options.addView(approve, flexible());
        panel.addView(options);
        update();
        scroll.scrollTo(0, 0);
    }

    private void decide(boolean approved) {
        if (!deciding) return;
        deciding = false;
        settling = true;
        progress(approved ? "Submitting approval…" : "Cancelling…", false);
        bridge.decide(approved);
    }

    @Override public void result(String type, String title, String body) {
        if (boardVisible) dismissCard();
        card(results, type, title, body, null);
        update();
    }

    @Override public void done(String error) {
        busy = deciding = settling = false;
        task.removeAllViews();
        if (error == null) {
            prompt.setText("");
        } else {
            LinearLayout line = row();
            pad(line, 18, 8);
            line.addView(label(error, 16, 0xffffc39e), flexible());
            line.addView(icon("Dismiss", SOFT, v -> {
                task.removeAllViews();
                update();
            }));
            task.addView(line);
        }
        update();
    }

    private boolean boardVisible;

    @Override public void review(String view, org.json.JSONObject window) {
        reviews.open(view, window, false);
    }

    @Override public void rover(String command) {
        game.show(command, gameToken);
    }

    LinearLayout card(String title) {
        results.removeAllViews();
        boardVisible = title.startsWith("Rover");
        LinearLayout panel = panel(results);
        TextView heading = label(title, 16, MINT);
        pad(heading, 0, 6);
        panel.addView(heading);
        update();
        scroll.scrollTo(0, 0);
        return panel;
    }

    void dismissCard() {
        boardVisible = false;
        results.removeAllViews();
        update();
    }

    private void loadPins() {
        pinned.removeAllViews();
        for (String type : new TreeSet<>(snapshots.getAll().keySet())) {
            try {
                JSONArray data = new JSONArray(snapshots.getString(type, ""));
                card(pinned, type, data.getString(0), data.getString(1), data.getString(2));
            } catch (JSONException invalid) {
                snapshots.edit().remove(type).apply();
            }
        }
    }

    private void card(LinearLayout group, String type, String title, String body, String stamp) {
        LinearLayout panel = panel(group);
        LinearLayout line = row();
        line.addView(label(title, 16, MINT), flexible());
        if (stamp == null) {
            line.addView(icon("Pin", SOFT, v -> {
                String now = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                        .format(new Date());
                JSONArray data = new JSONArray().put(title).put(body).put(now);
                snapshots.edit().putString(type, data.toString()).apply();
                group.removeView(panel);
                loadPins();
                update();
            }));
        }
        line.addView(icon("Dismiss", SOFT, v -> {
            if (stamp != null) snapshots.edit().remove(type).apply();
            group.removeView(panel);
            update();
        }));
        panel.addView(line);
        TextView value = label(body, type.equals("balance") ? 27 : 18, WHITE);
        value.setLineSpacing(dp(4), 1);
        panel.addView(value);
        if (stamp != null) {
            TextView caption = label("Pinned · " + stamp, 13, SOFT);
            caption.setPadding(0, dp(12), 0, 0);
            panel.addView(caption);
        }
    }

    @Override protected void onDestroy() {
        bridge.close();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (deciding) decide(false);
        else if (busy) cancel();
        else {
            task.removeAllViews();
            dismissCard();
        }
    }

    int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    private void pad(View view, int x, int y) {
        view.setPadding(dp(x), dp(y), dp(x), dp(y));
    }

    LinearLayout.LayoutParams flexible() {
        return new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1);
    }

    private LinearLayout column() {
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(LinearLayout.VERTICAL);
        return group;
    }

    LinearLayout row() {
        LinearLayout group = new LinearLayout(this);
        group.setGravity(Gravity.CENTER_VERTICAL);
        return group;
    }

    private LinearLayout panel(LinearLayout parent) {
        LinearLayout panel = column();
        panel.setBackground(box(PANEL, 24, EDGE));
        panel.setPadding(dp(18), dp(6), dp(12), dp(18));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        params.setMargins(dp(18), dp(6), dp(18), dp(6));
        parent.addView(panel, params);
        return panel;
    }

    private GradientDrawable box(int fill, int radius, int stroke) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(radius));
        if (stroke != 0) shape.setStroke(dp(1), stroke);
        return shape;
    }

    private RippleDrawable tappable(int fill, int radius) {
        return new RippleDrawable(ColorStateList.valueOf(0x4489cdd1),
                box(fill, radius, 0), box(Color.WHITE, radius, 0));
    }

    TextView label(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    TextView action(String text, boolean primary, View.OnClickListener listener) {
        TextView button = label(text, 15, primary ? NIGHT : MINT);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(48));
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        pad(button, 12, 6);
        button.setBackground(tappable(primary ? MINT : Color.TRANSPARENT, 24));
        button.setOnClickListener(listener);
        button.setContentDescription(text);
        return button;
    }

    private View icon(String name, int color, View.OnClickListener listener) {
        View view = new View(this) {
            @Override protected void onDraw(Canvas c) {
                c.translate(dp(12), dp(12));
                c.scale(dp(24)/24f, dp(24)/24f);
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(color);
                p.setStrokeWidth(1.8f);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStyle(Paint.Style.STROKE);
                switch (name) {
                    case "Intent":
                        p.setStrokeWidth(3.2f);
                        c.drawArc(2, 2, 22, 22, -55, 235, false, p);
                        c.drawArc(7, 7, 17, 17, 125, 235, false, p);
                        break;
                    case "Saved notes":
                        c.drawRoundRect(4, 2, 20, 22, 3, 3, p);
                        c.drawLines(new float[]{8, 8, 16, 8, 8, 12, 16, 12, 8, 16, 12, 16}, p);
                        break;
                    case "Android settings":
                        c.drawCircle(12, 12, 3, p);
                        c.drawCircle(12, 12, 8, p);
                        for (int i = 0; i < 8; i++) {
                            c.drawLine(12, 4, 12, 1.5f, p);
                            c.rotate(45, 12, 12);
                        }
                        break;
                    case "Send":
                        c.drawLines(new float[]{12, 20, 12, 4, 5, 11, 12, 4, 12, 4, 19, 11}, p);
                        break;
                    case "Pin":
                        c.rotate(38, 12, 12);
                        c.drawLines(new float[]{6, 3, 18, 3, 8, 3, 8, 10, 16, 3, 16, 10,
                                8, 10, 5, 14, 16, 10, 19, 14, 5, 14, 19, 14, 12, 14, 12, 21}, p);
                        break;
                    default:
                        c.drawLines(new float[]{6, 6, 18, 18, 6, 18, 18, 6}, p);
                }
            }
        };
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        if (listener != null) {
            view.setContentDescription(name);
            view.setBackground(tappable(Color.TRANSPARENT, 24));
            view.setOnClickListener(listener);
        }
        return view;
    }
}

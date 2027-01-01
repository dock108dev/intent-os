package os.intent;

import java.awt.*;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import org.json.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static javax.swing.BoxLayout.Y_AXIS;

/** Linux session. Only Swing's event thread publishes user-visible state. */
public final class Desktop {
    static final String[] prompts = {
        "Review the replay.",
        "Catch me up on the live Yankees game. What did I miss since I last checked?",
        "Any posts I missed since I was last on Instagram?",
        "Resume my game. What was I trying to do?",
        "Show the board", "Give me a hint", "Play here in chat", "Rotate right", "Rotate left",
        "Move forward one tile.", "Retry last move", "Would the other path work?",
        "Check the score.", "Browse the feed.",
        "Show me my battery level and turn media volume down to about 30 percent.",
        "Remember that I need to finish the SSD cleanup.", "Show my saved notes.",
        "Show my device status and saved notes in a simple dashboard.",
        "Connect to Bank ABC and make a withdrawal of $100.", "Show my balance."
    };
    final Path pin = Path.of("dashboard.txt");
    static final String[] titles = {"Replay", "Yankees", "Selected posts", "Rover"};
    static final Color ink = new Color(0x122f38), teal = new Color(0x006b61),
        paper = new Color(0xf6f8f6), muted = new Color(0x536d72), mint = new Color(0xbdf4d7);
    static final boolean vm = Files.exists(Path.of("/etc/intent-version"));
    final JFrame frame = new JFrame("Intent OS   /   Home");
    // Swing's DefaultCaret publishes getSelectedText() directly to X PRIMARY,
    // bypassing the transfer handler. Keep selection and editing local in the VM.
    final JTextField input = vm ? new JTextField() {
        @Override public String getSelectedText() {
            return getSelectionStart() == getSelectionEnd() ? null : "";
        }
    } : new JTextField();
    final JComboBox<String> scene = new JComboBox<>(new String[]{"standard","late","partial",
        "denied","stale","slow","timeout","quiet","correction","newgame","final","switch","empty"});
    final JPanel page = column(paper);
    final JScrollPane scroll = new JScrollPane(page);
    final JButton send = button("Send", teal, Color.WHITE, this::submit);
    final File root = new File(".");
    final ReviewStore history = new ReviewStore(root);
    final File game = new File(root,"rover");
    final String binary, mode;
    final Process planner;
    final BufferedWriter requests;
    final BufferedReader results;
    final ExecutorService jobs = Executors.newSingleThreadExecutor();
    volatile long generation;
    volatile Process reading;
    boolean busy, hidden;

    interface Act { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        run(args, desktop -> {});
    }

    static void run(String[] args, java.util.function.Consumer<Desktop> opened) throws Exception {
        if (vm) System.err.println("HOME JVM entered");
        try (var channel = FileChannel.open(Path.of("session.lock"), StandardOpenOption.CREATE,
                StandardOpenOption.WRITE); var lock = channel.tryLock()) {
            if (lock == null) {
                JOptionPane.showMessageDialog(null,"Intent Home is already running.");
                return;
            }
            var closed = new CountDownLatch(1);
            SwingUtilities.invokeAndWait(() -> {
                try {
                    if (vm) System.err.println("HOME UI constructing");
                    Desktop d = new Desktop(args[0], args[1]);
                    opened.accept(d);
                    d.frame.addWindowListener(new java.awt.event.WindowAdapter() {
                        public void windowClosing(java.awt.event.WindowEvent e) {
                            d.close();
                            closed.countDown();
                        }
                    });
                } catch (Exception e) { throw new IllegalStateException(e); }
            });
            closed.await();
        }
    }


    Desktop(String app, String mode) throws Exception {
        this.mode = mode;
        binary = app + "/intent";
        if (vm) {
            // PID 1's supervisor passes two anonymous pipes. Keep diagnostics off the request pipe.
            planner = null;
            requests = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(FileDescriptor.out), UTF_8));
            System.setOut(System.err);
            results = new BufferedReader(new InputStreamReader(System.in, UTF_8));
        } else {
            planner = child("desktop");
            requests = planner.outputWriter(UTF_8);
            results = planner.inputReader(UTF_8);
        }
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setMinimumSize(new Dimension(790,550));
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        frame.setSize(Math.min(screen.width,1140),Math.min(screen.height-55,790));
        if (vm) {
            frame.setUndecorated(true);
            frame.setSize(screen);
        }
        frame.setLocationRelativeTo(null);

        JPanel rail = column(ink);
        rail.setBorder(new EmptyBorder(28,20,26,20));

        rail.add(label("◉  Intent OS",23,mint,true));
        rail.add(Box.createVerticalStrut(30));
        nav(rail, "Home", this::home);
        for (int i=0;i<4;i++) {
            int n=i;
            nav(rail,titles[i],()->ask(n));
        }
        rail.add(Box.createVerticalStrut(22));
        nav(rail,"Saved reviews",this::saved);
        nav(rail,"My notes",()->{
            start("My notes");
            Path notes=Path.of("notes");
            text(Files.exists(notes)?Files.readString(notes):"No notes yet.");
            done();
        });
        nav(rail,"Examples",this::examples);
        nav(rail,"System",this::system);
        if (vm) {
            nav(rail,"Codex CLI   Ctrl+K",this::codex);
            frame.getRootPane().registerKeyboardAction(e -> codex(), KeyStroke.getKeyStroke("ctrl K"),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
            rail.add(label("F12  /  System review",14,mint,true));
            rail.add(button("Lock now",mint,ink,()->endSession(75)));
            frame.getRootPane().registerKeyboardAction(e -> endSession(75), KeyStroke.getKeyStroke("ctrl L"),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
        }
        rail.add(Box.createVerticalGlue());
        rail.add(label(vm?"LOCAL AI   /   LINUX":"FIXTURE   /   LINUX",12,mint,true));
        rail.add(Box.createVerticalStrut(6));
        rail.add(label(vm?"Word model · Offline":mode.equals("browser")?"Playwright · Synthetic":"Recorded · Offline",14,Color.WHITE,false));
        JScrollPane railScroll=new JScrollPane(rail);
        railScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        railScroll.setBorder(null);
        railScroll.setPreferredSize(new Dimension(222,600));
        railScroll.getVerticalScrollBar().setUnitIncrement(30);
        frame.add(railScroll,BorderLayout.WEST);
        JPanel main = new JPanel(new BorderLayout(0,18));
        main.setBackground(paper);
        main.setBorder(new EmptyBorder(26,30,26,30));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(label("SYNTHETIC     /     LOCAL SESSION",13,teal,true));
        JPanel pick = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        pick.setOpaque(false);
        pick.add(label("Next check",13,muted,false));
        scene.setFont(font(14,true));
        pick.add(scene);
        if(!vm) top.add(pick,BorderLayout.EAST);
        else top.add(label("Offline   ·   Saved data only",13,muted,true),BorderLayout.EAST);
        main.add(top,BorderLayout.NORTH);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        main.add(scroll);
        JPanel foot = new JPanel(new BorderLayout(12,0));
        foot.setOpaque(false);
        if(vm) input.setTransferHandler(new TransferHandler(){});
        input.setFont(font(16,false));
        input.setToolTipText(vm?"Ask in your own words, then press Enter":"Type a request from Examples, then press Enter");
        input.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xb5cccc)),
                new EmptyBorder(15,14,15,14)));
        input.getAccessibleContext().setAccessibleName("Intent");
        input.addActionListener(e->safe(this::submit));
        foot.add(input);
        foot.add(send,BorderLayout.EAST);
        main.add(foot,BorderLayout.SOUTH);
        frame.add(main);
        home();
        frame.setVisible(true);
        input.requestFocusInWindow();
        if (vm) SwingUtilities.invokeLater(() -> {
            frame.getRootPane().paintImmediately(0, 0, frame.getWidth(), frame.getHeight());
            Toolkit.getDefaultToolkit().sync();
            System.out.println("HOME READY " + System.getProperty("user.name") + " " + mode);
        });
    }

    Process child(String... args) throws IOException {
        List<String> command = new ArrayList<>(List.of(binary));
        command.addAll(List.of(args));
        ProcessBuilder pb = new ProcessBuilder(command);
        String path = System.getenv("PATH");
        pb.environment().clear();
        pb.environment().put("PATH",path);
        return pb.redirectError(ProcessBuilder.Redirect.INHERIT).start();
    }

    static Font font(int size, boolean bold) {
        return new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size);
    }
    static JPanel column(Color c) {
        JPanel p = new JPanel();
        p.setBackground(c);
        p.setLayout(new BoxLayout(p,Y_AXIS));
        return p;
    }
    static JLabel label(String s,int size,Color color,boolean bold) {
        JLabel l = new JLabel();
        l.putClientProperty("html.disable",true);
        l.setText(s);
        l.setForeground(color);
        l.setFont(font(size,bold));
        l.setAlignmentX(0);
        return l;
    }
    JButton button(String s,Color bg,Color fg,Act act) {
        JButton b = new JButton();
        b.putClientProperty("html.disable",true);
        b.setText(s);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setOpaque(true);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setAlignmentX(0);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(font(15,true));
        b.setBorder(new EmptyBorder(11,15,11,15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e->safe(act));
        return b;
    }
    void nav(JPanel p,String s,Act a) {
        JButton b=button(s,new Color(0x1c4049),Color.WHITE,()->{stop();a.run();});
        b.setMaximumSize(new Dimension(178,42));
        p.add(b);
        p.add(Box.createVerticalStrut(5));
    }
    void safe(Act a) {
        try { a.run(); }
        catch(Exception e) {
            start("Action unavailable");
            text("Could not read or save local state. Reopen Home to verify the result.");
            done();
        }
    }
    void add(JComponent c) {
        c.setAlignmentX(0);
        page.add(c);
        page.add(Box.createVerticalStrut(10));
        page.revalidate();
        page.repaint();
    }
    void start(String s) {
        page.removeAll();
        scroll.getVerticalScrollBar().setValue(0);
        add(label(s,30,ink,true));
    }
    void caption(String s) { add(label(s,14,muted,false)); }
    void text(String s) {
        JTextArea t = new JTextArea(s) {
            public Dimension getPreferredSize() {
                // Measure the text view without resizing this component during layout.
                int width=Math.max(390,scroll.getViewport().getWidth()-24);
                var view=getUI().getRootView(this);
                view.setSize(width,Short.MAX_VALUE);
                return new Dimension(width,(int)Math.ceil(view.getPreferredSpan(javax.swing.text.View.Y_AXIS)));
            }
            public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE,getPreferredSize().height); }
        };
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setEditable(false);
        if(vm) {
            t.setTransferHandler(new TransferHandler(){});
            t.setFocusable(false);
            t.getCaret().setSelectionVisible(false);
        }
        t.setOpaque(false);
        t.setForeground(ink);
        t.setFont(font(17,false));
        add(t);
    }
    void action(String s,Act act) { add(button(s,new Color(0xdceee8),ink,act)); }
    void primary(String s,Act act) { add(button(s,teal,Color.WHITE,act)); }
    void done() { primary("Done",this::home); }
    void home() {
        start("What’s on your mind?");
        text(vm?"Use Ctrl+K for Codex. Ask here to save a note, change the volume or pick up your game."
                :"Pick a request or type one from Examples. All stories use fictional data.");
        for (int i=0;i<4;i++) {
            int n=i;
            JButton b=button(new String[]{"Review local bulletins","Catch up on the Yankees",
                    "See what friends posted","Resume the rover puzzle"}[i]+"    →",Color.WHITE,ink,()->ask(n));
            b.setIcon(new StoryIcon(i));
            b.setIconTextGap(16);
            b.setBorder(new EmptyBorder(8,12,8,12));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE,60));
            add(b);
        }
        text("Done closes a review. Mark caught up saves the displayed items.");
        caption(live()?"Live USB · History resets when you reboot.":"History stays in this Linux user account.");
        if(Files.isRegularFile(pin)) action("Pinned dashboard",()->{
            start("Pinned dashboard");
            text(Files.readString(pin));
            action("Unpin",()->{Files.delete(pin);home();});
            done();
        });
        input.setText("");
    }
    static boolean live() { return Files.isDirectory(Path.of("/run/casper")) || Files.exists(Path.of("/cdrom/casper")); }
    void clearActivity() throws Exception {
        // Keep the ledger separate so deleting a note cannot replenish funds.
        for(String file:List.of("notes","dashboard.txt","reviews","rover")) {
            Files.deleteIfExists(Path.of(file+".pending"));
            Files.deleteIfExists(Path.of(file));
        }
        try(var dir=FileChannel.open(Path.of("."),StandardOpenOption.READ)) {dir.force(true);}
        hidden=false;
        home();
    }
    void endSession(int status) {
        generation++;
        frame.setVisible(false);
        Toolkit.getDefaultToolkit().sync();
        Runtime.getRuntime().halt(status);
    }
    void codex() {
        if (busy) stop();
        start("Codex CLI");
        text("Leave Home and open the private console. Your unsent draft and pending approvals will be discarded.");
        text("The offline VM can check the installed CLI. ChatGPT sign-in needs a connected installation.");
        text("Ctrl+L locks the computer. Unlock to return to Home.");
        primary("Open private console", () -> endSession(43));
        action("Cancel", this::home);
    }
    void system() throws Exception {
        if (vm) {
            start("Installed Linux session");
            text("Debian 13   /   " + System.getProperty("os.version"));
            text("Intent Home   /   " + Files.readString(Path.of("/etc/intent-version")).strip());
            text(battery());
            text("Audio uses a virtual mixer. All recordings and funds are fictional. Your history stays on the VM disk.");
            text(mixerStatus());
            action("Restart Home",()->endSession(75));
            action("Clear saved activity…",()->{
                start("Clear saved activity?");
                text("Delete notes, the pinned dashboard, reviews and the rover game from Home. Your fictional balance and last receipt stay unchanged.");
                text("This cannot erase disk remnants, screenshots or backup copies.");
                action("Cancel",this::system);
                action("Delete saved activity",this::clearActivity);
            });
            primary("Shut down", () -> endSession(42));
            done();
            return;
        }
        start("Linux on Intel Mac");
        Path product=Path.of("/sys/class/dmi/id/product_name");
        text((Files.isReadable(product)?Files.readString(product).strip():"Unknown model")+"   /   "+System.getProperty("os.version"));
        text(battery());
        text(live()?"Live session. Restarting loses this session’s history.":"Local session.");
        text("Before replacing macOS, test Wi-Fi, keyboard, trackpad, charging, sleep and restart. Verify a backup, Apple firmware copy and Internet Recovery first.");
        text("Close Home to reach the desktop. The installer requires a separate manual choice. Keep the EFI partition and verify the internal SSD.");
        done();
    }
    void examples() {
        start("Examples");
        text(vm?"Edit an example or ask your own question. Volume uses a virtual mixer."
                :"Choose a prompt to edit it, then press Enter. The volume example changes your real output level.");
        for(String s:prompts) {
            JButton b=button(s,Color.WHITE,ink,()->{input.setText(s);input.requestFocusInWindow();});
            b.setToolTipText(s);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
            add(b);
        }
    }
    void saved() throws Exception {
        start("Saved reviews");
        text("Cached offline · No fresh check");
        JSONObject root=history.all();
        int count=0;
        for(Iterator<?> it=root.keys();it.hasNext();) {
            JSONObject w=root.getJSONObject((String)it.next()).optJSONObject("cache");
            if(w==null) continue;
            count++;
            String view=w.getString("source");
            action(view+"  /  "+w.getString("account")+"  /  "+w.getString("scope")+"   ·   "+w.getString("observed"),
                    ()->new WindowReview(this,view,w,true).begin());
        }
        if(count==0) text("No saved reviews yet.");
        done();
    }
    void ask(int n) throws Exception { input.setText(prompts[n]); submit(); }
    void submit() throws Exception {
        if(busy) { stop(); home(); return; }
        String prompt=input.getText().strip();
        if(prompt.getBytes(UTF_8).length>2048) {
            start("Request too long");
            text("Shorten your request to 2048 bytes or less.");
            done();
            return;
        }
        if(!vm) for(String example:prompts) {
            if(example.replaceFirst("[.?!]$","").equalsIgnoreCase(prompt.replaceFirst("[.?!]$",""))) {
                prompt=example;
                break;
            }
        }
        // Any paraphrase could become a move. Never create a game just by asking.
        String token=null;
        if(game.exists()) {
            try {token=RoverGame.open(game).snapshot();}
            catch(IOException invalidGame) {
                // Reopen and report the error only if the reply needs this game.
            }
        }
        input.setText("");
        if(prompt.isEmpty()) { examples(); return; }
        dispatch(new JSONObject().put("op","plan").put("prompt",prompt), token);
    }
    void stop() {
        generation++;
        Process p=reading;
        if(p!=null) try { p.getOutputStream().close(); } catch(IOException ignored) {}
        ready();
    }
    void ready() {
        busy=false;
        send.setText("Send");
        send.setEnabled(true);
        input.setEnabled(true);
        input.requestFocusInWindow();
    }
    void close() {
        stop();
        if (planner != null) planner.destroy();
        jobs.shutdown();
        frame.dispose();
    }
    void dispatch(JSONObject req,String token) throws Exception {
        long started=System.nanoTime();
        long id=++generation;
        busy=true;
        send.setText(req.has("approve")?"Saving…":"Stop");
        send.setEnabled(!req.has("approve"));
        input.setEnabled(false);
        String next=String.valueOf(scene.getSelectedItem());
        jobs.submit(()->{
            try {
                requests.write(req.toString()+"\n");
                requests.flush();
                JSONObject r=ReviewStore.parse(results.readLine());
                if(r.has("review")) {
                    SwingUtilities.invokeLater(()->{
                        if(id==generation) {start("Checking…");text("Stop cancels this check without changing your review.");}
                    });
                    Process p=child("window",r.getString("review"),next,vm?"recording":mode);
                    reading=p;
                    try {
                        if(id!=generation) p.getOutputStream().close();
                        String line=p.inputReader(UTF_8).readLine();
                        if(p.waitFor()!=0 || line==null) throw new IOException();
                        r=ReviewStore.parse(line);
                    } finally {
                        reading=null;
                        p.destroy();
                    }
                } else if(!vm && r.has("rover")) {
                    Thread.sleep(350); // Keep the board interactive during fixture planning.
                }
                JSONObject reply=r;
                SwingUtilities.invokeLater(()->{
                    if(id!=generation) return;
                    ready();
                    safe(()->{
                        render(reply,token);
                        if(vm && reply.has("approval"))
                            present(reply.getJSONObject("approval").getString("id"),id);
                    });
                    if(vm) {
                        page.paintImmediately(page.getVisibleRect());
                        Toolkit.getDefaultToolkit().sync();
                        System.out.println("HOME RESPONSE ms="+(System.nanoTime()-started)/1000000);
                    }
                });
            } catch(Exception e) {
                SwingUtilities.invokeLater(()->{
                    if(id!=generation) return;
                    ready();
                    start("No response");
                    text("Reopen Home and check the saved state.");
                    done();
                });
            }
        });
    }
    // Only the event thread can accept a still-current plan. Serialize the
    // acknowledgement with other pipe traffic. F12 alone can authorize it.
    void present(String request,long id) {
        jobs.submit(()->{
            try {
                requests.write(new JSONObject().put("op","presented").put("id",request)+"\n");
                requests.flush();
                if(!ReviewStore.parse(results.readLine()).optBoolean("presented")) throw new IOException();
            } catch(Exception e) {
                SwingUtilities.invokeLater(()->{
                    if(id!=generation) return;
                    start("Request unavailable");
                    text("Check F12 for the last receipt before trying again.");
                    done();
                });
            }
        });
    }
    static void save(Path file,String value) throws IOException {
        SavedFile.save(file,value);
    }
    static String money(int cents) {
        return String.format(Locale.ROOT,"$%d.%02d",cents/100,cents%100);
    }
    void render(JSONObject r,String token) throws Exception {
        if(r.has("review")) throw new IOException();
        if(r.has("window")) { new WindowReview(this,r.getString("view"),r.getJSONObject("window"),false).begin(); return; }
        if(r.has("rover")) { rover(r.getString("rover"),token); return; }
        if(r.has("error")) { start("Request unavailable"); text(r.getString("error")); done(); return; }
        if(r.has("actions")) {
            start("My dashboard");
            Path notes=Path.of("notes");
            JSONArray actions=r.getJSONArray("actions");
            for(int i=0;i<actions.length();i++) {
                JSONObject a=actions.getJSONObject(i);
                switch(a.getString("name")) {
                    case "device.get_status" -> text(battery());
                    case "device.set_media_volume" -> text(volume(a.getInt("percent")));
                    case "notes.create" -> {
                        String updated=(Files.exists(notes)?Files.readString(notes):"")+a.getString("text")+"\n";
                        save(notes,updated);
                        text("Saved locally · "+a.getString("text"));
                    }
                    case "notes.list" -> text(Files.exists(notes)?Files.readString(notes):"No notes yet.");
                    case "ui.render_card" -> {
                        StringBuilder snapshot=new StringBuilder("Saved "+java.time.ZonedDateTime.now()
                                .truncatedTo(java.time.temporal.ChronoUnit.SECONDS)+"\n");
                        for(Component c:page.getComponents()) if(c instanceof JTextArea t)
                            snapshot.append("\n").append(t.getText());
                        action("Pin snapshot",()->{
                            save(pin,snapshot.toString());
                            home();
                        });
                    }
                    default -> throw new IOException();
                }
            }
        } else {
            start("Bank ABC · Fictional funds");
            if(r.has("approval")) {
                JSONObject a=r.getJSONObject("approval");
                text("Balance "+money(a.getInt("balance"))+". Withdraw "+money(a.getInt("cents"))+" in fictional funds?");
                if(vm) {
                    text("Request "+a.getString("id")+" · Valid for up to two minutes.");
                    text("Press F12 or right click to review outside Home. Compare the ID and amounts. "
                         +"After returning, check the receipt there before making another request.");
                    action("Cancel",()->dispatch(new JSONObject().put("op","decide")
                        .put("id",a.getString("id")).put("approve",false),null));
                    action("Check this request",()->dispatch(new JSONObject().put("op","lookup")
                        .put("id",a.getString("id")),null));
                    return;
                }
                for(boolean approve:new boolean[]{false,true})
                    action(approve?"Approve withdrawal":"Cancel",()->{
                        start("Saving decision…");
                        dispatch(new JSONObject().put("op","decide").put("id",a.getString("id")).put("approve",approve),null);
                    });
                return;
            } else if(r.has("cancelled")) text("Cancelled. Balance unchanged.");
            else if(r.has("receipt")) {
                JSONObject receipt=r.getJSONObject("receipt");
                text("Withdrawal saved. Balance "+money(receipt.getInt("balance")));
                text("Receipt "+receipt.getString("id"));
            }
            else text("Balance "+money(r.getInt("balance")));
        }
        done();
    }
    String battery() {
        try(var devices=Files.list(Path.of("/sys/class/power_supply"))) {
            for(Path p:devices.toList())
                if(Files.isReadable(p.resolve("capacity")) && Files.readString(p.resolve("type")).strip().equals("Battery"))
                    return "Battery · "+Files.readString(p.resolve("capacity")).strip()+"%";
        } catch(IOException unavailable) {
            // A VM may expose no power subsystem. Notes and snapshots still work.
        }
        return "Battery reading unavailable";
    }
    String mixerStatus() {
        try {
            var read = new ProcessBuilder("/usr/bin/amixer","-c","0","sget","Master").start();
            if (!read.waitFor(4,TimeUnit.SECONDS) || read.exitValue()!=0) {
                read.destroyForcibly();
            } else {
                String output = new String(read.getInputStream().readAllBytes(), UTF_8);
                var level=java.util.regex.Pattern.compile("\\[([0-9]{1,3})%\\]").matcher(output);
                if(level.find()) return "Virtual output · "+level.group(1)+"%";
            }
        } catch(Exception ignored) {}
        return "Virtual output could not be verified.";
    }
    String volume(int percent) {
        try {
            if (vm) {
                var mixer = new ProcessBuilder("/usr/bin/amixer", "-c", "0", "sset",
                        "Master", percent + "%").start();
                if (mixer.waitFor(4, TimeUnit.SECONDS) && mixer.exitValue() == 0) {
                    String actual=mixerStatus();
                    if(actual.equals("Virtual output · "+percent+"%")) return actual;
                } else mixer.destroyForcibly();
                return "Virtual output could not be verified.";
            }
            var p=new ProcessBuilder("/usr/bin/wpctl","set-volume","@DEFAULT_AUDIO_SINK@",percent+"%").start();
            if(!p.waitFor(2,TimeUnit.SECONDS)) p.destroyForcibly();
            else if(p.exitValue()==0) {
                p=new ProcessBuilder("/usr/bin/wpctl","get-volume","@DEFAULT_AUDIO_SINK@").start();
                if(!p.waitFor(2,TimeUnit.SECONDS)) p.destroyForcibly();
                else if(p.exitValue()==0) return "Output · "+p.inputReader().readLine();
            }
        } catch(Exception ignored) {}
        return "Output level could not be verified.";
    }
    void rover(String cmd,String token) throws Exception {
        boolean firstMove=!game.exists();
        RoverGame g=cmd.equals("new")?RoverGame.start(game):RoverGame.open(game);
        if(firstMove && token==null) token=g.snapshot();
        String message="";
        switch(cmd) {
            case "hide" -> hidden=true;
            case "resume","board","new" -> hidden=false;
            case "hint" -> message=g.hint();
            default -> message=g.play(game,cmd,token);
        }
        start("Rover");
        add(label(g.state(),20,teal,true));
        text(g.goal());
        if(!message.isEmpty()) text(message);
        if(!hidden) {
            add(new Board(g));
            JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
            controls.setOpaque(false);
            controls.setMaximumSize(new Dimension(600,44));
            for(String move:List.of("left","forward","right","retry")) {
                String snap=g.snapshot();
                controls.add(button(switch(move){case "left"->"Rotate left";case "right"->"Rotate right";
                    case "retry"->"Retry";default->"Forward";},teal,Color.WHITE,()->rover(move,snap)));
            }
            add(controls);
        }
        action(hidden?"Show the board":"Play here in chat",()->rover(hidden?"board":"hide",null));
        action("Give me a hint",()->rover("hint",null));
        action("New game…",()->{
            if(JOptionPane.showConfirmDialog(frame,"Replace the saved game?","Rover",JOptionPane.YES_NO_OPTION)==0)
                rover("new",null);
        });
    }
}

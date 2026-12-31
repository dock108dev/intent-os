package os.intent;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.nio.file.*;
import javax.swing.*;
import java.util.concurrent.TimeUnit;

/** Opt-in, in-guest UI check on a new synthetic profile. No socket or remote driver. */
public final class Walkthrough extends Smoke {
    static final Path stage = Path.of("demo-stage");
    static final String east = "B2 · East · 1 move left";
    static final String[] files = {"notes", "dashboard.txt", "reviews", "rover"};
    static void require(boolean ok, String why) {
        if (!ok) throw new AssertionError(why);
    }
    static void sample(String label) throws Exception {
        var info = Files.readAllLines(Path.of("/proc/meminfo"));
        System.out.println(label+" "+info.get(0)+" "+info.get(2)+" "+
                Files.readAllLines(Path.of("/proc/stat")).getFirst());
    }
    static void request(int i, String fixture, String... facts) throws Exception {
        scene(fixture);
        ui(() -> d.input.setText(Desktop.prompts[i]));
        long start = System.nanoTime();
        ui(() -> d.input.postActionEvent());
        waitReply();
        for (String fact : facts) expect(fact);
        ui(() -> {
            d.page.paintImmediately(d.page.getVisibleRect());
            Toolkit.getDefaultToolkit().sync();
        });
        System.out.printf("reply %d %s %d ms%n", i, fixture, (System.nanoTime()-start)/1000000);
    }
    static void nav(String name) throws Exception {
        ui(() -> {
            for (Component c : d.frame.getContentPane().getComponents()) {
                if (c instanceof JScrollPane rail) {
                    String labels = inspect(rail.getViewport().getView(), name);
                    require(labels.contains(name), "missing navigation button "+name);
                    return;
                }
            }
            throw new AssertionError("missing navigation");
        });
    }
    static void unchanged(String before) throws Exception {
        require(before.equals(Files.readString(Path.of("reviews"))), "review changed");
    }
    static void replay() throws Exception {
        request(0,"standard","Choose a starting point");
        click("Since 6:30 PM"); expect("3 unseen   /   A   B   C"); capture("replay");
        click("Open A"); click("Done");
        request(0,"standard","2 unseen   /   B   C");
        String before = Files.readString(Path.of("reviews"));
        request(0,"partial","Read only"); unchanged(before);
        scene("slow");
        ui(() -> {d.input.setText(Desktop.prompts[0]); d.input.postActionEvent();});
        for (int i=0;i<200 && d.reading==null;i++) Thread.sleep(50);
        Process pending = d.reading;
        require(pending!=null && pending.isAlive(),"no cancellable worker");
        ui(() -> d.send.doClick(0));
        pending.onExit().get(10,java.util.concurrent.TimeUnit.SECONDS);
        unchanged(before);
        request(0,"standard","2 unseen   /   B   C");
        click("Full window"); scene("late"); click("Mark caught up"); expect("A   B   C");
        request(0,"late","1 unseen   /   D"); capture("backdated");
        System.out.println("PASS partial, Stop, retry and frozen acknowledgment");
    }
    static void stories() throws Exception {
        request(1,"standard","1–1","3–2","Two-run double","Solo homer","Two outs, runner on second");
        capture("yankees"); click("See the scoring plays"); expect("P1"); expect("P2");
        click("Mark caught up"); request(1,"quiet","Quiet half-inning"); capture("quiet");
        request(1,"correction","1 unseen   /   P1","Scoring correction"); capture("correction");
        click("Mark caught up");
        String before = Files.readString(Path.of("reviews"));
        request(1,"stale","Stale","Read only"); unchanged(before); capture("stale");
        request(2,"standard","Choose a starting point"); click("Since 6:30 PM");
        for (String s : new String[]{"4 of 4","6 unseen","2 meetup updates","3 trip photos","1 recipe"}) expect(s);
        capture("social"); click("2 meetup updates"); expect("M1"); expect("M2"); click("Done");
        request(2,"standard","4 unseen   /   T1   T2   T3   R1"); capture("remaining");
        before = Files.readString(Path.of("reviews"));
        request(2,"partial","Read only"); unchanged(before); capture("partial");
        request(2,"denied","Access revoked"); capture("denied");
        nav("Saved reviews");
        ui(() -> require(!inspect(d.page,null).contains("social  /  demo"),"revoked cache visible"));
        request(2,"empty","Verified · Nothing new"); capture("empty");
        request(2,"standard","4 unseen");
        System.out.println("PASS Yankees and selected posts");
    }
    static void rover() throws Exception {
        request(3,"standard","3 moves left"); click("Give me a hint"); expect("3 moves left");
        click("Rotate right"); click("Play here in chat");
        request(9,"standard",east); request(4,"standard",east); capture("rover");
        click("Rotate left"); expect("No turning"); expect(east);
        request(10,"standard","No extra move",east);
        // Freeze a chat command, commit the click before the event thread takes the answer.
        ui(() -> {d.input.setText(Desktop.prompts[9]); d.input.postActionEvent(); inspect(d.page,"Forward");});
        waitReply(); expect("Board changed"); expect("Docked");
        Robot keys = new Robot();
        SwingUtilities.invokeLater(() -> inspect(d.page,"New game…"));
        for (int i=0; i<100; i++) {
            if (KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow() instanceof JDialog) break;
            Thread.sleep(100);
        }
        keys.keyPress(KeyEvent.VK_ENTER); keys.keyRelease(KeyEvent.VK_ENTER);
        Thread.sleep(500);
        expect("3 moves left");
        request(7,"standard","A2 · East"); click("Forward"); expect(east);
        System.out.println("PASS both orders, stale click race, illegal turn, retry");
    }
    static void personal() throws Exception {
        request(14,"standard","Battery reading unavailable","Virtual output · 30%"); capture("device");
        request(15,"standard","Saved locally");
        request(17,"standard","SSD cleanup"); click("Pin snapshot"); click("Pinned dashboard");
        expect("SSD cleanup"); capture("pin");
        // Stop before the event thread can render a queued withdrawal.
        ui(()->{d.ask(18);d.send.doClick(0);});
        d.jobs.submit(()->{}).get(5,TimeUnit.SECONDS);
        expect("What’s on your mind?");
        System.out.println("PASS Stop discarded late Home reply");
        request(18,"standard","$500"); click("Cancel"); waitReply(); expect("Cancelled");
        request(19,"standard","$500");
        request(18,"standard","$500");
        String[] id={null};
        ui(()->{
            String page=inspect(d.page,null);
            require(!page.contains("Approve withdrawal"),"Home approve control");
            id[0]=page.split("Request ")[1].substring(0,32);
        });
        // Wait for the single pipe worker before this direct injection test.
        d.jobs.submit(()->{}).get(5,TimeUnit.SECONDS);
        String forged=new org.json.JSONObject().put("op","decide").put("approve",true)
                .put("id",id[0]).toString();
        d.requests.write(forged+"\n"); d.requests.flush();
        require(d.results.readLine().contains("F12"),"Home approval accepted");
        // XTEST input is available only here. It must never reach evdev.
        Robot robot=new Robot();
        for(int key:new int[]{KeyEvent.VK_F12,KeyEvent.VK_A,KeyEvent.VK_Y}) {
            robot.keyPress(key);robot.keyRelease(key);
        }
        // Freeze Home, leaving its request pipe open. The host supplies
        // keyboard events only, then our separate child resumes the JVM.
        long pid=ProcessHandle.current().pid();
        new ProcessBuilder("/bin/sh","-c","sleep 12; kill -CONT "+pid).start();
        System.out.println("TEST SYSTEM DECISION");
        new ProcessBuilder("/bin/kill","-STOP",Long.toString(pid)).start().waitFor();
        d.requests.write(forged+"\n"); d.requests.flush();
        require(d.results.readLine().contains("F12"),"Home replay accepted");
        request(19,"standard","$400"); capture("bank");
        System.out.println("PASS frozen Home, independent debit and Home replay refusal");
    }
    static void checkSaved() throws Exception {
        for (String f : files)
            require(Files.mismatch(Path.of(f), Path.of(f+".before")) == -1, "changed "+f);
        System.out.println("PASS byte-identical notes, pin, reviews and rover");
    }
    static void storagePressure() throws Exception {
        Path fill = Path.of("pressure");
        String before = Files.readString(Path.of("reviews"));
        try {
            // Only the opt-in image can exercise a full disposable volume.
            try (var out = Files.newOutputStream(fill, StandardOpenOption.CREATE_NEW)) {
                byte[] block = new byte[1024 * 1024];
                for (int i = 0; i < 320; i++) out.write(block);
                throw new AssertionError("disk limit not reached");
            } catch (java.io.IOException failure) {
                require(failure.getMessage().contains("No space left"), "wrong failure");
            }
            // A failed large allocation can leave enough blocks for a tiny commit.
            // Flush deferred allocation and exhaust even single-block writes.
            try (var tail = new java.io.FileOutputStream(fill.toFile(), true)) {
                tail.getFD().sync();
                byte[] block = new byte[4096];
                for (int i = 0; i < 4096; i++) {
                    tail.write(block);
                    tail.getFD().sync();
                }
                throw new AssertionError("small allocations still possible");
            } catch (java.io.IOException failure) {
                require(failure.getMessage().contains("No space left"), "wrong small write failure");
            }
            System.out.println("Remaining usable bytes "+Files.getFileStore(fill).getUsableSpace());
            request(0,"late","Could not read or save local state");
            unchanged(before);
            request(18,"standard","$400");
            System.out.println("TEST SYSTEM DECISION");
            Thread.sleep(12000);
        } finally {
            Files.deleteIfExists(fill);
        }
        request(19,"standard","$400");
        request(0,"late","Verified · Nothing new");
        System.out.println("PASS low storage, unchanged progress, debit refused and retry");
    }
    static final String selectionMarker=String.join("-", "SYNTHETIC", "TRACE", "4782");
    static final String clipboardMarker="synthetic clipboard control 8841";

    static boolean contains(java.awt.datatransfer.Clipboard source,String marker) throws Exception {
        var value=source.getContents(null);
        var format=java.awt.datatransfer.DataFlavor.stringFlavor;
        return value!=null && value.isDataFlavorSupported(format) && marker.equals(value.getTransferData(format));
    }
    static void sampleDisplay(String phase) throws Exception {
        // Use another X client. Log only comparisons, never clipboard contents.
        Process peer=new ProcessBuilder("/intent-os/jre/bin/java","-Xmx48m","-XX:TieredStopAtLevel=1",
                "-cp",System.getProperty("java.class.path"),Walkthrough.class.getName(),"sample",phase)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        require(peer.waitFor(30,TimeUnit.SECONDS) && peer.exitValue()==0,"display peer");
    }
    static void markers() throws Exception {
        // Dismissing Rover's modal dialog can leave the entire frame inactive.
        // Click as a user would. Selection without focus cannot test PRIMARY.
        Robot mouse=new Robot();
        ui(()->{
            Point p=d.input.getLocationOnScreen();
            mouse.mouseMove(p.x+d.input.getWidth()/2,p.y+d.input.getHeight()/2);
        });
        mouse.mousePress(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
        mouse.mouseRelease(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
        for (int i=0; i<50 && !d.input.isFocusOwner(); i++) Thread.sleep(50);
        ui(()->{
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new java.awt.datatransfer.StringSelection(clipboardMarker),null);
            require(d.input.isFocusOwner(),"input selection requires focus");
            d.input.setText(selectionMarker);
            d.input.selectAll();
            d.input.copy();
            require(d.input.getSelectionStart()==0 && d.input.getSelectionEnd()==selectionMarker.length(),
                    "selection lost");
            d.input.replaceSelection("edit");
            require("edit".equals(d.input.getText()),"replace selection");
            d.input.setText(selectionMarker);
            d.input.selectAll();
        });
    }
    static void privacy() throws Exception {
        String marker=selectionMarker;
        var clipboard=Toolkit.getDefaultToolkit().getSystemClipboard();
        var primary=Toolkit.getDefaultToolkit().getSystemSelection();
        var format=java.awt.datatransfer.DataFlavor.stringFlavor;
        ui(()->{
            clipboard.setContents(new java.awt.datatransfer.StringSelection("baseline"),null);
            primary.setContents(new java.awt.datatransfer.StringSelection("primary control"),null);
            d.input.setText(marker);
            d.input.selectAll();
            d.input.copy();
            d.input.postActionEvent();
        });
        waitReply();
        require("baseline".equals(clipboard.getData(format)),"clipboard changed");
        var selection=primary.getContents(null);
        boolean selected=selection!=null && selection.isDataFlavorSupported(format)
                && marker.equals(selection.getTransferData(format));
        require(!selected,"draft disclosed via primary");
        expect("Request unavailable");
        // Inject an invented value as data only, after the persistence assertions.
        Desktop.save(Path.of("notes"),marker);
        nav("My notes"); expect(marker);
        nav("System"); click("Clear saved activity…"); click("Cancel");
        require(Files.readString(Path.of("notes")).equals(marker),"cancel deleted notes");
        click("Clear saved activity…"); click("Delete saved activity");
        for(String name:java.util.List.of("notes","dashboard.txt","rover","reviews")){
            require(!Files.exists(Path.of(name)) && !Files.exists(Path.of(name+".pending")),"data retained");
        }
        nav("My notes"); expect("No notes yet");
        request(19,"standard","$400.00");
        System.out.println("PASS clipboard copy, cancellation, logical deletion and retained balance");
    }
    static void play() throws Exception {
        require("intent".equals(System.getProperty("user.name")),"unexpected user");
        String phase = Files.exists(stage) ? Files.readString(stage) : "lock";
        expect("What’s on your mind?");
        sampleDisplay(phase+"-entry");
        require(d.frame.isShowing() && d.input.isEnabled(),"Home unavailable");
        System.out.println("COMPOSER "+phase);
        if (phase.equals("lock")) {
            Toolkit.getDefaultToolkit().getSystemSelection().setContents(
                    new java.awt.datatransfer.StringSelection(selectionMarker),null);
            sampleDisplay("control");
            markers();
            sampleDisplay("before-lock");
            Files.writeString(stage,"first");
            System.out.println("TEST DISPLAY LOCK");
            Thread.sleep(30000);
            throw new AssertionError("manual lock did not end session");
        }
        if (phase.equals("first")) {
            for (String f : files) require(!Files.exists(Path.of(f)), "expected fresh profile");
            markers();
            sampleDisplay("before-cancel");
            ui(()->{d.ask(18);d.send.doClick(0);});
            sampleDisplay("after-cancel");
            sample("idle-start"); Thread.sleep(3000); sample("idle-end");
            capture("home"); sample("active-start");
            personal(); stories(); replay(); rover();
            sample("active-end");
            for (String f : files) Files.copy(Path.of(f), Path.of(f+".before"));
            Files.writeString(Path.of("reviews.pending"),"{");
            Files.writeString(Path.of("rover.pending"),"incomplete");
            require(!Files.isReadable(Path.of("/home/ledger/balance.json")), "direct ledger access");
            Files.writeString(stage,"restart");
            markers();
            sampleDisplay("before-crash");
            System.out.println("INTERRUPT with pending files");
            Runtime.getRuntime().halt(75);
        }
        checkSaved();
        request(10,"standard","No extra move",east);
        request(19,"standard","$400");
        request(0,"late","1 unseen   /   D");
        if (phase.equals("restart")) {
            checkSaved();
            Files.writeString(stage,"reboot");
            System.out.println("PASS process recovery");
        } else {
            require(phase.equals("reboot"),"demo already complete");
            capture("after-reboot-D"); click("Mark caught up");
            request(0,"late","Verified · Nothing new");
            request(1,"correction","Nothing new");
            request(2,"standard","4 unseen");
            request(16,"standard","SSD cleanup");
            nav("Home"); click("Pinned dashboard"); expect("SSD cleanup"); capture("after-reboot-pin");
            request(10,"standard","No extra move",east); capture("after-reboot-rover");
            request(9,"standard","Docked at C2");
            storagePressure();
            privacy();
            Files.writeString(stage,"complete");
            try(var shots = Files.list(Path.of("."))) {
                require(shots.filter(p -> p.toString().endsWith(".png")).count() == 19, "incomplete captures");
            }
            System.out.println("PASS second cold boot and continued operation");
        }
        nav("System"); expect("Installed Linux session"); click("Shut down");
    }
    public static void main(String[] args) throws Exception {
        if(args.length==2 && args[0].equals("sample")) {
            var kit=Toolkit.getDefaultToolkit();
            boolean primary=contains(kit.getSystemSelection(),selectionMarker);
            boolean clipboard=contains(kit.getSystemClipboard(),clipboardMarker);
            System.err.println("DISPLAY PEER "+args[1]+" primary="+primary+" clipboard="+clipboard);
            System.exit(0);
        }
        Desktop.run(args, desktop -> {
            d=desktop;
            new Thread(() -> {
                try { play(); }
                catch (Throwable e) {
                    e.printStackTrace();
                    System.out.println("DEMO FAILED");
                    Runtime.getRuntime().halt(70);
                }
            }).start();
        });
    }
}

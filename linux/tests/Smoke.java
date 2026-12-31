package os.intent;

import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Smoke {
    static Desktop d;
    static String app;
    static void ui(Desktop.Act a) throws Exception {
        var task=new FutureTask<Void>(()->{a.run();return null;});
        SwingUtilities.invokeAndWait(task);
        task.get();
    }
    static void launch(String mode) throws Exception {
        ui(()->d=new Desktop(app,mode));
    }
    static String inspect(Component c,String click) {
        if(c instanceof JButton b) {
            if(b.getText().equals(click)) b.doClick(0);
            return b.getText()+"\n";
        }
        if(c instanceof JLabel l) return l.getText()+"\n";
        if(c instanceof JTextArea t) return t.getText()+"\n";
        String s="";
        if(c instanceof JPanel p) for(Component k:p.getComponents()) s+=inspect(k,click);
        return s;
    }
    static void expect(String wanted) throws Exception {
        ui(()->{
            String s=inspect(d.page,null);
            if(!s.contains(wanted)) throw new AssertionError(wanted+" missing from "+s);
        });
    }
    static void click(String name) throws Exception {
        expect(name);
        ui(()->inspect(d.page,name));
    }
    static void scene(String s) throws Exception {ui(()->d.scene.setSelectedItem(s));}
    static void waitReply() throws Exception {
        for(int i=0;i<800;i++) {
            boolean[] busy={true};
            ui(()->busy[0]=d.busy);
            if(!busy[0]) return;
            Thread.sleep(50);
        }
        throw new AssertionError("timeout");
    }
    static void ask(int i) throws Exception {
        ui(()->{d.input.setText(Desktop.prompts[i]);d.input.postActionEvent();});
        waitReply();
    }
    static void capture(String name) throws Exception {
        Thread.sleep(150);
        ui(()->ImageIO.write(new Robot().createScreenCapture(d.frame.getBounds()),"png",new File(name+".png")));
    }
    static void stop() throws Exception {
        scene("slow");
        ui(()->d.ask(0));
        for(int i=0;i<150 && d.reading==null;i++) Thread.sleep(20);
        Process pending=d.reading;
        if(pending==null) throw new AssertionError("no source worker");
        Thread.sleep(d.mode.equals("browser")?2500:150);
        if(!pending.isAlive()) throw new AssertionError("source finished too soon");
        ui(()->d.send.doClick(0));
        scene("standard");
        ask(0);
        if(pending.isAlive()) throw new AssertionError("worker still running");
        expect("Nothing new");
        System.out.println(d.mode+" cancelled and next request verified");
    }
    public static void main(String[] args) throws Exception {
        app=args[0];
        try {
            launch("recording");capture("home");
            ask(0);click("Since 6:30 PM");expect("3 unseen");expect("A   B   C");capture("replay");
            click("Open A");click("Done");ask(0);expect("2 unseen");expect("B   C");
            click("Full window");scene("late");click("Mark caught up");expect("A   B   C");click("Done");
            ui(d::close);launch("recording");scene("late");ask(0);expect("1 unseen   /   D");
            Path staging=Files.createDirectory(Path.of("reviews.pending"));
            String before=Files.readString(Path.of("reviews"));
            click("Mark caught up");expect("Could not read or save local state");
            if(!Files.readString(Path.of("reviews")).equals(before)) throw new AssertionError();
            Files.delete(staging);
            ask(0);expect("1 unseen   /   D");
            click("Mark caught up");ask(0);expect("Nothing new");
            String saved=Files.readString(Path.of("reviews"));
            scene("partial");ask(0);expect("Read only");
            if(!Files.readString(Path.of("reviews")).equals(saved)) throw new AssertionError();
            Files.writeString(Path.of("reviews.pending"),"{");
            stop();
            scene("switch");ask(0);expect("Choose a starting point");
            click("Since 6:30 PM");expect("3 unseen   /   A   B   C");scene("standard");
            ask(1);expect("3–2");capture("yankees");click("See the scoring plays");expect("P1");expect("P2");
            click("Mark caught up");scene("quiet");ask(1);expect("Quiet half-inning");
            scene("correction");ask(1);expect("1 unseen   /   P1");
            click("Done");ask(1);expect("1 unseen   /   P1");
            click("Mark caught up");scene("standard");ask(1);expect("Nothing new");
            scene("final");ask(1);expect("Final");
            scene("newgame");ask(1);expect("New game");expect("1 unseen");
            scene("standard");ask(2);click("Since 6:30 PM");expect("6 unseen");capture("social");
            click("2 meetup updates");click("Done");ask(2);expect("4 unseen");
            scene("stale");ask(2);expect("Stale");ui(d::saved);expect("Cached offline");
            scene("switch");ask(2);expect("Choose a starting point");
            scene("standard");ask(2);expect("4 unseen");click("3 trip photos");click("Mark caught up");
            scene("late");ask(2);expect("2 unseen   /   M3   R1");
            scene("denied");ask(2);expect("Access revoked");
            ui(d::saved);
            ui(()->{if(inspect(d.page,null).contains("social  /  demo  /  friends")) throw new AssertionError("revoked cache");});
            expect("social  /  guest  /  friends");
            scene("late");ask(2);expect("2 unseen   /   M3   R1");click("Full window");
            click("Mark caught up");ask(2);expect("Nothing new");
            scene("standard");ask(12);expect("Score lookup");ask(13);expect("1 of 6");
            ask(3);ask(5);expect("3 moves left");click("Rotate right");ask(6);ask(9);
            ask(4);expect("B2 · East · 1 move left");capture("rover");click("Rotate left");expect("No turning");
            ui(d::close);launch("recording");ask(10);expect("No extra move");expect("B2 · East · 1 move left");
            ask(4);ui(()->d.ask(9));click("Forward");waitReply();expect("Board changed");expect("Docked");
            ask(15);ask(16);expect("SSD cleanup");ask(17);click("Pin snapshot");click("Pinned dashboard");expect("SSD cleanup");click("Unpin");
            if(Files.exists(d.pin)) throw new AssertionError("pin survived dismissal");
            ask(18);click("Cancel");waitReply();expect("Cancelled");ask(19);expect("$500");
            ask(18);click("Approve withdrawal");waitReply();expect("$400");
            ui(d::close);launch("recording");ask(19);expect("$400");
            System.out.println("Desktop replay, sports, social, rover, history, notes and approval passed");
            if(args.length>1) {ui(d::close);launch("browser");stop();}
        } finally {if(d!=null) ui(d::close);}
    }
}

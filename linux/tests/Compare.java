package os.intent;

import java.util.*;
import java.util.regex.Pattern;

/** Paired scripted UI observations. Run each case in a new directory and process. */
public class Compare extends Smoke {
    static final List<String> PLAYS=List.of("P1","P2"), POSTS=List.of("M1","M2","T1","T2","T3","R1");
    static final Pattern IDS=Pattern.compile("\\b(P1|P2|M1|M2|T1|T2|T3|R1)\\b");
    static final List<String> seen=new ArrayList<>();
    static int actions;
    static void press(String name) throws Exception {click(name);actions++;}
    static void read(String... required) throws Exception {
        ui(()->{
            String content=inspect(d.page,null);
            for(String s:required)
                if(!content.contains(s)) throw new AssertionError("Missing "+s);
            IDS.matcher(content).results().forEach(m->seen.add(m.group()));
        });
    }
    public static void main(String[] args) throws Exception {
        app=args[0];
        int prompt=Integer.parseInt(args[1]);
        boolean sports=prompt==1 || prompt==12;
        List<String> expected=sports?PLAYS:POSTS;
        try {
            launch("recording");
            ui(()->d.input.setText(Desktop.prompts[prompt]));
            long start=System.nanoTime();
            ui(()->d.send.doClick(0));
            actions++;
            waitReply();
            if(sports) {
                if(prompt==12) {
                    read("tied 1–1","seventh","3–2","Two outs","runner on second","9:04 PM");
                    press("Scoring log");
                } else {
                    expect("tied 1–1");expect("seventh");expect("3–2");expect("Two outs");
                    expect("runner on second");expect("9:04 PM");
                }
                read("Fifth · Two-run double","Sixth · Solo homer");
            } else if(prompt==13) {
                String[] posts={"Kai","Jules","Bea","Kai","Bea","Sol"};
                for(int i=0;i<6;i++) {
                    if(i>0) press("Next post");
                    read(posts[i],i<2?(i==0?"meetup":"picnic"):i<5?"Trip photo":"Recipe");
                }
            } else {
                press("Since 6:30 PM");
                read("4 of 4 selected accounts","2 meetup updates","3 trip photos","1 recipe");
            }
            long ms=(System.nanoTime()-start)/1_000_000;
            int misses=(int)expected.stream().filter(id->!seen.contains(id)).count();
            int repeats=seen.size()-new HashSet<>(seen).size();
            press("Done");
            expect("What’s on your mind?");
            System.out.printf("prompt=%d elapsed_ms=%d missing=%d repeats=%d actions=%d ids=%s%n",
                    prompt,ms,misses,repeats,actions,seen);
            if(!seen.equals(expected)) throw new AssertionError("Unexpected event log");
        } finally {if(d!=null) ui(d::close);}
    }
}

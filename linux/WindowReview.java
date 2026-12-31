package os.intent;

import java.util.*;
import org.json.*;

/** All callbacks close over a single immutable response, even if Next check changes. */
final class WindowReview {
    final Desktop h;
    final JSONObject w;
    final String view;
    final boolean cached, writable, baseline;
    final List<JSONObject> all=new ArrayList<>();
    JSONObject state;

    WindowReview(Desktop home,String view,JSONObject window,boolean cached) {
        h=home;
        w=window;
        this.view=view;
        this.cached=cached;
        baseline=view.equals("score") || view.equals("feed");
        writable=!baseline && !cached && ReviewStore.complete(w);
    }

    void begin() throws Exception {
        JSONArray rows=w.getJSONArray("events");
        for(int i=0;i<rows.length();i++) {
            JSONObject e=rows.getJSONObject(i);
            if("yankees".equals(w.getString("source")) ||
                    e.getString("time").compareTo("2026-06-13T18:30:00-04:00")>=0) all.add(e);
        }
        if(baseline && ReviewStore.complete(w)) {
            if(view.equals("feed") && !all.isEmpty()) { post(0); return; }
            h.start(view.equals("score")?"Score lookup":"Feed · Empty");
            h.caption("Saved synthetic data · "+w.getString("observed")+" · No live updates");
            h.text(w.getString("summary"));
            if(!all.isEmpty()) h.action("Scoring log",()->details(all));
            h.done();
            return;
        }
        if(writable || (!cached && w.getString("coverage").equals("denied")))
            h.history.save(w,"check",all);
        state=h.history.state(w);
        if(writable && !view.equals("yankees") && !state.optBoolean("start")) {
            h.start("Choose a starting point");
            h.text("No prior visit saved for "+scope()+". History is local to this user.");
            h.primary("Since 6:30 PM",()->{h.history.save(w,"start",all);summary(false);});
            h.done();
        } else summary(false);
    }
    String scope() {return w.optString("account")+" / "+w.optString("scope");}
    void header() {
        h.start(switch(view) {
            case "yankees","score" -> "Yankees";
            case "social","feed" -> "Selected posts";
            default -> "Replay";
        });
        String stamp=w.optString("observed").replace("T"," ");
        h.caption(scope()+"   ·   "+stamp);
        if(!cached) h.caption("Saved synthetic data · Offline, no live updates");
        if(cached) h.text("Cached offline · Read only · No fresh check");
        else if(writable) h.caption("Complete saved window"+(view.equals("yankees")?"":"   /   Since 6:30 PM"));
        else if(!ReviewStore.complete(w)) {
            h.text(("stale".equals(w.optString("freshness"))?"Stale · ":"")+w.optString("coverage")+"  "+
                    w.optString("reason")+"  "+w.optJSONArray("missing").optString(0));
            h.caption("Read only · Last successful check  "+state.optString("check","none"));
        }
    }
    void summary(boolean full) throws Exception {
        state=h.history.state(w);
        var pending=all.stream().filter(e->!ReviewStore.includes(state,"ack",e)).toList();
        var shown=full || !writable?List.copyOf(all):pending.stream()
                .filter(e->!ReviewStore.includes(state,"viewed",e)).toList();
        header();
        if(!w.optString("summary").isEmpty()) h.text(w.getString("summary"));
        if(writable && !full && pending.isEmpty()) {
            if(!w.optString("summary").startsWith("Quiet")) h.text("Verified · Nothing new in this scope.");
        } else if(writable && shown.isEmpty()) {
            h.text("All viewed · Not marked caught up");
        } else if(!shown.isEmpty()) {
            h.text(shown.size()+(full?" in full window":writable?" unseen":" available")+"   /   "+
                    String.join("   ",shown.stream().map(e->e.optString("id")).toList()));
            if(view.equals("yankees")) {
                for(JSONObject e:shown) h.text(e.getString("text"));
                h.action("See the scoring plays",()->details(shown));
            } else if(view.equals("social")) {
                for(String kind:List.of("meetup","trip","recipe")) {
                    var group=shown.stream().filter(e->kind.equals(e.optString("kind"))).toList();
                    if(!group.isEmpty()) h.action(group.size()+" "+switch(kind) {
                        case "meetup" -> "meetup update"; case "trip" -> "trip photo"; default -> "recipe";
                    }+(group.size()==1?"":"s"),()->details(group));
                }
                h.action("See all "+shown.size(),()->details(shown));
            } else for(JSONObject e:shown) h.action("Open "+e.getString("id"),()->details(List.of(e)));
        }
        if(writable && !full && shown.size()<all.size()) h.action("Full window",()->summary(true));
        finish(shown);
    }
    void finish(List<JSONObject> displayed) {
        if(writable && displayed.stream().anyMatch(e->!ReviewStore.includes(state,"ack",e)))
            h.action("Mark caught up",()->{h.history.save(w,"ack",displayed);
                h.start("Marked caught up");
                h.text("Saved on this device   /   "+scope());
                h.text(String.join("   ",displayed.stream().map(e->e.optString("id")).toList()));
                h.done();});
        h.done();
    }
    void item(JSONObject e) {
        h.caption(e.optString("id")+"  ·  rev "+e.optInt("revision")+"   /   "+e.optString("author")+"   /   "+e.optString("time"));
        h.text(e.optString("text"));
    }
    void post(int i) {
        h.start("Feed   /   "+(i+1)+" of "+all.size());
        h.caption("Saved synthetic data · "+w.optString("observed")+" · No live updates");
        item(all.get(i));
        if(i+1<all.size()) h.action("Next post",()->post(i+1));
        h.done();
    }
    void details(List<JSONObject> rows) throws Exception {
        if(writable) h.history.save(w,"viewed",rows);
        header();
        for(JSONObject e:rows) item(e);
        if(!baseline) h.action("Back to review",()->summary(false));
        finish(rows);
    }
}

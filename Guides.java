package dk.w0bz.portrait;

import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.nio.charset.StandardCharsets;

final class Guides extends LinearLayout {
    private static final ExecutorService worker=Executors.newSingleThreadExecutor();
    private static volatile GuideData cached;
    private static long loaded;
    private static final int MINT=0xff77ebbf, DIM=0xffb3ccc5, WHITE=0xfff3faf8;
    private final Wiki wiki;
    private final SharedPreferences prefs,stars;
    private SharedPreferences progress;
    private GuideData guide;
    private int index,request;
    private boolean hide,listing;
    private ScrollView scroll;
    private LinearLayout body;

    private int dp(int n){return wiki.dp(n);}
    Guides(Wiki wiki){
        super(wiki.getContext());
        this.wiki=wiki;
        prefs=getContext().getSharedPreferences("guide-settings",0);
        stars=getContext().getSharedPreferences("guide-favourites",0);
        setOrientation(VERTICAL);
        setBackgroundColor(0xff102322);
        setVisibility(GONE);
        hide=prefs.getBoolean("hide",false);
    }
    private TextView text(String value,int size,int color){
        TextView t=new TextView(getContext());
        t.setText(value);t.setTextColor(color);t.setTextSize(size);
        t.setPadding(dp(12),dp(6),dp(12),dp(6));
        return t;
    }
    private TextView button(String title,Runnable run){
        TextView t=wiki.action(title,run);
        t.setTextSize(14);t.setMinHeight(dp(44));t.setPadding(dp(4),0,dp(4),0);
        return t;
    }
    private void slot(LinearLayout row,String title,Runnable run){
        row.addView(button(title,run),new LayoutParams(0,-1,1));
    }
    private void header(String title,Runnable action){
        removeAllViews();
        LinearLayout row=new LinearLayout(getContext());
        row.setBackgroundColor(0xff193632);
        slot(row,title,action);slot(row,"Wiki",this::exit);slot(row,"Close",wiki.dismiss);
        addView(row,-1,dp(44));
    }
    private void content(){
        scroll=new ScrollView(getContext());
        scroll.setBackgroundColor(0xff102322);
        setBackgroundColor(Color.TRANSPARENT);
        scroll.setAlpha(wiki.page.getAlpha());
        body=new LinearLayout(getContext());body.setOrientation(VERTICAL);
        scroll.addView(body,-1,-2);addView(scroll,new LayoutParams(-1,0,1));
    }
    private void link(String name,Runnable task){
        TextView t=button(name,task);
        t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        t.setPadding(dp(14),dp(6),dp(12),dp(6));
        body.addView(t,-1,-2);
    }
    private int checkpoint;
    void checkpoint(int number){
        wiki.showGuides();
        checkpoint=number;
        load(GuideData.IRON);
    }
    void open(){
        wiki.showGuides();
        menu();
    }
    boolean resumeOnOpen(){
        if(!prefs.getBoolean("active",false))return false;
        wiki.showGuides();
        load(prefs.getString("last",GuideData.IRON));return true;
    }
    void cancel(){request++;checkpoint=0;}
    void exit(){
        cancel();prefs.edit().putBoolean("active",false).apply();
        wiki.hideGuides();
    }
    void back(){
        if(listing)display(index,0);
        else if(guide!=null)menu();
        else exit();
    }
    private void article(String url,String label){
        exit();wiki.openArticle(url,label);
    }
    private void menu(){
        request++;guide=null;listing=false;checkpoint=0;
        prefs.edit().putBoolean("active",false).apply();
        removeAllViews();
        LinearLayout row=new LinearLayout(getContext());
        row.setBackgroundColor(0xff193632);
        slot(row,"‹ Wiki",this::exit);slot(row,"Close",wiki.dismiss);
        addView(row,-1,dp(44));content();
        body.addView(text("GUIDES",12,DIM));
        link("Ironman  ·  Optimal quest guide",()->load(GuideData.IRON));
        String current=wiki.page.getUrl();
        if(GuideData.valid(current)){
            String url=current.split("#",2)[0];
            link("Checklist from current Wiki page",()->load(url));
        }
        String last=prefs.getString("last","");
        if(!last.isEmpty()&&!last.equals(GuideData.IRON))link("Continue  ·  "+prefs.getString("title","guide"),()->load(last));
        if(!stars.getAll().isEmpty())body.addView(text("FAVOURITES",12,DIM));
        for(String url:stars.getAll().keySet())link("★  "+stars.getString(url,""),()->load(url));
        body.addView(text("Open any Wiki article with a checklist, then select it here. Progress saves on this phone.",14,DIM));
    }
    private void load(String url){
        int token=++request;
        guide=null;listing=false;
        header("Guides",this::menu);content();
        body.addView(text("Reading the OSRS Wiki…",16,DIM));
        if(cached!=null && cached.url.equals(url) && android.os.SystemClock.elapsedRealtime()-loaded<1800000){
            show(cached);return;
        }
        worker.execute(()->{
            try{
                GuideData result=GuideData.fetch(url);
                postResult(token,()->{
                    if(result.steps.isEmpty()){
                        body.removeAllViews();
                        body.addView(text("No supported checklist on this page.",16,WHITE));
                        link("Choose another guide",this::menu);return;
                    }
                    loaded=android.os.SystemClock.elapsedRealtime();cached=result;
                    show(result);
                });
            }catch(Exception|LinkageError failure){
                android.util.Log.w("PortraitGuide","Guide unavailable",failure);
                postResult(token,()->{
                    body.removeAllViews();
                    body.addView(text("Couldn’t load the guide. Your progress is saved.",16,WHITE));
                    link("Try again",()->load(url));link("Choose another guide",this::menu);
                });
            }
        });
    }
    private void postResult(int token,Runnable task){
        new android.os.Handler(android.os.Looper.getMainLooper()).post(()->{
            if(token==request && isAttachedToWindow())task.run();
        });
    }
    private static String key(String s){
        return UUID.nameUUIDFromBytes(s.getBytes(StandardCharsets.UTF_8)).toString();
    }
    private void show(GuideData data){
        guide=data;
        progress=getContext().getSharedPreferences("steps-"+key(data.url),0);
        if(checkpoint>0){
            int requested=checkpoint;checkpoint=0;
            if(requested>data.steps.size()){
                Toast.makeText(getContext(),"Step number outside this guide",Toast.LENGTH_SHORT).show();
                menu();return;
            }
            index=requested-1;
            confirmThrough(true);
            return;
        }
        activate();
        String id=progress.getString("current","");
        for(int i=0;i<data.steps.size();i++)if(data.steps.get(i).id.equals(id)){
            display(i,progress.getInt("offset",0));return;
        }
        resume();
    }
    private boolean done(int i){return progress.getBoolean("done/"+guide.steps.get(i).id,false);}
    private int count(){int n=0;for(int i=0;i<guide.steps.size();i++)if(done(i))n++;return n;}
    private void resume(){
        for(int i=0;i<guide.steps.size();i++)if(!done(i)){display(i,0);return;}
        display(guide.steps.size()-1,0);
        Toast.makeText(getContext(),"All steps complete",Toast.LENGTH_SHORT).show();
    }
    private void move(int delta){
        for(int i=index+delta;i>=0 && i<guide.steps.size();i+=delta){
            if(!hide||!done(i)){display(i,0);return;}
        }
        list();
    }
    private void list(){
        listing=true;setBackgroundColor(0xff102322);
        header("‹ Step",()->display(index,progress.getInt("offset",0)));
        LinearLayout tools=new LinearLayout(getContext());
        slot(tools,"Resume",this::resume);
        slot(tools,hide?"Show all":"Hide done",()->{hide=!hide;prefs.edit().putBoolean("hide",hide).apply();list();});
        boolean star=stars.contains(guide.url);
        slot(tools,star?"★ Saved":"☆ Save",()->{
            if(star)stars.edit().remove(guide.url).apply();
            else stars.edit().putString(guide.url,guide.title).apply();
            list();
        });
        addView(tools,-1,dp(44));
        List<Integer> positions=new ArrayList<>();
        for(int i=0;i<guide.steps.size();i++)if(!hide||!done(i))positions.add(i);
        if(positions.isEmpty()){addView(text("All steps complete. Tap Show all to review.",15,WHITE));return;}
        EditText filter=new EditText(getContext());
        filter.setSingleLine(true);filter.setTextSize(15);filter.setTextColor(WHITE);
        filter.setHintTextColor(DIM);filter.setHint("Find a quest or step number");
        filter.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE|android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        addView(filter,-1,dp(44));
        ListView lv=new ListView(getContext());
        lv.setAdapter(new BaseAdapter(){
            public int getCount(){return positions.size();}
            public Object getItem(int i){return positions.get(i);}
            public long getItemId(int i){return positions.get(i);}
            public View getView(int pos,View recycled,ViewGroup parent){
                int i=positions.get(pos);
                TextView t=text((done(i)?"✓  ":"")+(i+1)+"   "+guide.steps.get(i).title,15,i==index?MINT:WHITE);
                t.setGravity(Gravity.CENTER_VERTICAL);t.setMinHeight(dp(48));return t;
            }
        });
        List<Integer> all=new ArrayList<>(positions);
        filter.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(android.text.Editable s){
                String term=s.toString().trim().toLowerCase(Locale.ROOT);
                positions.clear();
                for(int i:all)if(guide.steps.get(i).title.toLowerCase(Locale.ROOT).contains(term) ||
                    Integer.toString(i+1).equals(term))positions.add(i);
                ((BaseAdapter)lv.getAdapter()).notifyDataSetChanged();
                lv.setSelection(0);
            }
        });
        lv.setOnItemClickListener((v,row,pos,id)->display(positions.get(pos),0));
        addView(lv,new LayoutParams(-1,0,1));lv.setSelection(Math.max(0,positions.indexOf(index)));
    }
    void updateOpacity(float alpha){
        if(scroll!=null)scroll.setAlpha(alpha);
    }
    void refreshText(){if(guide!=null&&!listing)display(index,scroll.getScrollY());}
    private String taskId(GuideData.Step step,String text,Map<String,Integer> seen){
        int repeat=seen.getOrDefault(text,0);seen.put(text,repeat+1);
        return "task/"+step.id+"/"+key(text)+"/"+repeat;
    }
    private void activate(){
        prefs.edit().putString("last",guide.url).putString("title",guide.title).putBoolean("active",true).apply();
    }
    private void confirmThrough(){confirmThrough(false);}
    private void confirmThrough(boolean shortcut){
        int offset=scroll.getScrollY();
        Runnable cancel=shortcut?this::exit:()->display(index,offset);
        header("Cancel",cancel);content();
        body.addView(text("Done through "+guide.steps.get(index).title+"?",18,WHITE));
        body.addView(text("This checks steps 1–"+(index+1)+" and all their tasks on this phone. Only confirm if you finished them.",15,DIM));
        link("Confirm and continue",()->{
            SharedPreferences.Editor edit=progress.edit();
            for(int i=0;i<=index;i++){
                GuideData.Step step=guide.steps.get(i);
                edit.putBoolean("done/"+step.id,true);
                Map<String,Integer> seen=new HashMap<>();
                for(GuideData.Line line:step.lines)if(line.task)edit.putBoolean(taskId(step,line.text,seen),true);
            }
            edit.apply();activate();resume();
        });
        link("Cancel",cancel);
    }
    private void display(int pos,int y){
        wiki.ime().hideSoftInputFromWindow(getWindowToken(),0);
        listing=false;index=pos;
        GuideData.Step step=guide.steps.get(index);

        progress.edit().putString("current",step.id).putInt("offset",y).apply();
        header("Guides",this::menu);content();
        int n=guide.steps.size();
        TextView meter=text("STEP "+(index+1)+" / "+n+"      ·      "+count()+" completed",12,MINT);
        meter.setTypeface(Typeface.DEFAULT_BOLD);body.addView(meter);
        TextView title=text(step.title,20,WHITE);title.setTypeface(Typeface.DEFAULT_BOLD);
        body.addView(title);
        if(!step.place.isEmpty())body.addView(text(step.place,14,DIM));
        if(index>0 && count()<index && !done(index))link("Done through here…",this::confirmThrough);
        if(!step.link.isEmpty())link("Open Wiki walkthrough  ↗",()->article(step.link,step.title));
        int size=Math.round(16*wiki.page.getSettings().getTextZoom()/80f);
        Map<String,Integer> seen=new HashMap<>();
        for(GuideData.Line line:step.lines){
            if(!line.task){body.addView(text(line.text,size,WHITE));continue;}
            String id=taskId(step,line.text,seen);
            boolean checked=progress.getBoolean(id,false);
            if(checked && hide)continue;
            CheckBox box=new CheckBox(getContext());
            box.setButtonTintList(android.content.res.ColorStateList.valueOf(MINT));
            box.setChecked(checked);box.setText(line.text);box.setTextSize(size);
            box.setMinHeight(dp(50));box.setPadding(dp(6),dp(10),dp(8),dp(10));
            box.setLineSpacing(dp(2),1);box.setTextColor(checked?DIM:WHITE);
            GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(10));bg.setColor(0xff1a3733);
            box.setBackground(bg);
            LayoutParams params=new LayoutParams(-1,-2);params.setMargins(dp(10+Math.min(3,line.depth)*16),dp(3),dp(10),dp(3));
            body.addView(box,params);
            box.setOnCheckedChangeListener((b,on)->{
                progress.edit().putBoolean(id,on).apply();
                box.setTextColor(on?DIM:WHITE);
                if(on&&hide)box.setVisibility(GONE);
            });
        }
        link("OSRS Wiki  ·  "+guide.title+"  ↗",()->article(guide.url,guide.title));
        body.addView(text("Adapted from OSRS Wiki contributors · CC BY-NC-SA 3.0",12,DIM));
        LinearLayout nav=new LinearLayout(getContext());nav.setBackgroundColor(0xff193632);
        slot(nav,"‹ Prev",()->move(-1));slot(nav,"Steps",this::list);
        slot(nav,done(index)?"Undo":"Done ✓",()->{
            boolean complete=!done(index);
            progress.edit().putBoolean("done/"+step.id,complete).apply();
            if(complete)move(1);else display(index,0);
        });
        slot(nav,"Next ›",()->move(1));
        addView(nav,-1,dp(46));
        ScrollView current=scroll;
        current.post(()->{if(current==scroll)current.scrollTo(0,y);});
        current.setOnScrollChangeListener((v,x,offset,oldX,oldY)->{
            if(current==scroll && !listing && guide!=null && guide.steps.get(index)==step)
                progress.edit().putInt("offset",offset).apply();
        });
    }
}

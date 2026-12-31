package dk.w0bz.portrait;

import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.*;
import android.webkit.*;
import android.widget.*;

class Wiki extends Panel {
    final WebView page;
    final Guides guides;
    @Override void onOpacity(float alpha){guides.updateOpacity(alpha);}
    final LinearLayout row;
    void showGuides(){
        ime().hideSoftInputFromWindow(getWindowToken(),0);
        row.setVisibility(GONE);history.setVisibility(GONE);page.setVisibility(GONE);
        guides.setVisibility(VISIBLE);
    }
    void hideGuides(){
        guides.setVisibility(GONE);row.setVisibility(VISIBLE);page.setVisibility(VISIBLE);
    }
    void openArticle(String url,String label){
        if(!GuideData.valid(url))return;
        restoreUrl=null;ready=false;
        query.setText(label);remember(label);page.requestFocus();page.loadUrl(url);
    }
    private String restoreUrl;
    private int restoreY;
    private boolean closed,ready;
    private boolean wikiUrl(String url){
        if(url==null)return false;
        Uri uri=Uri.parse(url);
        return "https".equals(uri.getScheme()) && host.equals(uri.getHost());
    }
    private void restorePosition(int attempts){
        if(closed || restoreUrl==null || !restoreUrl.equals(page.getUrl()))return;
        page.scrollTo(0,restoreY);
        if(page.getScrollY()==restoreY || attempts==0)restoreUrl=null;
        else page.postDelayed(()->restorePosition(attempts-1),100);
    }
    private void savePosition(){
        String url=page.getUrl();
        if(!ready || restoreUrl!=null || !wikiUrl(url) || !recent.contains("q0"))return;
        recent.edit().putString("article",url).putInt("scrollY",page.getScrollY()).apply();
    }
    private void adjustText(int step){
        WebSettings settings=page.getSettings();
        int zoom=Math.max(60,Math.min(120,settings.getTextZoom()+step));
        settings.setTextZoom(zoom);
        if(guides.getVisibility()==VISIBLE)guides.refreshText();
        getContext().getSharedPreferences("wiki-display",0).edit().putInt("zoom",zoom).apply();
        if(feedback!=null)feedback.cancel();
        feedback=Toast.makeText(getContext(),"Wiki text  "+zoom+"%",Toast.LENGTH_SHORT);
        feedback.show();
    }
    private Toast feedback;
    @Override void addReadingControls(LinearLayout bar){
        for(int step:new int[]{-10,10}){
            TextView control=action(step<0?"A−":"A+",()->adjustText(step));
            control.setContentDescription(step<0?"Smaller Wiki text":"Larger Wiki text");
            control.setTextSize(step<0?15:18);
            bar.addView(control,dp(48),dp(48));
        }
    }
    private static final int HISTORY_LIMIT=10;
    final LinearLayout history;
    final android.content.SharedPreferences recent;
    void toggleHistory(){
        if(history.getVisibility()==VISIBLE){
            history.setVisibility(GONE);page.setVisibility(VISIBLE);return;
        }
        ime().hideSoftInputFromWindow(getWindowToken(),0);
        history.removeAllViews();
        ScrollView scroll=new ScrollView(getContext());
        LinearLayout items=new LinearLayout(getContext());
        items.setOrientation(VERTICAL);
        scroll.addView(items,-1,-2);
        history.addView(scroll,new LayoutParams(-1,0,1));
        for(int i=0;i<HISTORY_LIMIT;i++){
            String term=recent.getString("q"+i,"");
            if(term.isEmpty())break;
            TextView item=action(term,()->{query.setText(term);search();});
            item.setSingleLine(true);item.setEllipsize(android.text.TextUtils.TruncateAt.END);
            items.addView(item,-1,dp(48));
        }
        boolean empty=items.getChildCount()==0;
        history.addView(action(empty?"No recent searches":"Clear history",()->{
            recent.edit().clear().apply();toggleHistory();
        }),-1,dp(48));
        page.setVisibility(GONE);history.setVisibility(VISIBLE);
    }
    void remember(String term){
        android.content.SharedPreferences.Editor edit=recent.edit().clear().putString("q0",term);
        int next=1;
        for(int i=0;i<HISTORY_LIMIT && next<HISTORY_LIMIT;i++){
            String previous=recent.getString("q"+i,"");
            if(!previous.isEmpty()&&!previous.equalsIgnoreCase(term))edit.putString("q"+next++,previous);
        }
        edit.apply();
    }
    final EditText query;
    final Runnable dismiss;
    final String host="oldschool.runescape.wiki";
    TextView action(String label,Runnable task){
        TextView t=new TextView(getContext());
        t.setText(label);t.setTextColor(0xff76e5be);t.setTextSize(15);
        t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setOnClickListener(v->task.run());return t;
    }
    Wiki(Context c,Runnable dismiss){
        super(c,"Wiki",.54f);this.dismiss=dismiss;
        setBackgroundColor(0xff102322);setOrientation(VERTICAL);
        row=new LinearLayout(c);
        guides=new Guides(this);
        recent=c.getSharedPreferences("wiki-history",0);
        history=new LinearLayout(c);
        history.setBackgroundColor(0xff102322);
        history.setOrientation(VERTICAL);history.setVisibility(GONE);
        query=new EditText(c);
        query.setHint("Search OSRS Wiki");query.setHintTextColor(0xffaccbc2);
        query.setSingleLine(true);query.setTextColor(Color.WHITE);query.setTextSize(16);
        query.setImeOptions(EditorInfo.IME_ACTION_SEARCH|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        query.setOnEditorActionListener((v,id,event)->{search();return true;});
        row.addView(query,new LinearLayout.LayoutParams(0,-1,1));
        row.addView(action("Go",this::search),dp(40),-1);
        row.addView(action("Guides",guides::open),dp(60),-1);
        row.addView(action("Recent",this::toggleHistory),dp(66),-1);
        row.addView(action("Close",dismiss),dp(60),-1);
        addView(row,-1,dp(52));
        page=new WebView(c);
        page.getSettings().setTextZoom(c.getSharedPreferences("wiki-display",0).getInt("zoom",80));
        page.getSettings().setAllowFileAccess(false);
        page.getSettings().setAllowContentAccess(false);
        page.getSettings().setJavaScriptEnabled(false);
        page.getSettings().setGeolocationEnabled(false);
        page.setOnTouchListener((v,e)->{
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN)restoreUrl=null;
            return false;
        });
        page.setWebViewClient(new WebViewClient(){
            public void onPageStarted(WebView w,String url,Bitmap icon){
                ready=false;
                if(!url.equals(restoreUrl))restoreUrl=null;
            }
            public void onPageCommitVisible(WebView w,String url){
                if(closed || !url.equals(w.getUrl()))return;
                ready=true;
                if(url.equals(restoreUrl))w.postVisualStateCallback(1,new WebView.VisualStateCallback(){
                    public void onComplete(long id){restorePosition(15);}
                });
            }
            public void onReceivedError(WebView w,WebResourceRequest request,WebResourceError error){
                if(request.isForMainFrame())ready=false;
            }
            public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){
                Uri u=r.getUrl();
                return !"https".equals(u.getScheme()) || !host.equals(u.getHost());
            }
            public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){
                Uri u=r.getUrl();
                if("https".equals(u.getScheme()) && host.equals(u.getHost()))return null;
                return new WebResourceResponse("text/plain","utf-8",null);
            }
        });
        addView(page,new LinearLayout.LayoutParams(-1,0,1));
        addView(history,new LayoutParams(-1,0,1));
        String last=recent.getString("q0","");
        addView(guides,new LayoutParams(-1,0,1));
        boolean resume=c.getSharedPreferences("guide-settings",0).getBoolean("active",false);
        showPanel(0xff76e5be,page,last.isEmpty()&&!resume);
        if(!last.isEmpty()){
            query.setText(last);
            String article=recent.getString("article",null);
            if(wikiUrl(article)){
                restoreUrl=article;
                restoreY=recent.getInt("scrollY",0);
                page.requestFocus();
                page.loadUrl(article);
                query.selectAll();
            }else loadResult(last);
            guides.resumeOnOpen();
            return;
        }
        if(guides.resumeOnOpen())return;
        query.requestFocus();
        query.postDelayed(()->{if(query.isAttachedToWindow())ime().showSoftInput(query,InputMethodManager.SHOW_IMPLICIT);},200);
    }
    InputMethodManager ime(){return getContext().getSystemService(InputMethodManager.class);}
    void search(){
        String s=query.getText().toString().trim();
        if(s.isEmpty())return;
        ime().hideSoftInputFromWindow(getWindowToken(),0);
        if(s.matches("(?i)#ironman +[0-9]{1,4}")){
            guides.checkpoint(Integer.parseInt(s.substring(s.lastIndexOf(' ')+1)));
            query.setText(recent.getString("q0",""));
            return;
        }
        restoreUrl=null;ready=false;
        remember(s);
        loadResult(s);
    }
    private void loadResult(String s){
        history.setVisibility(GONE);page.setVisibility(VISIBLE);
        page.requestFocus();
        page.loadUrl("https://"+host+"/w/Special:Search?search="+Uri.encode(s));
        query.selectAll();
    }
    public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getKeyCode()!=KeyEvent.KEYCODE_BACK)return super.dispatchKeyEvent(e);
        if(e.getAction()==KeyEvent.ACTION_UP){if(guides.getVisibility()==VISIBLE)guides.back();else if(history.getVisibility()==VISIBLE)toggleHistory();else if(page.canGoBack())page.goBack();else dismiss.run();}
        return true;
    }
    void close(){
        guides.cancel();savePosition();closed=true;
        ime().hideSoftInputFromWindow(getWindowToken(),0);
        wm.removeViewImmediate(this);
        page.destroy();
    }
}

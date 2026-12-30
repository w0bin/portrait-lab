package dk.w0bz.portrait;

import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.*;
import android.webkit.*;
import android.widget.*;
import static android.view.WindowManager.LayoutParams.*;

class Wiki extends LinearLayout {
    final WebView page;
    final EditText query;
    final WindowManager wm;
    final Runnable dismiss;
    final String host="oldschool.runescape.wiki";
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    TextView action(String label,Runnable task){
        TextView t=new TextView(getContext());
        t.setText(label);t.setTextColor(0xff76e5be);t.setTextSize(15);
        t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setOnClickListener(v->task.run());return t;
    }
    Wiki(Context c,Runnable dismiss){
        super(c);this.dismiss=dismiss;
        wm=c.getSystemService(WindowManager.class);
        setBackgroundColor(0xff102322);setOrientation(VERTICAL);
        LinearLayout row=new LinearLayout(c);
        query=new EditText(c);
        query.setHint("Search OSRS Wiki");query.setHintTextColor(0xffaccbc2);
        query.setSingleLine(true);query.setTextColor(Color.WHITE);query.setTextSize(16);
        query.setImeOptions(EditorInfo.IME_ACTION_SEARCH|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        query.setOnEditorActionListener((v,id,event)->{search();return true;});
        row.addView(query,new LinearLayout.LayoutParams(0,-1,1));
        row.addView(action("Go",this::search),dp(48),-1);
        row.addView(action("Close",dismiss),dp(60),-1);
        addView(row,-1,dp(52));
        page=new WebView(c);
        page.getSettings().setAllowFileAccess(false);
        page.getSettings().setAllowContentAccess(false);
        page.getSettings().setJavaScriptEnabled(false);
        page.getSettings().setGeolocationEnabled(false);
        page.setWebViewClient(new WebViewClient(){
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
        android.util.DisplayMetrics m=getResources().getDisplayMetrics();
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(MATCH_PARENT,
            Math.round(m.heightPixels*.54f),TYPE_APPLICATION_OVERLAY,FLAG_NOT_TOUCH_MODAL,PixelFormat.OPAQUE);
        p.gravity=Gravity.TOP;
        p.softInputMode=SOFT_INPUT_ADJUST_RESIZE|SOFT_INPUT_STATE_ALWAYS_VISIBLE;
        p.setTitle("OSRS Wiki lookup");
        wm.addView(this,p);
        query.requestFocus();
        query.postDelayed(()->{if(query.isAttachedToWindow())ime().showSoftInput(query,InputMethodManager.SHOW_IMPLICIT);},200);
    }
    InputMethodManager ime(){return getContext().getSystemService(InputMethodManager.class);}
    void search(){
        String s=query.getText().toString().trim();
        if(s.isEmpty())return;
        ime().hideSoftInputFromWindow(getWindowToken(),0);
        page.loadUrl("https://"+host+"/w/Special:Search?search="+Uri.encode(s));
        query.selectAll();
    }
    public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getKeyCode()!=KeyEvent.KEYCODE_BACK)return super.dispatchKeyEvent(e);
        if(e.getAction()==KeyEvent.ACTION_UP){if(page.canGoBack())page.goBack();else dismiss.run();}
        return true;
    }
    void close(){
        ime().hideSoftInputFromWindow(getWindowToken(),0);
        wm.removeViewImmediate(this);
        page.destroy();
    }
}

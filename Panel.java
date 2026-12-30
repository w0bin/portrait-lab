package dk.w0bz.portrait;

import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import static android.view.WindowManager.LayoutParams.*;

abstract class Panel extends LinearLayout {
    final WindowManager wm;
    private final SharedPreferences prefs;
    private final float initialHeight;
    private final WindowManager.LayoutParams params;
    private int widthLimit,heightLimit;
    private float startX,startY;
    private int startWidth,startHeight;
    private String mode;

    Panel(Context context,String name,float height){
        super(context);
        wm=context.getSystemService(WindowManager.class);
        prefs=context.getSharedPreferences("window-"+name,0);
        initialHeight=height;
        params=new WindowManager.LayoutParams(MATCH_PARENT,MATCH_PARENT,
            TYPE_APPLICATION_OVERLAY,FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.LEFT;
        params.softInputMode=SOFT_INPUT_ADJUST_RESIZE|SOFT_INPUT_STATE_ALWAYS_VISIBLE;
        params.setTitle("OSRS "+name);
    }
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void measureLimits(){
        android.util.DisplayMetrics m=new android.util.DisplayMetrics();
        wm.getDefaultDisplay().getMetrics(m);
        widthLimit=m.widthPixels;
        heightLimit=m.heightPixels;
        mode=widthLimit>heightLimit?"wide":"tall";
        size(Math.round(widthLimit*prefs.getFloat(mode+"W",1f)),
             Math.round(heightLimit*prefs.getFloat(mode+"H",initialHeight)));
    }
    private void size(int w,int h){
        params.width=Math.min(widthLimit,Math.max(dp(248),w));
        params.height=Math.min(heightLimit,Math.max(dp(184),h));
    }
    @Override protected void onConfigurationChanged(Configuration configuration){
        super.onConfigurationChanged(configuration);
        measureLimits();
        if(isAttachedToWindow())wm.updateViewLayout(this,params);
    }
    private boolean resize(View v,MotionEvent event){
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                startX=event.getRawX();startY=event.getRawY();
                startWidth=getWidth();startHeight=getHeight();
                break;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                size(startWidth+Math.round(event.getRawX()-startX),
                     startHeight+Math.round(event.getRawY()-startY));
                wm.updateViewLayout(this,params);
                if(event.getActionMasked()==MotionEvent.ACTION_UP)
                    prefs.edit().putFloat(mode+"W",(float)params.width/widthLimit)
                        .putFloat(mode+"H",(float)params.height/heightLimit).apply();
                break;
        }
        return true;
    }
    void showPanel(int accent){
        Context c=getContext();
        LinearLayout bar=new LinearLayout(c);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        TextView label=new TextView(c);
        label.setTextColor(accent);label.setTextSize(12);label.setGravity(Gravity.CENTER);
        bar.addView(label,dp(52),-1);
        SeekBar opacity=new SeekBar(c);
        opacity.setContentDescription("Window opacity");
        opacity.setMax(100);opacity.setMin(30);
        int value=prefs.getInt("opacity",100);
        opacity.setProgress(value);
        label.setText(value+"%");
        params.alpha=value/100f;
        android.content.res.ColorStateList tint=android.content.res.ColorStateList.valueOf(accent);
        opacity.setThumbTintList(tint);opacity.setProgressTintList(tint);
        opacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
            public void onProgressChanged(SeekBar s,int percent,boolean user){
                if(!user)return;
                label.setText(percent+"%");
                params.alpha=percent/100f;
                wm.updateViewLayout(Panel.this,params);
                prefs.edit().putInt("opacity",percent).apply();
            }
        });
        bar.addView(opacity,new LayoutParams(0,-1,1));
        View grip=new View(c){
            final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
            protected void onDraw(Canvas canvas){
                pen.setColor(accent);pen.setStrokeWidth(dp(2));pen.setStrokeCap(Paint.Cap.ROUND);
                for(int n=8;n<=24;n+=8)
                    canvas.drawLine(dp(36-n),dp(36),dp(36),dp(36-n),pen);
            }
        };
        grip.setContentDescription("Drag to resize window");
        grip.setOnTouchListener(this::resize);
        bar.addView(grip,dp(48),dp(48));
        addView(bar,-1,dp(48));
        measureLimits();
        wm.addView(this,params);
    }
}

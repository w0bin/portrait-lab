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
    private int startWidth,startHeight,startTop;
    private View top;
    private SeekBar slider;
    private float lastTapX,lastTapY;
    private long lastTap;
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
        params.y=Math.round(heightLimit*prefs.getFloat(mode+"Y",0));
        size(Math.round(widthLimit*prefs.getFloat(mode+"W",1f)),
             Math.round(heightLimit*prefs.getFloat(mode+"H",initialHeight)));
    }
    private void size(int w,int h){
        params.width=Math.min(widthLimit,Math.max(dp(294),w));
        int bottom=heightLimit-dp(82);
        if(bottom<dp(300))bottom=heightLimit;
        params.height=Math.min(bottom,Math.max(dp(300),h));
        params.y=Math.max(0,Math.min(params.y,bottom-params.height));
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
                startTop=params.y;startWidth=getWidth();startHeight=getHeight();
                break;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                int dy=Math.round(event.getRawY()-startY);
                if(v==top){
                    int bottom=startTop+startHeight;
                    params.y=Math.max(0,Math.min(bottom-dp(300),startTop+dy));
                    size(startWidth,bottom-params.y);
                    if(event.getActionMasked()==MotionEvent.ACTION_UP &&
                       Math.hypot(event.getRawX()-startX,dy)<dp(8)){
                        long now=event.getEventTime();
                        if(now-lastTap<ViewConfiguration.getDoubleTapTimeout() &&
                           Math.hypot(startX-lastTapX,startY-lastTapY)<dp(48)){
                            params.y=0;
                            size(widthLimit,Math.round(heightLimit*initialHeight));
                            slider.setProgress(100);
                            lastTap=0;
                        }else{
                            lastTap=now;lastTapX=startX;lastTapY=startY;
                        }
                    }
                }else{
                    size(startWidth+Math.round(event.getRawX()-startX),startHeight+dy);
                    params.height=Math.min(params.height,heightLimit-startTop-
                        (heightLimit-dp(82)>=dp(300)?dp(82):0));
                    params.y=startTop;
                }
                wm.updateViewLayout(this,params);
                if(event.getActionMasked()==MotionEvent.ACTION_UP)
                    prefs.edit().putFloat(mode+"Y",(float)params.y/heightLimit).putFloat(mode+"W",(float)params.width/widthLimit)
                        .putFloat(mode+"H",(float)params.height/heightLimit).apply();
                break;
        }
        return true;
    }
    void onOpacity(float alpha){}
    void addReadingControls(LinearLayout bar){}
    void showPanel(int accent,View body){showPanel(accent,body,true);}
    void showPanel(int accent,View body,boolean keyboard){
        if(!keyboard)params.softInputMode=SOFT_INPUT_ADJUST_RESIZE|SOFT_INPUT_STATE_ALWAYS_HIDDEN;
        Context c=getContext();
        int background=((android.graphics.drawable.ColorDrawable)getBackground()).getColor();
        setBackgroundColor(Color.TRANSPARENT);
        getChildAt(0).setBackgroundColor(background);
        top=new View(c){
            protected void onDraw(Canvas canvas){
                Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setColor(accent);
                float mid=getWidth()/2f;
                canvas.drawRoundRect(mid-dp(26),dp(11),mid+dp(26),dp(15),dp(2),dp(2),paint);
            }
        };
        top.setBackgroundColor(background);
        top.setContentDescription("Drag top edge to resize. Double tap to reset.");
        top.setOnTouchListener(this::resize);
        addView(top,0,new LayoutParams(-1,dp(28)));
        LinearLayout bar=new LinearLayout(c);
        bar.setBackgroundColor(background);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        TextView label=new TextView(c);
        label.setTextColor(accent);label.setTextSize(12);label.setGravity(Gravity.CENTER);
        bar.addView(label,dp(52),-1);
        SeekBar opacity=slider=new SeekBar(c);
        opacity.setContentDescription("Window opacity");
        opacity.setMax(100);opacity.setMin(30);
        int value=prefs.getInt("opacity",100);
        opacity.setProgress(value);
        label.setText(value+"%");
        body.setAlpha(value/100f);
        android.content.res.ColorStateList tint=android.content.res.ColorStateList.valueOf(accent);
        opacity.setThumbTintList(tint);opacity.setProgressTintList(tint);
        opacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
            public void onProgressChanged(SeekBar s,int percent,boolean user){

                label.setText(percent+"%");
                body.setAlpha(percent/100f);
                onOpacity(percent/100f);
                prefs.edit().putInt("opacity",percent).apply();
            }
        });
        bar.addView(opacity,new LayoutParams(0,-1,1));
        addReadingControls(bar);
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

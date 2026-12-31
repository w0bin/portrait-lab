package dk.w0bz.portrait;

import android.content.*;
import android.view.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import static android.view.WindowManager.LayoutParams.*;

class Pocket extends android.widget.Button {
    private float x,y;
    private boolean cancelled;

    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}

    Pocket(Context context,int index,int slot,int count,Runnable action){
        super(context);
        boolean wiki=index==1, notes=index==2;
        boolean rotate=index==3,lens=index==5;
        String key=lens?"Magnify inventory":rotate?"Rotation":notes?"Notes":wiki?"Wiki":"Pocket";
        WindowManager wm=context.getSystemService(WindowManager.class);
        android.util.DisplayMetrics m=new android.util.DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(m);
        int width=Math.min(m.widthPixels,m.heightPixels),height=Math.max(m.widthPixels,m.heightPixels);
        int icons=Integer.bitCount(Lock.mask(context)&24);
        int gap=dp(8), h=dp(48), labels=count-icons;
        int regular=Math.min(dp(112),(width-dp(12)-gap*(count-1)-icons*h)/Math.max(1,labels));
        int row=labels*regular+icons*h+gap*(count-1);
        int w=(rotate||lens)?h:regular;
        int margin=dp(24);
        if(android.os.Build.VERSION.SDK_INT>=30) margin=Math.max(margin,wm.getMaximumWindowMetrics().getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()).bottom+dp(4));
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,h,TYPE_APPLICATION_OVERLAY,FLAG_NOT_FOCUSABLE|FLAG_ALT_FOCUSABLE_IM|FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        if(android.os.Build.VERSION.SDK_INT>=30){
            p.setFitInsetsTypes(0);
            p.layoutInDisplayCutoutMode=LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
        p.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;
        p.setTitle(key+" button");
        p.x=Math.min(slot,labels)*regular+Math.max(0,slot-labels)*h+slot*gap+(w-row)/2;
        p.y=Math.max(margin,Math.round(height*.055f)-h/2);
        setStateListAnimator(null);
        setPadding(0,0,0,0);
        setAllCaps(false);
        setText(key);
        setSingleLine();
        setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,14);
        setLetterSpacing(.01f);
        setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        setTextColor(notes?0xffe6dcff:wiki?0xffffdfa1:0xffa4f6da);
        setGravity(Gravity.CENTER);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            notes?new int[]{0xff342951,0xff211931}:wiki?new int[]{0xff392c1c,0xff211a12}:new int[]{0xff183c35,0xff0c2420});
        bg.setStroke(dp(1),notes?0xff8166b5:wiki?0xff956b33:0xff367d6b);
        bg.setCornerRadius(dp(16));
        setBackground(bg);
        if(lens){
            setText("");setContentDescription(key);setTooltipText(key);
            bg.setColor(0xff352337);bg.setStroke(dp(1),0xffbd76a2);
            setPadding(dp(12),0,0,0);
            setCompoundDrawablesWithIntrinsicBounds(new Glyph(5,dp(24)),null,null,null);
        } else if(rotate){
            setText("");
            setPadding(dp(12),0,0,0);
        } else if(w<dp(90)){
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,12);
            setCompoundDrawablesWithIntrinsicBounds(null,new Glyph(index,dp(19)),null,null);
            setCompoundDrawablePadding(dp(2));
            setPadding(0,dp(5),0,dp(5));
        } else {
        setCompoundDrawablesWithIntrinsicBounds(new Glyph(index,dp(19)),null,null,null);
        setCompoundDrawablePadding(dp(5));
        int pad=Math.max(0,(w-dp(24)-Math.round(getPaint().measureText(key))-dp(3))/2);
        setPadding(pad,0,pad,0);
        }
        setOnClickListener(v->action.run());
        wm.addView(this,p);
    }

    private Boolean locked;
    void showRotation(boolean portrait){
        if(locked!=null && locked==portrait)return;
        locked=portrait;
        String action=portrait?"Unlock rotation":"Lock portrait";
        setContentDescription(action);
        setTooltipText(action);
        GradientDrawable bg=(GradientDrawable)getBackground();
        bg.setColor(portrait?0xff152a42:0xff25303a);
        bg.setStroke(dp(1),portrait?0xff569deb:0xff85949e);
        setCompoundDrawablesWithIntrinsicBounds(new Glyph(portrait?3:4,dp(24)),null,null,null);
    }

    private static class Glyph extends android.graphics.drawable.Drawable {
        final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
        final int kind;
        final int size;
        Glyph(int kind,int size){
            this.kind=kind;this.size=size;
            ink.setColor(kind>=3?0xffacdaff:kind==2?0xffc7a6ff:kind==1?0xffffc363:0xff64e6bb);
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeWidth(1.9f);
            ink.setStrokeJoin(Paint.Join.ROUND);
            ink.setStrokeCap(Paint.Cap.ROUND);
        }
        public void draw(Canvas c){
            c.save();c.translate(getBounds().left,getBounds().top);c.scale(size/24f,size/24f);
            if(kind==5){
                ink.setColor(0xffffb3db);
                c.drawCircle(10,10,7,ink);
                c.drawLine(15,15,21,21,ink);
                c.drawLine(7,10,13,10,ink);
                c.drawLine(10,7,10,13,ink);
            }else if(kind>=3){
                c.drawArc(2,2,22,22,205,125,false,ink);
                c.drawLine(20.66f,7,20,2,ink); c.drawLine(20.66f,7,16,7,ink);
                c.drawArc(2,2,22,22,25,125,false,ink);
                c.drawLine(3.34f,17,4,22,ink); c.drawLine(3.34f,17,8,17,ink);
                if(kind==4)c.rotate(90,12,12);
                c.drawRoundRect(9,7,15,17,1,1,ink);
            }else if(kind==2){
                c.drawRoundRect(4,3,20,21,3,3,ink);
                c.drawLine(8,8,16,8,ink);c.drawLine(8,12,16,12,ink);c.drawLine(8,16,12,16,ink);
            }else if(kind==1){
                Path path=new Path();
                path.moveTo(12,6);path.quadTo(8,3,2,4);path.lineTo(2,19);
                path.quadTo(8,18,12,21);path.quadTo(16,18,22,19);
                path.lineTo(22,4);path.quadTo(16,3,12,6);path.lineTo(12,21);
                c.drawPath(path,ink);
            }else{
                c.drawRoundRect(4,10,20,21,3,3,ink);
                c.drawArc(7,3,17,15,180,180,false,ink);
                c.drawLine(12,14,12,17,ink);
            }
            c.restore();
        }
        public int getIntrinsicWidth(){return size;}
        public int getIntrinsicHeight(){return size;}
        public void setAlpha(int a){ink.setAlpha(a);}
        public void setColorFilter(ColorFilter f){ink.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }

    @Override public boolean onTouchEvent(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                x=e.getRawX(); y=e.getRawY(); cancelled=false; setAlpha(.72f); break;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_CANCEL:
                cancelled=true; setAlpha(1); break;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                if(Math.hypot(e.getRawX()-x,e.getRawY()-y)>ViewConfiguration.get(getContext()).getScaledTouchSlop())
                    cancelled=true;
                if(cancelled || e.getActionMasked()==MotionEvent.ACTION_UP) setAlpha(1);
                if(!cancelled && e.getActionMasked()==MotionEvent.ACTION_UP) performClick();
                break;
        }
        return true;
    }
}

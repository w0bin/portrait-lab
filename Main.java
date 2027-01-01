package dk.w0bz.portrait;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
public class Main extends Activity {
 int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
 LinearLayout box;
 TextView text(String s,int size,int color,int gap){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setLineSpacing(0,1.12f);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(gap);box.addView(v,lp);return v;
 }
 void action(String label,int color,Runnable r){
  TextView v=text(label,17,0xff102322,18);v.setGravity(Gravity.CENTER);v.setTypeface(Typeface.DEFAULT_BOLD);
  v.setPadding(dp(8),dp(17),dp(8),dp(17));GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(18));bg.setColor(color);v.setBackground(bg);
  v.setOnClickListener(x->r.run());
 }
 boolean permissionsOpen;
 void openSetting(String action){
  try{startActivity(new Intent(action,Uri.parse("package:"+getPackageName())));}
  catch(ActivityNotFoundException e){
   try{startActivity(new Intent(action));}
   catch(ActivityNotFoundException missing){startActivity(new Intent(Settings.ACTION_SETTINGS));}
  }
 }
 @Override public void onBackPressed(){
  if(permissionsOpen){permissionsOpen=false;render();}else super.onBackPressed();
 }
 private final Runnable stopped=()->{if(!isFinishing()&&!isDestroyed())render();};
 protected void onResume(){super.onResume();Lock.sessionStopped=stopped;render();}
 protected void onPause(){if(Lock.sessionStopped==stopped)Lock.sessionStopped=null;super.onPause();}
 void render(){
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff102322);
  box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setGravity(Gravity.CENTER_VERTICAL);box.setPadding(dp(26),dp(54),dp(26),dp(50));scroll.addView(box);setContentView(scroll);
  boolean on=Lock.active, allowed=Settings.canDrawOverlays(this);
  text("PORTRAIT LAB    /    OSRS",12,0xff76e5be,0).setLetterSpacing(.14f);
  SharedPreferences prefs=getSharedPreferences("controls",0);
  boolean usage=Lock.hasUsage(this);
  boolean needsUsage=Lock.mask(this)!=0 || prefs.getBoolean("portrait",true);
  if(permissionsOpen){
   text("Permissions",30,Color.WHITE,12).setTypeface(Typeface.DEFAULT_BOLD);
   text("Display over other apps",18,Color.WHITE,22);
   text("Keeps OSRS upright and shows your buttons. If Android opens a list, select Portrait Lab.",14,0xffc2d6d1,6);
   action(allowed?"Allowed · Manage display":"Allow display over apps",allowed?0xff76e5be:0xffffcb92,
     ()->openSetting(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
   text("Usage access",18,Color.WHITE,24);
   text("Detects when OSRS is in front. Portrait Lab does not save app history.",14,0xffc2d6d1,6);
   action(usage?"Allowed · Manage usage":"Allow usage access",usage?0xff76e5be:0xffffcb92,
     ()->openSetting(Settings.ACTION_USAGE_ACCESS_SETTINGS));
   action("Android app info",0xffc2d6d1,()->openSetting(Settings.ACTION_APPLICATION_DETAILS_SETTINGS));
   action("Done",0xffa5d4ff,()->{permissionsOpen=false;render();});
   return;
  }
  text(on?"Session active":"Portrait Lab",30,Color.WHITE,12).setTypeface(Typeface.DEFAULT_BOLD);
  if(on)action("Stop session",0xffffcb92,()->{stopService(new Intent(this,Lock.class));box.postDelayed(this::render,250);});
  else if(allowed && (!needsUsage || usage))action(prefs.getBoolean("launch",true)?"Start & open OSRS":"Start session",0xff76e5be,this::launch);
  int count=(allowed?1:0)+(usage?1:0);
  action("Permissions  ·  "+count+" of 2 allowed",count==2?0xffc2d6d1:0xffffcb92,()->{permissionsOpen=true;render();});
  text("SESSION",12,0xff76e5be,24).setLetterSpacing(.12f);
  option("Force portrait only in OSRS","portrait",true);
  option("Open OSRS on start","launch",true);
  option("Stop when screen turns off","autoStop",true);
  option("Stop after 30 seconds away","stopAway",false);
  text(prefs.getBoolean("stopAway",false)
    ?"After 30 seconds outside OSRS, start a new session from Portrait Lab."
    :"Switch apps freely. Controls return within about 2 seconds when you reopen OSRS during a session.",14,0xffc2d6d1,4);
  text("OSRS BUTTONS",12,0xff76e5be,18).setLetterSpacing(.12f);
  boolean old=prefs.getBoolean("button",true);
  option("Pocket","pocket",old);
  option("Wiki","wiki",old);
  option("Notes","notes",old);
  option("Rotation shortcut","rotation",old);
  option("Hide buttons while typing","keyboard",true);
  if(prefs.getBoolean("pocket",old))text("Pocket keeps your phone awake and unlocked. Double-tap the black screen to return.",14,0xffffcb92,18);
  text("Return here to stop the session. Turning off Notes keeps your saved text.",13,0xffb5cfc9,12);
  text("INVENTORY ZOOM",12,0xff76e5be,24).setLetterSpacing(.12f);
  text("In Android settings, select Magnification. Turn on its shortcut and choose partial screen if available. Use the shortcut in OSRS, then drag the lens over your inventory.",14,0xffc2d6d1,8);
  text("Android controls zoom. Portrait Lab needs no Accessibility access.",13,0xffb5cfc9,8);
  action("Open Android accessibility settings",0xffa5d4ff,()->{
   try{startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}
   catch(ActivityNotFoundException missing){startActivity(new Intent(Settings.ACTION_SETTINGS));}
  });
 }
 void option(String label,String key,boolean fallback){
  SharedPreferences prefs=getSharedPreferences("controls",0);
  Switch toggle=new Switch(this);
  toggle.setText(label);toggle.setTextSize(16);toggle.setTextColor(Color.WHITE);
  toggle.setMinHeight(dp(48));toggle.setSwitchPadding(dp(8));
  toggle.setChecked(prefs.getBoolean(key,fallback));
  toggle.setThumbTintList(android.content.res.ColorStateList.valueOf(toggle.isChecked()?0xff76e5be:0xff9aa9a5));
  toggle.setTrackTintList(android.content.res.ColorStateList.valueOf(toggle.isChecked()?0xff387b67:0xff475653));
  toggle.setOnCheckedChangeListener((v,checked)->{
   prefs.edit().putBoolean(key,checked).apply();
   if(Lock.active)startService(new Intent(this,Lock.class).setAction("refresh"));
   ScrollView sc=(ScrollView)box.getParent();
   int offset=sc.getScrollY();
   box.post(()->{render();box.post(()->((ScrollView)box.getParent()).scrollTo(0,offset));});
  });
  box.addView(toggle,new LinearLayout.LayoutParams(-1,-2));
 }
 void launch(){
  if(!Settings.canDrawOverlays(this))return;
  startForegroundService(new Intent(this,Lock.class));
  box.postDelayed(()->{
   if(isDestroyed()||isFinishing())return;
   render();
   if(!getSharedPreferences("controls",0).getBoolean("launch",true))return;
   Intent game=getPackageManager().getLaunchIntentForPackage("com.jagex.oldscape.android");
   if(Lock.active && game!=null)startActivity(game);
   else Toast.makeText(this,Lock.active?"Session active. Open your game manually.":"Could not lock. Check overlay permission.",Toast.LENGTH_LONG).show();
  },350);
 }
}

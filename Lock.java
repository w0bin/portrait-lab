package dk.w0bz.portrait;

import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import static android.view.WindowManager.LayoutParams.*;

public class Lock extends Service {
    static boolean active;
    static Runnable sessionStopped;
    private static final long GRACE_MS=30000;
    private long awaySince=-1;
    private boolean stopOnLock(){return getSharedPreferences("controls",0).getBoolean("autoStop",true);}
    private WindowManager windows;
    private View pin, shield;
    private Pocket button, wikiButton, notesButton, rotationButton;
    private Boolean sessionPortrait;
    private Notes notes;
    private void closeNotes(){ if(notes!=null){notes.close();notes=null;} }
    private void toggleNotes(){closeWiki(); if(notes!=null)closeNotes();else notes=new Notes(this,this::closeNotes); }
    private Wiki wiki;
    private void closeWiki(){ if(wiki!=null){wiki.close();wiki=null;} }
    private void toggleWiki(){ closeNotes(); if(wiki!=null)closeWiki();else wiki=new Wiki(this,this::closeWiki); }
    static boolean hasUsage(Context c) {
        return c.getSystemService(AppOpsManager.class).checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())
            == AppOpsManager.MODE_ALLOWED;
    }
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean gameVisible;
    private long since = System.currentTimeMillis() - 3000;
    private final Runnable monitor = new Runnable() {
        public void run() {
            if (!active) return;
            // SCREEN_ON and USER_PRESENT restart monitoring without a sleeping poll loop.
            if(!getSystemService(PowerManager.class).isInteractive() ||
                    getSystemService(KeyguardManager.class).isKeyguardLocked()){
                gameVisible=false;
                refreshButton();
                if(stopOnLock())stopSelf();
                return;
            }
            boolean before=gameVisible;
            boolean watching=(mask(Lock.this)!=0 ||
                getSharedPreferences("controls",0).getBoolean("portrait",true)) && hasUsage(Lock.this);
            if(watching){
                long now = System.currentTimeMillis();
                try {
                    UsageEvents events = getSystemService(UsageStatsManager.class)
                        .queryEvents(Math.max(now-10000, Math.min(now-1500, since)), now);
                    UsageEvents.Event e = new UsageEvents.Event();
                    if (events == null) gameVisible = false;
                    while (events != null && events.hasNextEvent()) {
                        events.getNextEvent(e);
                        boolean game = "com.jagex.oldscape.android".equals(e.getPackageName());
                        if (e.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) gameVisible = game;
                        else if (game && e.getEventType() == UsageEvents.Event.MOVE_TO_BACKGROUND) gameVisible = false;
                    }
                    since = now;
                } catch (SecurityException denied) { gameVisible = false; }
            } else gameVisible = false;
            if(before!=gameVisible)refreshButton();
            long time=SystemClock.elapsedRealtime();
            if(gameVisible){
                awaySince=-1;
                handler.postDelayed(this,750);
                return;
            }
            if(awaySince<0)awaySince=time;
            long away=time-awaySince;
            boolean stopAway=getSharedPreferences("controls",0).getBoolean("stopAway",false);
            if(stopAway && away>=GRACE_MS){
                stopSelf();
                return;
            }
            // Catch startup and quick app switches promptly, then back off.
            long delay=away<3000?500:2000;
            if(stopAway)delay=Math.min(delay,GRACE_MS-away);
            handler.postDelayed(this,delay);
        }
    };
    private boolean typing;
    private void keyboardChanged(boolean visible) {
        if (typing == visible) return;
        typing = visible;
        handler.post(() -> { if (active) refreshButton(); });
    }

    static int mask(Context c){
        SharedPreferences prefs=c.getSharedPreferences("controls",0);
        boolean old=prefs.getBoolean("button",true);
        return (prefs.getBoolean("pocket",old)?1:0) | (prefs.getBoolean("wiki",old)?2:0) | (prefs.getBoolean("notes",old)?4:0) | (prefs.getBoolean("rotation",old)?8:0);
    }
    private boolean portrait(){
        return sessionPortrait != null ? sessionPortrait : getSharedPreferences("controls",0).getBoolean("portrait",true);
    }
    private void toggleRotation(){
        sessionPortrait = !portrait();
        refreshButton();
    }
    private int orientation(){
        return gameVisible && portrait()
            ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
    }
    private int displayed;
    private void refreshButton(){
        if (!gameVisible && shield != null) {
            windows.removeViewImmediate(shield);
            shield = null;
        }
        WindowManager.LayoutParams layout=(WindowManager.LayoutParams)pin.getLayoutParams();
        int requested=orientation();
        if (layout.screenOrientation != requested) {
            layout.screenOrientation=requested;
            windows.updateViewLayout(pin,layout);
        }
        int enabled=gameVisible && shield==null && hasUsage(this)?mask(this):0;
        if((enabled&2)==0)closeWiki();
        if((enabled&4)==0)closeNotes();
        if(typing && getSharedPreferences("controls",0).getBoolean("keyboard",true))enabled=0;
        if(displayed==enabled){
            if(rotationButton!=null) rotationButton.showRotation(portrait());
            return;
        }
        if(rotationButton!=null) windows.removeViewImmediate(rotationButton);
        rotationButton=null;
        if(button!=null) windows.removeViewImmediate(button);
        if(wikiButton!=null) windows.removeViewImmediate(wikiButton);
        if(notesButton!=null) windows.removeViewImmediate(notesButton);
        button=wikiButton=notesButton=null;
        displayed=enabled;
        int n=Integer.bitCount(enabled),slot=0;
        if((enabled&1)!=0)button=new Pocket(this,0,slot++,n,this::cover);
        if((enabled&2)!=0)wikiButton=new Pocket(this,1,slot++,n,this::toggleWiki);
        if((enabled&4)!=0)notesButton=new Pocket(this,2,slot++,n,this::toggleNotes);
        if((enabled&8)!=0){
            rotationButton=new Pocket(this,3,slot,n,this::toggleRotation);
            rotationButton.showRotation(portrait());
        }
    }
    private final BroadcastReceiver screenOff = new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
            if(!active)return;
            handler.removeCallbacks(monitor);
            if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())){
                gameVisible=false;
                refreshButton();
                if(stopOnLock())stopSelf();
            }else{
                monitor.run();
            }
        }
    };

    public IBinder onBind(Intent i) { return null; }

    public void onCreate() {
        super.onCreate();
        windows = getSystemService(WindowManager.class);
        getSystemService(NotificationManager.class).createNotificationChannel(
            new NotificationChannel("lock", "Rotation lock", NotificationManager.IMPORTANCE_LOW));
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_USER_PRESENT);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(screenOff, filter, RECEIVER_NOT_EXPORTED);
        else registerReceiver(screenOff, filter);
    }

    private void updateNotice(){
        startForeground(23,new Notification.Builder(this,"lock")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Portrait Lab is active")
            .setContentText("Open Portrait Lab to stop the session")
            .setOnlyAlertOnce(true).setOngoing(true).build());
    }

    public int onStartCommand(Intent i,int flags,int id) {
        String action = i == null ? "stop" : i.getAction();
        if ("stop".equals(action) || (!active && action != null)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        try {
            if (!active) {
                updateNotice();
                WindowManager.LayoutParams p = new WindowManager.LayoutParams(1,1,TYPE_APPLICATION_OVERLAY,
                    FLAG_NOT_FOCUSABLE | FLAG_ALT_FOCUSABLE_IM | FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT);
                p.screenOrientation = orientation();
                p.gravity = Gravity.TOP | Gravity.START;
                pin = new View(this);
                pin.setOnApplyWindowInsetsListener((v,insets) -> {
                    if (Build.VERSION.SDK_INT >= 30) keyboardChanged(insets.isVisible(WindowInsets.Type.ime()));
                    else keyboardChanged(insets.getSystemWindowInsetBottom() > 100 * getResources().getDisplayMetrics().density);
                    return insets;
                });
                windows.addView(pin,p);
                active = true;
                monitor.run();
            } else if ("refresh".equals(action)) {
                sessionPortrait=null;
                awaySince=-1;
                refreshButton();
                handler.removeCallbacks(monitor);
                monitor.run();
            }
        } catch (RuntimeException e) { stopSelf(); }
        return START_NOT_STICKY;
    }

    private void cover() {
        if (getSystemService(KeyguardManager.class).isKeyguardLocked() ||
            !getSystemService(PowerManager.class).isInteractive()) return;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(MATCH_PARENT,MATCH_PARENT,
            TYPE_APPLICATION_OVERLAY, FLAG_NOT_FOCUSABLE | FLAG_KEEP_SCREEN_ON | FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.OPAQUE);
        if (Build.VERSION.SDK_INT >= 30) {
            p.setFitInsetsTypes(0);
            p.layoutInDisplayCutoutMode = LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
        p.screenOrientation = orientation();
        p.setTitle("Pocket shield");
        View surface = new View(this);
        surface.setBackgroundColor(0xff000000);
        surface.setContentDescription("Double tap to leave Pocket mode");
        GestureDetector gestures = new GestureDetector(this,new GestureDetector.SimpleOnGestureListener() {
            public boolean onDown(MotionEvent e) { return true; }
            public boolean onDoubleTapEvent(MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_UP)
                    surface.post(() -> { if (shield == surface) hideShield(); });
                return true;
            }
        });
        surface.setOnTouchListener((v,e) -> { gestures.onTouchEvent(e); return true; });
        windows.addView(surface,p);
        shield = surface;
        refreshButton();
        updateNotice();
    }

    private void hideShield() {
        if (shield == null) return;
        windows.removeViewImmediate(shield);
        shield = null;
        handler.removeCallbacks(monitor);
        monitor.run();
        updateNotice();
    }

    public void onDestroy() {
        handler.removeCallbacks(monitor);
        unregisterReceiver(screenOff);
        closeWiki(); closeNotes();
        if (rotationButton != null) windows.removeViewImmediate(rotationButton);
        if (button != null) windows.removeViewImmediate(button);
        if (wikiButton != null) windows.removeViewImmediate(wikiButton);
        if (notesButton != null) windows.removeViewImmediate(notesButton);
        if (shield != null) windows.removeViewImmediate(shield);
        if (active) windows.removeViewImmediate(pin);
        active = false;
        if(sessionStopped!=null)sessionStopped.run();
        super.onDestroy();
    }
}

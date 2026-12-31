package dk.w0bz.portrait;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.MagnificationConfig;
import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

// No event subscription, window content, screenshots, gesture injection or input forwarding.
public final class Lens extends AccessibilityService {
    private static Lens connected;
    private boolean started;
    static boolean supported(Context c){
        return Build.VERSION.SDK_INT>=33 && c.getPackageManager().hasSystemFeature("android.software.window_magnification");
    }
    static boolean available(){return connected!=null;}
    static void disable(){
        stopLens();
        if(connected!=null)connected.disableSelf();
    }
    @Override protected void onServiceConnected(){connected=this;}
    @Override public void onAccessibilityEvent(AccessibilityEvent ignored){}
    @Override public void onInterrupt(){stopLens();}
    @Override public void onDestroy(){
        if(connected==this){stopLens();connected=null;}
        super.onDestroy();
    }
    static void stopLens(){
        if(connected!=null && connected.started)connected.stopOwned();
    }
    private void stopOwned(){
        started=false;
        MagnificationController controller=getMagnificationController();
        MagnificationConfig config=controller.getMagnificationConfig();
        if(config!=null && config.getMode()==MagnificationConfig.MAGNIFICATION_MODE_WINDOW)
            controller.resetCurrentMagnification(false);
    }
    static void toggle(Context c){
        if(!available()){
            Toast.makeText(c,"Enable Portrait Lab magnifier in Accessibility settings",Toast.LENGTH_LONG).show();
            return;
        }
        connected.toggleWindow();
    }
    private void toggleWindow(){
        MagnificationController controller=getMagnificationController();
        MagnificationConfig current=controller.getMagnificationConfig();
        if(current!=null && current.getScale()>1f){
            if(started && current.getMode()==MagnificationConfig.MAGNIFICATION_MODE_WINDOW)stopOwned();
            else Toast.makeText(this,"Turn off existing magnification first",Toast.LENGTH_SHORT).show();
            return;
        }
        Rect bounds=getSystemService(WindowManager.class).getMaximumWindowMetrics().getBounds();
        boolean upright=bounds.height()>bounds.width();
        MagnificationConfig.Builder lens=new MagnificationConfig.Builder()
            .setMode(MagnificationConfig.MAGNIFICATION_MODE_WINDOW)
            .setScale(2f).setCenterX(bounds.width()*.78f)
            .setCenterY(bounds.height()*(upright?.52f:.64f));
        if(Build.VERSION.SDK_INT>=34)lens.setActivated(true);
        started=controller.setMagnificationConfig(lens.build(),false);
        if(!started)Toast.makeText(this,"Window magnification unavailable. Check Android magnification settings.",Toast.LENGTH_LONG).show();
    }
}

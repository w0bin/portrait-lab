package dk.w0bz.portrait;

import android.content.*;
import android.graphics.*;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;

class Notes extends Panel {
    final EditText editor;
    final Runnable dismiss;
    Notes(Context context,Runnable dismiss){
        super(context,"Notes",.46f);
        this.dismiss=dismiss;
        SharedPreferences store=context.getSharedPreferences("private-notes",0);
        setOrientation(VERTICAL);
        setBackgroundColor(0xff191625);
        setPadding(dp(16),dp(4),dp(16),dp(12));
        LinearLayout row=new LinearLayout(context);
        TextView heading=new TextView(context);
        heading.setText("Notes");
        heading.setTextSize(20);heading.setTextColor(Color.WHITE);
        heading.setTypeface(Typeface.DEFAULT_BOLD);heading.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(heading,new LinearLayout.LayoutParams(0,-1,1));
        TextView done=new TextView(context);
        done.setText("Done");done.setTextSize(16);done.setTextColor(0xffd0b4ff);
        done.setGravity(Gravity.CENTER);done.setTypeface(Typeface.DEFAULT_BOLD);
        done.setOnClickListener(v->dismiss.run());
        row.addView(done,dp(60),-1);
        addView(row,-1,dp(48));
        editor=new EditText(context);
        editor.setGravity(Gravity.TOP|Gravity.START);
        editor.setBackgroundColor(0xff282337);
        editor.setPadding(dp(12),dp(10),dp(12),dp(10));
        editor.setTextSize(16);editor.setTextColor(0xfffaf7ff);
        editor.setHint("What do you want to do next?");
        editor.setHintTextColor(0xffb5acc7);
        editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        editor.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI|EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        editor.setText(store.getString("plan",""));
        editor.setSelection(editor.length());
        editor.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(Editable s){store.edit().putString("plan",s.toString()).apply();}
        });
        addView(editor,new LinearLayout.LayoutParams(-1,0,1));
        showPanel(0xffd0b4ff);
        editor.requestFocus();
        editor.postDelayed(()->{if(editor.isAttachedToWindow())ime().showSoftInput(editor,InputMethodManager.SHOW_IMPLICIT);},200);
    }
    InputMethodManager ime(){return getContext().getSystemService(InputMethodManager.class);}
    public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getKeyCode()!=KeyEvent.KEYCODE_BACK)return super.dispatchKeyEvent(e);
        if(e.getAction()==KeyEvent.ACTION_UP)dismiss.run();
        return true;
    }
    void close(){
        ime().hideSoftInputFromWindow(getWindowToken(),0);
        wm.removeViewImmediate(this);
    }
}

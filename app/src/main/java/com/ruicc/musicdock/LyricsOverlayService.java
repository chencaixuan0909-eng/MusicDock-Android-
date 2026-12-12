package com.ruicc.musicdock;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;

public class LyricsOverlayService extends Service {
    public static final String ACTION_SHOW = "com.ruicc.musicdock.SHOW_LYRICS";
    public static final String ACTION_HIDE = "com.ruicc.musicdock.HIDE_LYRICS";
    public static final String EXTRA_TEXT = "lyrics_text";
    private WindowManager manager;
    private TextView label;
    private WindowManager.LayoutParams params;

    @Override public void onCreate() {
        super.onCreate();
        manager = (WindowManager) getSystemService(WINDOW_SERVICE);
        label = new TextView(this);
        label.setText("正在等待歌词…");
        label.setTextColor(Color.WHITE);
        label.setTextSize(16);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setGravity(Gravity.CENTER);
        label.setPadding(dp(18), dp(11), dp(18), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE622252D);
        bg.setCornerRadius(dp(24));
        bg.setStroke(dp(1), 0x665FFFFFF);
        label.setBackground(bg);
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = dp(90);
        label.setOnTouchListener(new android.view.View.OnTouchListener() {
            private int sx, sy, wx, wy;
            public boolean onTouch(android.view.View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) { sx=(int)e.getRawX(); sy=(int)e.getRawY(); wx=params.x; wy=params.y; return true; }
                if (e.getAction() == MotionEvent.ACTION_MOVE) { params.x=wx+(int)e.getRawX()-sx; params.y=wy+(int)e.getRawY()-sy; try { manager.updateViewLayout(label,params); } catch(Exception ignored){} return true; }
                return e.getAction()==MotionEvent.ACTION_UP;
            }
        });
    }
    private int dp(float v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_NOT_STICKY;
        String action=intent.getAction();
        if (ACTION_HIDE.equals(action)) { removeOverlay(); stopSelf(); }
        else if (ACTION_SHOW.equals(action) && Settings.canDrawOverlays(this)) {
            String text=intent.getStringExtra(EXTRA_TEXT);
            if (text != null) label.setText(text);
            if (label.getParent()==null) { try { manager.addView(label,params); } catch(Exception ignored){} }
        }
        return START_NOT_STICKY;
    }
    private void removeOverlay() { if(label!=null && label.getParent()!=null) try { manager.removeView(label); } catch(Exception ignored){} }
    @Override public void onDestroy() { removeOverlay(); super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
}

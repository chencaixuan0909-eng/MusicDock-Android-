package com.ruicc.musicdock;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.webkit.JavascriptInterface;

import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

public class MainActivity extends Activity {
    private WebView webView;
    private TextView status;
    private ProgressBar progress;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private volatile boolean serverReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showLoading();
        startBackend();
    }

    private void showLoading() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(android.view.Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(18, 20, 25));
        status = new TextView(this);
        status.setText("MusicDock 正在启动…");
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);
        progress = new ProgressBar(this);
        layout.addView(status);
        layout.addView(progress);
        setContentView(layout);
    }

    private void startBackend() {
        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(this));
        }
        new Thread(() -> {
            try {
                Python.getInstance().getModule("android_server").callAttr(
                    "start_server",
                    getFilesDir().getAbsolutePath(),
                    (getExternalFilesDir(null) != null ? (getExternalFilesDir(null) != null ? getExternalFilesDir(null).getAbsolutePath() : getFilesDir().getAbsolutePath()) : getFilesDir().getAbsolutePath())
                );
            } catch (Exception e) {
                handler.post(() -> status.setText("启动失败：" + e.getMessage()));
            }
        }, "musicdock-python").start();

        handler.postDelayed(this::probeServer, 500);
    }

    private void probeServer() {
        new Thread(() -> {
            boolean ready = false;
            try {
                java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                    new java.net.URL("http://127.0.0.1:8765/api/health").openConnection();
                c.setConnectTimeout(700);
                c.setReadTimeout(700);
                ready = c.getResponseCode() == 200;
                c.disconnect();
            } catch (Exception ignored) {}
            final boolean ok = ready;
            handler.post(() -> {
                if (ok) {
                    loadWeb();
                } else if (!isFinishing()) {
                    status.setText("正在启动音乐服务…");
                    handler.postDelayed(this::probeServer, 500);
                }
            });
        }).start();
    }

    private void loadWeb() {
        if (webView != null) return;
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new LyricsBridge(), "MusicDockNative");
        webView.setBackgroundColor(Color.rgb(18, 20, 25));
        setContentView(webView);
        webView.loadUrl("http://127.0.0.1:8765/");
    }

    private class LyricsBridge {
        @JavascriptInterface
        public boolean hasOverlayPermission() {
            return Settings.canDrawOverlays(MainActivity.this);
        }

        @JavascriptInterface
        public void requestOverlayPermission() {
            runOnUiThread(() -> {
                if (!Settings.canDrawOverlays(MainActivity.this)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } else {
                    startOverlay();
                }
            });
        }

        @JavascriptInterface
        public void showLyrics(String text) {
            runOnUiThread(() -> {
                if (Settings.canDrawOverlays(MainActivity.this)) {
                    Intent intent = new Intent(MainActivity.this, LyricsOverlayService.class);
                    intent.setAction(LyricsOverlayService.ACTION_SHOW);
                    intent.putExtra(LyricsOverlayService.EXTRA_TEXT, text);
                    startService(intent);
                }
            });
        }

        @JavascriptInterface
        public void hideLyrics() {
            runOnUiThread(() -> {
                Intent intent = new Intent(MainActivity.this, LyricsOverlayService.class);
                intent.setAction(LyricsOverlayService.ACTION_HIDE);
                startService(intent);
            });
        }
    }

    private void startOverlay() {
        Intent intent = new Intent(this, LyricsOverlayService.class);
        intent.setAction(LyricsOverlayService.ACTION_SHOW);
        intent.putExtra(LyricsOverlayService.EXTRA_TEXT, "正在等待歌词…");
        startService(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null && Settings.canDrawOverlays(this)) {
            webView.evaluateJavascript("if(window.onOverlayPermissionGranted)window.onOverlayPermissionGranted();", null);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}

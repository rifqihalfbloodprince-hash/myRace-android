package com.myrace.game;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String GAME_URL = "https://strada-passo-sera.lexn8.chatgpt.site/?utm_source=vibegamer.io&utm_medium=referral";
    private WebView webView;
    private long lastBack = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().setStatusBarColor(Color.BLACK);
        hideSystemUi();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webView.setBackgroundColor(Color.BLACK);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));

        addControl(root, "▲", "w", Gravity.BOTTOM | Gravity.RIGHT, 118, 112, 18, 18);
        addControl(root, "▼", "s", Gravity.BOTTOM | Gravity.RIGHT, 118, 112, 18, 138);
        addControl(root, "◀", "a", Gravity.BOTTOM | Gravity.LEFT, 118, 112, 18, 138);
        addControl(root, "▶", "d", Gravity.BOTTOM | Gravity.LEFT, 118, 112, 138, 138);
        addControl(root, "CAM", "c", Gravity.TOP | Gravity.RIGHT, 74, 48, 18, 18);
        addControl(root, "MENU", "Escape", Gravity.TOP | Gravity.LEFT, 82, 48, 18, 18);
        setContentView(root);
        webView.loadUrl(GAME_URL);
    }

    private void addControl(FrameLayout root, String label, String key, int gravity, int widthDp, int heightDp, int xDp, int yDp) {
        TextView button = new TextView(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(label.length() > 2 ? 12 : 25);
        button.setGravity(Gravity.CENTER);
        button.setBackgroundColor(0x990D1728);
        button.setAlpha(0.82f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(widthDp), dp(heightDp), gravity);
        if ((gravity & Gravity.RIGHT) == Gravity.RIGHT) lp.rightMargin = dp(xDp);
        else lp.leftMargin = dp(xDp);
        if ((gravity & Gravity.BOTTOM) == Gravity.BOTTOM) lp.bottomMargin = dp(yDp);
        else lp.topMargin = dp(yDp);
        root.addView(button, lp);
        button.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sendKey(key, true);
                button.setAlpha(1f);
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                sendKey(key, false);
                button.setAlpha(0.82f);
                return true;
            }
            return true;
        });
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    private void sendKey(String key, boolean down) {
        if (webView == null) return;
        String safe = key.replace("'", "");
        String code = safe.length() == 1 ? "Key" + safe.toUpperCase() : safe;
        String script = "(function(){var k='" + safe + "';var c='" + code + "';var e=new KeyboardEvent('" + (down ? "keydown" : "keyup") + "',{key:k,code:c,bubbles:true,cancelable:true});document.dispatchEvent(e);window.dispatchEvent(e);})();";
        webView.evaluateJavascript(script, null);
    }

    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @Override public void onBackPressed() {
        if (webView != null) {
            sendKey("Escape", true);
            sendKey("Escape", false);
            if (webView.canGoBack()) webView.goBack();
            else Toast.makeText(this, "Tekan Back sekali lagi untuk keluar", Toast.LENGTH_SHORT).show();
            if (System.currentTimeMillis() - lastBack < 1800) finish();
            lastBack = System.currentTimeMillis();
        } else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (webView != null) { webView.stopLoading(); webView.destroy(); webView = null; }
        super.onDestroy();
    }
}

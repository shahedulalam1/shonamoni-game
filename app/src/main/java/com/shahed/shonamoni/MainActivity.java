package com.shahed.shonamoni;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String HOME = "file:///android_asset/home.html";
    private WebView web;
    private TextToSpeech tts;
    private long lastBack = 0;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        tts = new TextToSpeech(this, status -> {});
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.setLongClickable(false);
        web.setOnLongClickListener(v -> true);
        web.setHapticFeedbackEnabled(false);
        web.addJavascriptInterface(this, "Android");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (url.contains("index.html#")) {
                    view.evaluateJavascript("start(location.hash.slice(1))", null);
                }
            }
        });
        setContentView(web);
        web.loadUrl(HOME);
    }

    @JavascriptInterface
    public void speak(String text, String lang) {
        Locale locale = "bn".equals(lang) ? new Locale("bn", "BD") : Locale.US;
        if (tts.setLanguage(locale) < TextToSpeech.LANG_AVAILABLE) {
            runOnUiThread(() -> Toast.makeText(this, "ফোনের Text-to-speech সেটিংসে বাংলা ভয়েস নামান", Toast.LENGTH_LONG).show());
            return;
        }
        tts.setPitch(1.7f);
        tts.setSpeechRate(0.85f);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "letter");
    }

    @Override
    protected void onPause() {
        super.onPause();
        tts.stop();
    }

    @Override
    protected void onDestroy() {
        tts.shutdown();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("inGame()", result -> {
            if (!"true".equals(result)) {
                finish();
                return;
            }
            long now = SystemClock.elapsedRealtime();
            if (now - lastBack < 2000) {
                lastBack = 0;
                if (web.getUrl().contains("index.html")) {
                    web.loadUrl(HOME);
                } else {
                    web.evaluateJavascript("showMenu()", null);
                }
            } else {
                lastBack = now;
                Toast.makeText(this, "তালিকায় যেতে আবার ব্যাক চাপুন", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

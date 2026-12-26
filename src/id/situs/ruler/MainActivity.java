package id.situs.ruler;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import java.util.Locale;

/** Shows the page that is packed in the app (folder assets) and tells it how big the screen really is. */
public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(getColor(R.color.body));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true); // the scale you set with a card
        s.setTextZoom(100);
        web.addJavascriptInterface(new Shell(), "RulerShell");
        setContentView(web);
        hideSystemBars();
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c == null) return;
            c.hide(WindowInsets.Type.systemBars());
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
    }

    private final class Shell {
        /**
         * CSS pixels in one real inch. The maker of the phone fills in xdpi and ydpi. Most are right, but some only repeat the
         * rounded density (420, 440, 480...) or write nonsense; then "sure" is false and the page asks for a check with a card.
         */
        @JavascriptInterface
        @SuppressWarnings("deprecation")
        public String scale() {
            DisplayMetrics m = new DisplayMetrics();
            getWindowManager().getDefaultDisplay().getRealMetrics(m);
            float real = (m.xdpi + m.ydpi) / 2, stable = DisplayMetrics.DENSITY_DEVICE_STABLE;
            boolean usable = real > stable * 0.6f && real < stable * 1.6f;
            boolean sure = usable && Math.abs(m.xdpi - m.ydpi) < real * 0.03f && Math.abs(real - stable) > 0.01f && Math.abs(real - m.densityDpi) > 0.01f;
            return String.format(Locale.ROOT, "{\"ppi\":%.4f,\"sure\":%b,\"from\":\"this phone\"}", (usable ? real : stable) / m.density, sure);
        }
    }
}

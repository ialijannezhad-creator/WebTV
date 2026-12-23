package com.ilya.nexora;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.webkit.*;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView web;
    private LinearLayout browserBar;
    private boolean home = true;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8, 12, 27));
        getWindow().setNavigationBarColor(Color.rgb(8, 12, 27));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(8, 12, 27));

        browserBar = new LinearLayout(this);
        browserBar.setOrientation(LinearLayout.HORIZONTAL);
        browserBar.setGravity(Gravity.CENTER_VERTICAL);
        browserBar.setPadding(dp(8), dp(7), dp(8), dp(7));
        browserBar.setBackgroundColor(Color.rgb(13, 20, 38));
        browserBar.setVisibility(View.GONE);

        Button back = makeTool("‹  Back");
        Button refresh = makeTool("↻  Reload");
        Button goHome = makeTool("⌂  Nexora");
        browserBar.addView(back, new LinearLayout.LayoutParams(0, dp(42), 1));
        browserBar.addView(refresh, new LinearLayout.LayoutParams(0, dp(42), 1));
        browserBar.addView(goHome, new LinearLayout.LayoutParams(0, dp(42), 1));
        back.setOnClickListener(v -> {
            if (web != null && web.canGoBack()) web.goBack();
            else loadHome();
        });
        refresh.setOnClickListener(v -> { if (web != null) web.reload(); });
        goHome.setOnClickListener(v -> loadHome());

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(8, 12, 27));
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setAllowFileAccess(true);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        if (android.os.Build.VERSION.SDK_INT >= 26) settings.setSafeBrowsingEnabled(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        web.addJavascriptInterface(new Bridge(), "Nexora");
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int progress) {
                view.evaluateJavascript("window.setLoadProgress && window.setLoadProgress(" + progress + ")", null);
            }
            @Override public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                result.confirm();
                return true;
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                return !(url.startsWith("http://") || url.startsWith("https://"));
            }
            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                home = url != null && url.startsWith("file:///android_asset/");
                browserBar.setVisibility(home ? View.GONE : View.VISIBLE);
            }
        });

        root.addView(browserBar, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(web, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
        loadHome();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private Button makeTool(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setTextColor(Color.rgb(210, 224, 248));
        button.setAllCaps(false);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(31, 45, 72)));
        return button;
    }

    private void loadHome() {
        home = true;
        if (browserBar != null) browserBar.setVisibility(View.GONE);
        if (web != null) web.loadUrl("file:///android_asset/index.html");
    }

    private boolean isNexoraPage() {
        String url = web == null ? null : web.getUrl();
        return url != null && url.startsWith("file:///android_asset/");
    }

    private class Bridge {
        @JavascriptInterface public void openUrl(String url) {
            runOnUiThread(() -> {
                if (isNexoraPage() && url != null &&
                    (url.startsWith("https://") || url.startsWith("http://"))) {
                    home = false;
                    web.loadUrl(url);
                }
            });
        }
        @JavascriptInterface public void goHome() {
            runOnUiThread(() -> { if (isNexoraPage()) loadHome(); });
        }
        @JavascriptInterface public void share(String value) {
            runOnUiThread(() -> {
                if (!isNexoraPage()) return;
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(android.content.Intent.EXTRA_TEXT, value);
                startActivity(android.content.Intent.createChooser(intent, "Share with"));
            });
        }
    }

    @Override public void onBackPressed() {
        if (web != null && !home && web.canGoBack()) web.goBack();
        else if (!home) loadHome();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (web != null) {
            web.stopLoading();
            web.setWebChromeClient(null);
            web.setWebViewClient(null);
            web.destroy();
        }
        super.onDestroy();
    }
}
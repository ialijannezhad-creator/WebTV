package com.webtv.crosswalkprobe;

import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.http.SslError;
import android.webkit.ValueCallback;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.xwalk.core.XWalkActivity;
import org.xwalk.core.XWalkView;
import org.xwalk.core.XWalkUIClient;
import org.xwalk.core.XWalkResourceClient;
import android.webkit.WebResourceResponse;

import java.util.ArrayList;

public class MainActivity extends XWalkActivity {
    private XWalkView xWalkView;
    private LinearLayout root;
    private LinearLayout siteBar;
    private TextView status;
    private final ArrayList<Site> sites = new ArrayList<Site>();
    private final ArrayList<String> diagnostics = new ArrayList<String>();
    private SharedPreferences prefs;

    private static class Site {
        String name;
        String url;
        Site(String n, String u) { name = n; url = u; }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("webtv_sites", MODE_PRIVATE);
        loadSites();
        showStartingScreen();
    }

    private void showStartingScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(10, 18, 29));

        TextView brand = new TextView(this);
        brand.setText("WEBTV  |  CROSSWALK");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(19);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        brand.setPadding(18, 8, 12, 8);
        brand.setBackgroundColor(Color.rgb(16, 38, 58));
        root.addView(brand, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46)));

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        siteBar = new LinearLayout(this);
        siteBar.setOrientation(LinearLayout.HORIZONTAL);
        siteBar.setPadding(6, 5, 6, 5);
        scroll.addView(siteBar);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        FrameLayout webFrame = new FrameLayout(this);
        webFrame.setBackgroundColor(Color.WHITE);
        root.addView(webFrame, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        status = new TextView(this);
        status.setText("در حال آماده‌سازی موتور مرورگر...");
        status.setTextColor(Color.WHITE);
        status.setTextSize(12);
        status.setPadding(12, 5, 12, 5);
        status.setBackgroundColor(Color.rgb(16, 38, 58));
        root.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(30)));

        setContentView(root);
        refreshSiteButtons();
    }

    @Override
    protected void onXWalkReady() {
        xWalkView = new XWalkView(this, this);
        xWalkView.setBackgroundColor(Color.WHITE);
        xWalkView.setResourceClient(new XWalkResourceClient(xWalkView) {
            @Override
            public void onLoadStarted(XWalkView view, String url) {
                addDiagnostic("LOAD START: " + url);
                super.onLoadStarted(view, url);
            }

            @Override
            public void onProgressChanged(XWalkView view, int progressInPercent) {
                if (progressInPercent == 100) addDiagnostic("LOAD PROGRESS: 100%");
                super.onProgressChanged(view, progressInPercent);
            }

            @Override
            public void onLoadFinished(XWalkView view, String url) {
                addDiagnostic("LOAD FINISHED: " + url);
                super.onLoadFinished(view, url);
            }

            @Override
            public void onReceivedLoadError(XWalkView view, int errorCode, String description, String failingUrl) {
                addDiagnostic("LOAD ERROR " + errorCode + ": " + description + " | " + failingUrl);
                if (status != null) runOnUiThread(new Runnable() {
                    @Override public void run() { status.setText("خطای بارگذاری؛ گزارش را باز کن"); }
                });
                super.onReceivedLoadError(view, errorCode, description, failingUrl);
            }

            @Override
            public void onReceivedSslError(XWalkView view, ValueCallback<Boolean> callback, SslError error) {
                addDiagnostic("SSL ERROR: " + error.toString());
                if (callback != null) callback.onReceiveValue(false);
            }

            @Override
            public WebResourceResponse shouldInterceptLoadRequest(XWalkView view, String url) {
                addDiagnostic("RESOURCE: " + url);
                return super.shouldInterceptLoadRequest(view, url);
            }
        });

        xWalkView.setUIClient(new XWalkUIClient(xWalkView) {
            @Override
            public void onPageLoadStarted(XWalkView view, String url) {
                if (status != null) status.setText("در حال بارگذاری: " + url);
            }
            @Override
            public void onPageLoadStopped(XWalkView view, String url, LoadStatus loadStatus) {
                if (status == null) return;
                if (loadStatus == LoadStatus.FINISHED) status.setText("بارگذاری صفحه تمام شد");
                else if (loadStatus == LoadStatus.FAILED) status.setText("بارگذاری ناموفق بود؛ احتمال مشکل DNS، شبکه یا سازگاری سایت");
                else status.setText("بارگذاری متوقف شد");
            }
        });
        try {
            xWalkView.getSettings().setJavaScriptEnabled(true);
            xWalkView.getSettings().setDomStorageEnabled(true);
            xWalkView.getSettings().setDatabaseEnabled(true);
            xWalkView.getSettings().setLoadsImagesAutomatically(true);
            xWalkView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        } catch (Exception e) {
            status.setText("تنظیمات مرورگر: " + e.getClass().getSimpleName());
        }

        FrameLayout webFrame = (FrameLayout) root.getChildAt(2);
        webFrame.addView(xWalkView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        status.setText("موتور Crosswalk آماده است  |  سایت را انتخاب کن");
        xWalkView.load("file:///android_asset/probe.html", null);
        refreshSiteButtons();
    }

    private void refreshSiteButtons() {
        if (siteBar == null) return;
        siteBar.removeAllViews();
        for (final Site site : sites) {
            Button b = makeButton(site.name);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { openSite(site.url); }
            });
            b.setOnLongClickListener(new View.OnLongClickListener() {
                @Override public boolean onLongClick(View v) {
                    confirmDelete(site);
                    return true;
                }
            });
            siteBar.addView(b);
        }

        Button add = makeButton("+ افزودن");
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showAddSiteDialog(); }
        });
        siteBar.addView(add);

        Button reload = makeButton("↻");
        reload.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (xWalkView != null) xWalkView.reload(0);
            }
        });
        siteBar.addView(reload);

        Button report = makeButton("گزارش");
        report.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showDiagnostics(); }
        });
        siteBar.addView(report);

        Button home = makeButton("خانه");
        home.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (xWalkView != null) xWalkView.load("file:///android_asset/probe.html", null);
            }
        });
        siteBar.addView(home);
    }

    private Button makeButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(13);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setFocusable(true);
        b.setPadding(10, 0, 10, 0);
        b.setBackgroundColor(Color.rgb(24, 91, 137));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        lp.setMargins(dp(3), 0, dp(3), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private void showAddSiteDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setPadding(dp(18), dp(8), dp(18), 0);
        form.setOrientation(LinearLayout.VERTICAL);

        final EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setHint("نام سایت");
        form.addView(name);

        final EditText url = new EditText(this);
        url.setSingleLine(true);
        url.setHint("آدرس کامل، مثل https://example.com");
        url.setInputType( android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_URI);
        form.addView(url);

        new AlertDialog.Builder(this)
                .setTitle("افزودن سایت دلخواه")
                .setView(form)
                .setNegativeButton("لغو", null)
                .setPositiveButton("ذخیره", (dialog, which) -> {
                    String n = name.getText().toString().trim();
                    String u = url.getText().toString().trim();
                    if (n.length() == 0 || u.length() == 0) {
                        Toast.makeText(this, "نام و آدرس را وارد کن", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!u.startsWith("https://") && !u.startsWith("http://")) u = "https://" + u;
                    sites.add(new Site(n, u));
                    saveSites();
                    refreshSiteButtons();
                    openSite(u);
                }).show();
    }

    private void confirmDelete(final Site site) {
        new AlertDialog.Builder(this)
                .setTitle("حذف " + site.name + "؟")
                .setMessage("برای حذف سایت دلخواه تأیید کن.")
                .setNegativeButton("لغو", null)
                .setPositiveButton("حذف", (d, w) -> {
                    sites.remove(site);
                    saveSites();
                    refreshSiteButtons();
                }).show();
    }

    private void openSite(String url) {
        if (xWalkView == null) {
            status.setText("موتور هنوز آماده نشده است");
            return;
        }
        status.setText("در حال باز کردن: " + url);
        addDiagnostic("NAVIGATE: " + url);
        xWalkView.load(url, null);
        xWalkView.requestFocus();
    }

    private void loadSites() {
        sites.clear();
        sites.add(new Site("فیلیمو", "https://www.filimo.com/"));
        sites.add(new Site("فیلم‌نت", "https://filmnet.ir/"));
        sites.add(new Site("گپ‌فیلم", "https://gapfilm.ir/"));
        sites.add(new Site("تلوبیون", "https://www.telewebion.com/"));
        sites.add(new Site("روبیکا", "https://tv.rubika.ir/"));
        sites.add(new Site("آنتن", "https://www.anten.ir/"));
        try {
            JSONArray arr = new JSONArray(prefs.getString("custom", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                sites.add(new Site(o.optString("name"), o.optString("url")));
            }
        } catch (Exception ignored) { }
    }

    private void saveSites() {
        JSONArray arr = new JSONArray();
        for (int i = 6; i < sites.size(); i++) {
            JSONObject o = new JSONObject();
            try {
                o.put("name", sites.get(i).name);
                o.put("url", sites.get(i).url);
                arr.put(o);
            } catch (Exception ignored) { }
        }
        prefs.edit().putString("custom", arr.toString()).apply();
    }

    private void addDiagnostic(String message) {
        synchronized (diagnostics) {
            diagnostics.add(message);
            while (diagnostics.size() > 100) diagnostics.remove(0);
        }
    }

    private void showDiagnostics() {
        StringBuilder report = new StringBuilder();
        synchronized (diagnostics) {
            for (String line : diagnostics) report.append(line).append("\\n\\n");
        }
        if (report.length() == 0) report.append("هنوز رویدادی ثبت نشده است.");
        TextView text = new TextView(this);
        text.setText(report.toString());
        text.setTextIsSelectable(true);
        text.setTextSize(12);
        text.setPadding(dp(14), dp(12), dp(14), dp(12));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(text);
        new AlertDialog.Builder(this)
                .setTitle("گزارش تشخیصی Crosswalk")
                .setView(scroll)
                .setPositiveButton("بستن", null)
                .show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && xWalkView != null) {
            if (xWalkView.getNavigationHistory().canGoBack()) {
                xWalkView.getNavigationHistory().navigate(
                        org.xwalk.core.XWalkNavigationHistory.Direction.BACKWARD, 1);
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onPause() {
        if (xWalkView != null) { xWalkView.pauseTimers(); xWalkView.onHide(); }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (xWalkView != null) { xWalkView.resumeTimers(); xWalkView.onShow(); }
    }

    @Override
    protected void onDestroy() {
        if (xWalkView != null) {
            xWalkView.onDestroy();
            xWalkView = null;
        }
        super.onDestroy();
    }
}

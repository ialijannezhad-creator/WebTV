package com.webtv.crosswalkprobe;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.xwalk.core.XWalkActivity;
import org.xwalk.core.XWalkView;

public class MainActivity extends XWalkActivity {
    private XWalkView xWalkView;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);

        status = new TextView(this);
        status.setText("Starting Crosswalk runtime...");
        status.setTextSize(18);
        status.setPadding(24, 16, 24, 16);
        root.addView(status, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    @Override
    protected void onXWalkReady() {
        xWalkView = new XWalkView(this, this);
        setContentView(xWalkView);
        xWalkView.load("file:///android_asset/probe.html", null);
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
        if (xWalkView != null) {
            xWalkView.pauseTimers();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (xWalkView != null) {
            xWalkView.resumeTimers();
        }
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

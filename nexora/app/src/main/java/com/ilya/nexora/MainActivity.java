package com.ilya.nexora;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;

public class MainActivity extends Activity {
 private WebView web;
 private boolean home=true;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  getWindow().setStatusBarColor(android.graphics.Color.rgb(8,12,27));
  getWindow().setNavigationBarColor(android.graphics.Color.rgb(8,12,27));
  web=new WebView(this); web.setBackgroundColor(android.graphics.Color.rgb(8,12,27));
  WebSettings s=web.getSettings();
  s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true);
  s.setLoadsImagesAutomatically(true);
  s.setMediaPlaybackRequiresUserGesture(true);
  s.setAllowFileAccess(true);
  s.setAllowFileAccessFromFileURLs(false);
  s.setAllowUniversalAccessFromFileURLs(false);
  if (android.os.Build.VERSION.SDK_INT >= 26) s.setSafeBrowsingEnabled(true);
  s.setSupportZoom(false); s.setBuiltInZoomControls(false); s.setDisplayZoomControls(false);
  s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  web.addJavascriptInterface(new Bridge(),"Nexora");
  web.setWebChromeClient(new WebChromeClient(){
   @Override public void onProgressChanged(WebView v,int p){v.evaluateJavascript("window.setLoadProgress && window.setLoadProgress("+p+")",null);}
   @Override public boolean onJsAlert(WebView v,String u,String m,JsResult r){Toast.makeText(MainActivity.this,m,Toast.LENGTH_SHORT).show();r.confirm();return true;}
  });
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    String u=r.getUrl().toString();
    if(u.startsWith("http://")||u.startsWith("https://")){home=false;return false;} return true;
   }
   @Override public void onPageStarted(WebView v,String u,android.graphics.Bitmap b){home=u.startsWith("file:///android_asset/"); if(home) web.addJavascriptInterface(new Bridge(),"Nexora"); else web.removeJavascriptInterface("Nexora");}
  });
  setContentView(web); web.loadUrl("file:///android_asset/index.html");
 }
 private class Bridge {
  @JavascriptInterface public void openUrl(String u){runOnUiThread(()->{if(u!=null&&(u.startsWith("https://")||u.startsWith("http://"))){home=false;web.loadUrl(u);}});}
  @JavascriptInterface public void goHome(){runOnUiThread(()->{home=true;web.loadUrl("file:///android_asset/index.html");});}
  @JavascriptInterface public void share(String value){runOnUiThread(()->{android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(android.content.Intent.EXTRA_TEXT,value);startActivity(android.content.Intent.createChooser(i,"Share with"));});}
 }
 @Override public void onBackPressed(){if(web!=null&&!home&&web.canGoBack())web.goBack();else if(!home){home=true;web.loadUrl("file:///android_asset/index.html");}else super.onBackPressed();}
 @Override protected void onDestroy(){if(web!=null){web.stopLoading();web.setWebChromeClient(null);web.setWebViewClient(null);web.destroy();}super.onDestroy();}
}
package com.anifit.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.Color;
public class MainActivity extends Activity {
 private WebView webView;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  getWindow().setStatusBarColor(Color.rgb(10,13,11));
  getWindow().setNavigationBarColor(Color.rgb(10,13,11));
  webView=new WebView(this); webView.setBackgroundColor(Color.rgb(10,13,11));
  WebSettings s=webView.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
  webView.setWebViewClient(new WebViewClient()); setContentView(webView);
  webView.loadUrl("file:///android_asset/anifit/index.html");
 }
 @Override public void onBackPressed(){ if(webView!=null&&webView.canGoBack())webView.goBack(); else super.onBackPressed(); }
}

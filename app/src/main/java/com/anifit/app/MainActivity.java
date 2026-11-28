package com.anifit.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.Color;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;

public class MainActivity extends Activity {
    private WebView webView;
    private static final int NOTIFICATION_PERMISSION = 701;
    private static final int FILE_CHOOSER = 702;
    private static final int CREATE_BACKUP = 703;
    private ValueCallback<Uri[]> filePathCallback;
    private String pendingBackupJson;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(10,13,11));
        getWindow().setNavigationBarColor(Color.rgb(10,13,11));
        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(10,13,11));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        webView.addJavascriptInterface(new AniFitBridge(), "AndroidBridge");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                try {
                    startActivityForResult(params.createIntent(), FILE_CHOOSER);
                    return true;
                } catch (Exception ex) {
                    filePathCallback = null;
                    return false;
                }
            }
        });
        setContentView(webView);
        webView.loadUrl("file:///android_asset/anifit/index.html");
    }

    private class AniFitBridge {
        @JavascriptInterface public boolean scheduleReminder(String time) {
            try {
                if (Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    runOnUiThread(() -> requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION));
                }
                String[] parts = time.split(":");
                int hour = Integer.parseInt(parts[0]);
                int minute = Integer.parseInt(parts[1]);
                Calendar next = Calendar.getInstance();
                next.set(Calendar.HOUR_OF_DAY, hour);
                next.set(Calendar.MINUTE, minute);
                next.set(Calendar.SECOND, 0);
                next.set(Calendar.MILLISECOND, 0);
                if (next.getTimeInMillis() <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_YEAR, 1);
                AlarmManager alarm = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                Intent intent = new Intent(MainActivity.this, ReminderReceiver.class);
                PendingIntent pending = PendingIntent.getBroadcast(MainActivity.this, 4101, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                alarm.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pending);
                return true;
            } catch (Exception ex) { return false; }
        }

        @JavascriptInterface public void cancelReminder() {
            Intent intent = new Intent(MainActivity.this, ReminderReceiver.class);
            PendingIntent pending = PendingIntent.getBroadcast(MainActivity.this, 4101, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarm = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarm.cancel(pending);
            pending.cancel();
        }

        @JavascriptInterface public void saveBackup(String json) {
            runOnUiThread(() -> createBackup(json));
        }
    }

    private void createBackup(String json) {
        pendingBackupJson = json;
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "AniFit-backup.json");
        try { startActivityForResult(intent, CREATE_BACKUP); }
        catch (Exception ex) { Toast.makeText(this, "Tidak dapat membuka penyimpanan file.", Toast.LENGTH_LONG).show(); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent result) {
        super.onActivityResult(requestCode, resultCode, result);
        if (requestCode == FILE_CHOOSER) {
            if (filePathCallback != null) {
                Uri[] values = resultCode == RESULT_OK && result != null && result.getData() != null
                    ? new Uri[]{result.getData()} : null;
                filePathCallback.onReceiveValue(values);
                filePathCallback = null;
            }
        } else if (requestCode == CREATE_BACKUP) {
            if (resultCode == RESULT_OK && result != null && result.getData() != null && pendingBackupJson != null) {
                try (OutputStream out = getContentResolver().openOutputStream(result.getData())) {
                    out.write(pendingBackupJson.getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this, "Cadangan AniFit berhasil disimpan.", Toast.LENGTH_LONG).show();
                } catch (Exception ex) {
                    Toast.makeText(this, "Gagal menyimpan cadangan AniFit.", Toast.LENGTH_LONG).show();
                }
            }
            pendingBackupJson = null;
        }
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
package com.rocknvoid.birdalaz;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
  private static final int NOTIFICATION_PERMISSION = 41;
  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    WebView web = new WebView(this);
    WebSettings settings = web.getSettings();
    settings.setJavaScriptEnabled(true);
    settings.setDomStorageEnabled(true);
    settings.setDatabaseEnabled(true);
    web.setWebViewClient(new WebViewClient());
    web.setWebChromeClient(new WebChromeClient());
    setContentView(web);
    web.loadUrl("https://rocknvoid-oss.github.io/bir-dal-daha-az/");
    DailyReportReceiver.createChannel(this);
    scheduleDailyAlarm();
    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
      requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION);
  }
  private void scheduleDailyAlarm() {
    AlarmManager am = (AlarmManager)getSystemService(ALARM_SERVICE);
    Intent intent = new Intent(this, DailyReportReceiver.class);
    PendingIntent pi = PendingIntent.getBroadcast(this, 2399, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
      Toast.makeText(this, "23:59 bildirimi için kesin alarm iznini açın.", Toast.LENGTH_LONG).show();
      try { startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + getPackageName()))); } catch (Exception ignored) {}
      am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, DailyReportReceiver.nextTime(), pi);
    } else {
      if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, DailyReportReceiver.nextTime(), pi);
      else am.setExact(AlarmManager.RTC_WAKEUP, DailyReportReceiver.nextTime(), pi);
    }
  }
  @Override public void onBackPressed() { Toast.makeText(this, "Uygulamadan çıkmak için geri tuşuna tekrar basın.", Toast.LENGTH_SHORT).show(); }
}

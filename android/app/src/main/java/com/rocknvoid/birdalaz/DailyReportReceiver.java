package com.rocknvoid.birdalaz;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import java.util.Calendar;

public class DailyReportReceiver extends BroadcastReceiver {
  public static final String CHANNEL = "daily_report";
  public static long nextTime() {
    Calendar c = Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY,23); c.set(Calendar.MINUTE,59); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0);
    if (c.getTimeInMillis() <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR,1);
    return c.getTimeInMillis();
  }
  public static void createChannel(Context c) {
    if (Build.VERSION.SDK_INT >= 26) {
      NotificationChannel ch = new NotificationChannel(CHANNEL,"Gün sonu raporu",NotificationManager.IMPORTANCE_DEFAULT);
      ch.setDescription("Her gün 23:59 sigara takip hatırlatıcısı");
      ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
    }
  }
  @Override public void onReceive(Context context, Intent intent) {
    createChannel(context);
    Intent open = new Intent(context,MainActivity.class);
    PendingIntent pi = PendingIntent.getActivity(context,1,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    NotificationCompat.Builder n = new NotificationCompat.Builder(context,CHANNEL)
      .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Gün sonu raporun hazır")
      .setContentText("Bugünkü sigara sayını, hedefini ve kazancını gözden geçir. Bir dal daha az, bir adım daha iyi.")
      .setStyle(new NotificationCompat.BigTextStyle().bigText("Bugünkü sigara sayını, hedefini ve kazancını uygulamada gözden geçir. Yarın için küçük bir hedef belirle."))
      .setContentIntent(pi).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_DEFAULT);
    if (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED)
      ((NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE)).notify(2399,n.build());
    AlarmManager am=(AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
    PendingIntent alarm=PendingIntent.getBroadcast(context,2399,new Intent(context,DailyReportReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    if (Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,nextTime(),alarm);
    else if (Build.VERSION.SDK_INT>=23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,nextTime(),alarm);
    else am.setExact(AlarmManager.RTC_WAKEUP,nextTime(),alarm);
  }
}

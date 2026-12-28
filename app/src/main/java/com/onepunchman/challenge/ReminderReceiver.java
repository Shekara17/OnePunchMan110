package com.onepunchman.challenge;
import android.app.*;
import android.content.*;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        String channel = "opm_daily";
        NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(channel, "Dnevni podsjetnik", NotificationManager.IMPORTANCE_DEFAULT));
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, channel) : new Notification.Builder(c);
        Notification n = builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Vrijeme je za tvoj izazov!")
            .setContentText("Zabilježi današnji trening i napravi korak ka cilju.")
            .setContentIntent(pi).setAutoCancel(true).build();
        nm.notify(110, n);
        MainActivity.scheduleNext(c);
    }
}

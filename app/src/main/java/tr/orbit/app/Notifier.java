package tr.orbit.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;

final class Notifier {
    static final String CH_REMINDER = "orbit_reminders";
    static final String CH_TIMER = "orbit_timer";

    static void createChannels(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel r = new NotificationChannel(CH_REMINDER, "Görev hatırlatmaları", NotificationManager.IMPORTANCE_HIGH);
        r.setDescription("Görev saatinde hatırlatma");
        r.enableVibration(true);
        r.setLightColor(Color.parseColor("#5B6CFF"));
        NotificationChannel t = new NotificationChannel(CH_TIMER, "Sayaç bitişi", NotificationManager.IMPORTANCE_HIGH);
        t.setDescription("Görev süresi dolduğunda bildirim");
        t.enableVibration(true);
        nm.createNotificationChannel(r);
        nm.createNotificationChannel(t);
    }

    static void show(Context c, String channel, int id, String title, String body) {
        createChannels(c);
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, id, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(c, channel)
                .setSmallIcon(R.drawable.ic_notify)
                .setColor(Color.parseColor("#5B6CFF"))
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build();
        try {
            c.getSystemService(NotificationManager.class).notify(id, n);
        } catch (SecurityException ignored) {
            // Bildirim izni verilmemiş
        }
    }
}

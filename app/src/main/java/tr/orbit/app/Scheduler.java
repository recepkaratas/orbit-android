package tr.orbit.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/** Görev hatırlatmalarını ve sayaç bitişini AlarmManager ile planlar. */
final class Scheduler {

    static final String ACTION_REMINDER = "tr.orbit.app.REMINDER";
    static final String ACTION_TIMER = "tr.orbit.app.TIMER";
    private static final int TIMER_CODE = 7_000_001;

    static void scheduleAll(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        SharedPreferences p = ReminderStore.prefs(c);

        // Önceki alarmları iptal et
        Set<String> old = p.getStringSet("scheduledIds", new HashSet<>());
        for (String id : old) am.cancel(reminderIntent(c, id, "", ""));

        Set<String> now = new HashSet<>();
        try {
            JSONArray arr = new JSONArray(ReminderStore.load(c));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject r = arr.getJSONObject(i);
                String id = r.getString("id");
                long next = nextTrigger(r);
                if (next <= 0) continue;
                PendingIntent pi = reminderIntent(c, id, r.optString("title", "Orbit"), r.optString("body", ""));
                setAlarm(am, next, pi);
                now.add(id);
            }
        } catch (Exception ignored) {
        }
        p.edit().putStringSet("scheduledIds", now).apply();
    }

    /** Seçili günlerde, verilen saatte, skipUntil'den sonraki ilk anı bulur. */
    static long nextTrigger(JSONObject r) throws Exception {
        String[] hm = r.getString("time").split(":");
        int h = Integer.parseInt(hm[0]), m = Integer.parseInt(hm[1]);
        JSONArray days = r.getJSONArray("days");      // JS günleri: 0=Pazar ... 6=Cumartesi
        boolean[] ok = new boolean[7];
        for (int i = 0; i < days.length(); i++) ok[days.getInt(i)] = true;

        long from = Math.max(System.currentTimeMillis() + 1000, r.optLong("skipUntil", 0));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(from);
        cal.set(Calendar.HOUR_OF_DAY, h);
        cal.set(Calendar.MINUTE, m);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        for (int d = 0; d < 400; d++) {
            int jsDay = cal.get(Calendar.DAY_OF_WEEK) - 1;
            if (ok[jsDay] && cal.getTimeInMillis() >= from) return cal.getTimeInMillis();
            cal.add(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, h);
            cal.set(Calendar.MINUTE, m);
        }
        return -1;
    }

    static void scheduleTimer(Context c, long at, String title) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, AlarmReceiver.class).setAction(ACTION_TIMER).putExtra("title", title);
        PendingIntent pi = PendingIntent.getBroadcast(c, TIMER_CODE, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        setAlarm(am, Math.max(at, System.currentTimeMillis() + 500), pi);
    }

    static void cancelTimer(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, AlarmReceiver.class).setAction(ACTION_TIMER);
        PendingIntent pi = PendingIntent.getBroadcast(c, TIMER_CODE, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
    }

    private static PendingIntent reminderIntent(Context c, String id, String title, String body) {
        Intent i = new Intent(c, AlarmReceiver.class)
                .setAction(ACTION_REMINDER)
                .putExtra("id", id).putExtra("title", title).putExtra("body", body);
        return PendingIntent.getBroadcast(c, code(id), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static int code(String id) {
        return (id.hashCode() & 0x3fffffff) + 1000;
    }

    private static void setAlarm(AlarmManager am, long at, PendingIntent pi) {
        boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
        try {
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }
}

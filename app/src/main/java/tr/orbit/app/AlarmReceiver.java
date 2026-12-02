package tr.orbit.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        String action = i.getAction();
        if (Scheduler.ACTION_TIMER.equals(action)) {
            // Uygulama açıksa sayaç bitişini uygulamanın kendisi gösterir
            if (!MainActivity.inForeground) {
                Notifier.show(c, Notifier.CH_TIMER, 7_000_001, i.getStringExtra("title"), "Bir tur daha eklendi. Uygulamayı açıp görün.");
            }
        } else if (Scheduler.ACTION_REMINDER.equals(action)) {
            String id = i.getStringExtra("id");
            Notifier.show(c, Notifier.CH_REMINDER, Scheduler.code(id == null ? "x" : id),
                    "🔔 " + i.getStringExtra("title"), i.getStringExtra("body"));
            Scheduler.scheduleAll(c);   // bir sonraki günü planla
        }
    }
}

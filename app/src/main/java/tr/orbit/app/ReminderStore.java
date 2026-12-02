package tr.orbit.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Hatırlatma listesini (JSON) telefon yeniden başlasa bile kaybolmayacak şekilde saklar. */
final class ReminderStore {
    private static final String PREFS = "orbit_native";

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void save(Context c, String json) {
        prefs(c).edit().putString("reminders", json).apply();
    }

    static String load(Context c) {
        return prefs(c).getString("reminders", "[]");
    }
}

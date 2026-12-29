package com.blackbearblan.widgets.w.alarma;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Las alarmas guardadas y su programacion. Se guardan en el almacenamiento que ya se puede leer
 * antes de desbloquear el telefono, para que suenen tambien despues de un reinicio.
 */
final class Alarmas {
    private Alarmas() {}

    static final class One {
        int id, hour, minute;
        int days;          // bit 0 = lunes ... bit 6 = domingo; 0 = una sola vez
        boolean on = true;
        long once;         // cuando suena la de una sola vez
    }

    static SharedPreferences prefs(Context c) {
        Context safe = Build.VERSION.SDK_INT >= 24 ? c.createDeviceProtectedStorageContext() : c;
        return safe.getSharedPreferences("alarma", 0);
    }

    static synchronized List<One> all(Context c) {
        List<One> out = new ArrayList<One>();
        try {
            JSONArray list = new JSONArray(prefs(c).getString("lista", "[]"));
            for (int i = 0; i < list.length(); i++) {
                JSONObject j = list.getJSONObject(i);
                One a = new One();
                a.id = j.getInt("id");
                a.hour = j.getInt("h");
                a.minute = j.getInt("m");
                a.days = j.optInt("d");
                a.on = j.optBoolean("on");
                a.once = j.optLong("once");
                out.add(a);
            }
        } catch (org.json.JSONException e) {
            android.util.Log.w("Alarmas", e);
        }
        return out;
    }

    private static synchronized void write(Context c, List<One> list) {
        JSONArray out = new JSONArray();
        try {
            for (One a : list)
                out.put(new JSONObject().put("id", a.id).put("h", a.hour).put("m", a.minute)
                    .put("d", a.days).put("on", a.on).put("once", a.once));
        } catch (org.json.JSONException e) {
            android.util.Log.w("Alarmas", e);
        }
        prefs(c).edit().putString("lista", out.toString()).commit();
    }

    /** La alarma sobre la que actuan los dias y el interruptor del widget: la ultima que se ha tocado. */
    static One main(Context c) {
        One a = find(c, prefs(c).getInt("principal", 0));
        if (a != null) return a;
        long[] next = soonest(c);
        if (next != null) a = find(c, (int) next[1]);
        List<One> list = all(c);
        return a != null || list.isEmpty() ? a : list.get(0);
    }

    /**
     * Tocar un dia: lo pone o lo quita y se guarda al momento. Si la alarma estaba apagada se enciende
     * con ese dia; si se quita el ultimo dia se apaga (no pasa a sonar "una vez" sin querer).
     */
    static void toggleDay(Context c, One a, int bit) {
        if (!a.on) {
            a.on = true;
            a.days |= bit;
        } else {
            a.days ^= bit;
            if (a.days == 0) a.on = false;
        }
        prefs(c).edit().putInt("principal", a.id).commit();
        save(c, a);
    }

    static One find(Context c, int id) {
        for (One a : all(c)) if (a.id == id) return a;
        return null;
    }

    /** La siguiente vez que caen esa hora y esos dias, despues de ahora. */
    static long next(int hour, int minute, int days, long now) {
        for (int ahead = 0; ahead <= 8; ahead++) {
            Calendar t = Calendar.getInstance();
            t.setTimeInMillis(now);
            t.add(Calendar.DAY_OF_YEAR, ahead);
            t.set(Calendar.HOUR_OF_DAY, hour);
            t.set(Calendar.MINUTE, minute);
            t.set(Calendar.SECOND, 0);
            t.set(Calendar.MILLISECOND, 0);
            int day = (t.get(Calendar.DAY_OF_WEEK) + 5) % 7;
            if (t.getTimeInMillis() > now && (days == 0 || (days & 1 << day) != 0)) return t.getTimeInMillis();
        }
        return 0;
    }

    static long when(One a, long now) {
        return a.days == 0 ? a.once : next(a.hour, a.minute, a.days, now);
    }

    /** Guarda (id 0 = nueva), la deja encendida o apagada y vuelve a programar. */
    static void save(Context c, One a) {
        List<One> list = all(c);
        if (a.id == 0) {
            int id = prefs(c).getInt("ultimo", 0) + 1;
            prefs(c).edit().putInt("ultimo", id).commit();
            a.id = id;
        }
        if (a.on && a.days == 0) a.once = next(a.hour, a.minute, 0, System.currentTimeMillis());
        boolean found = false;
        for (int i = 0; i < list.size(); i++)
            if (list.get(i).id == a.id) {
                list.set(i, a);
                found = true;
            }
        if (!found) list.add(a);
        prefs(c).edit().remove("repetir" + a.id).commit();
        write(c, list);
        schedule(c);
    }

    static void delete(Context c, int id) {
        List<One> list = all(c);
        for (int i = list.size() - 1; i >= 0; i--) if (list.get(i).id == id) list.remove(i);
        cancel(c, id);
        prefs(c).edit().remove("repetir" + id).commit();
        write(c, list);
        schedule(c);
    }

    /** Lo proximo que va a sonar: {cuando, id}, o null. */
    static long[] soonest(Context c) {
        long now = System.currentTimeMillis();
        long[] best = null;
        for (One a : all(c)) {
            long at = a.on ? when(a, now) : 0;
            long again = prefs(c).getLong("repetir" + a.id, 0);
            if (again > now && (at <= now || again < at)) at = again;
            if (at > now && (best == null || at < best[0])) best = new long[] {at, a.id};
        }
        return best;
    }

    static void snooze(Context c, int id) {
        long at = System.currentTimeMillis() + prefs(c).getInt("posponer", 5) * 60000L;
        prefs(c).edit().putLong("repetir" + id, at).commit();
        One a = find(c, id);
        if (a != null) arm(c, a);
        AlarmaWidget.draw(c);
    }

    /** La de una sola vez se apaga al sonar. */
    static void rang(Context c, int id) {
        prefs(c).edit().remove("repetir" + id).commit();
        List<One> list = all(c);
        for (One a : list) if (a.id == id && a.days == 0) a.on = false;
        write(c, list);
        // solo se reprograma esta: tocar las demas podria quitar otra que suena a la misma hora
        for (One a : list) if (a.id == id) arm(c, a);
        AlarmaWidget.draw(c);
    }

    /** Vuelve a calcular las de una sola vez (al cambiar la hora o la zona). */
    static void clockChanged(Context c) {
        List<One> list = all(c);
        for (One a : list)
            if (a.on && a.days == 0) a.once = next(a.hour, a.minute, 0, System.currentTimeMillis());
        write(c, list);
    }

    private static PendingIntent fire(Context c, int id, boolean again) {
        Intent i = new Intent(c, AlarmaReceiver.class).setAction(again ? AlarmaReceiver.AGAIN : AlarmaReceiver.FIRE)
            .putExtra("id", id);
        return PendingIntent.getBroadcast(c, (again ? 95000 : 91000) + id, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void cancel(Context c, int id) {
        AlarmManager m = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        m.cancel(fire(c, id, false));
        m.cancel(fire(c, id, true));
    }

    private static void arm(Context c, One a) {
        AlarmManager m = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        long now = System.currentTimeMillis();
        long at = a.on ? when(a, now) : 0;
        long again = prefs(c).getLong("repetir" + a.id, 0);
        // poner con el mismo aviso sustituye al anterior; solo se quita lo que ya no toca
        if (at > now - 60000 && at > 0) set(c, m, at, fire(c, a.id, false));
        else m.cancel(fire(c, a.id, false));
        if (again > now) set(c, m, again, fire(c, a.id, true));
        else m.cancel(fire(c, a.id, true));
    }

    static synchronized void schedule(Context c) {
        List<One> list = all(c);
        boolean changed = false;
        for (One a : list) {
            // paso su hora con el telefono apagado
            if (a.on && a.days == 0 && a.once <= System.currentTimeMillis() - 60000) {
                a.on = false;
                changed = true;
            }
            arm(c, a);
        }
        if (changed) write(c, list);
        AlarmaWidget.draw(c);
    }

    private static void set(Context c, AlarmManager m, long at, PendingIntent what) {
        PendingIntent show = PendingIntent.getActivity(c, 90000,
            new Intent(c, AlarmaActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            m.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), what);
        } catch (SecurityException e) {
            android.util.Log.e("Alarmas", "sin permiso de alarmas exactas", e);
        }
    }

    static String time(int hour, int minute) {
        return (hour < 10 ? "0" : "") + hour + ":" + (minute < 10 ? "0" : "") + minute;
    }

    static String initial(int day, boolean en) {
        return (en ? new String[] {"M", "T", "W", "T", "F", "S", "S"} : new String[] {"L", "M", "X", "J", "V", "S", "D"})[day];
    }

    static String days(int mask, boolean en) {
        if (mask == 0) return en ? "Once" : "Una vez";
        if (mask == 127) return en ? "Every day" : "Todos los d\u00edas";
        if (mask == 31) return en ? "Monday to Friday" : "De lunes a viernes";
        if (mask == 96) return en ? "Weekends" : "Fines de semana";
        String[] names = en ? new String[] {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}
            : new String[] {"lun", "mar", "mi\u00e9", "jue", "vie", "s\u00e1b", "dom"};
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < 7; i++)
            if ((mask & 1 << i) != 0) s.append(s.length() == 0 ? "" : ", ").append(names[i]);
        return s.toString();
    }
}

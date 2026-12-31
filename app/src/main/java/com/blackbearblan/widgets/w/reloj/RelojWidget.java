package com.blackbearblan.widgets.w.reloj;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.R;
import java.util.Calendar;

/** Reloj de neon: marca la hora; al tocarlo las agujas corren hasta la proxima alarma. */
public class RelojWidget extends AppWidgetProvider {
    private static final String TAP = "com.blackbearblan.widgets.RELOJ_TOQUE";
    private static final int STEPS = 34, SIZE = 420;
    private static volatile boolean moving;
    private static final String TICK = "com.blackbearblan.widgets.RELOJ_MINUTO";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("reloj", 0); }

    static int tone(Context c, int id) {
        SharedPreferences p = prefs(c);
        int t = p.getInt("c" + id, p.getInt("c", 0));
        return t >= 0 && t < RelojArte.COLORS.length ? t : 0;
    }

    static int face(Context c, int id) {
        SharedPreferences p = prefs(c);
        int f = p.getInt("f" + id, p.getInt("f", 0));
        return f >= 0 && f < Esferas.NAMES.length ? f : 0;
    }

    private static float minutesNow() {
        Calendar now = Calendar.getInstance();
        return now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
    }

    /** Las esferas dibujadas necesitan repintarse cada minuto. */
    private static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent tick = PendingIntent.getBroadcast(c, 0, new Intent(c, RelojWidget.class).setAction(TICK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        boolean needed = false;
        for (int id : AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, RelojWidget.class)))
            needed |= face(c, id) != 0;
        if (!needed) {
            am.cancel(tick);
            return;
        }
        long next = (System.currentTimeMillis() / 60000 + 1) * 60000;
        if (android.os.Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExact(AlarmManager.RTC, next, tick);
        else am.set(AlarmManager.RTC, next, tick);
    }

    private static RemoteViews still(Context c, int id) {
        int face = face(c, id);
        RemoteViews v = new RemoteViews(c.getPackageName(), RelojArte.LAYOUTS[tone(c, id)]);
        if (face == 0) {
            v.setViewVisibility(R.id.reloj_vivo, View.VISIBLE);
            v.setViewVisibility(R.id.reloj_anim, View.GONE);
        } else {
            v.setViewVisibility(R.id.reloj_vivo, View.GONE);
            v.setViewVisibility(R.id.reloj_anim, View.VISIBLE);
            v.setImageViewBitmap(R.id.reloj_anim, picture(c, id, SIZE));
        }
        Intent tap = new Intent(c, RelojWidget.class).setAction(TAP)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        v.setOnClickPendingIntent(R.id.reloj_raiz,
            PendingIntent.getBroadcast(c, id, tap, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, RelojWidget.class))) m.updateAppWidget(id, still(c, id));
        schedule(c);
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, still(c, id));
        schedule(c);
    }

    /** La hora actual con la esfera elegida. */
    private static Bitmap picture(Context c, int id, int size) {
        Calendar now = Calendar.getInstance();
        float min = now.get(Calendar.MINUTE) * 6f;
        float hour = (now.get(Calendar.HOUR) + now.get(Calendar.MINUTE) / 60f) * 30f;
        return new RelojArte(c, face(c, id), tone(c, id), size).frame(hour, min, 0, null, null, 0, false, minutesNow());
    }

    /** Imagen para el menu de la app. */
    public static Bitmap picture(Context c, int size) { return picture(c, 0, size); }

    @Override public void onReceive(final Context context, Intent intent) {
        String action = intent.getAction();
        if (TICK.equals(action) || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            if (!moving) refresh(context);
            return;
        }
        if (!TAP.equals(action)) {
            super.onReceive(context, intent);
            return;
        }
        final int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (moving) return;
        moving = true;
        final Context c = context.getApplicationContext();
        final BroadcastReceiver.PendingResult result = goAsync();
        new Thread() {
            @Override public void run() {
                try {
                    play(c, id);
                } catch (Exception e) {
                    android.util.Log.w("Reloj", e);
                } finally {
                    AppWidgetManager.getInstance(c).updateAppWidget(id, still(c, id));
                    moving = false;
                    result.finish();
                }
            }
        }.start();
    }

    private void show(Context c, int id, Bitmap b) {
        RemoteViews v = still(c, id);
        v.setImageViewBitmap(R.id.reloj_anim, b);
        v.setViewVisibility(R.id.reloj_anim, View.VISIBLE);
        v.setViewVisibility(R.id.reloj_vivo, View.INVISIBLE);
        AppWidgetManager.getInstance(c).updateAppWidget(id, v);
    }

    private static float smooth(float x) { return x * x * (3 - 2 * x); }

    private void play(Context c, int id) {
        RelojArte art = new RelojArte(c, face(c, id), tone(c, id), SIZE);
        Calendar now = Calendar.getInstance();
        float min0 = now.get(Calendar.MINUTE) * 6f;
        float hour0 = (now.get(Calendar.HOUR) + now.get(Calendar.MINUTE) / 60f) * 30f;

        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        AlarmManager.AlarmClockInfo next = am.getNextAlarmClock();
        if (next == null) {
            show(c, id, art.frame(hour0, min0, 0, com.blackbearblan.widgets.T.t("SIN ALARMA"), null, 1, RelojArte.above(hour0, min0), minutesNow()));
            SystemClock.sleep(2200);
            return;
        }
        Calendar at = Calendar.getInstance();
        at.setTimeInMillis(next.getTriggerTime());
        String time = DateFormat.getTimeFormat(c).format(at.getTime());
        float min1 = at.get(Calendar.MINUTE) * 6f;
        float hour1 = (at.get(Calendar.HOUR) + at.get(Calendar.MINUTE) / 60f) * 30f;

        // siempre hacia delante; el minutero da unas vueltas para que se note la carrera
        float hourWay = (hour1 - hour0 + 360) % 360;
        float minWay = (min1 - min0 + 360) % 360 + 360 * Math.max(1, Math.min(3, (int) (hourWay / 30)));

        boolean up = RelojArte.above(hour1, min1);
        float from = minutesNow();
        float way = (at.get(Calendar.HOUR_OF_DAY) * 60 + at.get(Calendar.MINUTE) - from + 1440) % 1440;
        for (int i = 1; i <= STEPS; i++) {
            float t = smooth(i / (float) STEPS);
            float speed = 4 * t * (1 - t);
            show(c, id, art.frame(hour0 + hourWay * t, min0 + minWay * t, 200 * speed, com.blackbearblan.widgets.T.en() ? "ALARM" : "ALARMA", time,
                Math.min(1, i / (STEPS * .6f)), up, from + way * t));
            SystemClock.sleep(45);
        }
        show(c, id, art.frame(hour1, min1, 0, com.blackbearblan.widgets.T.en() ? "ALARM" : "ALARMA", time, 1, up, from + way));
        SystemClock.sleep(3000);
    }
}

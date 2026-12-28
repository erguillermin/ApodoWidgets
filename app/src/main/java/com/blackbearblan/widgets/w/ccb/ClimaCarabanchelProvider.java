package com.blackbearblan.widgets.w.ccb;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import org.json.JSONArray;
import org.json.JSONObject;

/** Clima por horas: tres burbujas que se alargan al tocarlas. */
public class ClimaCarabanchelProvider extends AppWidgetProvider {
    private static final String ACTION_TOGGLE = "com.blackbearblan.widgets.w.ccb.TOGGLE";
    private static final String PREFS = "clima_carabanchel_prefs";
    private static final int STEPS = 14;
    private static volatile boolean moving;

    @Override public void onUpdate(Context context, AppWidgetManager m, int[] ids) {
        final Context c = context.getApplicationContext();
        render(c, state(c) ? 1 : 0);
        final PendingResult pending = goAsync();
        new Thread() {
            @Override public void run() {
                if (load(c)) render(c, state(c) ? 1 : 0);
                if (pending != null) pending.finish();
            }
        }.start();
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        render(c, state(c) ? 1 : 0);
    }

    @Override public void onReceive(Context context, Intent intent) {
        if (!ACTION_TOGGLE.equals(intent.getAction())) {
            super.onReceive(context, intent);
            return;
        }
        if (moving) return;
        moving = true;
        final Context c = context.getApplicationContext();
        final boolean open = !state(c);
        c.getSharedPreferences(PREFS, 0).edit().putBoolean("open", open).apply();
        final PendingResult pending = goAsync();
        new Thread() {
            @Override public void run() {
                try {
                    for (int i = 1; i <= STEPS; i++) {
                        float x = i / (float) STEPS, t = x * x * (3 - 2 * x);
                        render(c, open ? t : 1 - t);
                        SystemClock.sleep(16);
                    }
                    if (load(c)) render(c, open ? 1 : 0);
                } finally {
                    moving = false;
                    if (pending != null) pending.finish();
                }
            }
        }.start();
    }

    private static boolean state(Context c) { return c.getSharedPreferences(PREFS, 0).getBoolean("open", false); }

    /** Pide el tiempo si lo guardado tiene mas de media hora. */
    private static boolean load(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREFS, 0);
        String where = Lugar.city();
        if (where.equals(p.getString("city", "")) && System.currentTimeMillis() - p.getLong("at", 0) < 30 * 60000L)
            return false;
        try {
            String url = Lugar.url("https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0"
                + "&current=temperature_2m,weather_code&hourly=temperature_2m,weather_code"
                + "&daily=temperature_2m_max,temperature_2m_min&forecast_days=2&timezone=auto");
            String data = Medios.text(url);
            new JSONObject(data).getJSONObject("current");
            p.edit().putString("data", data).putString("city", where).putLong("at", System.currentTimeMillis()).apply();
            return true;
        } catch (Exception e) {
            android.util.Log.w("Burbujas", e);
            return false;
        }
    }

    private static void render(Context c, float t) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, ClimaCarabanchelProvider.class));
        String now = "--\u00b0", range = com.blackbearblan.widgets.T.t("Sin datos todav\u00eda");
        int code = -1;
        String[] hours = new String[0], temps = new String[0];
        int[] codes = new int[0];
        try {
            JSONObject o = new JSONObject(c.getSharedPreferences(PREFS, 0).getString("data", ""));
            JSONObject current = o.getJSONObject("current"), daily = o.getJSONObject("daily"),
                hourly = o.getJSONObject("hourly");
            now = Math.round(current.getDouble("temperature_2m")) + "\u00b0";
            code = current.getInt("weather_code");
            range = com.blackbearblan.widgets.T.t("M\u00e1x ") + Math.round(daily.getJSONArray("temperature_2m_max").getDouble(0)) + com.blackbearblan.widgets.T.t("\u00b0 \u00b7 M\u00edn ")
                + Math.round(daily.getJSONArray("temperature_2m_min").getDouble(0)) + "\u00b0";
            JSONArray time = hourly.getJSONArray("time");
            // la hora de ahora en ese sitio, tal como la da el servicio
            String from = current.getString("time").substring(0, 13);
            int start = 0;
            while (start < time.length() - 7 && !time.getString(start).startsWith(from)) start++;
            hours = new String[6];
            temps = new String[6];
            codes = new int[6];
            for (int i = 0; i < 6; i++) {
                int at = start + 1 + i;
                hours[i] = time.getString(at).substring(11, 16);
                temps[i] = Math.round(hourly.getJSONArray("temperature_2m").getDouble(at)) + "\u00b0";
                codes[i] = hourly.getJSONArray("weather_code").getInt(at);
            }
        } catch (Exception ignored) {
            hours = new String[0];
        }
        float u = c.getResources().getDisplayMetrics().density;
        Intent toggle = new Intent(c, ClimaCarabanchelProvider.class).setAction(ACTION_TOGGLE);
        for (int id : ids) {
            Bundle size = m.getAppWidgetOptions(id);
            int wide = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            int high = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            float w = (wide < 100 ? 300 : wide) * u, h = (high < 80 ? 170 : high) * u;
            float shrink = Math.min(1, (t > 0 && t < 1 ? 600f : 900f) / w);
            Bitmap image = BurbujasArt.draw(Math.round(w * shrink), Math.round(h * shrink), u * shrink, t,
                Lugar.city(), now, code, range, hours, temps, codes);
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ccb_widget_clima_carabanchel);
            v.setImageViewBitmap(R.id.burbujas, image);
            v.setOnClickPendingIntent(R.id.widget_clima_root,
                PendingIntent.getBroadcast(c, 803, toggle, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            Style.u(m, id, v);
        }
    }
}

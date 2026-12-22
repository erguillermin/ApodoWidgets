package com.blackbearblan.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.*;
import com.blackbearblan.widgets.R;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;

/** Base: curva de temperatura de hoy; al tocar, el punto avanza hasta la hora actual. */
public abstract class CurveWidget extends AppWidgetProvider {
    static final String TAP = "com.blackbearblan.widgets.TAP";
    static final String URL_API = "https://api.open-meteo.com/v1/forecast?latitude=40.382&longitude=-3.720"
        + "&current=temperature_2m,weather_code&hourly=temperature_2m"
        + "&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset&timezone=Europe%2FMadrid&forecast_days=4";

    protected abstract int layout();
    protected abstract int curveId();
    protected abstract int rootId();
    protected abstract void texts(RemoteViews v, JSONObject data) throws Exception;

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (TAP.equals(i.getAction())) run(c);
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { run(c); }

    private void run(final Context c) {
        final AppWidgetManager m = AppWidgetManager.getInstance(c);
        final int[] ids = m.getAppWidgetIds(new ComponentName(c, getClass()));
        final PendingResult pending = goAsync();
        new Thread(new Runnable() { public void run() {
            try {
                SharedPreferences p = c.getSharedPreferences("curve", 0);
                String json = p.getString("json", null);
                if (json == null || System.currentTimeMillis() - p.getLong("at", 0) > 1800000) {
                    try {
                        json = download();
                        p.edit().putString("json", json).putLong("at", System.currentTimeMillis()).apply();
                    } catch (Exception e) { /* sin red: usa los ultimos datos */ }
                }
                RemoteViews v = new RemoteViews(c.getPackageName(), layout());
                Intent tap = new Intent(c, CurveWidget.this.getClass()).setAction(TAP);
                v.setOnClickPendingIntent(rootId(), PendingIntent.getBroadcast(c, 0, tap,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
                if (json == null) { m.updateAppWidget(ids, v); return; }
                JSONObject data = new JSONObject(json);
                texts(v, data);
                JSONArray hours = data.getJSONObject("hourly").getJSONArray("temperature_2m");
                Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Europe/Madrid"));
                float end = (now.get(Calendar.HOUR_OF_DAY) + now.get(Calendar.MINUTE) / 60f) / 23f;
                end = Math.min(1f, end);
                v.setImageViewBitmap(curveId(), draw(hours, 0));
                m.updateAppWidget(ids, v);
                for (int f = 1; f <= 16; f++) {
                    float t = f / 16f;
                    RemoteViews frame = new RemoteViews(c.getPackageName(), layout());
                    frame.setImageViewBitmap(curveId(), draw(hours, end * (1 - (1 - t) * (1 - t) * (1 - t))));
                    m.partiallyUpdateAppWidget(ids, frame);
                    Thread.sleep(35);
                }
            } catch (Exception e) {
                android.util.Log.w("CurveWidget", e);
            } finally {
                pending.finish();
            }
        }}).start();
    }

    private static String download() throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(URL_API).openConnection();
        h.setConnectTimeout(3000);
        h.setReadTimeout(3000);
        BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream()));
        String s = r.readLine();
        r.close();
        return s;
    }

    static Bitmap draw(JSONArray t, float pos) throws Exception {
        int w = 420, h = 130, n = 24;
        float min = 99, max = -99;
        for (int i = 0; i < n; i++) {
            min = Math.min(min, (float) t.getDouble(i));
            max = Math.max(max, (float) t.getDouble(i));
        }
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Path path = new Path();
        float px = 0, py = 0;
        for (int x = 0; x <= 200; x++) {
            float at = x / 200f * (n - 1);
            int i = Math.min(n - 2, (int) at);
            float value = (float) (t.getDouble(i) + (t.getDouble(i + 1) - t.getDouble(i)) * (at - i));
            float cx = 14 + x / 200f * (w - 28);
            float cy = 24 + (1 - (value - min) / Math.max(1f, max - min)) * (h - 48);
            if (x == 0) path.moveTo(cx, cy); else path.lineTo(cx, cy);
            if (x <= Math.round(pos * 200)) { px = cx; py = cy; }
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3);
        p.setColor(0xFFD9C84A);
        c.drawPath(path, p);
        p.setStrokeWidth(1.5f);
        p.setColor(0x55FFFFFF);
        c.drawLine(px, py, px, h - 6, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x44FFF3A0);
        c.drawCircle(px, py, 14, p);
        p.setColor(0xFFFFF8D0);
        c.drawCircle(px, py, 7, p);
        return b;
    }

    protected static String temp(JSONObject d) throws Exception {
        return Math.round(d.getJSONObject("current").getDouble("temperature_2m")) + "°";
    }
    protected static String sky(JSONObject d) throws Exception {
        int k = d.getJSONObject("current").getInt("weather_code");
        return k == 0 ? "Despejado" : k <= 3 ? "Nubes" : k <= 48 ? "Niebla" : k <= 67 ? "Lluvia"
            : k <= 77 ? "Nieve" : k <= 82 ? "Chubascos" : "Tormenta";
    }
    protected static String daily(JSONObject d, String key, int i) throws Exception {
        return d.getJSONObject("daily").getJSONArray(key).getString(i);
    }
}

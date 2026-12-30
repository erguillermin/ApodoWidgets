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
        + "&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset&timezone=Europe%2FMadrid&past_days=1&forecast_days=4";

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
                String json = p.getString("json2", null);
                if (json == null || System.currentTimeMillis() - p.getLong("at", 0) > 1800000) {
                    try {
                        json = download();
                        p.edit().putString("json2", json).putLong("at", System.currentTimeMillis()).apply();
                    } catch (Exception e) { /* sin red: usa los ultimos datos */ }
                }
                RemoteViews v = new RemoteViews(c.getPackageName(), layout());
                Intent tap = new Intent(c, CurveWidget.this.getClass()).setAction(TAP);
                v.setOnClickPendingIntent(rootId(), PendingIntent.getBroadcast(c, 0, tap,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
                if (json == null) { com.blackbearblan.widgets.Style.u(m, ids, v); return; }
                JSONObject data = new JSONObject(json);
                texts(v, data);
                JSONArray all = data.getJSONObject("hourly").getJSONArray("temperature_2m");
                Calendar now = Calendar.getInstance(TimeZone.getDefault());
                // ventana de 24 h centrada en la hora actual
                int from = 24 + now.get(Calendar.HOUR_OF_DAY) - 12;
                JSONArray hours = new JSONArray();
                for (int i = from; i <= from + 24; i++) hours.put(all.getDouble(i));
                float end = (12 + now.get(Calendar.MINUTE) / 60f) / 24f;
                v.setImageViewBitmap(curveId(), com.blackbearblan.widgets.Tinta.b(c, getClass(), draw(hours, 0)));
                com.blackbearblan.widgets.Style.u(m, ids, v);
                for (int f = 1; f <= 20; f++) {
                    float t = f / 20f;
                    RemoteViews frame = new RemoteViews(c.getPackageName(), layout());
                    frame.setImageViewBitmap(curveId(), com.blackbearblan.widgets.Tinta.b(c, getClass(), draw(hours, end * (1 - (1 - t) * (1 - t) * (1 - t)))));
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

    static String download() throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(URL_API)).openConnection();
        h.setConnectTimeout(3000);
        h.setReadTimeout(3000);
        BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream()));
        String s = r.readLine();
        r.close();
        return s;
    }

    static Bitmap draw(JSONArray t, float pos) throws Exception {
        int w = 420, h = 140, n = t.length();
        float min = 99, max = -99;
        for (int i = 0; i < n; i++) {
            min = Math.min(min, (float) t.getDouble(i));
            max = Math.max(max, (float) t.getDouble(i));
        }
        float[] x = new float[n], y = new float[n];
        for (int i = 0; i < n; i++) {
            x[i] = 16 + i * (w - 32f) / (n - 1);
            y[i] = 20 + (1 - ((float) t.getDouble(i) - min) / Math.max(1f, max - min)) * (h - 56);
        }
        Path line = new Path();
        line.moveTo(x[0], y[0]);
        for (int i = 1; i < n; i++) {
            float mx = (x[i - 1] + x[i]) / 2;
            line.cubicTo(mx, y[i - 1], mx, y[i], x[i], y[i]);
        }
        Path area = new Path(line);
        area.lineTo(x[n - 1], h);
        area.lineTo(x[0], h);
        area.close();
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, h, 0x99FF7A3D, 0x00FF7A3D, Shader.TileMode.CLAMP));
        c.drawPath(area, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4.5f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xFFFF8A4C);
        c.drawPath(line, p);
        // punto exactamente sobre la curva
        PathMeasure m = new PathMeasure(line, false);
        float target = x[0] + pos * (x[n - 1] - x[0]);
        float lo = 0, hi = m.getLength();
        float[] at = new float[2];
        for (int i = 0; i < 24; i++) {
            float mid = (lo + hi) / 2;
            m.getPosTan(mid, at, null);
            if (at[0] < target) lo = mid; else hi = mid;
        }
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x44FF8A4C);
        c.drawCircle(at[0], at[1], 16, p);
        p.setColor(0x99FF8A4C);
        c.drawCircle(at[0], at[1], 10, p);
        p.setColor(0xFFFFFFFF);
        c.drawCircle(at[0], at[1], 5.5f, p);
        return b;
    }

    protected static String temp(JSONObject d) throws Exception {
        return Math.round(d.getJSONObject("current").getDouble("temperature_2m")) + "°";
    }
    protected static String sky(JSONObject d) throws Exception {
        int k = d.getJSONObject("current").getInt("weather_code");
        return k == 0 ? com.blackbearblan.widgets.T.t("Despejado") : k <= 3 ? com.blackbearblan.widgets.T.t("Nubes") : k <= 48 ? com.blackbearblan.widgets.T.t("Niebla") : k <= 67 ? com.blackbearblan.widgets.T.t("Lluvia")
            : k <= 77 ? com.blackbearblan.widgets.T.t("Nieve") : k <= 82 ? com.blackbearblan.widgets.T.t("Chubascos") : com.blackbearblan.widgets.T.t("Tormenta");
    }
    protected static String daily(JSONObject d, String key, int i) throws Exception {
        return d.getJSONObject("daily").getJSONArray(key).getString(i + 1); // 0 = hoy
    }
}

package com.blackbearblan.widgets.w.med;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.io.*;
import java.net.*;
import org.json.*;

/** Medidor de temperatura por horas: toca una hora, o el medidor para deslizar con el dedo. */
public class MedidorWidget extends AppWidgetProvider {
    private static final String PICK = "com.blackbearblan.widgets.w.med.PICK";
    private static final int[] SLOTS = {R.id.med_h0, R.id.med_h1, R.id.med_h2, R.id.med_h3, R.id.med_h4, R.id.med_h5, R.id.med_h6, R.id.med_h7};

    @Override public void onUpdate(final Context c, final AppWidgetManager m, final int[] ids) {
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    fetch(c);
                    prefs(c).edit().putInt("hour", 0).apply();
                    show(c, m, ids, 0);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    @Override public void onReceive(final Context c, final Intent intent) {
        super.onReceive(c, intent);
        if (!PICK.equals(intent.getAction())) return;
        final AppWidgetManager m = AppWidgetManager.getInstance(c);
        final int[] ids = m.getAppWidgetIds(new ComponentName(c, MedidorWidget.class));
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    if (System.currentTimeMillis() - prefs(c).getLong("at", 0) > 3600000L) fetch(c);
                    int count = count(c);
                    if (count == 0) { show(c, m, ids, 0); return; }
                    int from = Math.min(prefs(c).getInt("hour", 0), count - 1);
                    int to = Math.min(intent.getIntExtra("hour", 0), count - 1);
                    prefs(c).edit().putInt("hour", to).apply();
                    for (int i = 1; i < 10 && from != to; i++) {
                        float t = i / 10f, ease = 1 - (1 - t) * (1 - t) * (1 - t);
                        RemoteViews frame = new RemoteViews(c.getPackageName(), R.layout.med_widget);
                        frame.setImageViewBitmap(R.id.med_image, draw(c, from + (to - from) * ease, false));
                        m.partiallyUpdateAppWidget(ids, frame);
                        Thread.sleep(35);
                    }
                    show(c, m, ids, to);
                } catch (InterruptedException ignored) {
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    static int count(Context c) {
        if (!Lugar.prefs(c).contains("lat")) return 0;
        try {
            return new JSONArray(prefs(c).getString("temps", "[]")).length();
        } catch (JSONException e) {
            return 0;
        }
    }

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("medidor", 0); }

    /** Guarda las 24 horas siguientes a la actual. */
    static boolean fetch(Context c) {
        try {
            HttpURLConnection h = (HttpURLConnection) new URL(Lugar.url("https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0"
                + "&current=temperature_2m&hourly=temperature_2m&forecast_days=2&timezone=auto")).openConnection();
            h.setConnectTimeout(4000);
            h.setReadTimeout(4000);
            BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
            StringBuilder s = new StringBuilder();
            for (String line; (line = r.readLine()) != null; ) s.append(line);
            r.close();
            JSONObject json = new JSONObject(s.toString());
            JSONObject current = json.getJSONObject("current"), hourly = json.getJSONObject("hourly");
            JSONArray times = hourly.getJSONArray("time"), all = hourly.getJSONArray("temperature_2m");
            String now = current.getString("time").substring(0, 13);
            int start = 0;
            while (start < times.length() - 1 && !times.getString(start).startsWith(now)) start++;
            JSONArray temps = new JSONArray(), hours = new JSONArray();
            for (int i = start; i < times.length() && i < start + 24; i++) {
                temps.put(i == start ? current.getDouble("temperature_2m") : all.getDouble(i));
                hours.put(times.getString(i).substring(11, 16));
            }
            prefs(c).edit().putString("temps", temps.toString()).putString("hours", hours.toString())
                .putLong("at", System.currentTimeMillis()).apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static void show(Context c, AppWidgetManager m, int[] ids, int hour) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.med_widget);
        boolean dark = com.blackbearblan.widgets.Style.dark(c, MedidorWidget.class.getName());
        v.setImageViewBitmap(R.id.med_image, draw(c, hour, false));
        v.setOnClickPendingIntent(R.id.med_image, PendingIntent.getActivity(c, 92,
            new Intent(c, MedidorActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        int count = count(c);
        for (int i = 0; i < SLOTS.length; i++) {
            int slot = i * 3;
            v.setTextViewText(SLOTS[i], slot < count ? (slot == 0 ? com.blackbearblan.widgets.T.t("Ahora") : hourName(c, slot)) : "");
            v.setTextColor(SLOTS[i], hour >= slot && hour < slot + 3 ? (dark ? 0xFF141416 : 0xFFFFFFFF) : dark ? 0xFF5A5A60 : 0xFF77777D);
            v.setOnClickPendingIntent(SLOTS[i], PendingIntent.getBroadcast(c, 100 + i,
                new Intent(c, MedidorWidget.class).setAction(PICK).putExtra("hour", slot),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        Style.u(m, ids, v);
    }

    private static String hourName(Context c, int hour) {
        try {
            return new JSONArray(prefs(c).getString("hours", "[]")).getString(hour).substring(0, 2) + "h";
        } catch (JSONException e) {
            return "";
        }
    }

    /** Posicion horizontal de una hora dentro del dibujo de 720 puntos de ancho. */
    private static float place(float hour) { return 38 + (hour + 1.5f) / 24f * 644; }

    static float hourAt(float x) { return (x - 38) / 644f * 24 - 1.5f; }

    private static void text(Canvas canvas, Paint p, String s, float x, float y, float size, int color, Paint.Align align) {
        p.setShader(null);
        p.clearShadowLayer();
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        canvas.drawText(s, x, y, p);
    }

    /** Dibuja el medidor en la hora indicada (puede ser intermedia mientras se desliza). */
    static Bitmap draw(Context c, float position, boolean withHours) {
        Bitmap bitmap = Bitmap.createBitmap(720, 432, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean dark = !withHours && com.blackbearblan.widgets.Style.dark(c, MedidorWidget.class.getName());
        int ink = dark ? 0xFF141416 : 0xFFF4F4F5, off = dark ? 0xFF82828A : 0xFF3A3A3D;
        int count = count(c);
        float value = 0, now = 0, min = 0, max = 0;
        int hour = 0;
        if (count > 0) {
            try {
                JSONArray temps = new JSONArray(prefs(c).getString("temps", "[]"));
                position = Math.max(0, Math.min(position, count - 1));
                hour = Math.round(position);
                int left = (int) position, right = Math.min(left + 1, count - 1);
                value = (float) (temps.getDouble(left) + (temps.getDouble(right) - temps.getDouble(left)) * (position - left));
                now = min = max = (float) temps.getDouble(0);
                for (int i = 1; i < count; i++) {
                    min = Math.min(min, (float) temps.getDouble(i));
                    max = Math.max(max, (float) temps.getDouble(i));
                }
            } catch (JSONException ignored) {}
        }

        int accent = value < 8 ? 0xFF38BDF8 : value < 22 ? 0xFF10D17A : value < 30 ? 0xFFFF9500 : 0xFFF5284B;
        text(canvas, p, Lugar.city(), 38, 62, 30, ink, Paint.Align.LEFT);
        text(canvas, p, count == 0 ? "" : hour == 0 ? com.blackbearblan.widgets.T.t("Ahora") : hourName(c, hour), 682, 62, 30, dark ? 0xFF5A5A60 : 0xFF7C7C80, Paint.Align.RIGHT);

        float x = count > 0 ? place(position) : -100;
        for (int i = 0; i < 48; i++) {
            float bar = 38 + (i + 0.5f) * 644 / 48;
            boolean filled = bar <= x + 4;
            float near = Math.max(0, 1 - Math.abs(x - bar) / (filled ? 120f : 75f));
            float height = 26 + (filled ? 50 : 28) * near * near;
            p.setColor(filled ? (accent & 0x00FFFFFF) | ((int) (110 + 145 * near) << 24) : off);
            canvas.drawRoundRect(new RectF(bar - 2.5f, 252 - height, bar + 2.5f, 252), 2.5f, 2.5f, p);
        }

        if (count == 0) {
            text(canvas, p, com.blackbearblan.widgets.T.t("Sin datos. Toca para actualizar"), 38, 388, 28, dark ? 0xFF5A5A60 : 0xFF8A8A8F, Paint.Align.LEFT);
            return bitmap;
        }
        float bubble = Math.max(55, Math.min(665, x));
        p.setColor(accent);
        p.setShadowLayer(26, 0, 4, (accent & 0x00FFFFFF) | 0xAA000000);
        canvas.drawRoundRect(new RectF(bubble - 43, 106, bubble + 43, 158), 26, 26, p);
        p.setFakeBoldText(true);
        text(canvas, p, Math.round(value) + "\u00b0", bubble + 3, 143, 31, 0xFF0B0B0C, Paint.Align.CENTER);
        p.setFakeBoldText(false);

        if (withHours)
            for (int slot = 0; slot < count; slot += 3)
                text(canvas, p, slot == 0 ? com.blackbearblan.widgets.T.t("Ahora") : hourName(c, slot), place(slot), 298, 22,
                    hour >= slot && hour < slot + 3 ? 0xFFFFFFFF : 0xFF77777D, Paint.Align.CENTER);

        int diff = Math.round(value) - Math.round(now);
        String line = hour == 0 ? com.blackbearblan.widgets.T.t("M\u00edn ") + Math.round(min) + com.blackbearblan.widgets.T.t("\u00b0 y m\u00e1x ") + Math.round(max) + com.blackbearblan.widgets.T.t("\u00b0 en 24 horas")
            : diff == 0 ? com.blackbearblan.widgets.T.t("Igual que ahora") : Math.abs(diff) + "\u00b0 " + (diff > 0 ? com.blackbearblan.widgets.T.t("m\u00e1s") : "menos") + com.blackbearblan.widgets.T.t(" que ahora");
        text(canvas, p, line, 38, 388, 28, dark ? 0xFF5A5A60 : 0xFF8A8A8F, Paint.Align.LEFT);
        return bitmap;
    }
}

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

/** Medidor con capsula de informacion: cada toque avanza una hora y la burbuja se desliza. */
public class MedidorClasicoWidget extends AppWidgetProvider {
    private static final String NEXT = "com.blackbearblan.widgets.w.med.CLASSIC_NEXT";

    @Override public void onUpdate(final Context c, final AppWidgetManager m, final int[] ids) {
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    fetch(c);
                    prefs(c).edit().putInt("classic", 0).apply();
                    show(c, m, ids, 0);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    @Override public void onReceive(final Context c, Intent intent) {
        super.onReceive(c, intent);
        if (!NEXT.equals(intent.getAction())) return;
        final AppWidgetManager m = AppWidgetManager.getInstance(c);
        final int[] ids = m.getAppWidgetIds(new ComponentName(c, MedidorClasicoWidget.class));
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    // datos viejos o ausentes: se piden de nuevo y se vuelve a "ahora"
                    if (System.currentTimeMillis() - prefs(c).getLong("at", 0) > 3600000L && fetch(c)) {
                        prefs(c).edit().putInt("classic", 0).apply();
                        show(c, m, ids, 0);
                        return;
                    }
                    String data = prefs(c).getString("temps", "");
                    if (data.isEmpty()) { show(c, m, ids, 0); return; }
                    JSONArray temps = new JSONArray(data);
                    int from = prefs(c).getInt("classic", 0) % temps.length();
                    int to = (from + 1) % temps.length();
                    prefs(c).edit().putInt("classic", to).apply();
                    float a = (float) temps.getDouble(from), b = (float) temps.getDouble(to);
                    for (int i = 1; i < 10; i++) {
                        float t = i / 10f, ease = 1 - (1 - t) * (1 - t) * (1 - t);
                        RemoteViews frame = new RemoteViews(c.getPackageName(), R.layout.med_clasico);
                        frame.setImageViewBitmap(R.id.med_image, draw(c, to, a + (b - a) * ease));
                        m.partiallyUpdateAppWidget(ids, frame);
                        Thread.sleep(35);
                    }
                    show(c, m, ids, to);
                } catch (JSONException | InterruptedException ignored) {
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("medidor", 0); }

    /** Guarda las 24 horas siguientes a la actual. */
    private static boolean fetch(Context c) {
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

    private static void show(Context c, AppWidgetManager m, int[] ids, int hour) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.med_clasico);
        v.setImageViewBitmap(R.id.med_image, draw(c, hour, null));
        v.setOnClickPendingIntent(R.id.med_root, PendingIntent.getBroadcast(c, 93,
            new Intent(c, MedidorClasicoWidget.class).setAction(NEXT),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        v.setOnClickPendingIntent(R.id.med_info, PendingIntent.getActivity(c, 94,
            new Intent(c, InfoActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        // el boton "Informacion" tambien tiene que verse sobre fondo claro
        boolean dark = com.blackbearblan.widgets.Style.dark(c, MedidorClasicoWidget.class.getName());
        v.setTextColor(R.id.med_info, dark ? 0xFF141416 : 0xFFF4F4F5);
        v.setInt(R.id.med_info, "setBackgroundResource", dark ? R.drawable.med_capsule_oscura : R.drawable.med_capsule);
        Style.u(m, ids, v);
    }

    private static void text(Canvas canvas, Paint p, String s, float x, float y, float size, int color, Paint.Align align) {
        p.setShader(null);
        p.clearShadowLayer();
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        canvas.drawText(s, x, y, p);
    }

    /** Dibuja el medidor; "moving" es la temperatura intermedia durante el desplazamiento. */
    private static Bitmap draw(Context c, int hour, Float moving) {
        Bitmap bitmap = Bitmap.createBitmap(720, 432, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean dark = com.blackbearblan.widgets.Style.dark(c, MedidorClasicoWidget.class.getName());
        int ink = dark ? 0xFF141416 : 0xFFF4F4F5, off = dark ? 0xFF82828A : 0xFF3A3A3D;
        float value = 0, now = 0, low = 0, high = 30, min = 0, max = 0;
        String label = "";
        boolean ok = false;
        try {
            JSONArray temps = new JSONArray(prefs(c).getString("temps", "[]"));
            if (temps.length() > 0 && Lugar.prefs(c).contains("lat")) {
                hour %= temps.length();
                now = (float) temps.getDouble(0);
                value = moving != null ? moving : (float) temps.getDouble(hour);
                min = max = now;
                for (int i = 1; i < temps.length(); i++) {
                    min = Math.min(min, (float) temps.getDouble(i));
                    max = Math.max(max, (float) temps.getDouble(i));
                }
                low = (float) Math.floor(min) - 3;
                high = (float) Math.ceil(max) + 3;
                label = hour == 0 ? com.blackbearblan.widgets.T.t("Ahora") : new JSONArray(prefs(c).getString("hours", "[]")).getString(hour);
                ok = true;
            }
        } catch (JSONException ignored) {}

        int accent = value < 8 ? 0xFF38BDF8 : value < 22 ? 0xFF10D17A : value < 30 ? 0xFFFF9500 : 0xFFF5284B;
        text(canvas, p, Lugar.city(), 38, 62, 30, ink, Paint.Align.LEFT);
        text(canvas, p, label, 682, 62, 30, dark ? 0xFF5A5A60 : 0xFF7C7C80, Paint.Align.RIGHT);

        int bars = 42;
        float step = 644f / (bars - 1);
        float position = ok ? (value - low) / (high - low) * (bars - 1) : -100;
        for (int i = 0; i < bars; i++) {
            float x = 38 + i * step;
            boolean filled = i <= position;
            float near = Math.max(0, 1 - Math.abs(position - i) / (filled ? 8f : 5f));
            float height = 26 + (filled ? 50 : 28) * near * near;
            p.setColor(filled ? (accent & 0x00FFFFFF) | ((int) (110 + 145 * near) << 24) : off);
            canvas.drawRoundRect(new RectF(x - 2.5f, 252 - height, x + 2.5f, 252), 2.5f, 2.5f, p);
        }

        if (ok) {
            float x = 38 + position * step;
            p.setColor(accent);
            p.setShadowLayer(26, 0, 4, (accent & 0x00FFFFFF) | 0xAA000000);
            canvas.drawRoundRect(new RectF(x - 43, 106, x + 43, 158), 26, 26, p);
            p.setFakeBoldText(true);
            text(canvas, p, Math.round(value) + "\u00b0", x + 3, 143, 31, 0xFF0B0B0C, Paint.Align.CENTER);
            p.setFakeBoldText(false);

            // rombo: la temperatura de ahora
            float mark = 38 + (now - low) / (high - low) * 644;
            p.setColor(ink);
            Path diamond = new Path();
            diamond.moveTo(mark, 261);
            diamond.lineTo(mark + 8, 269);
            diamond.lineTo(mark, 277);
            diamond.lineTo(mark - 8, 269);
            diamond.close();
            canvas.drawPath(diamond, p);

            text(canvas, p, Math.round(low) + "\u00b0", 38, 320, 24, dark ? 0xFF5A5A60 : 0xFF6B6B70, Paint.Align.LEFT);
            text(canvas, p, Math.round(high) + "\u00b0", 682, 320, 24, dark ? 0xFF5A5A60 : 0xFF6B6B70, Paint.Align.RIGHT);
            int diff = Math.round(value) - Math.round(now);
            String line = hour == 0 ? com.blackbearblan.widgets.T.t("M\u00edn ") + Math.round(min) + com.blackbearblan.widgets.T.t("\u00b0 y m\u00e1x ") + Math.round(max) + com.blackbearblan.widgets.T.t("\u00b0 en 24 horas")
                : diff == 0 ? com.blackbearblan.widgets.T.t("Igual que ahora") : Math.abs(diff) + "\u00b0 " + (diff > 0 ? com.blackbearblan.widgets.T.t("m\u00e1s") : "menos") + com.blackbearblan.widgets.T.t(" que ahora");
            text(canvas, p, line, 38, 388, 28, dark ? 0xFF5A5A60 : 0xFF8A8A8F, Paint.Align.LEFT);
        } else {
            text(canvas, p, com.blackbearblan.widgets.T.t("Sin datos. Toca para actualizar"), 38, 388, 28, dark ? 0xFF5A5A60 : 0xFF8A8A8F, Paint.Align.LEFT);
        }
        return bitmap;
    }
}

package com.blackbearblan.widgets.w.cg;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.blackbearblan.widgets.Lugar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.Locale;

/** Datos y piezas de dibujo de la tarjeta del tiempo: casillas, cifras de puntos y barras. */
final class TarjetaClima {
    private TarjetaClima() {}

    private static final String API = "https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0"
        + "&current=temperature_2m,surface_pressure,relative_humidity_2m,wind_speed_10m"
        + "&hourly=temperature_2m,precipitation_probability"
        + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max&timezone=auto&forecast_days=7";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("tarjeta_clima", 0); }

    static boolean old(Context c) { return System.currentTimeMillis() - prefs(c).getLong("at", 0) > 15 * 60000L; }

    /** Descarga; hay que llamarlo fuera del hilo principal. */
    static boolean load(Context c) {
        try {
            HttpURLConnection http = (HttpURLConnection) new URL(Lugar.url(API)).openConnection();
            http.setConnectTimeout(5000);
            http.setReadTimeout(7000);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = http.getInputStream()) {
                byte[] buffer = new byte[4096];
                for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            } finally {
                http.disconnect();
            }
            String body = out.toString("UTF-8");
            new JSONObject(body).getJSONObject("current");
            prefs(c).edit().putString("json", body).putLong("at", System.currentTimeMillis()).apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static final class Info {
        boolean ready;
        String city = "";
        int temp, humidity, wind, pressure, hour, today;
        int[] hours = new int[24], rain = new int[24];
        int[] max = new int[7], min = new int[7], wet = new int[7], gust = new int[7];
        String[] days = new String[7];
    }

    static Info read(Context c, String city) {
        Info s = new Info();
        s.city = city;
        s.hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        s.today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        try {
            JSONObject all = new JSONObject(prefs(c).getString("json", ""));
            JSONObject now = all.getJSONObject("current"), hourly = all.getJSONObject("hourly"), daily = all.getJSONObject("daily");
            s.temp = (int) Math.round(now.getDouble("temperature_2m"));
            s.humidity = now.optInt("relative_humidity_2m");
            s.wind = (int) Math.round(now.optDouble("wind_speed_10m", 0));
            s.pressure = (int) Math.round(now.optDouble("surface_pressure", 0));
            fill(s.hours, hourly.getJSONArray("temperature_2m"));
            fill(s.rain, hourly.getJSONArray("precipitation_probability"));
            fill(s.max, daily.getJSONArray("temperature_2m_max"));
            fill(s.min, daily.getJSONArray("temperature_2m_min"));
            fill(s.wet, daily.getJSONArray("precipitation_probability_max"));
            fill(s.gust, daily.getJSONArray("wind_speed_10m_max"));
            for (int i = 0; i < 7; i++) s.days[i] = daily.getJSONArray("time").getString(i);
            s.ready = true;
        } catch (Exception ignored) {
            // todavia no hay datos
        }
        return s;
    }

    private static void fill(int[] into, JSONArray from) {
        for (int i = 0; i < into.length && i < from.length(); i++) into[i] = (int) Math.round(from.optDouble(i, 0));
    }

    /** Datos de muestra para el menu. */
    static Info sample() {
        Info s = new Info();
        s.ready = true;
        s.city = "Madrid";
        s.temp = 9;
        s.humidity = 71;
        s.wind = 8;
        s.pressure = 953;
        s.hour = 12;
        int[] day = {8, 7, 7, 6, 5, 4, 4, 3, 3, 4, 6, 8, 9, 11, 13, 14, 15, 15, 14, 12, 11, 10, 9, 8};
        System.arraycopy(day, 0, s.hours, 0, 24);
        for (int i = 0; i < 24; i++) s.rain[i] = i > 12 ? 10 : 0;
        for (int i = 0; i < 7; i++) {
            s.max[i] = 15 - i % 3;
            s.min[i] = 3 + i % 2;
            s.wet[i] = 10;
            s.gust[i] = 12;
        }
        return s;
    }

    // ---- dibujo ----

    static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** Cifras de 5 por 7 puntos; cada numero es una fila, el bit de arriba es la izquierda. */
    private static final String KEYS = "0123456789-\u00b0/.%";
    private static final int[][] DOTS = {
        {14, 17, 19, 21, 25, 17, 14}, {4, 12, 4, 4, 4, 4, 14}, {14, 17, 1, 2, 4, 8, 31}, {31, 2, 4, 2, 1, 17, 14},
        {2, 6, 10, 18, 31, 2, 2}, {31, 16, 30, 1, 1, 17, 14}, {6, 8, 16, 30, 17, 17, 14}, {31, 1, 2, 4, 8, 8, 8},
        {14, 17, 17, 14, 17, 17, 14}, {14, 17, 17, 15, 1, 2, 12}, {0, 0, 0, 14, 0, 0, 0}, {12, 18, 18, 12, 0, 0, 0},
        {0, 1, 2, 4, 8, 16, 0}, {0, 0, 0, 0, 0, 12, 12}, {24, 25, 2, 4, 8, 19, 3},
    };

    /** true: numeros digitales de puntos; false: con la misma letra que los textos. */
    static boolean dots = true;

    /** Escribe un numero; devuelve el ancho. y es la linea de abajo. */
    static float digits(Canvas c, String text, float x, float y, float tall, int color) {
        if (!dots) return text(c, text, x, y, tall * 1.36f, color, false, Paint.Align.LEFT);
        float cell = tall / 7f, at = x;
        p.setColor(color);
        for (int i = 0; i < text.length(); i++) {
            int which = KEYS.indexOf(text.charAt(i));
            if (which < 0) {
                at += cell * 3;
                continue;
            }
            if (c != null)
                for (int row = 0; row < 7; row++)
                    for (int col = 0; col < 5; col++)
                        if ((DOTS[which][row] & 16 >> col) != 0) {
                            float l = at + col * cell, t = y - tall + row * cell;
                            c.drawRect(l, t, l + cell * .86f, t + cell * .86f, p);
                        }
            at += cell * 6;
        }
        return at - x;
    }

    static float text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align) {
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        if (c != null) c.drawText(s, x, y, p);
        return p.measureText(s);
    }

    static void round(Canvas c, RectF r, float radius, int color) {
        p.setColor(color);
        c.drawRoundRect(r, radius, radius, p);
    }

    static int alpha(int color, float a) { return color & 0xFFFFFF | Math.round((color >>> 24) * a) << 24; }

    /** Casilla con su nombre arriba y el numero de puntos abajo. */
    static void tile(Canvas c, RectF r, String label, String value, String unit, float k, int ink, float tall) {
        round(c, r, 14 * k, alpha(ink, .08f));
        text(c, label, r.left + 14 * k, r.top + 22 * k, 12 * k, alpha(ink, .55f), false, Paint.Align.LEFT);
        float room = r.width() - 28 * k - text(null, unit, 0, 0, 11 * k, ink, false, Paint.Align.LEFT) - 4 * k;
        float size = Math.min(tall, room / Math.max(1f, digits(null, value, 0, 0, 7, ink) / 7f));
        float used = digits(c, value, r.left + 14 * k, r.bottom - 14 * k, size, ink);
        text(c, unit, r.left + 14 * k + used + 2 * k, r.bottom - 14 * k, 11 * k, alpha(ink, .5f), false, Paint.Align.LEFT);
    }

    /** Barras con degradado; la elegida lleva una linea y un cartel con el dato. */
    static void bars(Canvas c, RectF r, int[] values, String[] labels, int selected, String when, float k, int ink) {
        round(c, r, 14 * k, alpha(ink, .08f));
        int n = values.length;
        int low = values[0], top = values[0];
        for (int v : values) {
            low = Math.min(low, v);
            top = Math.max(top, v);
        }
        float left = r.left + 12 * k, right = r.right - 12 * k, floor = r.bottom - 22 * k, ceiling = r.top + 58 * k;
        float step = (right - left) / n, wide = Math.min(step * .66f, 34 * k);
        for (int i = 0; i < n; i++) {
            float x = left + step * (i + .5f);
            float part = top == low ? .6f : .18f + .82f * (values[i] - low) / (top - low);
            RectF bar = new RectF(x - wide / 2, floor - (floor - ceiling) * part, x + wide / 2, floor);
            p.setColor(0xFF000000);
            p.setShader(new LinearGradient(0, bar.top, 0, bar.bottom, alpha(ink, i == selected ? .95f : .5f), alpha(ink, .1f), Shader.TileMode.CLAMP));
            c.drawRoundRect(bar, 5 * k, 5 * k, p);
            p.setShader(null);
            text(c, labels[i], x, r.bottom - 7 * k, 10 * k, alpha(ink, i == selected ? 1 : .5f), i == selected, Paint.Align.CENTER);
        }
        // el cartel encima de la barra elegida
        float x = left + step * (selected + .5f);
        String value = values[selected] + "\u00b0";
        float box = Math.max(text(null, when, 0, 0, 11 * k, ink, false, Paint.Align.LEFT), digits(null, value, 0, 0, 18 * k, ink)) + 16 * k;
        float from = Math.max(r.left + 6 * k, Math.min(r.right - 6 * k - box, x - box / 2));
        RectF tip = new RectF(from, r.top + 8 * k, from + box, r.top + 52 * k);
        p.setColor(alpha(ink, .45f));
        c.drawRect(x - .6f * k, tip.bottom, x + .6f * k, floor, p);
        round(c, tip, 6 * k, alpha(ink, .14f));
        text(c, when, tip.left + 8 * k, tip.top + 15 * k, 11 * k, alpha(ink, .65f), false, Paint.Align.LEFT);
        digits(c, value, tip.left + 8 * k, tip.bottom - 7 * k, 18 * k, ink);
    }

    static String hourLabel(int i) { return String.format(Locale.US, "%02d", i * 3); }

    /** El boton de ampliar: dos flechas en diagonal. */
    static void expand(Canvas c, float x, float y, float k, int ink) {
        p.setColor(alpha(ink, .12f));
        c.drawCircle(x, y, 17 * k, p);
        p.setColor(ink);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.8f * k);
        p.setStrokeCap(Paint.Cap.ROUND);
        float a = 2 * k, b = 7 * k;
        c.drawLine(x + a, y - a, x + b, y - b, p);
        c.drawLine(x + b, y - b, x + 2.5f * k, y - b, p);
        c.drawLine(x + b, y - b, x + b, y - 2.5f * k, p);
        c.drawLine(x - a, y + a, x - b, y + b, p);
        c.drawLine(x - b, y + b, x - 2.5f * k, y + b, p);
        c.drawLine(x - b, y + b, x - b, y + 2.5f * k, p);
        p.setStyle(Paint.Style.FILL);
    }

    /** El widget entero. */
    static Bitmap widget(int w, int h, float k, Info s, boolean en, boolean dark, int opacity) {
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        // texto negro sobre fondo claro, o blanco sobre fondo oscuro
        int ink = dark ? 0xFF14161A : 0xFFFFFFFF;
        round(c, new RectF(0, 0, w, h), 28 * k, (dark ? 0x00EDEFF2 : 0x0025272B) | Math.round(255 * opacity / 100f) << 24);
        float side = 12 * k, gap = 8 * k;
        text(c, s.city, side + 6 * k, 33 * k, 18 * k, ink, true, Paint.Align.LEFT);
        expand(c, w - side - 17 * k, 27 * k, k, ink);
        float top = 52 * k, rows = h - top - side;
        float tile = Math.min(86 * k, (rows - 2 * gap) * .27f);
        float half = (w - 2 * side - gap) / 2;
        String[] names = {en ? "Temperature" : "Temperatura", en ? "High / Low" : "M\u00e1x / M\u00edn", en ? "Pressure" : "Presi\u00f3n", en ? "Rain" : "Lluvia"};
        String[] values = s.ready ? new String[] {s.temp + "\u00b0", s.max[0] + "/" + s.min[0] + "\u00b0", String.valueOf(s.pressure), String.valueOf(s.rain[s.hour])}
            : new String[] {"--", "--", "--", "--"};
        String[] units = {"", "", "hPa", "%"};
        for (int i = 0; i < 4; i++) {
            float x = side + (i % 2) * (half + gap), y = top + (i / 2) * (tile + gap);
            tile(c, new RectF(x, y, x + half, y + tile), names[i], values[i], units[i], k, ink, Math.min(26 * k, tile - 40 * k));
        }
        RectF chart = new RectF(side, top + 2 * (tile + gap), w - side, h - side);
        int[] three = new int[8];
        String[] labels = new String[8];
        for (int i = 0; i < 8; i++) {
            three[i] = s.hours[i * 3];
            labels[i] = hourLabel(i);
        }
        int now = s.hour / 3;
        if (s.ready) {
            three[now] = s.temp;
            bars(c, chart, three, labels, now, en ? "Now" : "Ahora", k, ink);
        } else {
            round(c, chart, 14 * k, alpha(ink, .08f));
            text(c, en ? "Loading\u2026" : "Cargando\u2026", chart.centerX(), chart.centerY(), 13 * k, alpha(ink, .6f), false, Paint.Align.CENTER);
        }
        return b;
    }
}

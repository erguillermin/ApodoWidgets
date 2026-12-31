package com.blackbearblan.widgets.w.buzon;

import android.content.Context;
import android.graphics.*;
import com.blackbearblan.widgets.Lugar;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/** La ventana azul del tiempo: un punto de luz dibuja la temperatura del dia y las cifras ruedan. */
final class Tiempo {
    private static final String API = "https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0"
        + "&current=temperature_2m,weather_code&hourly=temperature_2m"
        + "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1";

    float temp, max, min;
    int code;
    long at;
    float[] hours;
    boolean located = true;

    /** Lo ultimo guardado; si tiene mas de media hora, se vuelve a pedir. */
    static Tiempo load(Context c, boolean net) {
        Tiempo t = new Tiempo();
        String url = Lugar.url(API);
        if (!url.startsWith("http")) {
            t.located = false;
            return t;
        }
        String json = Buzon.prefs(c).getString("wx", null);
        long at = Buzon.prefs(c).getLong("wxAt", 0);
        boolean same = url.equals(Buzon.prefs(c).getString("wxUrl", ""));
        if (net && (json == null || !same || System.currentTimeMillis() - at > 1800000)) {
            try {
                HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
                h.setConnectTimeout(2500);
                h.setReadTimeout(2500);
                InputStream in = h.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] part = new byte[4096];
                for (int n; (n = in.read(part)) > 0; ) out.write(part, 0, n);
                in.close();
                json = out.toString("UTF-8");
                at = System.currentTimeMillis();
                Buzon.prefs(c).edit().putString("wx", json).putLong("wxAt", at).putString("wxUrl", url).apply();
            } catch (Exception e) {
                if (!same) json = null;
            }
        }
        if (json == null || !net && !same) return t;
        try {
            JSONObject all = new JSONObject(json);
            t.temp = (float) all.getJSONObject("current").getDouble("temperature_2m");
            t.code = all.getJSONObject("current").getInt("weather_code");
            t.max = (float) all.getJSONObject("daily").getJSONArray("temperature_2m_max").getDouble(0);
            t.min = (float) all.getJSONObject("daily").getJSONArray("temperature_2m_min").getDouble(0);
            JSONArray h = all.getJSONObject("hourly").getJSONArray("temperature_2m");
            t.hours = new float[Math.min(24, h.length())];
            for (int i = 0; i < t.hours.length; i++) t.hours[i] = (float) h.getDouble(i);
            t.at = at;
        } catch (Exception e) {
            t.hours = null;
        }
        return t;
    }

    private static String sky(int code) {
        if (code == 0) return Buzon.s("Despejado", "Clear");
        if (code <= 3) return Buzon.s("Nubes", "Cloudy");
        if (code <= 48) return Buzon.s("Niebla", "Fog");
        if (code <= 67 || code >= 80 && code <= 82) return Buzon.s("Lluvia", "Rain");
        if (code <= 86) return Buzon.s("Nieve", "Snow");
        return Buzon.s("Tormenta", "Storm");
    }

    /** Medidas en dp; "time" va de 0 (vacia) a 1 (terminada). */
    void draw(Canvas c, float w, float h, float time) {
        RectF all = new RectF(0, 0, w, h);
        Paint p = Buzon.fill(0xFF02091A);
        c.drawRoundRect(all, 32, 32, p);
        p.setShader(new RadialGradient(w, 0, Math.max(w, h) * .65f, 0xFF083069, 0x00083069, Shader.TileMode.CLAMP));
        c.drawRoundRect(all, 32, 32, p);
        p.setShader(new LinearGradient(0, h * .72f, 0, h, new int[] {0x001E46BE, 0x661E46BE, 0xFF5AAAFF},
            new float[] {0, .55f, 1}, Shader.TileMode.CLAMP));
        c.drawRoundRect(all, 32, 32, p);
        c.drawRoundRect(new RectF(.5f, .5f, w - .5f, h - .5f), 32, 32, Buzon.pen(0x665096FF, 1));

        Paint back = Buzon.pen(0xFFBECDE6, 1.8f);
        c.drawLine(24, 26, 18, 32, back);
        c.drawLine(18, 32, 24, 38, back);
        String when = !located || hours == null ? Buzon.s("El tiempo", "Weather")
            : Buzon.s("Actualizado hace ", "Updated ") + Math.max(0, (System.currentTimeMillis() - at) / 60000)
                + Buzon.s(" min", " min ago");
        Buzon.text(c, when, 34, 36, 11.5f, 0xFFA5B4D2, "sans-serif", Paint.Align.LEFT);

        if (!located || hours == null) {
            String first = !located ? Buzon.s("Toca aqu\u00ed y elige", "Tap here and choose") : Buzon.s("Sin conexi\u00f3n.", "No connection.");
            String second = !located ? Buzon.s("tu ubicaci\u00f3n", "your location") : Buzon.s("Vuelve a probar", "Try again");
            Buzon.text(c, first, w / 2, h / 2, 17, 0xFFDCE4F8, "sans-serif-light", Paint.Align.CENTER);
            Buzon.text(c, second, w / 2, h / 2 + 24, 17, 0xFFDCE4F8, "sans-serif-light", Paint.Align.CENTER);
            return;
        }

        String city = Lugar.city();
        if (city.length() > 14) city = city.substring(0, 13) + "\u2026";
        Paint measure = new Paint();
        measure.setTextSize(11.5f);
        float wide = measure.measureText(city) + 22;
        c.drawRoundRect(new RectF(w - 16 - wide, 21, w - 16, 43), 10, 10, Buzon.fill(0x16FFFFFF));
        Buzon.text(c, city, w - 16 - wide / 2, 36, 11.5f, 0xFFC8D4EE, "sans-serif", Paint.Align.CENTER);

        // la curva de las temperaturas de hoy
        float low = hours[0], high = hours[0];
        for (float v : hours) {
            low = Math.min(low, v);
            high = Math.max(high, v);
        }
        float span = Math.max(1, high - low), top = h * .2f, bottom = h * .52f;
        Path curve = new Path();
        float px = 26, py = bottom - (hours[0] - low) / span * (bottom - top);
        curve.moveTo(px, py);
        for (int i = 1; i < hours.length; i++) {
            float x = 26 + (w - 46) * i / (hours.length - 1), y = bottom - (hours[i] - low) / span * (bottom - top);
            float middle = (px + x) / 2;
            curve.cubicTo(middle, py, middle, y, x, y);
            px = x;
            py = y;
        }
        float draw = Math.max(0, Math.min(1, (time - .1f) / .75f));
        draw = draw * draw * (3 - 2 * draw);
        PathMeasure along = new PathMeasure(curve, false);
        Path shown = new Path();
        along.getSegment(0, along.getLength() * draw, shown, true);
        Paint line = Buzon.pen(0xFF000000, 8);
        line.setShader(new LinearGradient(26, 0, w * .6f, 0, 0x103C8CFF, 0x553C8CFF, Shader.TileMode.CLAMP));
        c.drawPath(shown, line);
        line.setStrokeWidth(2.4f);
        line.setShader(new LinearGradient(26, 0, w * .6f, 0, 0x335FA0FF, 0xFF5FA0FF, Shader.TileMode.CLAMP));
        c.drawPath(shown, line);
        float[] dot = new float[2];
        along.getPosTan(along.getLength() * draw, dot, null);
        Paint glow = Buzon.fill(0xFF000000);
        glow.setShader(new RadialGradient(dot[0], dot[1], 17, 0xEE4696FF, 0x004696FF, Shader.TileMode.CLAMP));
        c.drawCircle(dot[0], dot[1], 17, glow);
        c.drawCircle(dot[0], dot[1], 6, Buzon.fill(0xFF96CDFF));

        Buzon.text(c, Buzon.s("Temperatura ahora", "Temperature now"), w / 2, h * .63f, 13.5f, 0xFFD2DCF0, "sans-serif", Paint.Align.CENTER);
        roll(c, w / 2, h * .63f + 62, Math.round(temp), Math.max(0, Math.min(1, (time - .05f) / .85f)));
        Buzon.text(c, Buzon.s("M\u00e1x ", "High ") + Math.round(max) + "\u00b0  \u00b7  " + Buzon.s("M\u00edn ", "Low ")
            + Math.round(min) + "\u00b0  \u00b7  " + sky(code), w / 2, h * .63f + 86, 11.5f, 0xFFAFBEDE, "sans-serif", Paint.Align.CENTER);
    }

    /** Las cifras de la temperatura, girando como un contador hasta su numero. */
    private static void roll(Canvas c, float centre, float base, int value, float time) {
        float t = 1 - (1 - time) * (1 - time) * (1 - time);
        String digits = String.valueOf(Math.abs(value));
        Paint p = Buzon.fill(0xFFFFFFFF);
        p.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        p.setTextSize(58);
        float cell = p.measureText("0"), sign = value < 0 ? p.measureText("-") : 0;
        float x = centre - (cell * digits.length() + sign + p.measureText("\u00b0")) / 2;
        if (value < 0) {
            c.drawText("-", x, base, p);
            x += sign;
        }
        for (int i = 0; i < digits.length(); i++) {
            float spin = ((2 + i) * 10 + digits.charAt(i) - '0') * t, part = spin - (int) spin;
            c.save();
            c.clipRect(x, base - 46, x + cell, base + 6);
            c.drawText(String.valueOf((int) spin % 10), x, base - part * 56, p);
            c.drawText(String.valueOf(((int) spin + 1) % 10), x, base + 56 - part * 56, p);
            c.restore();
            x += cell;
        }
        c.drawText("\u00b0", x, base, p);
    }

}

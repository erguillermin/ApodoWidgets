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
    /** Segundos que dura la animacion. */
    static final float DURATION = 2.5f;
    // recorrido de la bola: en cada segundo, que parte de la linea lleva
    private static final float[] TIMES = {0.25f, 0.30f, 0.35f, 0.40f, 0.45f, 0.50f, 0.55f, 0.60f, 0.65f, 0.70f, 0.75f, 0.80f, 0.85f, 0.90f, 0.95f, 1.00f, 1.05f, 1.10f, 1.15f, 1.20f, 1.25f, 1.30f, 1.35f, 1.40f, 1.45f, 1.50f, 1.55f, 1.60f, 1.65f, 1.70f, 1.75f, 1.80f, 1.85f, 1.90f, 1.95f, 2.00f, 2.05f, 2.10f, 2.15f, 2.20f, 2.25f, 2.30f, 2.35f, 2.40f};
    private static final float[] PART = {0.000f, 0.002f, 0.006f, 0.014f, 0.025f, 0.037f, 0.054f, 0.073f, 0.097f, 0.127f, 0.160f, 0.200f, 0.247f, 0.302f, 0.359f, 0.414f, 0.470f, 0.524f, 0.574f, 0.622f, 0.662f, 0.701f, 0.736f, 0.767f, 0.795f, 0.820f, 0.842f, 0.864f, 0.882f, 0.899f, 0.913f, 0.929f, 0.940f, 0.949f, 0.959f, 0.968f, 0.974f, 0.981f, 0.986f, 0.990f, 0.993f, 0.996f, 0.998f, 1.000f};
    private static final String API = "https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0"
        + "&current=temperature_2m,weather_code&hourly=temperature_2m"
        + "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&past_days=1&forecast_days=1";

    float temp, max, min;
    int code;
    long at;
    float[] hours;
    /** La casilla de la hora actual; las 24 primeras son las de ayer. */
    int now;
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
            t.max = (float) all.getJSONObject("daily").getJSONArray("temperature_2m_max").getDouble(1);
            t.min = (float) all.getJSONObject("daily").getJSONArray("temperature_2m_min").getDouble(1);
            JSONArray h = all.getJSONObject("hourly").getJSONArray("temperature_2m");
            t.hours = new float[h.length()];
            t.now = 24 + Integer.parseInt(all.getJSONObject("current").getString("time").substring(11, 13));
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

    /** Medidas en dp; "time" son los segundos desde que se abre. */
    void draw(Canvas c, float w, float h, float time) {
        RectF all = new RectF(0, 0, w, h);
        Paint p = Buzon.fill(0xFF010A16);
        c.drawRoundRect(all, 32, 32, p);
        p.setShader(new RadialGradient(w * .84f, 0, h * .6f, 0xFF15407F, 0x0015407F, Shader.TileMode.CLAMP));
        c.drawRoundRect(all, 32, 32, p);
        p.setShader(new LinearGradient(0, 0, w, 0, new int[] {0xCC173666, 0x00173666, 0x001D4070, 0xEE1D4070},
            new float[] {0, .07f, .92f, 1}, Shader.TileMode.CLAMP));
        c.drawRoundRect(all, 32, 32, p);
        p.setShader(new LinearGradient(0, h * .85f, 0, h, new int[] {0x000F2058, 0xFF0F2058, 0xFF1D3D9A, 0xFF3C69CD, 0xFF6CB0FF},
            new float[] {0, .34f, .55f, .76f, 1}, Shader.TileMode.CLAMP));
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

        line(c, w, h, time);

        Buzon.text(c, Buzon.s("Temperatura ahora", "Temperature now"), w / 2, h * .65f, 13.5f, 0xFFD2DCF0, "sans-serif", Paint.Align.CENTER);
        roll(c, w / 2, h * .65f + 63, Math.round(temp), Math.max(0, Math.min(1, (time - .25f) / 1.85f)));
        Buzon.text(c, Buzon.s("M\u00e1x ", "High ") + Math.round(max) + "\u00b0  \u00b7  " + Buzon.s("M\u00edn ", "Low ")
            + Math.round(min) + "\u00b0  \u00b7  " + sky(code), w / 2, h * .65f + 86, 11.5f, 0xFFAFBEDE, "sans-serif", Paint.Align.CENTER);
    }

    /** El recorrido de las ultimas 24 horas, suave, que acaba en la temperatura de ahora. */
    private Path curve(float w, float h) {
        // un punto cada tres horas, promediando las vecinas; el ultimo es el de ahora, exacto
        float[] value = new float[9];
        for (int i = 0; i < 8; i++) {
            int at = now - 24 + i * 3;
            value[i] = (hours[Math.max(0, at - 1)] + 2 * hours[Math.max(0, at)] + hours[at + 1]) / 4;
        }
        value[8] = temp;
        float low = value[0], high = value[0];
        for (float v : value) {
            low = Math.min(low, v);
            high = Math.max(high, v);
        }
        // con menos de 4 grados de diferencia la linea no se exagera
        float span = Math.max(4, high - low), middle = (low + high) / 2;
        float[] x = new float[9], y = new float[9], slope = new float[9];
        for (int i = 0; i < 9; i++) {
            x[i] = (.11f + .853f * i / 8) * w;
            y[i] = (.38f - (value[i] - middle) / span * .30f) * h;
        }
        for (int i = 1; i < 8; i++) {
            float before = y[i] - y[i - 1], after = y[i + 1] - y[i];
            slope[i] = before * after <= 0 ? 0 : 2 * before * after / (before + after);
        }
        slope[8] = (y[8] - y[7]) / 2;
        // la bola entra desde el borde izquierdo, como en el video
        Path path = new Path();
        path.moveTo(.048f * w, y[0] + .05f * h);
        path.cubicTo(.068f * w, y[0] + .035f * h, .09f * w, y[0], x[0], y[0]);
        float third = (x[1] - x[0]) / 3;
        for (int i = 0; i < 8; i++)
            path.cubicTo(x[i] + third, y[i] + slope[i] / 3, x[i + 1] - third, y[i + 1] - slope[i + 1] / 3, x[i + 1], y[i + 1]);
        return path;
    }

    /** La bola de luz recorre la linea y la va dejando dibujada, al ritmo del video. */
    private void line(Canvas c, float w, float h, float time) {
        if (time < TIMES[0]) return;
        float part = 1;
        for (int i = 1; i < TIMES.length; i++)
            if (time < TIMES[i]) {
                part = PART[i - 1] + (PART[i] - PART[i - 1]) * Math.max(0, time - TIMES[i - 1]) / (TIMES[i] - TIMES[i - 1]);
                break;
            }
        PathMeasure along = new PathMeasure(curve(w, h), false);
        float reached = along.getLength() * part;
        Path shown = new Path();
        along.getSegment(0, reached, shown, true);
        // apagada al empezar, clara en la cima y otra vez suave al final
        int[] tones = {0x007DB8FF, 0x1A7DB8FF, 0x407DB8FF, 0x8C7DB8FF, 0xFF82C0FF, 0xDD6AA6F0, 0x996AA0EE, 0x555C8CD8, 0x44477CD0};
        float[] at = {.10f, .15f, .26f, .38f, .55f, .65f, .76f, .87f, .96f};
        LinearGradient colour = new LinearGradient(0, 0, w, 0, tones, at, Shader.TileMode.CLAMP);
        Paint soft = Buzon.pen(0xFF000000, 7);
        soft.setShader(colour);
        soft.setAlpha(36);
        c.drawPath(shown, soft);
        Paint line = Buzon.pen(0xFF000000, 3);
        line.setShader(colour);
        c.drawPath(shown, line);
        float[] dot = new float[2];
        along.getPosTan(reached, dot, null);
        Paint glow = Buzon.fill(0xFF000000);
        glow.setShader(new RadialGradient(dot[0], dot[1], 17, 0x993C8CFF, 0x003C8CFF, Shader.TileMode.CLAMP));
        c.drawCircle(dot[0], dot[1], 17, glow);
        Paint ball = Buzon.fill(0xFF000000);
        ball.setShader(new RadialGradient(dot[0], dot[1], 8.5f, 0xFFA8DAFF, 0xFF5CA4F5, Shader.TileMode.CLAMP));
        c.drawCircle(dot[0], dot[1], 8.5f, ball);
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

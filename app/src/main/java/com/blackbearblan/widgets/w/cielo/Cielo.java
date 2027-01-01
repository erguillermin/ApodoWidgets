package com.blackbearblan.widgets.w.cielo;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.T;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

/** El tiempo de ahora y la tarjeta negra con la ciudad, las temperaturas y como esta el cielo. */
final class Cielo {
    private static final String API = "https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0"
        + "&current=temperature_2m,weather_code,is_day"
        + "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1";

    float temp, max, min;
    int code;
    boolean day = true, located = true, known;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("cielo", 0); }

    /** Opacidad del fondo negro: 0 transparente, 255 negro del todo. */
    static int alpha(Context c) { return prefs(c).getInt("alpha", 255); }

    int opacity = 255;

    /** Si los dibujos se mueven siempre. */
    static boolean moving(Context c) { return prefs(c).getBoolean("moving", true); }

    static String s(String es, String en) { return T.en() ? en : es; }

    /** Lo ultimo guardado; con "net", si tiene mas de 20 minutos, se vuelve a pedir. */
    static Cielo load(Context c, boolean net) {
        Cielo t = new Cielo();
        t.opacity = alpha(c);
        String url = Lugar.url(API);
        if (!url.startsWith("http")) {
            t.located = false;
            return t;
        }
        String json = prefs(c).getString("wx", null);
        long at = prefs(c).getLong("wxAt", 0);
        boolean same = url.equals(prefs(c).getString("wxUrl", ""));
        if (net && (json == null || !same || System.currentTimeMillis() - at > 1200000)) {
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
                same = true;
                prefs(c).edit().putString("wx", json).putLong("wxAt", System.currentTimeMillis())
                    .putString("wxUrl", url).apply();
            } catch (Exception e) {
                android.util.Log.w("Cielo", e);
            }
        }
        if (json == null || !same) return t;
        try {
            JSONObject all = new JSONObject(json), now = all.getJSONObject("current"), today = all.getJSONObject("daily");
            t.temp = (float) now.getDouble("temperature_2m");
            t.code = now.getInt("weather_code");
            t.day = now.optInt("is_day", 1) == 1;
            t.max = (float) today.getJSONArray("temperature_2m_max").getDouble(0);
            t.min = (float) today.getJSONArray("temperature_2m_min").getDouble(0);
            t.known = true;
        } catch (Exception e) {
            android.util.Log.w("Cielo", e);
        }
        return t;
    }

    /** Un tiempo inventado para la vista previa de la galeria. */
    static Cielo sample() {
        Cielo t = new Cielo();
        t.temp = 21;
        t.max = 23;
        t.min = 12;
        t.code = 2;
        t.known = true;
        return t;
    }

    int kind() { return known ? CieloArt.kind(code, day) : CieloArt.CLOUDY; }

    private static String name(int kind) {
        switch (kind) {
            case CieloArt.SUN: return s("Despejado", "Clear");
            case CieloArt.MOON: return s("Noche despejada", "Clear night");
            case CieloArt.SUN_CLOUD: return s("Sol y nubes", "Partly cloudy");
            case CieloArt.MOON_CLOUD: return s("Noche con nubes", "Cloudy night");
            case CieloArt.CLOUDY: return s("Nublado", "Overcast");
            case CieloArt.FOG: return s("Niebla", "Fog");
            case CieloArt.DRIZZLE: return s("Llovizna", "Drizzle");
            case CieloArt.RAIN: return s("Lluvia", "Rain");
            case CieloArt.SLEET: return s("Aguanieve", "Sleet");
            case CieloArt.SNOW: return s("Nieve", "Snow");
            case CieloArt.STORM: return s("Tormenta", "Storm");
            default: return s("Granizo", "Hail");
        }
    }

    private static int color(int kind) {
        if (kind == CieloArt.SUN || kind == CieloArt.SUN_CLOUD || kind == CieloArt.STORM) return 0xFFE4945C;
        if (kind == CieloArt.MOON || kind == CieloArt.MOON_CLOUD) return 0xFF8CAAF0;
        if (kind == CieloArt.CLOUDY || kind == CieloArt.FOG) return 0xFFBEC6D4;
        return 0xFF46A5FF;
    }

    private static Paint text(float size, int color, String font, Paint.Align align) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextSize(size);
        p.setColor(color);
        p.setTypeface(Typeface.create(font, Typeface.NORMAL));
        p.setTextAlign(align);
        return p;
    }

    /** La tarjeta sin el icono, que va en su propia imagen por encima. Medidas en dp. */
    void card(Canvas c, float w, float h, String city) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor((opacity << 24) | 0x060607);
        c.drawRoundRect(new RectF(0, 0, w, h), 28, 28, p);

        Paint title = text(Math.min(17, h * .055f), 0xFFE1E4EB, "sans-serif", Paint.Align.CENTER);
        String place = city.length() > 20 ? city.substring(0, 19) + "\u2026" : city;
        c.drawText(place, w / 2, h * .085f, title);
        p.setColor(0xFF969AA5);
        c.drawRect(w / 2 - 20, h * .085f + 9, w / 2 + 20, h * .085f + 10.5f, p);

        // boton de ajustes, arriba a la derecha
        float gx = w - 26, gy = h * .085f - 5;
        p.setColor(0xB4C8CDD8);
        for (int i = 0; i < 3; i++) {
            float line = gy - 6 + i * 6;
            c.drawRect(gx - 8, line - .7f, gx + 8, line + .7f, p);
            c.drawCircle(gx + (i == 1 ? 3 : -3), line, 2.3f, p);
        }

        float left = Math.max(16, w * .07f), unit = Math.min(h / 420f, w / 300f);
        float bottom = h - Math.max(16, h * .055f);
        if (!known) {
            String say = !located ? s("Toca para elegir tu ubicaci\u00f3n", "Tap to choose your location")
                : s("Sin datos. Toca para probar.", "No data. Tap to retry.");
            c.drawText(say, w / 2, bottom - 20, text(14 * unit + 1, 0xFFDCE4F8, "sans-serif-light", Paint.Align.CENTER));
            return;
        }
        int kind = kind();
        c.drawText(name(kind), left, bottom - 4, text(26 * unit, color(kind), "sans-serif-light", Paint.Align.LEFT));
        Paint small = text(18 * unit, 0xFFCDD2DC, "sans-serif-light", Paint.Align.LEFT);
        float line = bottom - 40 * unit;
        String low = "\u2193" + Math.round(min) + "\u00b0", high = "\u2191" + Math.round(max) + "\u00b0";
        c.drawText(low, left, line, small);
        float x = left + small.measureText(low) + 12 * unit;
        p.setColor(0xFF464850);
        c.drawRect(x, line - 14 * unit, x + 1, line + 1, p);
        c.drawText(high, x + 12 * unit, line, small);
        c.drawText(Math.round(temp) + "\u00b0", left - 4, line - 30 * unit,
            text(86 * unit, 0xFFF5F7FA, "sans-serif-thin", Paint.Align.LEFT));
    }
}

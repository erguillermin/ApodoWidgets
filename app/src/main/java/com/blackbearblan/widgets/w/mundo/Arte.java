package com.blackbearblan.widgets.w.mundo;

import android.graphics.*;
import org.json.JSONObject;

/** Dibuja las capsulas de Mundo Clima. Medidas en unidades de una capsula de 389 de ancho. */
public final class Arte {
    public static final float WIDE = 389, BIG = 308, SMALL = 123, GAP = 6, BUTTON = 74;
    public static final float HIGH = BIG + SMALL * 2 + GAP * 2 + BUTTON;

    /** Colores y transparencia elegidos. */
    public static final class Look {
        public int back = 0x6E565C, opacity = 55, text = 0xFFFFFF, icon = 0xFFFFFF;
        public boolean fahrenheit;
    }

    /** Lo que se muestra de un lugar. */
    public static final class Place {
        public String name = "", state = com.blackbearblan.widgets.T.t("Cargando"), time = "", wind = "-", visibility = "-", air = "-", humidity = "-";
        public double temp = Double.NaN, min = Double.NaN;
        public int code = -1;
        public boolean day = true;

        public void read(JSONObject forecast) {
            JSONObject now = forecast.optJSONObject("current");
            if (now == null) return;
            temp = now.optDouble("temperature_2m", Double.NaN);
            code = now.optInt("weather_code", -1);
            day = now.optInt("is_day", 1) == 1;
            state = words(code, day);
            double w = now.optDouble("wind_speed_10m", Double.NaN), v = now.optDouble("visibility", Double.NaN),
                h = now.optDouble("relative_humidity_2m", Double.NaN);
            if (!Double.isNaN(w)) wind = Math.round(w) + " km/h";
            if (!Double.isNaN(v)) visibility = Math.round(v / 1000) + " km";
            if (!Double.isNaN(h)) humidity = Math.round(h) + "%";
            JSONObject daily = forecast.optJSONObject("daily");
            if (daily != null && daily.optJSONArray("temperature_2m_min") != null)
                min = daily.optJSONArray("temperature_2m_min").optDouble(0, Double.NaN);
        }
    }

    static String words(int code, boolean day) {
        if (code < 0) return com.blackbearblan.widgets.T.t("Sin datos");
        if (code == 0) return day ? com.blackbearblan.widgets.T.t("Soleado") : com.blackbearblan.widgets.T.t("Despejado");
        if (code <= 2) return com.blackbearblan.widgets.T.t("Algo nublado");
        if (code == 3) return com.blackbearblan.widgets.T.t("Nublado");
        if (code == 45 || code == 48) return com.blackbearblan.widgets.T.t("Niebla");
        if (code <= 57) return com.blackbearblan.widgets.T.t("Llovizna");
        if (code <= 67 || (code >= 80 && code <= 82)) return com.blackbearblan.widgets.T.t("Lluvia");
        if (code <= 77 || code == 85 || code == 86) return com.blackbearblan.widgets.T.t("Nieve");
        return com.blackbearblan.widgets.T.t("Tormenta");
    }

    static String degrees(double celsius, Look l) {
        if (Double.isNaN(celsius)) return "--";
        return String.valueOf(Math.round(l.fahrenheit ? celsius * 9 / 5 + 32 : celsius));
    }

    private static int tone(int rgb, int alpha) { return (alpha << 24) | (rgb & 0xFFFFFF); }

    private static Paint text(Look l, float size, int alpha, String family) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(tone(l.text, alpha));
        p.setTextSize(size);
        p.setTypeface(Typeface.create(family, Typeface.NORMAL));
        return p;
    }

    private static String fit(String s, Paint p, float room) {
        if (p.measureText(s) <= room) return s;
        while (s.length() > 1 && p.measureText(s + "\u2026") > room) s = s.substring(0, s.length() - 1);
        return s.trim() + "\u2026";
    }

    private static Paint line(Look l, float width) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(tone(l.icon, 255));
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        return p;
    }

    private static void glass(Canvas c, Look l, float high, float radius) {
        int alpha = Math.round(l.opacity * 2.55f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(tone(l.back, alpha));
        RectF box = new RectF(0, 0, WIDE, high);
        c.drawRoundRect(box, radius, radius, p);
        // brillo suave de cristal desde arriba
        p.setShader(new LinearGradient(0, 0, WIDE * .35f, high, tone(0xFFFFFF, alpha / 8), 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawRoundRect(box, radius, radius, p);
        RectF rim = new RectF(.5f, .5f, WIDE - .5f, high - .5f);
        Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(1);
        edge.setColor(tone(0xFFFFFF, alpha / 6));
        c.drawRoundRect(rim, radius, radius, edge);
    }

    /** La capsula grande, la del sitio donde estas. */
    public static void big(Canvas c, Look l, Place p) {
        glass(c, l, BIG, 50);
        Paint name = text(l, 21, 255, "sans-serif-medium");
        c.drawText(fit(p.name, name, 240), 26, 45, name);
        c.drawText(p.time.isEmpty() ? p.state : p.state + "  \u2022  " + p.time, 26, 71, text(l, 15.5f, 170, "sans-serif"));
        Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        disc.setColor(tone(0xFFFFFF, 62));
        c.drawCircle(328, 61, 40, disc);

        Paint label = text(l, 15.5f, 170, "sans-serif"), value = text(l, 18, 255, "sans-serif");
        c.drawText(com.blackbearblan.widgets.T.t("Viento"), 26, 156, label);
        c.drawText(com.blackbearblan.widgets.T.t("Visibilidad"), 139, 156, label);
        c.drawText(com.blackbearblan.widgets.T.t("Calidad aire"), 26, 242, label);
        c.drawText(com.blackbearblan.widgets.T.t("Humedad"), 139, 242, label);
        c.drawText(p.wind, 50, 183, value);
        c.drawText(p.visibility, 169, 183, value);
        c.drawText(p.air, 53, 269, value);
        c.drawText(p.humidity, 163, 269, value);
        Paint ink = line(l, 1.8f);
        // viento
        c.drawLine(27, 171.5f, 40, 171.5f, ink);
        c.drawLine(27, 177, 36, 177, ink);
        c.drawLine(27, 182.5f, 39, 182.5f, ink);
        cloud(c, 149, 177, .72f, line(l, 2.4f));
        // calidad del aire
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(tone(l.icon, 255));
        c.drawCircle(29, 264, 2.6f, dot);
        c.drawCircle(36, 258, 2.6f, dot);
        c.drawCircle(43, 264, 2.6f, dot);
        // gota
        Path drop = new Path();
        drop.moveTo(147, 255);
        drop.cubicTo(149, 258, 155, 264, 154, 267);
        drop.cubicTo(153, 270.5f, 141, 270.5f, 140, 267);
        drop.cubicTo(139, 264, 145, 258, 147, 255);
        drop.close();
        c.drawPath(drop, ink);

        Paint huge = text(l, 78, 255, "sans-serif-light"), unit = text(l, 19, 255, "sans-serif-medium");
        String t = degrees(p.temp, l);
        c.drawText(t, 338 - huge.measureText(t), 271, huge);
        c.drawText(l.fahrenheit ? "\u00b0F" : "\u00b0C", 344, 229, unit);
    }

    /** Una capsula pequena: ciudad, estado, minima, icono y temperatura. */
    public static void small(Canvas c, Look l, Place p) {
        glass(c, l, SMALL, 48);
        Paint name = text(l, 20.5f, 255, "sans-serif-medium"), under = text(l, 15, 170, "sans-serif");
        c.drawText(fit(p.name, name, 138), 26, 50, name);
        c.drawText(fit(p.state, under, 138), 26, 74, under);
        c.drawText(com.blackbearblan.widgets.T.t("M\u00edn ") + degrees(p.min, l) + "\u00b0", 26, 96, under);
        icon(c, l, p.code, p.day, 192, 61);
        Paint huge = text(l, 76, 255, "sans-serif-light"), unit = text(l, 19, 255, "sans-serif-medium");
        String t = degrees(p.temp, l);
        c.drawText(t, 337 - huge.measureText(t), 89, huge);
        c.drawText(l.fahrenheit ? "\u00b0F" : "\u00b0C", 344, 47, unit);
    }

    /** El boton redondo de los cuatro puntos. */
    public static void button(Canvas c, Look l) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // el boton, un tono mas oscuro que las capsulas
        int dark = ((l.back >> 1) & 0x7F7F7F);
        p.setColor(tone(dark, Math.min(255, Math.round(l.opacity * 2.55f) + 30)));
        float x = WIDE / 2, y = 43;
        c.drawCircle(x, y, 23, p);
        p.setColor(tone(l.icon, 255));
        c.drawCircle(x, y - 7, 3, p);
        c.drawCircle(x, y + 7, 3, p);
        c.drawCircle(x - 7, y, 3, p);
        c.drawCircle(x + 7, y, 3, p);
    }

    private static void cloud(Canvas c, float x, float y, float s, Paint p) {
        Path path = new Path();
        path.moveTo(x - 9 * s, y + 8 * s);
        path.cubicTo(x - 17 * s, y + 8 * s, x - 17 * s, y - 4 * s, x - 8 * s, y - 3 * s);
        path.cubicTo(x - 7 * s, y - 13 * s, x + 8 * s, y - 13 * s, x + 9 * s, y - 2 * s);
        path.cubicTo(x + 17 * s, y - 3 * s, x + 17 * s, y + 8 * s, x + 9 * s, y + 8 * s);
        path.close();
        c.drawPath(path, p);
    }

    private static void sun(Canvas c, float x, float y, float r, Paint p) {
        c.drawCircle(x, y, r, p);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
            c.drawLine(x + dx * r * 1.55f, y + dy * r * 1.55f, x + dx * r * 2.05f, y + dy * r * 2.05f, p);
        }
    }

    private static void moon(Canvas c, float x, float y, float r, Paint p) {
        Path path = new Path();
        path.moveTo(x + r * .2f, y - r);
        path.cubicTo(x - r * 1.5f, y - r * .9f, x - r * 1.3f, y + r * 1.2f, x + r * .2f, y + r);
        path.cubicTo(x + r * .7f, y + r * .9f, x + r, y + r * .6f, x + r * 1.1f, y + r * .3f);
        path.cubicTo(x - r * .2f, y + r * .6f, x - r * .5f, y - r * .5f, x + r * .2f, y - r);
        path.close();
        c.drawPath(path, p);
    }

    /** Icono de linea del estado del cielo. */
    static void icon(Canvas c, Look l, int code, boolean day, float x, float y) {
        Paint p = line(l, 2.2f);
        if (code < 0) return;
        if (code == 0) {
            if (day) sun(c, x, y, 8, p); else moon(c, x, y, 13, p);
        } else if (code <= 2) {
            if (day) sun(c, x + 8, y - 9, 5, p); else moon(c, x + 9, y - 10, 8, p);
            cloud(c, x - 2, y + 4, 1, p);
        } else if (code == 3) {
            cloud(c, x, y, 1.15f, p);
        } else if (code == 45 || code == 48) {
            cloud(c, x, y - 6, 1, p);
            c.drawLine(x - 13, y + 9, x + 13, y + 9, p);
            c.drawLine(x - 9, y + 15, x + 9, y + 15, p);
        } else {
            cloud(c, x, y - 5, 1.05f, p);
            if (code >= 95) {
                Path bolt = new Path();
                bolt.moveTo(x + 2, y + 6);
                bolt.lineTo(x - 4, y + 13);
                bolt.lineTo(x + 2, y + 13);
                bolt.lineTo(x - 2, y + 20);
                c.drawPath(bolt, p);
            } else if ((code >= 71 && code <= 77) || code == 85 || code == 86) {
                Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
                dot.setColor(tone(l.icon, 255));
                for (int i = -1; i <= 1; i++) c.drawCircle(x + i * 9, y + (i == 0 ? 17 : 11), 2.2f, dot);
            } else {
                for (int i = -1; i <= 1; i++) c.drawLine(x + i * 9 + 1, y + 9, x + i * 9 - 3, y + 17, p);
            }
        }
    }
}

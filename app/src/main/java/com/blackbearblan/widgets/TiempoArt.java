package com.blackbearblan.widgets;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/** El dibujo de "Clima en pila" (linea, grafica y calidad del aire) y del termometro. */
public final class TiempoArt {
    private TiempoArt() {}

    public static final int ORANGE = 0xFFFF6B35, BLUE = 0xFF2CC4FA;

    public static final class Day {
        public String name, sky;
        public int code, temp, max, min, wind;
        public boolean now;
    }

    private static Paint paint() { return new Paint(Paint.ANTI_ALIAS_FLAG); }

    private static void stroke(Paint p, float width, int color) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
    }

    private static void text(Canvas c, Paint p, String s, float x, float y, float size, int color, boolean bold,
                             Paint.Align align) {
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setColor(color);
        c.drawText(s, x, y, p);
    }

    private static int alpha(int color, float a) {
        return Math.round((color >>> 24) * Math.max(0, Math.min(1, a))) << 24 | color & 0xFFFFFF;
    }

    // ---------- iconos de linea, en una caja de 24 x 24 ----------

    public static void thermometer(Canvas c, float x, float y, float size, int color) {
        Paint p = paint();
        stroke(p, .9f, color);
        c.save();
        c.translate(x, y);
        c.scale(size / 24f, size / 24f);
        Path path = new Path();
        path.moveTo(9.5f, 14);
        path.lineTo(9.5f, 4.5f);
        path.cubicTo(9.5f, 1.2f, 14.5f, 1.2f, 14.5f, 4.5f);
        path.lineTo(14.5f, 14);
        path.cubicTo(18.5f, 16.5f, 17, 23, 12, 23);
        path.cubicTo(7, 23, 5.5f, 16.5f, 9.5f, 14);
        c.drawPath(path, p);
        c.drawLine(12, 8, 12, 17, p);
        c.drawCircle(12, 18.5f, 1.8f, p);
        for (int i = 0; i < 3; i++) c.drawLine(17, 5 + i * 3, 19.5f, 5 + i * 3, p);
        c.restore();
    }

    // ---------- baraja de tres tarjetas ----------

    public static final class Air {
        public int aqi;
        public float pm, no2, ozone;
    }

    /** Lo que dura el dibujo de cada tarjeta, en milisegundos. */
    public static final int[] LASTS = {3300, 1600, 1800};
    private static final int CARDS = 3;
    private static final float PEEK = 9;
    
    /**
     * front: la tarjeta de delante (0 linea, 1 grafica, 2 aire); t de 0 a 1 mientras sale; ms: por donde va
     * el dibujo de la de delante. w, h en pixeles; u = pixeles por dp.
     */
    public static void deck(Canvas c, float w, float h, float u, String city, Day[] days, Air air, int front,
                             float t, float ms) {
        float tall = h - PEEK * 2 * u - 2 * u;
        for (int i = CARDS - 1; i >= 1; i--) {
            float depth = i - t;
            int which = (front + i) % CARDS;
            card(c, w, tall, u, city, days, air, which, depth, 1, 0, 0);
        }
        card(c, w, tall, u, city, days, air, front, 0, 1 - t, t, ms);
    }

    private static int back(int which) {
        return which == 0 ? 0xFF1F1238 : which == 1 ? 0xFF101A33 : 0xFF05070C;
    }

    private static void card(Canvas c, float w, float tall, float u, String city, Day[] days, Air air, int which,
                             float depth, float a, float leaving, float ms) {
        if (a <= .01f) return;
        float side = 2 * u + 11 * u * depth, top = PEEK * u * (2 - depth);
        RectF box = new RectF(side, top, w - side, top + tall);
        float r = 20 * u;
        c.save();
        if (leaving > 0) {
            float grow = 1 + .12f * leaving;
            c.translate(0, 6 * u * leaving);
            c.scale(grow, grow, box.centerX(), box.centerY());
        }
        Paint p = paint();
        p.setColor(alpha(0x66000000, a));
        c.drawRoundRect(new RectF(box.left, box.top - 2 * u, box.right, box.bottom), r, r, p);
        Path shape = new Path();
        shape.addRoundRect(box, r, r, Path.Direction.CW);
        c.save();
        c.clipPath(shape);
        p.setColor(alpha(back(which), a));
        c.drawRect(box.left, box.top, box.right, box.bottom, p);
        // el contenido solo se ve en la tarjeta que llega delante
        float ink = a * Math.max(0, 1 - depth * 2.2f);
        if (ink > .02f) {
            if (which == 0) line(c, box, u, days, ms, ink);
            else if (which == 1) chart(c, box, u, city, days, ms, ink);
            else breathe(c, box, u, air, ms, ink);
        }
        c.restore();
        stroke(p, u, alpha(0x2EFFFFFF, a));
        c.drawRoundRect(box, r, r, p);
        c.restore();
    }

    private static float clamp(float x) { return Math.max(0, Math.min(1, x)); }

    private static float ease(float x) {
        x = clamp(x);
        return x * x * (3 - 2 * x);
    }

    private static int mix(int a, int b, float t) {
        t = clamp(t);
        int out = 0;
        for (int s = 0; s <= 24; s += 8)
            out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * t) << s;
        return out;
    }

    private static void glowAt(Canvas c, Paint p, float x, float y, float r, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF000000);
        p.setShader(new RadialGradient(x, y, r, color, color & 0xFFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
    }

    /** Curva suave que pasa por todos los puntos: devuelve 24 puntos por tramo. */
    private static float[][] smooth(float[] x, float[] y) {
        int n = x.length, steps = 24;
        float[][] out = new float[2][(n - 1) * steps + 1];
        for (int i = 0; i < n - 1; i++) {
            for (int k = 0; k < steps; k++) {
                float s = k / (float) steps, s2 = s * s, s3 = s2 * s;
                float m0 = (y[Math.min(n - 1, i + 1)] - y[Math.max(0, i - 1)]) / 2;
                float m1 = (y[Math.min(n - 1, i + 2)] - y[i]) / 2;
                out[0][i * steps + k] = x[i] + (x[i + 1] - x[i]) * s;
                out[1][i * steps + k] = (2 * s3 - 3 * s2 + 1) * y[i] + (s3 - 2 * s2 + s) * m0
                    + (-2 * s3 + 3 * s2) * y[i + 1] + (s3 - s2) * m1;
            }
        }
        out[0][(n - 1) * steps] = x[n - 1];
        out[1][(n - 1) * steps] = y[n - 1];
        return out;
    }

    private static String shortName(Day d) {
        return d.now ? com.blackbearblan.widgets.T.t("Hoy") : d.name.substring(0, Math.min(3, d.name.length()));
    }

    // ----- tarjeta 1: la linea que se dibuja -----

    /** Tiempo y parte del ancho dibujada, copiados del video: punto, subida, pausa y disparo final. */
    private static final float[][] PACE = {{0, 0}, {450, 0}, {800, .27f}, {1500, .36f}, {2000, .41f},
        {2500, .53f}, {2750, .65f}, {3050, .97f}, {3300, 1}};

    private static float drawn(float ms) {
        for (int i = 1; i < PACE.length; i++)
            if (ms < PACE[i][0]) {
                float k = (ms - PACE[i - 1][0]) / (PACE[i][0] - PACE[i - 1][0]);
                return PACE[i - 1][1] + (PACE[i][1] - PACE[i - 1][1]) * k;
            }
        return 1;
    }

    private static void line(Canvas c, RectF box, float u, Day[] days, float ms, float ink) {
        Paint p = paint();
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(box.left, box.top, box.right, box.bottom, alpha(0xFF171B36, ink),
            alpha(0xFF250D40, ink), Shader.TileMode.CLAMP));
        c.drawRect(box.left, box.top, box.right, box.bottom, p);
        p.setShader(null);
        int n = days.length;
        float high = -99, low = 99;
        for (Day d : days) {
            high = Math.max(high, d.max);
            low = Math.min(low, d.max);
        }
        float left = box.left + 20 * u, right = box.right - 22 * u;
        float base = box.bottom - 24 * u, up = box.top + 40 * u, down = base - 14 * u;
        float[] x = new float[n], y = new float[n];
        for (int i = 0; i < n; i++) {
            x[i] = left + (right - left) * i / (n - 1);
            y[i] = down - (days[i].max - low) / Math.max(1, high - low) * (down - up);
        }
        text(c, p, com.blackbearblan.widgets.T.t("Pr\u00f3ximos d\u00edas"), box.left + 16 * u, box.top + 21 * u, 13 * u, alpha(0xFFFFFFFF, ink), true,
            Paint.Align.LEFT);
        stroke(p, u * .7f, alpha(0x30FFFFFF, ink));
        c.drawLine(left, base, right, base, p);
        float part = drawn(ms), head = left + (right - left) * part;
        for (int i = 0; i < n; i++) {
            float in = ink * clamp((head - x[i]) / (20 * u) + (part >= 1 ? 1 : 0));
            text(c, p, shortName(days[i]), x[i], box.bottom - 9 * u, 10 * u, alpha(0x99C9CBE8, ink), false,
                Paint.Align.CENTER);
            if (in <= 0) continue;
            stroke(p, u * .7f, alpha(0x26FFFFFF, in));
            c.drawLine(x[i], base, x[i], y[i] + 6 * u, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(alpha(0x99FFFFFF, in));
            c.drawCircle(x[i], y[i] + 6 * u, 1.4f * u, p);
            text(c, p, days[i].max + "\u00b0", x[i], y[i] - 8 * u, 11 * u, alpha(0xE6FFFFFF, in), false,
                Paint.Align.CENTER);
        }
        float appear = clamp(ms / 300);
        float[][] q = smooth(x, y);
        int last = q[0].length - 1;
        glowAt(c, p, x[0], y[0] + 8 * u, 34 * u, alpha(0x664A8DFF, ink * clamp((ms - 450) / 400)));
        float hx = x[0], hy = y[0];
        for (int i = 1; i <= last && q[0][i - 1] < head; i++) {
            float x1 = q[0][i], y1 = q[1][i];
            if (x1 > head) {
                float k = (head - q[0][i - 1]) / (x1 - q[0][i - 1]);
                x1 = head;
                y1 = q[1][i - 1] + (y1 - q[1][i - 1]) * k;
            }
            float s = (x1 - left) / (right - left);
            int color = s < .3f ? mix(0xFF9CC8FF, 0xFF5B6FD8, s / .3f) : s < .6f ? mix(0xFF5B6FD8, 0xFF8544C8, (s - .3f) / .3f)
                : s < .85f ? mix(0xFF8544C8, 0xFFD24BC8, (s - .6f) / .25f) : mix(0xFFD24BC8, 0xFFFF8A5C, (s - .85f) / .15f);
            // lo recien dibujado brilla en rosa y luego se enfria
            if (part < 1) color = mix(color, 0xFFF27CF5, 1 - (part - s) / .3f);
            stroke(p, u * (.9f + 2.1f * clamp(s / .22f)), alpha(color, ink));
            c.drawLine(q[0][i - 1], q[1][i - 1], x1, y1, p);
            hx = x1;
            hy = y1;
        }
        if (part >= 1) glowAt(c, p, hx, hy + 8 * u, 40 * u, alpha(0x66FF5C8A, ink));
        glowAt(c, p, hx, hy, 9 * u, alpha(0x77FFFFFF, ink * appear));
        p.setColor(alpha(0xFFFFFFFF, ink * appear));
        c.drawCircle(hx, hy, 2.6f * u, p);
    }

    // ----- tarjeta 2: grafica de maximas y minimas -----

    private static void chart(Canvas c, RectF box, float u, String city, Day[] days, float ms, float ink) {
        Paint p = paint();
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(box.left, box.top, box.right, box.bottom, alpha(0xFF111522, ink),
            alpha(0xFF10131C, ink), Shader.TileMode.CLAMP));
        c.drawRect(box.left, box.top, box.right, box.bottom, p);
        p.setShader(null);
        glowAt(c, p, box.centerX(), box.centerY(), (box.right - box.left) * .55f, alpha(0xB30F2A55, ink));
        glowAt(c, p, box.left + 40 * u, box.top + 14 * u, 70 * u, alpha(0x333A5FA8, ink));
        p.setColor(alpha(0x99FFFFFF, ink));
        float[][] stars = {{.02f, .05f}, {.06f, .15f}, {.11f, .22f}, {.03f, .34f}, {.14f, .08f}, {.29f, .2f}};
        for (float[] s : stars)
            c.drawCircle(box.left + (box.right - box.left) * s[0], box.top + (box.bottom - box.top) * s[1], .7f * u, p);
        float tx = box.left + 16 * u;
        text(c, p, com.blackbearblan.widgets.T.t("Temperatura"), tx, box.top + 22 * u, 14 * u, alpha(0xFFFFFFFF, ink), true, Paint.Align.LEFT);
        float after = p.measureText(com.blackbearblan.widgets.T.t("Temperatura "));
        text(c, p, "(" + city + ")", tx + after, box.top + 22 * u, 14 * u, alpha(0xFF3D9BFF, ink), true, Paint.Align.LEFT);

        int n = days.length, hi = 0, lo = 0;
        for (int i = 1; i < n; i++) {
            if (days[i].max > days[hi].max) hi = i;
            if (days[i].min < days[lo].min) lo = i;
        }
        int floor = (int) Math.floor((days[lo].min - 2) / 5f) * 5;
        // tres tramos iguales con numeros redondos
        int roof = floor + 15 * (int) Math.ceil((days[hi].max + 3 - floor) / 15f);
        float left = box.left + 14 * u, right = box.right - 14 * u, base = box.bottom - 22 * u, up = box.top + 38 * u;
        int lines = 4;
        for (int i = 0; i < lines; i++) {
            float y = base - (base - up) * i / (lines - 1);
            stroke(p, u * .7f, alpha(0x66324A80, ink));
            c.drawLine(left, y, right, y, p);
            text(c, p, Math.round(floor + (roof - floor) * i / (float) (lines - 1)) + "\u00b0", left, y - 3 * u, 9 * u,
                alpha(0xCCFFFFFF, ink), false, Paint.Align.LEFT);
        }
        float[] x = new float[n];
        for (int i = 0; i < n; i++) {
            x[i] = left + 22 * u + (right - left - 32 * u) * i / (n - 1);
            stroke(p, u * .7f, alpha(0x66324A80, ink));
            c.drawLine(x[i], base, x[i], base + 4 * u, p);
            text(c, p, shortName(days[i]), x[i], box.bottom - 7 * u, 9.5f * u, alpha(0xCCFFFFFF, ink), false,
                Paint.Align.CENTER);
        }
        // primero la maxima (naranja) y debajo la minima (azul)
        for (int which = 0; which < 2; which++) {
            boolean max = which == 0;
            float[] y = new float[n];
            for (int i = 0; i < n; i++) {
                float rise = ease((ms - which * 250 - i * 60) / 900);
                float value = max ? days[i].max : days[i].min;
                y[i] = base - (value - floor) / (roof - floor) * (base - up) * rise;
            }
            int color = max ? ORANGE : 0xFF3D9BFF;
            float[][] q = smooth(x, y);
            Path area = new Path(), edge = new Path();
            area.moveTo(q[0][0], base);
            edge.moveTo(q[0][0], q[1][0]);
            float peak = base;
            for (int i = 0; i < q[0].length; i++) {
                float qy = Math.min(base, q[1][i]);
                area.lineTo(q[0][i], qy);
                edge.lineTo(q[0][i], qy);
                peak = Math.min(peak, qy);
            }
            area.lineTo(q[0][q[0].length - 1], base);
            area.close();
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF000000);
            p.setShader(new LinearGradient(0, peak, 0, base + u, alpha(color & 0x00FFFFFF | 0x55000000, ink),
                color & 0x00FFFFFF, Shader.TileMode.CLAMP));
            c.drawPath(area, p);
            p.setShader(null);
            stroke(p, 1.3f * u, alpha(color, ink));
            c.drawPath(edge, p);
        }
        // las dos marcas, como el aviso de la grafica
        float shown = ink * clamp((ms - 1300) / 300);
        if (shown <= 0) return;
        for (int which = 0; which < 2; which++) {
            boolean max = which == 0;
            int at = max ? hi : lo, value = max ? days[hi].max : days[lo].min;
            int color = max ? ORANGE : 0xFF3D9BFF;
            float y = base - (value - floor) / (float) (roof - floor) * (base - up);
            p.setStyle(Paint.Style.FILL);
            p.setColor(alpha(color & 0x00FFFFFF | 0x44000000, shown));
            c.drawCircle(x[at], y, 7 * u, p);
            p.setColor(alpha(color, shown));
            c.drawCircle(x[at], y, 3.6f * u, p);
            Path arrow = new Path();
            arrow.moveTo(x[at] - 3.5f * u, y - 13 * u);
            arrow.lineTo(x[at] + 3.5f * u, y - 13 * u);
            arrow.lineTo(x[at], y - 8 * u);
            arrow.close();
            c.drawPath(arrow, p);
            float tag = Math.max(box.left + 34 * u, Math.min(box.right - 30 * u, x[at]));
            text(c, p, (max ? com.blackbearblan.widgets.T.t("M\u00e1x ") : com.blackbearblan.widgets.T.t("M\u00edn ")) + value + "\u00b0", tag, y - 16 * u, 10.5f * u,
                alpha(0xFFFFFFFF, shown), true, Paint.Align.CENTER);
        }
    }

    // ----- tarjeta 3: calidad del aire -----

    private static String level(int aqi) {
        return aqi <= 20 ? com.blackbearblan.widgets.T.t("Buena") : aqi <= 40 ? com.blackbearblan.widgets.T.t("Aceptable") : aqi <= 60 ? com.blackbearblan.widgets.T.t("Moderada") : aqi <= 80 ? com.blackbearblan.widgets.T.t("Mala")
            : aqi <= 100 ? com.blackbearblan.widgets.T.t("Muy mala") : com.blackbearblan.widgets.T.t("Extremadamente mala");
    }

    private static void breathe(Canvas c, RectF box, float u, Air air, float ms, float ink) {
        Paint p = paint();
        p.setColor(alpha(0xFF000000, ink));
        c.drawRect(box.left, box.top, box.right, box.bottom, p);
        float left = box.left + 16 * u, wide = box.right - box.left - 32 * u;
        text(c, p, air == null ? com.blackbearblan.widgets.T.t("Calidad del aire: sin datos") : com.blackbearblan.widgets.T.t("Calidad del aire \u00b7 ") + level(air.aqi) + " (" + air.aqi + ")",
            left, box.top + 21 * u, 12.5f * u, alpha(0xFFFFFFFF, ink), true, Paint.Align.LEFT);
        if (air == null) return;
        String[] names = {"PM2.5", "NO\u2082", com.blackbearblan.widgets.T.t("Ozono")};
        int[] tints = {0xFFE4738F, 0xFF9B6BF2, 0xFF3FA9F5};
        float[] values = {air.pm, air.no2, air.ozone}, full = {50, 120, 180}, high = new float[3];
        for (int i = 0; i < 3; i++) {
            float x = left + wide * i / 3;
            text(c, p, names[i], x, box.top + 40 * u, 11 * u, alpha(tints[i], ink), false, Paint.Align.LEFT);
            text(c, p, Math.round(values[i]) + " \u00b5g", x, box.top + 54 * u, 11 * u, alpha(tints[i], ink), false,
                Paint.Align.LEFT);
            high[i] = Math.max(.12f, Math.min(1, values[i] / full[i]));
        }
        float from = box.left + 14 * u, to = box.right, base = box.bottom - 12 * u;
        float room = base - box.top - 48 * u, rise = ease((ms - 250) / 1400);
        // se calcula en pequeno y se estira: asi sale difuminado, como en la imagen
        int gw = 120, gh = 70;
        int[] pixels = new int[gw * gh];
        double[] centre = {.13, .53, .91};
        for (int i = 0; i < gw; i++) {
            float s = i / (gw - 1f);
            double h = .08;
            for (int k = 0; k < 3; k++) h += high[k] * Math.exp(-Math.pow((s - centre[k]) / .17, 2));
            h *= 1 + .07 * Math.sin(s * 23) + .04 * Math.sin(s * 41 + 1);
            float tall = Math.max(.04f, (float) Math.min(1, h) * rise);
            int tint = s < .53f ? mix(tints[0], tints[1], (s - .13f) / .4f) : mix(tints[1], tints[2], (s - .53f) / .38f);
            // los lados tambien se apagan un poco
            float side = ease(Math.min(s, 1 - s) / .06f) * .35f + .65f;
            for (int j = 0; j < gh; j++) {
                float v = (gh - 1 - j) / (gh - 1f) / tall;
                float glow = 1 - ease((v - .1f) / 1.05f);
                pixels[j * gw + i] = alpha(tint, ink * side * glow * (.55f + .45f * clamp(1 - v)));
            }
        }
        Bitmap soft = Bitmap.createBitmap(pixels, gw, gh, Bitmap.Config.ARGB_8888);
        Paint smooth = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        c.drawBitmap(soft, null, new RectF(from, base - room, to, base), smooth);
        // la linea brillante de la base
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(from, 0, to, 0, new int[] {alpha(tints[0], ink), alpha(tints[1], ink),
            alpha(tints[2], ink)}, new float[] {0, .5f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(from, base - 1.8f * u, to, base, p);
        p.setShader(null);
    }

    // ---------- termometro ----------

    private static final float LOW = -10, HIGH = 40;

    /** Una linea fina que sube hasta la temperatura; rise de 0 a 1 mientras lo hace. */
    private static void rail(Canvas c, float cx, float top, float bottom, float u, int value, float rise, int color,
                             String label) {
        Paint p = paint();
        stroke(p, 2 * u, 0x26FFFFFF);
        c.drawLine(cx, top, cx, bottom, p);
        float share = clamp((value - LOW) / (HIGH - LOW));
        float level = bottom - (bottom - top) * share * rise;
        stroke(p, 2.4f * u, color);
        c.drawLine(cx, level, cx, bottom, p);
        stroke(p, u, color & 0x00FFFFFF | 0x88000000);
        c.drawLine(cx - 9 * u, level, cx + 9 * u, level, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF141924);
        c.drawCircle(cx, level, 5 * u, p);
        stroke(p, 1.6f * u, color);
        c.drawCircle(cx, level, 5 * u, p);
        text(c, p, Math.round(value * rise) + "\u00b0", cx, top - 14 * u, 22 * u, color, false, Paint.Align.CENTER);
        text(c, p, label, cx, bottom + 17 * u, 11 * u, 0xFF8A92A3, false, Paint.Align.CENTER);
    }

    public static void gauge(Canvas c, float w, float h, float u, String city, Day today, float riseMax, float riseMin) {
        Paint p = paint();
        text(c, p, city, 16 * u, 24 * u, 14 * u, 0xFFFFFFFF, true, Paint.Align.LEFT);
        float top = 68 * u, bottom = h - 28 * u;
        float size = Math.min(w * .32f, (h - 44 * u) * .7f);
        thermometer(c, w * .22f - size / 2, 34 * u + (h - 44 * u - size) / 2, size, 0xFFFFFFFF);
        // marcas finas de la escala, compartidas por las dos lineas
        stroke(p, u * .7f, 0x1FFFFFFF);
        for (int i = 0; i <= 5; i++) {
            float y = bottom - (bottom - top) * i / 5;
            c.drawLine(w * .46f, y, w * .93f, y, p);
            text(c, p, Math.round(LOW + (HIGH - LOW) * i / 5) + "\u00b0", w * .46f, y - 2 * u, 8 * u, 0x668A92A3, false,
                Paint.Align.LEFT);
        }
        rail(c, w * .61f, top, bottom, u, today.max, riseMax, ORANGE, com.blackbearblan.widgets.T.t("M\u00e1x"));
        rail(c, w * .82f, top, bottom, u, today.min, riseMin, BLUE, com.blackbearblan.widgets.T.t("M\u00edn"));
    }
}

package com.blackbearblan.widgets.w.ccb;

import android.graphics.*;

/** Tres burbujas de cristal: cerradas van juntas; al abrirse se separan y se alargan. */
public final class BurbujasArt {
    private BurbujasArt() {}

    /**
     * u = pixeles por dp, t de 0 (cerrado) a 1 (abierto). hours[i], temps[i] y codes[i] son las proximas horas.
     */
    public static Bitmap draw(int w, int h, float u, float t, String city, String now, int code, String range,
                              String[] hours, String[] temps, int[] codes) {
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float k = Math.min(u, h / 150f);
        float m = 2 * k;
        // alturas: cerradas son dos burbujas centradas; abiertas ocupan todo el widget
        float top = mix(52 * k, Math.min(60 * k, h * .24f), t), bottom = mix(44 * k, Math.min(46 * k, h * .18f), t);
        float gap = 7 * k * t;
        float closed = 52 * k + 44 * k + 3 * k;
        float y0 = mix((h - closed) / 2, m, t), y3 = mix((h + closed) / 2, h - m, t);
        RectF a = new RectF(m, y0, w - m, y0 + top);
        RectF z = new RectF(m, y3 - bottom, w - m, y3);
        RectF middle = new RectF(m, a.bottom + gap, w - m, z.top - gap);

        bubble(c, p, a, u);
        text(c, p, city.toUpperCase(), a.left + 20 * k, a.centerY() - 2 * k, 13 * k, 0xFFFFFFFF, Paint.Align.LEFT, true);
        text(c, p, range, a.left + 20 * k, a.centerY() + 14 * k, 11 * k, 0xB3FFFFFF, Paint.Align.LEFT, false);
        text(c, p, now, a.right - 52 * k, a.centerY() + 8 * k, 22 * k, 0xFFFFFFFF, Paint.Align.RIGHT, false);
        icon(c, p, a.right - 30 * k, a.centerY(), 11 * k, code);

        if (middle.height() > 8 * k) {
            bubble(c, p, middle, u);
            // las horas van apareciendo a medida que la burbuja se alarga
            float seen = clamp((t - .65f) / .35f);
            if (seen > 0 && hours.length > 0) {
                int a255 = (int) (255 * seen);
                float column = (middle.width() - 20 * k) / hours.length;
                float cy = middle.centerY(), half = Math.min(middle.height() / 2 - 8 * k, 46 * k);
                for (int i = 0; i < hours.length; i++) {
                    float x = middle.left + 10 * k + column * (i + .5f);
                    float rise = (1 - seen) * (2 + i) * k;
                    text(c, p, hours[i], x, cy - half * .55f + rise, 11 * k, a255 << 24 | 0xC7CED9, Paint.Align.CENTER, false);
                    if (half > 30 * k) icon(c, p, x, cy + 2 * k + rise, 9 * k * seen, codes[i]);
                    text(c, p, temps[i], x, cy + half * .8f + rise, 15 * k, a255 << 24 | 0xFFFFFF, Paint.Align.CENTER, true);
                }
            }
        }

        bubble(c, p, z, u);
        text(c, p, t < .5f ? com.blackbearblan.widgets.T.t("Toca para ver las horas") : com.blackbearblan.widgets.T.t("Toca para cerrar"), z.centerX(), z.centerY() + 4 * k,
            12 * k, 0xD9FFFFFF, Paint.Align.CENTER, false);
        return out;
    }

    private static float mix(float a, float b, float t) { return a + (b - a) * t; }
    private static float clamp(float x) { return Math.max(0, Math.min(1, x)); }

    private static void bubble(Canvas c, Paint p, RectF box, float u) {
        float r = Math.min(box.height() / 2, 30 * u);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x8C111318);
        c.drawRoundRect(box, r, r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(u);
        p.setColor(0x33FFFFFF);
        c.drawRoundRect(box, r, r, p);
    }

    private static void text(Canvas c, Paint p, String s, float x, float y, float size, int color,
                             Paint.Align align, boolean bold) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        c.drawText(s, x, y, p);
    }

    /** Sol, nube, lluvia o nieve segun el codigo del tiempo. */
    private static void icon(Canvas c, Paint p, float x, float y, float r, int code) {
        if (code < 0 || r <= 0) return;
        p.setStyle(Paint.Style.FILL);
        if (code <= 2) {
            p.setColor(0xFFFFD45C);
            float sx = code == 0 ? x : x + r * .4f, sy = code == 0 ? y : y - r * .4f;
            c.drawCircle(sx, sy, r * (code == 0 ? .75f : .55f), p);
            if (code == 0) return;
        }
        p.setColor(0xFFEFF3FA);
        c.drawCircle(x - r * .45f, y + r * .2f, r * .45f, p);
        c.drawCircle(x + r * .1f, y - r * .05f, r * .62f, p);
        c.drawCircle(x + r * .6f, y + r * .25f, r * .4f, p);
        c.drawRect(x - r * .45f, y + r * .2f, x + r * .6f, y + r * .65f, p);
        if (code >= 51) {
            boolean snow = (code >= 71 && code <= 77) || code == 85 || code == 86;
            p.setColor(snow ? 0xFFFFFFFF : 0xFF6CB8FF);
            for (int i = -1; i <= 1; i++) c.drawCircle(x + i * r * .45f, y + r * .98f, r * .13f, p);
        }
    }
}

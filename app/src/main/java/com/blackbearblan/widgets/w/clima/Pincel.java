package com.blackbearblan.widgets.w.clima;

import android.content.Context;
import android.graphics.*;

/** Piezas de dibujo comunes al widget y a su ventana. Las alturas de texto son la parte de arriba. */
final class Pincel {
    static final int INK = 0xFF1C1C1E, GREY = 0xFF8A8682, DARK = 0xFF1E1E1E, WHITE = 0xFFFFFFFF;
    static final int LEFT = 0, CENTER = 1, RIGHT = 2;
    private static Typeface font;

    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint words = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);

    private final int tone;
    private final boolean pale;

    Pincel(Context c) {
        tone = Datos.tone(c);
        pale = com.blackbearblan.widgets.Style.paleWallpaper(c);
        if (font == null) font = Typeface.createFromAsset(c.getAssets(), "questrial.ttf");
        words.setTypeface(font);
    }

    void text(Canvas c, float x, float top, String s, float size, int color, int align) {
        words.setTextSize(size);
        words.setColor(color);
        words.setTextAlign(align == LEFT ? Paint.Align.LEFT : align == CENTER ? Paint.Align.CENTER : Paint.Align.RIGHT);
        c.drawText(s, x, top - words.ascent() * .95f, words);
    }

    /** Parte un texto en lineas que quepan en el ancho. Devuelve donde acaba. */
    float wrap(Canvas c, float x, float top, String s, float size, float width, float step, int color) {
        words.setTextSize(size);
        String line = "";
        for (String w : s.split(" ")) {
            String next = line.isEmpty() ? w : line + " " + w;
            if (words.measureText(next) > width && !line.isEmpty()) {
                text(c, x, top, line, size, color, LEFT);
                top += step;
                line = w;
                words.setTextSize(size);
            } else line = next;
        }
        text(c, x, top, line, size, color, LEFT);
        return top + step;
    }

    void box(Canvas c, float l, float t, float r, float b, float radius, int color) {
        fill.setShader(null);
        fill.setColor(color);
        c.drawRoundRect(new RectF(l, t, r, b), radius, radius, fill);
    }

    /** Pildora unida a una flecha redonda. */
    void blob(Canvas c, float x, float y, float w, String label, int back, int front) {
        box(c, x, y, x + w, y + 62, 31, back);
        fill.setColor(back);
        c.drawOval(new RectF(x + w - 4, y, x + w + 58, y + 62), fill);
        Path neck = new Path();
        neck.moveTo(x + w - 22, y + 6);
        neck.quadTo(x + w + 2, y + 26, x + w + 20, y + 6);
        neck.lineTo(x + w + 20, y + 56);
        neck.quadTo(x + w + 2, y + 36, x + w - 22, y + 56);
        neck.close();
        c.drawPath(neck, fill);
        text(c, x + w / 2 - 6, y + 17, label, 24, front, CENTER);
        arrow(c, x + w + 28, y + 31, 1, front);
    }

    void arrow(Canvas c, float x, float y, int side, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3.5f);
        p.setStrokeCap(Paint.Cap.ROUND);
        Path a = new Path();
        a.moveTo(x - 5 * side, y - 10);
        a.lineTo(x + 5 * side, y);
        a.lineTo(x - 5 * side, y + 10);
        c.drawPath(a, p);
    }

    /**
     * Las dos tarjetas del widget dentro de un hueco de w x h, sin el icono. "alpha" va de 0 a 255.
     */
    void widget(Canvas c, float w, float h, Datos d, String city, int alpha, boolean settings, String button) {
        float u = Math.min(w / 600f, h / 1050f), W = w / u, H = h / u, top = H * .743f, low = H * .771f;
        c.save();
        c.scale(u, u);
        // segun la hora: de dia blanco, por la tarde naranja que se aclara y de noche azul casi negro
        int m = d.moment();
        int ink = m == 2 ? 0xFFF1F3FA : m == 1 ? 0xFF32190C : INK;
        int grey = m == 2 ? 0xFF8C94B0 : m == 1 ? 0xFF7C4A2A : GREY;
        // color elegido; en automatico, con el fondo casi transparente manda el fondo de pantalla
        int pick = tone != 0 ? tone : alpha < 110 ? (pale ? 2 : 1) : 0;
        if (pick != 0) {
            ink = pick == 1 ? WHITE : 0xFF111113;
            grey = pick == 1 ? 0xDDFFFFFF : 0xCC111113;
        }
        if (m == 1) {
            fill.setColor(alpha << 24);
            fill.setShader(new LinearGradient(0, 0, 0, top, new int[] {0xFFFF9A45, 0xFFFFC488, 0xFFFFF3E6},
                new float[] {0, .4f, 1}, Shader.TileMode.CLAMP));
            c.drawRoundRect(new RectF(0, 0, W, top), 52, 52, fill);
            fill.setShader(null);
        } else box(c, 0, 0, W, top, 52, (alpha << 24) | (m == 2 ? 0x0C1124 : 0xFFFFFF));
        // la de abajo, del mismo color que la de arriba y mas clara segun baja
        fill.setColor(alpha << 24);
        fill.setShader(new LinearGradient(0, low, 0, H,
            m == 2 ? new int[] {0xFF0C1124, 0xFF34426E} : m == 1 ? new int[] {0xFFFF9A45, 0xFFFFF3E6}
                : new int[] {0xFFD5DAE4, 0xFFFFFFFF}, new float[] {0, 1}, Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(0, low, W, H), 52, 52, fill);
        fill.setShader(null);
        // sin apenas fondo, una sombra suave para que se sigan leyendo
        if (alpha < 110) words.setShadowLayer(6, 0, 1, ink == WHITE || ink == 0xFFF1F3FA ? 0x99000000 : 0x88FFFFFF);
        String place = city.length() > 16 ? city.substring(0, 15) + "\u2026" : city;
        text(c, 52, 45, place, 38, ink, LEFT);
        text(c, W - 52, 48, Datos.today("EEE d MMM"), 30, grey, RIGHT);
        if (settings) {
            fill.setColor((ink & 0xFFFFFF) | 0x88000000);
            for (int i = 0; i < 3; i++) {
                float y = 54 + i * 11;
                c.drawRect(W / 2 - 15, y - 1, W / 2 + 15, y + 1, fill);
                c.drawCircle(W / 2 + (i == 1 ? 6 : -6), y, 4.5f, fill);
            }
        }
        if (d.known) {
            text(c, 50, top - 300, d.temp + "\u00b0", 190, ink, LEFT);
            text(c, W - 52, top - 240, "\u2191 " + d.max + "\u00b0", 40, ink, RIGHT);
            text(c, W - 52, top - 186, "\u2193 " + d.min + "\u00b0", 40, grey, RIGHT);
            text(c, 52, top - 88, Datos.name(d.kind()), 34, grey, LEFT);
        } else {
            text(c, W / 2, top - 150, !d.located ? Datos.s("Toca para elegir ubicaci\u00f3n", "Tap to choose location")
                : Datos.s("Sin datos. Toca para probar.", "No data. Tap to retry."), 32, ink, CENTER);
        }
        text(c, 52, low + 30, Datos.s("Hoy", "Today"), 68, ink, LEFT);
        text(c, 52, low + 116, d.known ? d.rainShort() : "", 30, grey, LEFT);
        text(c, W - 52, H - 62, button + "  \u203a", 32, ink, RIGHT);
        words.clearShadowLayer();
        c.restore();
    }
}

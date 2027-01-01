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

    Pincel(Context c) {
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
    void blob(Canvas c, float x, float y, float w, String label) {
        box(c, x, y, x + w, y + 62, 31, DARK);
        fill.setColor(DARK);
        c.drawOval(new RectF(x + w - 4, y, x + w + 58, y + 62), fill);
        Path neck = new Path();
        neck.moveTo(x + w - 22, y + 6);
        neck.quadTo(x + w + 2, y + 26, x + w + 20, y + 6);
        neck.lineTo(x + w + 20, y + 56);
        neck.quadTo(x + w + 2, y + 36, x + w - 22, y + 56);
        neck.close();
        c.drawPath(neck, fill);
        text(c, x + w / 2 - 6, y + 17, label, 24, WHITE, CENTER);
        arrow(c, x + w + 28, y + 31, 1, WHITE);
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

    /** El medio sol naranja de la ventana. */
    void sun(Canvas c, float cx, float cy, float r) {
        fill.setColor(0xFF000000);
        fill.setShader(new LinearGradient(0, cy - r, 0, cy + r, 0xFFFFB070, 0xFFFF7000, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r, fill);
        fill.setShader(null);
    }

    /**
     * Las dos tarjetas del widget dentro de un hueco de w x h, sin el icono. "alpha" va de 0 a 255.
     */
    void widget(Canvas c, float w, float h, Datos d, String city, int alpha, boolean settings, String button) {
        float u = Math.min(w / 600f, h / 1050f), W = w / u, H = h / u, top = H * .743f, low = H * .771f;
        c.save();
        c.scale(u, u);
        box(c, 0, 0, W, top, 52, (alpha << 24) | 0xE2D6CC);
        box(c, 0, low, W, H, 52, (Math.min(255, alpha * 8 / 5) << 24) | 0x1E1E1E);
        String place = city.length() > 16 ? city.substring(0, 15) + "\u2026" : city;
        text(c, 52, 45, place, 38, INK, LEFT);
        text(c, W - 52, 48, Datos.today("EEE d MMM"), 30, GREY, RIGHT);
        if (settings) {
            fill.setColor(0x881C1C1E);
            for (int i = 0; i < 3; i++) {
                float y = 54 + i * 11;
                c.drawRect(W / 2 - 15, y - 1, W / 2 + 15, y + 1, fill);
                c.drawCircle(W / 2 + (i == 1 ? 6 : -6), y, 4.5f, fill);
            }
        }
        if (d.known) {
            text(c, 50, top - 300, d.temp + "\u00b0", 190, INK, LEFT);
            text(c, W - 52, top - 240, "\u2191 " + d.max + "\u00b0", 40, INK, RIGHT);
            text(c, W - 52, top - 186, "\u2193 " + d.min + "\u00b0", 40, GREY, RIGHT);
            text(c, 52, top - 88, Datos.name(d.kind()), 34, GREY, LEFT);
        } else {
            text(c, W / 2, top - 150, !d.located ? Datos.s("Toca para elegir ubicaci\u00f3n", "Tap to choose location")
                : Datos.s("Sin datos. Toca para probar.", "No data. Tap to retry."), 32, INK, CENTER);
        }
        text(c, 52, low + 30, Datos.s("Hoy", "Today"), 68, WHITE, LEFT);
        text(c, 52, low + 116, d.known ? d.rainShort() : "", 30, 0xFFA0A0A0, LEFT);
        text(c, W - 52, H - 62, button + "  \u203a", 32, WHITE, RIGHT);
        c.restore();
    }
}

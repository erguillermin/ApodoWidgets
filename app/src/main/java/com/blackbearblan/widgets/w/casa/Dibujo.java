package com.blackbearblan.widgets.w.casa;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Piezas de cristal, textos e iconos que comparten el widget y la pantalla grande. */
final class Dibujo {
    static int white(int alpha) { return (alpha << 24) | 0xFFFFFF; }

    static void box(Canvas c, float l, float t, float r, float b, float radius, int fill, int edge) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(fill);
        c.drawRoundRect(new RectF(l, t, r, b), radius, radius, p);
        if (edge != 0) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1);
            p.setColor(edge);
            c.drawRoundRect(new RectF(l, t, r, b), radius, radius, p);
        }
    }

    static void circle(Canvas c, float x, float y, float radius, int fill, int edge) {
        box(c, x - radius, y - radius, x + radius, y + radius, radius, fill, edge);
    }

    static void text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        p.setTextSize(size);
        p.setColor(color);
        p.setTextAlign(align);
        c.drawText(s, x, y, p);
    }

    static void toggle(Canvas c, float x, float y, float w, float h, boolean on) {
        box(c, x, y, x + w, y + h, h / 2, white(on ? 235 : 40), white(90));
        circle(c, on ? x + w - h / 2 : x + h / 2, y + h / 2, h * .39f, on ? 0xFF141A1A : white(255), 0);
    }

    static void bar(Canvas c, float x0, float x1, float y, float h, float level) {
        box(c, x0, y, x1, y + h, h / 2, white(40), 0);
        if (level > 0) box(c, x0, y, x0 + Math.max(h, (x1 - x0) * level / 100f), y + h, h / 2, white(255), 0);
    }

    /** 0 relax, 1 claro, 2 cine, 3 apagar, 4 lampara, 5 tira, 6 tele, 7 altavoz. */
    static void icon(Canvas c, int kind, float x, float y, float size, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.8f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
        c.save();
        c.translate(x - size / 2, y - size / 2);
        c.scale(size / 24f, size / 24f);
        if (kind == 0) {
            android.graphics.Path moon = new android.graphics.Path();
            moon.moveTo(20, 14.5f);
            moon.cubicTo(13, 17, 6.5f, 11, 9.5f, 4);
            moon.cubicTo(2, 7, 2.5f, 18, 11, 20.5f);
            moon.cubicTo(15, 21.3f, 18.8f, 18.5f, 20, 14.5f);
            c.drawPath(moon, p);
        } else if (kind == 1) {
            c.drawCircle(12, 12, 4, p);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                c.drawLine(12 + 7 * (float) Math.cos(a), 12 + 7 * (float) Math.sin(a), 12 + 10 * (float) Math.cos(a), 12 + 10 * (float) Math.sin(a), p);
            }
        } else if (kind == 2) {
            c.drawRoundRect(new RectF(3, 5, 21, 19), 2, 2, p);
            c.drawLine(10, 9, 15, 12, p);
            c.drawLine(15, 12, 10, 15, p);
            c.drawLine(10, 15, 10, 9, p);
        } else if (kind == 3) {
            c.drawArc(new RectF(4, 5, 20, 21), -60, 300, false, p);
            c.drawLine(12, 2, 12, 11, p);
        } else if (kind == 4) {
            c.drawLine(8, 3, 16, 3, p);
            c.drawLine(16, 3, 20, 12, p);
            c.drawLine(20, 12, 4, 12, p);
            c.drawLine(4, 12, 8, 3, p);
            c.drawLine(12, 12, 12, 20, p);
            c.drawLine(8, 21, 16, 21, p);
        } else if (kind == 5) {
            c.drawRoundRect(new RectF(9, 2, 15, 22), 3, 3, p);
        } else if (kind == 6) {
            c.drawRoundRect(new RectF(3, 5, 21, 17), 2, 2, p);
            c.drawLine(8, 21, 16, 21, p);
        } else {
            c.drawRoundRect(new RectF(6, 3, 18, 21), 3, 3, p);
            c.drawCircle(12, 15, 3, p);
            c.drawPoint(12, 7, p);
        }
        c.restore();
    }
}

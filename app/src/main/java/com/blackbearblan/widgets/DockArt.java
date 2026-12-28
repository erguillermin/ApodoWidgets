package com.blackbearblan.widgets;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/**
 * El dibujo del dock: la bola se hunde en la barra, el hueco se desliza hasta el icono pulsado
 * y la bola vuelve a salir mientras el icono se dibuja. Tiempos sacados del video de referencia.
 */
final class DockArt {
    static final int SLOTS = 5;
    static final int MS = 700;
    /** Altura total en dp y donde empieza la barra. */
    static final int HEIGHT = 112, TOP = 26;

    /** home, user, info, grid, gear: trazos en una caja de 24x24. */
    private static final float[][][] ICONS = {
        {{4.00f, 11.00f, 12.00f, 4.00f, 20.00f, 11.00f, 20.00f, 20.00f, 15.00f, 20.00f, 15.00f, 14.00f, 9.00f, 14.00f, 9.00f, 20.00f, 4.00f, 20.00f, 4.00f, 11.00f}},
        {{12.00f, 4.00f, 11.27f, 4.07f, 10.56f, 4.27f, 9.89f, 4.60f, 9.31f, 5.04f, 8.81f, 5.59f, 8.42f, 6.22f, 8.15f, 6.91f, 8.02f, 7.63f, 8.02f, 8.37f, 8.15f, 9.09f, 8.42f, 9.78f, 8.81f, 10.41f, 9.31f, 10.96f, 9.89f, 11.40f, 10.56f, 11.73f, 11.27f, 11.93f, 12.00f, 12.00f, 12.73f, 11.93f, 13.44f, 11.73f, 14.11f, 11.40f, 14.69f, 10.96f, 15.19f, 10.41f, 15.58f, 9.78f, 15.85f, 9.09f, 15.98f, 8.37f, 15.98f, 7.63f, 15.85f, 6.91f, 15.58f, 6.22f, 15.19f, 5.59f, 14.69f, 5.04f, 14.11f, 4.60f, 13.44f, 4.27f, 12.73f, 4.07f, 12.00f, 4.00f, 12.00f, 4.00f}, {4.00f, 21.00f, 4.06f, 20.47f, 4.25f, 19.97f, 4.55f, 19.52f, 4.95f, 19.11f, 5.44f, 18.74f, 6.02f, 18.41f, 6.67f, 18.12f, 7.38f, 17.87f, 8.15f, 17.67f, 8.96f, 17.50f, 9.80f, 17.38f, 10.67f, 17.30f, 11.56f, 17.26f, 12.44f, 17.26f, 13.33f, 17.30f, 14.20f, 17.38f, 15.04f, 17.50f, 15.85f, 17.67f, 16.62f, 17.87f, 17.33f, 18.12f, 17.98f, 18.41f, 18.56f, 18.74f, 19.05f, 19.11f, 19.45f, 19.52f, 19.75f, 19.97f, 19.94f, 20.47f, 20.00f, 21.00f}},
        {{12f, 3f, 16.5f, 4.2f, 19.8f, 7.5f, 21f, 12f, 19.8f, 16.5f, 16.5f, 19.8f, 12f, 21f, 7.5f, 19.8f, 4.2f, 16.5f, 3f, 12f, 4.2f, 7.5f, 7.5f, 4.2f, 12f, 3f}, {12f, 11f, 12f, 16.5f}, {12f, 7.5f, 12f, 7.8f}},
        {{4.00f, 4.00f, 10.00f, 4.00f, 10.00f, 10.00f, 4.00f, 10.00f, 4.00f, 4.00f}, {14.00f, 4.00f, 20.00f, 4.00f, 20.00f, 10.00f, 14.00f, 10.00f, 14.00f, 4.00f}, {4.00f, 14.00f, 10.00f, 14.00f, 10.00f, 20.00f, 4.00f, 20.00f, 4.00f, 14.00f}, {14.00f, 14.00f, 20.00f, 14.00f, 20.00f, 20.00f, 14.00f, 20.00f, 14.00f, 14.00f}},
        {{12.00f, 8.50f, 11.27f, 8.58f, 10.58f, 8.80f, 9.94f, 9.17f, 9.40f, 9.66f, 8.97f, 10.25f, 8.67f, 10.92f, 8.52f, 11.63f, 8.52f, 12.37f, 8.67f, 13.08f, 8.97f, 13.75f, 9.40f, 14.34f, 9.94f, 14.83f, 10.58f, 15.20f, 11.27f, 15.42f, 12.00f, 15.50f, 12.73f, 15.42f, 13.42f, 15.20f, 14.06f, 14.83f, 14.60f, 14.34f, 15.03f, 13.75f, 15.33f, 13.08f, 15.48f, 12.37f, 15.48f, 11.63f, 15.33f, 10.92f, 15.03f, 10.25f, 14.60f, 9.66f, 14.06f, 9.17f, 13.42f, 8.80f, 12.73f, 8.58f, 12.00f, 8.50f, 12.00f, 8.50f}, {19.00f, 12.00f, 18.99f, 11.70f, 18.98f, 11.40f, 18.94f, 11.10f, 18.90f, 10.80f, 20.90f, 9.30f, 18.90f, 5.80f, 16.60f, 6.70f, 16.14f, 6.34f, 15.65f, 6.02f, 15.14f, 5.74f, 14.60f, 5.50f, 14.20f, 3.00f, 9.80f, 3.00f, 9.40f, 5.50f, 8.86f, 5.74f, 8.35f, 6.02f, 7.86f, 6.34f, 7.40f, 6.70f, 5.10f, 5.80f, 3.10f, 9.30f, 5.10f, 10.80f, 5.02f, 11.40f, 5.00f, 12.00f, 5.02f, 12.60f, 5.10f, 13.20f, 3.10f, 14.70f, 5.10f, 18.20f, 7.40f, 17.30f, 7.86f, 17.66f, 8.35f, 17.98f, 8.86f, 18.26f, 9.40f, 18.50f, 9.80f, 21.00f, 14.20f, 21.00f, 14.60f, 18.50f, 15.14f, 18.26f, 15.65f, 17.98f, 16.14f, 17.66f, 16.60f, 17.30f, 18.90f, 18.20f, 20.90f, 14.70f, 18.90f, 13.20f, 18.96f, 12.90f, 18.99f, 12.60f, 19.00f, 12.30f, 19.00f, 12.00f, 19.00f, 12.00f}}
    };

    static float slot(int i, float w) { return w * (i + .5f) / SLOTS; }

    private static float part(float ms, float from, float to) {
        return Math.max(0, Math.min(1, (ms - from) / (to - from)));
    }

    private static float smooth(float t) { return t * t * (3 - 2 * t); }

    private static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int x = a >>> shift & 255, y = b >>> shift & 255;
            out |= Math.round(x + (y - x) * t) << shift;
        }
        return out;
    }

    private static int fade(int color, float alpha) {
        return Math.round((color >>> 24) * alpha) << 24 | color & 0xFFFFFF;
    }

    /** Donde esta el hueco en cada momento. */
    static float notch(float w, int from, int to, float ms) {
        float a = slot(from, w);
        return a + (slot(to, w) - a) * smooth(part(ms, 100, 400));
    }

    private static void icon(Canvas c, Paint p, int which, float cx, float cy, float size, int color, float drawn) {
        float total = 0;
        for (float[] line : ICONS[which])
            for (int i = 2; i < line.length; i += 2)
                total += (float) Math.hypot(line[i] - line[i - 2], line[i + 1] - line[i - 1]);
        float left = total * drawn, k = size / 24f;
        if (left <= 0) return;
        Path path = new Path();
        for (float[] line : ICONS[which]) {
            if (left <= 0) break;
            float ox = cx - size / 2, oy = cy - size / 2;
            path.moveTo(ox + line[0] * k, oy + line[1] * k);
            for (int i = 2; i < line.length && left > 0; i += 2) {
                float len = (float) Math.hypot(line[i] - line[i - 2], line[i + 1] - line[i - 1]);
                float t = len <= left ? 1 : left / len;
                path.lineTo(ox + (line[i - 2] + (line[i] - line[i - 2]) * t) * k,
                    oy + (line[i - 1] + (line[i + 1] - line[i - 1]) * t) * k);
                left -= len;
            }
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.8f * k);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
        c.drawPath(path, p);
    }

    /**
     * w, h: tamano en pixeles; d: densidad; ms: tiempo desde el toque (MS = quieto).
     * bar, edge, rest, accent, on: barra, borde, iconos en reposo, bola y su icono.
     */
    static void draw(Canvas c, Paint p, float w, float h, float d, int from, int to, float ms,
                     int bar, int edge, int rest, int accent, int on) {
        boolean still = from == to;
        if (still) ms = MS;
        float top = TOP * d, x = notch(w, from, to, ms);
        float r = 30 * d, wide = 52 * d, deep = 40 * d, big = 27 * d, up = top + 6 * d;

        Path shape = new Path();
        shape.moveTo(0, h);
        shape.lineTo(0, top + r);
        shape.cubicTo(0, top + r * .45f, r * .45f, top, r, top);
        shape.lineTo(w - r, top);
        shape.cubicTo(w - r * .45f, top, w, top + r * .45f, w, top + r);
        shape.lineTo(w, h);
        shape.close();
        Path hole = new Path();
        hole.moveTo(x - wide, top - d);
        hole.lineTo(x - wide, top);
        hole.cubicTo(x - wide * .5f, top, x - wide * .62f, top + deep, x, top + deep);
        hole.cubicTo(x + wide * .62f, top + deep, x + wide * .5f, top, x + wide, top);
        hole.lineTo(x + wide, top - d);
        hole.close();
        shape.op(hole, Path.Op.DIFFERENCE);
        p.setStyle(Paint.Style.FILL);
        p.setColor(bar);
        c.drawPath(shape, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(d);
        p.setColor(edge);
        c.drawPath(shape, p);

        // los iconos en reposo se apagan cuando el hueco pasa por encima
        float step = w / SLOTS, line = top + 38 * d;
        for (int i = 0; i < SLOTS; i++) {
            float alpha = Math.max(0, Math.min(1, (Math.abs(slot(i, w) - x) - .3f * step) / (.5f * step)));
            if (i == to && ms >= 270) alpha = 0;
            if (i == from && ms < 130) alpha = 0;
            if (alpha > 0) icon(c, p, i, slot(i, w), line, 26 * d, fade(rest, alpha), 1);
        }

        p.setStyle(Paint.Style.FILL);
        if (!still && ms < 160) {
            // la bola vieja se hunde y se funde con la barra
            float sink = smooth(part(ms, 0, 140));
            float cx = slot(from, w), cy = up + sink * deep;
            p.setColor(mix(accent, bar, sink));
            c.drawCircle(cx, cy, big * (1 - .4f * sink), p);
            float alpha = 1 - part(ms, 0, 110);
            if (alpha > 0) icon(c, p, from, cx, cy, 25 * d, fade(on, alpha), 1);
        }
        if (ms >= 270) {
            // y sale en su nuevo sitio
            float t = part(ms, 270, 480), rise = 1 - (1 - t) * (1 - t);
            float cy = up + (1 - rise) * deep;
            p.setColor(mix(bar, accent, rise));
            c.drawCircle(x, cy, big * (.6f + .4f * rise), p);
            icon(c, p, to, x, cy, 25 * d, on, part(ms, 330, MS));
        }
    }
}

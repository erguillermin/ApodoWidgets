package com.blackbearblan.widgets.w.agenda;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import com.blackbearblan.widgets.T;

/** Colores, fondo e interruptor de dia y noche que comparten el widget y los mensajes. */
final class Tema {
    private Tema() {}

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("agenda", 0); }
    static boolean day(Context c) { return prefs(c).getBoolean("day", false); }
    static void day(Context c, boolean day) { prefs(c).edit().putBoolean("day", day).apply(); }

    static String s(String es, String en) { return T.en() ? en : es; }

    static int fg(boolean day) { return day ? 0xFF33222D : 0xFFFBF4F6; }
    static int muted(boolean day) { return day ? 0xFF7B6472 : 0xFFC9B8C2; }
    static int glass(boolean day) { return day ? 0x66FFFFFF : 0x6B160E16; }
    static int box(boolean day) { return day ? 0x9EFFFFFF : 0x2BFFFFFF; }
    static int chip(boolean day) { return day ? 0x14332230 : 0x17FFFFFF; }
    static int edge(boolean day) { return day ? 0xF2FFFFFF : 0x4DFFFFFF; }
    static int line(boolean day) { return day ? 0x22332230 : 0x22FFFFFF; }
    static final int BADGE = 0xFFC9728A;

    /** Fondo ciruela y malva, semitransparente, sin circulos. */
    static void background(Canvas c, float w, float h, float radius, boolean day) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF all = new RectF(0, 0, w, h);
        p.setShader(new LinearGradient(0, 0, w * .35f, h,
            day ? new int[] {0xDCF2DDE0, 0xDCE6D8E6, 0xDCEBE0DA} : new int[] {0xDC5C3F4E, 0xDC2A1C2B, 0xDC2B2220},
            new float[] {0, .55f, 1}, Shader.TileMode.CLAMP));
        c.drawRoundRect(all, radius, radius, p);
        float r = Math.max(w, h);
        p.setShader(new RadialGradient(0, 0, r * .6f, day ? 0xC0E6BCC0 : 0xC09A6B72, day ? 0x00E6BCC0 : 0x009A6B72, Shader.TileMode.CLAMP));
        c.drawRoundRect(all, radius, radius, p);
        p.setShader(new RadialGradient(w, h * .45f, r * .5f, day ? 0xB0C9B6E0 : 0xA056416A, day ? 0x00C9B6E0 : 0x0056416A, Shader.TileMode.CLAMP));
        c.drawRoundRect(all, radius, radius, p);
    }

    /** Interruptor: t = 0 es de dia (sol a la izquierda), t = 1 de noche (luna a la derecha). */
    static void toggle(Canvas c, float cx, float cy, float u, float t, boolean day) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF track = new RectF(cx - 37 * u, cy - 20 * u, cx + 37 * u, cy + 20 * u);
        p.setColor(chip(day));
        c.drawRoundRect(track, 20 * u, 20 * u, p);
        stroke(p, line(day), u);
        c.drawRoundRect(track, 20 * u, 20 * u, p);
        float k = t * t * (3 - 2 * t);
        float x = cx - 16 * u + 32 * u * k;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x33000000);
        c.drawCircle(x, cy + 3 * u, 23 * u, p);
        p.setColor(mix(0xC8FFFFFF, 0x2EFFFFFF, k));
        c.drawCircle(x, cy, 23 * u, p);
        p.setShader(new LinearGradient(0, cy - 23 * u, 0, cy, 0x66FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(x, cy, 21 * u, p);
        p.setShader(null);
        stroke(p, 0x99FFFFFF, 1.3f * u);
        c.drawCircle(x, cy, 23 * u, p);

        // sol, eclipse y luna
        float ring = Math.max(0, 1 - Math.abs(k - .5f) * 3.2f);
        float rays = Math.max(0, 1 - k * 2.6f);
        int sun = mix(0xFFE79B12, 0xFFFFFFFF, Math.min(1, k * 2));
        p.setStyle(Paint.Style.FILL);
        if (ring > 0) {
            p.setShader(new RadialGradient(x, cy, 17 * u, new int[] {0, alpha(0xFFFFC46E, ring), 0},
                new float[] {.45f, .6f, 1}, Shader.TileMode.CLAMP));
            c.drawCircle(x, cy, 17 * u, p);
            p.setShader(null);
        }
        float r = (6 + 3 * (1 - rays)) * u;
        int layer = c.saveLayer(x - 16 * u, cy - 16 * u, x + 16 * u, cy + 16 * u, null);
        p.setColor(sun);
        c.drawCircle(x, cy, r, p);
        // la sombra que tapa el sol: entra por abajo a la izquierda y sale por arriba a la derecha
        if (k > .2f) {
            float m = k < .5f ? (.5f - k) / .3f : -(k - .5f) / .5f * .55f;
            p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR));
            c.drawCircle(x - m * 14 * u, cy + m * 9 * u, r - .4f * u, p);
            p.setXfermode(null);
        }
        c.restoreToCount(layer);
        if (rays > 0) {
            stroke(p, alpha(sun, rays), 2 * u);
            p.setStrokeCap(Paint.Cap.ROUND);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                float from = 9 * u, to = 9 * u + 3.5f * u * rays;
                c.drawLine(x + (float) Math.cos(a) * from, cy + (float) Math.sin(a) * from,
                    x + (float) Math.cos(a) * to, cy + (float) Math.sin(a) * to, p);
            }
        }
        if (ring > 0) {
            stroke(p, alpha(0xFFFFE2AA, ring), 1.4f * u);
            c.drawCircle(x, cy, r, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(alpha(0xFFFFF6DC, ring));
            c.drawCircle(x + r * .7f, cy - r * .7f, 2 * u, p);
        }
    }

    private static void stroke(Paint p, int color, float width) {
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setColor(color);
    }

    private static int alpha(int color, float k) {
        return (color & 0x00FFFFFF) | Math.round((color >>> 24) * Math.max(0, Math.min(1, k))) << 24;
    }

    private static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = a >>> shift & 255, to = b >>> shift & 255;
            out |= Math.round(from + (to - from) * t) << shift;
        }
        return out;
    }
}

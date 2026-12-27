package com.blackbearblan.widgets;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/**
 * El dibujo de la entrada: el icono aparece en grande y baja a la esquina, el nombre encoge hasta
 * arriba y sale el boton. Las medidas son las de la imagen de referencia (756 de ancho).
 */
final class IntroArt {
    /** Momento (en segundos) en el que ya esta todo en su sitio, sin y con boton. */
    static final float SETTLED = 2.9f, WHOLE = 3.4f;

    private static float part(float t, float from, float to) {
        return Math.max(0, Math.min(1, (t - from) / (to - from)));
    }

    private static float ease(float x) {
        return x < .5f ? 4 * x * x * x : 1 - (float) Math.pow(-2 * x + 2, 3) / 2;
    }

    private static float mix(float a, float b, float t) { return a + (b - a) * t; }

    /** El boton Entrar, para saber si se ha tocado. */
    static RectF button(float w, float h) {
        float u = w / 756f, cy = h * .39f;
        return new RectF(w / 2 - 190 * u, cy - 54 * u, w / 2 + 190 * u, cy + 54 * u);
    }

    private static void glow(Canvas c, Paint p, float x, float y, float r, int color, float strength) {
        int in = Math.round(255 * strength) << 24 | color;
        p.setShader(new RadialGradient(x, y, r, in, color, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
    }

    /** t: segundos de animacion; button: si sale el boton; press: 0 a 1 mientras se pulsa. */
    static void draw(Canvas c, Paint p, float w, float h, float t, Bitmap icon, Bitmap name,
                     boolean button, float press) {
        float u = w / 756f;
        c.drawColor(0xFF000000);
        float go = ease(part(t, .5f, 2.0f)), seen = part(t, 0, .45f);
        // donde acaba el icono: abajo a la izquierda, cortado por los bordes
        float endX = 243 * u, endY = h - (1344 - 1010.8f) * u;
        p.setColor(0xFF000000);
        glow(c, p, 300 * u, endY - 320 * u, 330 * u, 0x50280C, .45f * go);
        glow(c, p, 560 * u, endY - 80 * u, 300 * u, 0x3C1450, .5f * go);

        float size = 675.8f * u * mix(2.1f, 1, go);
        float x = mix(w / 2, endX, go), y = mix(h * .52f, endY, go);
        p.setColor(Math.round(255 * seen) << 24 | 0xFFFFFF);
        c.drawBitmap(icon, null, new RectF(x - size / 2, y - size / 2, x + size / 2, y + size / 2), p);

        float in = part(t, 1.1f, 1.55f);
        if (in > 0) {
            float q = ease(part(t, 1.55f, 2.9f)), s = mix(2.5f, 1, q);
            float cx = mix(w / 2, 378 * u, q), cy = mix(h * .36f, 205 * u, q);
            float half = 378 * u * s, tall = 125 * u * s;
            p.setColor(Math.round(255 * in) << 24 | 0xFFFFFF);
            c.drawBitmap(name, null, new RectF(cx - half, cy - tall, cx + half, cy + tall), p);
        }

        float shown = button ? part(t, 2.8f, WHOLE) : 0;
        if (shown <= 0) return;
        RectF b = button(w, h);
        b.offset(0, (1 - ease(shown)) * 40 * u);
        b.inset(9 * u * press, 3 * u * press);
        int alpha = Math.round(255 * shown) << 24;
        Shader ring = new LinearGradient(b.left, 0, b.right, 0, new int[] {0xFF9682EB, 0xFFD750D7, 0xFFF5AF8C},
            null, Shader.TileMode.CLAMP);
        p.setShader(ring);
        p.setColor(Math.round(shown * (40 + 120 * press)) << 24 | 0xFFFFFF);
        c.drawRoundRect(b, b.height() / 2, b.height() / 2, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3 * u);
        p.setColor(alpha | 0xFFFFFF);
        c.drawRoundRect(b, b.height() / 2, b.height() / 2, p);
        p.setStyle(Paint.Style.FILL);
        p.setShader(null);
        p.setTextSize(44 * u);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT);
        p.setColor(alpha | 0xFFFFFF);
        c.drawText(Lang.enter(), b.centerX(), b.centerY() + 15 * u, p);
    }
}

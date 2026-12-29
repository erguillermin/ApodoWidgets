package com.blackbearblan.widgets.w.pagos;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/** El dibujo de la pantalla completa: cuadros en la penumbra, una luz detras y la tarjeta de cristal negro. */
final class Pantalla {
    private Pantalla() {}

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    /** Donde queda la X de cerrar: arriba a la izquierda, como los tres puntos a la derecha. */
    static RectF close(float density) {
        return new RectF(16 * density, 36 * density, 56 * density, 76 * density);
    }

    private static void text(Canvas c, String s, float x, float y, float size, int color, Paint.Align align) {
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        c.drawText(s, x, y, p);
    }

    private static void shade(Canvas c, float l, float t, float r, float b, float round, int from, int to) {
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(l, t, r, b, from, to, Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(l, t, r, b), round, round, p);
        p.setShader(null);
    }

    /** Luz ovalada. */
    private static void light(Canvas c, float x, float y, float rx, float ry, int alpha) {
        c.save();
        c.translate(x, y);
        c.scale(1, ry / rx);
        p.setColor(0xFF000000);
        p.setShader(new RadialGradient(0, 0, rx, alpha << 24 | 0xFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(0, 0, rx, p);
        p.setShader(null);
        c.restore();
    }

    /** Todo lo que queda detras de la tarjeta. */
    private static void behind(Canvas c, float w, float h, float k, float top, float boost) {
        p.setColor(0xFF000000);
        c.drawRect(new RectF(0, 0, w, h), p);
        float side = 234 * k, x0 = w / 2 - 2.5f * side, y0 = top + 82 * k - side;
        for (int row = -4; row < 7; row++)
            for (int col = 0; col < 5; col++) {
                float l = x0 + col * side, t = y0 + row * side;
                if (t > h || t + side < 0) continue;
                // unos cuadros algo mas claros que otros, como iluminados desde la tarjeta
                float away = Math.abs(t + side / 2 - (top + 210 * k)) / h;
                int tone = Math.max(0, Math.round(((row * 3 + col * 5) % 4 + 1) * 8 * (1 - 1.7f * away) * boost));
                shade(c, l, t, l + side, t + side, 0, tone << 24 | 0xFFFFFF, 0x00FFFFFF);
                p.setColor(Math.max(0, Math.min(255, Math.round(34 * (1 - 1.5f * away) * boost))) << 24 | 0xFFFFFF);
                p.setStrokeWidth(boost * 1.6f * k);
                c.drawLine(l, t, l + side, t, p);
                c.drawLine(l, t, l, t + side, p);
            }
        light(c, w / 2, top + 210 * k, 560 * k, 360 * k, 120);
    }

    static void draw(Canvas c, float w, float h, Tarjetas.Card card, int count, int at, float slide, int opacity, boolean en) {
        float k = w * .92f / 800f, top = h * .5f - 290 * k;
        behind(c, w, h, k, top, 1);
        float left = w * .04f + slide;
        RectF face = new RectF(left, top, left + 800 * k, top + 800 * k / Tarjetas.SHAPE);
        float round = face.width() * 22 / 340f;

        // cristal: los cuadros de detras, algo realzados y un poco difuminados, se ven a traves de la tarjeta
        Bitmap back = Bitmap.createBitmap(Math.max(1, Math.round(w)), Math.max(1, Math.round(h)), Bitmap.Config.ARGB_8888);
        behind(new Canvas(back), w, h, k, top, 3.2f);
        Bitmap mist = Tarjetas.frost(back, 5);
        Path glass = new Path();
        glass.addRoundRect(face, round, round, Path.Direction.CW);
        c.save();
        c.clipPath(glass);
        p.setColor(0xFF000000);
        c.drawBitmap(mist, new Rect(0, 0, mist.getWidth(), mist.getHeight()), new RectF(0, 0, w, h), p);
        c.restore();
        // en grande la tarjeta es mas clara que en el widget para que se vea lo de detras
        Tarjetas.card(c, face, card, opacity / 4, en);

        float under = face.bottom + 74 * k;
        if (!card.balance.isEmpty()) {
            text(c, en ? "Balance (written by you)" : "Saldo (anotado por ti)", w / 2, under, 24 * k, 0x80FFFFFF, Paint.Align.CENTER);
            text(c, card.balance, w / 2, under + 62 * k, 52 * k, 0xFFFFFFFF, Paint.Align.CENTER);
        }
        text(c, en ? "Only a picture: it does not pay." : "Es un dibujo: no sirve para pagar.", w / 2, under + 120 * k, 21 * k, 0x66FFFFFF, Paint.Align.CENTER);
        for (int i = 0; count > 1 && i < count; i++) {
            float x = w / 2 + (i - count / 2f) * 30 * k;
            p.setColor(i == at ? 0xFFFFFFFF : 0x33FFFFFF);
            c.drawRoundRect(new RectF(x, under + 160 * k, x + 20 * k, under + 170 * k), 5 * k, 5 * k, p);
        }
    }
}

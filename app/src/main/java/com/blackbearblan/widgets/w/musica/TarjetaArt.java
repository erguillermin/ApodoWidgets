package com.blackbearblan.widgets.w.musica;

import android.graphics.*;

/** Fondo del reproductor tarjeta: sombra, tarjeta y caratula que sobresale. */
final class TarjetaArt {
    private static Paint paint(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        p.setColor(color);
        return p;
    }

    /** Sombra paralela hecha por capas; no se ve a traves de la tarjeta aunque sea transparente. */
    private static void shadow(Canvas c, RectF r, float radius, float strength) {
        if (strength <= 0) return;
        c.save();
        Path outside = new Path();
        outside.setFillType(Path.FillType.EVEN_ODD);
        outside.addRect(new RectF(0, 0, 556, 275), Path.Direction.CW);
        outside.addRoundRect(r, radius, radius, Path.Direction.CW);
        c.clipPath(outside);
        int alpha = Math.max(1, Math.round(8 * strength));
        for (int i = 20; i >= 1; i--) {
            float grow = i * 1.25f - 10;
            c.drawRoundRect(new RectF(r.left - grow, r.top - grow + 11, r.right + grow, r.bottom + grow + 11),
                radius + Math.max(0, grow), radius + Math.max(0, grow), paint(alpha << 24));
        }
        c.restore();
    }

    /** opacity y shade van de 0 a 100; white = letras blancas sobre tarjeta oscura. */
    static Bitmap draw(Bitmap art, int width, int opacity, int shade, boolean white, float hidden) {
        Bitmap out = Bitmap.createBitmap(width, Math.round(width * 275f / 556f), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.scale(width / 556f, width / 556f);
        RectF card = new RectF(20, 57, 536, 217);
        shadow(c, card, 8, shade / 100f);
        c.drawRoundRect(card, 8, 8, paint((opacity * 255 / 100) << 24 | (white ? 0x14161A : 0xFFFFFF)));
        RectF cover = new RectF(76, Math.max(20, hidden + 2), 297, Math.min(243, 273 - hidden));
        shadow(c, cover, 8, Math.max(.35f, shade / 100f));
        float side = 223;
        c.save();
        Path clip = new Path();
        clip.addRoundRect(cover, 8, 8, Path.Direction.CW);
        c.clipPath(clip);
        Art.cover(c, art, 75, 20, side, 0);
        c.restore();
        return out;
    }
}

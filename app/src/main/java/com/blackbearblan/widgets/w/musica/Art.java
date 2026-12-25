package com.blackbearblan.widgets.w.musica;

import android.graphics.*;

/** Dibuja la tarjeta, el disco y la transicion entre la caratula y el reproductor. */
final class Art {
    static final int CARD = 0xFFD4D4D4;
    // medidas en partes del lado de la tarjeta
    static final float CORNER = .26f, DISC_Y = -.04f, HOLE = .11f;

    private static Paint paint(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        p.setColor(color);
        return p;
    }

    /** La caratula recortada en cuadrado, con las esquinas que se pidan (la mitad = disco). */
    static void cover(Canvas c, Bitmap art, float left, float top, float side, float radius) {
        Paint p = paint(0xFF000000);
        BitmapShader shader = new BitmapShader(art, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        float scale = side / Math.min(art.getWidth(), art.getHeight());
        Matrix m = new Matrix();
        m.setScale(scale, scale);
        m.postTranslate(left + (side - art.getWidth() * scale) / 2, top + (side - art.getHeight() * scale) / 2);
        shader.setLocalMatrix(m);
        p.setShader(shader);
        c.drawRoundRect(new RectF(left, top, left + side, top + side), radius, radius, p);
    }

    static Bitmap disc(Bitmap art, int side) {
        Bitmap out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        cover(new Canvas(out), art, 0, 0, side, side / 2f);
        return out;
    }

    /** Sombra suave bajo el disco: circulos cada vez mas anchos y tenues. */
    private static void shadow(Canvas c, float s, float amount) {
        float cx = s / 2, cy = s * (DISC_Y + .06f);
        for (int i = 24; i >= 1; i--)
            c.drawCircle(cx, cy, s * .46f + s * .0045f * i, paint((int) (4 * amount) << 24));
    }

    /** Lo que queda quieto detras del disco que gira. */
    static Bitmap back(int side) {
        Bitmap out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawRoundRect(new RectF(0, 0, side, side), side * CORNER, side * CORNER, paint(CARD));
        shadow(c, side, 1);
        return out;
    }

    private static void hole(Canvas c, float x, float y, float r, float alpha) {
        c.drawCircle(x, y, r, paint((int) (200 * alpha) << 24 | 0xC9C9CF));
        c.drawCircle(x, y, r * .78f, paint((int) (170 * alpha) << 24 | 0xEDEDF0));
        c.drawCircle(x, y, r * .3f, paint((int) (110 * alpha) << 24 | 0xC9C9CF));
    }

    static Bitmap hole(int side) {
        Bitmap out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        hole(new Canvas(out), side / 2f, side / 2f, side / 2f, 1);
        return out;
    }

    private static void line(Canvas c, String text, float size, int color, boolean bold, float s, float y) {
        Paint p = paint(color);
        p.setTextSize(size);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        p.setTextAlign(Paint.Align.CENTER);
        if (p.measureText(text) > s * .82f) {
            while (text.length() > 1 && p.measureText(text + "\u2026") > s * .82f) text = text.substring(0, text.length() - 1);
            text += "\u2026";
        }
        c.drawText(text, s / 2, y, p);
    }

    /** t = 0 es la caratula entera; t = 1 el reproductor con el disco arriba. */
    static Bitmap frame(Bitmap art, int side, float t, String artist, String title, String time, float progress) {
        Bitmap out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        float s = side;
        Path card = new Path();
        card.addRoundRect(new RectF(0, 0, s, s), s * CORNER, s * CORNER, Path.Direction.CW);
        c.save();
        c.clipPath(card);
        c.drawRect(0, 0, s, s, paint(CARD));
        float text = Math.max(0, (t - .45f) / .55f);
        if (text > 0) {
            int a = (int) (255 * text) << 24;
            float lift = (1 - text) * s * .06f;
            Paint bar = paint(a | 0x777777);
            float[] heights = {.022f, .04f, .03f, .048f, .026f};
            for (int i = 0; i < heights.length; i++) {
                float x = s * (.462f + .019f * i);
                c.drawRect(x, s * (.57f - heights[i] / 2) + lift, x + s * .006f, s * (.57f + heights[i] / 2) + lift, bar);
            }
            line(c, artist, s * .052f, a | 0x808080, false, s, s * .668f + lift);
            line(c, title, s * .06f, a | 0x111111, true, s, s * .748f + lift);
            c.drawRect(s * .43f, s * .785f + lift, s * .57f, s * .793f + lift, paint(a | 0xB4B4B4));
            c.drawRect(s * .43f, s * .785f + lift, s * (.43f + .14f * progress), s * .793f + lift, paint(a | 0x222222));
            line(c, time, s * .055f, a | 0x222222, true, s, s * .868f + lift);
        }
        shadow(c, s, t);
        float top = (DISC_Y - .5f) * s * t;
        float radius = s * (CORNER + (.5f - CORNER) * t);
        // el disco llega girando
        c.save();
        c.rotate(-200 * (1 - t) * (t > 0 ? 1 : 0), s / 2, top + s / 2);
        cover(c, art, 0, top, s, radius);
        c.restore();
        if (t > 0) hole(c, s / 2, s * (.2f + (DISC_Y - .2f) * t), s * (.14f + (HOLE - .14f) * t), t);
        c.restore();
        return out;
    }

    /** Caratula propia para cuando no hay ninguna. */
    static Bitmap placeholder() {
        int s = 480;
        Bitmap out = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = paint(0xFF000000);
        p.setShader(new LinearGradient(0, 0, s, s, new int[] {0xFF2B3A4F, 0xFF6B3F63, 0xFFD9804A}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, s, s, p);
        for (int i = 6; i >= 1; i--) c.drawCircle(s * .72f, s * .74f, s * .09f * i, paint(0x16FFFFFF));
        Paint note = paint(0xEEFFFFFF);
        c.drawCircle(s * .38f, s * .66f, s * .065f, note);
        c.drawCircle(s * .60f, s * .61f, s * .065f, note);
        c.drawRect(s * .425f, s * .36f, s * .445f, s * .66f, note);
        c.drawRect(s * .645f, s * .31f, s * .665f, s * .61f, note);
        Path beam = new Path();
        beam.moveTo(s * .425f, s * .36f);
        beam.lineTo(s * .665f, s * .31f);
        beam.lineTo(s * .665f, s * .37f);
        beam.lineTo(s * .425f, s * .42f);
        beam.close();
        c.drawPath(beam, note);
        return out;
    }
}

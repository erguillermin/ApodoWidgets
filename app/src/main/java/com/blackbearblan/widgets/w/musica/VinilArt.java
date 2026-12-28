package com.blackbearblan.widgets.w.musica;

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

/** Los dibujos del reproductor de vinilo: la tarjeta, la noche con luna y la entrada del disco. */
public final class VinilArt {
    private VinilArt() {}

    static final class Song {
        String title = "", artist = "", album = "";
        Bitmap art;
    }

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private static void reset(int color) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
    }

    private static void line(int color, float width) {
        reset(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(width);
    }

    static String clock(long ms) {
        long s = Math.max(0, ms / 1000);
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    private static void text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align, float room) {
        reset(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        if (room > 0 && p.measureText(s) > room) {
            while (s.length() > 1 && p.measureText(s + "\u2026") > room) s = s.substring(0, s.length() - 1);
            s += "\u2026";
        }
        c.drawText(s, x, y, p);
    }

    /** La caratula recortada en cuadrado con las esquinas redondas. */
    static void cover(Canvas c, Bitmap art, RectF box, float round) {
        c.save();
        Path clip = new Path();
        clip.addRoundRect(box, round, round, Path.Direction.CW);
        c.clipPath(clip);
        reset(0xFF23252B);
        c.drawRect(box, p);
        if (art != null) {
            int side = Math.min(art.getWidth(), art.getHeight());
            int x = (art.getWidth() - side) / 2, y = (art.getHeight() - side) / 2;
            reset(0xFFFFFFFF);
            c.drawBitmap(art, new Rect(x, y, x + side, y + side), box, p);
        }
        c.restore();
    }

    private static void tri(Canvas c, float x, float y, float s, int way) {
        Path t = new Path();
        t.moveTo(x - s * way, y - s);
        t.lineTo(x + s * way, y);
        t.lineTo(x - s * way, y + s);
        t.close();
        c.drawPath(t, p);
    }

    static void skip(Canvas c, float x, float y, float s, int way, int color) {
        reset(color);
        tri(c, x - s * .8f, y, s * .8f, way);
        tri(c, x + s * .8f, y, s * .8f, way);
    }

    static void pause(Canvas c, float x, float y, float s, boolean playing, int color) {
        reset(color);
        if (playing) {
            c.drawRoundRect(new RectF(x - s * .7f, y - s, x - s * .2f, y + s), s * .15f, s * .15f, p);
            c.drawRoundRect(new RectF(x + s * .2f, y - s, x + s * .7f, y + s), s * .15f, s * .15f, p);
        } else tri(c, x + s * .1f, y, s, 1);
    }

    static void heart(Canvas c, float x, float y, float s, boolean full, int color) {
        Path h = new Path();
        h.moveTo(x, y + s * .9f);
        h.cubicTo(x - s * 1.7f, y - s * .2f, x - s * .7f, y - s * 1.3f, x, y - s * .35f);
        h.cubicTo(x + s * .7f, y - s * 1.3f, x + s * 1.7f, y - s * .2f, x, y + s * .9f);
        h.close();
        if (full) reset(color);
        else line(color, s * .18f);
        c.drawPath(h, p);
    }

    static void star(Canvas c, float x, float y, float s, boolean full, int color) {
        Path h = new Path();
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * i / 5 - Math.PI / 2;
            float r = i % 2 == 0 ? s * 1.15f : s * .5f;
            float px = x + (float) Math.cos(a) * r, py = y + (float) Math.sin(a) * r;
            if (i == 0) h.moveTo(px, py);
            else h.lineTo(px, py);
        }
        h.close();
        if (full) reset(color);
        else line(color, s * .18f);
        c.drawPath(h, p);
    }

    private static void speaker(Canvas c, float x, float y, float s, int waves, int color) {
        reset(color);
        Path b = new Path();
        b.moveTo(x - s, y - s * .4f);
        b.lineTo(x - s * .45f, y - s * .4f);
        b.lineTo(x + s * .15f, y - s);
        b.lineTo(x + s * .15f, y + s);
        b.lineTo(x - s * .45f, y + s * .4f);
        b.lineTo(x - s, y + s * .4f);
        b.close();
        c.drawPath(b, p);
        line(color, s * .22f);
        for (int i = 1; i <= waves; i++) {
            float r = s * .42f * i;
            c.drawArc(new RectF(x + s * .25f - r, y - r, x + s * .25f + r, y + r), -45, 90, false, p);
        }
    }

    private static void note(Canvas c, float x, float y, float s, int color) {
        reset(color);
        c.drawCircle(x - s * .45f, y + s * .55f, s * .38f, p);
        line(color, s * .22f);
        c.drawLine(x - s * .12f, y + s * .55f, x - s * .12f, y - s * .8f, p);
        c.drawLine(x - s * .12f, y - s * .8f, x + s * .65f, y - s * .55f, p);
    }

    /** La tarjeta del widget. Las zonas que se tocan estan en vn_widget.xml con las mismas proporciones. */
    static void card(Canvas c, float w, float h, Song s, String app, boolean playing, long position, long duration, float volume) {
        float round = Math.min(w, h) * .14f;
        reset(0xF22C2C2E);
        c.drawRoundRect(new RectF(0, 0, w, h), round, round, p);
        reset(0xFF000000);
        c.drawRoundRect(new RectF(w * .02f, h * .04f, w * .98f, h * .96f), round * .8f, round * .8f, p);

        float side = Math.min(h * .80f, w * .39f);
        float left = w * .045f + (w * .39f - side) / 2;
        cover(c, s.art, new RectF(left, (h - side) / 2, left + side, (h + side) / 2), side * .06f);

        float x = w * .46f, right = w * .945f, room = right - x, u = Math.min(h / 170f, w / 340f);
        note(c, x + 5 * u, h * .15f, 6 * u, 0xFF8E8E93);
        text(c, app, x + 16 * u, h * .15f + 4 * u, 10.5f * u, 0xFF8E8E93, false, Paint.Align.LEFT, room - 16 * u);
        text(c, s.title, x, h * .29f + 4 * u, 17 * u, 0xFFFFFFFF, true, Paint.Align.LEFT, room);
        text(c, s.artist, x, h * .40f + 4 * u, 14 * u, 0xFF8E8E93, false, Paint.Align.LEFT, room);

        float y = h * .53f, from = x + 30 * u, to = right - 34 * u;
        text(c, clock(position), x, y + 3.5f * u, 9.5f * u, 0xFF8E8E93, false, Paint.Align.LEFT, 0);
        text(c, "-" + clock(Math.max(0, duration - position)), right, y + 3.5f * u, 9.5f * u, 0xFF8E8E93, false, Paint.Align.RIGHT, 0);
        bar(c, from, to, y, 3 * u, duration > 0 ? position / (float) duration : 0);

        float slot = (right - x) / 4;
        y = h * .70f;
        skip(c, x + slot * .5f, y, 8 * u, -1, 0xFFFFFFFF);
        pause(c, x + slot * 1.5f, y, 10 * u, playing, 0xFFFFFFFF);
        skip(c, x + slot * 2.5f, y, 8 * u, 1, 0xFFFFFFFF);
        // salida de sonido: altavoz con ondas
        speaker(c, x + slot * 3.5f - 2 * u, y, 7 * u, 3, 0xFFFFFFFF);

        float unit = (right - x) / 10;
        y = h * .885f;
        speaker(c, x + unit * .5f, y, 4.5f * u, 0, 0xFF8E8E93);
        speaker(c, x + unit * 9.4f, y, 4.5f * u, 2, 0xFF8E8E93);
        bar(c, x + unit, x + unit * 9, y, 4 * u, volume);
    }

    private static void bar(Canvas c, float from, float to, float y, float thick, float part) {
        part = Math.max(0, Math.min(1, part));
        reset(0xFF3A3A3C);
        c.drawRoundRect(new RectF(from, y - thick / 2, to, y + thick / 2), thick, thick, p);
        reset(0xFFD1D1D6);
        c.drawRoundRect(new RectF(from, y - thick / 2, from + Math.max(thick, (to - from) * part), y + thick / 2), thick, thick, p);
    }

    // --- la noche ---

    private static Bitmap night;

    private static float rnd(int n) {
        double v = Math.sin(n * 91.7 + 13.1) * 43758.5453;
        return (float) (v - Math.floor(v));
    }

    private static void blob(Canvas c, float x, float y, float rx, float ry, int color) {
        c.save();
        c.translate(x, y);
        c.scale(1, ry / rx);
        reset(0xFF000000);
        p.setShader(new RadialGradient(0, 0, rx, new int[] {color, color, color & 0x00FFFFFF},
            new float[] {0, .45f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(0, 0, rx, p);
        c.restore();
    }

    /** Cielo, luna, nubes, mar y la ola rompiendo. Se dibuja una vez. */
    static Bitmap night(int w, int h) {
        if (night != null && night.getWidth() == w && night.getHeight() == h) return night;
        night = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(night);
        float k = w / 540f, tall = h / k;
        c.scale(k, k);
        float horizon = tall * .45f;
        reset(0xFF000000);
        p.setShader(new LinearGradient(0, 0, 0, tall, new int[] {0xFF08080A, 0xFF1B1B1F, 0xFF2A2A2E, 0xFF151517, 0xFF060607},
            new float[] {0, .34f, .45f, .72f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 540, tall, p);
        for (int i = 0; i < 150; i++) {
            reset((int) (60 + 150 * rnd(i + 900)) << 24 | 0xFFFFFF);
            c.drawCircle(rnd(i) * 540, rnd(i + 300) * horizon * .8f, .4f + 1.1f * rnd(i + 600) * rnd(i + 601), p);
        }
        // la luna
        float mx = 350, my = tall * .27f;
        blob(c, mx, my, 120, 120, 0x2EFFFFFF);
        reset(0xFFD8D8D6);
        c.drawCircle(mx, my, 34, p);
        c.save();
        Path moon = new Path();
        moon.addCircle(mx, my, 34, Path.Direction.CW);
        c.clipPath(moon);
        for (int i = 0; i < 26; i++)
            blob(c, mx - 30 + 60 * rnd(i + 40), my - 30 + 60 * rnd(i + 80), 3 + 10 * rnd(i + 120), 3 + 8 * rnd(i + 160), 0x55606066);
        blob(c, mx + 24, my + 22, 40, 40, 0x66101014);
        c.restore();
        // nubes en dos filas, con el borde de arriba iluminado
        for (int i = 0; i < 90; i++) {
            float x = rnd(i + 1000) * 620 - 40, row = i % 3 == 0 ? .31f : .385f;
            float y = tall * row + (rnd(i + 1100) - .5f) * 46 + (x > 250 && x < 440 ? 22 : 0);
            float rx = 28 + 46 * rnd(i + 1200);
            blob(c, x, y - 5, rx, rx * .42f, 0x2A8E8E96);
            blob(c, x, y + 4, rx, rx * .42f, 0xB4121216);
        }
        // el mar: rayas cada vez mas separadas
        for (int i = 0; i < 46; i++) {
            float t = i / 46f, y = horizon + t * t * tall * .34f + 2;
            for (int j = 0; j < 14; j++) {
                float x = rnd(i * 20 + j) * 560 - 10, len = 8 + 46 * rnd(i * 20 + j + 7) * (.4f + t);
                float shine = Math.max(0, 1 - Math.abs(x - mx) / 90) * (1 - t);
                line((int) (26 + 120 * shine) << 24 | 0xD8D8DC, .8f + t);
                c.drawLine(x, y, x + len * (1 - shine * .5f), y, p);
            }
        }
        // la ola: un monton de espuma sobre la roca
        float wy = tall * .55f;
        for (int i = 0; i < 1500; i++) {
            float t = rnd(i + 2000), spread = rnd(i + 3000) - .5f;
            float x = 20 + 330 * t + 26 * spread;
            float crest = (float) Math.exp(-Math.pow((t - .42f) / .2f, 2));
            float up = rnd(i + 4000);
            float y = wy + 26 - up * up * (26 + 96 * crest) + 14 * spread;
            reset((int) (20 + 110 * (1 - up)) << 24 | 0xE4E4E8);
            c.drawCircle(x, y, .6f + 2.2f * rnd(i + 5000) * (1 - up * .6f), p);
        }
        blob(c, 160, wy + 10, 110, 30, 0x50C8C8D0);
        for (int i = 0; i < 40; i++)
            blob(c, rnd(i + 6000) * 330 - 30, wy + 46 + 70 * rnd(i + 6100), 24 + 40 * rnd(i + 6200), 14 + 18 * rnd(i + 6300), 0xE0070708);
        return night;
    }

    /** Lo que se ve sobre la noche. */
    static final class Screen {
        String title = "", artist = "", line = "";
        long position, duration;
        boolean playing, liked, starred;
        float time, lineFade = 1;
    }

    /** Alturas de los controles, en pixeles, contadas desde abajo. */
    static final class Zones {
        RectF close, lyrics, heart, back, play, next, star, bar;
    }

    static Zones zones(float w, float h) {
        float k = Math.min(w / 540f, h / 800f);
        float cx = w / 2, y = h - 84 * k;
        Zones z = new Zones();
        z.close = new RectF(14 * k, 14 * k, 90 * k, 90 * k);
        z.lyrics = new RectF(w - 150 * k, 20 * k, w - 18 * k, 80 * k);
        z.heart = around(cx - 210 * k, y, 38 * k);
        z.back = around(cx - 110 * k, y, 45 * k);
        z.play = around(cx, y, 50 * k);
        z.next = around(cx + 110 * k, y, 45 * k);
        z.star = around(cx + 210 * k, y, 38 * k);
        z.bar = new RectF(cx - 246 * k, h - 220 * k, cx + 246 * k, h - 160 * k);
        return z;
    }

    private static RectF around(float x, float y, float r) { return new RectF(x - r, y - r, x + r, y + r); }

    static void screen(Canvas c, float w, float h, Screen s) {
        float k = Math.min(w / 540f, h / 800f);
        Zones z = zones(w, h);
        // salir
        line(0xE6FFFFFF, 2.6f * k);
        float x = z.close.centerX(), y = z.close.centerY(), a = 11 * k;
        c.drawLine(x - a, y - a, x + a, y + a, p);
        c.drawLine(x - a, y + a, x + a, y - a, p);
        // letra
        line(0x99FFFFFF, 1.6f * k);
        RectF pill = new RectF(z.lyrics.left + 8 * k, z.lyrics.centerY() - 20 * k, z.lyrics.right, z.lyrics.centerY() + 20 * k);
        c.drawRoundRect(pill, 20 * k, 20 * k, p);
        text(c, com.blackbearblan.widgets.T.en() ? "Lyrics" : "Letra", pill.centerX(), pill.centerY() + 7 * k, 20 * k,
            0xFFFFFFFF, false, Paint.Align.CENTER, pill.width());
        text(c, s.title, w / 2, 112 * k, 22 * k, 0xE6FFFFFF, true, Paint.Align.CENTER, w - 60 * k);
        text(c, s.artist, w / 2, 140 * k, 17 * k, 0x99FFFFFF, false, Paint.Align.CENTER, w - 60 * k);

        // la linea de la letra, con letra manuscrita; si es larga se parte en dos
        if (!s.line.isEmpty()) {
            reset((int) (240 * Math.max(0, Math.min(1, s.lineFade))) << 24 | 0xFFFFFF);
            p.setTypeface(Typeface.create("cursive", Typeface.NORMAL));
            p.setTextSize(34 * k);
            p.setTextAlign(Paint.Align.CENTER);
            String first = s.line, second = "";
            if (p.measureText(first) > w - 40 * k) {
                int cut = first.lastIndexOf(' ', first.length() / 2 + 4);
                if (cut > 0) {
                    second = first.substring(cut + 1);
                    first = first.substring(0, cut);
                }
            }
            c.drawText(first, w / 2, h - (second.isEmpty() ? 352 : 388) * k, p);
            if (!second.isEmpty()) c.drawText(second, w / 2, h - 346 * k, p);
        }

        // las barras, que suben y bajan mientras suena
        float base = h - 254 * k, from = w / 2 - 262 * k;
        reset(0xD9FFFFFF);
        for (int i = 0; i < 105; i++) {
            float high = 1.5f;
            if (s.playing) {
                float swell = (float) Math.pow(Math.max(0, Math.sin(i * .13f + s.time * 1.7f) * Math.sin(i * .047f - s.time * .9f)), 2);
                high += 62 * swell * (.55f + .45f * (float) Math.abs(Math.sin(i * 2.3f + s.time * 9)));
            }
            c.drawRect(from + i * 5 * k, base - high * k, from + i * 5 * k + 2.6f * k, base, p);
        }

        float py = z.bar.centerY(), left = w / 2 - 240 * k, right = w / 2 + 240 * k;
        float part = s.duration > 0 ? Math.max(0, Math.min(1, s.position / (float) s.duration)) : 0;
        line(0x66FFFFFF, 2 * k);
        c.drawLine(left, py, right, py, p);
        line(0xFFFFFFFF, 2.4f * k);
        c.drawLine(left, py, left + (right - left) * part, py, p);
        reset(0xFFFFFFFF);
        c.drawCircle(left + (right - left) * part, py, 6 * k, p);
        text(c, clock(s.position), left, py + 24 * k, 13 * k, 0x80FFFFFF, false, Paint.Align.LEFT, 0);
        text(c, clock(s.duration), right, py + 24 * k, 13 * k, 0x80FFFFFF, false, Paint.Align.RIGHT, 0);

        heart(c, z.heart.centerX(), z.heart.centerY(), 13 * k, s.liked, 0xFFFFFFFF);
        skip(c, z.back.centerX(), z.back.centerY(), 10 * k, -1, 0xFFFFFFFF);
        line(0xFFFFFFFF, 2 * k);
        c.drawCircle(z.play.centerX(), z.play.centerY(), 31 * k, p);
        pause(c, z.play.centerX(), z.play.centerY(), 12 * k, s.playing, 0xFFFFFFFF);
        skip(c, z.next.centerX(), z.next.centerY(), 10 * k, 1, 0xFFFFFFFF);
        star(c, z.star.centerX(), z.star.centerY(), 13 * k, s.starred, 0xFFFFFFFF);
    }

    // --- la entrada: la funda, el vinilo que sale girando y el brillo que da vueltas ---

    static final float INTRO = 1900;

    private static void disc(Canvas c, float x, float y, float r, float turn, Bitmap art) {
        reset(0x33000000);
        c.drawCircle(x + r * .02f, y + r * .04f, r * 1.01f, p);
        reset(0xFF0C0C0D);
        c.drawCircle(x, y, r, p);
        for (float g = r * .42f; g < r * .97f; g += r * .028f) {
            line(0x14FFFFFF, r * .006f);
            c.drawCircle(x, y, g, p);
        }
        // dos abanicos de luz que giran
        c.save();
        Path round = new Path();
        round.addCircle(x, y, r * .985f, Path.Direction.CW);
        c.clipPath(round);
        for (int side = 0; side < 2; side++)
            for (int i = -9; i <= 9; i++) {
                double mid = Math.toRadians(turn + side * 180 + i * 3.2f), half = Math.toRadians(1.8);
                Path wedge = new Path();
                wedge.moveTo(x, y);
                wedge.lineTo(x + (float) Math.cos(mid - half) * r * 1.2f, y + (float) Math.sin(mid - half) * r * 1.2f);
                wedge.lineTo(x + (float) Math.cos(mid + half) * r * 1.2f, y + (float) Math.sin(mid + half) * r * 1.2f);
                wedge.close();
                reset((int) (105 * Math.exp(-i * i / 26f)) << 24 | 0xFFFFFF);
                c.drawPath(wedge, p);
            }
        c.restore();
        cover(c, art, new RectF(x - r * .36f, y - r * .36f, x + r * .36f, y + r * .36f), r * .36f);
        reset(0xFFCBD0CB);
        c.drawCircle(x, y, r * .035f, p);
    }

    private static float ease(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /** La entrada a los {ms} milisegundos, sobre el fondo gris verdoso. */
    static void intro(Canvas c, float w, float h, Song s, float ms) {
        reset(0xFFCBD0CB);
        c.drawRect(0, 0, w, h, p);
        float side = Math.min(w * .60f, h * .36f), left = (w - side * 1.42f) / 2, top = h * .40f - side / 2;
        float out = ease((ms - 180) / 750f);
        float grow = .9f + .1f * ease(ms / 300f);
        c.save();
        c.scale(grow, grow, w / 2, h * .4f);
        float r = side * .46f;
        disc(c, left + side / 2 + out * side * .46f, top + side / 2, r, -60 + ms * .2f, s.art);
        RectF sleeve = new RectF(left, top, left + side, top + side);
        for (int i = 6; i > 0; i--) {
            reset(0x12000000);
            c.drawRoundRect(new RectF(sleeve.left - i * 2, sleeve.top - i * 2 + 5, sleeve.right + i * 2, sleeve.bottom + i * 2 + 5), 8 + i * 2, 8 + i * 2, p);
        }
        reset(0xFFE9ECE9);
        float frame = side * .016f;
        c.drawRoundRect(new RectF(sleeve.left - frame, sleeve.top - frame, sleeve.right + frame, sleeve.bottom + frame), frame * 1.5f, frame * 1.5f, p);
        cover(c, s.art, sleeve, frame);
        c.restore();

        // onda, botones y barra
        float y = top + side + h * .10f, u = w / 400f;
        reset(0xFF3C3F3C);
        for (int i = 0; i < 100; i++) {
            float tall = 1.5f + 9 * (float) Math.pow(Math.abs(Math.sin(i * .37f + ms / 130f) * Math.sin(i * .11f - ms / 260f)), 6) * 3;
            c.drawRect(w * .1f + i * w * .008f, y - tall * u, w * .1f + i * w * .008f + w * .004f, y, p);
        }
        y += 38 * u;
        heart(c, w * .26f, y, 8 * u, true, 0xFF111311);
        skip(c, w * .39f, y, 7 * u, -1, 0xFF111311);
        pause(c, w * .5f, y, 9 * u, true, 0xFF111311);
        skip(c, w * .61f, y, 7 * u, 1, 0xFF111311);
        line(0xFF111311, 2.4f * u);
        for (int i = -1; i <= 1; i++) c.drawLine(w * .74f - 8 * u, y + i * 5 * u, w * .74f + 8 * u, y + i * 5 * u, p);
        y += 34 * u;
        line(0xFF111311, 3 * u);
        c.drawLine(w * .12f, y, w * .88f, y, p);
        text(c, s.title, w / 2, y + 36 * u, 18 * u, 0xFF111311, true, Paint.Align.CENTER, w * .8f);
        text(c, s.artist, w / 2, y + 60 * u, 14 * u, 0xFF4A4E4A, false, Paint.Align.CENTER, w * .8f);
    }

    /** Muestra para el menu de la aplicacion. */
    public static void preview(Canvas c, int w, int h) {
        Song s = new Song();
        s.title = com.blackbearblan.widgets.T.en() ? "Your song" : "Tu canci\u00f3n";
        s.artist = com.blackbearblan.widgets.T.en() ? "Your artist" : "Tu artista";
        s.art = Art.placeholder();
        card(c, w, h, s, "Newidget", true, 88000, 230000, .6f);
    }
}

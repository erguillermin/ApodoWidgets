package com.blackbearblan.widgets.w.musica;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Los dibujos del reproductor de vinilo: la tarjeta y la funda con el disco girando. */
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

    // --- la pantalla grande: la funda, el vinilo que sale girando y sus botones ---

    static final float INTRO = 950;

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
        // la galleta del centro gira con el disco
        c.save();
        c.rotate(turn, x, y);
        cover(c, art, new RectF(x - r * .36f, y - r * .36f, x + r * .36f, y + r * .36f), r * .36f);
        c.restore();
        reset(0xFFCBD0CB);
        c.drawCircle(x, y, r * .035f, p);
    }

    private static float ease(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /** Lo que se ve en un momento dado. */
    static final class Screen {
        float ms = INTRO;            // desde que se abrio
        float turn, wave;            // giro del disco y movimiento de la onda
        long position, duration;
        boolean playing, liked;
    }

    /** Donde esta cada cosa; se usa para dibujar y para saber que se toca. */
    static final class Zones {
        float side, left, top, u, buttons, line;
        RectF close, heart, back, play, next, list, bar;
    }

    /** inset: alto de la barra de estado. */
    static Zones zones(float w, float h, float inset) {
        Zones z = new Zones();
        z.side = Math.min(w * .60f, h * .36f);
        z.left = (w - z.side * 1.42f) / 2;
        z.top = h * .40f - z.side / 2;
        float u = z.u = w / 400f;
        float y = z.top + z.side + h * .10f;
        z.buttons = y + 38 * u;
        z.line = y + 72 * u;
        z.close = new RectF(6 * u, inset + 6 * u, 62 * u, inset + 62 * u);
        z.heart = touch(w * .26f, z.buttons, u);
        z.back = touch(w * .39f, z.buttons, u);
        z.play = touch(w * .5f, z.buttons, u);
        z.next = touch(w * .61f, z.buttons, u);
        z.list = touch(w * .74f, z.buttons, u);
        z.bar = new RectF(w * .10f, z.line - 14 * u, w * .90f, z.line + 14 * u);
        return z;
    }

    private static RectF touch(float x, float y, float u) { return new RectF(x - 22 * u, y - 24 * u, x + 22 * u, y + 24 * u); }

    static void screen(Canvas c, float w, float h, float inset, Song s, Screen state) {
        Zones z = zones(w, h, inset);
        float u = z.u, side = z.side, left = z.left, top = z.top;
        reset(0xFFCBD0CB);
        c.drawRect(0, 0, w, h, p);
        float out = ease(state.ms / INTRO);
        float grow = .9f + .1f * ease(state.ms / 300f);
        c.save();
        c.scale(grow, grow, w / 2, h * .4f);
        float r = side * .46f;
        disc(c, left + side / 2 + out * side * .46f, top + side / 2, r, state.turn, s.art);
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

        // salir
        line(0xFF111311, 2.4f * u);
        float x = z.close.centerX(), y = z.close.centerY(), a = 8 * u;
        c.drawLine(x - a, y - a, x + a, y + a, p);
        c.drawLine(x - a, y + a, x + a, y - a, p);

        // onda: se mueve solo mientras suena
        y = z.buttons - 38 * u;
        reset(0xFF3C3F3C);
        for (int i = 0; i < 100; i++) {
            float tall = 1.5f + 27 * (float) Math.pow(Math.abs(Math.sin(i * .37f + state.wave / 130f) * Math.sin(i * .11f - state.wave / 260f)), 6);
            c.drawRect(w * .1f + i * w * .008f, y - tall * u, w * .1f + i * w * .008f + w * .004f, y, p);
        }
        y = z.buttons;
        heart(c, w * .26f, y, 8 * u, state.liked, 0xFF111311);
        skip(c, w * .39f, y, 7 * u, -1, 0xFF111311);
        pause(c, w * .5f, y, 9 * u, state.playing, 0xFF111311);
        skip(c, w * .61f, y, 7 * u, 1, 0xFF111311);
        // la letra
        line(0xFF111311, 2.4f * u);
        for (int i = -1; i <= 1; i++) c.drawLine(w * .74f - 8 * u, y + i * 5 * u, w * .74f + 8 * u, y + i * 5 * u, p);

        y = z.line;
        float from = w * .12f, to = w * .88f;
        float part = state.duration > 0 ? Math.max(0, Math.min(1, state.position / (float) state.duration)) : 0;
        line(0x40111311, 3 * u);
        c.drawLine(from, y, to, y, p);
        line(0xFF111311, 3 * u);
        c.drawLine(from, y, from + (to - from) * part, y, p);
        text(c, clock(state.position), from, y + 17 * u, 11 * u, 0xFF4A4E4A, false, Paint.Align.LEFT, 0);
        text(c, clock(state.duration), to, y + 17 * u, 11 * u, 0xFF4A4E4A, false, Paint.Align.RIGHT, 0);
        text(c, s.title, w / 2, y + 38 * u, 18 * u, 0xFF111311, true, Paint.Align.CENTER, w * .8f);
        text(c, s.artist, w / 2, y + 62 * u, 14 * u, 0xFF4A4E4A, false, Paint.Align.CENTER, w * .8f);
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

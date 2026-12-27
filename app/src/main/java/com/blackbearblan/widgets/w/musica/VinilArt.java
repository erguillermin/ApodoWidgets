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

/** El dibujo del reproductor vinilo: la tarjeta del widget y la pantalla completa. */
public final class VinilArt {
    private VinilArt() {}

    public static final class Song {
        public String title = "", artist = "", album = "";
        public Bitmap art;
    }

    /** Lo que ensena la pantalla completa. */
    public static final class Screen {
        public Song song;               // la elegida (null si no hay ninguna)
        public Song[] around;           // {anterior, siguiente} del mismo artista, o null en cada hueco
        public long position, duration;
        public boolean playing, liked;
        public float angle, shine;      // giro del disco y vaiven del brillo, en grados
        public float slide;             // de -1 a 0 o de 1 a 0 mientras entra otra
        public int alpha = 255;         // opacidad del fondo
        public String hint = "";
    }

    private static Paint paint() { return new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG); }

    private static Paint fill(int color) {
        Paint p = paint();
        p.setColor(color);
        return p;
    }

    private static Paint line(int color, float width) {
        Paint p = fill(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        return p;
    }

    private static void text(Canvas c, String s, float x, float y, float size, int color, boolean bold,
                             Paint.Align align, float room) {
        Paint p = fill(color);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        p.setTextSize(size);
        p.setTextAlign(align);
        if (p.measureText(s) > room) {
            while (s.length() > 1 && p.measureText(s + "\u2026") > room) s = s.substring(0, s.length() - 1);
            s += "\u2026";
        }
        c.drawText(s, x, y, p);
    }

    static String clock(long ms) {
        long s = Math.max(0, ms) / 1000;
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    /** La caratula recortada en cuadrado dentro de la caja. */
    private static void cover(Canvas c, Bitmap art, RectF box, int alpha) {
        if (art == null) return;
        int side = Math.min(art.getWidth(), art.getHeight());
        int x = (art.getWidth() - side) / 2, y = (art.getHeight() - side) / 2;
        Paint p = paint();
        p.setAlpha(alpha);
        c.drawBitmap(art, new Rect(x, y, x + side, y + side), box, p);
    }

    private static Path circle(float x, float y, float r) {
        Path path = new Path();
        path.addCircle(x, y, r, Path.Direction.CW);
        return path;
    }

    /** Disco negro de vinilo con surcos y la galleta en el centro. */
    private static void vinyl(Canvas c, float x, float y, float r, int label) {
        c.drawCircle(x, y, r, fill(0xFF101012));
        for (int i = 0; i < 11; i++) c.drawCircle(x, y, r * (.45f + .05f * i), line(i % 3 == 0 ? 0x2CFFFFFF : 0x14FFFFFF, r * .006f));
        Paint gloss = fill(0xFF000000);
        gloss.setShader(new LinearGradient(x - r, y - r, x + r, y + r, new int[] {0x00FFFFFF, 0x26FFFFFF, 0x00FFFFFF},
            new float[] {.25f, .5f, .75f}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, gloss);
        c.drawCircle(x, y, r * .34f, fill(label));
        c.drawCircle(x, y, r * .27f, fill(0xFF9AA1B2));
        c.drawCircle(x, y, r * .07f, fill(0xFF101012));
    }

    // ---------- la tarjeta del widget (696 x 250 unidades) ----------

    public static final float W = 696, H = 250;

    private static void heart(Canvas c, float x, float y, float r, Paint p) {
        Path h = new Path();
        h.moveTo(x, y + r * .85f);
        h.cubicTo(x - r * 1.5f, y - r * .1f, x - r * .9f, y - r * 1.15f, x, y - r * .4f);
        h.cubicTo(x + r * .9f, y - r * 1.15f, x + r * 1.5f, y - r * .1f, x, y + r * .85f);
        h.close();
        c.drawPath(h, p);
    }

    private static void arrows(Canvas c, float x, float y, float s, int color, boolean back) {
        Paint p = fill(color);
        float way = back ? -1 : 1;
        for (int i = 0; i < 2; i++) {
            float from = x + way * (-s + i * s);
            Path t = new Path();
            t.moveTo(from, y - s * .75f);
            t.lineTo(from + way * s, y);
            t.lineTo(from, y + s * .75f);
            t.close();
            c.drawPath(t, p);
        }
        c.drawRect(x + way * s - 1.5f, y - s * .75f, x + way * s + 1.5f, y + s * .75f, p);
    }

    /** Dibuja la tarjeta en un lienzo de w x h pixeles, centrada. */
    public static void card(Canvas c, float w, float h, Song song, long position, long duration, boolean playing,
                            boolean liked) {
        float k = Math.min(w / W, h / H);
        c.save();
        c.translate((w - W * k) / 2, (h - H * k) / 2);
        c.scale(k, k);
        c.translate(0, 8);
        for (int i = 5; i >= 1; i--)
            c.drawRoundRect(new RectF(-i * .4f, 4 + i * .4f, W + i * .4f, 240 + i * 1.4f), 6, 6, fill(0x0B000000));
        c.drawRoundRect(new RectF(0, 0, W, 240), 5, 5, fill(0xFFFFFFFF));
        Path left = new Path();
        left.addRoundRect(new RectF(0, 0, 290, 240), 5, 5, Path.Direction.CW);
        c.save();
        c.clipPath(left);
        c.drawRect(0, 0, 283, 240, fill(0xFF595959));
        c.restore();

        // el disco que asoma por detras de la funda
        vinyl(c, 193, 118, 76, 0xFF222A40);
        Path sleeve = new Path();
        sleeve.moveTo(15, 15);
        sleeve.lineTo(223, 15);
        sleeve.lineTo(223, 90);
        sleeve.cubicTo(187, 90, 187, 142, 223, 142);
        sleeve.lineTo(223, 223);
        sleeve.lineTo(15, 223);
        sleeve.close();
        c.drawPath(sleeve, fill(0x55000000));
        c.save();
        c.clipPath(sleeve);
        cover(c, song.art, new RectF(15, 15, 223, 223), 255);
        c.restore();

        // la pestana verde abre la pantalla completa
        Path fold = new Path();
        fold.moveTo(621, 0);
        fold.lineTo(625, -5);
        fold.lineTo(625, 0);
        fold.close();
        c.drawPath(fold, fill(0xFF7F9A45));
        c.drawRect(625, -5, 674, 39, fill(0xFFB9D377));
        Paint white = line(0xFFFFFFFF, 3);
        float[][] corners = {{638, 6, 1, 1}, {661, 6, -1, 1}, {638, 28, 1, -1}, {661, 28, -1, -1}};
        for (float[] q : corners) {
            c.drawLine(q[0], q[1], q[0] + 7 * q[2], q[1], white);
            c.drawLine(q[0], q[1], q[0], q[1] + 7 * q[3], white);
        }

        text(c, song.title, 327, 46, 32, 0xFF3D3D3D, false, Paint.Align.LEFT, 286);
        text(c, song.artist, 327, 82, 20, 0xFF9A9A9A, false, Paint.Align.LEFT, 340);
        text(c, song.album, 327, 132, 19, 0xFFA9C765, false, Paint.Align.LEFT, 260);
        float[] bars = {13, 19, 11, 16};
        for (int i = 0; i < 4; i++) c.drawRect(598 + i * 6.5f, 137 - bars[i], 602.5f + i * 6.5f, 137, fill(0xFFB9D377));
        text(c, "-" + clock(duration - position), 670, 137, 16, 0xFFA9C765, false, Paint.Align.RIGHT, 44);
        float at = duration > 0 ? Math.min(1, position / (float) duration) : 0;
        c.drawLine(330, 147, 670, 147, line(0xFFCFCFCF, 3));
        c.drawLine(330, 147, 330 + 340 * at, 147, line(0xFF626262, 3));

        int ink = 0xFF2E2E2E;
        c.drawCircle(347, 195, 16, line(ink, 3));
        if (playing) {
            c.drawRect(341, 188, 345, 202, fill(ink));
            c.drawRect(349, 188, 353, 202, fill(ink));
        } else {
            Path t = new Path();
            t.moveTo(342, 187);
            t.lineTo(355, 195);
            t.lineTo(342, 203);
            t.close();
            c.drawPath(t, fill(ink));
        }
        arrows(c, 410, 195, 12, ink, false);
        // papelera
        c.drawRect(583, 185, 607, 189, fill(ink));
        c.drawRect(590, 181, 600, 185, fill(ink));
        c.drawRect(585, 191, 605, 210, fill(ink));
        c.drawRect(590, 194, 592.5f, 206, fill(0xFFFFFFFF));
        c.drawRect(597.5f, 194, 600, 206, fill(0xFFFFFFFF));
        heart(c, 654, 196, 14, fill(liked ? 0xFFD8264E : ink));
        c.restore();
    }

    // ---------- el disco del video ----------

    /** El brillo del disco del video, cada 5 grados empezando a las tres y girando como el reloj. */
    private static final int[] SHINE = {185,175,161,147,135,125,119,115,114,105,118,129,128,124,120,106,81,65,59,58,59,62,70,84,103,124,138,149,156,160,149,128,106,97,100,113,138,158,166,173,180,187,192,199,204,209,216,221,221,214,205,198,198,200,201,202,203,209,214,221,227,235,240,247,249,243,233,222,208,199,194,188};

    private static Bitmap silver;

    private static Bitmap silver() {
        if (silver != null) return silver;
        int s = 420;
        int[] px = new int[s * s];
        float mid = (s - 1) / 2f;
        for (int y = 0; y < s; y++) {
            for (int x = 0; x < s; x++) {
                float dx = x - mid, dy = y - mid;
                float r = (float) Math.sqrt(dx * dx + dy * dy) / mid;
                if (r > 1) continue;
                double deg = Math.toDegrees(Math.atan2(dy, dx));
                if (deg < 0) deg += 360;
                int i = (int) (deg / 5) % 72;
                float part = (float) (deg / 5 - (int) (deg / 5));
                float light = SHINE[i] + (SHINE[(i + 1) % 72] - SHINE[i]) * part;
                // surcos muy finos y el borde suave
                light += (float) Math.sin(r * 190) * 2.2f;
                int v = Math.max(0, Math.min(255, Math.round(light)));
                int a = Math.round(255 * Math.min(1, (1 - r) * mid));
                px[y * s + x] = a << 24 | v << 16 | v << 8 | Math.min(255, v + 3);
            }
        }
        silver = Bitmap.createBitmap(px, s, s, Bitmap.Config.ARGB_8888);
        return silver;
    }

    private static void compact(Canvas c, float x, float y, float r, Screen s) {
        c.save();
        c.rotate(s.shine, x, y);
        c.drawBitmap(silver(), null, new RectF(x - r, y - r, x + r, y + r), paint());
        c.restore();
        // lo impreso en el disco da la vuelta
        c.save();
        c.rotate(s.angle, x, y);
        String word = s.song == null ? "NEWIDGET" : s.song.artist.toUpperCase();
        String small = s.song == null ? "" : s.song.title;
        text(c, word, x + r * .63f, y, r * .078f, 0xB0202024, true, Paint.Align.CENTER, r * .66f);
        text(c, small, x + r * .63f, y + r * .1f, r * .062f, 0x90202024, false, Paint.Align.CENTER, r * .6f);
        for (int i = 0; i < 9; i++)
            c.drawRect(x + r * (.47f + .028f * i), y - r * .17f, x + r * (.47f + .028f * i + (i % 3 == 0 ? .018f : .009f)),
                y - r * .1f, fill(0x80202024));
        c.restore();
        c.drawCircle(x, y, r * .28f, fill(0xFF4A494E));
        c.drawCircle(x, y, r * .255f, fill(0xFF19181B));
    }

    // ---------- la pantalla completa ----------

    /** Donde cae cada cosa, para dibujarla y para saber que se ha tocado. */
    public static final class Zones {
        public RectF menu, heart, disc, left, right, before, centre, after, bar, back, play, next;
    }

    public static Zones zones(float w, float h, float u) {
        Zones z = new Zones();
        z.menu = new RectF(6 * u, 6 * u, 62 * u, 54 * u);
        z.heart = new RectF(w - 62 * u, 6 * u, w - 6 * u, 54 * u);
        float buttons = h - 46 * u, bar = buttons - 58 * u;
        float side = Math.min(160 * u, h * .2f), flowTop = bar - 34 * u - side;
        float cardTop = 62 * u, cardBottom = flowTop - 12 * u;
        float wide = Math.min(w - 32 * u, (cardBottom - cardTop) * 1.02f);
        z.disc = new RectF((w - wide) / 2, cardTop, (w + wide) / 2, cardBottom);
        z.centre = new RectF(w / 2 - side / 2, flowTop, w / 2 + side / 2, flowTop + side);
        float small = side * .72f, drop = (side - small) / 2;
        z.before = new RectF(z.centre.left - small * .78f, flowTop + drop, z.centre.left + small * .22f, flowTop + drop + small);
        z.after = new RectF(z.centre.right - small * .22f, flowTop + drop, z.centre.right + small * .78f, flowTop + drop + small);
        z.left = new RectF(0, flowTop, 46 * u, flowTop + side);
        z.right = new RectF(w - 46 * u, flowTop, w, flowTop + side);
        z.bar = new RectF(30 * u, bar - 16 * u, w - 30 * u, bar + 16 * u);
        z.back = new RectF(w / 2 - 130 * u, buttons - 28 * u, w / 2 - 54 * u, buttons + 28 * u);
        z.play = new RectF(w / 2 - 38 * u, buttons - 30 * u, w / 2 + 38 * u, buttons + 30 * u);
        z.next = new RectF(w / 2 + 54 * u, buttons - 28 * u, w / 2 + 130 * u, buttons + 28 * u);
        return z;
    }

    /** El fondo de resultados deportivos: verde oscuro con resplandor ambar. */
    public static void backdrop(Canvas c, float w, float h, int alpha) {
        Paint p = fill(0xFF000000);
        p.setShader(new LinearGradient(0, 0, 0, h, alpha << 24 | 0x102120, alpha << 24 | 0x0B1516, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(new RadialGradient(w * .98f, h * .74f, w * .8f, (alpha * 9 / 10) << 24 | 0x6A3C17, 0x6A3C17,
            Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
    }

    private static void reflected(Canvas c, Bitmap art, RectF box, int alpha) {
        cover(c, art, box, alpha);
        float high = box.height() * .24f;
        for (int i = 0; i < 8; i++) {
            c.save();
            c.clipRect(box.left, box.bottom + 2 + high * i / 8, box.right, box.bottom + 2 + high * (i + 1) / 8);
            c.scale(1, -1, box.centerX(), box.bottom + 1);
            cover(c, art, box, alpha * (8 - i) / 30);
            c.restore();
        }
    }

    private static void chevron(Canvas c, float x, float y, float s, float way, float u) {
        Paint p = line(0xE6FFFFFF, 2.4f * u);
        c.drawLine(x - way * s / 2, y - s, x + way * s / 2, y, p);
        c.drawLine(x + way * s / 2, y, x - way * s / 2, y + s, p);
    }

    public static void screen(Canvas c, float w, float h, float u, Screen s) {
        Zones z = zones(w, h, u);
        Paint bars = line(0xFFFFFFFF, 2.6f * u);
        for (int i = -1; i <= 1; i++) c.drawLine(22 * u, 30 * u + i * 7 * u, 42 * u, 30 * u + i * 7 * u, bars);
        text(c, "Mi m\u00fasica", w / 2, 36 * u, 18 * u, 0xFFFFFFFF, true, Paint.Align.CENTER, w - 140 * u);
        heart(c, w - 34 * u, 30 * u, 11 * u, s.liked ? fill(0xFFD8264E) : line(0xFFFFFFFF, 2 * u));

        // la tarjeta del video
        RectF d = z.disc;
        c.drawRoundRect(d, 16 * u, 16 * u, fill(0xFF19181B));
        float over = d.height() - 62 * u;          // lo que queda encima del titulo
        float r = Math.min(d.width() * .45f, over * .47f);
        float cx = d.centerX(), cy = d.top + 4 * u + over / 2;
        compact(c, cx, cy, r, s);
        String title = s.song == null ? "Sin car\u00e1tulas todav\u00eda" : s.song.title;
        String artist = s.song == null ? s.hint : s.song.artist;
        float tx = d.left + 16 * u;
        text(c, title, tx, d.bottom - 40 * u, 17 * u, 0xFFFFFFFF, true, Paint.Align.LEFT, d.width() * .56f);
        if (s.song != null)
            text(c, s.song.album, tx, d.bottom - 24 * u, 12 * u, 0xFF8E8D93, false, Paint.Align.LEFT, d.width() * .56f);
        text(c, artist, tx, d.bottom - 9 * u, 12 * u, 0xFF8E8D93, false, Paint.Align.LEFT, d.width() - 32 * u);
        if (s.song != null) {
            float m = Math.min(64 * u, d.width() * .2f);
            RectF mini = new RectF(d.right - m - 12 * u, d.bottom - m - 12 * u, d.right - 12 * u, d.bottom - 12 * u);
            Path round = new Path();
            round.addRoundRect(mini, 6 * u, 6 * u, Path.Direction.CW);
            c.save();
            c.clipPath(round);
            cover(c, s.song.art, mini, 255);
            c.restore();
        }

        // las caratulas
        if (s.song != null) {
            c.save();
            c.translate(s.slide * w * .5f, 0);
            if (s.around != null && s.around[0] != null) reflected(c, s.around[0].art, z.before, 150);
            if (s.around != null && s.around[1] != null) reflected(c, s.around[1].art, z.after, 150);
            float side = z.centre.width();
            c.save();
            c.clipRect(z.centre.right, z.centre.top, z.centre.right + side * .4f, z.centre.bottom);
            vinyl(c, z.centre.right - side * .12f, z.centre.centerY(), side * .46f, 0xFF7A3FA0);
            c.restore();
            c.drawRect(z.centre.left + 3 * u, z.centre.top + 5 * u, z.centre.right + 4 * u, z.centre.bottom + 2 * u, fill(0x55000000));
            reflected(c, s.song.art, z.centre, 255);
            c.restore();
            chevron(c, 20 * u, z.centre.centerY(), 10 * u, -1, u);
            chevron(c, w - 20 * u, z.centre.centerY(), 10 * u, 1, u);
        }

        // barra, tiempos y botones
        float y = z.bar.centerY(), at = s.duration > 0 ? Math.min(1, s.position / (float) s.duration) : 0;
        float from = z.bar.left, to = z.bar.right;
        c.drawLine(from, y, to, y, line(0x33FFFFFF, 3 * u));
        c.drawLine(from, y, from + (to - from) * at, y, line(0xFFFFFFFF, 3 * u));
        c.drawCircle(from + (to - from) * at, y, 4.5f * u, fill(0xFFFFFFFF));
        text(c, clock(s.position), from, y + 20 * u, 11 * u, 0xFF9AA5A4, false, Paint.Align.LEFT, 60 * u);
        text(c, "-" + clock(s.duration - s.position), to, y + 20 * u, 11 * u, 0xFF9AA5A4, false, Paint.Align.RIGHT, 60 * u);
        arrows(c, z.back.centerX(), z.back.centerY(), 13 * u, 0xFFFFFFFF, true);
        arrows(c, z.next.centerX(), z.next.centerY(), 13 * u, 0xFFFFFFFF, false);
        float px = z.play.centerX(), py = z.play.centerY();
        c.drawCircle(px, py, 27 * u, fill(0xFFFFFFFF));
        if (s.playing) {
            c.drawRect(px - 8 * u, py - 10 * u, px - 2.5f * u, py + 10 * u, fill(0xFF14201F));
            c.drawRect(px + 2.5f * u, py - 10 * u, px + 8 * u, py + 10 * u, fill(0xFF14201F));
        } else {
            Path t = new Path();
            t.moveTo(px - 6 * u, py - 11 * u);
            t.lineTo(px + 11 * u, py);
            t.lineTo(px - 6 * u, py + 11 * u);
            t.close();
            c.drawPath(t, fill(0xFF14201F));
        }
    }
}

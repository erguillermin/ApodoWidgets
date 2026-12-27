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
        public float angle;             // giro del disco, en grados
        public float slide;             // de -1 a 0 o de 1 a 0 mientras entra otra
        public float change = 1;        // de 0 a 1 mientras cambia la cancion
        public float arm;               // 0 el brazo fuera, 1 sobre el disco
        public float time;              // segundos, para la linea de sonido
        public String notice = "";      // aviso que se puede tocar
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

    // ---------- la pantalla completa, como el video del tocadiscos ----------

    static final int PINK = 0xFFF5326E;

    /** Donde cae cada cosa, para dibujarla y para saber que se ha tocado. */
    public static final class Zones {
        public RectF menu, heart, disc, left, right, before, centre, after, bar, back, play, next, notice;
        float titleY, waveY;
    }

    public static Zones zones(float w, float h, float u) {
        Zones z = new Zones();
        z.menu = new RectF(6 * u, 6 * u, 62 * u, 54 * u);
        z.heart = new RectF(w - 62 * u, 6 * u, w - 6 * u, 54 * u);
        float side = Math.min(92 * u, h * .115f), flowTop = h - side - 14 * u;
        float bar = flowTop - 34 * u, buttons = bar - 36 * u, wave = buttons - 36 * u;
        z.titleY = 76 * u;
        z.waveY = wave;
        float top = z.titleY + 62 * u, room = wave - 14 * u - top;
        float wide = Math.min(w * .84f, room);
        z.disc = new RectF((w - wide) / 2, top + (room - wide) / 2, (w + wide) / 2, top + (room + wide) / 2);
        z.centre = new RectF(w / 2 - side / 2, flowTop, w / 2 + side / 2, flowTop + side);
        float small = side * .74f, drop = (side - small) / 2;
        z.before = new RectF(z.centre.left - small - 14 * u, flowTop + drop, z.centre.left - 14 * u, flowTop + drop + small);
        z.after = new RectF(z.centre.right + 14 * u, flowTop + drop, z.centre.right + 14 * u + small, flowTop + drop + small);
        z.left = new RectF(0, flowTop, 46 * u, flowTop + side);
        z.right = new RectF(w - 46 * u, flowTop, w, flowTop + side);
        z.bar = new RectF(34 * u, bar - 14 * u, w - 34 * u, bar + 14 * u);
        z.back = new RectF(w / 2 - 100 * u, buttons - 24 * u, w / 2 - 34 * u, buttons + 24 * u);
        z.play = new RectF(w / 2 - 30 * u, buttons - 24 * u, w / 2 + 30 * u, buttons + 24 * u);
        z.next = new RectF(w / 2 + 34 * u, buttons - 24 * u, w / 2 + 100 * u, buttons + 24 * u);
        z.notice = new RectF(24 * u, z.titleY + 40 * u, w - 24 * u, z.titleY + 74 * u);
        return z;
    }

    private static final java.util.Map<Bitmap, Bitmap> blurred = new java.util.WeakHashMap<Bitmap, Bitmap>();
    private static final java.util.Map<Bitmap, Integer> accents = new java.util.WeakHashMap<Bitmap, Integer>();

    private static int[] pixels(Bitmap art, int n) {
        Bitmap small = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        cover(new Canvas(small), art, new RectF(0, 0, n, n), 255);
        int[] px = new int[n * n];
        small.getPixels(px, 0, n, 0, 0, n, n);
        return px;
    }

    /** La caratula muy desenfocada, para el fondo. */
    private static Bitmap blur(Bitmap art) {
        Bitmap done = blurred.get(art);
        if (done != null) return done;
        int n = 96;
        int[] a = pixels(art, n), b = new int[n * n];
        for (int pass = 0; pass < 6; pass++) {
            boolean across = pass % 2 == 0;
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
                int red = 0, green = 0, blue = 0;
                for (int d = -5; d <= 5; d++) {
                    int i = across ? y * n + Math.max(0, Math.min(n - 1, x + d)) : Math.max(0, Math.min(n - 1, y + d)) * n + x;
                    red += a[i] >> 16 & 255;
                    green += a[i] >> 8 & 255;
                    blue += a[i] & 255;
                }
                b[y * n + x] = 0xFF000000 | red / 11 << 16 | green / 11 << 8 | blue / 11;
            }
            int[] swap = a; a = b; b = swap;
        }
        done = Bitmap.createBitmap(a, n, n, Bitmap.Config.ARGB_8888);
        blurred.put(art, done);
        return done;
    }

    /** El color vivo de la caratula, aclarado; si es gris, el rosa del video. */
    static int accent(Bitmap art) {
        if (art == null) return PINK;
        Integer done = accents.get(art);
        if (done != null) return done;
        int best = PINK;
        float score = .22f;
        for (int p : pixels(art, 24)) {
            int red = p >> 16 & 255, green = p >> 8 & 255, blue = p & 255;
            int high = Math.max(red, Math.max(green, blue)), low = Math.min(red, Math.min(green, blue));
            float s = high == 0 ? 0 : (high - low) / (float) high * (high / 255f);
            if (s > score) {
                score = s;
                float k = 255f / high;
                best = 0xFF000000 | Math.round(red * k) << 16 | Math.round(green * k) << 8 | Math.round(blue * k);
            }
        }
        accents.put(art, best);
        return best;
    }

    /** Fondo: la caratula desenfocada tenida de morado y rojo; fade va de 0 a 1 al cambiar de cancion. */
    public static void backdrop(Canvas c, float w, float h, Bitmap art, Bitmap old, float fade, int alpha) {
        c.drawRect(0, 0, w, h, fill(alpha << 24 | 0x2A2038));
        float side = Math.max(w, h);
        RectF all = new RectF((w - side) / 2, (h - side) / 2, (w + side) / 2, (h + side) / 2);
        Paint p = paint();
        if (old != null && fade < 1) {
            p.setAlpha(alpha);
            c.drawBitmap(blur(old), null, all, p);
        }
        if (art != null) {
            p.setAlpha(Math.round(alpha * Math.min(1, fade)));
            c.drawBitmap(blur(art), null, all, p);
        }
        Paint tint = fill(0xFF000000);
        tint.setShader(new LinearGradient(0, 0, w, h, new int[] {scale(alpha, .42f) | 0x3B2C5E, scale(alpha, .5f) | 0x32223F,
            scale(alpha, .72f) | 0x5A1224}, new float[] {0, .55f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, tint);
    }

    private static int scale(int alpha, float k) { return Math.round(alpha * k) << 24; }

    private static Bitmap record;

    /** El vinilo negro con sus surcos y los dos reflejos, que se quedan quietos. */
    private static Bitmap record() {
        if (record != null) return record;
        int s = 640;
        int[] px = new int[s * s];
        float mid = (s - 1) / 2f;
        for (int y = 0; y < s; y++) for (int x = 0; x < s; x++) {
            float dx = x - mid, dy = y - mid;
            float r = (float) Math.sqrt(dx * dx + dy * dy) / mid;
            if (r > 1) continue;
            double turn = Math.atan2(dy, dx);
            // reflejos arriba a la izquierda y abajo a la derecha
            double sheen = Math.pow(Math.abs(Math.cos(turn - Math.toRadians(-125))), 14);
            double groove = r > .44 && r < .95 ? Math.sin(r * 330) * 3 + (Math.sin(r * 47) > .93 ? 14 : 0) : 0;
            double light = 13 + sheen * 46 * (r > .42 ? 1 : 0) + groove * (.6 + sheen * 2);
            if (r > .975) light += 12;
            int v = (int) Math.max(0, Math.min(255, light));
            int a = Math.round(255 * Math.min(1, (1 - r) * mid));
            px[y * s + x] = a << 24 | v << 16 | v << 8 | Math.min(255, v + 4);
        }
        record = Bitmap.createBitmap(px, s, s, Bitmap.Config.ARGB_8888);
        return record;
    }

    private static void turntable(Canvas c, float cx, float cy, float r, Screen s, float u) {
        int accent = accent(s.song == null ? null : s.song.art);
        // el aro de rayas
        c.save();
        c.rotate(s.angle * .25f, cx, cy);
        Paint dash = line(0x55FFFFFF, 1.2f * u);
        for (int i = 0; i < 44; i++) {
            double from = i * Math.PI * 2 / 44, to = from + Math.PI / 44 * 1.1;
            float out = r * 1.09f;
            c.drawLine(cx + out * (float) Math.cos(from), cy + out * (float) Math.sin(from),
                cx + out * (float) Math.cos(to), cy + out * (float) Math.sin(to), dash);
        }
        c.restore();
        for (int i = 4; i >= 1; i--) c.drawCircle(cx, cy + i * 2.5f * u, r + i * u, fill(0x16000000));
        c.drawBitmap(record(), null, new RectF(cx - r, cy - r, cx + r, cy + r), paint());

        // la galleta: la caratula y el nombre, dando vueltas
        float label = r * .4f;
        c.save();
        c.rotate(s.angle, cx, cy);
        if (s.song != null) {
            c.save();
            c.clipPath(circle(cx, cy, label));
            cover(c, s.song.art, new RectF(cx - label, cy - label, cx + label, cy + label), 255);
            c.restore();
        } else c.drawCircle(cx, cy, label, fill(0xFF33333A));
        c.drawCircle(cx, cy, label, line(0x66000000, 2 * u));
        String word = s.song == null ? "NEWIDGET" : s.song.artist.toUpperCase();
        Paint fit = paint();                                             // el nombre entero, mas pequeno si es largo
        fit.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        float high = r * .12f;
        fit.setTextSize(high);
        while (high > r * .06f && fit.measureText(word) > label * 1.8f) fit.setTextSize(high -= r * .004f);
        text(c, word, cx, cy + r * .045f, high, accent, true, Paint.Align.CENTER, label * 1.8f);
        c.restore();
        c.drawCircle(cx, cy, r * .022f, fill(0xFFD8D8DE));

        // al cambiar de cancion, el nombre cruza el disco en grande
        float t = s.change;
        if (t < 1 && s.song != null) {
            c.save();
            c.clipPath(circle(cx, cy, r));
            c.rotate(-60 + 150 * t, cx, cy);
            int glow = (int) (150 * Math.sin(Math.PI * t));
            text(c, s.song.artist.toUpperCase(), cx, cy + r * .1f, r * (.22f + .2f * t), glow << 24 | accent & 0xFFFFFF, true,
                Paint.Align.CENTER, r * 3);
            c.restore();
        }

        // el brazo: baja al disco mientras suena
        float px = cx + r * .93f, py = cy - r * .76f;
        c.drawCircle(px, py, r * .15f, fill(0x44000000));
        c.drawCircle(px, py, r * .135f, fill(0xFF17171B));
        c.drawCircle(px, py, r * .135f, line(0xFF55555E, 1.5f * u));
        c.save();
        c.rotate(-24 * (1 - s.arm), px, py);
        float hx = cx + r * .46f, hy = cy + r * .5f;                     // donde queda la aguja
        float ex = cx + r * .76f, ey = cy + r * .08f;
        float bx = px + (px - ex) * .22f, by = py + (py - ey) * .22f;    // el contrapeso
        Path arm = new Path();
        arm.moveTo(bx, by);
        arm.lineTo(ex, ey);
        arm.lineTo(hx, hy);
        c.drawPath(arm, line(0x55000000, r * .055f));
        c.drawPath(arm, line(0xFF131316, r * .036f));
        c.drawPath(arm, line(0x30FFFFFF, r * .008f));
        c.drawCircle(bx, by, r * .075f, fill(0xFF101013));
        c.drawCircle(bx, by, r * .045f, line(0xFF4A4A52, 2 * u));
        c.save();
        c.rotate(35, hx, hy);
        c.drawRoundRect(new RectF(hx - r * .05f, hy - r * .045f, hx + r * .05f, hy + r * .11f), r * .02f, r * .02f,
            fill(0xFF222228));
        c.drawCircle(hx - r * .018f, hy + r * .075f, r * .012f, fill(0xFFFFFFFF));
        c.drawCircle(hx + r * .018f, hy + r * .075f, r * .012f, fill(0xFFFFFFFF));
        c.restore();
        c.restore();
        c.drawCircle(px, py, r * .05f, fill(0xFF6A6A74));
    }

    /** Texto con las letras separadas, centrado. */
    private static void spaced(Canvas c, String s, float x, float y, float size, float gap, int color, float room) {
        Paint p = fill(color);
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        p.setTextSize(size);
        while (s.length() > 1 && p.measureText(s) + gap * (s.length() - 1) > room) s = s.substring(0, s.length() - 1);
        float at = x - (p.measureText(s) + gap * (s.length() - 1)) / 2;
        for (int i = 0; i < s.length(); i++) {
            String letter = s.substring(i, i + 1);
            c.drawText(letter, at, y, p);
            at += p.measureText(letter) + gap;
        }
    }

    /** La linea de sonido, con sus montanitas. Es un adorno: no escucha el audio. */
    private static void wave(Canvas c, float from, float to, float y, Screen s, int accent, float u) {
        Path path = new Path();
        path.moveTo(from, y);
        for (int i = 0; i <= 120; i++) {
            float x = i / 120f, high = 0;
            if (s.playing) for (int k = 0; k < 3; k++) {
                float at = .12f + .34f * k + .07f * (float) Math.sin(s.time * (1.1f + k * .7f) + k);
                float beat = Math.abs((float) Math.sin(s.time * (4.3f + k * 1.9f) + 2 * k));
                float far = (x - at) / .045f;
                high += beat * beat * (13 - 3 * k) * u * (float) Math.exp(-far * far);
            }
            path.lineTo(from + (to - from) * x, y - high);
        }
        path.lineTo(to, y);
        path.close();
        Paint p = fill(0xFF000000);
        p.setShader(new LinearGradient(from, 0, to, 0, new int[] {accent, 0xFFF2C14E, accent}, new float[] {0, .55f, 1},
            Shader.TileMode.CLAMP));
        c.drawPath(path, p);
        c.drawLine(from, y, to, y, line(accent, 1.2f * u));
    }

    /** Los botones finos del video: |> || >| */
    private static void thin(Canvas c, float x, float y, float u, int kind) {
        Paint p = line(0xFFFFFFFF, 1.6f * u);
        if (kind == 0) {
            c.drawLine(x - 3 * u, y - 9 * u, x - 3 * u, y + 9 * u, p);
            c.drawLine(x + 3 * u, y - 9 * u, x + 3 * u, y + 9 * u, p);
            return;
        }
        Path t = new Path();
        float start = kind == -1 ? x - 4 * u : x - 9 * u;
        t.moveTo(start, y - 9 * u);
        t.lineTo(start + 13 * u, y);
        t.lineTo(start, y + 9 * u);
        t.close();
        c.drawPath(t, p);
        float stick = kind == -1 ? x - 9 * u : x + 9 * u;
        c.drawLine(stick, y - 9 * u, stick, y + 9 * u, p);
    }

    private static void chevron(Canvas c, float x, float y, float s, float way, float u) {
        Paint p = line(0xE6FFFFFF, 2 * u);
        c.drawLine(x - way * s / 2, y - s, x + way * s / 2, y, p);
        c.drawLine(x + way * s / 2, y, x - way * s / 2, y + s, p);
    }

    /** Todo menos el fondo, que se pinta aparte para que llegue a los bordes. */
    public static void screen(Canvas c, float w, float h, float u, Screen s) {
        Zones z = zones(w, h, u);
        int accent = accent(s.song == null ? null : s.song.art);
        Paint bars = line(0xFFFFFFFF, 2 * u);
        for (int i = -1; i <= 1; i++) c.drawLine(22 * u, 30 * u + i * 6 * u, 40 * u, 30 * u + i * 6 * u, bars);
        heart(c, w - 32 * u, 30 * u, 10 * u, s.liked ? fill(accent) : line(0xFFFFFFFF, 1.6f * u));

        // titulo grande, disco y artista, como en el video
        String title = s.song == null ? "M\u00daSICA" : s.song.title.toUpperCase();
        Paint measure = paint();
        measure.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        float size = 40 * u;
        measure.setTextSize(size);
        while (size > 24 * u && measure.measureText(title) > w - 48 * u) measure.setTextSize(size -= u);
        text(c, title, w / 2, z.titleY, size, accent, true, Paint.Align.CENTER, w - 48 * u);
        String disc = s.song == null || s.song.album.isEmpty() ? "TU COLECCI\u00d3N" : s.song.album.toUpperCase();
        spaced(c, disc, w / 2, z.titleY + 22 * u, 11 * u, 4 * u, 0xE6FFFFFF, w - 56 * u);
        if (s.notice.isEmpty()) {
            String who = s.song == null ? s.hint : s.song.artist;
            text(c, who, w / 2, z.titleY + 48 * u, 14 * u, 0xFFFFFFFF, s.song != null, Paint.Align.CENTER, w - 40 * u);
        } else {
            c.drawRoundRect(z.notice, 17 * u, 17 * u, fill(0xF2FFFFFF));
            text(c, s.notice, w / 2, z.notice.centerY() + 4.5f * u, 13 * u, 0xFF22182C, true, Paint.Align.CENTER,
                z.notice.width() - 16 * u);
        }

        turntable(c, z.disc.centerX(), z.disc.centerY(), z.disc.width() * .45f, s, u);

        float from = z.bar.left, to = z.bar.right;
        wave(c, from, to, z.waveY, s, accent, u);
        thin(c, z.back.centerX() + 6 * u, z.back.centerY(), u, -1);
        if (s.playing) thin(c, z.play.centerX(), z.play.centerY(), u, 0);
        else {
            Path t = new Path();
            float x = z.play.centerX(), y = z.play.centerY();
            t.moveTo(x - 6 * u, y - 10 * u);
            t.lineTo(x + 9 * u, y);
            t.lineTo(x - 6 * u, y + 10 * u);
            t.close();
            c.drawPath(t, line(0xFFFFFFFF, 1.6f * u));
        }
        thin(c, z.next.centerX() - 6 * u, z.next.centerY(), u, 1);
        float y = z.bar.centerY(), at = s.duration > 0 ? Math.min(1, s.position / (float) s.duration) : 0;
        c.drawLine(from, y, to, y, line(0x66FFFFFF, 2 * u));
        c.drawLine(from, y, from + (to - from) * at, y, line(accent, 2 * u));
        c.drawCircle(from + (to - from) * at, y, 5 * u, fill(0xFFFFFFFF));
        text(c, clock(s.position), from, y + 18 * u, 10 * u, 0xB3FFFFFF, false, Paint.Align.LEFT, 60 * u);
        text(c, clock(s.duration), to, y + 18 * u, 10 * u, 0xB3FFFFFF, false, Paint.Align.RIGHT, 60 * u);

        // las caratulas
        if (s.song != null) {
            c.save();
            c.translate(s.slide * w * .5f, 0);
            if (s.around != null && s.around[0] != null) cover(c, s.around[0].art, z.before, 170);
            if (s.around != null && s.around[1] != null) cover(c, s.around[1].art, z.after, 170);
            c.drawRect(z.centre.left + 3 * u, z.centre.top + 4 * u, z.centre.right + 3 * u, z.centre.bottom + 4 * u, fill(0x55000000));
            cover(c, s.song.art, z.centre, 255);
            c.drawRect(z.centre, line(accent, 2 * u));
            c.restore();
            chevron(c, 20 * u, z.centre.centerY(), 9 * u, -1, u);
            chevron(c, w - 20 * u, z.centre.centerY(), 9 * u, 1, u);
        }
    }
}

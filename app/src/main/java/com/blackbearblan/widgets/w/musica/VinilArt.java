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
        public String status = "";      // como va la busqueda de caratulas
        public boolean shuffle, repeat;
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

    static void heart(Canvas c, float x, float y, float r, Paint p) {
        Path h = new Path();
        h.moveTo(x, y + r * .85f);
        h.cubicTo(x - r * 1.5f, y - r * .1f, x - r * .9f, y - r * 1.15f, x, y - r * .4f);
        h.cubicTo(x + r * .9f, y - r * 1.15f, x + r * 1.5f, y - r * .1f, x, y + r * .85f);
        h.close();
        c.drawPath(h, p);
    }

    // ---------- la pantalla completa, como el video del tocadiscos ----------

    static final int PINK = 0xFFF5326E;

    /** Donde cae cada cosa, para dibujarla y para saber que se ha tocado. */
    public static final class Zones {
        public RectF menu, heart, disc, left, right, before, centre, after, bar, back, play, next, notice, shuffle, repeat;
        float titleY, waveY;
    }

    private static RectF around(float x, float y, float r) { return new RectF(x - r, y - r, x + r, y + r); }

    public static Zones zones(float w, float h, float u) {
        Zones z = new Zones();
        z.menu = new RectF(6 * u, 6 * u, 62 * u, 54 * u);
        z.heart = new RectF(w - 62 * u, 6 * u, w - 6 * u, 54 * u);
        float side = Math.min(92 * u, h * .115f), flowTop = h - side - 14 * u;
        float buttons = flowTop - 46 * u, bar = buttons - 56 * u, wave = bar - 20 * u;
        z.titleY = 76 * u;
        z.waveY = wave;
        float top = z.titleY + 62 * u, room = wave - 40 * u - top;
        float wide = Math.min(w * .84f, room);
        z.disc = new RectF((w - wide) / 2, top + (room - wide) / 2, (w + wide) / 2, top + (room + wide) / 2);
        z.centre = new RectF(w / 2 - side / 2, flowTop, w / 2 + side / 2, flowTop + side);
        float small = side * .74f, drop = (side - small) / 2;
        z.before = new RectF(z.centre.left - small - 14 * u, flowTop + drop, z.centre.left - 14 * u, flowTop + drop + small);
        z.after = new RectF(z.centre.right + 14 * u, flowTop + drop, z.centre.right + 14 * u + small, flowTop + drop + small);
        z.left = new RectF(0, flowTop, 46 * u, flowTop + side);
        z.right = new RectF(w - 46 * u, flowTop, w, flowTop + side);
        z.bar = new RectF(34 * u, bar - 14 * u, w - 34 * u, bar + 14 * u);
        float gap = (w - 60 * u) / 4;
        z.shuffle = around(30 * u, buttons, 26 * u);
        z.back = around(30 * u + gap, buttons, 30 * u);
        z.play = around(w / 2, buttons, 36 * u);
        z.next = around(30 * u + 3 * gap, buttons, 30 * u);
        z.repeat = around(w - 30 * u, buttons, 26 * u);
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

    /** La galleta: la caratula y el nombre, dando vueltas. */
    private static void label(Canvas c, float cx, float cy, float r, Song song, float angle, float u) {
        int accent = accent(song == null ? null : song.art);
        // la galleta: la caratula y el nombre, dando vueltas
        float label = r * .4f;
        c.save();
        c.rotate(angle, cx, cy);
        if (song != null) {
            c.save();
            c.clipPath(circle(cx, cy, label));
            cover(c, song.art, new RectF(cx - label, cy - label, cx + label, cy + label), 255);
            c.restore();
        } else c.drawCircle(cx, cy, label, fill(0xFF33333A));
        c.drawCircle(cx, cy, label, line(0x66000000, 2 * u));
        String word = song == null ? "NEWIDGET" : song.artist.toUpperCase();
        Paint fit = paint();                                             // el nombre entero, mas pequeno si es largo
        fit.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        float high = r * .12f;
        fit.setTextSize(high);
        while (high > r * .06f && fit.measureText(word) > label * 1.8f) fit.setTextSize(high -= r * .004f);
        text(c, word, cx, cy + r * .045f, high, accent, true, Paint.Align.CENTER, label * 1.8f);
        c.restore();
        c.drawCircle(cx, cy, r * .022f, fill(0xFFD8D8DE));

    }

    private static void turntable(Canvas c, float cx, float cy, float r, Screen s, float u, boolean label_) {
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

        if (label_) label(c, cx, cy, r, s.song, s.angle, u);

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

    /** Barritas de sonido. Son un adorno que se mueve mientras suena: no escuchan el audio. */
    private static void bars(Canvas c, float from, float to, float base, float high, float time, boolean playing, int color) {
        int n = 72;
        float step = (to - from) / n;
        Paint p = fill(color);
        for (int i = 0; i < n; i++) {
            float x = i / (float) n, v = .06f;
            if (playing) {
                float bell = (float) Math.exp(-Math.pow((x - .42f) / .24f, 2));
                float beat = (float) Math.abs(Math.sin(time * (3.1f + i % 7 * .63f) + i * 1.7f) * Math.sin(time * 2.2f + i * .41f));
                v += bell * (float) Math.pow(beat, 2.2f) * .94f;
            }
            c.drawRect(from + i * step, base - Math.max(high * .08f, high * v), from + i * step + step * .58f, base, p);
        }
    }

    private static void skip(Canvas c, float x, float y, float s, boolean back, int color) {
        float way = back ? -1 : 1;
        Path t = new Path();
        t.moveTo(x - way * s, y - s);
        t.lineTo(x + way * s * .7f, y);
        t.lineTo(x - way * s, y + s);
        t.close();
        c.drawPath(t, fill(color));
        c.drawRect(x + way * s * .7f - s * .16f, y - s, x + way * s * .7f + s * .16f, y + s, fill(color));
    }

    private static void head(Canvas c, float x, float y, float dx, float dy, float u, int color) {
        Path t = new Path();
        t.moveTo(x + dx * 3.4f * u, y);
        t.lineTo(x - dx * 1.6f * u, y - 3 * u);
        t.lineTo(x - dx * 1.6f * u, y + 3 * u);
        t.close();
        c.drawPath(t, fill(color));
    }

    private static void shuffle(Canvas c, float x, float y, float u, int color) {
        Paint p = line(color, 1.6f * u);
        for (int way = -1; way <= 1; way += 2) {
            Path path = new Path();
            path.moveTo(x - 10 * u, y - way * 6 * u);
            path.cubicTo(x - 2 * u, y - way * 6 * u, x, y + way * 6 * u, x + 8 * u, y + way * 6 * u);
            c.drawPath(path, p);
            head(c, x + 8 * u, y + way * 6 * u, 1, 0, u, color);
        }
    }

    private static void repeat(Canvas c, float x, float y, float u, int color) {
        Paint p = line(color, 1.6f * u);
        Path top = new Path();
        top.moveTo(x - 11 * u, y + u);
        top.cubicTo(x - 11 * u, y - 7 * u, x - 8 * u, y - 7 * u, x - 3 * u, y - 7 * u);
        top.lineTo(x + 6 * u, y - 7 * u);
        c.drawPath(top, p);
        head(c, x + 6 * u, y - 7 * u, 1, 0, u, color);
        Path under = new Path();
        under.moveTo(x + 11 * u, y - u);
        under.cubicTo(x + 11 * u, y + 7 * u, x + 8 * u, y + 7 * u, x + 3 * u, y + 7 * u);
        under.lineTo(x - 6 * u, y + 7 * u);
        c.drawPath(under, p);
        head(c, x - 6 * u, y + 7 * u, -1, 0, u, color);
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

        turntable(c, z.disc.centerX(), z.disc.centerY(), z.disc.width() * .45f, s, u, true);

        float from = z.bar.left, to = z.bar.right;
        bars(c, from, to, z.waveY, 34 * u, s.time, s.playing, 0xFFFFFFFF);
        float y = z.bar.centerY(), at = s.duration > 0 ? Math.min(1, s.position / (float) s.duration) : 0;
        c.drawLine(from, y, to, y, line(0xFFFFFFFF, 3 * u));
        c.drawCircle(from + (to - from) * at, y, 6 * u, fill(0xFFFFFFFF));
        text(c, clock(s.position), from - 2 * u, y + 22 * u, 14 * u, 0xFFFFFFFF, true, Paint.Align.LEFT, 70 * u);
        text(c, "-" + clock(s.duration - s.position), to + 2 * u, y + 22 * u, 14 * u, 0xFFFFFFFF, true, Paint.Align.RIGHT, 70 * u);

        float by = z.play.centerY();
        shuffle(c, z.shuffle.centerX(), by, u, s.shuffle ? accent : 0xFFFFFFFF);
        repeat(c, z.repeat.centerX(), by, u, s.repeat ? accent : 0xFFFFFFFF);
        skip(c, z.back.centerX(), by, 9 * u, true, 0xFFFFFFFF);
        skip(c, z.next.centerX(), by, 9 * u, false, 0xFFFFFFFF);
        float px = z.play.centerX();
        c.drawCircle(px, by, 30 * u, fill(0xFFFFFFFF));
        int ink = 0xFF2A262C;
        if (s.playing) {
            c.drawRect(px - 8 * u, by - 10 * u, px - 3 * u, by + 10 * u, fill(ink));
            c.drawRect(px + 3 * u, by - 10 * u, px + 8 * u, by + 10 * u, fill(ink));
        } else {
            Path t = new Path();
            t.moveTo(px - 6 * u, by - 11 * u);
            t.lineTo(px + 11 * u, by);
            t.lineTo(px - 6 * u, by + 11 * u);
            t.close();
            c.drawPath(t, fill(ink));
        }
        text(c, s.status, w / 2, z.centre.top - 6 * u, 10.5f * u, 0xCCFFFFFF, false, Paint.Align.CENTER, w - 40 * u);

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

    // ---------- el widget, como el video: tocadiscos a la izquierda y datos a la derecha ----------

    public static void widgetBack(Canvas c, int w, int h, Song song, float corner) {
        Path round = new Path();
        round.addRoundRect(new RectF(0, 0, w, h), corner, corner, Path.Direction.CW);
        c.save();
        c.clipPath(round);
        backdrop(c, w, h, song.art, null, 1, 255);
        c.restore();
    }

    /** El tocadiscos sin la galleta, que va aparte para poder girar. */
    public static void deck(Canvas c, int size, Song song, boolean playing) {
        Screen s = new Screen();
        s.song = song;
        s.arm = playing ? 1 : 0;
        turntable(c, size / 2f, size / 2f, size * .44f, s, size / 300f, false);
    }

    public static void spin(Canvas c, int size, Song song, float angle) {
        label(c, size / 2f, size / 2f, size * .44f, song, angle, size / 300f);
    }

    public static void heading(Canvas c, int w, int h, Song song, String player) {
        float k = Math.min(w / 300f, h / 118f);
        float x = w / 2f, top = (h - 118 * k) / 2;
        String title = song.title.toUpperCase();
        Paint measure = paint();
        measure.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        float size = 40 * k;
        measure.setTextSize(size);
        while (size > 24 * k && measure.measureText(title) > w - 8 * k) measure.setTextSize(size -= k);
        text(c, title, x, top + 40 * k, size, accent(song.art), true, Paint.Align.CENTER, w - 8 * k);
        spaced(c, player.toUpperCase(), x, top + 59 * k, 12 * k, 6 * k, 0xE6FFFFFF, w - 16 * k);
        text(c, "De: " + song.artist, x, top + 90 * k, 16 * k, 0xFFFFFFFF, false, Paint.Align.CENTER, w - 8 * k);
        text(c, "Disco: " + song.album, x, top + 111 * k, 16 * k, 0xFFFFFFFF, false, Paint.Align.CENTER, w - 8 * k);
    }

    /** La linea de color del video, con sus montanitas. */
    public static void wave(Canvas c, int w, int h, Song song, float time, boolean playing) {
        int accent = accent(song.art);
        float y = h - 3, from = w * .04f, to = w * .96f;
        Path path = new Path();
        path.moveTo(from, y);
        for (int i = 0; i <= 90; i++) {
            float x = i / 90f, high = 0;
            if (playing) for (int k = 0; k < 3; k++) {
                float at = .14f + .33f * k;
                float beat = Math.abs((float) Math.sin(time * (1 + k) + 2 * k));
                float far = (x - at) / .05f;
                high += beat * (h - 6) * (1 - .22f * k) * (float) Math.exp(-far * far);
            }
            path.lineTo(from + (to - from) * x, y - high);
        }
        path.lineTo(to, y);
        path.close();
        Paint p = fill(0xFF000000);
        p.setShader(new LinearGradient(from, 0, to, 0, new int[] {accent, 0xFFF2C14E, accent}, new float[] {0, .55f, 1},
            Shader.TileMode.CLAMP));
        c.drawPath(path, p);
        c.drawLine(from, y, to, y, line(accent, 2));
    }

    /** Los botones finos del video: -1 anterior, 0 pausa, 2 play, 1 siguiente. */
    public static void button(Canvas c, int size, int kind) {
        float u = size / 30f, x = size / 2f, y = size / 2f;
        Paint p = line(0xFFFFFFFF, 1.8f * u);
        if (kind == 0) {
            c.drawLine(x - 3.5f * u, y - 9 * u, x - 3.5f * u, y + 9 * u, p);
            c.drawLine(x + 3.5f * u, y - 9 * u, x + 3.5f * u, y + 9 * u, p);
            return;
        }
        Path t = new Path();
        float start = kind == -1 ? x - 4 * u : kind == 2 ? x - 6 * u : x - 9 * u;
        t.moveTo(start, y - 9 * u);
        t.lineTo(start + 13 * u, y);
        t.lineTo(start, y + 9 * u);
        t.close();
        c.drawPath(t, p);
        if (kind == 2) return;
        float stick = kind == -1 ? x - 9 * u : x + 9 * u;
        c.drawLine(stick, y - 9 * u, stick, y + 9 * u, p);
    }

    public static void progress(Canvas c, int w, int h, Song song, long position, long duration) {
        int accent = accent(song.art);
        float from = w * .04f, to = w * .96f, y = h * .3f, at = duration > 0 ? Math.min(1, position / (float) duration) : 0;
        float k = Math.min(w / 300f, h / 30f);
        c.drawLine(from, y, to, y, line(0x77FFFFFF, 2.2f * k));
        c.drawLine(from, y, from + (to - from) * at, y, line(accent, 2.2f * k));
        c.drawCircle(from + (to - from) * at, y, 5 * k, fill(0xFFFFFFFF));
        text(c, clock(position), to, h - 2, 12 * k, 0xE6FFFFFF, true, Paint.Align.RIGHT, 80 * k);
    }

    private static void part(Canvas c, int x, int y, Bitmap b) { c.drawBitmap(b, null, new RectF(x, y, x + b.getWidth(), y + b.getHeight()), paint()); }

    /** El widget entero en un solo dibujo, para la lista de widgets. */
    public static void preview(Canvas c, int w, int h) {
        Song s = new Song();
        s.title = "Tu canci\u00f3n";
        s.artist = "Tu artista";
        s.album = "Tu disco";
        widgetBack(c, w, h, s, 36);
        int size = Math.min(h - 20, Math.round(w * .46f)), left = Math.round(w * .46f), right = w - left - 14;
        Bitmap deck = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        deck(new Canvas(deck), size, s, true);
        spin(new Canvas(deck), size, s, -18);
        part(c, (left - size) / 2 + 10, (h - size) / 2, deck);
        Bitmap head = Bitmap.createBitmap(right, Math.round(h * .46f), Bitmap.Config.ARGB_8888);
        heading(new Canvas(head), right, head.getHeight(), s, "Newidget");
        part(c, left, 10, head);
        Bitmap line = Bitmap.createBitmap(right, Math.round(h * .11f), Bitmap.Config.ARGB_8888);
        wave(new Canvas(line), right, line.getHeight(), s, 1.3f, true);
        part(c, left, Math.round(h * .5f), line);
        int key = Math.round(h * .17f);
        int[] kinds = {-1, 0, 1};
        for (int i = 0; i < 3; i++) {
            Bitmap b = Bitmap.createBitmap(key, key, Bitmap.Config.ARGB_8888);
            button(new Canvas(b), key, kinds[i]);
            part(c, left + right * (i + 1) / 4 - key / 2, Math.round(h * .64f), b);
        }
        Bitmap bar = Bitmap.createBitmap(right, Math.round(h * .14f), Bitmap.Config.ARGB_8888);
        progress(new Canvas(bar), right, bar.getHeight(), s, 40000, 225000);
        part(c, left, Math.round(h * .83f), bar);
    }
}

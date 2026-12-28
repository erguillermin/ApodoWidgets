package com.blackbearblan.widgets.w.musica;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.ArrayList;
import java.util.List;

/** Los dibujos del widget con letra (tarjeta y vinilo) y de su pantalla grande (tocadiscos). */
final class KaraokeArt {
    private KaraokeArt() {}

    // la tarjeta se mide sobre este hueco; las capas del widget lo usan entero
    static final float LEFT = 16, WIDE = 728, HIGH = 510;
    static final float CARD_L = 205, CARD_T = 152, CARD = 338;
    static final float DISC_X = 552, DISC_Y = 322, DISC = 168, LABEL = 75;
    static final int BACK = 0xFF15181B;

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
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(width);
    }

    private static void font(float size, boolean bold) {
        p.setTextSize(size);
        p.setTextAlign(Paint.Align.LEFT);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
    }

    private static String fit(String s, float room) {
        if (p.measureText(s) <= room) return s;
        while (s.length() > 1 && p.measureText(s + "\u2026") > room) s = s.substring(0, s.length() - 1);
        return s + "\u2026";
    }

    /** La imagen cubre el hueco, recortada al centro, dentro de la forma que se pida. */
    private static void picture(Canvas c, Bitmap art, RectF box, float round, boolean circle) {
        c.save();
        Path clip = new Path();
        if (circle) clip.addCircle(box.centerX(), box.centerY(), box.width() / 2, Path.Direction.CW);
        else clip.addRoundRect(box, round, round, Path.Direction.CW);
        c.clipPath(clip);
        reset(0xFF2A2C31);
        c.drawRect(box, p);
        if (art != null) {
            float k = Math.max(box.width() / art.getWidth(), box.height() / art.getHeight());
            float w = art.getWidth() * k, h = art.getHeight() * k;
            reset(0xFFFFFFFF);
            c.drawBitmap(art, null, new RectF(box.centerX() - w / 2, box.centerY() - h / 2,
                box.centerX() + w / 2, box.centerY() + h / 2), p);
        }
        c.restore();
    }

    /** Lo que no se mueve: avatar, titulo y el disco de vinilo. Lienzo de WIDE x HIGH. */
    static void base(Canvas c, Bitmap face, String title, String artist) {
        c.save();
        c.translate(-LEFT, 0);
        picture(c, face, new RectF(40, 18, 176, 154), 0, true);
        // el destello de al lado del tiempo
        reset(0xFFC8C8CA);
        c.drawCircle(211, 36, 3.2f, p);
        c.drawCircle(219, 45, 2.6f, p);
        c.drawCircle(210, 50, 2f, p);
        font(37, true);
        String name = fit(title, artist.isEmpty() ? 525 : 390);
        reset(0xFFFFFFFF);
        font(37, true);
        c.drawText(name, 205, 116, p);
        float x = 205 + p.measureText(name);
        if (!artist.isEmpty()) {
            font(37, false);
            String who = fit("  \u00b7  " + artist, 732 - x);
            reset(0xFFA9AAAC);
            font(37, false);
            c.drawText(who, x - 4, 116, p);
        }
        reset(0xFF0C0C0E);
        c.drawCircle(DISC_X, DISC_Y, DISC, p);
        for (float r = DISC - 9; r > LABEL + 8; r -= 9) {
            line(((int) (r / 9)) % 3 == 0 ? 0xFF262629 : 0xFF17171A, 2.4f);
            c.drawCircle(DISC_X, DISC_Y, r, p);
        }
        c.restore();
    }

    /** El centro del disco, que es lo que gira. Cuadrado del lado de la imagen. */
    static void label(Canvas c, Bitmap art, float side) {
        picture(c, art, new RectF(0, 0, side, side), 0, true);
        reset(0x66000000);
        c.drawCircle(side / 2, side / 2, side / 2, p);
        reset(0xFF0C0C0E);
        c.drawCircle(side / 2, side / 2, side * .035f, p);
    }

    /** La caratula con su sombra de abajo y la pausa. Lienzo de WIDE x HIGH. */
    static void card(Canvas c, Bitmap art, boolean playing) {
        c.save();
        c.translate(-LEFT, 0);
        RectF box = new RectF(CARD_L, CARD_T, CARD_L + CARD, CARD_T + CARD);
        picture(c, art, box, 16, false);
        c.save();
        Path clip = new Path();
        clip.addRoundRect(box, 16, 16, Path.Direction.CW);
        c.clipPath(clip);
        reset(0xFF000000);
        p.setShader(new LinearGradient(0, CARD_T + CARD * .34f, 0, CARD_T + CARD,
            new int[] {0x00000000, 0xB4000000, 0xE6000000}, new float[] {0, .62f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(CARD_L, CARD_T + CARD * .34f, CARD_L + CARD, CARD_T + CARD, p);
        c.restore();
        reset(0xFFFFFFFF);
        if (playing) {
            c.drawRect(236, 187, 243, 215, p);
            c.drawRect(249, 187, 256, 215, p);
        } else {
            Path go = new Path();
            go.moveTo(237, 186);
            go.lineTo(262, 201);
            go.lineTo(237, 216);
            go.close();
            c.drawPath(go, p);
        }
        c.restore();
    }

    /** Palabras ya cantadas en blanco y las que faltan en gris; como mucho tres renglones. */
    static void words(Canvas c, String text, int sung) {
        c.save();
        c.translate(-LEFT, 0);
        reset(0xFFFFFFFF);
        font(31, true);
        float room = CARD - 40, space = p.measureText(" ");
        if (space <= 0) space = 9;
        List<List<String>> rows = new ArrayList<List<String>>();
        List<String> row = new ArrayList<String>();
        float used = 0;
        for (String word : text.trim().split("\\s+")) {
            float w = p.measureText(word);
            if (!row.isEmpty() && used + space + w > room) {
                rows.add(row);
                row = new ArrayList<String>();
                used = 0;
            }
            used += (row.isEmpty() ? 0 : space) + w;
            row.add(word);
        }
        rows.add(row);
        // si la frase es larga, se ensenan los tres renglones por donde va
        int current = 0;
        for (int i = 0, n = 0; i < rows.size(); i++) {
            n += rows.get(i).size();
            current = i;
            if (n >= sung) break;
        }
        int from = current / 3 * 3, to = Math.min(rows.size(), from + 3);
        int seen = 0;
        for (int i = 0; i < from; i++) seen += rows.get(i).size();
        float y = 468 - (to - from - 1) * 34;
        for (int i = from; i < to; i++, y += 34) {
            float x = 231;
            for (String word : rows.get(i)) {
                reset(seen++ < sung ? 0xFFFFFFFF : 0x55FFFFFF);
                font(31, true);
                c.drawText(fit(word, room), x, y, p);
                x += p.measureText(word) + space;
            }
        }
        c.restore();
    }

    // ---------------------------------------------------------------- pantalla grande, sobre 720 de ancho

    static final class Screen {
        Bitmap art;             // la foto del artista o, si no hay, la caratula
        BitmapShader behind;    // la misma, desenfocada y repetida en espejo
        int small;              // lado de esa copia pequena
        float turn, drift, wave;
        boolean playing, liked;
        long position, duration;
    }

    static final class Zones {
        final RectF close = new RectF(), share = new RectF(), save = new RectF(), back = new RectF(),
            play = new RectF(), next = new RectF(), more = new RectF(), bar = new RectF();
        float s, ox, top, low;  // escala y desplazamientos
    }

    static Zones zones(float width, float height, float top, float bottom) {
        Zones z = new Zones();
        float room = height - top - bottom;
        float s = Math.min(width / 720f, room / 1230f);
        z.s = s;
        z.ox = (width - 720 * s) / 2;
        z.top = top;
        z.low = top + room - 1280 * s + 40 * s;       // los botones van pegados abajo
        set(z.close, z, 0, 0, 130, 115, z.top);
        set(z.share, z, 590, 0, 720, 115, z.top);
        set(z.bar, z, 60, 995, 660, 1075, z.low);
        set(z.save, z, 20, 1080, 135, 1180, z.low);
        set(z.back, z, 160, 1075, 275, 1185, z.low);
        set(z.play, z, 290, 1065, 430, 1195, z.low);
        set(z.next, z, 445, 1075, 560, 1185, z.low);
        set(z.more, z, 590, 1080, 705, 1180, z.low);
        return z;
    }

    private static void set(RectF r, Zones z, float a, float b, float c, float d, float dy) {
        r.left = z.ox + a * z.s;
        r.right = z.ox + c * z.s;
        r.top = dy + b * z.s;
        r.bottom = dy + d * z.s;
    }

    /** Copia pequena y desenfocada para el fondo. */
    static Bitmap blurred(Bitmap art) {
        int n = 96;
        Bitmap tiny = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        picture(new Canvas(tiny), art, new RectF(0, 0, n, n), 0, false);
        int[] a = new int[n * n], b = new int[n * n];
        tiny.getPixels(a, 0, n, 0, 0, n, n);
        for (int pass = 0; pass < 2; pass++) {
            boolean across = pass % 2 == 0;
            for (int y = 0; y < n; y++)
                for (int x = 0; x < n; x++) {
                    int r = 0, g = 0, bl = 0;
                    for (int d = -2; d <= 2; d++) {
                        int xx = across ? Math.max(0, Math.min(n - 1, x + d)) : x;
                        int yy = across ? y : Math.max(0, Math.min(n - 1, y + d));
                        int v = a[yy * n + xx];
                        r += v >> 16 & 255;
                        g += v >> 8 & 255;
                        bl += v & 255;
                    }
                    b[y * n + x] = 0xFF000000 | r / 5 << 16 | g / 5 << 8 | bl / 5;
                }
            int[] swap = a;
            a = b;
            b = swap;
        }
        return Bitmap.createBitmap(a, n, n, Bitmap.Config.ARGB_8888);
    }

    private static final Matrix spin = new Matrix();

    static void screen(Canvas c, float width, float height, Zones z, Screen state) {
        float s = z.s;
        reset(0xFF1D1918);
        c.drawRect(0, 0, width, height, p);
        if (state.behind != null) {
            // el fondo da vueltas despacio alrededor del centro
            float k = width * .7f / state.small;
            spin.setScale(k, k);
            spin.postTranslate(width / 2 - state.small * k / 2, height / 2 - state.small * k / 2);
            spin.postRotate(state.drift, width / 2, height / 2);
            state.behind.setLocalMatrix(spin);
            reset(0xFF000000);
            p.setShader(state.behind);
            c.drawRect(0, 0, width, height, p);
        }
        reset(0x80120D0C);
        c.drawRect(0, 0, width, height, p);

        c.save();
        c.translate(z.ox, z.top);
        c.scale(s, s);
        line(0xFFFFFFFF, 3.2f);
        Path chevron = new Path();
        chevron.moveTo(69, 35);
        chevron.lineTo(51, 52);
        chevron.lineTo(69, 70);
        c.drawPath(chevron, p);
        line(0xFFFFFFFF, 3.2f);
        c.drawArc(new RectF(635, 36, 669, 70), -20, 300, false, p);
        c.drawLine(652, 53, 669, 36, p);
        c.drawLine(658, 36, 669, 36, p);
        c.drawLine(669, 36, 669, 47, p);
        c.restore();

        // el disco se queda entre la cabecera y los botones
        float middle = z.top + (z.low - z.top) * .45f;
        c.save();
        c.translate(z.ox, middle);
        c.scale(s, s);
        reset(0x0EFFFFFF);
        c.drawCircle(360, 586, 296, p);
        reset(0x12FFFFFF);
        c.drawCircle(360, 586, 284, p);
        reset(0xFF17141A);
        c.drawCircle(360, 586, 274, p);
        for (float r = 268; r > 196; r -= 7) {
            line(0x12FFFFFF, 1.4f);
            c.drawCircle(360, 586, r, p);
        }
        reset(0xFF050406);
        c.drawCircle(360, 586, 193, p);
        c.save();
        c.rotate(state.turn, 360, 586);
        picture(c, state.art, new RectF(173, 399, 547, 773), 0, true);
        c.restore();
        arm(c);
        c.restore();

        c.save();
        c.translate(z.ox, z.low);
        c.scale(s, s);
        bars(c, state);
        float part = state.duration > 0 ? Math.min(1f, state.position / (float) state.duration) : 0;
        reset(0x55FFFFFF);
        c.drawRect(83, 1035, 636, 1037.5f, p);
        reset(0xCCFFFFFF);
        c.drawRect(83, 1035, 83 + 553 * part, 1037.5f, p);
        reset(0xFFFFFFFF);
        c.drawCircle(83 + 553 * part, 1036, 8, p);
        reset(0xE0FFFFFF);
        font(19, false);
        c.drawText(time(state.position), 15, 1043, p);
        c.drawText(time(state.duration), 658, 1043, p);

        reset(0xFFFFFFFF);
        if (state.liked) {
            // ya guardada: una marca en vez de la flecha
            line(0xFFFFFFFF, 4);
            c.drawLine(58, 1131, 65, 1138, p);
            c.drawLine(65, 1138, 78, 1122, p);
        } else {
            c.drawRect(64, 1117, 71, 1129, p);
            Path down = new Path();
            down.moveTo(57, 1128);
            down.lineTo(78, 1128);
            down.lineTo(67.5f, 1139);
            down.close();
            c.drawPath(down, p);
            c.drawRect(56, 1143, 79, 1147, p);
        }
        reset(0xFFFFFFFF);
        triangle(c, 213, 1131, -1);
        triangle(c, 237, 1131, -1);
        triangle(c, 479, 1131, 1);
        triangle(c, 503, 1131, 1);
        line(0xFFFFFFFF, 1.8f);
        c.drawCircle(358, 1130, 59, p);
        reset(0xFFFFFFFF);
        if (state.playing) {
            c.drawRoundRect(new RectF(337, 1103, 352, 1157), 3, 3, p);
            c.drawRoundRect(new RectF(364, 1103, 379, 1157), 3, 3, p);
        } else triangle(c, 362, 1130, 2.1f);
        reset(0xFFFFFFFF);
        for (int i = 0; i < 3; i++) c.drawCircle(638 + i * 11, 1131, 3.6f, p);
        c.restore();
    }

    private static String time(long ms) {
        long s = Math.max(0, ms / 1000);
        return (s / 60 < 10 ? "0" : "") + s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    private static void triangle(Canvas c, float x, float y, float way) {
        float k = Math.abs(way), d = way < 0 ? -1 : 1;
        Path t = new Path();
        t.moveTo(x - 13 * k * d, y - 15 * k);
        t.lineTo(x + 13 * k * d, y);
        t.lineTo(x - 13 * k * d, y + 15 * k);
        t.close();
        c.drawPath(t, p);
    }

    /** El brazo de la aguja, por encima del disco. */
    private static void arm(Canvas c) {
        reset(0x33FFFFFF);
        c.drawCircle(359, 150, 34, p);
        line(0xFFFFFFFF, 12.5f);
        Path arm = new Path();
        arm.moveTo(359, 150);
        arm.cubicTo(368, 185, 375, 240, 386, 285);
        arm.cubicTo(393, 320, 418, 345, 452, 370);
        c.drawPath(arm, p);
        reset(0xFFFFFFFF);
        c.drawCircle(359, 150, 20, p);
        reset(0xFFD9D5D8);
        c.drawCircle(359, 150, 9, p);
        c.save();
        c.rotate(35, 472, 390);
        reset(0xFFF4F2F4);
        c.drawRoundRect(new RectF(445, 377, 501, 405), 5, 5, p);
        c.restore();
    }

    /** Las barritas que bailan mientras suena. */
    private static void bars(Canvas c, Screen state) {
        long step = (long) (state.wave / 90);
        reset(0xFFFFFFFF);
        for (int i = 0; i < 11; i++) {
            double n = Math.sin((step * 12.9898 + i * 78.233)) * 43758.5453;
            float random = (float) (n - Math.floor(n));
            float envelope = 1 - Math.abs(i - 5) / 7f;
            float h = state.playing ? 6 + 94 * envelope * (.15f + .85f * random) : 6;
            if (i == 0 || i == 10) h = Math.min(h, 10);
            float x = 307 + i * 10.4f;
            c.drawRoundRect(new RectF(x, 953 - h / 2, x + 5, 953 + h / 2), 2, 2, p);
        }
    }
}

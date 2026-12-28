package com.blackbearblan.widgets.w.musica;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

import com.blackbearblan.widgets.T;

import java.util.ArrayList;
import java.util.List;

/** La biblioteca clara y el reproductor que sube desde abajo. Mide 390 de ancho. */
public final class BiblioArt {
    private BiblioArt() {}

    static final float WIDE = 390, COVER = 150, GAP = 16, EDGE = 22;
    static final int INK = 0xFF1C1B1F, GREY = 0xFF8E8E93, PAPER = 0xFFF2F1F4, SHEET = 0xFFF6F5F8;

    /** Lo que se ve en un momento dado. */
    static final class State {
        List<VinilArt.Song> recent = new ArrayList<VinilArt.Song>(), artists = new ArrayList<VinilArt.Song>();
        VinilArt.Song song = new VinilArt.Song();
        float scroll1, scroll2;
        float open;                      // 0 biblioteca, 1 reproductor
        int tab;                         // 0 biblioteca, 1 buscar, 2 favoritas
        boolean playing, allowed = true, liked;
        String listName = "";          // si hay lista del reproductor, va donde los artistas
        long position, duration;
        float speed = 1;
        int sleep;                       // minutos
    }

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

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

    private static int fade(int color, float a) {
        return (int) ((color >>> 24) * Math.max(0, Math.min(1, a))) << 24 | (color & 0xFFFFFF);
    }

    private static float mix(float a, float b, float t) { return a + (b - a) * t; }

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

    private static void play(Canvas c, float x, float y, float r, boolean playing, int alpha) {
        reset(fade(INK, alpha / 255f));
        c.drawCircle(x, y, r, p);
        VinilArt.pause(c, x, y, r * .36f, playing, fade(0xFFFFFFFF, alpha / 255f));
    }

    private static void cross(Canvas c, float x, float y, float a, int color) {
        line(color, 2);
        c.drawLine(x - a, y - a, x + a, y + a, p);
        c.drawLine(x - a, y + a, x + a, y - a, p);
    }

    private static void row(Canvas c, List<VinilArt.Song> songs, float scroll, float top, boolean artists) {
        for (int i = 0; i < songs.size(); i++) {
            float x = EDGE + i * (COVER + GAP) - scroll;
            if (x > WIDE || x + COVER < 0) continue;
            VinilArt.Song s = songs.get(i);
            VinilArt.cover(c, s.art, new RectF(x, top, x + COVER, top + COVER), 14);
            text(c, artists ? s.artist : s.title, x, top + COVER + 22, 13.5f, INK, false, Paint.Align.LEFT, COVER);
            text(c, artists ? s.album : s.artist, x, top + COVER + 40, 11.5f, GREY, false, Paint.Align.LEFT, COVER);
        }
    }

    /** Donde empieza la segunda fila; en pantallas bajas se arrima. */
    static float second(float high) { return Math.min(440, Math.max(380, high - 180 - COVER - 50)); }

    static float limit(int count) { return Math.max(0, EDGE * 2 + count * (COVER + GAP) - GAP - WIDE); }

    static void library(Canvas c, float high, State s) {
        reset(PAPER);
        c.drawRect(0, 0, WIDE, high, p);
        String[] names = T.en() ? new String[] {"Music", "Search", "Favourites"} : new String[] {"M\u00fasica", "Buscar", "Favoritas"};
        text(c, names[s.tab], EDGE, 62, 32, INK, true, Paint.Align.LEFT, 0);
        // ajustes (persona) y salir
        line(INK, 1.8f);
        c.drawCircle(305, 46, 5, p);
        c.drawArc(new RectF(295, 54, 315, 72), 200, 140, false, p);
        cross(c, 354, 52, 8, INK);

        boolean empty = s.recent.isEmpty();
        text(c, s.tab == 0 ? (T.en() ? "Recent" : "Recientes") : (T.en() ? "Songs" : "Canciones"), EDGE, 112, 19, INK, true, Paint.Align.LEFT, 0);
        if (empty) {
            text(c, s.tab == 2 ? (T.en() ? "Tap the heart in the player to save songs" : "Toca el coraz\u00f3n del reproductor para guardarlas")
                : (T.en() ? "Play some music and it will show up here" : "Pon m\u00fasica y aqu\u00ed ir\u00e1 apareciendo"), EDGE, 170, 13.5f, GREY, false, Paint.Align.LEFT, WIDE - 44);
        } else row(c, s.recent, s.scroll1, 130, false);
        float two = second(high);
        if (!s.artists.isEmpty()) {
            text(c, !s.listName.isEmpty() ? s.listName : T.en() ? "Artists" : "Artistas", EDGE, two - 18, 19, INK, true, Paint.Align.LEFT, WIDE - 44);
            row(c, s.artists, s.scroll2, two, true);
        }

        // el mini reproductor y la barra de abajo tapan lo que no quepa
        reset(PAPER);
        c.drawRect(0, high - 176, WIDE, high, p);
        line(0x14000000, 1);
        c.drawLine(EDGE, high - 176, WIDE - EDGE, high - 176, p);
        reset(0xFFFFFFFF);
        c.drawRect(0, high - 76, WIDE, high, p);
        tabs(c, high, s.tab);
    }

    private static float bottom(float high) { return high >= 400 ? 76 : 0; }

    /** Donde empieza el mini reproductor del widget. */
    static float mini(float high) { return high - bottom(high) - 88; }

    private static void shelf(Canvas c, List<VinilArt.Song> songs, float top, float size, boolean captions, boolean artists) {
        for (int i = 0; i < songs.size(); i++) {
            float x = EDGE + i * (size + 12);
            if (x > WIDE) break;
            VinilArt.Song s = songs.get(i);
            VinilArt.cover(c, s.art, new RectF(x, top, x + size, top + size), size * .1f);
            if (!captions) continue;
            text(c, artists ? s.artist : s.title, x, top + size + 18, 12.5f, INK, false, Paint.Align.LEFT, size);
            text(c, artists ? s.album : s.artist, x, top + size + 34, 11, GREY, false, Paint.Align.LEFT, size);
        }
    }

    /** El widget: ocupa todo su hueco y ensena mas o menos cosas segun el alto. */
    static void widget(Canvas c, float high, State s) {
        reset(PAPER);
        c.drawRect(0, 0, WIDE, high, p);
        float head = high >= 340 ? 72 : high >= 190 ? 46 : 0, low = bottom(high), mini = mini(high);
        if (head > 0) text(c, T.en() ? "Music" : "M\u00fasica", EDGE, head - (head > 50 ? 18 : 12), head > 50 ? 30 : 22, INK, true, Paint.Align.LEFT, 0);
        float room = mini - head;
        // dos filas si caben, si no una, y con poco sitio solo las portadas
        float two = Math.min(COVER, (room - 2 * 72) / 2);
        if (two >= 84 && !s.artists.isEmpty()) {
            text(c, T.en() ? "Recent" : "Recientes", EDGE, head + 18, 17, INK, true, Paint.Align.LEFT, 0);
            shelf(c, s.recent, head + 28, two, true, false);
            float next = head + 72 + two;
            text(c, !s.listName.isEmpty() ? s.listName : T.en() ? "Artists" : "Artistas", EDGE, next + 18, 17, INK, true, Paint.Align.LEFT, WIDE - 44);
            shelf(c, s.artists, next + 28, two, true, true);
        } else if (room - 74 >= 76) {
            text(c, T.en() ? "Recent" : "Recientes", EDGE, head + 18, 17, INK, true, Paint.Align.LEFT, 0);
            shelf(c, s.recent, head + 28, Math.min(COVER, room - 74), true, false);
        } else if (room >= 44) shelf(c, s.recent, head + 4, Math.min(COVER, room - 10), false, false);

        line(0x14000000, 1);
        c.drawLine(EDGE, mini, WIDE - EDGE, mini, p);
        VinilArt.cover(c, s.song.art, new RectF(EDGE, mini + 12, EDGE + 64, mini + 76), 10);
        text(c, s.song.title, 98, mini + 40, 15, INK, true, Paint.Align.LEFT, 215);
        text(c, s.song.artist, 98, mini + 60, 12, GREY, false, Paint.Align.LEFT, 215);
        play(c, 345, mini + 44, 22, s.playing, 255);

        if (low == 0) return;
        reset(0xFFFFFFFF);
        c.drawRect(0, high - low, WIDE, high, p);
        tabs(c, high, 0);
    }

    private static void tabs(Canvas c, float high, int tab) {
        String[] bar = T.en() ? new String[] {"Library", "Search", "Favourites", "Player"} : new String[] {"Biblioteca", "Buscar", "Favoritas", "Reproductor"};
        for (int i = 0; i < 4; i++) {
            float x = WIDE * (i + .5f) / 4, y = high - 48;
            int color = i == tab ? INK : 0xFFB0B0B6;
            line(color, 1.8f);
            if (i == 0) {
                c.drawRoundRect(new RectF(x - 11, y - 9, x, y + 9), 2, 2, p);
                c.drawRoundRect(new RectF(x, y - 9, x + 11, y + 9), 2, 2, p);
            } else if (i == 1) {
                c.drawCircle(x - 2, y - 2, 8, p);
                c.drawLine(x + 4, y + 4, x + 10, y + 10, p);
            } else if (i == 2) VinilArt.heart(c, x, y, 8, false, color);
            else {
                c.drawCircle(x - 5, y + 6, 4, p);
                c.drawLine(x - 1, y + 6, x - 1, y - 9, p);
                c.drawLine(x - 1, y - 9, x + 9, y - 6, p);
            }
            text(c, bar[i], x, high - 22, 10.5f, color, false, Paint.Align.CENTER, WIDE / 4 - 6);
        }
    }

    /** La hoja del reproductor: s.open va de 0 (mini) a 1 (entera). */
    static void player(Canvas c, float high, State s) {
        float t = s.open, late = Math.max(0, Math.min(1, (t - .45f) / .55f));
        // el fondo se oscurece
        reset(fade(0x42000000, t));
        if (t > 0) c.drawRect(0, 0, WIDE, high, p);
        float top = mix(high - 176, 14, t);
        reset(fade(SHEET, Math.min(1, t * 4)));
        c.drawRoundRect(new RectF(0, top, WIDE, t < 1 ? mix(high - 76, high + 40, t) : high + 40), 30 * t, 30 * t, p);

        float big = Math.min(342, high - 440);
        float size = mix(64, big, t), x = mix(EDGE, (WIDE - big) / 2, t), y = mix(high - 160, 72, t);
        VinilArt.cover(c, s.song.art, new RectF(x, y, x + size, y + size), mix(10, 20, t));

        float below = 72 + big;
        // el titulo pasa de la izquierda al centro
        p.setTextSize(mix(14, 20, t));
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        float width = Math.min(p.measureText(s.song.title), t > 0 ? mix(200, 340, t) : 200);
        float tx = mix(98, WIDE / 2 - width / 2, t);
        text(c, s.song.title, tx, mix(high - 132, below + 48, t), mix(14, 20, t), INK, true, Paint.Align.LEFT, mix(200, 340, t));
        p.setTextSize(mix(11.5f, 14, t));
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        float narrow = Math.min(p.measureText(s.song.artist), 200);
        text(c, s.song.artist, mix(98, WIDE / 2 - narrow / 2, t), mix(high - 112, below + 74, t), mix(11.5f, 14, t), GREY, false, Paint.Align.LEFT, mix(200, 340, t));

        play(c, mix(345, WIDE / 2, t), mix(high - 128, below + 190, t), mix(21, 34, t), s.playing, 255);

        if (late <= 0) return;
        // cerrar la hoja y salir
        line(fade(INK, late), 2.4f);
        c.drawLine(24, 40, 33, 49, p);
        c.drawLine(33, 49, 42, 40, p);
        cross(c, WIDE - 33, 44, 8, fade(INK, late));
        VinilArt.heart(c, WIDE / 2, 44, 11, s.liked, fade(s.liked ? 0xFFE5484D : INK, late));

        float by = below + 114, part = s.duration > 0 ? Math.max(0, Math.min(1, s.position / (float) s.duration)) : 0;
        line(fade(0xFFD6D5DA, late), 3.5f);
        c.drawLine(28, by, WIDE - 28, by, p);
        line(fade(INK, late), 3.5f);
        c.drawLine(28, by, 28 + (WIDE - 56) * part, by, p);
        text(c, VinilArt.clock(s.position), 28, by + 22, 11, fade(GREY, late), false, Paint.Align.LEFT, 0);
        text(c, "-" + VinilArt.clock(Math.max(0, s.duration - s.position)), WIDE - 28, by + 22, 11, fade(GREY, late), false, Paint.Align.RIGHT, 0);

        float cy = below + 190;
        for (int way = -1; way <= 1; way += 2) {
            float cx = WIDE / 2 + way * 82;
            line(fade(INK, late), 2);
            c.drawArc(new RectF(cx - 15, cy - 15, cx + 15, cy + 15), way < 0 ? -60 : -120, way * 300, false, p);
            // punta de flecha arriba
            float ax = cx + way * 1;
            Path tip = new Path();
            tip.moveTo(ax + way * 8, cy - 15);
            tip.lineTo(ax, cy - 20);
            tip.lineTo(ax, cy - 10);
            tip.close();
            reset(fade(INK, late));
            c.drawPath(tip, p);
            text(c, "15", cx, cy + 4.5f, 11.5f, fade(INK, late), true, Paint.Align.CENTER, 0);
            VinilArt.skip(c, WIDE / 2 + way * 150, cy, 7, way, fade(INK, late));
        }

        float low = high - 46;
        int soft = fade(0xFF6E6D73, late);
        String speed = (s.speed == (int) s.speed ? (int) s.speed + ".0" : String.valueOf(s.speed)) + "x";
        text(c, speed, 42, low + 5, 15, soft, true, Paint.Align.CENTER, 0);
        // luna: temporizador
        Path moon = new Path();
        moon.moveTo(118, low - 9);
        moon.cubicTo(104, low - 8, 104, low + 10, 119, low + 10);
        moon.cubicTo(124, low + 10, 128, low + 7, 129, low + 3);
        moon.cubicTo(118, low + 6, 112, low - 3, 118, low - 9);
        moon.close();
        line(s.sleep > 0 ? fade(0xFF3D7BFF, late) : soft, 1.8f);
        c.drawPath(moon, p);
        if (s.sleep > 0) text(c, s.sleep + " min", 116, low + 28, 10, fade(0xFF3D7BFF, late), false, Paint.Align.CENTER, 0);
        text(c, T.en() ? "Lyrics" : "Letra", WIDE / 2, low + 5, 15, soft, true, Paint.Align.CENTER, 80);
        // salida de sonido
        int blue = fade(0xFF3D7BFF, late);
        line(blue, 1.8f);
        c.drawArc(new RectF(263, low - 11, 285, low + 11), 140, 260, false, p);
        c.drawArc(new RectF(268, low - 6, 280, low + 6), 140, 260, false, p);
        Path up = new Path();
        up.moveTo(274, low + 2);
        up.lineTo(281, low + 11);
        up.lineTo(267, low + 11);
        up.close();
        reset(blue);
        c.drawPath(up, p);
        reset(soft);
        for (int i = -1; i <= 1; i++) c.drawCircle(348 + i * 8, low, 2.4f, p);
    }

    /** Dibujo con canciones de muestra, para el menu de la aplicacion. */
    public static void preview(Canvas c, float high) {
        State s = new State();
        for (int i = 0; i < 3; i++) {
            VinilArt.Song one = new VinilArt.Song();
            one.title = (T.en() ? "Song " : "Canci\u00f3n ") + (i + 1);
            one.artist = (T.en() ? "Artist " : "Artista ") + (i + 1);
            one.art = Art.placeholder();
            s.recent.add(one);
            s.artists.add(one);
        }
        s.song = s.recent.get(0);
        library(c, high, s);
        player(c, high, s);
    }
}

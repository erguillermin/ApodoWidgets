package com.blackbearblan.widgets.w.deporte;

import android.graphics.*;

/** Dibuja el widget: podio, progreso o los partidos de tu equipo. */
final class Tabla {
    private Tabla() {}

    static final class Team {
        String name = "", tag = "";
        int value;
        Bitmap logo;
        int[] line = new int[0];
    }

    static final class Game {
        String when = "", rival = "", score = "";
        int result; // 1 gano, 0 empate, -1 perdio, 2 por jugar
        Bitmap logo;
    }

    static final class Scorer {
        String name = "";
        int goals;
        Bitmap face, logo;
    }

    static final class Model {
        String league = "", teamName = "", unit = "pts", message = "", updated = "";
        int win = 3; // lo que suma una victoria en la linea
        Team[] top = new Team[0];
        Game[] games = new Game[0];
        Scorer[] scorers = new Scorer[0];
        int teamPlace, teamValue;
        Bitmap teamLogo;
    }

    static final int[] LINES = {0xFF45C486, 0xFFC9B79C, 0xFF8FA6B8};
    // puestos en grises, sin colores vivos
    private static final int[] PILLS = {0xFFD9DDDE, 0xFFBCC2C4, 0xFFA1A8AB};
    static final String[] TABS = {"Liga", "Progreso", "Mi equipo"};

    private static final class Pen {
        Canvas c;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        float k;
        int ink, soft, card;
        boolean light;

        void box(float l, float t, float r, float b, float round, int color) {
            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            p.setColor(color);
            c.drawRoundRect(new RectF(l, t, r, b), round, round, p);
            if (color == card && b - t > 8 * k) { // borde fino de las tarjetas de cristal
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(k);
                p.setColor(card);
                c.drawRoundRect(new RectF(l, t, r, b), round, round, p);
                p.setStyle(Paint.Style.FILL);
            }
        }

        /** Fondo oscuro verdoso con el resplandor ambar abajo a la derecha, o claro. */
        void backdrop(float w, float h, float round, boolean light, int alpha) {
            RectF all = new RectF(0, 0, w, h);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF000000);
            p.setShader(new LinearGradient(0, 0, 0, h, alpha << 24 | (light ? 0xF4F6F6 : 0x102120),
                alpha << 24 | (light ? 0xE9ECEB : 0x0B1516), Shader.TileMode.CLAMP));
            c.drawRoundRect(all, round, round, p);
            int warm = light ? 0xE8B27A : 0x6A3C17;
            p.setShader(new RadialGradient(w * .98f, h * .74f, w * .8f, (alpha * 9 / 10) << 24 | warm, warm,
                Shader.TileMode.CLAMP));
            c.drawRoundRect(all, round, round, p);
            p.setShader(null);
        }

        void text(String s, float x, float y, float size, int color, Paint.Align align, boolean bold, float room) {
            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            p.setColor(color);
            p.setTextSize(size);
            p.setTextAlign(align);
            p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
            if (p.measureText(s) > room) {
                while (s.length() > 1 && p.measureText(s + "\u2026") > room) s = s.substring(0, s.length() - 1);
                s = s + "\u2026";
            }
            c.drawText(s, x, y, p);
        }

        /** Foto o escudo en un circulo; sin imagen, las iniciales. */
        void badge(Bitmap b, String name, float x, float y, float r, boolean crop) {
            box(x - r, y - r, x + r, y + r, r, card);
            if (b == null) {
                text(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(), x, y + r * .35f, r, ink,
                    Paint.Align.CENTER, true, r * 2);
                return;
            }
            float inner = crop ? r : r * .72f;
            float scale = crop ? Math.max(inner * 2 / b.getWidth(), inner * 2 / b.getHeight())
                : Math.min(inner * 2 / b.getWidth(), inner * 2 / b.getHeight());
            float w = b.getWidth() * scale, h = b.getHeight() * scale;
            if (!crop) {
                p.setColor(0xFFFFFFFF);
                c.drawBitmap(b, null, new RectF(x - w / 2, y - h / 2, x + w / 2, y + h / 2), p);
                return;
            }
            Bitmap round = Bitmap.createBitmap((int) (r * 2), (int) (r * 2), Bitmap.Config.ARGB_8888);
            Canvas inside = new Canvas(round);
            Paint q = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            inside.drawCircle(r, r, r, q);
            q.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            inside.drawBitmap(b, null, new RectF(r - w / 2, r - h / 2, r + w / 2, r + h / 2), q);
            p.setColor(0xFFFFFFFF);
            c.drawBitmap(round, null, new RectF(x - r, y - r, x + r, y + r), p);
        }
    }

    /**
     * u = pixeles por dp. tab 0 liga, 1 progreso, 2 mi equipo. light = fondo blanco.
     * alpha = opacidad del fondo (0-255). ink = color de letra, 0 para automatico.
     */
    static Bitmap draw(int w, int h, float u, int tab, boolean light, int alpha, int ink, Model m) {
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Pen d = new Pen();
        d.c = new Canvas(out);
        d.k = Math.min(u, Math.min(w / 320f, h / 330f));
        float k = d.k;
        d.light = light;
        d.ink = ink != 0 ? ink : light ? 0xFF15181D : 0xFFFFFFFF;
        d.soft = (d.ink & 0xFFFFFF) | 0x8C000000;
        d.card = light ? 0x12000000 : 0x17FFFFFF;
        d.backdrop(w, h, 28 * u, light, alpha);

        // pestanas; la franja de arriba mide 40dp, igual que las zonas que se tocan
        float bar = 40 * u, right = w - 40 * u;
        d.box(8 * u, 6 * u, right, bar - 2 * u, 17 * u, d.card);
        float each = (right - 8 * u) / 3;
        for (int i = 0; i < 3; i++) {
            float x = 8 * u + each * i;
            if (i == tab) d.box(x + 3 * u, 9 * u, x + each - 3 * u, bar - 5 * u, 14 * u, light ? 0x1F000000 : 0x33FFFFFF);
            d.text(TABS[i], x + each / 2, 27 * u, 12 * u, i == tab ? d.ink : d.soft, Paint.Align.CENTER, i == tab, each);
        }
        // boton de ajustes: tres controles
        float gx = w - 22 * u;
        for (int i = 0; i < 3; i++) {
            float y = 14 * u + i * 6 * u;
            d.box(gx - 9 * u, y - u * .7f, gx + 9 * u, y + u * .7f, u, d.soft);
            float knob = gx + (i == 1 ? 4 : -4) * u;
            d.box(knob - 2.4f * u, y - 2.4f * u, knob + 2.4f * u, y + 2.4f * u, 3 * u, d.ink);
        }

        float y = bar + 6 * k;
        d.text(tab == 2 ? m.teamName : m.league, 16 * k, y + 14 * k, 15 * k, d.ink, Paint.Align.LEFT, true, w - 32 * k);
        y += 22 * k;
        if (!m.message.isEmpty()) {
            d.text(m.message, w / 2f, (y + h) / 2, 13 * k, d.soft, Paint.Align.CENTER, false, w - 30 * k);
            return out;
        }
        if (tab == 0) league(d, m, w, y, h);
        else if (tab == 1) progress(d, m, w, y, h);
        else team(d, m, w, y, h);
        return out;
    }

    private static void league(Pen d, Model m, float w, float y, float h) {
        float k = d.k;
        boolean faces = m.scorers.length > 0;
        float bottom = faces ? h - 108 * k : h - 12 * k;
        float column = (w - 32 * k) / 3;
        int[] order = {1, 0, 2};
        float[] step = {1f, .72f, .56f};
        float tallest = Math.max(30 * k, bottom - y - 92 * k);
        for (int slot = 0; slot < 3; slot++) {
            int place = order[slot];
            if (place >= m.top.length) continue;
            Team t = m.top[place];
            float cx = 16 * k + column * (slot + .5f);
            float high = tallest * step[place];
            float base = bottom - high;
            // peldano con degradado que se apaga hacia abajo
            d.p.setColor(0xFFFFFFFF);
            d.p.setShader(new LinearGradient(0, base, 0, bottom, (d.ink & 0xFFFFFF) | 0x40000000,
                d.ink & 0xFFFFFF, Shader.TileMode.CLAMP));
            d.c.drawRoundRect(new RectF(cx - column / 2 + 2 * k, base, cx + column / 2 - 2 * k, bottom), 10 * k, 10 * k, d.p);
            d.p.setShader(null);
            d.text(String.valueOf(place + 1), cx, base + Math.min(high * .7f, 40 * k), 30 * k, d.soft, Paint.Align.CENTER, true, column);
            d.badge(t.logo, t.name, cx, base - 66 * k, 22 * k, false);
            d.text(t.name, cx, base - 30 * k, 11 * k, d.ink, Paint.Align.CENTER, false, column - 6 * k);
            d.box(cx - 30 * k, base - 24 * k, cx + 30 * k, base - 6 * k, 6 * k, PILLS[place]);
            d.text(t.value + " " + m.unit, cx, base - 11 * k, 11.5f * k, 0xFF0B1416, Paint.Align.CENTER, true, 58 * k);
        }
        if (!faces) return;
        d.text("M\u00e1ximos goleadores", 16 * k, h - 88 * k, 12 * k, d.soft, Paint.Align.LEFT, false, w);
        for (int i = 0; i < m.scorers.length && i < 3; i++) {
            Scorer s = m.scorers[i];
            float cx = 16 * k + column * (i + .5f), cy = h - 54 * k;
            d.badge(s.face, s.name, cx, cy, 24 * k, true);
            if (s.logo != null) d.badge(s.logo, "", cx + 19 * k, cy + 15 * k, 10 * k, false);
            d.text(s.name, cx, h - 17 * k, 10.5f * k, d.ink, Paint.Align.CENTER, false, column - 4 * k);
            d.text(s.goals + (s.goals == 1 ? " gol" : " goles"), cx, h - 5 * k, 10 * k, d.soft, Paint.Align.CENTER, false, column);
        }
    }

    private static void progress(Pen d, Model m, float w, float y, float h) {
        float k = d.k;
        float cardsTop = h - 100 * k, end = cardsTop - 8 * k;
        float high = y + 72 * k, low = end - 34 * k;
        int most = 1, games = 2;
        for (Team t : m.top) {
            games = Math.max(games, t.line.length);
            for (int v : t.line) most = Math.max(most, v);
        }
        d.box(10 * k, y, w - 10 * k, end, 18 * k, d.card);
        float from = 22 * k, to = w - 22 * k;
        Team leader = m.top.length > 0 ? m.top[0] : new Team();
        int played = Math.max(0, leader.line.length - 1), won = 0;
        for (int g = 1; g < leader.line.length; g++) if (leader.line[g] - leader.line[g - 1] == m.win) won++;
        d.text("L\u00edder \u00b7 " + leader.name, from, y + 20 * k, 12 * k, d.ink, Paint.Align.LEFT, false, w - 140 * k);
        d.text(leader.value + " " + m.unit, from, y + 42 * k, 21 * k, d.ink, Paint.Align.LEFT, true, w / 2);
        if (played > 0) {
            int last = leader.line[played] - leader.line[Math.max(0, played - 5)];
            d.text("+" + last + " en los \u00faltimos " + Math.min(5, played), from, y + 59 * k, 12 * k, LINES[0],
                Paint.Align.LEFT, true, w);
        }
        d.box(to - 66 * k, y + 8 * k, to, y + 28 * k, 7 * k, d.card);
        d.text("Temporada", to - 33 * k, y + 22 * k, 10 * k, d.ink, Paint.Align.CENTER, true, 62 * k);

        for (int i = Math.min(3, m.top.length) - 1; i >= 0; i--) {
            int[] line = m.top[i].line;
            if (line.length < 2) continue;
            // se suaviza para que ondule en vez de ir a escalones
            float[] soft = new float[line.length];
            for (int g = 0; g < line.length; g++)
                soft[g] = g == 0 || g == line.length - 1 ? line[g] : (line[g - 1] + 2 * line[g] + line[g + 1]) / 4f;
            Path path = new Path(), area = new Path();
            float x = from, v = low;
            path.moveTo(from, low);
            area.moveTo(from, low);
            for (int g = 1; g < line.length; g++) {
                float nx = from + (to - from) * g / (games - 1), ny = low - (low - high) * soft[g] / most;
                path.cubicTo((x + nx) / 2, v, (x + nx) / 2, ny, nx, ny);
                area.cubicTo((x + nx) / 2, v, (x + nx) / 2, ny, nx, ny);
                x = nx;
                v = ny;
            }
            area.lineTo(x, low);
            area.close();
            d.p.setStyle(Paint.Style.FILL);
            d.p.setColor(0xFF000000);
            d.p.setShader(new LinearGradient(0, high, 0, low, (LINES[i] & 0xFFFFFF) | (i == 0 ? 0x55000000 : 0x1E000000),
                LINES[i] & 0xFFFFFF, Shader.TileMode.CLAMP));
            d.c.drawPath(area, d.p);
            d.p.setShader(null);
            d.p.setStyle(Paint.Style.STROKE);
            d.p.setStrokeWidth((i == 0 ? 2.2f : 1.6f) * k);
            d.p.setStrokeCap(Paint.Cap.ROUND);
            d.p.setColor(LINES[i]);
            d.c.drawPath(path, d.p);
        }
        d.box(from, end - 26 * k, to, end - 26 * k + k, 0, d.soft & 0x40FFFFFF);
        d.text(played > 0 ? Math.round(100f * won / played) + "% victorias \u00b7 " + played + " partidos" : "Sin partidos",
            from, end - 9 * k, 11 * k, d.soft, Paint.Align.LEFT, false, w * .6f);
        d.text(m.updated, to, end - 9 * k, 10 * k, d.soft, Paint.Align.RIGHT, false, w * .36f);
        float column = (w - 20 * k) / 3;
        for (int i = 0; i < 3 && i < m.top.length; i++) {
            Team t = m.top[i];
            float left = 10 * k + column * i + 3 * k, rightSide = left + column - 6 * k;
            d.box(left, cardsTop, rightSide, h - 10 * k, 18 * k, d.card);
            d.text(String.valueOf(i + 1), rightSide - 9 * k, cardsTop + 38 * k, 36 * k, (LINES[i] & 0xFFFFFF) | 0x8C000000,
                Paint.Align.RIGHT, true, column);
            d.badge(t.logo, t.name, left + 22 * k, cardsTop + 24 * k, 14 * k, false);
            d.text(t.name, left + 9 * k, cardsTop + 56 * k, 11.5f * k, d.ink, Paint.Align.LEFT, true, column - 16 * k);
            d.text(t.value + " " + m.unit, left + 9 * k, cardsTop + 73 * k, 12 * k, LINES[i], Paint.Align.LEFT, true, column);
            d.box(left + 9 * k, cardsTop + 80 * k, rightSide - 9 * k, cardsTop + 83 * k, 2 * k, d.card);
            float share = m.top[0].value > 0 ? (float) t.value / m.top[0].value : 0;
            d.box(left + 9 * k, cardsTop + 80 * k, left + 9 * k + (column - 24 * k) * Math.min(1, share),
                cardsTop + 83 * k, 2 * k, LINES[i]);
        }
    }

    private static void team(Pen d, Model m, float w, float y, float h) {
        float k = d.k;
        d.box(10 * k, y, w - 10 * k, y + 56 * k, 18 * k, d.card);
        d.badge(m.teamLogo, m.teamName, 40 * k, y + 28 * k, 20 * k, false);
        d.text(m.teamPlace > 0 ? m.teamPlace + ".\u00ba en " + m.league : m.league, 70 * k, y + 25 * k, 13 * k, d.ink,
            Paint.Align.LEFT, true, w - 90 * k);
        d.text(m.teamValue + " " + m.unit, 70 * k, y + 43 * k, 12 * k, d.soft, Paint.Align.LEFT, false, w);
        y += 64 * k;
        float row = 40 * k;
        for (Game g : m.games) {
            if (y + row > h - 4 * k) break;
            d.box(10 * k, y, w - 10 * k, y + row - 5 * k, 14 * k, d.card);
            d.text(g.when, 20 * k, y + 22 * k, 11 * k, d.soft, Paint.Align.LEFT, false, 52 * k);
            d.badge(g.logo, g.rival, 86 * k, y + 17.5f * k, 12 * k, false);
            d.text(g.rival, 104 * k, y + 22 * k, 12.5f * k, d.ink, Paint.Align.LEFT, false, w - 186 * k);
            int color = g.result == 1 ? (d.light ? 0xFF3C4447 : 0xFFCDD2D3) : g.result == 0 ? (d.light ? 0x33000000 : 0x40FFFFFF) : d.card;
            d.box(w - 76 * k, y + 8 * k, w - 18 * k, y + 27 * k, 7 * k, color);
            int writing = g.result == 1 ? (d.light ? 0xFFFFFFFF : 0xFF14191A) : g.result == -1 ? d.soft : d.ink;
            String mark = g.result == 1 ? "G  " : g.result == 0 ? "E  " : g.result == -1 ? "P  " : "";
            d.text(mark + g.score, w - 47 * k, y + 22 * k, 12 * k, writing, Paint.Align.CENTER, true, 56 * k);
            y += row;
        }
    }
}

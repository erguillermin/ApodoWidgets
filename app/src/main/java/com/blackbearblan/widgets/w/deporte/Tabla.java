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
        int played, diff, wins, losses;
        boolean fav;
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
        int span; // partidos que ensena la grafica, 0 todos
        Team[] top = new Team[0];
        Game[] games = new Game[0];
        Scorer[] scorers = new Scorer[0];
        int teamPlace, teamValue;
        Bitmap teamLogo;
        Team[] rows = new Team[0]; // los de la pagina que se ve
        int total, page;
        boolean points = true; // por puntos (futbol, hockey) o por victorias
        Team[] favs = new Team[0];
        int selected = -1;
    }

    static final int PAGE = 10, MAX_FAVS = 5;

    static int pages(int total) { return Math.max(1, (total + PAGE - 1) / PAGE); }

    /** La primera de las (como mucho) cuatro paginas que se ofrecen abajo. */
    static int firstPage(int page, int total) { return Math.max(0, Math.min(page - 1, pages(total) - 4)); }

    static int pageZones(int total) { return Math.min(4, pages(total)); }

    static final int[] LINES = {0xFF12D2CF, 0xFF6FAEE6, 0xFF8591BC};
    static final int[] SPANS = {5, 10, 20, 0};
    private static final String[] SPAN_NAMES = {"5", "10", "20", "Todo"};
    // puestos en grises, sin colores vivos
    private static final int[] PILLS = {0xFFD9DDDE, 0xFFBCC2C4, 0xFFA1A8AB};
    static final String[] TABS = {"Liga", "Tabla", "Progreso", "Mi equipo"};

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
            // en las fotos verticales la cara esta arriba
            float top = h > w ? (r * 2 - h) * .15f : r - h / 2;
            inside.drawBitmap(b, null, new RectF(r - w / 2, top, r + w / 2, top + h), q);
            p.setColor(0xFFFFFFFF);
            c.drawBitmap(round, null, new RectF(x - r, y - r, x + r, y + r), p);
        }
    }

    /** Pixeles por unidad de dibujo; el widget lo usa para colocar las zonas que se tocan. */
    static float scale(int w, int h, float u) { return Math.min(u, Math.min(w / 320f, h / 330f)); }

    /**
     * u = pixeles por dp. tab 0 liga, 1 progreso, 2 mi equipo. light = fondo blanco.
     * alpha = opacidad del fondo (0-255). ink = color de letra, 0 para automatico.
     */
    static Bitmap draw(int w, int h, float u, int tab, boolean light, int alpha, int ink, Model m) {
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Pen d = new Pen();
        d.c = new Canvas(out);
        d.k = scale(w, h, u);
        float k = d.k;
        d.light = light;
        d.ink = ink != 0 ? ink : light ? 0xFF15181D : 0xFFFFFFFF;
        d.soft = (d.ink & 0xFFFFFF) | 0x8C000000;
        d.card = light ? 0x12000000 : 0x17FFFFFF;
        d.backdrop(w, h, 28 * u, light, alpha);

        // pestanas; la franja de arriba mide 40dp, igual que las zonas que se tocan
        float bar = 40 * u, right = w - 40 * u;
        d.box(8 * u, 6 * u, right, bar - 2 * u, 17 * u, d.card);
        float each = (right - 8 * u) / 4;
        for (int i = 0; i < 4; i++) {
            float x = 8 * u + each * i;
            if (i == tab) d.box(x + 3 * u, 9 * u, x + each - 3 * u, bar - 5 * u, 14 * u, light ? 0x1F000000 : 0x33FFFFFF);
            String label = i == 1 && com.blackbearblan.widgets.T.en() ? "Table" : com.blackbearblan.widgets.T.t(TABS[i]);
            d.text(label, x + each / 2, 27 * u, 11.5f * u, i == tab ? d.ink : d.soft, Paint.Align.CENTER, i == tab, each);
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
        if (tab == 3 && m.favs.length > 0) {
            chips(d, m, w, y);
            y += 36 * k;
        } else {
            String title = tab == 3 ? m.teamName : tab == 1 ? m.league + (com.blackbearblan.widgets.T.en() ? " \u00b7 Table" : " \u00b7 Clasificaci\u00f3n") : m.league;
            d.text(title, 16 * k, y + 14 * k, 15 * k, d.ink, Paint.Align.LEFT, true, w - 32 * k);
            y += 22 * k;
        }
        if (!m.message.isEmpty()) {
            d.text(m.message, w / 2f, (y + h) / 2, 13 * k, d.soft, Paint.Align.CENTER, false, w - 30 * k);
            return out;
        }
        if (tab == 0) league(d, m, w, y, h);
        else if (tab == 1) standings(d, m, w, y, h);
        else if (tab == 2) progress(d, m, w, y, h);
        else team(d, m, w, y, h);
        return out;
    }

    /** Los equipos favoritos arriba, en huecos iguales; el ultimo es para anadir otro. */
    private static void chips(Pen d, Model m, float w, float y) {
        float k = d.k;
        int slots = m.favs.length + (m.favs.length < MAX_FAVS ? 1 : 0);
        float slot = (w - 20 * k) / slots;
        for (int i = 0; i < slots; i++) {
            float l = 10 * k + slot * i + 3 * k, r = l + slot - 6 * k;
            boolean on = i == m.selected;
            d.box(l, y, r, y + 28 * k, 14 * k, on ? (d.light ? 0x2A000000 : 0x37FFFFFF) : d.card);
            if (i >= m.favs.length) {
                d.text(slot > 70 * k ? (com.blackbearblan.widgets.T.en() ? "+ Add" : "+ A\u00f1adir") : "+", (l + r) / 2, y + 18.5f * k, 12 * k, d.ink,
                    Paint.Align.CENTER, true, slot);
                continue;
            }
            Team t = m.favs[i];
            if (slot < 70 * k) { // no cabe el nombre: solo el escudo
                d.badge(t.logo, t.name, (l + r) / 2, y + 14 * k, 10 * k, false);
                continue;
            }
            d.badge(t.logo, t.name, l + 14 * k, y + 14 * k, 9 * k, false);
            d.text(t.name, l + 27 * k, y + 18.5f * k, 11.5f * k, d.ink, Paint.Align.LEFT, on, r - l - 33 * k);
        }
    }

    private static void standings(Pen d, Model m, float w, float y, float h) {
        float k = d.k;
        boolean en = com.blackbearblan.widgets.T.en();
        String[] heads = m.points ? new String[] {en ? "P" : "PJ", en ? "GD" : "DG", "PTS"}
            : new String[] {"", en ? "W" : "G", en ? "L" : "P"};
        float[] at = {w - 110 * k, w - 68 * k, w - 24 * k};
        for (int c = 0; c < 3; c++) d.text(heads[c], at[c], y + 11 * k, 10 * k, d.soft, Paint.Align.CENTER, false, 40 * k);
        y += 17 * k;
        float row = Math.min(30 * k, (h - 36 * k - y) / PAGE);
        for (int i = 0; i < m.rows.length; i++) {
            Team t = m.rows[i];
            float top = y + row * i, mid = top + (row - 3 * k) / 2, base = mid + 4 * k;
            d.box(10 * k, top, w - 10 * k, top + row - 3 * k, 9 * k, t.fav ? (d.light ? 0x2A000000 : 0x34FFFFFF) : d.card);
            if (t.fav) d.box(10 * k, top + 5 * k, 13 * k, top + row - 8 * k, 1.5f * k, d.ink);
            d.text(String.valueOf(m.page * PAGE + i + 1), 26 * k, base, 11 * k, d.soft, Paint.Align.CENTER, false, 24 * k);
            d.badge(t.logo, t.name, 49 * k, mid, Math.min(9 * k, row * .36f), false);
            d.text(t.name, 65 * k, base, 12 * k, d.ink, Paint.Align.LEFT, t.fav, w - 197 * k);
            String[] cells = m.points
                ? new String[] {String.valueOf(t.played), (t.diff > 0 ? "+" : "") + t.diff, String.valueOf(t.value)}
                : new String[] {"", String.valueOf(t.wins), String.valueOf(t.losses)};
            for (int c = 0; c < 3; c++) {
                boolean main = m.points ? c == 2 : c == 1;
                d.text(cells[c], at[c], base, (main ? 12.5f : 11) * k, main ? d.ink : d.soft, Paint.Align.CENTER, main, 40 * k);
            }
        }
        int zones = pageZones(m.total), first = firstPage(m.page, m.total);
        if (zones < 2) return;
        float each = (w - 20 * k) / zones;
        for (int i = 0; i < zones; i++) {
            int p = first + i;
            float x = 10 * k + each * (i + .5f);
            boolean on = p == m.page;
            d.text((p * PAGE + 1) + " \u2013 " + Math.min(m.total, (p + 1) * PAGE), x, h - 17 * k, 12 * k, on ? d.ink : d.soft,
                Paint.Align.CENTER, on, each);
            if (on) d.box(x - 14 * k, h - 11 * k, x + 14 * k, h - 8 * k, 2 * k, d.ink);
        }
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
        d.text(com.blackbearblan.widgets.T.t("M\u00e1ximos goleadores"), 16 * k, h - 88 * k, 12 * k, d.soft, Paint.Align.LEFT, false, w);
        for (int i = 0; i < m.scorers.length && i < 3; i++) {
            Scorer s = m.scorers[i];
            float cx = 16 * k + column * (i + .5f), cy = h - 54 * k;
            d.badge(s.face, s.name, cx, cy, 24 * k, true);
            if (s.logo != null) d.badge(s.logo, "", cx + 19 * k, cy + 15 * k, 10 * k, false);
            d.text(s.name, cx, h - 17 * k, 10.5f * k, d.ink, Paint.Align.CENTER, false, column - 4 * k);
            d.text(s.goals + (s.goals == 1 ? com.blackbearblan.widgets.T.t(" gol") : com.blackbearblan.widgets.T.t(" goles")), cx, h - 5 * k, 10 * k, d.soft, Paint.Align.CENTER, false, column);
        }
    }

    /** Puntos de control de una curva: la racha de los ultimos 3 partidos, agrupada para que ondule suave. */
    private static float[] wave(Team t, int win, int span) {
        int played = t.line.length - 1;
        if (played < 2) return new float[0];
        int first = span > 0 ? Math.max(1, played - span + 1) : 1, count = played - first + 1;
        int points = Math.min(count, span == 5 ? 5 : span == 10 ? 6 : 7);
        if (points < 2) return new float[0];
        float[] out = new float[points];
        for (int p = 0; p < points; p++) {
            int from = first + p * count / points, to = first + (p + 1) * count / points;
            float sum = 0;
            for (int g = from; g < to; g++) {
                int window = Math.min(3, g);
                sum += (t.line[g] - t.line[g - window]) / (float) (window * win);
            }
            out[p] = sum / (to - from);
        }
        return out;
    }

    private static void progress(Pen d, Model m, float w, float y, float h) {
        float k = d.k;
        float cardsTop = h - 100 * k, end = cardsTop - 8 * k;
        float x0 = 10 * k, x1 = w - 10 * k;
        d.box(x0, y, x1, end, 18 * k, d.card);

        // cabecera: los equipos, con la rayita de color bajo el lider
        float slot = (x1 - x0 - 24 * k) / 3;
        for (int i = 0; i < 3 && i < m.top.length; i++) {
            float x = x0 + 14 * k + slot * i;
            d.text(m.top[i].name, x, y + 20 * k, 11.5f * k, i == 0 ? d.ink : d.soft, Paint.Align.LEFT, false,
                slot - 8 * k);
            d.box(x, y + 27 * k, x + 24 * k, y + 29.5f * k, 2 * k, LINES[i]);
        }

        float top = y + 46 * k, base = end - 52 * k;
        float[][] waves = new float[Math.min(3, m.top.length)][];
        float low = 1, high = 0;
        for (int i = 0; i < waves.length; i++) {
            waves[i] = wave(m.top[i], m.win, m.span);
            for (float v : waves[i]) {
                low = Math.min(low, v);
                high = Math.max(high, v);
            }
        }
        float range = Math.max(.25f, high - low);
        // primero la linea apagada con su area, y encima las dos de color
        for (int i = waves.length - 1; i >= 0; i--) {
            float[] v = waves[i];
            if (v.length < 2) continue;
            int n = v.length;
            float[] xs = new float[n], ys = new float[n];
            for (int p = 0; p < n; p++) {
                xs[p] = x0 + (x1 - x0) * p / (n - 1);
                ys[p] = base - (base - top) * (v[p] - low) / range;
            }
            Path path = new Path(), area = new Path();
            path.moveTo(xs[0], ys[0]);
            area.moveTo(xs[0], end - 40 * k);
            area.lineTo(xs[0], ys[0]);
            for (int p = 0; p < n - 1; p++) {
                // tangentes suaves, sin salirse de la altura del dibujo
                float third = (xs[p + 1] - xs[p]) / 2.4f;
                float a = p == 0 ? 0 : (ys[p + 1] - ys[p - 1]) / 5.5f;
                float b = p + 2 >= n ? 0 : (ys[p + 2] - ys[p]) / 5.5f;
                float c1 = Math.max(top, Math.min(base, ys[p] + a)), c2 = Math.max(top, Math.min(base, ys[p + 1] - b));
                path.cubicTo(xs[p] + third, c1, xs[p + 1] - third, c2, xs[p + 1], ys[p + 1]);
                area.cubicTo(xs[p] + third, c1, xs[p + 1] - third, c2, xs[p + 1], ys[p + 1]);
            }
            area.lineTo(xs[n - 1], end - 40 * k);
            area.close();
            d.p.setStyle(Paint.Style.FILL);
            d.p.setColor(0xFF000000);
            d.p.setShader(new LinearGradient(0, top, 0, end - 40 * k, i == 2 ? 0x40566CA0 : 0x145A78B4, 0x00566CA0,
                Shader.TileMode.CLAMP));
            d.c.drawPath(area, d.p);
            d.p.setStyle(Paint.Style.STROKE);
            d.p.setStrokeCap(Paint.Cap.ROUND);
            d.p.setStrokeWidth((i == 2 ? 2f : 2.6f) * k);
            d.p.setShader(new LinearGradient(x0, 0, x1, 0, i == 0 ? 0xFF16E0CB : i == 1 ? 0xFF5CC4EE : 0xFF46547D,
                i == 0 ? 0xFF0C9BDC : i == 1 ? 0xFF8A8FD6 : 0xFF46547D, Shader.TileMode.CLAMP));
            d.c.drawPath(path, d.p);
            d.p.setShader(null);
            d.p.setStyle(Paint.Style.FILL);
        }

        // periodos, como una fila de pestanas sobre una linea
        float each = (x1 - x0) / SPANS.length;
        d.box(x0, end - 8 * k, x1, end - 7 * k, 0, d.ink & 0x22FFFFFF);
        for (int i = 0; i < SPANS.length; i++) {
            float x = x0 + each * (i + .5f);
            boolean on = SPANS[i] == m.span;
            d.text(com.blackbearblan.widgets.T.t(SPAN_NAMES[i]), x, end - 19 * k, 12 * k, on ? d.ink : d.soft, Paint.Align.CENTER, on, each);
            if (on) {
                d.p.setColor(0xFF000000);
                d.p.setShader(new LinearGradient(x - 14 * k, 0, x + 14 * k, 0, 0xFF8B84E6, 0xFFF07AB4, Shader.TileMode.CLAMP));
                d.c.drawRoundRect(new RectF(x - 14 * k, end - 9 * k, x + 14 * k, end - 6 * k), 2 * k, 2 * k, d.p);
                d.p.setShader(null);
            }
        }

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
        d.text(m.teamPlace <= 0 ? m.league : com.blackbearblan.widgets.T.en() ? "#" + m.teamPlace + " in " + m.league
            : m.teamPlace + ".\u00ba en " + m.league, 70 * k, y + 25 * k, 13 * k, d.ink,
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
            String mark = g.result == 1 ? (com.blackbearblan.widgets.T.en() ? "W  " : "G  ") : g.result == 0 ? (com.blackbearblan.widgets.T.en() ? "D  " : "E  ")
                : g.result == -1 ? (com.blackbearblan.widgets.T.en() ? "L  " : "P  ") : "";
            d.text(mark + g.score, w - 47 * k, y + 22 * k, 12 * k, writing, Paint.Align.CENTER, true, 56 * k);
            y += row;
        }
    }
}

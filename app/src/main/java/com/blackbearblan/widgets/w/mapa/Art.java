package com.blackbearblan.widgets.w.mapa;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import java.util.*;

/** Dibuja el mapa oscuro, la ruta naranja y los rotulos. */
final class Art {
    private static final int ORANGE = 0xFFF4641E, RED = 0xFFE8261C, WHITE = 0xFFF2F2F2, GREY = 0xFF8A8A8A;

    private final Canvas canvas;
    private final List<RectF> taken = new ArrayList<RectF>();
    private Geo.Station goal;
    private int stationCount;
    private final float d, w, h, ux, uy;
    private final double lat, lon, scaleX, scaleY;

    private Art(Canvas canvas, float d, float w, float h, double lat, double lon) {
        this.canvas = canvas;
        this.d = d;
        this.w = w;
        this.h = h;
        this.lat = lat;
        this.lon = lon;
        // tu posicion queda algo por debajo del centro, como en el diseno
        ux = w * .46f;
        uy = h * .63f;
        double perMetre = w / 1000.0;
        scaleY = 110540 * perMetre;
        scaleX = 111320 * Math.cos(Math.toRadians(lat)) * perMetre;
    }

    private float x(double longitude) { return ux + (float) ((longitude - lon) * scaleX); }

    private float y(double latitude) { return uy - (float) ((latitude - lat) * scaleY); }

    static Bitmap draw(Context c, int width, int height, float d, boolean live) {
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        SharedPreferences p = Store.prefs(c);
        boolean known = p.contains("lat");
        Art art = new Art(canvas, d, width, height, Store.get(p, "lat"), Store.get(p, "lon"));
        Tiles.Data map = known ? Store.map(c) : new Tiles.Data();
        List<Geo.Road> roads = map.roads;
        List<Geo.Station> stations = known ? Store.stations(c) : new ArrayList<Geo.Station>();
        double[] route = known ? Store.route(c) : null;
        Geo.Station goal = known ? Store.destination(c) : null;
        int from = route == null ? 0 : Geo.nearest(route, art.lat, art.lon);
        // una ruta que queda lejos es de otro sitio
        if (route != null && Geo.metres(art.lat, art.lon, route[from], route[from + 1]) > 400) route = null;

        art.streets(roads);
        art.shade();
        if (known) {
            art.line(Store.trail(c), 0, 0x99BDBDBD, 2.5f);
            if (route != null) art.route(route, from);
            art.pins(goal, stations);
            art.arrow(p.getFloat("bearing", 0));
        }
        Geo.Station first = goal != null ? goal : stations.isEmpty() ? null : stations.get(0);
        double far = first == null ? -1 : route != null ? Geo.length(route, from) : first.distance;
        // el rotulo de distancia va en la ruta, donde no tape nada
        float[] mark = null;
        for (float level : new float[] {.4f, .47f, .54f, .61f}) {
            if (route == null || mark != null) break;
            float[] at = art.cross(route, from, height * level);
            if (at == null) continue;
            float left = at[0] > width - 95 * d ? at[0] - 85 * d : at[0] - 4 * d;
            if (art.free(new RectF(left, at[1] - 70 * d, left + 89 * d, at[1] - 38 * d))) mark = at;
        }
        art.goal = goal;
        art.stationCount = stations.size();
        art.texts(mark, known, known ? Geo.street(map.names, art.lat, art.lon) : "", stations, far, p.getFloat("speed", 0),
            p.getLong("at", 0), live,
            !roads.isEmpty() ? "" : !Store.problem().isEmpty() ? Store.problem() : com.blackbearblan.widgets.T.t("Descargando las calles\u2026"));
        return out;
    }

    private Paint stroke(int color, float width) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(color);
        p.setStrokeWidth(width * d);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        return p;
    }

    private Paint fill(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        return p;
    }

    private Paint font(int color, float size, boolean bold) {
        Paint p = fill(color);
        p.setTextSize(size * d);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return p;
    }

    private Path path(double[] p, int from) {
        Path path = new Path();
        for (int i = from; i + 1 < p.length; i += 2) {
            if (i == from) path.moveTo(x(p[i + 1]), y(p[i]));
            else path.lineTo(x(p[i + 1]), y(p[i]));
        }
        return path;
    }

    private void line(double[] p, int from, int color, float width) {
        canvas.drawPath(path(p, from), stroke(color, width));
    }

    private void streets(List<Geo.Road> roads) {
        Paint thin = stroke(0x2EFFFFFF, .8f), wide = stroke(0x36FFFFFF, 2.4f);
        for (Geo.Road r : roads) canvas.drawPath(path(r.p, 0), r.main ? wide : thin);
    }

    /** Oscurece arriba y abajo para que se lean los textos. */
    private void shade() {
        Paint p = new Paint();
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        p.setShader(new LinearGradient(0, 0, 0, h, new int[] {0x22FFFFFF, 0x55FFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0x33FFFFFF},
            new float[] {0, .2f, .42f, .78f, 1}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, p);
    }

    private void route(double[] route, int from) {
        Path path = path(route, from);
        for (float[] glow : new float[][] {{16, 0x12}, {10, 0x22}, {6, 0x40}})
            canvas.drawPath(path, stroke(((int) glow[1] << 24) | (RED & 0xFFFFFF), glow[0]));
        Paint core = stroke(ORANGE, 3.2f);
        core.setShader(new LinearGradient(ux, uy, ux + w * .3f, uy - h * .3f, new int[] {ORANGE, RED, ORANGE},
            null, Shader.TileMode.MIRROR));
        canvas.drawPath(path, core);
    }

    private boolean free(RectF box) {
        for (RectF r : taken)
            if (box.left < r.right && r.left < box.right && box.top < r.bottom && r.top < box.bottom) return false;
        return true;
    }

    /** El destino (o la gasolinera mas cercana) y despues las que quepan sin montarse. */
    private void pins(Geo.Station goal, List<Geo.Station> stations) {
        taken.add(new RectF(0, 0, w * .66f, 143 * d));             // textos y botones
        taken.add(new RectF(0, h - 90 * d, w, h));                  // tarjeta y velocidad
        taken.add(new RectF(ux - 18 * d, uy - 18 * d, ux + 18 * d, uy + 18 * d));
        List<Geo.Station> order = new ArrayList<Geo.Station>();
        if (goal != null) order.add(goal);
        order.addAll(stations.subList(0, Math.min(6, stations.size())));
        int shown = 0;
        for (int i = 0; i < order.size() && shown < 3; i++)
            if (pin(order.get(i), i == 0, goal != null && i == 0)) shown++;
    }

    private boolean pin(Geo.Station s, boolean main, boolean flag) {
        float px = x(s.lon), py = y(s.lat);
        // las que caen fuera se quedan en el borde, en su direccion
        float side = 34 * d, top = 178 * d, bottom = h - 112 * d;
        float k = 1;
        if (px < side) k = Math.min(k, (ux - side) / (ux - px));
        if (px > w - side) k = Math.min(k, (w - side - ux) / (px - ux));
        if (py < top && uy > top) k = Math.min(k, (uy - top) / (uy - py));
        if (py > bottom && bottom > uy) k = Math.min(k, (bottom - uy) / (py - uy));
        px = ux + (px - ux) * k;
        py = uy + (py - uy) * k;

        Paint label = font(main ? WHITE : 0xFFB5B5B5, 9, false);
        label.setTextAlign(Paint.Align.CENTER);
        String text = cut(s.name, label, 90 * d);
        if (k < 1 || !main) text += " (" + Geo.distance(s.distance) + ")";
        float half = label.measureText(text) / 2;
        float tx = Math.max(half + 6 * d, Math.min(w - half - 6 * d, px));
        RectF drop = new RectF(px - 11 * d, py - 33 * d, px + 11 * d, py + 4 * d);
        RectF words = new RectF(tx - half - 2 * d, py + 5 * d, tx + half + 2 * d, py + 18 * d);
        boolean named = free(words);
        // las secundarias solo se pintan si caben enteras
        if (!main && (!named || !free(drop))) return false;
        taken.add(drop);
        if (named) taken.add(words);

        int color = main ? ORANGE : 0xFF3A3A3A;
        canvas.drawCircle(px, py, 3.5f * d, fill(0xFFBBBBBB));
        canvas.drawCircle(px, py, 2 * d, fill(0xFF222222));
        float cy = py - 22 * d, r = 10 * d;
        Path tip = new Path();
        tip.moveTo(px, py - 6 * d);
        tip.lineTo(px - r * .8f, cy + r * .6f);
        tip.lineTo(px + r * .8f, cy + r * .6f);
        tip.close();
        canvas.drawPath(tip, fill(color));
        canvas.drawCircle(px, cy, r, fill(color));
        if (!main) canvas.drawCircle(px, cy, r, stroke(0xFF9A9A9A, 1));
        if (flag) canvas.drawCircle(px, cy, 4 * d, fill(WHITE));
        else pump(px - 5 * d, cy - 5.5f * d, 1, WHITE);
        if (named) canvas.drawText(text, tx, py + 14 * d, label);
        return true;
    }

    /** Surtidor de 10 por 11. */
    private void pump(float left, float top, float size, int color) {
        float u = d * size;
        Paint p = fill(color);
        canvas.drawRoundRect(new RectF(left, top, left + 7 * u, top + 11 * u), u, u, p);
        canvas.drawRect(left + 1.5f * u, top + 1.5f * u, left + 5.5f * u, top + 4.5f * u, fill(0xFF303030));
        Paint hose = stroke(color, 1.1f * size);
        Path h2 = new Path();
        h2.moveTo(left + 7 * u, top + 6 * u);
        h2.lineTo(left + 9.5f * u, top + 8 * u);
        h2.lineTo(left + 9.5f * u, top + 3 * u);
        h2.lineTo(left + 8 * u, top + 1.5f * u);
        canvas.drawPath(h2, hose);
    }

    private void arrow(float bearing) {
        canvas.drawCircle(ux, uy, 22 * d, fill(0x26F4641E));
        canvas.save();
        canvas.rotate(bearing, ux, uy);
        Path a = new Path();
        a.moveTo(ux, uy - 16 * d);
        a.lineTo(ux + 12 * d, uy + 13 * d);
        a.lineTo(ux, uy + 7 * d);
        a.lineTo(ux - 12 * d, uy + 13 * d);
        a.close();
        canvas.drawPath(a, fill(ORANGE));
        canvas.restore();
    }

    private String cut(String text, Paint p, float max) {
        if (p.measureText(text) <= max) return text;
        while (text.length() > 1 && p.measureText(text + "\u2026") > max) text = text.substring(0, text.length() - 1);
        return text.trim() + "\u2026";
    }

    private float[] cross(double[] p, int from, float level) {
        for (int i = from; i + 3 < p.length; i += 2) {
            float y1 = y(p[i]), y2 = y(p[i + 2]);
            if (y1 >= level && y2 < level) {
                float px = x(p[i + 1]) + (x(p[i + 3]) - x(p[i + 1])) * (y1 - level) / (y1 - y2);
                if (px > 30 * d && px < w - 24 * d) return new float[] {px, level};
            }
        }
        return null;
    }

    private void texts(float[] mark, boolean known, String street, List<Geo.Station> stations, double far, float speed, long at, boolean live, String wait) {
        float left = 18 * d, right = w - 18 * d;
        canvas.drawCircle(left + 5 * d, 22 * d, 5 * d, stroke(GREY, 1.5f));
        canvas.drawText(com.blackbearblan.widgets.T.en() ? "MAP" : "MAPA", left + 15 * d, 25.5f * d, font(GREY, 9, true));
        Paint small = font(GREY, 9, true);
        small.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(com.blackbearblan.widgets.T.en() ? "FUEL STATIONS" : "GASOLINERAS", right, 25.5f * d, small);
        canvas.drawText(String.format(Locale.US, "/%02d", stationCount), right, 37 * d, small);

        Paint dim = font(0xFF5C5C5C, 25, true), bright = font(WHITE, 25, true);
        canvas.drawText(com.blackbearblan.widgets.T.t("Sigue "), left, 66 * d, dim);
        canvas.drawText(com.blackbearblan.widgets.T.t("tu ruta."), left + dim.measureText(com.blackbearblan.widgets.T.t("Sigue ")), 66 * d, bright);

        Paint body = font(0xFFA8A8A8, 11, false);
        String one, two;
        if (!known) {
            one = com.blackbearblan.widgets.T.t("Toca \u00abEn directo\u00bb para ver d\u00f3nde est\u00e1s.");
            two = com.blackbearblan.widgets.T.t("El mapa se mover\u00e1 contigo.");
        } else {
            one = street.isEmpty() ? com.blackbearblan.widgets.T.t("Tu posici\u00f3n, sobre el mapa.") : com.blackbearblan.widgets.T.t("Est\u00e1s en ") + street + ".";
            long age = (System.currentTimeMillis() - at) / 60000;
            two = live ? com.blackbearblan.widgets.T.t("El mapa se mueve contigo.") : age < 2 ? com.blackbearblan.widgets.T.t("Posici\u00f3n de ahora mismo.")
                : com.blackbearblan.widgets.T.t("Posici\u00f3n de hace ") + (age < 60 ? age + com.blackbearblan.widgets.T.t(" min.") : age / 60 + " h.");
        }
        if (goal != null) two = com.blackbearblan.widgets.T.t("Vas a ") + goal.name + ".";
        if (known && !wait.isEmpty()) two = wait;
        canvas.drawText(cut(one, body, w * .6f), left, 86 * d, body);
        canvas.drawText(cut(two, body, w - 2 * left), left, 101 * d, body);

        // boton de directo
        String label = live ? (com.blackbearblan.widgets.T.en() ? "STOP" : "PARAR") : com.blackbearblan.widgets.T.t("EN DIRECTO");
        Paint button = font(WHITE, 10, true);
        float bw = button.measureText(label) + 34 * d;
        RectF pill = new RectF(left, 112 * d, left + bw, 140 * d);
        canvas.drawRoundRect(pill, 14 * d, 14 * d, fill(live ? 0x40F4641E : 0x26FFFFFF));
        if (live) canvas.drawRect(left + 12 * d, 122 * d, left + 20 * d, 130 * d, fill(ORANGE));
        else canvas.drawCircle(left + 16 * d, 126 * d, 4 * d, fill(ORANGE));
        canvas.drawText(label, left + 25 * d, 129.5f * d, button);

        // boton de destino
        String go = com.blackbearblan.widgets.T.en() ? (goal == null ? "DESTINATION" : "CHANGE") : goal == null ? "DESTINO" : "CAMBIAR";
        float gx = left + 100 * d;
        canvas.drawRoundRect(new RectF(gx, 112 * d, gx + button.measureText(go) + 34 * d, 140 * d), 14 * d, 14 * d, fill(0x26FFFFFF));
        canvas.drawCircle(gx + 16 * d, 126 * d, 4 * d, stroke(ORANGE, 1.6f));
        canvas.drawText(go, gx + 25 * d, 129.5f * d, button);

        // distancia sobre el mapa
        if (mark != null) {
            float cx = mark[0], top = mark[1] - 55 * d;
            // cerca del borde derecho el texto va hacia la izquierda
            Paint big = font(WHITE, 15, false), note = font(GREY, 9, false);
            if (cx > w - 95 * d) {
                big.setTextAlign(Paint.Align.RIGHT);
                note.setTextAlign(Paint.Align.RIGHT);
            }
            canvas.drawText(Geo.distance(far), cx, top, big);
            canvas.drawText(goal != null ? com.blackbearblan.widgets.T.t("hasta llegar") : com.blackbearblan.widgets.T.t("hasta repostar"), cx, top + 12 * d, note);
            canvas.drawLine(cx, top + 18 * d, cx, top + 52 * d, stroke(0x66FFFFFF, .8f));
            canvas.drawCircle(cx, top + 55 * d, 3 * d, fill(WHITE));
        }

        // barra de velocidad
        float base = h - 16 * d;
        canvas.drawText(com.blackbearblan.widgets.T.t("VELOCIDAD: ") + Math.round(speed * 3.6f) + " KM/H", left, base - 8 * d, font(WHITE, 9, true));
        canvas.drawText("\u00a9 OpenMapTiles \u00b7 OpenStreetMap", right - font(GREY, 8, false).measureText("\u00a9 OpenMapTiles \u00b7 OpenStreetMap"), base - 8 * d,
            font(0x99FFFFFF, 8, false));
        float end = right;
        canvas.drawRect(left, base, end, base + 2 * d, fill(0x33FFFFFF));
        canvas.drawRect(left, base, left + (end - left) * Math.min(1, speed * 3.6f / 120), base + 2 * d, fill(WHITE));

        // tarjeta de abajo
        float cardTop = h - 84 * d;
        RectF card = new RectF(left + 14 * d, cardTop, right - 14 * d, cardTop + 44 * d);
        canvas.drawRoundRect(card, 10 * d, 10 * d, fill(0xE6161616));
        String message = !known ? com.blackbearblan.widgets.T.t("Sin posici\u00f3n todav\u00eda") : goal != null ? com.blackbearblan.widgets.T.t("Destino \u00b7 a ") + Geo.distance(far)
            : stations.isEmpty() ? com.blackbearblan.widgets.T.t("Buscando gasolineras\u2026") : stations.get(0).name + (com.blackbearblan.widgets.T.en() ? " \u00b7 " : " \u00b7 a ") + Geo.distance(far);
        Paint text = font(WHITE, 11, false);
        message = cut(message, text, card.width() - 40 * d);
        float start = card.centerX() - (text.measureText(message) + 17 * d) / 2;
        if (goal != null) canvas.drawCircle(start + 5 * d, cardTop + 18 * d, 5 * d, stroke(ORANGE, 2));
        else pump(start, cardTop + 12 * d, 1.1f, ORANGE);
        canvas.drawText(message, start + 17 * d, cardTop + 22 * d, text);
        float barLeft = card.left + 16 * d, barRight = card.right - 16 * d, y = cardTop + 34 * d;
        canvas.drawRect(barLeft, y, barRight, y + 1.5f * d, fill(0x33FFFFFF));
        float part = far < 0 ? 0 : (float) Math.max(.08, 1 - Math.min(1, far / 5000));
        canvas.drawRect(barLeft, y, barLeft + (barRight - barLeft) * part, y + 1.5f * d, fill(ORANGE));
    }
}

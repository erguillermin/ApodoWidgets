package com.blackbearblan.widgets.w.pagos;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.List;

/** La pantalla completa: un panel de cristal oscuro con la tarjeta, sus datos y dos barras. */
final class Pantalla {
    private Pantalla() {}

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    /** Donde se puede tocar; lo rellena draw. */
    static final class Zones {
        boolean photo;    // el widget de la foto: su casilla de anadir abre la camara
        final RectF close = new RectF(), manage = new RectF(), card = new RectF(), cardBar = new RectF(), backBar = new RectF();
        final RectF front = new RectF(), rear = new RectF(), shineBar = new RectF(), speedBar = new RectF();    // solo el menu negro
        final RectF holder = new RectF();    // la barra de las casillas, de donde sale la capsula
        boolean hideHolder;    // mientras la capsula esta fuera, la barra no se dibuja
        final RectF[] tiles = {new RectF(), new RectF(), new RectF(), new RectF()};
        final int[] tileCard = {-2, -2, -2, -2};    // que tarjeta abre cada casilla; -1 anadir, -2 nada
    }

    private static void text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align) {
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        c.drawText(s, x, y, p);
    }

    /** El texto, achicado si no cabe en el ancho. */
    private static void fit(Canvas c, String s, float x, float y, float size, float wide, int color, Paint.Align align) {
        p.setTextSize(size);
        float real = p.measureText(s);
        text(c, s, x, y, real > wide ? size * wide / real : size, color, false, align);
    }

    private static void shade(Canvas c, float l, float t, float r, float b, float round, int from, int to) {
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(l, t, r, b, from, to, Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(l, t, r, b), round, round, p);
        p.setShader(null);
    }

    /** Una pieza de cristal; "edge" le pone el canto encendido de los botones. */
    private static void glass(Canvas c, RectF r, float round, int alpha, boolean edge, float u) {
        shade(c, r.left, r.top, r.right, r.bottom, round, (alpha + 12) << 24 | 0xFFFFFF, (alpha / 2) << 24 | 0xFFFFFF);
        if (!edge) return;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f * u);
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom, 0x70FFFFFF, 0x26FFFFFF, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, round, round, p);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
    }

    /** Luz ovalada. */
    private static void light(Canvas c, float x, float y, float rx, float ry, int alpha) {
        c.save();
        c.translate(x, y);
        c.scale(1, ry / rx);
        p.setColor(0xFF000000);
        p.setShader(new RadialGradient(0, 0, rx, alpha << 24 | 0xFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(0, 0, rx, p);
        p.setShader(null);
        c.restore();
    }

    /** El fondo: un degradado calido arriba y azulado abajo, con dos luces suaves. */
    private static void behind(Canvas c, float w, float h, float k, float top, float boost) {
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(0, 0, 0, h, new int[] {0xFF776658, 0xFF45496A, 0xFF2C3648}, new float[] {0, .5f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(new RectF(0, 0, w, h), p);
        p.setShader(null);
        light(c, w * .15f, top + 80 * k, 420 * k, 300 * k, Math.round(30 * boost));
        light(c, w * .85f, top + 420 * k, 380 * k, 280 * k, Math.round(18 * boost));
    }

    private static void bar(Canvas c, float l, float y, float r, int percent, float u, float thick) {
        p.setColor(0x26FFFFFF);
        c.drawRoundRect(new RectF(l, y, r, y + thick * u), thick * u / 2, thick * u / 2, p);
        p.setColor(0xFFFFFFFF);
        c.drawRoundRect(new RectF(l, y, l + Math.max(thick * u, (r - l) * percent / 100f), y + thick * u), thick * u / 2, thick * u / 2, p);
    }

    /** El icono de salir: una puerta con una flecha. "half" es la mitad de su alto. */
    static void exit(Canvas c, float x, float y, float half, int color) {
        float k = half / 55f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(13 * k);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
        Path way = new Path();
        way.moveTo(x - 6 * k, y - 55 * k);
        way.lineTo(x - 52 * k, y - 55 * k);
        way.lineTo(x - 52 * k, y + 55 * k);
        way.lineTo(x - 6 * k, y + 55 * k);
        way.moveTo(x - 14 * k, y);
        way.lineTo(x + 55 * k, y);
        way.moveTo(x + 27 * k, y - 30 * k);
        way.lineTo(x + 57 * k, y);
        way.lineTo(x + 27 * k, y + 30 * k);
        c.drawPath(way, p);
        p.setStyle(Paint.Style.FILL);
    }

    private static void icon(Canvas c, int which, float x, float y, float u) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.4f * u);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xB3FFFFFF);
        if (which == 0) {           // tarjeta
            c.drawRoundRect(new RectF(x - 15 * u, y - 10 * u, x + 15 * u, y + 10 * u), 4 * u, 4 * u, p);
            c.drawLine(x - 15 * u, y - 3 * u, x + 15 * u, y - 3 * u, p);
        } else if (which == 1) {    // numeros
            c.drawLine(x - 5 * u, y - 11 * u, x - 8 * u, y + 11 * u, p);
            c.drawLine(x + 8 * u, y - 11 * u, x + 5 * u, y + 11 * u, p);
            c.drawLine(x - 11 * u, y - 4 * u, x + 12 * u, y - 4 * u, p);
            c.drawLine(x - 12 * u, y + 4 * u, x + 11 * u, y + 4 * u, p);
        } else if (which == 2) {    // saldo
            c.drawCircle(x, y, 12 * u, p);
            c.drawArc(new RectF(x - 5 * u, y - 6 * u, x + 7 * u, y + 6 * u), 50, 260, false, p);
            c.drawLine(x - 8 * u, y - 2 * u, x + 1 * u, y - 2 * u, p);
            c.drawLine(x - 8 * u, y + 2 * u, x + 1 * u, y + 2 * u, p);
        } else {                    // persona
            c.drawCircle(x, y - 5 * u, 6 * u, p);
            c.drawArc(new RectF(x - 11 * u, y + 4 * u, x + 11 * u, y + 24 * u), 180, 180, false, p);
        }
        p.setStyle(Paint.Style.FILL);
    }

    private static Bitmap misted;
    private static String mistedFor = "";

    /** El fondo difuminado que se ve a traves de la tarjeta; se calcula una vez y se guarda para que el giro vaya fluido. */
    static Bitmap mist(float w, float h, float cardTop) {
        String key = w + "x" + h + "@" + cardTop;
        if (!key.equals(mistedFor)) {
            Bitmap back = Bitmap.createBitmap(Math.max(1, Math.round(w)), Math.max(1, Math.round(h)), Bitmap.Config.ARGB_8888);
            behind(new Canvas(back), w, h, w * .92f / 800f, cardTop, 2.4f);
            misted = Tarjetas.frost(back, 5);
            mistedFor = key;
        }
        return misted;
    }

    static boolean showsBack(float angle) {
        float a = ((angle % 360) + 360) % 360;
        return a > 90 && a < 270;
    }

    /** La cara que se ve ahora mismo, con su reflejo si esta girando. */
    static Bitmap side(RectF face, float w, float h, Bitmap mist, Tarjetas.Card card, float angle, int opacity, int shine, boolean en) {
        Bitmap out = Bitmap.createBitmap(Math.max(1, Math.round(face.width())), Math.max(1, Math.round(face.height())), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        RectF r = new RectF(0, 0, out.getWidth(), out.getHeight());
        float round = r.width() * 22 / 340f;
        Path edge = new Path();
        edge.addRoundRect(r, round, round, Path.Direction.CW);
        c.save();
        c.clipPath(edge);
        p.setColor(0xFF000000);
        c.drawBitmap(mist, new Rect(0, 0, mist.getWidth(), mist.getHeight()), new RectF(-face.left, -face.top, w - face.left, h - face.top), p);
        c.restore();
        if (showsBack(angle)) Tarjetas.back(c, r, card, opacity, en);
        else Tarjetas.card(c, r, card, opacity, en);
        // el reflejo: una franja de luz que cruza la tarjeta en cada media vuelta
        float phase = (((angle % 180) + 180) % 180) / 180f;
        float force = (float) Math.sin(Math.PI * phase);
        if (force > .02f && shine > 0) {
            float x = r.width() * (1.5f * phase - .25f), wide = r.width() * .28f;
            c.save();
            c.clipPath(edge);
            p.setColor(0xFF000000);
            p.setShader(new LinearGradient(x - wide, 0, x + wide, wide * .9f,
                new int[] {0x00FFFFFF, Math.min(255, Math.round(170 * force * shine / 60)) << 24 | 0xEAF6FF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
            c.drawRect(r, p);
            p.setShader(null);
            c.restore();
        }
        return out;
    }

    /** Donde caen las cuatro esquinas de la tarjeta girada: arriba izquierda, arriba derecha, abajo derecha, abajo izquierda. */
    static float[] quad(RectF face, float angle) {
        float shown = showsBack(angle) ? angle - 180 : angle;
        double a = Math.toRadians(shown);    // gira sobre su eje central, como una puerta giratoria
        float hw = face.width() / 2, hh = face.height() / 2, deep = face.width() * 2.8f;
        float[] out = new float[8];
        float[][] corners = {{-hw, -hh}, {hw, -hh}, {hw, hh}, {-hw, hh}};
        for (int i = 0; i < 4; i++) {
            double x = corners[i][0] * Math.cos(a), z = corners[i][0] * Math.sin(a), y = corners[i][1];
            double f = deep / (deep + z);
            x *= f;
            y *= f;
            out[i * 2] = face.centerX() + (float) x;
            out[i * 2 + 1] = face.centerY() + (float) y;
        }
        return out;
    }

    static void project(Canvas c, Bitmap side, float[] to) {
        float w = side.getWidth(), h = side.getHeight();
        Matrix m = new Matrix();
        m.setPolyToPoly(new float[] {0, 0, w, 0, w, h, 0, h}, 0, to, 0, 4);
        p.setColor(0xFF000000);
        c.drawBitmap(side, m, p);
    }

    private static void spaced(Canvas c, String t, float x, float y, float size, float gap, int color) {
        for (int i = 0; i < t.length(); i++) {
            String one = t.substring(i, i + 1);
            text(c, one, x, y, size, color, false, Paint.Align.LEFT);
            x += p.measureText(one) + gap;
        }
    }

    static void draw(Canvas c, float w, float h, List<Tarjetas.Card> all, int at, float slide, float angle, int opacity, int backdrop, boolean en, Zones z) {
        // medidas pensadas en 540 de ancho; si el telefono es bajo, todo encoge
        float u = Math.min(w / 540f, h / 1140f);
        float x = (w - 540 * u) / 2, top = 20 * u + Math.max(0, h - 1140 * u) / 3;
        Tarjetas.Card card = all.get(at);
        boolean sample = card.id == 0;    // todavia no hay ninguna guardada
        float cardTop = top + 448 * u, k = 428 * u / 800f;
        behind(c, w, h, w * .92f / 800f, cardTop, 1);

        // titulo grande y la fecha a la derecha
        text(c, en ? "Your" : "Tus", x + 40 * u, top + 92 * u, 52 * u, 0xFFFFFFFF, true, Paint.Align.LEFT);
        text(c, en ? "cards" : "tarjetas", x + 40 * u, top + 148 * u, 52 * u, 0xFFFFFFFF, true, Paint.Align.LEFT);
        java.util.Locale where = en ? java.util.Locale.UK : new java.util.Locale("es", "ES");
        java.util.Date now = new java.util.Date();
        fit(c, new java.text.SimpleDateFormat("EEEE, d MMMM", where).format(now).toUpperCase(where) + "  |", x + 500 * u, top + 74 * u, 17 * u, 230 * u, 0xCCFFFFFF, Paint.Align.RIGHT);
        text(c, new java.text.SimpleDateFormat("HH:mm", where).format(now), x + 500 * u, top + 100 * u, 17 * u, 0xCCFFFFFF, false, Paint.Align.RIGHT);

        // las casillas: tus tarjetas y la de anadir; la elegida va en blanco
        RectF holder = new RectF(x + 30 * u, top + 186 * u, x + 510 * u, top + 312 * u);
        z.holder.set(holder);
        if (!z.hideHolder) glass(c, holder, 34 * u, 4, true, u);
        int first = Math.max(0, Math.min(at - 1, all.size() - 3));
        for (int i = 0; i < 4; i++) {
            RectF r = z.tiles[i];
            r.set(x + (42 + i * 116) * u, top + 198 * u, x + (150 + i * 116) * u, top + 300 * u);
            int which = sample ? (i == 0 ? at : i == 1 ? -1 : -2)
                : first + i < all.size() && i < 3 ? first + i : i == Math.min(3, all.size()) ? -1 : -2;
            z.tileCard[i] = which;
            if (which == -2 || z.hideHolder) continue;
            boolean on = which == at;
            if (on) {
                p.setColor(0xF0FFFFFF);
                c.drawRoundRect(r, 24 * u, 24 * u, p);
            } else glass(c, r, 24 * u, 18, false, u);
            int ink = on ? 0xFF1D222C : 0xFFFFFFFF;
            p.setColor(ink);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.4f * u);
            float cx = r.centerX(), cy = r.top + 38 * u;
            if (which < 0) {
                c.drawLine(cx - 12 * u, cy, cx + 12 * u, cy, p);
                c.drawLine(cx, cy - 12 * u, cx, cy + 12 * u, p);
            } else {
                c.drawRoundRect(new RectF(cx - 16 * u, cy - 11 * u, cx + 16 * u, cy + 11 * u), 4 * u, 4 * u, p);
                c.drawLine(cx - 16 * u, cy - 3 * u, cx + 16 * u, cy - 3 * u, p);
            }
            p.setStyle(Paint.Style.FILL);
            String label = which < 0 ? (z.photo ? (en ? "Photo" : "Foto") : en ? "Add" : "A\u00f1adir") : sample ? (en ? "Sample" : "Ejemplo") : "\u00b7" + all.get(which).last;
            text(c, label, cx, r.bottom - 20 * u, 18 * u, ink, true, Paint.Align.CENTER);
        }
        text(c, en ? "Tap the card to turn it around" : "Toca la tarjeta para darle la vuelta", x + 40 * u, top + 346 * u, 19 * u, 0xCCFFFFFF, false, Paint.Align.LEFT);

        // la tarjeta grande de cristal
        glass(c, new RectF(x + 30 * u, top + 368 * u, x + 510 * u, top + 816 * u), 48 * u, 20, true, u);
        String kind = sample ? (en ? "YOUR CARD" : "TU TARJETA") : (card.type.isEmpty() ? (en ? "CARD" : "TARJETA") : card.type.toUpperCase(java.util.Locale.ROOT));
        spaced(c, kind, x + 62 * u, top + 416 * u, 17 * u, 5 * u, 0xB3FFFFFF);
        RectF pill = new RectF(x + 390 * u, top + 390 * u, x + 482 * u, top + 428 * u);
        p.setColor(0xE6FFFFFF);
        c.drawRoundRect(pill, 19 * u, 19 * u, p);
        text(c, "\u2022\u2022 " + (card.last.isEmpty() ? "\u2022\u2022" : card.last), pill.centerX(), pill.centerY() + 6 * u, 17 * u, 0xFF1D222C, true, Paint.Align.CENTER);

        float left = x + 56 * u + slide;
        RectF face = new RectF(left, cardTop, left + 800 * k, cardTop + 800 * k / Tarjetas.SHAPE);
        z.card.set(face);
        Bitmap side = side(face, w, h, mist(w, h, cardTop), card, angle, opacity / 4, 60, en);
        project(c, side, quad(face, angle));

        String big = !card.balance.isEmpty() ? card.balance : card.name.isEmpty() ? (sample ? (z.photo ? (en ? "Tap Photo" : "Toca Foto") : en ? "No card yet" : "Sin tarjeta a\u00fan") : "\u2022\u2022 " + card.last) : card.name;
        fit(c, big, x + 62 * u, top + 774 * u, 40 * u, 416 * u, 0xFFFFFFFF, Paint.Align.LEFT);
        text(c, !card.balance.isEmpty() ? (en ? "balance written by you" : "saldo anotado por ti") : (en ? "Only a picture: it does not pay" : "Es un dibujo: no sirve para pagar"),
            x + 62 * u, top + 800 * u, 16 * u, 0x99FFFFFF, false, Paint.Align.LEFT);

        // dos casillas con barra, que se arrastran
        String[] rows = en ? new String[] {"CARD", "BACKGROUND"} : new String[] {"TARJETA", "FONDO"};
        String[] hint = en ? new String[] {"Card solidity", "Widget background"} : new String[] {"Opacidad", "Fondo del widget"};
        int[] percent = {opacity, backdrop};
        for (int i = 0; i < 2; i++) {
            RectF r = new RectF(x + (30 + i * 246) * u, top + 834 * u, x + (264 + i * 246) * u, top + 986 * u);
            glass(c, r, 34 * u, 16, true, u);
            spaced(c, rows[i], r.left + 24 * u, r.top + 36 * u, 14 * u, 3 * u, 0xB3FFFFFF);
            text(c, percent[i] + "%", r.left + 24 * u, r.top + 82 * u, 36 * u, 0xFFFFFFFF, true, Paint.Align.LEFT);
            text(c, hint[i], r.left + 24 * u, r.top + 108 * u, 15 * u, 0x99FFFFFF, false, Paint.Align.LEFT);
            bar(c, r.left + 24 * u, r.top + 124 * u, r.right - 24 * u, percent[i], u, 8);
            (i == 0 ? z.cardBar : z.backBar).set(r.left + 24 * u, r.top + 96 * u, r.right - 24 * u, r.bottom);
        }

        // la barra de abajo
        RectF nav = new RectF(x + 90 * u, top + 1006 * u, x + 450 * u, top + 1096 * u);
        glass(c, nav, 45 * u, 26, true, u);
        String[] items = en ? new String[] {"Card", "Manage", "Close"} : new String[] {"Tarjeta", "Gestionar", "Cerrar"};
        for (int i = 0; i < 3; i++) {
            RectF r = new RectF(nav.left + (8 + i * 116) * u, nav.top + 7 * u, nav.left + (120 + i * 116) * u, nav.bottom - 7 * u);
            if (i == 0) glass(c, r, 38 * u, 40, false, u);
            float cx = r.centerX(), cy = r.top + 28 * u;
            p.setColor(0xFFFFFFFF);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.4f * u);
            if (i == 0) c.drawRoundRect(new RectF(cx - 15 * u, cy - 10 * u, cx + 15 * u, cy + 10 * u), 4 * u, 4 * u, p);
            else if (i == 1) {
                c.drawCircle(cx, cy, 5 * u, p);
                c.drawCircle(cx, cy, 12 * u, p);
            } else exit(c, cx, cy, 12 * u, 0xFFFFFFFF);
            p.setStyle(Paint.Style.FILL);
            text(c, items[i], cx, r.bottom - 12 * u, 15 * u, 0xFFFFFFFF, true, Paint.Align.CENTER);
            if (i == 1) z.manage.set(r.left, r.top, r.right, r.bottom);
            if (i == 2) z.close.set(r.left, r.top, r.right, r.bottom);
        }
    }
}

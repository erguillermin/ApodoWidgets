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
        final RectF close = new RectF(), manage = new RectF(), card = new RectF(), cardBar = new RectF(), backBar = new RectF();
        final RectF[] pills = {new RectF(), new RectF()};
        final int[] pillCard = {-1, -1};    // que tarjeta abre cada pildora; -1 anadir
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

    /** El fondo: los cuadros en la penumbra y la luz detras de la tarjeta. */
    private static void behind(Canvas c, float w, float h, float k, float top, float boost) {
        p.setColor(0xFF000000);
        c.drawRect(new RectF(0, 0, w, h), p);
        float side = 234 * k, x0 = w / 2 - 2.5f * side, y0 = top + 82 * k - side;
        for (int row = -4; row < 7; row++)
            for (int col = 0; col < 5; col++) {
                float l = x0 + col * side, t = y0 + row * side;
                if (t > h || t + side < 0) continue;
                float away = Math.abs(t + side / 2 - (top + 210 * k)) / h;
                int tone = Math.max(0, Math.round(((row * 3 + col * 5) % 4 + 1) * 8 * (1 - 1.7f * away) * boost));
                shade(c, l, t, l + side, t + side, 0, tone << 24 | 0xFFFFFF, 0x00FFFFFF);
                p.setColor(Math.max(0, Math.min(255, Math.round(34 * (1 - 1.5f * away) * boost))) << 24 | 0xFFFFFF);
                p.setStrokeWidth(boost * 1.6f * k);
                c.drawLine(l, t, l + side, t, p);
                c.drawLine(l, t, l, t + side, p);
            }
        light(c, w / 2, top + 210 * k, 560 * k, 360 * k, 120);
    }

    private static void bar(Canvas c, float l, float y, float r, int percent, float u, float thick) {
        p.setColor(0x26FFFFFF);
        c.drawRoundRect(new RectF(l, y, r, y + thick * u), thick * u / 2, thick * u / 2, p);
        p.setColor(0xFFFFFFFF);
        c.drawRoundRect(new RectF(l, y, l + Math.max(thick * u, (r - l) * percent / 100f), y + thick * u), thick * u / 2, thick * u / 2, p);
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
    private static Bitmap mist(float w, float h, float cardTop) {
        String key = w + "x" + h + "@" + cardTop;
        if (!key.equals(mistedFor)) {
            Bitmap back = Bitmap.createBitmap(Math.max(1, Math.round(w)), Math.max(1, Math.round(h)), Bitmap.Config.ARGB_8888);
            behind(new Canvas(back), w, h, w * .92f / 800f, cardTop, 3.2f);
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
    static Bitmap side(RectF face, float w, float h, Bitmap mist, Tarjetas.Card card, float angle, int opacity, boolean en) {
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
        if (force > .02f) {
            float x = r.width() * (1.5f * phase - .25f), wide = r.width() * .28f;
            c.save();
            c.clipPath(edge);
            p.setColor(0xFF000000);
            p.setShader(new LinearGradient(x - wide, 0, x + wide, wide * .9f,
                new int[] {0x00FFFFFF, Math.round(170 * force) << 24 | 0xEAF6FF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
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

    private static void project(Canvas c, Bitmap side, float[] to) {
        float w = side.getWidth(), h = side.getHeight();
        Matrix m = new Matrix();
        m.setPolyToPoly(new float[] {0, 0, w, 0, w, h, 0, h}, 0, to, 0, 4);
        p.setColor(0xFF000000);
        c.drawBitmap(side, m, p);
    }

    static void draw(Canvas c, float w, float h, List<Tarjetas.Card> all, int at, float slide, float angle, int opacity, int backdrop, boolean en, Zones z) {
        // medidas pensadas en 540 de ancho; si el telefono es bajo, todo encoge
        float u = Math.min(w / 540f, h / 1140f);
        float x = (w - 540 * u) / 2, top = 40 * u + Math.max(0, h - 1140 * u) / 3;
        Tarjetas.Card card = all.get(at);
        float cardTop = top + 232 * u;
        float k = 484 * u / 800f;
        behind(c, w, h, w * .92f / 800f, cardTop, 1);

        z.close.set(x + 458 * u, top + 24 * u, x + 512 * u, top + 78 * u);
        glass(c, z.close, 27 * u, 24, true, u);
        p.setColor(0xFFFFFFFF);
        p.setStrokeWidth(2.4f * u);
        float cx = z.close.centerX(), cy = z.close.centerY();
        c.drawLine(cx - 9 * u, cy - 9 * u, cx + 9 * u, cy + 9 * u, p);
        c.drawLine(cx - 9 * u, cy + 9 * u, cx + 9 * u, cy - 9 * u, p);
        text(c, en ? "Your card" : "Tu tarjeta", x + 28 * u, top + 124 * u, 34 * u, 0xFFFFFFFF, true, Paint.Align.LEFT);

        // las dos pildoras: la tarjeta que se ve y la siguiente (o anadir otra)
        for (int i = 0; i < 2; i++) {
            RectF r = z.pills[i];
            r.set(x + (28 + i * 248) * u, top + 148 * u, x + (264 + i * 248) * u, top + 204 * u);
            int which = i == 0 ? at : all.size() > 1 ? (at + 1) % all.size() : -1;
            z.pillCard[i] = which;
            if (i == 0) glass(c, r, 28 * u, 30, true, u);
            String label = which < 0 ? (en ? "+ Add another" : "+ A\u00f1adir otra")
                : (all.get(which).type.isEmpty() ? (en ? "Card" : "Tarjeta") : all.get(which).type) + "  \u00b7" + all.get(which).last;
            text(c, label, r.centerX(), r.centerY() + 7 * u, 20 * u, i == 0 ? 0xFFFFFFFF : 0x80FFFFFF, false, Paint.Align.CENTER);
        }

        // la tarjeta de cristal: el fondo se ve a traves, un poco difuminado
        float left = x + 28 * u + slide;
        RectF face = new RectF(left, cardTop, left + 800 * k, cardTop + 800 * k / Tarjetas.SHAPE);
        z.card.set(face);
        Bitmap side = side(face, w, h, mist(w, h, cardTop), card, angle, opacity / 4, en);
        project(c, side, quad(face, angle));

        // cuatro datos
        String[] names = en ? new String[] {"Type", "Ends in", "Balance", "Holder"} : new String[] {"Tipo", "Termina", "Saldo", "Titular"};
        String[] values = {card.type.isEmpty() ? (en ? "Other" : "Otra") : card.type, card.last,
            card.balance.isEmpty() ? "--" : card.balance, card.name.isEmpty() ? "--" : card.name};
        float tiles = top + 562 * u;
        for (int i = 0; i < 4; i++) {
            RectF r = new RectF(x + (28 + i * 124) * u, tiles, x + (140 + i * 124) * u, tiles + 150 * u);
            glass(c, r, 22 * u, 20, false, u);
            icon(c, i, r.centerX(), r.top + 38 * u, u);
            text(c, names[i], r.centerX(), r.top + 88 * u, 19 * u, 0xE6FFFFFF, false, Paint.Align.CENTER);
            fit(c, values[i], r.centerX(), r.top + 126 * u, 18 * u, 98 * u, 0xCCFFFFFF, Paint.Align.CENTER);
        }

        // el panel con las dos barras y el boton
        float panel = tiles + 170 * u;
        glass(c, new RectF(x + 28 * u, panel, x + 512 * u, panel + 312 * u), 26 * u, 14, false, u);
        String[] rows = en ? new String[] {"Card solidity", "Widget background"} : new String[] {"Opacidad de la tarjeta", "Fondo del widget"};
        int[] percent = {opacity, backdrop};
        for (int i = 0; i < 2; i++) {
            float y = panel + (48 + i * 82) * u;
            text(c, rows[i], x + 56 * u, y, 19 * u, 0xE6FFFFFF, false, Paint.Align.LEFT);
            text(c, percent[i] + "%", x + 484 * u, y, 19 * u, 0xE6FFFFFF, false, Paint.Align.RIGHT);
            bar(c, x + 56 * u, y + 18 * u, x + 484 * u, percent[i], u, 8);
            (i == 0 ? z.cardBar : z.backBar).set(x + 56 * u, y - 14 * u, x + 484 * u, y + 46 * u);
        }
        z.manage.set(x + 56 * u, panel + 220 * u, x + 484 * u, panel + 282 * u);
        glass(c, z.manage, 31 * u, 22, true, u);
        text(c, en ? "Manage cards" : "Gestionar tarjetas", z.manage.centerX(), z.manage.centerY() + 7 * u, 20 * u, 0xFFFFFFFF, false, Paint.Align.CENTER);
        text(c, en ? "Only a picture: it does not pay." : "Es un dibujo: no sirve para pagar.", w / 2, panel + 350 * u, 16 * u, 0x66FFFFFF, false, Paint.Align.CENTER);
    }
}

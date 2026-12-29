package com.blackbearblan.widgets.w.pagos;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.List;

/** El menu grande de "Tarjeta con foto": cristal sobre negro, con casillas y barras. */
final class Oscura {
    private Oscura() {}

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private static void text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align, float wide) {
        p.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        p.setTextAlign(align);
        p.setTextSize(size);
        float real = p.measureText(s);
        if (real > wide) p.setTextSize(size * wide / real);
        p.setColor(color);
        c.drawText(s, x, y + size * .35f, p);    // "y" es el centro de la linea
    }

    private static void glass(Canvas c, RectF r, float round, int alpha, int edge, float u) {
        p.setColor(alpha << 24 | 0xFFFFFF);
        c.drawRoundRect(r, round, round, p);
        if (edge == 0) return;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3 * u);
        p.setColor(edge << 24 | 0xFFFFFF);
        c.drawRoundRect(r, round, round, p);
        p.setStyle(Paint.Style.FILL);
    }

    private static void bar(Canvas c, float l, float y, float r, int percent, float u) {
        p.setColor(0x2EFFFFFF);
        c.drawRoundRect(new RectF(l, y, r, y + 14 * u), 7 * u, 7 * u, p);
        p.setColor(0xFFFFFFFF);
        c.drawRoundRect(new RectF(l, y, l + Math.max(14 * u, (r - l) * percent / 100f), y + 14 * u), 7 * u, 7 * u, p);
    }

    private static void spot(Canvas c, float x, float y, float radius, int rgb) {
        p.setColor(0xFF000000);
        p.setShader(new RadialGradient(x, y, radius, 0xFF000000 | rgb, rgb, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, radius, p);
        p.setShader(null);
    }

    private static void behind(Canvas c, float w, float h) {
        p.setColor(0xFF050506);
        c.drawRect(new RectF(0, 0, w, h), p);
        spot(c, w * .09f, h * .30f, w * .95f, 0x2A2A2D);
        spot(c, w * .53f, h * .44f, w * .70f, 0x201F1F);
        spot(c, w * .88f, h * .16f, w * .75f, 0x141416);
        spot(c, w * .23f, h * .71f, w * .75f, 0x161618);
        spot(c, w * .78f, h * .67f, w * .70f, 0x0F0F11);
    }

    private static String name(Tarjetas.Card card, boolean en) {
        if (card.type.equals("Mastercard")) return "Master";
        if (card.type.equals("Visa") || card.type.equals("Amex")) return card.type;
        return en ? "Card" : "Tarjeta";
    }

    static void draw(Canvas c, float w, float h, List<Tarjetas.Card> all, int at, float slide, float angle, int opacity, int backdrop,
            int shine, int speed, boolean en, Pantalla.Zones z) {
        // medidas de la maqueta, de 1080 de ancho; si el telefono es bajo, todo encoge
        float u = Math.min(w / 1080f, h / 2200f);
        float x = (w - 1080 * u) / 2, top = Math.max(0, h - 2200 * u) / 2;
        Tarjetas.Card card = all.get(at);
        boolean sample = card.id == 0;
        behind(c, w, h);

        RectF face = new RectF(x + 210 * u + slide, top + 130 * u, x + 870 * u + slide, top + 130 * u + 660 * u / Tarjetas.SHAPE);
        z.card.set(face);
        // la tarjeta conserva su tono azulado: se ve a traves el mismo cristal que en el otro menu
        Bitmap side = Pantalla.side(face, w, h, Pantalla.mist(w, h, top + 130 * u), card, angle, opacity / 4, shine, en);
        Pantalla.project(c, side, Pantalla.quad(face, angle));

        z.close.set(x + 916 * u, top + 130 * u, x + 1024 * u, top + 238 * u);
        glass(c, z.close, 54 * u, 22, 80, u);
        p.setColor(0xFFFFFFFF);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(5 * u);
        c.drawLine(x + 954 * u, top + 168 * u, x + 986 * u, top + 200 * u, p);
        c.drawLine(x + 954 * u, top + 200 * u, x + 986 * u, top + 168 * u, p);
        p.setStyle(Paint.Style.FILL);

        text(c, en ? "Your card" : "Tu tarjeta", x + 56 * u, top + 631 * u, 58 * u, 0xFFFFFFFF, true, Paint.Align.LEFT, 960 * u);

        // frente y dorso: la elegida va en una pastilla
        boolean turned = Pantalla.showsBack(angle);
        z.front.set(x + 55 * u, top + 696 * u, x + 525 * u, top + 802 * u);
        z.rear.set(x + 555 * u, top + 696 * u, x + 1025 * u, top + 802 * u);
        glass(c, turned ? z.rear : z.front, 53 * u, 38, 110, u);
        text(c, en ? "Front" : "Frente", z.front.centerX(), z.front.centerY(), 36 * u, turned ? 0xFF8A8A8C : 0xFFFFFFFF, false, Paint.Align.CENTER, 400 * u);
        text(c, en ? "Back" : "Dorso", z.rear.centerX(), z.rear.centerY(), 36 * u, turned ? 0xFFFFFFFF : 0xFF8A8A8C, false, Paint.Align.CENTER, 400 * u);

        // cuatro casillas: tres tarjetas y la de la foto
        int first = Math.max(0, Math.min(at - 1, all.size() - 3));
        float[] fill = {.62f, .45f, .45f, .55f};    // adorno, como en la imagen
        float ty = top + 838 * u;
        for (int i = 0; i < 4; i++) {
            RectF r = z.tiles[i];
            r.set(x + (55 + i * 249) * u, ty, x + (277 + i * 249) * u, ty + 330 * u);
            int which = i == 3 ? -1 : first + i < all.size() ? first + i : -1;
            z.tileCard[i] = which;
            boolean on = which == at;
            glass(c, r, 44 * u, on ? 44 : i == 3 ? 38 : 20, 0, u);
            float cx = r.centerX(), cy = ty + 75 * u;
            p.setColor(0xFFBCBCBE);
            if (i == 3) {
                c.drawRoundRect(new RectF(cx - 30 * u, cy - 19 * u, cx + 30 * u, cy + 23 * u), 9 * u, 9 * u, p);
                c.drawRect(new RectF(cx - 12 * u, cy - 27 * u, cx + 12 * u, cy - 17 * u), p);
                p.setColor(0xFF424244);
                c.drawCircle(cx, cy + 3 * u, 13 * u, p);
            } else {
                c.drawRoundRect(new RectF(cx - 30 * u, cy - 21 * u, cx + 30 * u, cy + 21 * u), 8 * u, 8 * u, p);
                p.setColor(0xFF424244);
                c.drawRect(new RectF(cx - 30 * u, cy - 10 * u, cx + 30 * u, cy - 2 * u), p);
            }
            boolean empty = i < 3 && which < 0;
            String label = i == 3 ? (en ? "Photo" : "Foto") : empty ? (en ? "Free" : "Libre") : sample ? (en ? "Sample" : "Ejemplo") : name(all.get(which), en);
            String value = i == 3 ? (en ? "Add" : "A\u00f1adir") : empty || sample ? "\u2022\u2022\u2022\u2022" : "\u2022\u2022\u2022\u2022 " + all.get(which).last;
            text(c, label, cx, ty + 165 * u, 36 * u, 0xFFFFFFFF, false, Paint.Align.CENTER, 200 * u);
            bar(c, r.left + 32 * u, ty + 216 * u, r.right - 32 * u, empty ? 0 : Math.round(fill[i] * 100), u);
            text(c, value, cx, ty + 285 * u, 32 * u, 0xFFD9D9DA, false, Paint.Align.CENTER, 200 * u);
        }

        // el panel con las cuatro barras, que se arrastran
        float pt = top + 1218 * u;
        glass(c, new RectF(x + 55 * u, pt, x + 1025 * u, pt + 703 * u), 48 * u, 18, 0, u);
        String[] rows = en ? new String[] {"Card", "Widget background", "Light reflection", "Spin speed"}
            : new String[] {"Tarjeta", "Fondo del widget", "Reflejo de luz", "Velocidad del giro"};
        int[] percent = {opacity, backdrop, shine, speed};
        RectF[] zone = {z.cardBar, z.backBar, z.shineBar, z.speedBar};
        for (int i = 0; i < 4; i++) {
            float y = pt + (75 + i * 132) * u;
            text(c, rows[i], x + 108 * u, y, 36 * u, 0xFFFFFFFF, false, Paint.Align.LEFT, 650 * u);
            text(c, percent[i] + " %", x + 970 * u, y, 33 * u, 0xFFDDDDDE, false, Paint.Align.RIGHT, 200 * u);
            bar(c, x + 108 * u, y + 43 * u, x + 970 * u, percent[i], u);
            zone[i].set(x + 108 * u, y + 20 * u, x + 970 * u, y + 90 * u);
        }
        z.manage.set(x + 106 * u, pt + 568 * u, x + 974 * u, pt + 674 * u);
        glass(c, z.manage, 53 * u, 30, 100, u);
        text(c, en ? "Manage cards" : "Gestionar tarjetas", z.manage.centerX(), z.manage.centerY(), 36 * u, 0xFFFFFFFF, false, Paint.Align.CENTER, 800 * u);

        float y = top + 2011 * u;
        text(c, en ? "Details" : "Datos", x + 56 * u, y, 52 * u, 0xFFFFFFFF, true, Paint.Align.LEFT, 960 * u);
        String last = card.last.isEmpty() ? "\u2022\u2022\u2022\u2022" : card.last;
        String one = sample ? (en ? "No card yet: tap Photo to add one." : "Todav\u00eda no hay tarjeta: toca Foto para a\u00f1adirla.")
            : (card.type.isEmpty() ? (en ? "Card" : "Tarjeta") : card.type) + (en ? " ending in " : " terminada en ") + last
                + (card.name.isEmpty() ? "." : (en ? ", in the name of " : ", a nombre de ") + card.name + ".");
        String two = !card.balance.isEmpty() ? (en ? "Balance written by you: " : "Saldo anotado por ti: ") + card.balance
            : en ? "The app keeps neither the photo nor the full number." : "La app no guarda la foto ni el n\u00famero entero.";
        text(c, one, x + 56 * u, y + 68 * u, 32 * u, 0xFF828284, false, Paint.Align.LEFT, 968 * u);
        text(c, two, x + 56 * u, y + 116 * u, 32 * u, 0xFF828284, false, Paint.Align.LEFT, 968 * u);
    }
}

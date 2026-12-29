package com.blackbearblan.widgets.w.pagos;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Las tarjetas guardadas y su dibujo: tarjetas negras de cristal. Del numero solo se guardan
 * los 4 ultimos.
 */
final class Tarjetas {
    private Tarjetas() {}

    static final class Card {
        long id;
        String type = "", last = "", name = "", balance = "";    // el saldo lo anota el usuario
    }

    /** Cada widget guarda lo suyo: "pagos" el de siempre y "pagos_foto" el que lee una foto. */
    static String store(boolean photo) { return photo ? "pagos_foto" : "pagos"; }

    static SharedPreferences prefs(Context c, String store) { return c.getSharedPreferences(store, 0); }

    static List<Card> all(Context c, String store) {
        List<Card> out = new ArrayList<Card>();
        try {
            JSONArray list = new JSONArray(prefs(c, store).getString("lista", "[]"));
            for (int i = 0; i < list.length(); i++) {
                JSONObject j = list.getJSONObject(i);
                Card card = new Card();
                card.id = j.getLong("id");
                card.type = j.optString("t");
                card.last = j.optString("u");
                card.name = j.optString("n");
                card.balance = j.optString("s");
                out.add(card);
            }
        } catch (JSONException e) {
            android.util.Log.w("Tarjetas", e);
        }
        return out;
    }

    private static void write(Context c, String store, List<Card> list) {
        JSONArray out = new JSONArray();
        try {
            for (Card card : list)
                out.put(new JSONObject().put("id", card.id).put("t", card.type).put("u", card.last).put("n", card.name).put("s", card.balance));
        } catch (JSONException e) {
            android.util.Log.w("Tarjetas", e);
        }
        prefs(c, store).edit().putString("lista", out.toString()).apply();
    }

    static void add(Context c, String store, Card card) {
        card.id = System.currentTimeMillis();
        List<Card> list = all(c, store);
        list.add(card);
        write(c, store, list);
        prefs(c, store).edit().putInt("actual", list.size() - 1).apply();
    }

    static void delete(Context c, String store, long id) {
        List<Card> list = all(c, store);
        for (int i = list.size() - 1; i >= 0; i--) if (list.get(i).id == id) list.remove(i);
        write(c, store, list);
        prefs(c, store).edit().putInt("actual", 0).apply();
    }

    static int opacity(Context c, String store) { return prefs(c, store).getInt("opacidad", 55); }

    static int backdrop(Context c, String store) { return prefs(c, store).getInt("fondo", 100); }

    // ---- dibujo ----

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private static void text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align) {
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        p.setShadowLayer(size * .2f, 0, size * .06f, 0x88000000);
        c.drawText(s, x, y, p);
        p.clearShadowLayer();
    }

    /** La forma de una tarjeta de verdad: 85,60 por 53,98 mm (ancho dividido por alto). */
    static final float SHAPE = 85.6f / 53.98f;

    /** Una tarjeta negra de cristal, de frente, en el hueco r. */
    private static void body(Canvas c, RectF r, int opacity) {
        float u = r.width() / 340f;
        float round = 22 * u;
        Path edge = new Path();
        edge.addRoundRect(r, round, round, Path.Direction.CW);
        int alpha = Math.round(255 * (.3f + .68f * opacity / 100f)) << 24;
        c.save();
        c.clipPath(edge);
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom, alpha | 0x10181C, alpha | 0x030405, Shader.TileMode.CLAMP));
        c.drawRect(r, p);
        p.setShader(null);
        // la luz fria que resbala por la tarjeta
        glow(c, r.left + r.width() * .12f, r.top, r.width() * .62f, 84, 0x3A5662);
        glow(c, r.right, r.bottom, r.width() * .45f, 52, 0x2C424C);
        c.restore();
        // el canto: casi invisible arriba y encendido abajo
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f * u);
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(0, r.top, 0, r.bottom, 0x30A9C3CF, 0xA6A9C3CF, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, round, round, p);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);

    }

    /** La parte de atras: la banda plateada, los numeros y el nombre. */
    static void back(Canvas c, RectF r, Card card, int opacity, boolean en) {
        float u = r.width() / 340f;
        body(c, r, opacity);
        RectF band = new RectF(r.left, r.top + 24 * u, r.right, r.top + 68 * u);
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(band.left, band.top, band.right, band.bottom,
            new int[] {0xFFE9EEF1, 0xFFB9C2C8, 0xFFE4F6F8, 0xFFD9CDEB, 0xFFC3CBD0}, null, Shader.TileMode.CLAMP));
        c.drawRect(band, p);
        p.setShader(null);
        String last = card.last.isEmpty() ? "\u2022\u2022\u2022\u2022" : card.last;
        text(c, "\u2022\u2022\u2022\u2022  \u2022\u2022\u2022\u2022  \u2022\u2022\u2022\u2022  " + last, r.left + 30 * u, r.top + 112 * u, 22 * u, 0xFFD5DBDE, false, Paint.Align.LEFT);
        text(c, card.name.toUpperCase(java.util.Locale.getDefault()), r.left + 30 * u, r.top + 140 * u, 13 * u, 0xFFAEB8BD, false, Paint.Align.LEFT);
        text(c, card.type, r.right - 28 * u, r.bottom - 26 * u, 18 * u, 0xFFD5DBDE, true, Paint.Align.RIGHT);
        text(c, en ? "Only a picture" : "Solo es un dibujo", r.left + 30 * u, r.bottom - 26 * u, 11 * u, 0xFF6F7A7F, false, Paint.Align.LEFT);
    }

    static void card(Canvas c, RectF r, Card card, int opacity, boolean en) {
        float u = r.width() / 340f;
        body(c, r, opacity);

        // el chip, plateado
        RectF chip = new RectF(r.left + 30 * u, r.top + 46 * u, r.left + 74 * u, r.top + 80 * u);
        p.setColor(0xFFE4DADE);
        c.drawRoundRect(chip, 6 * u, 6 * u, p);
        p.setColor(0xFF7E7278);
        p.setStrokeWidth(1.2f * u);
        c.drawLine(chip.left, chip.top + 11 * u, chip.left + 15 * u, chip.top + 11 * u, p);
        c.drawLine(chip.left, chip.top + 23 * u, chip.left + 15 * u, chip.top + 23 * u, p);
        c.drawLine(chip.right - 15 * u, chip.top + 11 * u, chip.right, chip.top + 11 * u, p);
        c.drawLine(chip.right - 15 * u, chip.top + 23 * u, chip.right, chip.top + 23 * u, p);
        c.drawLine(chip.left + 15 * u, chip.top, chip.left + 15 * u, chip.bottom, p);
        c.drawLine(chip.right - 15 * u, chip.top, chip.right - 15 * u, chip.bottom, p);
        // sin contacto
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(2.2f * u);
        p.setColor(0xFF6F8B9C);
        float x = r.left + 92 * u, y = chip.centerY();
        for (int i = 0; i < 4; i++) {
            float a = (4 + i * 5) * u;
            c.drawArc(new RectF(x - a, y - a, x + a, y + a), -42, 84, false, p);
        }
        p.setStyle(Paint.Style.FILL);

        text(c, card.type, r.right - 28 * u, r.top + 42 * u, 21 * u, 0xFFD5DBDE, true, Paint.Align.RIGHT);
        String last = card.last.isEmpty() ? "\u2022\u2022\u2022\u2022" : card.last;
        text(c, "\u2022\u2022\u2022\u2022  \u2022\u2022\u2022\u2022  \u2022\u2022\u2022\u2022  " + last, r.left + 30 * u, r.bottom - 52 * u, 22 * u, 0xFF8E9A9F, false, Paint.Align.LEFT);
        text(c, card.name.toUpperCase(java.util.Locale.getDefault()), r.left + 30 * u, r.bottom - 24 * u, 13 * u, 0xFF6F7A7F, false, Paint.Align.LEFT);
    }

    /** El fondo negro del widget, con un resto de luz fria; "solid" de 0 (transparente) a 100. */
    static void backdrop(Canvas c, float w, float h, float round, int solid) {
        if (solid <= 0) return;
        float f = solid / 100f;
        Path edge = new Path();
        edge.addRoundRect(new RectF(0, 0, w, h), round, round, Path.Direction.CW);
        c.save();
        c.clipPath(edge);
        p.setColor(Math.round(255 * f) << 24);
        c.drawRect(new RectF(0, 0, w, h), p);
        glow(c, w * .2f, h * .1f, w * .6f, Math.round(70 * f), 0x223640);
        glow(c, w * .85f, h * .9f, w * .5f, Math.round(46 * f), 0x1E2A30);
        c.restore();
    }

    static void glow(Canvas c, float x, float y, float r, int alpha, int rgb) {
        p.setColor(0xFF000000);
        p.setShader(new RadialGradient(x, y, r, alpha << 24 | rgb, rgb, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
    }

    /** Lo de detras visto a traves de un cristal esmerilado: se encoge y se emborrona. */
    static Bitmap frost(Bitmap from, int shrink) {
        int w = Math.max(2, from.getWidth() / shrink), h = Math.max(2, from.getHeight() / shrink);
        Bitmap small = from;
        while (small.getWidth() / 2 > w) small = Bitmap.createScaledBitmap(small, small.getWidth() / 2, Math.max(1, small.getHeight() / 2), true);
        small = Bitmap.createScaledBitmap(small, w, h, true);
        int[] px = new int[w * h];
        small.getPixels(px, 0, w, 0, 0, w, h);
        for (int pass = 0; pass < 2; pass++) px = soft(px, w, h, 2);
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(px, 0, w, 0, 0, w, h);
        return out;
    }

    /** Difuminado que respeta la transparencia. */
    private static int[] soft(int[] in, int w, int h, int r) {
        int[] out = new int[in.length];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                long alpha = 0, red = 0, green = 0, blue = 0;
                int n = (2 * r + 1) * (2 * r + 1);
                for (int j = Math.max(0, y - r); j <= Math.min(h - 1, y + r); j++)
                    for (int i = Math.max(0, x - r); i <= Math.min(w - 1, x + r); i++) {
                        int v = in[j * w + i], a = v >>> 24;
                        alpha += a;
                        red += (v >> 16 & 255) * a;
                        green += (v >> 8 & 255) * a;
                        blue += (v & 255) * a;
                    }
                if (alpha > 0)
                    out[y * w + x] = (int) (alpha / n) << 24 | (int) (red / alpha) << 16 | (int) (green / alpha) << 8 | (int) (blue / alpha);
            }
        return out;
    }

    /** El widget: la tarjeta de cristal sobre el fondo negro, los puntos de pagina y el boton de ajustes. */
    static Bitmap widget(int w, int h, Card card, int opacity, int solid, int count, int at, boolean en) {
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float bar = h * .13f;
        backdrop(c, w, h, w * .075f, solid);
        float cw = Math.min(w * .92f, (h - bar) * .9f * SHAPE), ch = cw / SHAPE;
        float top = (h - bar - ch) / 2 + bar * .12f;
        RectF r = new RectF((w - cw) / 2, top, (w + cw) / 2, top + ch);
        if (card == null) {
            card(c, r, new Card(), 45, en);
            text(c, en ? "Tap to add a card" : "Toca para a\u00f1adir una tarjeta", w / 2f, r.top + ch * .48f, ch * .085f, 0xFFFFFFFF, true, Paint.Align.CENTER);
        } else card(c, r, card, opacity, en);
        float y = h - bar / 2;
        for (int i = 0; i < count && count > 1; i++) {
            p.setColor(i == at ? 0xFFFFFFFF : 0x66FFFFFF);
            c.drawCircle(w / 2f + (i - (count - 1) / 2f) * bar * .45f, y, bar * .11f, p);
        }
        // ajustes: tres puntos, pegados a la esquina donde esta la zona que se toca
        float gx = w - bar * .7f;
        p.setColor(0x80000000);
        c.drawCircle(gx, y, bar * .42f, p);
        p.setColor(0xFFFFFFFF);
        for (int i = -1; i <= 1; i++) c.drawCircle(gx + i * bar * .18f, y, bar * .055f, p);
        return b;
    }
}

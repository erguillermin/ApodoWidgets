package com.blackbearblan.widgets.w.esp;

import android.graphics.*;
import java.util.ArrayList;
import java.util.List;

/** Dibuja la baraja: la tarjeta de delante y los bordes de las tres siguientes. */
public final class PilaArt {
    private PilaArt() {}

    /**
     * w, h en pixeles; u = pixeles por dp. photos y titles: la de delante y las tres siguientes (y una mas
     * para que entre por detras). t de 0 a 1: la de delante sale y las demas avanzan.
     */
    public static Bitmap draw(int w, int h, float u, Bitmap[] photos, String[] titles, String[] counts, float t) {
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        // de atras hacia delante
        for (int i = 4; i >= 1; i--) {
            float depth = i - t;
            if (titles[i] == null || depth > 3.999f) continue;
            card(c, w, h, u, depth, photos[i], titles[i], counts[i], Math.min(1, 4 - depth), 0);
        }
        if (titles[0] != null) card(c, w, h, u, 0, photos[0], titles[0], counts[0], (1 - t) * (1 - t * .4f), t);
        return out;
    }

    private static void card(Canvas c, int w, int h, float u, float depth, Bitmap photo, String title, String count,
                             float alpha, float leaving) {
        if (alpha <= .01f) return;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        float peek = 11 * u, top = peek * 3;
        float side = 12 * u, inset = side + 10 * u * depth;
        h -= Math.round(10 * u);
        RectF box = new RectF(inset, top - peek * depth, w - inset, h - peek * depth);
        float r = 20 * u;
        c.save();
        if (leaving > 0) {
            // viene hacia delante: crece mientras se desvanece
            float grow = 1 + .14f * leaving;
            c.translate(0, 5 * u * leaving);
            c.scale(grow, grow, box.centerX(), box.centerY());
        }
        Path shape = new Path();
        shape.addRoundRect(box, r, r, Path.Direction.CW);
        int a = (int) (255 * Math.max(0, Math.min(1, alpha)));

        // sombra hacia arriba para separar una tarjeta de la otra
        p.setColor((a * 70 / 255) << 24);
        c.drawRoundRect(new RectF(box.left - u, box.top - 3 * u, box.right + u, box.bottom), r, r, p);

        c.save();
        c.clipPath(shape);
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(0, box.top, 0, box.bottom, a << 24 | 0x2B3242, a << 24 | 0x131722,
            Shader.TileMode.CLAMP));
        c.drawRect(box.left, box.top, box.right, box.bottom, p);
        p.setShader(null);
        if (photo != null) {
            // la foto llena la tarjeta sin deformarse
            float want = box.width() / box.height(), has = photo.getWidth() / (float) photo.getHeight();
            int cw = photo.getWidth(), ch = photo.getHeight();
            if (has > want) cw = Math.round(ch * want);
            else ch = Math.round(cw / want);
            int x = (photo.getWidth() - cw) / 2, y = (photo.getHeight() - ch) / 2;
            p.setColor(0xFF000000);
            p.setAlpha(a);
            c.drawBitmap(photo, new Rect(x, y, x + cw, y + ch), box, p);
        }
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(0, box.top, 0, box.bottom, new int[] {(a * 80 / 255) << 24, 0,
            (a * 235 / 255) << 24}, new float[] {0, .35f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(box.left, box.top, box.right, box.bottom, p);
        p.setShader(null);
        // las de atras, mas oscuras
        if (depth > 0) {
            p.setColor((int) (a * Math.min(.55f, .2f * depth)) << 24);
            c.drawRect(box.left, box.top, box.right, box.bottom, p);
        }
        // el texto aparece cuando la tarjeta llega delante
        int ink = (int) (a * Math.max(0, 1 - depth));
        if (ink > 4) {
            p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            p.setTextAlign(Paint.Align.RIGHT);
            p.setTextSize(11 * u);
            p.setColor(ink << 24 | 0xE2E8F0);
            c.drawText(count, box.right - 14 * u, box.top + 20 * u, p);
            p.setTextAlign(Paint.Align.LEFT);
            p.setTextSize(Math.min(17 * u, box.height() * .14f));
            p.setColor(ink << 24 | 0xFFFFFF);
            List<String> lines = wrap(title, p, box.width() - 28 * u, box.height() > 130 * u ? 3 : 2);
            float line = p.getTextSize() * 1.2f;
            float y = box.bottom - 40 * u - line * (lines.size() - 1);
            for (String s : lines) {
                c.drawText(s, box.left + 14 * u, y, p);
                y += line;
            }
        }
        c.restore();

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1, u));
        p.setColor((a * 70 / 255) << 24 | 0xFFFFFF);
        c.drawRoundRect(box, r, r, p);
        c.restore();
    }

    private static List<String> wrap(String text, Paint p, float width, int most) {
        List<String> lines = new ArrayList<String>();
        String line = "";
        for (String word : text.split("\\s+")) {
            String longer = line.isEmpty() ? word : line + " " + word;
            if (line.isEmpty() || p.measureText(longer) <= width) line = longer;
            else {
                lines.add(line);
                line = word;
                if (lines.size() == most) break;
            }
        }
        if (lines.size() < most) lines.add(line);
        else {
            String last = lines.get(most - 1);
            while (last.length() > 1 && p.measureText(last + "\u2026") > width) last = last.substring(0, last.length() - 1);
            lines.set(most - 1, last + "\u2026");
        }
        return lines;
    }
}

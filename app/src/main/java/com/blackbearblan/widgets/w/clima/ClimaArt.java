package com.blackbearblan.widgets.w.clima;

import android.graphics.*;

/** Los iconos de cristal: sol, nubes de dos burbujas, lluvia, nieve... Se dibujan en un cuadro de 240. */
final class ClimaArt {
    static final int SUN = 0, PARTLY = 1, CLOUDY = 2, FOG = 3, DRIZZLE = 4, RAIN = 5, STORM = 6, SNOW = 7,
        SLEET = 8, HAIL = 9, MOON = 10, MOON_CLOUD = 11;

    static int kind(int code, boolean day) {
        if (code == 0) return day ? SUN : MOON;
        if (code <= 2) return day ? PARTLY : MOON_CLOUD;
        if (code == 3) return CLOUDY;
        if (code <= 48) return FOG;
        if (code == 56 || code == 57 || code == 66 || code == 67) return SLEET;
        if (code <= 55) return DRIZZLE;
        if (code <= 65 || (code >= 80 && code <= 82)) return RAIN;
        if (code <= 77 || code == 85 || code == 86) return SNOW;
        return code == 95 ? STORM : HAIL;
    }

    private final int size;
    private final Bitmap half, quarter, small;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG),
        soft = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final LinearGradient drops = new LinearGradient(0, 140, 0, 222, 0xFF1E8CEC, 0xFF6CECFA, Shader.TileMode.CLAMP);

    ClimaArt(int size) {
        this.size = size;
        half = Bitmap.createBitmap(size / 2, size / 2, Bitmap.Config.ARGB_8888);
        quarter = Bitmap.createBitmap(size / 4, size / 4, Bitmap.Config.ARGB_8888);
        small = Bitmap.createBitmap(Math.max(8, size / 6), Math.max(8, size / 6), Bitmap.Config.ARGB_8888);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
    }

    private static float wave(float t, float period, float shift) {
        return (float) Math.sin(2 * Math.PI * (t / period + shift));
    }

    /** t va de 0 a 8 segundos y vuelve a empezar. "out" es cuadrado, del tamano pedido al crear. */
    void draw(Bitmap out, int kind, float t) {
        out.eraseColor(0);
        Canvas c = new Canvas(out);
        c.scale(size / 240f, size / 240f);
        float bob = 2.6f * wave(t, 4, 0);
        if (kind == SUN) { sun(c, 120, 120, 52, t); return; }
        if (kind == MOON) { moon(c, 120, 112, 48, t); return; }
        if (kind == PARTLY) { sun(c, 144, 100, 42, t); glass(c, out, 108, 136 + bob, 55, false); return; }
        if (kind == MOON_CLOUD) { moon(c, 148, 90, 42, t); glass(c, out, 108, 140 + bob, 55, false); return; }
        if (kind == CLOUDY) {
            glass(c, out, 156 + 3 * wave(t, 8, 0), 88 - bob * .6f, 40, true);
            glass(c, out, 108, 134 + bob, 54, false);
            return;
        }
        if (kind == FOG) fog(c, t);
        else if (kind == DRIZZLE) rain(c, t, new float[] {92, 120, 148}, 1.6f, true);
        else if (kind == RAIN) rain(c, t, new float[] {86, 108, 130, 152}, 1f, false);
        else if (kind == STORM) bolt(c, t);
        else if (kind == SNOW) snow(c, t);
        else if (kind == SLEET) {
            flake(c, 94, 180, 22, t * 45, 6);
            rain(c, t, new float[] {134, 156}, 1f, false);
        } else hail(c, t);
        glass(c, out, 120, (kind == FOG ? 96 : 96) + bob, 54, false);
    }

    private void sun(Canvas c, float x, float y, float r, float t) {
        int[] colors = {0xFFFF3006, 0xFFFF6404, 0xFFFFA506, 0xFFFFD40C, 0xFFFFF21E};
        float k = r * 1.72f;
        line.setStrokeWidth(r * .27f);
        for (int pass = 0; pass < 2; pass++) {
            // primero un borde claro, como el canto de un cristal
            float dx = pass == 0 ? -2.4f : 0;
            line.setShader(pass == 0 ? null : new LinearGradient(x - k * .7f, y + k * .7f, x + k * .7f, y - k * .7f,
                colors, null, Shader.TileMode.CLAMP));
            line.setColor(pass == 0 ? 0xC0FFFFFF : 0xFF000000);
            for (int i = 0; i < 10; i++) {
                double a = -Math.PI / 2 + 2 * Math.PI * (i / 10f + t / 8f);
                float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
                c.drawLine(x + cos * r * 1.22f + dx, y + sin * r * 1.22f, x + cos * r * 1.64f + dx, y + sin * r * 1.64f, line);
            }
        }
        line.setShader(null);
        fill.setShader(null);
        fill.setColor(0xC0FFFFFF);
        c.drawCircle(x - 2.4f, y - .6f, r, fill);
        fill.setColor(0xFF000000);
        fill.setShader(new LinearGradient(x - r * .9f, y + r * .9f, x + r * .9f, y - r * .9f,
            new int[] {0xFFFF1E00, 0xFFFF4800, 0xFFFF8200, 0xFFFFC400, 0xFFFFF014}, null, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, fill);
        fill.setShader(null);
    }

    private void moon(Canvas c, float x, float y, float r, float t) {
        Path full = new Path(), bite = new Path();
        full.addCircle(x, y, r, Path.Direction.CW);
        bite.addOval(new RectF(x - r * .35f, y - r * 1.25f, x + r * 1.45f, y + r * .55f), Path.Direction.CW);
        full.op(bite, Path.Op.DIFFERENCE);
        c.save();
        c.rotate(4 * wave(t, 8, 0), x, y);
        fill.setColor(0xFF000000);
        fill.setShader(new LinearGradient(0, y - r, 0, y + r, new int[] {0xFFFFDE50, 0xFFFAAA1E, 0xFFF07323},
            null, Shader.TileMode.CLAMP));
        c.drawPath(full, fill);
        c.restore();
        fill.setShader(null);
        float[][] stars = {{52, 62, 9}, {190, 48, 7}, {204, 120, 5}, {66, 140, 5}};
        for (int i = 0; i < stars.length; i++) {
            float k = .55f + .45f * wave(t, 2, i * .27f), q = stars[i][2] * (.6f + .4f * k), sx = stars[i][0], sy = stars[i][1];
            Path p = new Path();
            p.moveTo(sx, sy - q);
            p.quadTo(sx, sy, sx + q, sy);
            p.quadTo(sx, sy, sx, sy + q);
            p.quadTo(sx, sy, sx - q, sy);
            p.quadTo(sx, sy, sx, sy - q);
            fill.setColor(0xFFFFBE28);
            fill.setAlpha((int) (255 * (.4f + .6f * k)));
            c.drawPath(p, fill);
        }
        fill.setAlpha(255);
    }

    private Paint blue(float width) {
        line.setColor(0xFF000000);
        line.setShader(drops);
        line.setStrokeWidth(width);
        return line;
    }

    private void rain(Canvas c, float t, float[] xs, float period, boolean drizzle) {
        int[] longs = {26, 34, 20, 30};
        Paint p = blue(drizzle ? 9 : 11);
        for (int i = 0; i < xs.length; i++) {
            for (int j = 0; j < 2; j++) {
                float u = (t / period + i * .31f + j * .5f) % 1, y = 134 + u * 76;
                float l = (drizzle ? 5 : longs[i % 4] * .85f) * Math.min(1, (1 - u) * 3.5f);
                c.drawLine(xs[i], y, xs[i], y + l + .1f, p);
            }
        }
        line.setShader(null);
    }

    private void hail(Canvas c, float t) {
        fill.setColor(0xFF000000);
        fill.setShader(drops);
        float[] xs = {88, 124, 156};
        for (int i = 0; i < xs.length; i++) {
            float u = (t + i * .37f) % 1;
            c.drawCircle(xs[i], 140 + u * u * 70, 8, fill);
        }
        fill.setShader(null);
    }

    private void flake(Canvas c, float x, float y, float r, float degrees, float width) {
        Paint p = blue(width);
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(degrees + i * 60);
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            c.drawLine(x, y, x + cos * r, y + sin * r, p);
            float bx = x + cos * r * .58f, by = y + sin * r * .58f;
            for (int s = -1; s <= 1; s += 2)
                c.drawLine(bx, by, bx + (float) Math.cos(a + s * .8) * r * .36f, by + (float) Math.sin(a + s * .8) * r * .36f, p);
        }
        line.setShader(null);
    }

    private void snow(Canvas c, float t) {
        flake(c, 120, 180 + 4 * wave(t, 4, 0), 34, t * 45, 8);
        for (int i = 0; i < 2; i++) {
            float u = (t / 2 + i * .5f) % 1;
            if (u < .92f) flake(c, i == 0 ? 78 : 164, 152 + u * 62, 11, t * 90, 4);
        }
    }

    private void bolt(Canvas c, float t) {
        float u = t % 2, y = 8 + 3 * wave(t, 2, 0);
        boolean flash = u < .12f || (u > .2f && u < .34f);
        float glow = flash ? 1 : u > .34f ? Math.max(0, 1 - (u - .34f) * 2.5f) : 0;
        Path p = new Path();
        float[] pts = {104, 132, 140, 132, 132, 164, 152, 164, 112, 222, 120, 180, 100, 180};
        p.moveTo(pts[0], pts[1] + y);
        for (int i = 2; i < pts.length; i += 2) p.lineTo(pts[i], pts[i + 1] + y);
        p.close();
        if (glow > 0) {
            fill.setShader(new RadialGradient(126, 178, 70, ((int) (190 * glow) << 24) | 0x78D7FF, 0x0078D7FF,
                Shader.TileMode.CLAMP));
            c.drawCircle(126, 178, 70, fill);
        }
        fill.setColor(0xFF000000);
        fill.setShader(flash ? null : drops);
        if (flash) fill.setColor(0xFFD8F8FF);
        c.drawPath(p, fill);
        fill.setShader(null);
    }

    private void fog(Canvas c, float t) {
        float[][] bars = {{150, 124}, {170, 150}, {190, 112}, {210, 80}};
        line.setColor(0xF28CB0D2);
        line.setStrokeWidth(11);
        for (int i = 0; i < bars.length; i++) {
            float x = 120 + 14 * wave(t, 4, i * .23f);
            c.drawLine(x - bars[i][1] / 2, bars[i][0], x + bars[i][1] / 2, bars[i][0], line);
        }
    }

    /** Nube de cristal: lo que queda detras se ve borroso. Dos burbujas, la pequena encima. */
    private void glass(Canvas c, Bitmap out, float cx, float cy, float r, boolean back) {
        float ax = cx - .62f * r, bx = ax + 1.41f * r, bottom = cy + r;
        Path shape = new Path(), little = new Path();
        shape.addCircle(ax, cy, r, Path.Direction.CW);
        Path base = new Path();
        base.addRect(ax, cy, bx, bottom, Path.Direction.CW);
        shape.op(base, Path.Op.UNION);
        little.addCircle(bx, bottom - .78f * r, .78f * r, Path.Direction.CW);
        shape.op(little, Path.Op.UNION);

        // sombra suave abajo a la izquierda
        fill.setShader(null);
        fill.setColor(0x52697FA5);
        fill.setMaskFilter(new BlurMaskFilter(Math.max(1, size / 240f * 7), BlurMaskFilter.Blur.NORMAL));
        c.save();
        c.translate(-4, 7);
        Path outside = new Path(shape);
        outside.offset(4, -7);
        c.clipPath(outside, Region.Op.DIFFERENCE);
        c.drawPath(shape, fill);
        c.restore();
        fill.setMaskFilter(null);

        shrink(out, half);
        shrink(half, quarter);
        shrink(quarter, small);
        blur(small);
        BitmapShader blurred = new BitmapShader(small, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix m = new Matrix();
        m.setScale(240f / small.getWidth(), 240f / small.getHeight());
        blurred.setLocalMatrix(m);
        fill.setColor(0xFF000000);
        fill.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        c.drawPath(shape, fill);
        fill.setXfermode(null);
        soft.setShader(blurred);
        c.drawPath(shape, soft);
        soft.setShader(null);

        fill.setShader(new LinearGradient(ax - r, bottom, bx + r, cy - r,
            back ? 0x808CAAD2 : 0x70D2E0F2, back ? 0xA0B4C8E6 : 0xA8FFFFFF, Shader.TileMode.CLAMP));
        c.drawPath(shape, fill);
        fill.setShader(null);
        fill.setColor(0x26EBF6FF);
        c.drawPath(little, fill);

        line.setShader(new LinearGradient(0, cy - r, 0, bottom, 0x90FFFFFF, 0xFFFFFFFF, Shader.TileMode.CLAMP));
        line.setColor(0xFF000000);
        line.setStrokeWidth(2);
        c.drawPath(shape, line);
        c.drawPath(little, line);
        line.setShader(null);
    }

    /** Suaviza la copia pequena: dos pasadas de media, contando cuanto se ve cada punto. */
    private static void blur(Bitmap b) {
        int w = b.getWidth(), h = b.getHeight();
        int[] a = new int[w * h], o = new int[w * h];
        b.getPixels(a, 0, w, 0, 0, w, h);
        for (int pass = 0; pass < 1; pass++) {
            line(a, o, w, h, 1, w);
            line(o, a, h, w, w, 1);
        }
        b.setPixels(a, 0, w, 0, 0, w, h);
    }

    private static void line(int[] in, int[] out, int n, int rows, int step, int stride) {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < n; x++) {
                int a = 0, r = 0, g = 0, b = 0;
                for (int k = -2; k <= 2; k++) {
                    if (x + k < 0 || x + k >= n) continue;
                    int v = in[y * stride + (x + k) * step], al = v >>> 24;
                    a += al;
                    r += ((v >> 16) & 255) * al;
                    g += ((v >> 8) & 255) * al;
                    b += (v & 255) * al;
                }
                out[y * stride + x * step] = a == 0 ? 0 : (a / 5) << 24 | (r / a) << 16 | (g / a) << 8 | (b / a);
            }
        }
    }

    private void shrink(Bitmap from, Bitmap to) {
        to.eraseColor(0);
        new Canvas(to).drawBitmap(from, null, new Rect(0, 0, to.getWidth(), to.getHeight()), soft);
    }
}

package com.blackbearblan.widgets.w.cielo;

import android.content.Context;
import android.graphics.*;
import com.blackbearblan.widgets.R;
import java.util.Random;

/**
 * Los iconos del tiempo: una nube en 3D que se forma por dentro (64 fotos en bucle),
 * sol, luna, nieve, lluvia, granizo, niebla y rayo. Todo en un lienzo de 760 x 700.
 */
final class CieloArt {
    static final int SUN = 0, MOON = 1, SUN_CLOUD = 2, MOON_CLOUD = 3, CLOUDY = 4, FOG = 5,
        DRIZZLE = 6, RAIN = 7, SLEET = 8, SNOW = 9, STORM = 10, HAIL = 11;
    static final float W = 760, H = 700;
    /** Lo que tarda la nube en volver a su forma inicial; tambien lo que dura la animacion. */
    static final float LOOP = 8f;
    private static final int FRAMES = 64;
    private static final float CLOUD_W = 700, CLOUD_H = CLOUD_W * 281 / 480, CX = 30, CY = 18;
    private static final float BASE = CY + CLOUD_H;
    private static final double TAU = Math.PI * 2;

    /** Las capas: todo junto, o por separado para que el widget se mueva siempre. */
    static final int ALL = 0, BACK = 1, PARTS = 2, BOLT = 3;
    int layer = ALL;
    /** Cada cuantos segundos se repite la lluvia o la nieve. */
    float period = LOOP;

    private final Context context;
    private final Bitmap[] frames = new Bitmap[FRAMES];
    private Bitmap sun, moon;
    private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    CieloArt(Context c) { context = c; }

    static int kind(int code, boolean day) {
        if (code == 0) return day ? SUN : MOON;
        if (code <= 2) return day ? SUN_CLOUD : MOON_CLOUD;
        if (code == 3) return CLOUDY;
        if (code <= 48) return FOG;
        if (code == 56 || code == 57 || code == 66 || code == 67) return SLEET;
        if (code <= 55) return DRIZZLE;
        if (code <= 65 || code >= 80 && code <= 82) return RAIN;
        if (code <= 86) return SNOW;
        if (code == 96 || code == 99) return HAIL;
        return STORM;
    }

    private Bitmap frame(int i) {
        if (frames[i] == null) {
            int id = context.getResources().getIdentifier("cl_nube_" + (i < 10 ? "0" : "") + i, "drawable",
                context.getPackageName());
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inScaled = false;
            frames[i] = BitmapFactory.decodeResource(context.getResources(), id, o);
        }
        return frames[i];
    }

    private Bitmap photo(int id) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        return BitmapFactory.decodeResource(context.getResources(), id, o);
    }

    private static float wave(float t, float turns, float phase) {
        return (float) Math.sin(TAU * turns * t / LOOP + phase);
    }

    /** "t" en segundos; en 0 y en LOOP el dibujo es el mismo. */
    void draw(Canvas c, int kind, float t) {
        switch (kind) {
            case SUN: sun(c, 380, 320 + 7 * wave(t, 1, 0), 400, t); break;
            case MOON: stars(c, t); moon(c, 380, 320 + 7 * wave(t, 1, 0), 350, t); break;
            case SUN_CLOUD:
                sun(c, 420, 240 + 3 * wave(t, 1, 3), 320, t);
                cloud(c, t, 0, 45, 225, .80f, 1, 1, 1, 0xC0FF8A1E, .58f, .10f, .62f, 0, 0, 0, 0);
                break;
            case MOON_CLOUD:
                stars(c, t);
                moon(c, 440, 228 + 3 * wave(t, 1, 3), 290, t);
                cloud(c, t, 0, 30, 230, .80f, .62f, .68f, .86f, 0, 0, 0, 0, 0, 0, 0, 0);
                break;
            case CLOUDY:
                cloud(c, t, 30, 200, 40, .70f, .50f, .53f, .60f, 0, 0, 0, 0, 0, 0, 0, 0);
                cloud(c, t, 0, 20, 170, .84f, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0);
                break;
            case FOG:
                cloud(c, t, 0, 60, 30, .82f, .84f, .87f, .92f, 0, 0, 0, 0, 0, 0, 0, 0);
                fog(c, t);
                break;
            case DRIZZLE:
                drops(c, t, false, true);
                cloud(c, t, 0, CX, CY, 1, .86f, .92f, 1, 0x803C8CFF, .68f, .80f, .50f, 0x7028C8FF, .66f, .74f, .25f);
                drops(c, t, true, true);
                break;
            case RAIN:
                drops(c, t, false, false);
                cloud(c, t, 30, 200, 14, .70f, .34f, .38f, .55f, 0, 0, 0, 0, 0, 0, 0, 0);
                cloud(c, t, 0, CX, CY, 1, .66f, .76f, 1, 0xD01452F0, .74f, .82f, .62f, 0xB000B4FF, .68f, .80f, .24f);
                drops(c, t, true, false);
                break;
            case SLEET:
                drops(c, t, false, false);
                flakes(c, t, false, 40);
                cloud(c, t, 0, CX, CY, 1, .86f, .92f, 1, 0x903C8CFF, .68f, .80f, .52f, 0x7028C8FF, .66f, .74f, .25f);
                drops(c, t, true, false);
                flakes(c, t, true, 40);
                break;
            case SNOW:
                flakes(c, t, false, 150);
                cloud(c, t, 0, CX, CY, 1, .88f, .94f, 1, 0xD81A5CFF, .76f, .80f, .64f, 0xD000C8FF, .68f, .78f, .24f);
                flakes(c, t, true, 150);
                break;
            case STORM:
                storm(c, t);
                break;
            case HAIL:
                hail(c, t, false);
                cloud(c, t, 30, 14, 14, .70f, .36f, .40f, .55f, 0, 0, 0, 0, 0, 0, 0, 0);
                cloud(c, t, 0, CX, CY, 1, .84f, .90f, 1, 0x803C8CFF, .68f, .80f, .52f, 0x6028C8FF, .66f, .74f, .25f);
                hail(c, t, true);
                break;
        }
    }

    /**
     * La nube viva, mezclando las dos fotos vecinas. r, g, b la tinen; los dos ultimos grupos son luces
     * de color que la iluminan por dentro (color, sitio en x e y, y radio, en partes de la nube).
     */
    private void cloud(Canvas c, float t, int shift, float x, float y, float size, float r, float g, float b,
            int glow1, float x1, float y1, float r1, int glow2, float x2, float y2, float r2) {
        if (layer == PARTS) return;
        float at = (t / LOOP * FRAMES + shift) % FRAMES;
        int i = (int) at;
        float mix = at - i;
        // flota sin vaiven: varios movimientos pequenos y desacompasados
        x += 4 * wave(t, 1, 1.3f + shift) + 2 * wave(t, 2, 4.1f) + wave(t, 3, .4f);
        y += 6 * wave(t, 1, .2f + shift) + 3 * wave(t, 2, 2.2f) + 1.5f * wave(t, 5, 5);
        RectF to = new RectF(x, y, x + CLOUD_W * size, y + CLOUD_H * size);
        int save = c.saveLayer(new RectF(to.left - 2, to.top - 2, to.right + 2, to.bottom + 2), null);
        ColorMatrix m = new ColorMatrix();
        m.setScale(r, g, b, 1);
        image.setColorFilter(new ColorMatrixColorFilter(m));
        image.setAlpha(255);
        c.drawBitmap(frame(i), null, to, image);
        image.setAlpha(Math.round(mix * 255));
        c.drawBitmap(frame((i + 1) % FRAMES), null, to, image);
        image.setColorFilter(null);
        image.setAlpha(255);
        light(c, to, glow1, x1, y1, r1);
        light(c, to, glow2, x2, y2, r2);
        c.restoreToCount(save);
    }

    private void light(Canvas c, RectF on, int color, float x, float y, float radius) {
        if ((color >>> 24) == 0) return;
        paint.setShader(new RadialGradient(on.left + on.width() * x, on.top + on.height() * y, on.width() * radius,
            new int[] {color, color, color & 0x00FFFFFF}, new float[] {0, .25f, 1}, Shader.TileMode.CLAMP));
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
        c.drawRect(on, paint);
        paint.setXfermode(null);
        paint.setShader(null);
    }

    private void halo(Canvas c, float x, float y, float radius, int color) {
        // el resplandor se apaga antes de llegar al borde; si no, se ve cortado en linea recta
        radius = Math.min(radius, Math.min(Math.min(x, W - x), Math.min(y, 620 - y)));
        paint.setShader(new RadialGradient(x, y, radius, new int[] {color, color & 0x00FFFFFF},
            new float[] {.35f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, radius, paint);
        paint.setShader(null);
    }

    private void sun(Canvas c, float x, float y, float size, float t) {
        if (layer == PARTS) return;
        if (sun == null) sun = photo(R.drawable.cl_sol);
        float pulse = .5f + .3f * wave(t, 1, 1) + .2f * wave(t, 3, 0);
        halo(c, x, y, size * .78f + 18 * pulse, (Math.round(90 + 45 * pulse) << 24) | 0xFF700A);
        c.drawBitmap(sun, null, new RectF(x - size / 2, y - size / 2, x + size / 2, y + size / 2), image);
    }

    private void moon(Canvas c, float x, float y, float size, float t) {
        if (layer == PARTS) return;
        if (moon == null) moon = photo(R.drawable.cl_luna);
        halo(c, x, y, size * .78f, (Math.round(75 + 20 * wave(t, 1, 0)) << 24) | 0x5F87EB);
        c.drawBitmap(moon, null, new RectF(x - size / 2, y - size / 2, x + size / 2, y + size / 2), image);
    }

    private void stars(Canvas c, float t) {
        if (layer == PARTS) return;
        Random random = new Random(9);
        for (int i = 0; i < 55; i++) {
            float x = random.nextFloat() * 740 + 10, y = random.nextFloat() * 600 + 5;
            float r = 1.5f + random.nextFloat() * 2.7f, phase = random.nextFloat() * 6.3f;
            int turns = 1 + random.nextInt(3);
            paint.setColor((Math.round(145 + 85 * wave(t, turns, phase)) << 24) | 0xD2E0FF);
            c.drawCircle(x, y, r, paint);
        }
    }

    private void fog(Canvas c, float t) {
        if (layer == PARTS) return;
        float[][] bars = {{.58f, 610, 34, 120, 36, 1}, {.86f, 540, 40, 200, -50, 1}, {1.10f, 590, 30, 160, 44, 1},
            {1.34f, 500, 26, 125, -32, 1}, {1.48f, 380, 20, 85, 28, 1}};
        paint.setMaskFilter(new BlurMaskFilter(20, BlurMaskFilter.Blur.NORMAL));
        for (int i = 0; i < bars.length; i++) {
            float[] b = bars[i];
            float x = 380 + b[4] * wave(t, b[5], i * 1.3f), y = CY + CLOUD_H * .82f * b[0] + 20;
            paint.setColor(((int) b[3] << 24) | 0xC4D0E4);
            c.drawRoundRect(new RectF(x - b[1] / 2, y - b[2] / 2, x + b[1] / 2, y + b[2] / 2), b[2] / 2, b[2] / 2, paint);
        }
        paint.setMaskFilter(null);
    }

    /** Segundos de vida de la particula mas joven en el instante t; las hay tambien cada "period" mas viejas. */
    private float age(float t, float born) {
        return ((t - born) % period + period) % period;
    }

    /** Cuantas particulas hacen falta para que se vean las mismas aunque el bucle sea mas corto. */
    private int many(int count) {
        return Math.max(1, Math.round(count * period / LOOP));
    }

    private static float fade(float age, float life) {
        return Math.max(0, Math.min(1, Math.min(age / .2f, (life - age) / .45f)));
    }

    private void drops(Canvas c, float t, boolean front, boolean fine) {
        Random random = new Random(fine ? 2 : 1);
        if (layer == BACK) return;
        int count = many(fine ? 300 : 360);
        int[] colors = fine ? new int[] {0x6EC3FF, 0x50AFFF, 0x8CD2FF} : new int[] {0x28A5FF, 0x238CFF, 0x3CBEFF};
        for (int i = 0; i < count; i++) {
            float born = random.nextFloat() * period, x = 100 + random.nextFloat() * 560;
            float y = BASE - 140 + random.nextFloat() * 80;
            float speed = fine ? 150 + random.nextFloat() * 80 : 400 + random.nextFloat() * 120;
            float life = fine ? 1.1f + random.nextFloat() * .7f : .55f + random.nextFloat() * .27f;
            boolean over = random.nextFloat() > .72f;
            int kind = random.nextInt(3);
            if (over != front) continue;
            for (float a = age(t, born); a <= life; a += period) {
            float wide = fine ? 6 + kind * 1.5f : 9 + kind * 3, tall = fine ? 18 + kind * 5 : 52 + kind * 14;
            float end = y + speed * a + (fine ? 0 : 150 * a * a), alpha = fade(a, life);
            paint.setShader(new LinearGradient(x, end - tall, x, end, colors[kind],
                ((int) (235 * alpha) << 24) | colors[kind], Shader.TileMode.CLAMP));
            Path tail = new Path();
            tail.moveTo(x, end - tall);
            tail.lineTo(x + wide * .4f, end - wide / 2);
            tail.lineTo(x - wide * .4f, end - wide / 2);
            tail.close();
            c.drawPath(tail, paint);
            paint.setShader(null);
            paint.setColor(((int) (255 * alpha) << 24) | colors[kind]);
            c.drawCircle(x, end - wide / 2, wide * .45f, paint);
            }
        }
    }

    private void flakes(Canvas c, float t, boolean front, int count) {
        Random random = new Random(count == 40 ? 4 : 3);
        int[] colors = {0x12A0FF, 0x1882FA, 0x28B9FF, 0x2869EB};
        if (layer == BACK) return;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        int total = many(count * 4 / 3);
        for (int i = 0; i < total; i++) {
            float born = random.nextFloat() * period, x = 70 + random.nextFloat() * 610;
            float y = BASE - 120 + random.nextFloat() * 80, speed = 95 + random.nextFloat() * 80;
            float life = 1.8f + random.nextFloat() * 1.1f, size = 8 + random.nextFloat() * 13;
            float angle = random.nextFloat() * 60, turn = random.nextFloat() * 90 - 45;
            float phase = random.nextFloat() * 6.3f, flip = 1 + random.nextInt(3);
            boolean over = random.nextFloat() > .66f;
            int color = colors[random.nextInt(4)];
            if (over != front) continue;
            for (float a = age(t, born); a <= life; a += period) {
            paint.setColor(((int) (255 * fade(a, life)) << 24) | color);
            paint.setStrokeWidth(Math.max(2, size * .19f));
            c.save();
            c.translate(x + 7 * (float) Math.sin(phase + a * 2), y + speed * a);
            c.rotate(angle + turn * a);
            // al voltearse se ve de canto
            c.scale(1, Math.max(.2f, Math.abs((float) Math.cos(phase + flip * a))));
            for (int arm = 0; arm < 6; arm++) {
                c.drawLine(0, 0, size, 0, paint);
                c.drawLine(size * .58f, 0, size * .8f, size * .2f, paint);
                c.drawLine(size * .58f, 0, size * .8f, -size * .2f, paint);
                c.rotate(60);
            }
            c.restore();
            }
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private void hail(Canvas c, float t, boolean front) {
        if (layer == BACK) return;
        Random random = new Random(6);
        float floor = BASE + 190;
        for (int i = 0, total = many(62); i < total; i++) {
            float born = random.nextFloat() * period, x = 100 + random.nextFloat() * 560;
            float y = BASE - 100 + random.nextFloat() * 50, speed = 330 + random.nextFloat() * 100;
            float life = 1.1f + random.nextFloat() * .3f, k = random.nextFloat();
            int kind = random.nextInt(3);
            if ((k > .6f) != front) continue;
            for (float a = age(t, born); a <= life; a += period) {
            float py = y + speed * a + 120 * a * a, px = x, ground = floor + 60 * k;
            if (py > ground) {
                // rebote
                float hit = (float) (-speed + Math.sqrt(speed * speed + 480 * (ground - y))) / 240, u = a - hit;
                py = ground - 210 * u + 620 * u * u;
                px += (k - .5f) * 220 * u;
                if (py > ground + 5) continue;
            }
            float r = kind == 0 ? 8 : kind == 1 ? 11 : 15;
            int alpha = (int) (255 * fade(a, life)) << 24;
            paint.setShader(new RadialGradient(px - r * .4f, py - r * .45f, r * 1.7f,
                new int[] {alpha | 0xF5FBFF, alpha | 0x9CC4F0, alpha | 0x4682CD}, new float[] {0, .5f, 1},
                Shader.TileMode.CLAMP));
            c.drawCircle(px, py, r, paint);
            paint.setShader(null);
            }
        }
    }

    private void storm(Canvas c, float t) {
        float down = 0, seen = 0, lit = 0;
        for (float start : layer == BACK ? new float[0] : layer == BOLT ? new float[] {0} : new float[] {.9f, 4.7f}) {
            float u = t - start;
            if (u < 0 || u > 1.35f) continue;
            down = Math.min(1, u / .2f) * Math.min(1, u / .2f);
            if (u < .2f) {
                lit = .35f + .65f * u / .2f;
                seen = 1;
            } else if (u < .62f) {
                // parpadeo del relampago
                float[][] flick = {{1, 1}, {.12f, .45f}, {1, 1}, {.45f, .8f}, {.95f, 1}, {.2f, .6f}, {.9f, 1}};
                float[] f = flick[(int) ((u - .2f) / .06f) % 7];
                lit = f[0];
                seen = f[1];
            } else {
                float k = Math.max(0, 1 - (u - .62f) / .73f);
                lit = .8f * (float) Math.pow(k, 1.6);
                seen = Math.min(1, k * 1.5f);
            }
        }
        // apagada es gris; con el rayo se aclara y se enciende de naranja
        if (layer == BOLT) {
            // solo lo que se enciende: la nube naranja encima de la gris, y el rayo
            if (lit > 0) {
                int save = c.saveLayerAlpha(new RectF(0, 0, W, H), Math.round(255 * Math.min(1, lit * 1.4f)));
                stormCloud(c, 0, lit);
                c.restoreToCount(save);
            }
        } else stormCloud(c, t, lit);
        if (seen <= 0) return;
        float x = CX + CLOUD_W * .43f, y = CY + CLOUD_H * .60f, k = .78f;
        float[][] shape = {{190, 0}, {345, 0}, {245, 175}, {335, 170}, {0, 545}, {110, 262}, {18, 268}};
        Path bolt = new Path();
        bolt.moveTo(x + shape[0][0] * k, y + shape[0][1] * k);
        for (int i = 1; i < shape.length; i++) bolt.lineTo(x + shape[i][0] * k, y + shape[i][1] * k);
        bolt.close();
        c.save();
        c.clipRect(0, 0, W, y + down * 545 * k + 2);
        int alpha = Math.round(255 * seen);
        int[] colors = {0x00BE1E0A, 0xFFF04B0A, 0xFFE88216, 0xFFF5A523, 0xFFFFC446};
        for (int i = 1; i < colors.length; i++) colors[i] = (alpha << 24) | (colors[i] & 0xFFFFFF);
        LinearGradient fill = new LinearGradient(0, y, 0, y + 545 * k, colors,
            new float[] {.02f, .22f, .45f, .75f, 1}, Shader.TileMode.CLAMP);
        paint.setShader(fill);
        paint.setMaskFilter(new BlurMaskFilter(30, BlurMaskFilter.Blur.NORMAL));
        c.drawPath(bolt, paint);
        paint.setMaskFilter(null);
        c.drawPath(bolt, paint);
        paint.setShader(null);
        c.restore();
    }

    private void stormCloud(Canvas c, float t, float lit) {
        float r = .66f + .34f * lit, g = .69f + .31f * lit, b = .77f + .23f * lit;
        int orange = (Math.round(225 * lit) << 24) | 0xFF760A, yellow = (Math.round(235 * lit) << 24) | 0xFFCC24;
        cloud(c, t, 0, CX, CY, 1, r, g, b, orange, .66f, .84f, .78f, yellow, .70f, .80f, .30f);
    }
}

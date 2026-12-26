package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Cabecera de Ajustes: tres tarjetas de cristal que se juntan en una y se quedan, con la luz recorriendolas. */
public class GlassView extends View {
    private static final float LOOP = 9f;
    private static final float WIDE = 326, TALL = 176, ROUND = 80;
    // donde queda cada tarjeta, superpuestas (negra detras, verde, rosa delante), en un lienzo de 360 x 228
    private static final float[] HOME = {98, 114, 130};
    // de donde viene cada una: desplazamiento x, y, tamano e inclinacion
    private static final float[][] AWAY = {{-230, -40, .60f, -.14f}, {250, 0, .80f, .12f}, {-190, 70, .90f, -.10f}};
    // color de la luz y del borde encendido
    private static final int[] GLOW = {0xC8D2E0, 0x35F5CF, 0xFFA070};
    private static final int[] EDGE = {0xF2F6FF, 0x9CFFF0, 0xFFE0BE};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint picture = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final PorterDuffXfermode keep = new PorterDuffXfermode(PorterDuff.Mode.DST_IN);
    private final RectF box = new RectF();
    private final Bitmap[] cards = new Bitmap[3];
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, LOOP);

    private long born = SystemClock.uptimeMillis();

    public GlassView(Context c) {
        super(c);
        setLayerType(LAYER_TYPE_HARDWARE, null);
        int[] art = {R.drawable.glass_1, R.drawable.glass_2, R.drawable.glass_3};
        for (int i = 0; i < 3; i++) cards[i] = BitmapFactory.decodeResource(c.getResources(), art[i]);
        // al tocar, se vuelven a juntar
        setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { born = SystemClock.uptimeMillis(); }
        });
        clock.setDuration((long) (LOOP * 1000));
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) { invalidate(); }
        });
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); clock.start(); }
    @Override protected void onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow(); }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        // cada vez que se entra en Ajustes se ve como se juntan
        if (visible) {
            born = SystemClock.uptimeMillis();
            clock.resume();
        } else clock.pause();
    }

    @Override protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        setMeasuredDimension(width, Math.round(width * 228f / 360f));
    }

    private static float clamp(float x) { return Math.max(0, Math.min(1, x)); }

    private static float ease(float x) { x = clamp(x); return x * x * x * (x * (x * 6 - 15) + 10); }

    private static int tint(int color, float alpha) {
        return (int) (255 * clamp(alpha)) << 24 | (color & 0xFFFFFF);
    }

    /** 0 = separada, 1 = en su sitio. Entran una detras de otra y ahi se quedan. */
    private static float together(float now, int i) {
        return ease((now - i * .35f) / 2.6f);
    }

    /** Luz redonda que se apaga hacia fuera. */
    private void light(float x, float y, float radius, int color, float alpha) {
        paint.setShader(new RadialGradient(x, y, radius,
            new int[] {tint(color, alpha), tint(color, alpha * .35f), tint(color, 0)},
            new float[] {0f, .55f, 1f}, Shader.TileMode.CLAMP));
    }

    private void card(Canvas c, int i, float now) {
        float t = together(now, i), far = 1 - t;
        float[] a = AWAY[i];
        float cx = 180 + a[0] * far, cy = HOME[i] + a[1] * far;
        float size = 1 + (a[2] - 1) * far;
        c.save();
        c.translate(cx, cy);
        c.skew(0, a[3] * far);
        c.scale(size, size);
        box.set(-WIDE / 2, -TALL / 2, WIDE / 2, TALL / 2);

        // la luz cruza cada tarjeta a su ritmo, como en el video
        double turn = now * 2 * Math.PI / LOOP + i * 2.1;
        float lx = (float) Math.cos(turn) * WIDE * .52f;
        float ly = (float) Math.sin(turn * 2 + i) * TALL * .55f;
        // destello que baja de arriba a abajo cuando ya estan juntas
        // al juntarse, y despues cada pocos segundos
        float since = now < 3 ? now - 3 : (now - 3) % 4.5f;
        float flash = clamp(1 - Math.abs(since - i * .25f) / .9f);
        float power = .8f + .2f * flash;

        // resplandor alrededor
        paint.setStyle(Paint.Style.STROKE);
        for (int ring = 6; ring >= 1; ring--) {
            float grow = ring * 2.2f;
            light(lx, ly, WIDE * .62f, GLOW[i], (.07f + .024f * (6 - ring)) * (i == 0 ? .6f : 1) * (.8f + .6f * flash));
            paint.setStrokeWidth(4);
            c.drawRoundRect(new RectF(box.left - grow, box.top - grow, box.right + grow, box.bottom + grow),
                ROUND + grow, ROUND + grow, paint);
        }

        c.drawBitmap(cards[i], null, box, picture);

        paint.setStyle(Paint.Style.FILL);
        // lo que queda lejos de la luz se oscurece
        paint.setShader(new RadialGradient(lx, ly, WIDE * .95f,
            new int[] {0x00000000, 0x30000000, (int) (185 - 90 * flash) << 24},
            new float[] {0f, .4f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(box, ROUND, ROUND, paint);
        // y donde da, se enciende con su color
        light(lx, ly, WIDE * .5f, GLOW[i], (i == 0 ? .42f : .68f) * power + .2f * flash);
        c.drawRoundRect(box, ROUND, ROUND, paint);

        // borde encendido
        paint.setStyle(Paint.Style.STROKE);
        light(lx, ly, WIDE * .7f, EDGE[i], .75f + .25f * flash);
        paint.setStrokeWidth(4.4f);
        paint.setAlpha(255);
        c.drawRoundRect(box, ROUND, ROUND, paint);
        light(lx, ly, WIDE * .28f, 0xFFFFFF, .8f * power);
        paint.setStrokeWidth(1.2f);
        c.drawRoundRect(box, ROUND, ROUND, paint);
        paint.setShader(null);
        c.restore();
    }

    /** Las tres tarjetas tal como se ven en el segundo dado; sin fondo ni marco. */
    private void frame(Canvas c, float now) {
        for (int i = 0; i < 3; i++) card(c, i, now);
        // lo que llega al limite se difumina en vez de cortarse
        paint.setStyle(Paint.Style.FILL);
        paint.setXfermode(keep);
        paint.setShader(new LinearGradient(0, 0, 360, 0, new int[] {0, 0xFF000000, 0xFF000000, 0},
            new float[] {0f, .045f, .955f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 360, 228, paint);
        paint.setShader(new LinearGradient(0, 0, 0, 228, new int[] {0, 0xFF000000, 0xFF000000, 0},
            new float[] {0f, .025f, .975f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 360, 228, paint);
        paint.setShader(null);
        paint.setXfermode(null);
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth();
        if (w <= 0) return;
        c.scale(w / 360f, w / 360f);
        frame(c, (SystemClock.uptimeMillis() - born) / 1000f);
    }
}

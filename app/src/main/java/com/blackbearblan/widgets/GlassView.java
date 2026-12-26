package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Cabecera de Ajustes: tres capsulas de cristal negro que se juntan en vertical, montandose una sobre otra. */
public class GlassView extends View {
    private static final float LOOP = 9f;
    private static final float WIDE = 310, TALL = 104, ROUND = 47;
    // donde queda cada capsula, de arriba abajo, cada una montada sobre la anterior, en un lienzo de 360 x 244
    private static final float[] HOME = {67, 121, 175};
    // desde que altura llega cada una
    private static final float[] FROM = {-90, 0, 90};
    private static final int GLOW = 0xC9D3E2, EDGE = 0xF4F7FF;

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
        setMeasuredDimension(width, Math.round(width * 244f / 360f));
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
        c.save();
        // solo se mueven en vertical
        c.translate(180, HOME[i] + FROM[i] * far);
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
            light(lx, ly, WIDE * .62f, GLOW, (.012f + .006f * (6 - ring)) * (.8f + .8f * flash));
            paint.setStrokeWidth(4);
            c.drawRoundRect(new RectF(box.left - grow, box.top - grow, box.right + grow, box.bottom + grow),
                ROUND + grow, ROUND + grow, paint);
        }

        c.drawBitmap(cards[i], null, box, picture);

        paint.setStyle(Paint.Style.FILL);
        // lo que queda lejos de la luz se oscurece
        paint.setShader(new RadialGradient(lx, ly, WIDE * .95f,
            new int[] {0x00000000, 0x30000000, (int) (90 - 50 * flash) << 24},
            new float[] {0f, .4f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(box, ROUND, ROUND, paint);
        // y donde da, se enciende con su color
        light(lx, ly, WIDE * .5f, GLOW, .14f * power + .1f * flash);
        c.drawRoundRect(box, ROUND, ROUND, paint);

        // borde encendido
        paint.setStyle(Paint.Style.STROKE);
        light(lx, ly, WIDE * .7f, EDGE, .75f + .25f * flash);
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
        c.drawRect(0, 0, 360, 244, paint);
        paint.setShader(new LinearGradient(0, 0, 0, 244, new int[] {0, 0xFF000000, 0xFF000000, 0},
            new float[] {0f, .025f, .975f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 360, 244, paint);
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

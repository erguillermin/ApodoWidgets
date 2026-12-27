package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Cabecera de Ajustes: dos pildoras de cristal negro que giran sobre su eje en diagonal. */
public class GlassView extends View {
    private static final float LOOP = 18f, START = 1.5f;
    // lienzo de 360 x 370
    private static final float W = 360, H = 370;
    private static final float TILT = -40, ROUND = 82, LONG = 420, GAP = 1.5f;
    // segundo y grados girados, medidos sobre el video
    private static final float[][] TURN = {{0, 0}, {2.4f, 0}, {3.6f, 17}, {4.4f, 40}, {5.2f, 57}, {6.3f, 90},
        {7.2f, 124}, {8f, 148}, {9.2f, 180}, {10.4f, 220}, {11.2f, 245}, {11.8f, 270}, {12.8f, 307},
        {13.6f, 324}, {15f, 343}, {17f, 360}, {18f, 360}};
    // cuando y cuanto se encienden por dentro
    private static final float[][] LIGHT = {{0, 0}, {2.4f, 0}, {4.2f, .6f}, {5.6f, 0}, {6.6f, 0}, {8f, 1},
        {9.2f, 0}, {10f, .5f}, {11.2f, 0}, {12.4f, 0}, {14f, 1}, {16.5f, .15f}, {18f, 0}};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape = new Path();
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, LOOP);
    private long born = SystemClock.uptimeMillis();

    public GlassView(Context c) {
        super(c);
        // al tocar, gira desde el principio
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
        if (visible) {
            born = SystemClock.uptimeMillis();
            clock.resume();
        } else clock.pause();
    }

    @Override protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        setMeasuredDimension(width, Math.round(width * H / W));
    }

    private static float at(float[][] keys, float t) {
        for (int i = 1; i < keys.length; i++)
            if (t <= keys[i][0])
                return keys[i - 1][1] + (keys[i][1] - keys[i - 1][1]) * (t - keys[i - 1][0]) / (keys[i][0] - keys[i - 1][0]);
        return keys[keys.length - 1][1];
    }

    private static int tint(int color, float alpha) {
        return (int) (255 * Math.max(0, Math.min(1, alpha))) << 24 | (color & 0xFFFFFF);
    }

    /** Una pildora; side = -1 la de abajo a la izquierda, 1 la de arriba a la derecha. */
    private void pill(Canvas c, int side, float angle, float light) {
        float thick = (float) Math.hypot(Math.cos(angle), .24 * Math.sin(angle));
        float r = ROUND * thick;
        float near = side * GAP, far = side * (GAP + LONG);
        float left = Math.min(near, far), right = Math.max(near, far);
        shape.reset();
        shape.addRoundRect(new RectF(left, -r, right, r), Math.min(r / Math.max(thick, .55f), ROUND), r, Path.Direction.CW);

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, -r, 0, r, 0xFF101316, 0xFF05080A, Shader.TileMode.CLAMP));
        c.drawPath(shape, paint);
        c.save();
        c.clipPath(shape);
        // reflejo en diagonal, como en la imagen
        Path gloss = new Path();
        float edge = near + side * 128 + 26 * (float) Math.sin(angle);
        gloss.moveTo(side < 0 ? left : edge + 74, -r);
        gloss.lineTo(side < 0 ? edge + 74 : right, -r);
        gloss.lineTo(side < 0 ? edge - 74 : right, r);
        gloss.lineTo(side < 0 ? left : edge - 74, r);
        gloss.close();
        paint.setShader(new LinearGradient(0, -r, 0, r, new int[] {0xFF3A4045, 0xFF1A1E22, 0x00101316},
            new float[] {0, .55f, 1}, Shader.TileMode.CLAMP));
        c.drawPath(gloss, paint);
        if (light > 0) {
            // la luz que cruza al girar: una franja alargada, como en el video
            float x = near + side * (60 + 170 * (float) Math.abs(Math.cos(angle)));
            c.save();
            c.translate(x, -side * r * .45f);
            c.scale(2.8f, Math.max(.3f, thick) * .62f);
            paint.setShader(new RadialGradient(0, 0, 75,
                new int[] {tint(0xFFFFFF, light), tint(0xB9D3E8, .55f * light), tint(0x6F8AA6, 0)},
                new float[] {0, .42f, 1}, Shader.TileMode.CLAMP));
            c.drawRect(-150, -150, 150, 150, paint);
            c.restore();
        }
        c.restore();

        // canto del cristal: claro junto al centro, apagado arriba y abajo
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3.6f);
        paint.setShader(new LinearGradient(near, -r, near - side * 190, r,
            new int[] {0xFFC9CED3, 0xFF5A6167, 0xFF2B3035, 0xFF565D63},
            new float[] {0, .3f, .65f, 1}, Shader.TileMode.MIRROR));
        c.drawPath(shape, paint);
        paint.setStrokeWidth(1.1f);
        paint.setShader(new RadialGradient(near, 0, 110, tint(0xFFFFFF, .5f + .5f * light), 0x00FFFFFF,
            Shader.TileMode.CLAMP));
        c.drawPath(shape, paint);
        paint.setShader(null);
    }

    /** La tarjeta tal como se ve en el segundo dado. */
    void frame(Canvas c, float now) {
        float t = now % LOOP;
        float angle = (float) Math.toRadians(at(TURN, t));
        float light = at(LIGHT, t);
        c.drawColor(0xFF000000);
        c.save();
        c.translate(W / 2, H / 2 + 8);
        c.rotate(TILT);
        pill(c, -1, angle, light);
        pill(c, 1, angle, light);
        c.restore();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth();
        if (w <= 0) return;
        c.scale(w / W, w / W);
        c.clipRect(0, 0, W, H);
        frame(c, (SystemClock.uptimeMillis() - born) / 1000f + START);
    }
}

package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Tarjeta gris cuyo color azul y verde azulado aparece, se desplaza y se apaga en bucle. */
public class AuroraCard extends View {
    // intensidad y avance del verde a lo largo de los 6 segundos del video
    private static final float[] GLOW = {0f, .25f, .7f, 1f, 1f, .7f, .4f, .1f, .5f, .75f, .9f, .9f, 0f};
    private static final float[] SHIFT = {.5f, .5f, .45f, .4f, .5f, .6f, .65f, .6f, .3f, .35f, .5f, .65f, .5f};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, 1);

    public AuroraCard(Context c) {
        super(c);
        clock.setDuration(6167);
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) { invalidate(); }
        });
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); clock.start(); }
    @Override protected void onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow(); }

    @Override protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        setMeasuredDimension(width, Math.round(width * 502f / 990f));
    }

    private float at(float[] keys, float t) {
        float x = t * (keys.length - 1);
        int i = Math.min(keys.length - 2, (int) x);
        return keys[i] + (keys[i + 1] - keys[i]) * (x - i);
    }

    private void line(Paint.Style style, int color, float width) {
        paint.setShader(null);
        paint.setStyle(style);
        paint.setColor(color);
        paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override protected void onDraw(Canvas c) {
        float t = (Float) clock.getAnimatedValue();
        // todo se dibuja sobre una rejilla de 340 x 84
        c.scale(getWidth() / 340f, getHeight() / 84f);
        RectF card = new RectF(0.5f, 0.5f, 339.5f, 83.5f);
        line(Paint.Style.FILL, 0xFF31353D, 0);
        c.drawRoundRect(card, 30, 30 * (84f / 340f) * (990f / 502f), paint);

        float glow = at(GLOW, t), mid = at(SHIFT, t);
        paint.setColor(Color.BLACK);
        paint.setShader(new LinearGradient(0, 0, 340, 0,
            new int[] {0xFF2A2F4A, 0xFF1D3D78, 0xFF1B4C68, 0xFF17605F},
            new float[] {0f, mid * .7f, mid, 1f}, Shader.TileMode.CLAMP));
        paint.setAlpha((int) (255 * glow));
        c.drawRoundRect(card, 30, 30 * (84f / 340f) * (990f / 502f), paint);
        paint.setAlpha(255);
        line(Paint.Style.STROKE, 0x1FFFFFFF, 1);
        c.drawRoundRect(card, 30, 30 * (84f / 340f) * (990f / 502f), paint);

    }
}

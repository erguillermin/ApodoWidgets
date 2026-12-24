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
        setMeasuredDimension(width, Math.round(width * 84f / 340f));
    }

    private float at(float[] keys, float t) {
        float x = t * (keys.length - 1);
        int i = Math.min(keys.length - 2, (int) x);
        return keys[i] + (keys[i + 1] - keys[i]) * (x - i);
    }

    private void text(Canvas c, String s, float x, float y, float size, int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTextSize(size);
        c.drawText(s, x, y, paint);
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
        c.scale(getWidth() / 340f, getWidth() / 340f);
        RectF card = new RectF(0.5f, 0.5f, 339.5f, 83.5f);
        line(Paint.Style.FILL, 0xFF31353D, 0);
        c.drawRoundRect(card, 22, 22, paint);

        float glow = at(GLOW, t), mid = at(SHIFT, t);
        paint.setColor(Color.BLACK);
        paint.setShader(new LinearGradient(0, 0, 340, 0,
            new int[] {0xFF2A2F4A, 0xFF1D3D78, 0xFF1B4C68, 0xFF17605F},
            new float[] {0f, mid * .7f, mid, 1f}, Shader.TileMode.CLAMP));
        paint.setAlpha((int) (255 * glow));
        c.drawRoundRect(card, 22, 22, paint);
        paint.setAlpha(255);
        line(Paint.Style.STROKE, 0x1FFFFFFF, 1);
        c.drawRoundRect(card, 22, 22, paint);

        text(c, "Listening", 14, 25, 11.5f, 0xFF7F848E);

        line(Paint.Style.STROKE, 0xFFE5E7EB, 1.3f);
        c.drawLine(17, 56, 26, 56, paint);
        c.drawLine(21.5f, 51.5f, 21.5f, 60.5f, paint);

        line(Paint.Style.FILL, 0x14FFFFFF, 0);
        c.drawRoundRect(new RectF(42, 43, 146, 69), 13, 13, paint);
        c.drawRoundRect(new RectF(154, 43, 217, 69), 13, 13, paint);
        line(Paint.Style.STROKE, 0x22FFFFFF, 1);
        c.drawRoundRect(new RectF(42, 43, 146, 69), 13, 13, paint);
        c.drawRoundRect(new RectF(154, 43, 217, 69), 13, 13, paint);

        line(Paint.Style.STROKE, 0xFFE5E7EB, 1.3f);
        c.drawCircle(57, 55, 4, paint);
        c.drawLine(60, 58, 63, 61, paint);
        c.drawCircle(169, 53.5f, 4.5f, paint);
        c.drawLine(167.5f, 60, 170.5f, 60, paint);
        c.drawLine(168, 62.5f, 170, 62.5f, paint);
        text(c, "DeepSearch", 70, 60, 11.5f, 0xFFF3F4F6);
        text(c, "Think", 179, 60, 11.5f, 0xFFF3F4F6);

        line(Paint.Style.FILL, Color.WHITE, 0);
        c.drawCircle(315, 56, 13, paint);
        line(Paint.Style.FILL, 0xFF111318, 0);
        c.drawRoundRect(new RectF(310.5f, 51.5f, 319.5f, 60.5f), 2, 2, paint);
    }
}

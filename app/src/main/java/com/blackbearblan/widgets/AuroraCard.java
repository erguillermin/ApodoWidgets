package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Cabecera del menu: dos tarjetas; una luz verde recorre la de atras. */
public class AuroraCard extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, 1);
    private final Bitmap back, front;

    public AuroraCard(Context c) {
        super(c);
        back = BitmapFactory.decodeResource(c.getResources(), R.drawable.menu_back);
        front = BitmapFactory.decodeResource(c.getResources(), R.drawable.menu_front);
        clock.setDuration(3000);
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
        setMeasuredDimension(width, Math.round(width * 250f / 340f));
    }

    private void reset(Paint.Style style, int color, float width) {
        paint.setShader(null);
        paint.setStyle(style);
        paint.setColor(color);
        paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    @Override protected void onDraw(Canvas c) {
        float t = (Float) clock.getAnimatedValue();
        // todo se dibuja sobre una rejilla de 340 x 250
        c.scale(getWidth() / 340f, getWidth() / 340f);
        reset(Paint.Style.FILL, 0xFF070A06, 0);
        c.drawRoundRect(new RectF(0, 0, 340, 250), 30, 30, paint);

        // resplandor verde suave
        paint.setShader(new RadialGradient(220, 90, 190, new int[] {0x66238A12, 0x33185E0E, 0x00000000},
            new float[] {0f, .6f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 340, 250, paint);

        // las dos tarjetas ocupan toda la cabecera; la foto mide 1730 x 1178 puntos
        float u = 310f / 1730f, left = 15, top = (250 - 1178 * u) / 2;
        RectF place = new RectF(left, top, left + 310, top + 1178 * u);
        reset(Paint.Style.FILL, 0xFFFFFFFF, 0);
        c.drawBitmap(back, null, place, paint);
        RectF card = new RectF(left + 385 * u, top + 3 * u, left + 1728 * u, top + 897 * u);
        float round = 178 * u;

        // la luz: trozos cortos, mas brillantes en el centro, que dan la vuelta
        Path edge = new Path();
        card.inset(-2.5f, -2.5f);
        edge.addRoundRect(card, round + 2.5f, round + 2.5f, Path.Direction.CW);
        PathMeasure measure = new PathMeasure(edge, true);
        float length = measure.getLength(), head = t * length, tail = length * .34f;
        int pieces = 72;
        for (int i = 0; i < pieces; i++) {
            float k = (float) Math.sin(Math.PI * (i + .5) / pieces);
            float from = (head + tail * i / pieces) % length, to = from + tail / pieces;
            Path part = new Path();
            measure.getSegment(from, Math.min(to, length), part, true);
            if (to > length) measure.getSegment(0, to - length, part, true);
            reset(Paint.Style.STROKE, ((int) (26 * k * k) << 24) | 0x49E03A, 11);
            c.drawPath(part, paint);
            reset(Paint.Style.STROKE, ((int) (80 * k * k) << 24) | 0x7CF26C, 4.5f);
            c.drawPath(part, paint);
            reset(Paint.Style.STROKE, ((int) (255 * k * k) << 24) | 0xE4FFE0, 1.6f);
            c.drawPath(part, paint);
        }

        // la tarjeta blanca va por delante, con el texto dentro
        reset(Paint.Style.FILL, 0xFFFFFFFF, 0);
        c.drawBitmap(front, null, place, paint);
        reset(Paint.Style.FILL, 0xFF17171C, 0);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(27);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        c.drawText("Men\u00fa Widgets", left + 674 * u, top + 752 * u, paint);
    }
}

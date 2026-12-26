package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Cabecera del menu: una luz verde recorre el borde de la tarjeta, con "Menu Widgets" debajo. */
public class AuroraCard extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, 1);
    private final Bitmap picture;

    public AuroraCard(Context c) {
        super(c);
        picture = BitmapFactory.decodeResource(c.getResources(), R.drawable.menu_cards);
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

        // resplandor alrededor de la tarjeta
        paint.setShader(new RadialGradient(170, 90, 170, new int[] {0x66238A12, 0x33185E0E, 0x00000000},
            new float[] {0f, .6f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 340, 250, paint);

        RectF card = new RectF(60, 30, 280, 172);
        reset(Paint.Style.FILL, 0xFF0B0E0A, 0);
        c.drawRoundRect(card, 14, 14, paint);
        reset(Paint.Style.FILL, 0xFFFFFFFF, 0);
        float h = 118, w = h * picture.getWidth() / picture.getHeight();
        c.drawBitmap(picture, null, new RectF(170 - w / 2, 101 - h / 2, 170 + w / 2, 101 + h / 2), paint);

        // la luz: trozos cortos, mas brillantes en el centro, que dan la vuelta
        Path edge = new Path();
        edge.addRoundRect(card, 14, 14, Path.Direction.CW);
        PathMeasure measure = new PathMeasure(edge, true);
        float length = measure.getLength(), head = t * length, tail = length * .34f;
        int pieces = 36;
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

        reset(Paint.Style.FILL, 0xFFC8F7CE, 0);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(22);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        c.drawText("Men\u00fa Widgets", 170, 220, paint);
    }
}

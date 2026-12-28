package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Cabecera del menu: dos tarjetas con los colores de la de inicio. Al tocarlas se tumban y vuelven. */
public class AuroraCard extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, 1);
    private final ValueAnimator tap = ValueAnimator.ofFloat(0, 1);
    private final Bitmap hero;
    private float pose;

    public AuroraCard(Context c) {
        super(c);
        hero = BitmapFactory.decodeResource(c.getResources(), R.drawable.hero_card);
        clock.setDuration(3000);
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) { invalidate(); }
        });
        tap.setDuration(1600);
        tap.setInterpolator(new LinearInterpolator());
        tap.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                pose = lying((Float) a.getAnimatedValue());
                invalidate();
            }
        });
        setOnClickListener(new OnClickListener() {
            public void onClick(View v) { if (!tap.isRunning()) tap.start(); }
        });
    }

    /** Se tumban, se quedan un momento y vuelven de pie. */
    static float lying(float t) {
        float x = t < .3f ? t / .3f : t < .65f ? 1 : 1 - (t - .65f) / .35f;
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); clock.start(); }
    @Override protected void onDetachedFromWindow() { clock.cancel(); tap.cancel(); super.onDetachedFromWindow(); }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) clock.resume(); else clock.pause();
    }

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

    /** Vista tumbada: girada y aplastada; lift separa una tarjeta de la otra. */
    private void place(Canvas c, float lift) {
        float shrink = 1 - .16f * pose;
        c.translate(170, 125 - lift * pose);
        c.scale(shrink, shrink * (1 - .45f * pose));
        c.rotate(-28 * pose);
        c.translate(-170, -125);
    }

    private static Path rounded(RectF r, float radius) {
        Path p = new Path();
        p.addRoundRect(r, radius, radius, Path.Direction.CW);
        return p;
    }

    /** Sombra suave y canto de la tarjeta, que solo asoma al tumbarse. */
    private void body(Canvas c, RectF card, float radius, float lift, int side) {
        c.save();
        place(c, lift - 14);
        reset(Paint.Style.FILL, 0x0C000000, 0);
        for (int i = 1; i <= 7; i++)
            c.drawRoundRect(new RectF(card.left - i, card.top - i + 3, card.right + i, card.bottom + i + 3), radius + i, radius + i, paint);
        c.restore();
        int thick = Math.round(11 * pose);
        for (int i = thick; i >= 1; i--) {
            c.save();
            place(c, lift - i);
            reset(Paint.Style.FILL, side, 0);
            c.drawRoundRect(card, radius, radius, paint);
            c.restore();
        }
    }

    /** La tarjeta con un trozo de la de inicio como color. */
    private void face(Canvas c, RectF card, float radius, Rect part) {
        c.save();
        c.clipPath(rounded(card, radius));
        reset(Paint.Style.FILL, 0xFFFFFFFF, 0);
        c.drawBitmap(hero, part, card, paint);
        c.restore();
    }

    @Override protected void onDraw(Canvas c) {
        float t = (Float) clock.getAnimatedValue();
        // todo se dibuja sobre una rejilla de 340 x 250
        c.scale(getWidth() / 340f, getWidth() / 340f);
        float u = 330f / 1730f, left = 5, top = (250 - 1178 * u) / 2;
        RectF back = new RectF(left + 383 * u, top, left + 1730 * u, top + 900 * u);
        RectF front = new RectF(left, top + 290 * u, left + 1349 * u, top + 1178 * u);
        float big = 178 * u, small = 25;
        // la imagen de inicio mide 990 x 608: cuerpo naranja y tarjeta de cristal
        float sx = hero.getWidth() / 990f, sy = hero.getHeight() / 608f;
        Rect orange = new Rect(0, Math.round(270 * sy), hero.getWidth(), hero.getHeight());
        Rect glass = new Rect(Math.round(468 * sx), Math.round(6 * sy), Math.round(880 * sx), Math.round(267 * sy));

        body(c, back, big, 0, 0xFF8A3F06);
        c.save();
        place(c, 0);
        face(c, back, big, orange);
        // la luz que recorre la tarjeta de atras
        RectF ring = new RectF(back.left - 2.5f, back.top - 2.5f, back.right + 2.5f, back.bottom + 2.5f);
        PathMeasure measure = new PathMeasure(rounded(ring, big + 2.5f), true);
        float length = measure.getLength(), head = t * length, tail = length * .34f;
        int pieces = 72;
        for (int i = 0; i < pieces; i++) {
            float k = (float) Math.sin(Math.PI * (i + .5) / pieces);
            float from = (head + tail * i / pieces) % length, to = from + tail / pieces;
            Path part = new Path();
            measure.getSegment(from, Math.min(to, length), part, true);
            if (to > length) measure.getSegment(0, to - length, part, true);
            reset(Paint.Style.STROKE, ((int) (26 * k * k) << 24) | 0xFF8A1F, 11);
            c.drawPath(part, paint);
            reset(Paint.Style.STROKE, ((int) (90 * k * k) << 24) | 0xFFB35A, 4.5f);
            c.drawPath(part, paint);
            reset(Paint.Style.STROKE, ((int) (255 * k * k) << 24) | 0xFFF1E0, 1.6f);
            c.drawPath(part, paint);
        }
        c.restore();

        // la de cristal va delante, con el texto dentro
        body(c, front, small, 30, 0xFF3A2414);
        c.save();
        place(c, 30);
        face(c, front, small, glass);
        reset(Paint.Style.STROKE, 0xFFD9CEC3, 1.4f);
        c.drawRoundRect(front, small, small, paint);
        reset(Paint.Style.FILL, 0xFFFFFFFF, 0);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(29);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        c.drawText(com.blackbearblan.widgets.T.t("Men\u00fa Widgets"), front.centerX(), top + 1040 * u, paint);
        c.restore();
    }
}

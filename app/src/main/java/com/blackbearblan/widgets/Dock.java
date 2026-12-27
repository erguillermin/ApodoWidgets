package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** La barra inferior: cinco iconos y una bola que salta de uno a otro. */
final class Dock extends View {
    interface Tap { void on(int slot); }

    /** El icono que se ve marcado; se recuerda aunque la pantalla se repinte. */
    private static int last = -1;
    /** Perfil, + o permisos elegidos con un toque; -1 si manda la pantalla (casa o ajustes). */
    static int held = -1;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float d;
    private final int bar, edge, rest, accent, on;
    private int from, to;
    private float ms = DockArt.MS;
    private ValueAnimator run;
    private final Tap tap;

    Dock(Context c, int selected, int bar, int edge, int rest, int accent, int on, Tap tap) {
        super(c);
        d = getResources().getDisplayMetrics().density;
        this.bar = bar;
        this.edge = edge;
        this.rest = rest;
        this.accent = accent;
        this.on = on;
        this.tap = tap;
        from = last < 0 ? selected : last;
        to = selected;
        if (from != to) ms = 0;
        last = selected;
    }

    int shown() { return to; }

    /** Lleva la bola a otro icono. */
    void move(int slot) {
        if (slot == to) return;
        from = to;
        to = slot;
        last = slot;
        ms = 0;
        play();
    }

    private void play() {
        if (run != null) run.cancel();
        run = ValueAnimator.ofFloat(0, DockArt.MS);
        run.setDuration(DockArt.MS);
        run.setInterpolator(new LinearInterpolator());
        run.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                ms = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        run.start();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (from != to && ms == 0) play();
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (run != null) run.cancel();
    }

    @Override protected void onDraw(Canvas c) {
        DockArt.draw(c, paint, getWidth(), getHeight(), d, from, to, ms, bar, edge, rest, accent, on);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        float step = getWidth() / (float) DockArt.SLOTS;
        boolean ball = Math.abs(e.getX() - DockArt.slot(to, getWidth())) < step / 2;
        if (e.getAction() == MotionEvent.ACTION_DOWN && e.getY() < (ball ? 0 : DockArt.TOP * d)) return false;
        if (e.getAction() == MotionEvent.ACTION_UP) {
            int slot = (int) (e.getX() * DockArt.SLOTS / getWidth());
            performClick();
            tap.on(Math.max(0, Math.min(DockArt.SLOTS - 1, slot)));
        }
        return true;
    }

    @Override public boolean performClick() { return super.performClick(); }
}

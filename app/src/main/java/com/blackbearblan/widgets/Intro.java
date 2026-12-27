package com.blackbearblan.widgets;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

/**
 * La pantalla de entrada, encima del menu. La primera vez se ve entera y hay que pulsar Entrar;
 * despues va mas rapida, pasa sola y se salta tocando.
 */
final class Intro extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Bitmap icon, name;
    private final boolean first;
    private long start, pressed, leaving;
    private boolean skipped;

    static void show(Activity a) {
        Intro intro = new Intro(a);
        ((ViewGroup) a.getWindow().getDecorView()).addView(intro, new ViewGroup.LayoutParams(-1, -1));
    }

    private Intro(Activity a) {
        super(a);
        icon = BitmapFactory.decodeResource(getResources(), R.drawable.intro_icono);
        name = BitmapFactory.decodeResource(getResources(), R.drawable.intro_nombre);
        first = !Estilo.prefs(a).getBoolean("intro_vista", false);
        Lang.prepare(a);
        setElevation(100 * getResources().getDisplayMetrics().density);
        setContentDescription("Newidget");
    }

    private float time(long now) {
        float t = (now - start) / 1000f;
        if (first) return skipped ? Math.max(t, IntroArt.WHOLE) : t;
        // las siguientes veces, al doble de rapido
        return t * 1.7f;
    }

    private void leave(long now) {
        if (leaving == 0) leaving = now;
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        long now = SystemClock.uptimeMillis();
        // el reloj arranca cuando se ve el primer fotograma
        if (start == 0) start = now;
        float t = time(now), press = 0;
        if (pressed != 0) {
            press = 1 - Math.min(1, (now - pressed) / 220f);
            if (now - pressed >= 200) leave(now);
        }
        if (!first && t >= IntroArt.SETTLED + .5f) leave(now);
        float gone = leaving == 0 ? 0 : (now - leaving) / (first ? 500f : 300f);
        if (gone >= 1) {
            setVisibility(GONE);
            post(new Runnable() {
                public void run() {
                    ViewGroup parent = (ViewGroup) getParent();
                    if (parent != null) parent.removeView(Intro.this);
                }
            });
            return;
        }
        setAlpha(1 - gone);
        IntroArt.draw(c, paint, getWidth(), getHeight(), t, icon, name, first, press);
        // con todo quieto y el boton puesto no hace falta seguir pintando
        if (!first || pressed != 0 || leaving != 0 || t < IntroArt.WHOLE) postInvalidateOnAnimation();
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_UP || leaving != 0) return true;
        long now = SystemClock.uptimeMillis();
        performClick();
        if (!first) leave(now);
        else if (time(now) < IntroArt.WHOLE) {
            skipped = true;
            invalidate();
        } else if (IntroArt.button(getWidth(), getHeight()).contains(e.getX(), e.getY())) {
            Estilo.prefs(getContext()).edit().putBoolean("intro_vista", true).apply();
            pressed = now;
            invalidate();
        }
        return true;
    }

    @Override public boolean performClick() { return super.performClick(); }
}

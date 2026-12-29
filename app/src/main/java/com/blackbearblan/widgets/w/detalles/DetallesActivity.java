package com.blackbearblan.widgets.w.detalles;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.ScrollView;

import com.blackbearblan.widgets.Lang;
import com.blackbearblan.widgets.LugarActivity;

/** Pantalla completa: el resumen del dia en capsulas grandes. */
public class DetallesActivity extends Activity {
    private Dibujo.Info info;
    private Page page;
    private ScrollView scroll;

    private final class Page extends View {
        private float downX, downY;

        Page() { super(DetallesActivity.this); }

        private float unit() {
            // en pantallas estrechas todo encoge a la vez
            return Math.min(getResources().getDisplayMetrics().density, getResources().getDisplayMetrics().widthPixels / 380f);
        }

        @Override protected void onMeasure(int w, int h) {
            int width = MeasureSpec.getSize(w);
            int tall = (int) Math.ceil(Dibujo.page(null, width, unit(), 0, info));
            setMeasuredDimension(width, Math.max(tall, MeasureSpec.getSize(h)));
        }

        @Override protected void onDraw(Canvas c) { Dibujo.page(c, getWidth(), unit(), 0, info); }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = e.getX();
                downY = e.getY();
            } else if (e.getAction() == MotionEvent.ACTION_UP && Math.hypot(e.getX() - downX, e.getY() - downY) < 12 * unit()) {
                float u = unit(), x = e.getX() - 20 * u, y = e.getY() - Dibujo.pills;
                if (e.getY() < 70 * u && e.getX() > getWidth() - 70 * u) finish();
                else if (y > -10 * u && y < 38 * u && x > -10 * u && x < 156 * u) paint(x > 76 * u);
                else if (Datos.where(DetallesActivity.this).isEmpty())
                    startActivity(new Intent(DetallesActivity.this, LugarActivity.class));
                performClick();
            }
            return true;
        }

        @Override public boolean performClick() { return super.performClick(); }
    }

    /** Cambia el color aqui y en el widget. */
    private void paint(boolean gris) {
        Dibujo.choose(this, gris);
        tint();
        page.invalidate();
        DetallesWidget.draw(getApplicationContext());
    }

    private void tint() {
        getWindow().setStatusBarColor(Dibujo.grey ? 0xFF353536 : 0xFF010807);
        scroll.invalidate();
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        Window w = getWindow();
        Dibujo.use(this);
        w.setNavigationBarColor(Color.BLACK);
        final boolean en = Lang.english(this);
        info = Datos.read(this, en);
        page = new Page();
        page.setContentDescription(info.headline + " " + info.note);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(page);
        // el fondo se queda quieto detras mientras se desliza
        scroll.setBackground(new Drawable() {
            @Override public void draw(Canvas c) { Dibujo.back(c, getBounds().width(), getBounds().height()); }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(ColorFilter f) {}
            @Override public int getOpacity() { return PixelFormat.OPAQUE; }
        });
        scroll.setFitsSystemWindows(true);
        setContentView(scroll);
        tint();
        page.setAlpha(0);
        page.setTranslationY(60 * getResources().getDisplayMetrics().density);
        page.animate().alpha(1).translationY(0).setDuration(420).setInterpolator(new DecelerateInterpolator());
    }

    @Override protected void onResume() {
        super.onResume();
        final boolean en = Lang.english(this);
        show(en);
        if (Datos.where(this).isEmpty() || !Datos.old(this)) return;
        new Thread(new Runnable() {
            public void run() {
                if (!Datos.load(getApplicationContext())) return;
                DetallesWidget.draw(getApplicationContext());
                runOnUiThread(new Runnable() {
                    public void run() { show(en); }
                });
            }
        }).start();
    }

    private void show(boolean en) {
        info = Datos.read(this, en);
        page.setContentDescription(info.headline + " " + info.note);
        page.requestLayout();
        page.invalidate();
    }
}

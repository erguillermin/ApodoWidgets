package com.blackbearblan.widgets.w.detalles;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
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
                if (e.getY() < 70 * unit() && e.getX() > getWidth() - 70 * unit()) finish();
                else if (Datos.where(DetallesActivity.this).isEmpty())
                    startActivity(new Intent(DetallesActivity.this, LugarActivity.class));
                performClick();
            }
            return true;
        }

        @Override public boolean performClick() { return super.performClick(); }
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        Window w = getWindow();
        w.setStatusBarColor(0xFF353536);
        w.setNavigationBarColor(Color.BLACK);
        final boolean en = Lang.english(this);
        info = Datos.read(this, en);
        page = new Page();
        page.setContentDescription(info.headline + " " + info.note);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(page);
        // el gris se queda quieto detras mientras se desliza
        scroll.setBackground(new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0xFF353536, 0xFF4A4A4C, 0xFF7C7C7E}));
        scroll.setFitsSystemWindows(true);
        setContentView(scroll);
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

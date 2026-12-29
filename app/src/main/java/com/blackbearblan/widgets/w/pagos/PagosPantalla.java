package com.blackbearblan.widgets.w.pagos;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import com.blackbearblan.widgets.Lang;

import java.util.List;

/** La pantalla completa de las tarjetas: se abre desde el widget y se pasa de una a otra deslizando. */
public class PagosPantalla extends Activity {
    private View page;
    private boolean en, closing;

    private final class Page extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float downX, slide;

        Page() { super(PagosPantalla.this); }

        private float unit() { return getResources().getDisplayMetrics().density; }

        @Override protected void onDraw(Canvas c) {
            float k = unit();
            List<Tarjetas.Card> all = Tarjetas.all(PagosPantalla.this);
            if (all.isEmpty()) return;
            int at = Tarjetas.prefs(PagosPantalla.this).getInt("actual", 0) % all.size();
            Pantalla.draw(c, getWidth(), getHeight(), all.get(at), all.size(), at, slide, Tarjetas.opacity(PagosPantalla.this), en);
            // la X a la izquierda y los ajustes a la derecha
            p.setColor(0xFFFFFFFF);
            p.setStrokeWidth(2 * k);
            float x = 36 * k, y = 56 * k;
            c.drawLine(x - 8 * k, y - 8 * k, x + 8 * k, y + 8 * k, p);
            c.drawLine(x - 8 * k, y + 8 * k, x + 8 * k, y - 8 * k, p);
            for (int i = -1; i <= 1; i++) c.drawCircle(getWidth() - 36 * k + i * 8 * k, y, 2.4f * k, p);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX(), y = e.getY(), k = unit();
            if (e.getAction() == MotionEvent.ACTION_DOWN) downX = x;
            else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                slide = (x - downX) * .5f;
                invalidate();
            } else if (e.getAction() == MotionEvent.ACTION_UP) {
                float moved = x - downX;
                slide = 0;
                int count = Tarjetas.all(PagosPantalla.this).size();
                if (Math.abs(moved) > 50 * k && count > 1) {
                    int at = Tarjetas.prefs(PagosPantalla.this).getInt("actual", 0);
                    Tarjetas.prefs(PagosPantalla.this).edit().putInt("actual", (at + (moved < 0 ? 1 : count - 1)) % count).apply();
                    PagosWidget.draw(getApplicationContext());
                } else if (Math.abs(moved) < 12 * k) {
                    if (Pantalla.close(k).contains(x, y)) leave();
                    else if (x > getWidth() - 72 * k && y < 90 * k) startActivity(new Intent(PagosPantalla.this, PagosActivity.class));
                }
                invalidate();
                performClick();
            }
            return true;
        }

        @Override public boolean performClick() { return super.performClick(); }
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        en = Lang.english(this);
        getWindow().setStatusBarColor(0xFF000000);
        getWindow().setNavigationBarColor(0xFF000000);
        page = new Page();
        setContentView(page);
        if (saved != null) return;
        // crece desde el sitio del widget
        Rect from = getIntent().getSourceBounds();
        float w = getResources().getDisplayMetrics().widthPixels, h = getResources().getDisplayMetrics().heightPixels;
        page.setPivotX(from != null ? from.exactCenterX() : w / 2);
        page.setPivotY(from != null ? from.exactCenterY() : h / 2);
        page.setScaleX(.4f);
        page.setScaleY(.3f);
        page.setAlpha(0);
        page.animate().scaleX(1).scaleY(1).alpha(1).setDuration(420).setInterpolator(new DecelerateInterpolator(1.8f));
    }

    @Override protected void onResume() {
        super.onResume();
        if (Tarjetas.all(this).isEmpty()) finish();
        else page.invalidate();
    }

    private void leave() {
        if (closing) return;
        closing = true;
        page.animate().scaleX(.4f).scaleY(.3f).alpha(0).setDuration(260).withEndAction(new Runnable() {
            public void run() {
                finish();
                overridePendingTransition(0, 0);
            }
        });
    }

    @Override public void onBackPressed() { leave(); }
}

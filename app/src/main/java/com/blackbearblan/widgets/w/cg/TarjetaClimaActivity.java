package com.blackbearblan.widgets.w.cg;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ScrollView;

import com.blackbearblan.widgets.Lang;
import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.LugarActivity;

import java.util.Calendar;

/** La tarjeta ampliada: crece desde el widget y muestra todos los datos y la apariencia. */
public class TarjetaClimaActivity extends Activity {
    private TarjetaClima.Info info;
    private Page page;
    private ScrollView scroll;
    private boolean en, closing;
    private int tab, selected = -1;

    private final class Page extends View {
        private final RectF[] tabs = {new RectF(), new RectF(), new RectF()};
        private final RectF close = new RectF(), chart = new RectF(), slider = new RectF(), white = new RectF(), black = new RectF(), digital = new RectF(), normal = new RectF();
        private int bars = 8;
        private float downX, downY;
        private boolean sliding;

        Page() { super(TarjetaClimaActivity.this); }

        private float unit() { return Math.min(getResources().getDisplayMetrics().density, getResources().getDisplayMetrics().widthPixels / 380f); }

        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(MeasureSpec.getSize(w), Math.max(Math.round(900 * unit()), MeasureSpec.getSize(h)));
        }

        private void pill(Canvas c, RectF r, String label, boolean on, float k) {
            TarjetaClima.round(c, r, r.height() / 2, on ? 0xFFFFFFFF : 0x1AFFFFFF);
            TarjetaClima.text(c, label, r.centerX(), r.centerY() + 5 * k, 14 * k, on ? 0xFF15171C : 0xFFFFFFFF, on, Paint.Align.CENTER);
        }

        @Override protected void onDraw(Canvas c) {
            TarjetaClima.dots = TarjetaClima.prefs(TarjetaClimaActivity.this).getBoolean("puntos", true);
            float k = unit(), w = getWidth(), side = 18 * k, gap = 10 * k, half = (w - 2 * side - gap) / 2;
            int ink = 0xFFFFFFFF;
            TarjetaClima.text(c, info.city, side + 2 * k, 42 * k, 24 * k, ink, true, Paint.Align.LEFT);
            close.set(w - side - 38 * k, 14 * k, w - side, 52 * k);
            TarjetaClima.round(c, close, 19 * k, 0x22FFFFFF);
            TarjetaClima.text(c, "\u2715", close.centerX(), close.centerY() + 6 * k, 16 * k, ink, false, Paint.Align.CENTER);

            String[] names = {en ? "Today" : "Hoy", en ? "3 days" : "3 d\u00edas", en ? "Week" : "Semana"};
            float x = side;
            for (int i = 0; i < 3; i++) {
                float wide = TarjetaClima.text(null, names[i], 0, 0, 14 * k, ink, true, Paint.Align.LEFT) + 32 * k;
                tabs[i].set(x, 68 * k, x + wide, 104 * k);
                pill(c, tabs[i], names[i], i == tab, k);
                x += wide + 8 * k;
            }

            // los numeros del periodo elegido
            int days = tab == 0 ? 1 : tab == 1 ? 3 : 7;
            int high = info.max[0], low = info.min[0], wet = info.wet[0], wind = info.gust[0];
            for (int i = 1; i < days; i++) {
                high = Math.max(high, info.max[i]);
                low = Math.min(low, info.min[i]);
                wet = Math.max(wet, info.wet[i]);
                wind = Math.max(wind, info.gust[i]);
            }
            String[] labels = {en ? "High" : "M\u00e1xima", en ? "Low" : "M\u00ednima", en ? "Rain" : "Lluvia",
                tab == 0 ? (en ? "Wind" : "Viento") : (en ? "Max wind" : "Viento m\u00e1x."), en ? "Humidity now" : "Humedad ahora", en ? "Pressure now" : "Presi\u00f3n ahora"};
            String[] values = {high + "\u00b0", low + "\u00b0", String.valueOf(wet), String.valueOf(tab == 0 ? info.wind : wind),
                String.valueOf(info.humidity), String.valueOf(info.pressure)};
            String[] units = {"", "", "%", "km/h", "%", "hPa"};
            for (int i = 0; i < 6; i++) {
                float left = side + (i % 2) * (half + gap), top = 118 * k + (i / 2) * (94 * k);
                TarjetaClima.tile(c, new RectF(left, top, left + half, top + 84 * k), labels[i], info.ready ? values[i] : "--", units[i], k, ink, 30 * k);
            }

            chart.set(side, 406 * k, w - side, 616 * k);
            bars = tab == 0 ? 8 : days;
            int[] data = new int[bars];
            String[] under = new String[bars];
            String[] week = en ? new String[] {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"} : new String[] {"Dom", "Lun", "Mar", "Mi\u00e9", "Jue", "Vie", "S\u00e1b"};
            for (int i = 0; i < bars; i++) {
                data[i] = tab == 0 ? info.hours[i * 3] : info.max[i];
                under[i] = tab == 0 ? TarjetaClima.hourLabel(i) : week[(info.today - 1 + i) % 7];
            }
            int sel = selected >= 0 && selected < bars ? selected : tab == 0 ? info.hour / 3 : 0;
            String when = tab == 0 ? TarjetaClima.hourLabel(sel) + ":00 \u00b7 " + info.rain[sel * 3] + " % " + (en ? "rain" : "lluvia")
                : under[sel] + " \u00b7 " + (en ? "low " : "m\u00edn ") + info.min[sel] + "\u00b0";
            if (info.ready) TarjetaClima.bars(c, chart, data, under, sel, when, k, ink);

            // como se ve el widget
            TarjetaClima.text(c, en ? "Widget background" : "Fondo del widget", side + 2 * k, 656 * k, 15 * k, ink, true, Paint.Align.LEFT);
            int opacity = TarjetaClima.prefs(TarjetaClimaActivity.this).getInt("opacidad", 92);
            TarjetaClima.text(c, opacity + " %", w - side - 2 * k, 656 * k, 14 * k, 0x99FFFFFF, false, Paint.Align.RIGHT);
            slider.set(side + 6 * k, 664 * k, w - side - 6 * k, 700 * k);
            float at = slider.left + slider.width() * opacity / 100f;
            TarjetaClima.round(c, new RectF(slider.left, slider.centerY() - k, slider.right, slider.centerY() + k), k, 0x33FFFFFF);
            TarjetaClima.round(c, new RectF(slider.left, slider.centerY() - k, at, slider.centerY() + k), k, 0x88FFFFFF);
            TarjetaClima.round(c, new RectF(at - 6 * k, slider.centerY() - 6 * k, at + 6 * k, slider.centerY() + 6 * k), 6 * k, 0xEEFFFFFF);
            TarjetaClima.text(c, en ? "Widget text" : "Texto del widget", side + 2 * k, 732 * k, 15 * k, ink, true, Paint.Align.LEFT);
            boolean dark = TarjetaClima.prefs(TarjetaClimaActivity.this).getBoolean("negro", false);
            white.set(side, 746 * k, side + half, 786 * k);
            black.set(side + half + gap, 746 * k, w - side, 786 * k);
            pill(c, white, en ? "White" : "Blanco", !dark, k);
            pill(c, black, en ? "Black" : "Negro", dark, k);
            TarjetaClima.text(c, en ? "Numbers" : "N\u00fameros", side + 2 * k, 818 * k, 15 * k, ink, true, Paint.Align.LEFT);
            digital.set(side, 832 * k, side + half, 872 * k);
            normal.set(side + half + gap, 832 * k, w - side, 872 * k);
            pill(c, digital, en ? "Digital" : "Digitales", TarjetaClima.dots, k);
            pill(c, normal, en ? "Regular" : "Normales", !TarjetaClima.dots, k);
        }

        private void opacity(float x) {
            int value = Math.max(0, Math.min(100, Math.round((x - slider.left) * 100 / slider.width())));
            TarjetaClima.prefs(TarjetaClimaActivity.this).edit().putInt("opacidad", value).apply();
            invalidate();
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX(), y = e.getY();
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = x;
                downY = y;
                sliding = slider.contains(x, y);
                if (sliding && !com.blackbearblan.widgets.Pro.has(TarjetaClimaActivity.this)) {
                    sliding = false;
                    com.blackbearblan.widgets.Pro.open(TarjetaClimaActivity.this);
                    return true;
                }
                if (sliding) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                    opacity(x);
                }
            } else if (e.getAction() == MotionEvent.ACTION_MOVE && sliding) opacity(x);
            else if (e.getAction() == MotionEvent.ACTION_UP) {
                if (sliding) {
                    ClimaPanelCardWidget.draw(getApplicationContext());
                } else if (Math.hypot(x - downX, y - downY) < 12 * unit()) {
                    tap(x, y);
                    performClick();
                }
            }
            return true;
        }

        private void tap(float x, float y) {
            if (close.contains(x, y)) {
                leave();
                return;
            }
            for (int i = 0; i < 3; i++)
                if (tabs[i].contains(x, y)) {
                    tab = i;
                    selected = -1;
                }
            if (chart.contains(x, y))
                selected = Math.max(0, Math.min(bars - 1, (int) ((x - chart.left - 12 * unit()) / ((chart.width() - 24 * unit()) / bars))));
            boolean look = white.contains(x, y) || black.contains(x, y) || digital.contains(x, y) || normal.contains(x, y);
            if (look && !com.blackbearblan.widgets.Pro.has(TarjetaClimaActivity.this)) {
                com.blackbearblan.widgets.Pro.open(TarjetaClimaActivity.this);
                return;
            }
            if (white.contains(x, y) || black.contains(x, y)) {
                TarjetaClima.prefs(TarjetaClimaActivity.this).edit().putBoolean("negro", black.contains(x, y)).apply();
                ClimaPanelCardWidget.draw(getApplicationContext());
            }
            if (digital.contains(x, y) || normal.contains(x, y)) {
                TarjetaClima.prefs(TarjetaClimaActivity.this).edit().putBoolean("puntos", digital.contains(x, y)).apply();
                ClimaPanelCardWidget.draw(getApplicationContext());
            }
            if (!Lugar.prefs(TarjetaClimaActivity.this).contains("lat"))
                startActivity(new Intent(TarjetaClimaActivity.this, LugarActivity.class));
            invalidate();
        }

        @Override public boolean performClick() { return super.performClick(); }
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        en = Lang.english(this);
        getWindow().setStatusBarColor(0);
        getWindow().setNavigationBarColor(0xFF1F2125);
        info = TarjetaClima.read(this, Lugar.city());
        page = new Page();
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(page);
        float k = getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable sheet = new android.graphics.drawable.GradientDrawable();
        sheet.setColor(0xF51F2125);
        sheet.setCornerRadius(30 * k);
        sheet.setStroke(Math.round(k), 0x33FFFFFF);
        scroll.setBackground(sheet);
        scroll.setClipToOutline(true);
        android.widget.FrameLayout root = new android.widget.FrameLayout(this);
        root.setFitsSystemWindows(true);
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(-1, -1);
        lp.setMargins(Math.round(6 * k), Math.round(10 * k), Math.round(6 * k), Math.round(6 * k));
        root.addView(scroll, lp);
        setContentView(root);
        if (saved == null) grow();
    }

    /** La transicion: la ventana sale del sitio donde se ha tocado y crece hasta llenar la pantalla. */
    private void grow() {
        final Rect from = getIntent().getSourceBounds();
        final float h = getResources().getDisplayMetrics().heightPixels, w = getResources().getDisplayMetrics().widthPixels;
        scroll.setPivotX(from != null ? from.exactCenterX() : w / 2);
        scroll.setPivotY(from != null ? from.exactCenterY() : h / 2);
        scroll.setScaleX(.3f);
        scroll.setScaleY(.2f);
        scroll.setAlpha(0);
        scroll.animate().scaleX(1).scaleY(1).alpha(1).setDuration(420).setInterpolator(new DecelerateInterpolator(1.8f));
    }

    private void leave() {
        if (closing) return;
        closing = true;
        scroll.animate().scaleX(.3f).scaleY(.2f).alpha(0).setDuration(260).withEndAction(new Runnable() {
            public void run() {
                finish();
                overridePendingTransition(0, 0);
            }
        });
    }

    @Override public void onBackPressed() { leave(); }

    @Override protected void onResume() {
        super.onResume();
        info = TarjetaClima.read(this, Lugar.city());
        page.invalidate();
        if (!Lugar.prefs(this).contains("lat") || !TarjetaClima.old(this)) return;
        new Thread(new Runnable() {
            public void run() {
                if (!TarjetaClima.load(getApplicationContext())) return;
                ClimaPanelCardWidget.draw(getApplicationContext());
                runOnUiThread(new Runnable() {
                    public void run() {
                        info = TarjetaClima.read(TarjetaClimaActivity.this, Lugar.city());
                        page.invalidate();
                    }
                });
            }
        }).start();
    }
}

package com.blackbearblan.widgets.w.musica;

import android.app.Activity;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** Ajustes del reproductor tarjeta: fondo, color de letra y sombra. */
public class TarjetaActivity extends Activity {
    private int d;
    private FrameLayout stage;
    private TextView black, white;

    private GradientDrawable pill(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(28 * d);
        return g;
    }

    private TextView label(String s, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void preview() {
        boolean light = TarjetaWidget.prefs(this).getBoolean("white", false);
        stage.removeAllViews();
        stage.setBackground(pill(light ? 0xFF000000 : 0xFFE9E9EC));
        stage.addView(TarjetaWidget.views(this, 300, Now.read(this)).apply(this, stage),
            new FrameLayout.LayoutParams(-1, (int) (160 * d)));
        black.setBackground(pill(light ? 0xFF2A2342 : 0xFFF59E0B));
        black.setTextColor(light ? 0xFFF8FAFC : 0xFF0B0914);
        white.setBackground(pill(light ? 0xFFF59E0B : 0xFF2A2342));
        white.setTextColor(light ? 0xFF0B0914 : 0xFFF8FAFC);
    }

    private void slider(LinearLayout box, final String text, final String key, int fallback) {
        int value = TarjetaWidget.prefs(this).getInt(key, fallback);
        final TextView t = label(text + ": " + value + "%", 0xFFF8FAFC);
        t.setPadding(0, 20 * d, 0, 6 * d);
        box.addView(t);
        SeekBar bar = new SeekBar(this);
        bar.setMax(100);
        bar.setProgress(value);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                TarjetaWidget.prefs(TarjetaActivity.this).edit().putInt(key, v).apply();
                t.setText(text + ": " + v + "%");
                preview();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { TarjetaWidget.draw(TarjetaActivity.this); }
        });
        box.addView(bar, new LinearLayout.LayoutParams(-1, 40 * d));
    }

    private void choose(boolean light) {
        TarjetaWidget.prefs(this).edit().putBoolean("white", light).apply();
        preview();
        TarjetaWidget.draw(this);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16 * d, 48 * d, 16 * d, 32 * d);
        stage = new FrameLayout(this) {
            @Override public boolean onInterceptTouchEvent(android.view.MotionEvent e) { return true; }
        };
        stage.setPadding(8 * d, 8 * d, 8 * d, 8 * d);
        box.addView(stage, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout row = new LinearLayout(this);
        black = label("Letras negras", 0);
        white = label("Letras blancas", 0);
        black.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { choose(false); } });
        white.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { choose(true); } });
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, 52 * d, 1);
        half.setMargins(4 * d, 20 * d, 4 * d, 0);
        row.addView(black, half);
        row.addView(white, half);
        box.addView(row);
        slider(box, "Opacidad del fondo", "opacity", 100);
        slider(box, "Sombra", "shadow", 50);
        TextView save = label("Guardar", 0xFF0B0914);
        save.setBackground(pill(0xFFF59E0B));
        save.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { finish(); } });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 56 * d);
        lp.topMargin = 24 * d;
        box.addView(save, lp);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0914);
        scroll.addView(box);
        setContentView(scroll);
        preview();
    }

    @Override protected void onPause() {
        super.onPause();
        TarjetaWidget.draw(this);
    }
}

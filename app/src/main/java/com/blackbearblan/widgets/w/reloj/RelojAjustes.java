package com.blackbearblan.widgets.w.reloj;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Elegir esfera deslizando y color en la tarjeta de abajo. */
public class RelojAjustes extends Activity {
    private int id, d, face, tone;
    private float downX;
    private ImageView sample;
    private TextView name, dots;
    private final TextView[] chips = new TextView[RelojArte.COLORS.length];

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        face = RelojWidget.face(this, id);
        tone = RelojWidget.tone(this, id);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(18 * d, 30 * d, 18 * d, 24 * d);

        // el reloj, en su propio recuadro
        LinearLayout stage = card(0xFF0B0C10);
        name = label("", 20, Color.WHITE);
        stage.addView(name);
        sample = new ImageView(this);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, 290 * d);
        sp.topMargin = 8 * d;
        stage.addView(sample, sp);
        dots = label("", 16, 0xFF9AA3AF);
        stage.addView(dots);
        stage.addView(label("Desliza para cambiar de esfera", 13, 0xFF6B7280));
        stage.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = e.getX();
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                } else if (e.getAction() == MotionEvent.ACTION_UP) {
                    float dx = e.getX() - downX;
                    if (Math.abs(dx) > 40 * d) move(dx > 0 ? -1 : 1);
                }
                return true;
            }
        });
        page.addView(stage);

        // empuja la tarjeta de colores hacia abajo
        page.addView(new View(this), new LinearLayout.LayoutParams(-1, 24 * d, 1));

        LinearLayout colors = card(0xFF111218);
        colors.addView(label("Color", 18, Color.WHITE));
        LinearLayout row = null;
        for (int i = 0; i < RelojArte.COLORS.length; i++) {
            if (i % 4 == 0) {
                row = new LinearLayout(this);
                colors.addView(row);
            }
            final int pick = i;
            TextView t = label(RelojArte.NAMES[i], 13, Color.WHITE);
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { tone = pick; save(); show(0); }
            });
            chips[i] = t;
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 76 * d, 1);
            p.setMargins(4 * d, 10 * d, 4 * d, 0);
            row.addView(t, p);
        }
        TextView done = label("Listo", 17, Color.WHITE);
        done.setGravity(Gravity.CENTER);
        done.setBackground(round(0x662A2342, 0));
        done.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 54 * d);
        p.topMargin = 16 * d;
        colors.addView(done, p);
        page.addView(colors);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF000000);
        scroll.setFillViewport(true);
        scroll.addView(page);
        setContentView(scroll);
        show(1);
        if (id != 0) setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
    }

    private void move(int step) {
        int n = Esferas.NAMES.length;
        face = (face + step + n) % n;
        save();
        show(step);
    }

    /** from: lado por el que entra la esfera; 0 = sin efecto. */
    private void show(int from) {
        sample.setImageBitmap(new RelojArte(this, face, tone, 700).frame(305, 60, 0, null, null, 0, false, 10 * 60 + 10));
        name.setText(Esferas.NAMES[face]);
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < Esferas.NAMES.length; i++) s.append(i == face ? "\u25cf " : "\u25cb ");
        dots.setText(s.toString().trim());
        for (int i = 0; i < chips.length; i++)
            chips[i].setBackground(round((RelojArte.COLORS[i] & 0xFFFFFF) | (i == tone ? 0x99000000 : 0x33000000),
                (RelojArte.COLORS[i] & 0xFFFFFF) | (i == tone ? 0xFF000000 : 0x88000000)));
        if (from == 0) return;
        sample.animate().cancel();
        sample.setAlpha(0f);
        sample.setScaleX(.82f);
        sample.setScaleY(.82f);
        sample.setTranslationX(from * 120 * d);
        sample.animate().alpha(1).scaleX(1).scaleY(1).translationX(0).setDuration(450).start();
    }

    private void save() {
        SharedPreferences.Editor e = RelojWidget.prefs(this).edit();
        if (id != 0) e.putInt("c" + id, tone).putInt("f" + id, face);
        // desde el menu de la app: vale para todos los relojes
        else e.clear().putInt("c", tone).putInt("f", face);
        e.apply();
        RelojWidget.refresh(this);
    }

    private TextView label(String text, int size, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        return t;
    }

    private LinearLayout card(int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(14 * d, 16 * d, 14 * d, 16 * d);
        box.setBackground(round(color, 0x33FFFFFF));
        return box;
    }

    private GradientDrawable round(int color, int edge) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(24 * d);
        if (edge != 0) g.setStroke(Math.max(1, d), edge);
        return g;
    }
}

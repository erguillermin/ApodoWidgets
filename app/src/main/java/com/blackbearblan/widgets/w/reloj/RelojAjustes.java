package com.blackbearblan.widgets.w.reloj;

import com.blackbearblan.widgets.Estilo;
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
    private TextView dots;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (!com.blackbearblan.widgets.Pro.has(this)) {
            // al anadir el reloj hay que decir que si, o el telefono no lo coloca
            if (id != 0) setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
            if (id == 0 || !android.appwidget.AppWidgetManager.ACTION_APPWIDGET_CONFIGURE.equals(getIntent().getAction()))
                com.blackbearblan.widgets.Pro.open(this);
            finish();
            return;
        }
        face = RelojWidget.face(this, id);
        tone = RelojWidget.tone(this, id);

        Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Reloj ne\u00f3n", "Desliza para cambiar de esfera");
        LinearLayout stage = e.card(page);
        stage.setGravity(Gravity.CENTER_HORIZONTAL);
        stage.setPadding(e.px(16), e.px(26), e.px(16), e.px(22));
        // la esfera se dibuja sobre negro, tambien con el fondo claro
        android.widget.FrameLayout night = new android.widget.FrameLayout(this);
        night.setBackground(e.shape(e.light ? 0xFF0B0C10 : 0, 18, 0));
        sample = new ImageView(this);
        night.addView(sample, -1, e.px(250));
        stage.addView(night, -1, -2);
        dots = e.add(stage, e.text("", 12, e.soft, false), 14, 0);
        dots.setGravity(Gravity.CENTER);
        stage.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent m) {
                if (m.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = m.getX();
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                } else if (m.getAction() == MotionEvent.ACTION_UP) {
                    float dx = m.getX() - downX;
                    if (Math.abs(dx) > 40 * d) move(dx > 0 ? -1 : 1);
                }
                return true;
            }
        });

        LinearLayout sheet = e.sheet(page);
        e.add(sheet, e.text("Color", 14.5f, e.ink, true), 0, 14);
        e.dots(sheet, RelojArte.COLORS, tone, RelojArte.COLORS.length, new Estilo.Pick() {
            public void on(int i) { tone = i; save(); show(0); }
        });
        TextView done = e.button(sheet, "Listo", new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        ((LinearLayout.LayoutParams) done.getLayoutParams()).topMargin = e.px(30);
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
        sample.setContentDescription(Esferas.NAMES[face]);
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < Esferas.NAMES.length; i++) s.append(i == face ? "\u25cf " : "\u25cb ");
        dots.setText(s.toString().trim());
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
}

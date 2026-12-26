package com.blackbearblan.widgets.w.dias;

import android.Manifest;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** Ajustes del calendario deslizante: transparencia del fondo, color de letra y permiso. */
public class DiasAjustes extends Activity {
    private int d;
    private ImageView stage;
    private TextView black, white, allow;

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
        boolean light = Dial.prefs(this).getBoolean("white", false);
        stage.setImageBitmap(DiasWidget.picture(this, 320, 360));
        black.setBackground(pill(light ? 0xFF2A2342 : 0xFFF59E0B));
        black.setTextColor(light ? 0xFFF8FAFC : 0xFF0B0914);
        white.setBackground(pill(light ? 0xFFF59E0B : 0xFF2A2342));
        white.setTextColor(light ? 0xFF0B0914 : 0xFFF8FAFC);
        allow.setText(Dial.allowed(this) ? "Calendario permitido \u2713" : "Permitir ver mi calendario");
    }

    private void choose(boolean light) {
        Dial.prefs(this).edit().putBoolean("white", light).apply();
        preview();
        DiasWidget.draw(this);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        int widget = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (widget != 0) setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widget));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16 * d, 48 * d, 16 * d, 32 * d);
        stage = new ImageView(this);
        stage.setAdjustViewBounds(true);
        stage.setPadding(12 * d, 12 * d, 12 * d, 12 * d);
        GradientDrawable wall = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[] {0xFF6B7FA8, 0xFF3D3560, 0xFF14111F});
        wall.setCornerRadius(24 * d);
        stage.setBackground(wall);
        box.addView(stage, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout row = new LinearLayout(this);
        black = label("Letras oscuras", 0);
        white = label("Letras blancas", 0);
        black.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { choose(false); } });
        white.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { choose(true); } });
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, 52 * d, 1);
        half.setMargins(4 * d, 20 * d, 4 * d, 0);
        row.addView(black, half);
        row.addView(white, half);
        box.addView(row);
        int value = Dial.prefs(this).getInt("opacity", 80);
        final TextView t = label("Opacidad del fondo: " + value + "%", 0xFFF8FAFC);
        t.setPadding(0, 20 * d, 0, 6 * d);
        box.addView(t);
        SeekBar bar = new SeekBar(this);
        bar.setMax(100);
        bar.setProgress(value);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                Dial.prefs(DiasAjustes.this).edit().putInt("opacity", v).apply();
                t.setText("Opacidad del fondo: " + v + "%");
                preview();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { DiasWidget.draw(DiasAjustes.this); }
        });
        box.addView(bar, new LinearLayout.LayoutParams(-1, 40 * d));
        allow = label("", 0xFFF8FAFC);
        allow.setBackground(pill(0xFF2A2342));
        allow.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!Dial.allowed(DiasAjustes.this)) requestPermissions(new String[] {Manifest.permission.READ_CALENDAR}, 1);
            }
        });
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(-1, 56 * d);
        wide.topMargin = 20 * d;
        box.addView(allow, wide);
        TextView save = label("Guardar", 0xFF0B0914);
        save.setBackground(pill(0xFFF59E0B));
        save.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { finish(); } });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 56 * d);
        lp.topMargin = 12 * d;
        box.addView(save, lp);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0914);
        scroll.addView(box);
        setContentView(scroll);
        preview();
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        preview();
        DiasWidget.draw(this);
        // si Android ya no muestra la pregunta, se abre la ficha de la aplicacion
        if (!Dial.allowed(this) && !shouldShowRequestPermissionRationale(Manifest.permission.READ_CALENDAR))
            startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:" + getPackageName())));
    }

    @Override protected void onPause() {
        super.onPause();
        DiasWidget.draw(this);
    }
}

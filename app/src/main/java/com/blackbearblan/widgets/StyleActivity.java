package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class StyleActivity extends Activity {
    private static final int[] COLORS = {0xFF111318, 0xFFFFFFFF, 0xFF8AA586, 0xFFF59E0B, 0xFFC26B4F, 0xFF7C5CD6, 0xFF2F6FB0, 0xFF24452C};
    private int color, alpha, cards, d;
    private GradientDrawable preview, inner;

    private GradientDrawable shape(int fill, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius * d);
        return g;
    }

    private TextView button(String text, int fill, int ink) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTextColor(ink);
        t.setGravity(android.view.Gravity.CENTER);
        t.setBackground(shape(fill, 30));
        return t;
    }

    private void add(LinearLayout box, View v, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, height);
        p.topMargin = 16 * d;
        box.addView(v, p);
    }

    private void paint() {
        preview.setColor((color & 0xFFFFFF) | ((alpha * 255 / 100) << 24));
    }

    private void refresh(String key) {
        ComponentName name = new ComponentName(this, key);
        int[] ids = AppWidgetManager.getInstance(this).getAppWidgetIds(name);
        if (ids.length > 0)
            sendBroadcast(new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(name)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        final String key = getIntent().getStringExtra("widget");
        if (key == null) { finish(); return; }
        final SharedPreferences p = getSharedPreferences("style", 0);
        color = p.getInt("c_" + key, COLORS[0]);
        alpha = p.getInt("a_" + key, 55);
        boolean hasCards = false;
        for (android.appwidget.AppWidgetProviderInfo info : AppWidgetManager.getInstance(this).getInstalledProviders())
            if (info.provider.getPackageName().equals(getPackageName()) && info.provider.getClassName().equals(key))
                hasCards = Style.hasCards(info.initialLayout);
        cards = p.getInt("k_" + key, hasCards ? 50 : 0);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(20 * d, 56 * d, 20 * d, 24 * d);
        box.setBackgroundColor(0xFF0B0914);

        FrameLayout wall = new FrameLayout(this);
        wall.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] {0xFF9EB296, 0xFF2A1F45}));
        wall.setPadding(20 * d, 20 * d, 20 * d, 20 * d);
        TextView sample = button(getIntent().getStringExtra("name"), 0, Color.WHITE);
        preview = shape(0, 26);
        preview.setStroke(d, 0x40FFFFFF);
        inner = shape((cards * 255 / 100) << 24 | 0x111318, 20);
        android.graphics.drawable.LayerDrawable both = new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[] {preview, inner});
        both.setLayerInset(1, 10 * d, 10 * d, 10 * d, 10 * d);
        sample.setBackground(both);
        wall.addView(sample, -1, 110 * d);
        add(box, wall, -2);
        paint();

        LinearLayout row = new LinearLayout(this);
        for (final int option : COLORS) {
            View dot = new View(this);
            GradientDrawable circle = shape(option, 40);
            circle.setStroke(d, 0x80FFFFFF);
            dot.setBackground(circle);
            dot.setContentDescription("Color de fondo");
            dot.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { color = option; paint(); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 36 * d, 1);
            lp.setMargins(3 * d, 0, 3 * d, 0);
            row.addView(dot, lp);
        }
        add(box, row, -2);

        final TextView label = button("Opacidad: " + alpha + "%", 0xFF1B152B, Color.WHITE);
        add(box, label, 48 * d);
        SeekBar bar = new SeekBar(this);
        bar.setMax(100);
        bar.setProgress(alpha);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                alpha = value;
                label.setText("Opacidad: " + value + "%");
                paint();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        add(box, bar, 40 * d);

        final TextView cardLabel = button("Tarjeta oscura: " + cards + "%", 0xFF1B152B, Color.WHITE);
        add(box, cardLabel, 48 * d);
        SeekBar cardBar = new SeekBar(this);
        cardBar.setMax(10);
        cardBar.setProgress(cards / 10);
        cardBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                cards = value * 10;
                cardLabel.setText("Tarjeta oscura: " + cards + "%");
                inner.setColor((cards * 255 / 100) << 24 | 0x111318);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        add(box, cardBar, 40 * d);

        TextView save = button("Guardar", 0xFFF59E0B, 0xFF0B0914);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                p.edit().putInt("c_" + key, color).putInt("a_" + key, alpha).putInt("k_" + key, cards).apply();
                refresh(key);
                finish();
            }
        });
        add(box, save, 54 * d);
        TextView reset = button("Volver al diseño original", 0xFF1B152B, Color.WHITE);
        reset.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                p.edit().remove("c_" + key).remove("a_" + key).remove("k_" + key).apply();
                refresh(key);
                finish();
            }
        });
        add(box, reset, 54 * d);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0914);
        scroll.addView(box);
        setContentView(scroll);
    }
}

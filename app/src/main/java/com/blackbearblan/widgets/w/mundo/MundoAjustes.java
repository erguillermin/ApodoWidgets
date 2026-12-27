package com.blackbearblan.widgets.w.mundo;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.blackbearblan.widgets.LugarActivity;
import java.net.URLEncoder;
import org.json.JSONObject;

/** Ajustes de Mundo Clima: ciudades, colores, transparencia y unidad. */
public class MundoAjustes extends Activity {
    private static final String[] PARTS = {"back", "text", "icon"};
    private static final String[] NAMES = {"Fondo", "Texto", "Icono"};
    private static final int[] COLORS = {0xFFFFFF, 0x101014, 0x6E565C, 0x1E3A5F, 0x1F4D3A, 0x5B3A8E, 0xB4453C, 0xE8893B,
        0xF2D36B, 0x7FD4F5, 0xF4A9C0, 0x9AA0AA};

    private final Handler main = new Handler(Looper.getMainLooper());
    private final TextView[] tabs = new TextView[3];
    private int d, part;
    private ImageView stage;
    private TextView celsius, fahrenheit;

    private GradientDrawable pill(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * d);
        return g;
    }

    private TextView label(String s, int color, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void mark(TextView t, boolean on) {
        t.setBackground(pill(on ? 0xFFF59E0B : 0xFF2A2342, 28));
        t.setTextColor(on ? 0xFF0B0914 : 0xFFF8FAFC);
    }

    private void preview() {
        stage.setImageBitmap(MundoWidget.picture(this, 640));
        for (int i = 0; i < 3; i++) mark(tabs[i], i == part);
        boolean f = MundoWidget.prefs(this).getBoolean("f", false);
        mark(celsius, !f);
        mark(fahrenheit, f);
    }

    private void put(String key, int value) {
        MundoWidget.prefs(this).edit().putInt(key, value).apply();
        preview();
    }

    private void refresh() {
        final android.content.Context app = getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                MundoWidget.load(app);
                main.post(new Runnable() { public void run() { preview(); } });
            }
        }).start();
    }

    private void add(LinearLayout box, View v, int height, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, height);
        p.topMargin = top * d;
        box.addView(v, p);
    }

    private void city(LinearLayout box, final int i) {
        LinearLayout row = new LinearLayout(this);
        final EditText input = new EditText(this);
        input.setHint("Ciudad " + i);
        input.setText(MundoWidget.name(this, i));
        input.setSingleLine(true);
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF9A9FAE);
        input.setBackground(pill(0xFF1B152B, 28));
        input.setPadding(20 * d, 0, 20 * d, 0);
        row.addView(input, new LinearLayout.LayoutParams(0, -1, 1));
        TextView save = label("Poner", 0xFF0B0914, 15);
        save.setBackground(pill(0xFFF59E0B, 28));
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { search(i, input); }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(96 * d, -1);
        p.leftMargin = 8 * d;
        row.addView(save, p);
        add(box, row, 54 * d, 10);
    }

    private void search(final int i, final EditText input) {
        final String name = input.getText().toString().trim();
        if (name.isEmpty()) return;
        final android.content.Context app = getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                try {
                    String found = MundoWidget.get("https://geocoding-api.open-meteo.com/v1/search?count=1&language=es&name="
                        + URLEncoder.encode(name, "UTF-8"));
                    final JSONObject r = new JSONObject(found).getJSONArray("results").getJSONObject(0);
                    MundoWidget.prefs(app).edit().putString("name" + i, r.getString("name"))
                        .putFloat("lat" + i, (float) r.getDouble("latitude"))
                        .putFloat("lon" + i, (float) r.getDouble("longitude")).apply();
                    main.post(new Runnable() {
                        public void run() {
                            input.setText(r.optString("name"));
                            Toast.makeText(app, r.optString("name") + ", " + r.optString("country"), Toast.LENGTH_LONG).show();
                            preview();
                        }
                    });
                    MundoWidget.load(app);
                    main.post(new Runnable() { public void run() { preview(); } });
                } catch (Exception e) {
                    main.post(new Runnable() {
                        public void run() { Toast.makeText(app, "No encuentro esa ciudad o no hay internet", Toast.LENGTH_LONG).show(); }
                    });
                }
            }
        }).start();
    }

    private SeekBar bar(LinearLayout box, int max, int value) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(max);
        bar.setProgress(value);
        add(box, bar, 40 * d, 4);
        return bar;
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
        stage.setPadding(40 * d, 20 * d, 40 * d, 20 * d);
        GradientDrawable wall = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {0xFFCBC8D3, 0xFFEFB4AC, 0xFF4A2F35});
        wall.setCornerRadius(24 * d);
        stage.setBackground(wall);
        add(box, stage, -2, 0);

        add(box, label("Tus ciudades", 0xFFF8FAFC, 18), -2, 18);
        city(box, 1);
        city(box, 2);
        TextView zone = label("Cambiar mi zona (c\u00e1psula grande)", 0xFFF8FAFC, 15);
        zone.setBackground(pill(0xFF2A2342, 28));
        zone.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MundoAjustes.this, LugarActivity.class)); }
        });
        add(box, zone, 52 * d, 10);

        add(box, label("Colores: elige qu\u00e9 cambiar", 0xFFF8FAFC, 18), -2, 20);
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < 3; i++) {
            final int k = i;
            tabs[i] = label(NAMES[i], 0, 15);
            tabs[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { part = k; preview(); }
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 48 * d, 1);
            p.setMargins(3 * d, 0, 3 * d, 0);
            row.addView(tabs[i], p);
        }
        add(box, row, -2, 10);
        for (int line = 0; line < 2; line++) {
            LinearLayout swatches = new LinearLayout(this);
            for (int i = line * 6; i < line * 6 + 6; i++) {
                final int color = COLORS[i];
                View dot = new View(this);
                GradientDrawable g = pill(0xFF000000 | color, 24);
                g.setStroke(d, 0x66FFFFFF);
                dot.setBackground(g);
                dot.setContentDescription("Color " + (i + 1));
                dot.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { put(PARTS[part], color); MundoWidget.redraw(MundoAjustes.this); }
                });
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 44 * d, 1);
                p.setMargins(5 * d, 0, 5 * d, 0);
                swatches.addView(dot, p);
            }
            add(box, swatches, -2, 10);
        }
        add(box, label("O mueve la barra para cualquier otro color", 0xFF9A9FAE, 13), -2, 10);
        SeekBar hue = bar(box, 359, 0);
        hue.setBackground(null);
        hue.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                if (user) put(PARTS[part], Color.HSVToColor(new float[] {v, part == 0 ? .6f : .5f, part == 0 ? .55f : 1f}) & 0xFFFFFF);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { MundoWidget.redraw(MundoAjustes.this); }
        });

        int value = MundoWidget.look(this).opacity;
        final TextView t = label("Opacidad del fondo: " + value + "%", 0xFFF8FAFC, 16);
        add(box, t, -2, 18);
        bar(box, 100, value).setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                t.setText("Opacidad del fondo: " + v + "%");
                put("opacity", v);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { MundoWidget.redraw(MundoAjustes.this); }
        });

        LinearLayout units = new LinearLayout(this);
        celsius = label("\u00b0C", 0, 16);
        fahrenheit = label("\u00b0F", 0, 16);
        for (final TextView u : new TextView[] {celsius, fahrenheit}) {
            u.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    MundoWidget.prefs(MundoAjustes.this).edit().putBoolean("f", u == fahrenheit).apply();
                    preview();
                    MundoWidget.redraw(MundoAjustes.this);
                }
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 48 * d, 1);
            p.setMargins(3 * d, 0, 3 * d, 0);
            units.addView(u, p);
        }
        add(box, units, -2, 16);

        TextView save = label("Guardar", 0xFF0B0914, 16);
        save.setBackground(pill(0xFFF59E0B, 28));
        save.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { finish(); } });
        add(box, save, 56 * d, 16);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0914);
        scroll.addView(box);
        setContentView(scroll);
        preview();
    }

    @Override protected void onResume() {
        super.onResume();
        preview();
        refresh();
    }

    @Override protected void onPause() {
        super.onPause();
        MundoWidget.redraw(this);
    }
}

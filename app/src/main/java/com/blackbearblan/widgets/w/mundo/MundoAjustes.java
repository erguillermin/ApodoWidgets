package com.blackbearblan.widgets.w.mundo;

import com.blackbearblan.widgets.Estilo;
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
    private static final int[] COLORS = {0x11151C, 0x3A5FF0, 0xD83A5E, 0xF2A93B, 0x5FD068, 0xFFFFFF};
    private static final int[] MORE = {0x101014, 0x6E565C, 0x1E3A5F, 0x1F4D3A, 0x5B3A8E, 0xB4453C, 0xE8893B,
        0xF2D36B, 0x7FD4F5, 0xF4A9C0, 0x9AA0AA, 0x4A8DFF};

    private final Handler main = new Handler(Looper.getMainLooper());
    private int part;
    private ImageView stage;
    private Estilo.Chips units;
    private TextView zone, first, second;

    private void preview() {
        stage.setImageBitmap(MundoWidget.picture(this, 640));
        units.mark(MundoWidget.prefs(this).getBoolean("f", false) ? 1 : 0);
        zone.setText(com.blackbearblan.widgets.Lugar.city() + (com.blackbearblan.widgets.Lang.english(this) ? " \u00b7 large capsule" : " \u00b7 c\u00e1psula grande"));
        first.setText(MundoWidget.name(this, 1));
        second.setText(MundoWidget.name(this, 2));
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

    /** Escribir otra ciudad. */
    private void city(final int i) {
        final EditText input = new EditText(new android.view.ContextThemeWrapper(this,
            android.R.style.Theme_DeviceDefault_Dialog_Alert));
        final boolean en = com.blackbearblan.widgets.Lang.english(this);
        input.setHint((en ? "City " : "Ciudad ") + i);
        input.setText(MundoWidget.name(this, i));
        input.setSingleLine(true);
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle((en ? "City " : "Ciudad ") + i).setView(input)
            .setPositiveButton(en ? "Set" : "Poner", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface dialog, int which) { search(i, input); }
            }).setNegativeButton(en ? "Cancel" : "Cancelar", null).show();
    }

    private void search(final int i, final EditText input) {
        final String name = input.getText().toString().trim();
        if (name.isEmpty()) return;
        final android.content.Context app = getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                try {
                    String found = MundoWidget.get("https://geocoding-api.open-meteo.com/v1/search?count=1&language=" + com.blackbearblan.widgets.T.lang() + "&name="
                        + URLEncoder.encode(name, "UTF-8"));
                    final JSONObject r = new JSONObject(found).getJSONArray("results").getJSONObject(0);
                    MundoWidget.prefs(app).edit().putString("name" + i, r.getString("name"))
                        .putFloat("lat" + i, (float) r.getDouble("latitude"))
                        .putFloat("lon" + i, (float) r.getDouble("longitude")).apply();
                    main.post(new Runnable() {
                        public void run() {
                            Toast.makeText(app, r.optString("name") + ", " + r.optString("country"), Toast.LENGTH_LONG).show();
                            preview();
                        }
                    });
                    MundoWidget.load(app);
                    main.post(new Runnable() { public void run() { preview(); } });
                } catch (Exception e) {
                    main.post(new Runnable() {
                        public void run() { Toast.makeText(app, com.blackbearblan.widgets.Lang.t("No encuentro esa ciudad o no hay internet"), Toast.LENGTH_LONG).show(); }
                    });
                }
            }
        }).start();
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int widget = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (widget != 0) setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widget));
        final Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Mundo Clima", null);

        e.section(page, "Tus ciudades", null, null);
        Estilo.Item mine = e.item(page, Estilo.ORANGE, com.blackbearblan.widgets.R.drawable.es_pin, "Mi zona", " ", e.arrow());
        zone = mine.sub;
        mine.card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MundoAjustes.this, LugarActivity.class)); }
        });
        for (int i = 1; i <= 2; i++) {
            final int at = i;
            Estilo.Item one = e.item(page, i == 1 ? Estilo.BLUE : Estilo.RED, com.blackbearblan.widgets.R.drawable.es_globe,
                "Ciudad " + i, " ", e.arrow());
            if (i == 1) first = one.sub; else second = one.sub;
            one.card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { city(at); }
            });
        }

        LinearLayout card = e.card(page);
        e.add(card, e.text("Colores: elige qu\u00e9 cambiar", 14.5f, e.ink, true), 0, 12);
        e.chips(card, NAMES, part, new Estilo.Pick() {
            public void on(int i) { part = i; }
        });
        Estilo.Dots dots = e.dots(card, COLORS, -1, COLORS.length, new Estilo.Pick() {
            public void on(int i) { put(PARTS[part], COLORS[i]); MundoWidget.redraw(MundoAjustes.this); }
        });
        ((LinearLayout.LayoutParams) dots.view.getLayoutParams()).topMargin = e.px(14);
        int value = MundoWidget.look(this).opacity;
        final TextView t = e.caption(card, "Opacidad del fondo: " + value + "%");
        ((LinearLayout.LayoutParams) t.getLayoutParams()).topMargin = e.px(14);
        e.bar(card, 100, value, new Estilo.Slide() {
            public void on(int v) {
                t.setText("Opacidad del fondo: " + v + "%");
                put("opacity", v);
            }
            public void done() { MundoWidget.redraw(MundoAjustes.this); }
        });

        units = e.chips(page, new String[] {"\u00b0C", "\u00b0F"}, 0, new Estilo.Pick() {
            public void on(int i) {
                MundoWidget.prefs(MundoAjustes.this).edit().putBoolean("f", i == 1).apply();
                preview();
                MundoWidget.redraw(MundoAjustes.this);
            }
        });
        TextView keep = e.button(page, "Guardar", new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        ((LinearLayout.LayoutParams) keep.getLayoutParams()).topMargin = e.px(16);

        e.section(page, "Vista previa y m\u00e1s colores", null, null);
        stage = new ImageView(this);
        stage.setAdjustViewBounds(true);
        stage.setPadding(e.px(40), e.px(20), e.px(40), e.px(20));
        GradientDrawable wall = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {0xFFCBC8D3, 0xFFEFB4AC, 0xFF4A2F35});
        wall.setCornerRadius(e.px(18));
        stage.setBackground(wall);
        e.add(page, stage, 0, 10);
        e.dots(page, MORE, -1, 6, new Estilo.Pick() {
            public void on(int i) { put(PARTS[part], MORE[i]); MundoWidget.redraw(MundoAjustes.this); }
        });
        TextView hint = e.caption(page, "O mueve la barra para cualquier otro color");
        ((LinearLayout.LayoutParams) hint.getLayoutParams()).topMargin = e.px(12);
        e.bar(page, 359, 0, new Estilo.Slide() {
            public void on(int v) {
                put(PARTS[part], Color.HSVToColor(new float[] {v, part == 0 ? .6f : .5f, part == 0 ? .55f : 1f}) & 0xFFFFFF);
            }
            public void done() { MundoWidget.redraw(MundoAjustes.this); }
        });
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

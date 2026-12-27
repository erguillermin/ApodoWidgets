package com.blackbearblan.widgets.w.ruta;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import com.blackbearblan.widgets.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Menu del viaje: medio, desde, hasta, hora y resultados. */
public class RutaActivity extends Activity {
    private static final String[] NAMES = {"Coche", "Autob\u00fas", "Metro", "Tren"};
    private static final int[] ICONS = {R.drawable.ic_ruta_coche, R.drawable.ic_ruta_bus,
        R.drawable.ic_ruta_metro, R.drawable.ic_ruta_tren};
    private static final int AMBER = 0xFFD98A2B;

    private int mode = 3;
    private float d;
    private Viajes.Place from, to;
    private long when;
    private LinearLayout tabs, choices, results;
    private EditText fromText, toText;
    private TextView timeText, search;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        d = getResources().getDisplayMetrics().density;
        if (getIntent().getData() != null)
            mode = Math.max(0, Arrays.asList(RutaWidget.KEYS).indexOf(getIntent().getData().getSchemeSpecificPart()));
        when = System.currentTimeMillis();
        from = here();

        LinearLayout page = column();
        page.setPadding(px(18), px(24), px(18), px(30));
        page.addView(text("\u00bfA d\u00f3nde vas?", 26, Color.WHITE, true));
        tabs = new LinearLayout(this);
        tabs.setPadding(px(4), px(4), px(4), px(4));
        tabs.setBackground(box(0x14FFFFFF, 16));
        page.addView(tabs, below(16));
        drawTabs();

        LinearLayout card = column();
        card.setPadding(px(16), px(6), px(16), px(6));
        card.setBackground(box(0x17FFFFFF, 22));
        fromText = field(card, "Desde", from == null ? "Escribe de d\u00f3nde sales" : from.name, true);
        line(card);
        toText = field(card, "Hasta", "Escribe tu destino", false);
        line(card);
        LinearLayout time = row(card, R.drawable.ic_ruta_hora);
        timeText = text("", 16, Color.WHITE, false);
        time.addView(timeText);
        showTime();
        time.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pickTime(); } });
        page.addView(card, below(14));

        choices = column();
        page.addView(choices, below(8));

        search = text("Buscar ruta", 16, 0xFF0B1416, true);
        search.setGravity(Gravity.CENTER);
        search.setPadding(0, px(15), 0, px(15));
        search.setBackground(box(Color.WHITE, 18));
        search.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { go(); } });
        page.addView(search, below(8));

        results = column();
        page.addView(results, below(12));

        final SharedPreferences p = getSharedPreferences("ruta", 0);
        if (!p.getString("to_" + RutaWidget.KEYS[mode], "").isEmpty()) {
            TextView remove = text("Quitar la ruta guardada de " + NAMES[mode].toLowerCase(), 14, AMBER, false);
            remove.setPadding(0, px(14), 0, 0);
            remove.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    p.edit().remove("to_" + RutaWidget.KEYS[mode]).apply();
                    RutaWidget.refresh(RutaActivity.this);
                    finish();
                }
            });
            page.addView(remove);
        }
        source(page, "Datos de transporte: Transitous y sus fuentes", "https://transitous.org/sources");
        source(page, "Mapa \u00a9 colaboradores de OpenStreetMap", "https://www.openstreetmap.org/copyright");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(page);
        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {0xFF142428, 0xFF081113});
        GradientDrawable glow = new GradientDrawable();
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setGradientCenter(.95f, .92f);
        glow.setGradientRadius(330 * d);
        glow.setColors(new int[] {0x80D98A2B, 0x00D98A2B});
        scroll.setBackground(new LayerDrawable(new Drawable[] {base, glow}));
        setContentView(scroll);
    }

    /** El punto de partida es la ubicacion guardada, si la hay. */
    private Viajes.Place here() {
        SharedPreferences p = Lugar.prefs(this);
        if (!p.contains("lat")) return null;
        Viajes.Place place = new Viajes.Place();
        place.name = "Mi ubicaci\u00f3n (" + p.getString("city", "guardada") + ")";
        place.lat = p.getFloat("lat", 0);
        place.lon = p.getFloat("lon", 0);
        return place;
    }

    private void drawTabs() {
        tabs.removeAllViews();
        for (int i = 0; i < NAMES.length; i++) {
            final int at = i;
            LinearLayout tab = column();
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(0, px(8), 0, px(8));
            if (i == mode) tab.setBackground(box(0x2EFFFFFF, 13));
            ImageView icon = new ImageView(this);
            icon.setImageResource(ICONS[i]);
            tab.addView(icon, new LinearLayout.LayoutParams(px(22), px(22)));
            tab.addView(text(NAMES[i], 12, i == mode ? Color.WHITE : 0x99FFFFFF, false));
            tab.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    mode = at;
                    drawTabs();
                    results.removeAllViews();
                }
            });
            tabs.addView(tab, new LinearLayout.LayoutParams(0, -2, 1));
        }
    }

    private EditText field(LinearLayout card, String label, String hint, final boolean origin) {
        LinearLayout row = row(card, origin ? R.drawable.ic_ruta_origen : R.drawable.ic_ruta_destino);
        LinearLayout both = column();
        both.addView(text(label, 11, 0x80FFFFFF, false));
        final EditText input = new EditText(this);
        input.setHint(hint);
        input.setHintTextColor(origin && from != null ? Color.WHITE : 0x66FFFFFF);
        input.setTextColor(Color.WHITE);
        input.setTextSize(16);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setPadding(0, px(2), 0, 0);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int action, KeyEvent e) {
                find(input, origin);
                return true;
            }
        });
        both.addView(input, new LinearLayout.LayoutParams(-1, -2));
        row.addView(both, new LinearLayout.LayoutParams(0, -2, 1));
        TextView lens = text("Buscar", 13, AMBER, false);
        lens.setPadding(px(10), px(10), 0, px(10));
        lens.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { find(input, origin); } });
        row.addView(lens);
        return input;
    }

    /** Busca el sitio y ensena el menu para elegir cual es. */
    private void find(final EditText input, final boolean origin) {
        final String typed = input.getText().toString().trim();
        if (typed.length() < 3) {
            say(choices, "Escribe al menos tres letras.");
            return;
        }
        say(choices, "Buscando\u2026");
        new Thread() {
            @Override public void run() {
                List<Viajes.Place> found = null;
                try {
                    found = Viajes.search(typed);
                } catch (Exception e) {
                    android.util.Log.w("Ruta", e);
                }
                final List<Viajes.Place> places = found;
                runOnUiThread(new Runnable() { public void run() { choose(places, input, origin); } });
            }
        }.start();
    }

    private void choose(List<Viajes.Place> places, final EditText input, final boolean origin) {
        if (places == null) { say(choices, "No hay conexi\u00f3n con el buscador. Prueba otra vez."); return; }
        if (places.isEmpty()) { say(choices, "No encuentro ese sitio. A\u00f1ade la ciudad."); return; }
        choices.removeAllViews();
        choices.addView(text(origin ? "Elige de d\u00f3nde sales" : "Elige a d\u00f3nde vas", 13, 0x99FFFFFF, false));
        for (final Viajes.Place place : places) {
            LinearLayout item = column();
            item.setPadding(px(14), px(10), px(14), px(10));
            item.setBackground(box(0x17FFFFFF, 14));
            item.addView(text(place.name, 15, Color.WHITE, false));
            if (!place.area.isEmpty()) item.addView(text(place.area, 12, 0x80FFFFFF, false));
            item.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (origin) from = place; else to = place;
                    input.setText(place.name);
                    choices.removeAllViews();
                }
            });
            choices.addView(item, below(6));
        }
    }

    private void pickTime() {
        final Calendar c = Calendar.getInstance();
        c.setTimeInMillis(when);
        new TimePickerDialog(this, new TimePickerDialog.OnTimeSetListener() {
            public void onTimeSet(TimePicker picker, int hour, int minute) {
                Calendar chosen = Calendar.getInstance();
                chosen.set(Calendar.HOUR_OF_DAY, hour);
                chosen.set(Calendar.MINUTE, minute);
                chosen.set(Calendar.SECOND, 0);
                // una hora ya pasada es de manana
                if (chosen.getTimeInMillis() < System.currentTimeMillis() - 5 * 60000) chosen.add(Calendar.DATE, 1);
                when = chosen.getTimeInMillis();
                showTime();
            }
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void showTime() {
        timeText.setText("Salida: " + new SimpleDateFormat("EEE d, HH:mm", new Locale("es")).format(new Date(when)));
    }

    private void go() {
        if (from == null || to == null) {
            say(results, "Pulsa \u00abBuscar\u00bb junto a " + (from == null ? "Desde" : "Hasta") + " y elige el sitio.");
            return;
        }
        final String key = RutaWidget.KEYS[mode];
        final Viajes.Place a = from, b = to;
        final long at = when;
        search.setEnabled(false);
        say(results, "Buscando horarios\u2026");
        new Thread() {
            @Override public void run() {
                List<Viajes.Trip> found = null;
                try {
                    found = Viajes.plan(key, a, b, at);
                } catch (Exception e) {
                    android.util.Log.w("Ruta", e);
                }
                final List<Viajes.Trip> trips = found;
                runOnUiThread(new Runnable() {
                    public void run() {
                        search.setEnabled(true);
                        if (key.equals(RutaWidget.KEYS[mode])) list(trips, key, b);
                    }
                });
            }
        }.start();
    }

    private void list(List<Viajes.Trip> trips, final String key, final Viajes.Place destination) {
        if (trips == null) { say(results, "No se pudo consultar. Prueba dentro de un momento."); return; }
        if (trips.isEmpty()) {
            say(results, "No hay horarios de " + NAMES[mode].toLowerCase()
                + " para este viaje. En algunas zonas no existen datos p\u00fablicos.");
            return;
        }
        results.removeAllViews();
        SimpleDateFormat clock = new SimpleDateFormat("HH:mm", Locale.getDefault());
        for (final Viajes.Trip trip : trips) {
            LinearLayout card = column();
            card.setPadding(px(16), px(14), px(16), px(14));
            card.setBackground(box(0x17FFFFFF, 20));
            card.addView(text(clock.format(new Date(trip.start)) + "  \u2192  " + clock.format(new Date(trip.end)),
                22, Color.WHITE, true));
            card.addView(text(trip.detail, 13, 0xB3FFFFFF, false));
            TextView add = text("A\u00f1adir ruta", 14, AMBER, true);
            add.setPadding(0, px(10), 0, 0);
            card.addView(add);
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    getSharedPreferences("ruta", 0).edit().putString("to_" + key, destination.name)
                        .putLong("dep_" + key, trip.start).putLong("arr_" + key, trip.end).apply();
                    RutaWidget.refresh(RutaActivity.this);
                    Toast.makeText(RutaActivity.this, "Ruta a\u00f1adida al widget", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
            results.addView(card, below(8));
        }
    }

    private void source(LinearLayout page, String label, final String url) {
        TextView t = text(label, 11, 0x80FFFFFF, false);
        t.setPadding(0, px(12), 0, 0);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) {}
            }
        });
        page.addView(t);
    }

    private void say(LinearLayout where, String message) {
        where.removeAllViews();
        where.addView(text(message, 14, 0xB3FFFFFF, false));
    }

    private int px(int dp) { return Math.round(dp * d); }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private GradientDrawable box(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * d);
        return g;
    }

    private LinearLayout.LayoutParams below(int dp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = px(dp);
        return p;
    }

    private LinearLayout row(LinearLayout card, int iconRes) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, px(10), 0, px(10));
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        icon.setColorFilter(0xCCFFFFFF);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(px(22), px(22));
        ip.rightMargin = px(12);
        row.addView(icon, ip);
        card.addView(row);
        return row;
    }

    private void line(LinearLayout card) {
        View v = new View(this);
        v.setBackgroundColor(0x1FFFFFFF);
        card.addView(v, new LinearLayout.LayoutParams(-1, Math.max(1, px(1) / 2)));
    }
}

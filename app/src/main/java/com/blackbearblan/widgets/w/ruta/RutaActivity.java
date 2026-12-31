package com.blackbearblan.widgets.w.ruta;

import com.blackbearblan.widgets.Estilo;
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
    private static final int[] ICONS = {com.blackbearblan.widgets.R.drawable.es_car,
        com.blackbearblan.widgets.R.drawable.es_bus, com.blackbearblan.widgets.R.drawable.es_train,
        com.blackbearblan.widgets.R.drawable.es_train};

    private int mode = 3;
    private Estilo e;
    private Viajes.Place from, to;
    private long when;
    private LinearLayout choices, results;
    private EditText fromText, toText;
    private TextView timeText, search;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (getIntent().getData() != null)
            mode = Math.max(0, Arrays.asList(RutaWidget.KEYS).indexOf(getIntent().getData().getSchemeSpecificPart()));
        when = System.currentTimeMillis();
        from = here();

        e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "\u00bfA d\u00f3nde vas?", "Transporte p\u00fablico");
        e.chips(page, NAMES, ICONS, mode, new Estilo.Pick() {
            public void on(int i) {
                mode = i;
                results.removeAllViews();
            }
        });

        LinearLayout card = e.card(page);
        ((LinearLayout.LayoutParams) card.getLayoutParams()).topMargin = e.px(14);
        fromText = field(card, "Desde", from == null ? "Escribe de d\u00f3nde sales" : from.name, true);
        e.rule(card);
        toText = field(card, "Hasta", "Escribe tu destino", false);
        e.rule(card);
        LinearLayout time = e.row();
        time.addView(e.icon(com.blackbearblan.widgets.R.drawable.es_clock, e.ink), e.px(20), e.px(20));
        timeText = e.text("", 14.5f, e.ink, true);
        timeText.setPadding(e.px(12), 0, 0, 0);
        time.addView(timeText);
        card.addView(time);
        showTime();
        time.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pickTime(); } });

        choices = e.column();
        e.add(page, choices, 0, 0);
        search = e.button(page, "Buscar ruta", new View.OnClickListener() { public void onClick(View v) { go(); } });
        results = e.column();
        e.add(page, results, 0, 0);

        final SharedPreferences p = getSharedPreferences("ruta", 0);
        if (!p.getString("to_" + RutaWidget.KEYS[mode], "").isEmpty())
            e.ghost(page, "Quitar la ruta guardada de " + NAMES[mode].toLowerCase(), new View.OnClickListener() {
                public void onClick(View v) {
                    p.edit().remove("to_" + RutaWidget.KEYS[mode]).apply();
                    RutaWidget.refresh(RutaActivity.this);
                    finish();
                }
            });
        source(page, "Datos de transporte: Transitous y sus fuentes", "https://transitous.org/sources");
        source(page, "Mapa \u00a9 colaboradores de OpenStreetMap", "https://www.openstreetmap.org/copyright");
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

    private EditText field(LinearLayout card, String label, String hint, final boolean origin) {
        card.addView(e.text(label, 12, e.soft, false));
        final EditText input = new EditText(this);
        input.setHint(hint);
        input.setHintTextColor(origin && from != null ? e.ink : e.light ? 0xFF8A92A3 : 0xFF6F778A);
        input.setTextColor(e.ink);
        input.setTextSize(14.5f);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setPadding(0, e.px(2), 0, 0);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int action, KeyEvent key) {
                find(input, origin);
                return true;
            }
        });
        // si se cambia el texto, el sitio elegido antes ya no vale
        input.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(android.text.Editable s) {
                if (origin) from = s.length() == 0 ? here() : null;
                else to = null;
            }
        });
        card.addView(input, new LinearLayout.LayoutParams(-1, -2));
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
        e.section(choices, origin ? "Elige de d\u00f3nde sales" : "Elige a d\u00f3nde vas", null, null);
        for (final Viajes.Place place : places) {
            e.item(choices, Estilo.BLUE, com.blackbearblan.widgets.R.drawable.es_pin, place.name,
                place.area.isEmpty() ? null : place.area, e.arrow()).card.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        input.setText(place.name);
                        if (origin) from = place; else to = place;
                        choices.removeAllViews();
                    }
                });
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
        timeText.setText("Salida: " + new SimpleDateFormat("EEE d, HH:mm", com.blackbearblan.widgets.T.locale()).format(new Date(when)));
    }

    private void go() {
        if (from == null || to == null) {
            EditText missing = from == null ? fromText : toText;
            if (missing.getText().toString().trim().length() >= 3) find(missing, from == null);
            else say(results, "Escribe " + (from == null ? "de d\u00f3nde sales" : "tu destino") + " (al menos tres letras).");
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
        e.section(results, "Resultados", null, null);
        SimpleDateFormat clock = new SimpleDateFormat("HH:mm", Locale.getDefault());
        int[] colors = {Estilo.BLUE, Estilo.ORANGE, Estilo.GREEN, Estilo.RED};
        int number = 0;
        for (final Viajes.Trip trip : trips) {
            LinearLayout card = e.card(results);
            LinearLayout row = e.row();
            View bar = new View(this);
            bar.setBackground(e.shape(colors[number++ % 4], 3, 0));
            row.addView(bar, e.px(3), e.px(44));
            LinearLayout both = e.column();
            both.setPadding(e.px(12), 0, 0, 0);
            both.addView(e.text(clock.format(new Date(trip.start)) + " \u2192 " + clock.format(new Date(trip.end)),
                21, e.ink, true));
            both.addView(e.text(trip.detail, 12, e.soft, false));
            row.addView(both, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(row);
            e.rule(card);
            card.addView(e.text("A\u00f1adir ruta", 14, e.accent, false));
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    getSharedPreferences("ruta", 0).edit().putString("to_" + key, destination.name)
                        .putLong("dep_" + key, trip.start).putLong("arr_" + key, trip.end).apply();
                    RutaWidget.refresh(RutaActivity.this);
                    Toast.makeText(RutaActivity.this, com.blackbearblan.widgets.Lang.t("Ruta a\u00f1adida al widget"), Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }
    }

    private void source(LinearLayout page, String label, final String url) {
        TextView t = e.text(label, 11, e.soft, false);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) {}
            }
        });
        e.add(page, t, 12, 0);
    }

    private void say(LinearLayout where, String message) {
        where.removeAllViews();
        e.add(where, e.text(message, 12, e.soft, false), 10, 0);
    }
}

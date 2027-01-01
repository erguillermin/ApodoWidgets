package com.blackbearblan.widgets.w.mapa;

import com.blackbearblan.widgets.Estilo;
import android.app.Activity;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.location.*;
import android.os.*;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import com.blackbearblan.widgets.R;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;

/** Escribir a donde se quiere ir: se busca, se elige y el widget pinta la ruta. */
public class DestinoActivity extends Activity {
    private final Handler main = new Handler(Looper.getMainLooper());
    private LinearLayout results;
    private TextView status;
    private Estilo e;
    private EditText input;

    private static final class Place {
        final double lat, lon;
        final String text;
        Place(double lat, double lon, String text) { this.lat = lat; this.lon = lon; this.text = text; }
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "\u00bfA d\u00f3nde vas?", "Widget Mapa");
        input = e.search(page, "Calle y n\u00famero, o nombre del sitio");
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int action, android.view.KeyEvent key) {
                search();
                return true;
            }
        });
        e.button(page, "Buscar", new View.OnClickListener() {
            public void onClick(View v) { search(); }
        });
        status = e.add(page, e.text("", 16, e.ink, true), 22, 12);
        status.setVisibility(View.GONE);
        results = e.column();
        e.add(page, results, 0, 0);

        Geo.Station now = Store.destination(this);
        if (now != null) {
            e.section(page, "Ahora vas a", null, null);
            LinearLayout card = e.card(page);
            e.add(card, e.text(now.name, 14.5f, e.ink, true), 0, 0);
            e.rule(card);
            TextView clear = e.add(card, e.text("Quitar destino", 14, Estilo.RED, false), 0, 0);
            clear.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Store.clearDestination(DestinoActivity.this);
                    refresh();
                    finish();
                }
            });
        }
        input.requestFocus();
    }

    private void say(String message) {
        status.setText(message);
        status.setVisibility(View.VISIBLE);
    }

    private void search() {
        final String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        say("Buscando\u2026");
        results.removeAllViews();
        final Context c = getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                final List<Place> found = find(c, text);
                main.post(new Runnable() {
                    public void run() { show(found); }
                });
            }
        }).start();
    }

    /** Primero cerca de donde estas; si no hay nada, en cualquier parte. */
    private static List<Place> find(Context c, String text) {
        List<Place> out = new ArrayList<Place>();
        SharedPreferences p = Store.prefs(c);
        try {
            Geocoder geocoder = new Geocoder(c);
            List<Address> found = null;
            if (p.contains("lat")) {
                double lat = Store.get(p, "lat"), lon = Store.get(p, "lon");
                found = geocoder.getFromLocationName(text, 4, Math.max(-90, lat - .5), Math.max(-180, lon - .7),
                    Math.min(90, lat + .5), Math.min(180, lon + .7));
            }
            if (found == null || found.isEmpty()) found = geocoder.getFromLocationName(text, 4);
            if (found != null)
                for (Address a : found)
                    if (a.hasLatitude() && a.hasLongitude())
                        out.add(new Place(a.getLatitude(), a.getLongitude(),
                            a.getMaxAddressLineIndex() >= 0 ? a.getAddressLine(0) : text));
        } catch (IOException | IllegalArgumentException ignored) {}
        if (!out.isEmpty()) return out;
        // hay telefonos sin buscador de direcciones: se pregunta a OpenStreetMap
        try {
            String url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=4&accept-language=" + com.blackbearblan.widgets.T.lang() + "&q="
                + URLEncoder.encode(text, "UTF-8");
            if (p.contains("lat"))
                url += String.format(Locale.US, "&viewbox=%.3f,%.3f,%.3f,%.3f", Store.get(p, "lon") - .7,
                    Store.get(p, "lat") + .5, Store.get(p, "lon") + .7, Store.get(p, "lat") - .5);
            HttpURLConnection http = (HttpURLConnection) new URL(url).openConnection();
            http.setConnectTimeout(8000);
            http.setReadTimeout(8000);
            http.setRequestProperty("User-Agent", "ApodoWidgets/1.0 (https://github.com/erguillermin/ApodoWidgets)");
            BufferedReader in = new BufferedReader(new InputStreamReader(http.getInputStream(), "UTF-8"));
            StringBuilder s = new StringBuilder();
            for (String line; (line = in.readLine()) != null; ) s.append(line);
            in.close();
            JSONArray all = new JSONArray(s.toString());
            for (int i = 0; i < all.length(); i++) {
                JSONObject o = all.getJSONObject(i);
                out.add(new Place(o.getDouble("lat"), o.getDouble("lon"), o.getString("display_name")));
            }
        } catch (IOException | JSONException ignored) {}
        return out;
    }

    private void show(List<Place> found) {
        say(found.isEmpty() ? "No lo encuentro. Prueba con la calle, el n\u00famero y la ciudad."
            : "Toca el sitio correcto");
        int[] colors = {Estilo.BLUE, Estilo.ORANGE, Estilo.GREEN, Estilo.RED};
        int number = 0;
        for (final Place place : found) {
            int comma = place.text.indexOf(',');
            String first = comma < 0 ? place.text : place.text.substring(0, comma);
            String rest = comma < 0 ? null : place.text.substring(comma + 1).trim();
            e.item(results, colors[number++ % 4], com.blackbearblan.widgets.R.drawable.es_pin, first, rest, e.arrow())
                .card.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { choose(place); }
                });
        }
    }

    private void choose(Place place) {
        // en el widget basta con el principio de la direccion
        String[] parts = place.text.split(",");
        String name = parts[0].trim();
        if (parts.length > 1 && (name.length() < 6 || parts[1].trim().matches("\\d+\\w?"))) name += ", " + parts[1].trim();
        Store.setDestination(this, place.lat, place.lon, name);
        refresh();
        // enciende el directo para seguir la ruta
        if (!MapaService.running) startActivity(new Intent(this, MapaActivity.class));
        finish();
    }

    private void refresh() {
        final Context c = getApplicationContext();
        MapaWidget.draw(c);
        new Thread(new Runnable() {
            public void run() {
                Store.fetch(c, new Runnable() {
                    public void run() { MapaWidget.draw(c); }
                });
            }
        }).start();
    }
}

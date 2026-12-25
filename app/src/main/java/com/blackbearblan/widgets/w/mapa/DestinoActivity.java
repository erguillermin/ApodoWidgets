package com.blackbearblan.widgets.w.mapa;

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
    private EditText input;

    private static final class Place {
        final double lat, lon;
        final String text;
        Place(double lat, double lon, String text) { this.lat = lat; this.lon = lon; this.text = text; }
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int d = (int) getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16 * d, 48 * d, 16 * d, 24 * d);

        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setContentDescription("Volver");
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setBackground(pill(0xFF1A1A1A));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        box.addView(back, new LinearLayout.LayoutParams(72 * d, 48 * d));

        TextView title = new TextView(this);
        title.setText("\u00bfA d\u00f3nde vas?");
        title.setTextSize(28);
        title.setTextColor(0xFFF4641E);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        add(box, title, -2, 20);

        input = new EditText(this);
        input.setHint("Calle y n\u00famero, o nombre del sitio");
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF8A8A8A);
        input.setBackground(pill(0xFF1A1A1A));
        input.setPadding(22 * d, 0, 22 * d, 0);
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int action, android.view.KeyEvent e) {
                search();
                return true;
            }
        });
        add(box, input, 56 * d, 18);

        TextView go = button("Buscar", 0xFFF4641E, 0xFF000000);
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { search(); }
        });
        add(box, go, 56 * d, 14);

        status = new TextView(this);
        status.setTextColor(0xFFBBBBBB);
        status.setTextSize(15);
        add(box, status, -2, 14);

        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        add(box, results, -2, 0);

        Geo.Station now = Store.destination(this);
        if (now != null) {
            status.setText("Ahora vas a: " + now.name);
            TextView clear = button("Quitar destino", 0xFF1A1A1A, 0xFFF2F2F2);
            clear.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Store.clearDestination(DestinoActivity.this);
                    refresh();
                    finish();
                }
            });
            add(box, clear, 56 * d, 14);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF070707);
        scroll.addView(box);
        setContentView(scroll);
        input.requestFocus();
    }

    private GradientDrawable pill(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(28 * getResources().getDisplayMetrics().density);
        return g;
    }

    private TextView button(String text, int fill, int ink) {
        int d = (int) getResources().getDisplayMetrics().density;
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTextColor(ink);
        t.setGravity(android.view.Gravity.CENTER);
        t.setPadding(20 * d, 12 * d, 20 * d, 12 * d);
        t.setBackground(pill(fill));
        return t;
    }

    private void add(LinearLayout box, View v, int height, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, height);
        p.topMargin = (int) (top * getResources().getDisplayMetrics().density);
        box.addView(v, p);
    }

    private void search() {
        final String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        status.setText("Buscando\u2026");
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
            String url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=4&accept-language=es&q="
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
        status.setText(found.isEmpty() ? "No lo encuentro. Prueba con la calle, el n\u00famero y la ciudad."
            : "Toca el sitio correcto:");
        for (final Place place : found) {
            TextView item = button(place.text, 0xFF1A1A1A, 0xFFF2F2F2);
            item.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { choose(place); }
            });
            add(results, item, -2, 10);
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

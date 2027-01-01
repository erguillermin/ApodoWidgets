package com.blackbearblan.widgets;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.JSONObject;

public class LugarActivity extends Activity {
    private TextView status;
    private EditText input;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean found;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int widgetId = getIntent().getIntExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (widgetId != 0)
            setResult(RESULT_OK, new android.content.Intent().putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId));
        final Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Ubicaci\u00f3n del tiempo", "Para los widgets del tiempo");
        LinearLayout sheet = e.sheet(page);
        e.add(sheet, e.text("\u00bfD\u00f3nde est\u00e1s?", 21, e.ink, true), 0, 0);
        status = e.add(sheet, e.text("Ubicaci\u00f3n: " + Lugar.city(), 12, e.soft, false), 8, 0);
        e.rule(sheet);
        e.button(sheet, "Usar mi ubicaci\u00f3n actual", new View.OnClickListener() {
            public void onClick(View v) { locate(); }
        });
        e.section(sheet, "O escribe tu ciudad", null, null);
        input = e.field(sheet, "Ciudad", 0);
        e.ghost(sheet, "Guardar ciudad", new View.OnClickListener() {
            public void onClick(View v) { search(input.getText().toString().trim()); }
        });
        e.section(sheet, "Permisos", null, null);
        e.item(sheet, Estilo.ORANGE, R.drawable.es_key, "Abrir permisos de la app", "Ajustes de Android", e.arrow())
            .card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    startActivity(new android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        android.net.Uri.parse("package:" + getPackageName())));
                }
            });
        if (state == null && !Lugar.prefs(this).contains("lat")) locate();
    }

    private void locate() {
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
            return;
        }
        status.setText("Buscando tu ubicación...");
        found = false;
        final LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        final LocationListener listener = new LocationListener() {
            public void onLocationChanged(Location l) { lm.removeUpdates(this); use(l); }
            public void onStatusChanged(String p, int s, Bundle e) {}
            public void onProviderEnabled(String p) {}
            public void onProviderDisabled(String p) {}
        };
        boolean asked = false;
        for (String provider : lm.getProviders(true)) {
            try {
                lm.requestSingleUpdate(provider, listener, Looper.getMainLooper());
                asked = true;
            } catch (SecurityException | IllegalArgumentException ignored) {}
        }
        if (!asked) { status.setText("Activa la ubicación del teléfono o escribe tu ciudad"); return; }
        main.postDelayed(new Runnable() {
            public void run() {
                if (found) return;
                lm.removeUpdates(listener);
                for (String provider : lm.getProviders(true)) {
                    try {
                        Location last = lm.getLastKnownLocation(provider);
                        if (last != null) { use(last); return; }
                    } catch (SecurityException ignored) {}
                }
                status.setText("No he podido ubicarte. Escribe tu ciudad");
            }
        }, 12000);
    }

    @Override public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) locate();
        else status.setText("Sin permiso: escribe tu ciudad");
    }

    private void use(final Location l) {
        if (found) return;
        found = true;
        new Thread(new Runnable() {
            public void run() {
                String city = null;
                try {
                    List<Address> a = new Geocoder(LugarActivity.this).getFromLocation(l.getLatitude(), l.getLongitude(), 1);
                    if (a != null && !a.isEmpty()) city = a.get(0).getLocality() != null ? a.get(0).getLocality() : a.get(0).getSubAdminArea();
                } catch (Exception ignored) {}
                if (city == null) {
                    try {
                        city = read("https://api.bigdatacloud.net/data/reverse-geocode-client?localityLanguage=" + T.lang() + "&latitude="
                            + l.getLatitude() + "&longitude=" + l.getLongitude()).optString("city", null);
                    } catch (Exception ignored) {}
                }
                done(l.getLatitude(), l.getLongitude(), city == null || city.isEmpty() ? T.t("Mi ubicación") : city);
            }
        }).start();
    }

    private void search(final String name) {
        if (name.isEmpty()) return;
        status.setText("Buscando " + name + "...");
        new Thread(new Runnable() {
            public void run() {
                try {
                    JSONObject r = read("https://geocoding-api.open-meteo.com/v1/search?count=1&language=" + T.lang() + "&name="
                        + URLEncoder.encode(name, "UTF-8")).getJSONArray("results").getJSONObject(0);
                    done(r.getDouble("latitude"), r.getDouble("longitude"), r.getString("name"));
                } catch (Exception e) {
                    main.post(new Runnable() { public void run() { status.setText("No encuentro esa ciudad o no hay internet"); } });
                }
            }
        }).start();
    }

    private static JSONObject read(String url) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setConnectTimeout(5000);
        h.setReadTimeout(5000);
        BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
        StringBuilder s = new StringBuilder();
        for (String line; (line = r.readLine()) != null; ) s.append(line);
        r.close();
        return new JSONObject(s.toString());
    }

    private void done(final double lat, final double lon, final String city) {
        main.post(new Runnable() {
            public void run() {
                Lugar.save(LugarActivity.this, lat, lon, city);
                status.setText("Ubicación: " + city);
                Toast.makeText(LugarActivity.this, com.blackbearblan.widgets.Lang.t("Widgets actualizados para ") + city, Toast.LENGTH_LONG).show();
            }
        });
    }
}

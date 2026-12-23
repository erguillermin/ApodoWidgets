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
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 160, 48, 48);
        status = new TextView(this);
        status.setTextSize(20);
        status.setText("Ubicación: " + Lugar.city());
        Button auto = new Button(this);
        auto.setText("Usar mi ubicación actual");
        auto.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { locate(); }
        });
        input = new EditText(this);
        input.setHint("O escribe tu ciudad");
        input.setSingleLine(true);
        Button search = new Button(this);
        search.setText("Guardar ciudad");
        search.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { search(input.getText().toString().trim()); }
        });
        box.addView(status);
        box.addView(auto);
        box.addView(input);
        box.addView(search);
        setContentView(box);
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
                        city = read("https://api.bigdatacloud.net/data/reverse-geocode-client?localityLanguage=es&latitude="
                            + l.getLatitude() + "&longitude=" + l.getLongitude()).optString("city", null);
                    } catch (Exception ignored) {}
                }
                done(l.getLatitude(), l.getLongitude(), city == null || city.isEmpty() ? "Mi ubicación" : city);
            }
        }).start();
    }

    private void search(final String name) {
        if (name.isEmpty()) return;
        status.setText("Buscando " + name + "...");
        new Thread(new Runnable() {
            public void run() {
                try {
                    JSONObject r = read("https://geocoding-api.open-meteo.com/v1/search?count=1&language=es&name="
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
                Toast.makeText(LugarActivity.this, "Widgets actualizados para " + city, Toast.LENGTH_LONG).show();
            }
        });
    }
}

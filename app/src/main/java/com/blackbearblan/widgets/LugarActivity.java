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
        int d = (int) getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16 * d, 64 * d, 16 * d, 24 * d);

        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setContentDescription("Volver");
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setBackground(pill(0xFF1B152B, 30));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        box.addView(back, new LinearLayout.LayoutParams(72 * d, 48 * d));

        TextView title = new TextView(this);
        title.setText("Ubicaci\u00f3n del tiempo");
        title.setTextColor(0xFFF59E0B);
        title.setTextSize(28);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        add(box, title, -2, 20);

        status = new TextView(this);
        status.setTextSize(18);
        status.setTextColor(0xFFF8FAFC);
        status.setText("Ubicaci\u00f3n: " + Lugar.city());
        status.setBackground(pill(0xFF1B152B, 25));
        status.setPadding(22 * d, 22 * d, 22 * d, 22 * d);
        add(box, status, -2, 18);

        TextView auto = button("Usar mi ubicaci\u00f3n actual", 0xFFF59E0B, 0xFF0B0914);
        auto.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { locate(); }
        });
        add(box, auto, 56 * d, 14);

        input = new EditText(this);
        input.setHint("O escribe tu ciudad");
        input.setSingleLine(true);
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF9A9FAE);
        input.setBackground(pill(0xFF1B152B, 30));
        input.setPadding(22 * d, 0, 22 * d, 0);
        add(box, input, 56 * d, 14);

        TextView search = button("Guardar ciudad", 0x00000000, 0xFFF59E0B);
        ((android.graphics.drawable.GradientDrawable) search.getBackground()).setStroke(d, 0xFFF59E0B);
        search.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { search(input.getText().toString().trim()); }
        });
        add(box, search, 56 * d, 14);

        TextView perms = button("Abrir permisos de la app", 0xFF1B152B, 0xFFF8FAFC);
        perms.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:" + getPackageName())));
            }
        });
        add(box, perms, 56 * d, 14);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0914);
        scroll.addView(box);
        setContentView(scroll);
        if (state == null && !Lugar.prefs(this).contains("lat")) locate();
    }

    private android.graphics.drawable.GradientDrawable pill(int color, int radius) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * getResources().getDisplayMetrics().density);
        return g;
    }

    private TextView button(String text, int fill, int ink) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTextColor(ink);
        t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        t.setGravity(android.view.Gravity.CENTER);
        t.setBackground(pill(fill, 30));
        return t;
    }

    private void add(LinearLayout box, View v, int height, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, height);
        p.topMargin = (int) (top * getResources().getDisplayMetrics().density);
        box.addView(v, p);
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

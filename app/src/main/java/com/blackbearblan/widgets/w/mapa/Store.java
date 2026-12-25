package com.blackbearblan.widgets.w.mapa;

import android.content.*;
import java.io.*;
import java.net.*;
import java.util.*;

/** Ultima posicion y datos del mapa guardados en el telefono. */
final class Store {
    private static final String AGENT = "ApodoWidgets/1.0 (https://github.com/erguillermin/ApodoWidgets)";
    private static final String[] OVERPASS = {"https://overpass-api.de/api/interpreter", "https://overpass.kumi.systems/api/interpreter"};

    private static String roadsText;
    private static List<Geo.Road> roadsCache = new ArrayList<Geo.Road>();
    private static long routeAt;
    private static final Object NETWORK = new Object();

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("mapa", 0); }

    static double get(SharedPreferences p, String key) { return Double.longBitsToDouble(p.getLong(key, 0)); }

    private static void put(SharedPreferences.Editor e, String key, double v) { e.putLong(key, Double.doubleToLongBits(v)); }

    /** Guarda la posicion nueva y la apunta en el recorrido ya hecho. */
    static synchronized void move(Context c, double lat, double lon, float bearing, float speed) {
        SharedPreferences p = prefs(c);
        String trail = p.getString("trail", "");
        boolean first = !p.contains("lat");
        double moved = first ? 0 : Geo.metres(get(p, "lat"), get(p, "lon"), lat, lon);
        SharedPreferences.Editor e = p.edit();
        if (moved > 2000) trail = "";                       // salto: es otro viaje
        if (trail.isEmpty() || moved > 6) {
            trail += String.format(Locale.US, "%.6f,%.6f;", lat, lon);
            String[] points = trail.split(";");
            if (points.length > 150) trail = trail.substring(trail.indexOf(';') + 1);
            e.putString("trail", trail);
        }
        put(e, "lat", lat);
        put(e, "lon", lon);
        if (bearing >= 0) e.putFloat("bearing", bearing);
        e.putFloat("speed", speed).putLong("at", System.currentTimeMillis()).apply();
    }

    static double[] trail(Context c) {
        String[] points = prefs(c).getString("trail", "").split(";");
        double[] out = new double[points.length * 2];
        int n = 0;
        for (String point : points) {
            int comma = point.indexOf(',');
            if (comma < 0) continue;
            out[n++] = Double.parseDouble(point.substring(0, comma));
            out[n++] = Double.parseDouble(point.substring(comma + 1));
        }
        return Arrays.copyOf(out, n);
    }

    static synchronized List<Geo.Road> roads(Context c) {
        String text = read(c, "mapa_calles.json");
        if (!text.equals(roadsText)) {
            roadsText = text;
            roadsCache = Geo.roads(text);
        }
        return roadsCache;
    }

    static List<Geo.Station> stations(Context c) {
        SharedPreferences p = prefs(c);
        return Geo.stations(read(c, "mapa_gasolineras.json"), get(p, "lat"), get(p, "lon"));
    }

    static double[] route(Context c) { return Geo.route(read(c, "mapa_ruta.json")); }

    /** Descarga lo que haga falta para la posicion actual. No llamar en el hilo principal. */
    static boolean fetch(Context c) {
        synchronized (NETWORK) {
            return download(c);
        }
    }

    private static boolean download(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.contains("lat")) return false;
        double lat = get(p, "lat"), lon = get(p, "lon");
        String here = String.format(Locale.US, "%.5f,%.5f", lat, lon);
        boolean changed = false;
        long now = System.currentTimeMillis();

        if (far(p, "roads", lat, lon, 300) && now - p.getLong("roads_try", 0) > 20000) {
            p.edit().putLong("roads_try", now).apply();
            String json = overpass("[out:json][timeout:20];way(around:900," + here + ")[highway~\"^(motorway|trunk|primary|"
                + "secondary|tertiary|unclassified|residential|living_street|pedestrian|service|motorway_link|"
                + "trunk_link|primary_link|secondary_link|tertiary_link)$\"];out tags geom qt;");
            if (json != null && write(c, "mapa_calles.json", json)) changed = mark(p, "roads", lat, lon);
        }
        if (far(p, "fuel", lat, lon, 1500) && now - p.getLong("fuel_try", 0) > 20000) {
            p.edit().putLong("fuel_try", now).apply();
            String json = overpass("[out:json][timeout:20];nwr(around:8000," + here + ")[amenity=fuel];out center 60;");
            if (json != null && write(c, "mapa_gasolineras.json", json)) changed = mark(p, "fuel", lat, lon);
        }
        List<Geo.Station> stations = stations(c);
        if (!stations.isEmpty()) {
            Geo.Station s = stations.get(0);
            String target = String.format(Locale.US, "%.5f,%.5f", s.lon, s.lat);
            double[] old = route(c);
            boolean off = old == null || !target.equals(p.getString("target", ""));
            if (!off) {
                int i = Geo.nearest(old, lat, lon);
                off = Geo.metres(lat, lon, old[i], old[i + 1]) > 90;
            }
            if (off && now - routeAt > 15000) {
                routeAt = now;
                String json = download("https://routing.openstreetmap.de/routed-car/route/v1/driving/"
                    + String.format(Locale.US, "%.5f,%.5f", lon, lat) + ";" + target + "?overview=full&geometries=geojson", null);
                if (json != null && Geo.route(json) != null && write(c, "mapa_ruta.json", json)) {
                    p.edit().putString("target", target).apply();
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static boolean far(SharedPreferences p, String key, double lat, double lon, double limit) {
        return !p.contains(key + "_lat") || Geo.metres(get(p, key + "_lat"), get(p, key + "_lon"), lat, lon) > limit;
    }

    private static boolean mark(SharedPreferences p, String key, double lat, double lon) {
        SharedPreferences.Editor e = p.edit();
        put(e, key + "_lat", lat);
        put(e, key + "_lon", lon);
        e.apply();
        return true;
    }

    private static String overpass(String query) {
        for (String server : OVERPASS) {
            try {
                String json = download(server, "data=" + URLEncoder.encode(query, "UTF-8"));
                // una respuesta con "remark" de error viene incompleta
                if (json != null && json.contains("\"elements\"") && !json.contains("runtime error")) return json;
            } catch (UnsupportedEncodingException ignored) {}
        }
        return null;
    }

    private static String download(String address, String post) {
        try {
            HttpURLConnection http = (HttpURLConnection) new URL(address).openConnection();
            http.setConnectTimeout(8000);
            http.setReadTimeout(25000);
            http.setRequestProperty("User-Agent", AGENT);
            if (post != null) {
                http.setDoOutput(true);
                OutputStream out = http.getOutputStream();
                out.write(post.getBytes("UTF-8"));
                out.close();
            }
            if (http.getResponseCode() != 200) return null;
            return text(http.getInputStream());
        } catch (IOException e) {
            return null;
        }
    }

    private static String text(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return out.toString("UTF-8");
        } finally {
            in.close();
        }
    }

    private static String read(Context c, String name) {
        try {
            return text(c.openFileInput(name));
        } catch (IOException e) {
            return "";
        }
    }

    private static boolean write(Context c, String name, String content) {
        try {
            OutputStream out = c.openFileOutput(name + ".tmp", 0);
            out.write(content.getBytes("UTF-8"));
            out.close();
            // de golpe, para que nunca se lea a medias
            return c.getFileStreamPath(name + ".tmp").renameTo(c.getFileStreamPath(name));
        } catch (IOException e) {
            return false;
        }
    }
}

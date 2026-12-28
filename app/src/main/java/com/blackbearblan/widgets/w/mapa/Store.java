package com.blackbearblan.widgets.w.mapa;

import android.content.*;
import java.io.*;
import java.net.*;
import java.util.*;

/** Ultima posicion y datos del mapa guardados en el telefono. */
final class Store {
    private static final String AGENT = "ApodoWidgets/1.0 (https://github.com/erguillermin/ApodoWidgets)";
    private static final String[] OVERPASS = {"https://overpass-api.de/api/interpreter", "https://overpass.private.coffee/api/interpreter"};
    private static final String TILES = "https://tiles.openfreemap.org/planet/latest/14/";

    private static String mapKey = "";
    private static Tiles.Data mapData = new Tiles.Data();
    private static volatile String problem = "";
    private static volatile long routeAt;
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

    private static File tile(Context c, int[] t) { return new File(c.getCacheDir(), "mapa_" + t[0] + "_" + t[1] + ".pbf"); }

    /** Calles guardadas alrededor de la posicion: se ven aunque no haya conexion. */
    static synchronized Tiles.Data map(Context c) {
        SharedPreferences p = prefs(c);
        List<int[]> tiles = Tiles.around(get(p, "lat"), get(p, "lon"));
        StringBuilder key = new StringBuilder();
        for (int[] t : tiles) key.append(tile(c, t).getName()).append(tile(c, t).lastModified()).append(';');
        if (!key.toString().equals(mapKey)) {
            Tiles.Data data = new Tiles.Data();
            for (int[] t : tiles) {
                File file = tile(c, t);
                if (!file.exists()) continue;
                try {
                    Tiles.read(bytes(new FileInputStream(file)), t[0], t[1], data);
                } catch (IOException | RuntimeException e) {
                    file.delete();      // estropeada: se baja otra vez
                }
            }
            mapKey = key.toString();
            mapData = data;
        }
        return mapData;
    }

    /** Lo que ha fallado en la ultima descarga; vacio si nada. */
    static String problem() { return problem; }

    static List<Geo.Station> stations(Context c) {
        SharedPreferences p = prefs(c);
        double lat = get(p, "lat"), lon = get(p, "lon");
        List<Geo.Station> out = Geo.stations(read(c, "mapa_gasolineras.json"), lat, lon);
        // si la busqueda amplia no ha llegado, valen las que traen las calles
        if (out.isEmpty() || out.get(0).distance > 15000) {
            out = new ArrayList<Geo.Station>();
            for (Geo.Station s : map(c).fuel) {
                s.distance = Geo.metres(lat, lon, s.lat, s.lon);
                out.add(s);
            }
            Geo.sort(out);
        }
        return out;
    }

    static double[] route(Context c) {
        // solo vale la ruta que lleva a donde se va ahora
        if (!target(c).equals(prefs(c).getString("target", ""))) return null;
        return Geo.route(read(c, "mapa_ruta.json"));
    }

    /** El destino escrito por la persona, o null. */
    static Geo.Station destination(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.contains("dest_lat")) return null;
        Geo.Station s = new Geo.Station(get(p, "dest_lat"), get(p, "dest_lon"), p.getString("dest_name", com.blackbearblan.widgets.T.t("Destino")));
        s.distance = Geo.metres(get(p, "lat"), get(p, "lon"), s.lat, s.lon);
        return s;
    }

    static void setDestination(Context c, double lat, double lon, String name) {
        SharedPreferences.Editor e = prefs(c).edit();
        put(e, "dest_lat", lat);
        put(e, "dest_lon", lon);
        e.putString("dest_name", name).remove("target").apply();
        routeAt = 0;
    }

    static void clearDestination(Context c) {
        prefs(c).edit().remove("dest_lat").remove("dest_lon").remove("dest_name").remove("target").apply();
        routeAt = 0;
    }

    /** Hacia donde va la ruta: el destino o, si no hay, la gasolinera mas cercana. */
    private static String target(Context c) {
        Geo.Station s = destination(c);
        if (s == null) {
            List<Geo.Station> stations = stations(c);
            if (stations.isEmpty()) return "-";
            s = stations.get(0);
        }
        return String.format(Locale.US, "%.5f,%.5f", s.lon, s.lat);
    }

    /** Descarga lo que haga falta para la posicion actual. No llamar en el hilo principal.
        "changed" se ejecuta en cuanto hay algo nuevo que pintar. */
    static void fetch(Context c, Runnable changed) {
        synchronized (NETWORK) {
            SharedPreferences p = prefs(c);
            if (!p.contains("lat")) return;
            double lat = get(p, "lat"), lon = get(p, "lon");
            if (tiles(c, p, lat, lon)) changed.run();
            if (destination(c) != null && route(c, p, lat, lon)) changed.run();
            if (extras(c, p, lat, lon)) changed.run();
        }
    }

    private static boolean tiles(Context c, SharedPreferences p, double lat, double lon) {
        String before = problem;
        boolean got = false;
        long now = System.currentTimeMillis();
        List<int[]> missing = new ArrayList<int[]>();
        for (int[] t : Tiles.around(lat, lon)) {
            File file = tile(c, t);
            if (!file.exists() || now - file.lastModified() > 14 * 86400000L) missing.add(t);
        }
        if (missing.isEmpty()) problem = "";
        else if (now - p.getLong("tiles_try", 0) > 8000) {
            p.edit().putLong("tiles_try", now).apply();
            String failed = "";
            for (int[] t : missing) {
                try {
                    byte[] data = http(TILES + t[0] + "/" + t[1] + ".pbf", null);
                    File temp = new File(tile(c, t).getPath() + ".tmp");
                    OutputStream out = new FileOutputStream(temp);
                    out.write(data);
                    out.close();
                    got |= temp.renameTo(tile(c, t));
                } catch (UnknownHostException | ConnectException e) {
                    failed = com.blackbearblan.widgets.T.t("Sin conexi\u00f3n a internet.");
                } catch (SocketTimeoutException e) {
                    failed = com.blackbearblan.widgets.T.t("La conexi\u00f3n va muy lenta.");
                } catch (IOException e) {
                    failed = com.blackbearblan.widgets.T.t("No se bajan las calles (") + e.getMessage() + ").";
                }
                if (!failed.isEmpty()) break;
            }
            problem = failed;
        }
        return got || !problem.equals(before);
    }

    /** Gasolineras de una zona amplia y ruta hasta la mas cercana. */
    private static boolean extras(Context c, SharedPreferences p, double lat, double lon) {
        String here = String.format(Locale.US, "%.5f,%.5f", lat, lon);
        boolean changed = false;
        long now = System.currentTimeMillis();

        if (far(p, "fuel", lat, lon, 1500) && now - p.getLong("fuel_try", 0) > 60000) {
            p.edit().putLong("fuel_try", now).apply();
            String json = overpass("[out:json][timeout:20];nwr(around:8000," + here + ")[amenity=fuel];out center 60;");
            if (json != null && write(c, "mapa_gasolineras.json", json)) changed = mark(p, "fuel", lat, lon);
        }
        return route(c, p, lat, lon) || changed;
    }

    private static boolean route(Context c, SharedPreferences p, double lat, double lon) {
        String target = target(c);
        if (target.equals("-")) return false;
        long now = System.currentTimeMillis();
        double[] old = route(c);
        boolean off = old == null;
        if (!off) {
            int i = Geo.nearest(old, lat, lon);
            off = Geo.metres(lat, lon, old[i], old[i + 1]) > 90;
        }
        if (!off || now - routeAt <= 15000) return false;
        routeAt = now;
        String json = download("https://routing.openstreetmap.de/routed-car/route/v1/driving/"
            + String.format(Locale.US, "%.5f,%.5f", lon, lat) + ";" + target + "?overview=full&geometries=geojson", null);
        if (json == null || Geo.route(json) == null || !write(c, "mapa_ruta.json", json)) return false;
        p.edit().putString("target", target).apply();
        return true;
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
            return new String(http(address, post), "UTF-8");
        } catch (IOException e) {
            return null;
        }
    }

    private static byte[] http(String address, String post) throws IOException {
        HttpURLConnection http = (HttpURLConnection) new URL(address).openConnection();
        http.setConnectTimeout(8000);
        http.setReadTimeout(20000);
        http.setRequestProperty("User-Agent", AGENT);
        http.setRequestProperty("Accept", "*/*");
        if (post != null) {
            http.setDoOutput(true);
            OutputStream out = http.getOutputStream();
            out.write(post.getBytes("UTF-8"));
            out.close();
        }
        if (http.getResponseCode() != 200) throw new IOException("error " + http.getResponseCode());
        byte[] data = bytes(http.getInputStream());
        // por si llega comprimido
        if (data.length > 2 && data[0] == 31 && data[1] == (byte) 139)
            data = bytes(new java.util.zip.GZIPInputStream(new ByteArrayInputStream(data)));
        return data;
    }

    private static byte[] bytes(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    private static String read(Context c, String name) {
        try {
            return new String(bytes(c.openFileInput(name)), "UTF-8");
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

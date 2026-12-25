package com.blackbearblan.widgets.w.mapa;

import java.util.*;
import org.json.*;

/** Calles, gasolineras y rutas de OpenStreetMap, y las cuentas de distancias. */
final class Geo {
    static final class Road {
        final double[] p;           // lat, lon, lat, lon...
        final boolean main;
        final String name;
        Road(double[] p, boolean main, String name) { this.p = p; this.main = main; this.name = name; }
    }

    static final class Station {
        final double lat, lon;
        final String name;
        double distance;
        Station(double lat, double lon, String name) { this.lat = lat; this.lon = lon; this.name = name; }
    }

    /** Metros entre dos puntos cercanos. */
    static double metres(double lat1, double lon1, double lat2, double lon2) {
        double x = (lon2 - lon1) * Math.cos(Math.toRadians((lat1 + lat2) / 2)) * 111320;
        double y = (lat2 - lat1) * 110540;
        return Math.sqrt(x * x + y * y);
    }

    static String distance(double m) {
        if (m < 0) return "-";
        if (m < 1000) return Math.round(m / 10) * 10 + " m";
        return String.format(new Locale("es", "ES"), "%.1f km", m / 1000);
    }

    static List<Road> roads(String json) {
        List<Road> out = new ArrayList<Road>();
        try {
            JSONArray all = new JSONObject(json).getJSONArray("elements");
            for (int i = 0; i < all.length(); i++) {
                JSONObject way = all.getJSONObject(i);
                JSONArray g = way.optJSONArray("geometry");
                if (g == null || g.length() < 2) continue;
                double[] p = new double[g.length() * 2];
                for (int k = 0; k < g.length(); k++) {
                    JSONObject point = g.getJSONObject(k);
                    p[2 * k] = point.getDouble("lat");
                    p[2 * k + 1] = point.getDouble("lon");
                }
                JSONObject tags = way.optJSONObject("tags");
                String kind = tags == null ? "" : tags.optString("highway");
                boolean main = kind.startsWith("motorway") || kind.startsWith("trunk")
                    || kind.startsWith("primary") || kind.startsWith("secondary");
                out.add(new Road(p, main, tags == null ? "" : tags.optString("name")));
            }
        } catch (JSONException ignored) {}
        return out;
    }

    /** Gasolineras ordenadas por cercania. */
    static List<Station> stations(String json, double lat, double lon) {
        List<Station> out = new ArrayList<Station>();
        try {
            JSONArray all = new JSONObject(json).getJSONArray("elements");
            for (int i = 0; i < all.length(); i++) {
                JSONObject e = all.getJSONObject(i);
                JSONObject at = e.has("lat") ? e : e.optJSONObject("center");
                if (at == null) continue;
                JSONObject tags = e.optJSONObject("tags");
                String name = tags == null ? "" : tags.optString("brand", tags.optString("name"));
                Station s = new Station(at.getDouble("lat"), at.getDouble("lon"), name.isEmpty() ? "Gasolinera" : name);
                s.distance = metres(lat, lon, s.lat, s.lon);
                out.add(s);
            }
        } catch (JSONException ignored) {}
        Collections.sort(out, new Comparator<Station>() {
            public int compare(Station a, Station b) { return Double.compare(a.distance, b.distance); }
        });
        return out;
    }

    /** Puntos de la ruta como lat, lon, lat, lon...; null si no hay. */
    static double[] route(String json) {
        try {
            JSONArray c = new JSONObject(json).getJSONArray("routes").getJSONObject(0)
                .getJSONObject("geometry").getJSONArray("coordinates");
            double[] p = new double[c.length() * 2];
            for (int i = 0; i < c.length(); i++) {
                p[2 * i] = c.getJSONArray(i).getDouble(1);
                p[2 * i + 1] = c.getJSONArray(i).getDouble(0);
            }
            return p;
        } catch (JSONException e) {
            return null;
        }
    }

    /** Indice del punto de la linea mas cercano. */
    static int nearest(double[] line, double lat, double lon) {
        int best = 0;
        double min = Double.MAX_VALUE;
        for (int i = 0; i + 1 < line.length; i += 2) {
            double m = metres(lat, lon, line[i], line[i + 1]);
            if (m < min) { min = m; best = i; }
        }
        return best;
    }

    static double length(double[] line, int from) {
        double total = 0;
        for (int i = from; i + 3 < line.length; i += 2) total += metres(line[i], line[i + 1], line[i + 2], line[i + 3]);
        return total;
    }

    /** Nombre de la calle en la que se esta. */
    static String street(List<Road> roads, double lat, double lon) {
        String name = "";
        double min = 60;
        for (Road r : roads) {
            if (r.name.isEmpty()) continue;
            for (int i = 0; i + 3 < r.p.length; i += 2) {
                // distancia al tramo, no solo a sus extremos
                double k = Math.cos(Math.toRadians(lat)) * 111320;
                double ax = (r.p[i + 1] - lon) * k, ay = (r.p[i] - lat) * 110540;
                double dx = (r.p[i + 3] - lon) * k - ax, dy = (r.p[i + 2] - lat) * 110540 - ay;
                double len = dx * dx + dy * dy;
                double t = len == 0 ? 0 : Math.max(0, Math.min(1, -(ax * dx + ay * dy) / len));
                double m = Math.hypot(ax + t * dx, ay + t * dy);
                if (m < min) { min = m; name = r.name; }
            }
        }
        return name;
    }
}

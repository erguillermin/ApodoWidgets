package com.blackbearblan.widgets.w.ruta;

import java.io.*;
import java.net.*;
import java.text.*;
import java.util.*;
import org.json.*;

/** Consultas a Transitous (transporte publico) y OSRM (coche). Solo cuando se pulsa un boton. */
final class Viajes {
    private Viajes() {}

    // Transitous pide que cada app se identifique
    private static final String AGENT = "ApodoWidgets/1.0 (+https://github.com/erguillermin/ApodoWidgets)";
    private static final String BASE = "https://api.transitous.org/api/";

    static final class Place {
        String name, area;
        double lat, lon;
    }

    static final class Trip {
        long start, end;
        String detail;
    }

    private static String get(String address) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(address).openConnection();
        h.setRequestProperty("User-Agent", AGENT);
        h.setConnectTimeout(15000);
        h.setReadTimeout(30000);
        try {
            if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
            InputStream in = h.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] block = new byte[8192];
            for (int n; (n = in.read(block)) > 0; ) out.write(block, 0, n);
            in.close();
            return out.toString("UTF-8");
        } finally {
            h.disconnect();
        }
    }

    static List<Place> search(String text) throws Exception {
        JSONArray found = new JSONArray(get(BASE + "v1/geocode?language=" + com.blackbearblan.widgets.T.lang() + "&text=" + URLEncoder.encode(text, "UTF-8")));
        List<Place> out = new ArrayList<Place>();
        for (int i = 0; i < found.length() && out.size() < 6; i++) {
            JSONObject o = found.getJSONObject(i);
            Place p = new Place();
            p.name = o.getString("name");
            p.lat = o.getDouble("lat");
            p.lon = o.getDouble("lon");
            StringBuilder area = new StringBuilder();
            JSONArray areas = o.optJSONArray("areas");
            for (int a = 0; areas != null && a < areas.length(); a++) {
                JSONObject one = areas.getJSONObject(a);
                if (one.optBoolean("default") || one.optInt("adminLevel") == 2) {
                    if (area.length() > 0) area.append(", ");
                    area.append(one.optString("name"));
                }
            }
            p.area = area.toString();
            out.add(p);
        }
        return out;
    }

    private static String point(Place p) { return String.format(Locale.US, "%.6f,%.6f", p.lat, p.lon); }

    static List<Trip> plan(String key, Place from, Place to, long when) throws Exception {
        if (key.equals("coche")) return drive(from, to, when);
        String modes = key.equals("bus") ? "BUS,COACH" : key.equals("metro") ? "SUBWAY"
            : "HIGHSPEED_RAIL,LONG_DISTANCE,NIGHT_RAIL,REGIONAL_RAIL,SUBURBAN";
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        JSONObject answer = new JSONObject(get(BASE + "v6/plan?fromPlace=" + point(from) + "&toPlace=" + point(to)
            + "&time=" + URLEncoder.encode(iso.format(new Date(when)), "UTF-8") + "&transitModes=" + modes));
        SimpleDateFormat read = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
        JSONArray all = answer.getJSONArray("itineraries");
        List<Trip> out = new ArrayList<Trip>();
        for (int i = 0; i < all.length() && out.size() < 5; i++) {
            JSONObject it = all.getJSONObject(i);
            Trip t = new Trip();
            t.start = read.parse(it.getString("startTime")).getTime();
            t.end = read.parse(it.getString("endTime")).getTime();
            StringBuilder lines = new StringBuilder();
            JSONArray legs = it.getJSONArray("legs");
            for (int l = 0; l < legs.length(); l++) {
                JSONObject leg = legs.getJSONObject(l);
                if (leg.optString("mode").equals("WALK")) continue;
                String line = leg.optString("displayName", leg.optString("routeShortName"));
                JSONObject stop = leg.optJSONObject("from");
                if (lines.length() > 0) lines.append("\n");
                lines.append(line.isEmpty() ? com.blackbearblan.widgets.T.t("L\u00ednea") : line);
                if (stop != null) lines.append(com.blackbearblan.widgets.T.t(" desde ")).append(stop.optString("name"));
            }
            if (lines.length() == 0) continue;
            int changes = it.optInt("transfers");
            t.detail = (t.end - t.start) / 60000 + " min \u00b7 " + (changes == 0 ? "directo"
                : changes + (changes == 1 ? com.blackbearblan.widgets.T.t(" transbordo") : com.blackbearblan.widgets.T.t(" transbordos"))) + "\n" + lines;
            out.add(t);
        }
        return out;
    }

    private static List<Trip> drive(Place from, Place to, long when) throws Exception {
        String url = String.format(Locale.US, "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=false",
            from.lon, from.lat, to.lon, to.lat);
        List<Trip> out = new ArrayList<Trip>();
        JSONArray routes = new JSONObject(get(url)).getJSONArray("routes");
        if (routes.length() == 0) return out;
        JSONObject route = routes.getJSONObject(0);
        Trip t = new Trip();
        t.start = when;
        t.end = when + Math.round(route.getDouble("duration")) * 1000;
        t.detail = (t.end - t.start) / 60000 + " min \u00b7 " + Math.round(route.getDouble("distance") / 1000)
            + com.blackbearblan.widgets.T.t(" km\nSin contar el tr\u00e1fico");
        out.add(t);
        return out;
    }
}

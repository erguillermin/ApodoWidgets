package com.blackbearblan.widgets;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** El tiempo de siete dias (Open-Meteo), guardado media hora. */
public final class Pronostico {
    private Pronostico() {}

    private static final String API = "https://api.open-meteo.com/v1/forecast?latitude=40.416&longitude=-3.703"
        + "&current=temperature_2m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min,"
        + "temperature_2m_mean,wind_speed_10m_max&timezone=Europe%2FMadrid&forecast_days=7";

    /** Los siete dias, o null si no hay ubicacion o nunca ha habido red. Fuera del hilo principal. */
    public static TiempoArt.Day[] load(Context c) {
        SharedPreferences p = c.getSharedPreferences("pronostico", 0);
        String url = Lugar.url(API);
        String json = url.equals(p.getString("url", "")) ? p.getString("json", null) : null;
        if (json == null || System.currentTimeMillis() - p.getLong("at", 0) > 1800000) {
            try {
                String fresh = get(url);
                parse(fresh);
                json = fresh;
                p.edit().putString("url", url).putString("json", json).putLong("at", System.currentTimeMillis()).apply();
            } catch (Exception e) {
                android.util.Log.w("Pronostico", e);
            }
        }
        if (json == null) return null;
        try {
            return parse(json);
        } catch (Exception e) {
            return null;
        }
    }

    private static String get(String url) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setConnectTimeout(3000);
        h.setReadTimeout(3000);
        BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
        StringBuilder all = new StringBuilder();
        for (String line = r.readLine(); line != null; line = r.readLine()) all.append(line);
        r.close();
        return all.toString();
    }

    private static TiempoArt.Day[] parse(String json) throws Exception {
        JSONObject all = new JSONObject(json), daily = all.getJSONObject("daily"), now = all.getJSONObject("current");
        JSONArray dates = daily.getJSONArray("time");
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = iso.format(Calendar.getInstance().getTime());
        // si los datos son de ayer, se empieza por el dia de hoy
        int first = 0;
        while (first < dates.length() - 1 && dates.getString(first).compareTo(today) < 0) first++;
        TiempoArt.Day[] days = new TiempoArt.Day[dates.length() - first];
        SimpleDateFormat nice = new SimpleDateFormat("EEEE d", com.blackbearblan.widgets.T.locale());
        for (int i = 0; i < days.length; i++) {
            int at = first + i;
            TiempoArt.Day d = new TiempoArt.Day();
            String date = dates.getString(at);
            String name = nice.format(iso.parse(date));
            d.name = date.equals(today) ? com.blackbearblan.widgets.T.t("Hoy") : name.substring(0, 1).toUpperCase() + name.substring(1);
            d.now = date.equals(today);
            d.code = d.now ? now.getInt("weather_code") : daily.getJSONArray("weather_code").getInt(at);
            d.temp = (int) Math.round(d.now ? now.getDouble("temperature_2m")
                : daily.getJSONArray("temperature_2m_mean").getDouble(at));
            d.max = (int) Math.round(daily.getJSONArray("temperature_2m_max").getDouble(at));
            d.min = (int) Math.round(daily.getJSONArray("temperature_2m_min").getDouble(at));
            d.wind = (int) Math.round(daily.getJSONArray("wind_speed_10m_max").getDouble(at));
            d.sky = sky(d.code);
            days[i] = d;
        }
        return days;
    }

    private static String sky(int k) {
        return k == 0 ? com.blackbearblan.widgets.T.t("Despejado") : k <= 3 ? com.blackbearblan.widgets.T.t("Nubes") : k <= 48 ? com.blackbearblan.widgets.T.t("Niebla") : k <= 67 ? com.blackbearblan.widgets.T.t("Lluvia")
            : k <= 77 ? com.blackbearblan.widgets.T.t("Nieve") : k <= 82 ? com.blackbearblan.widgets.T.t("Chubascos") : k <= 86 ? com.blackbearblan.widgets.T.t("Nieve") : com.blackbearblan.widgets.T.t("Tormenta");
    }

    /** Datos de muestra para la vista previa del menu. */
    public static TiempoArt.Day[] sample() {
        int[][] data = {{1, 9, 12, 4, 11}, {3, 8, 11, 3, 14}, {61, 9, 10, 6, 22}, {0, 7, 12, 2, 8},
            {2, 8, 13, 3, 10}, {45, 6, 9, 3, 5}, {80, 8, 11, 5, 19}};
        String[] names = {com.blackbearblan.widgets.T.t("Hoy"), "Lunes 28", "Martes 29", "Mi\u00e9rcoles 30", "Jueves 31", "Viernes 1", "S\u00e1bado 2"};
        if (com.blackbearblan.widgets.T.en()) names = new String[] {"Today", "Monday 28", "Tuesday 29", "Wednesday 30", "Thursday 31", "Friday 1", "Saturday 2"};
        TiempoArt.Day[] days = new TiempoArt.Day[data.length];
        for (int i = 0; i < data.length; i++) {
            TiempoArt.Day d = new TiempoArt.Day();
            d.name = names[i];
            d.now = i == 0;
            d.code = data[i][0];
            d.temp = data[i][1];
            d.max = data[i][2];
            d.min = data[i][3];
            d.wind = data[i][4];
            d.sky = sky(d.code);
            days[i] = d;
        }
        return days;
    }

    private static final String AIR = "https://air-quality-api.open-meteo.com/v1/air-quality?"
        + "current=european_aqi,pm2_5,nitrogen_dioxide,ozone";

    /** La calidad del aire de ahora, o null si no hay ubicacion o nunca ha habido red. */
    public static TiempoArt.Air air(Context c) {
        SharedPreferences where = Lugar.prefs(c), p = c.getSharedPreferences("pronostico", 0);
        if (!where.contains("lat")) return null;
        String url = AIR + String.format(Locale.US, "&latitude=%.3f&longitude=%.3f", where.getFloat("lat", 0),
            where.getFloat("lon", 0));
        String json = url.equals(p.getString("air_url", "")) ? p.getString("air", null) : null;
        if (json == null || System.currentTimeMillis() - p.getLong("air_at", 0) > 1800000) {
            try {
                String fresh = get(url);
                parseAir(fresh);
                json = fresh;
                p.edit().putString("air_url", url).putString("air", json)
                    .putLong("air_at", System.currentTimeMillis()).apply();
            } catch (Exception e) {
                android.util.Log.w("Pronostico", e);
            }
        }
        if (json == null) return null;
        try {
            return parseAir(json);
        } catch (Exception e) {
            return null;
        }
    }

    private static TiempoArt.Air parseAir(String json) throws Exception {
        JSONObject now = new JSONObject(json).getJSONObject("current");
        TiempoArt.Air a = new TiempoArt.Air();
        a.aqi = (int) Math.round(now.getDouble("european_aqi"));
        a.pm = (float) now.getDouble("pm2_5");
        a.no2 = (float) now.getDouble("nitrogen_dioxide");
        a.ozone = (float) now.getDouble("ozone");
        return a;
    }

    public static TiempoArt.Air sampleAir() {
        TiempoArt.Air a = new TiempoArt.Air();
        a.aqi = 34;
        a.pm = 24;
        a.no2 = 62;
        a.ozone = 41;
        return a;
    }
}

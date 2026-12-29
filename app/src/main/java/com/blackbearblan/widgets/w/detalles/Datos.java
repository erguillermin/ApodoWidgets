package com.blackbearblan.widgets.w.detalles;

import android.content.Context;
import android.content.SharedPreferences;

import com.blackbearblan.widgets.Lugar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Pide el tiempo a Open-Meteo, lo guarda y escribe el resumen del dia. */
final class Datos {
    private Datos() {}

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("detalles", 0); }

    static String where(Context c) {
        SharedPreferences p = Lugar.prefs(c);
        return p.contains("lat") ? String.format(Locale.US, "latitude=%.3f&longitude=%.3f", p.getFloat("lat", 0), p.getFloat("lon", 0)) : "";
    }

    static boolean old(Context c) {
        return !where(c).equals(prefs(c).getString("where", "")) || System.currentTimeMillis() - prefs(c).getLong("at", 0) > 15 * 60000L;
    }

    /** Descarga; hay que llamarlo fuera del hilo principal. */
    static boolean load(Context c) {
        String here = where(c);
        if (here.isEmpty()) return false;
        String forecast = get("https://api.open-meteo.com/v1/forecast?" + here
            + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,pressure_msl,wind_speed_10m,wind_direction_10m,uv_index,visibility"
            + "&hourly=temperature_2m,weather_code,precipitation_probability,wind_speed_10m"
            + "&daily=sunrise,sunset,temperature_2m_max,temperature_2m_min&forecast_days=2&timezone=auto");
        if (forecast == null) return false;
        SharedPreferences.Editor edit = prefs(c).edit();
        String air = get("https://air-quality-api.open-meteo.com/v1/air-quality?" + here + "&current=european_aqi");
        if (air != null) edit.putString("air", air);
        else if (!here.equals(prefs(c).getString("where", ""))) edit.remove("air");
        edit.putString("forecast", forecast).putString("where", here).putLong("at", System.currentTimeMillis()).apply();
        return true;
    }

    private static String get(String address) {
        try {
            HttpURLConnection http = (HttpURLConnection) new URL(address).openConnection();
            http.setConnectTimeout(4000);
            http.setReadTimeout(4000);
            try (InputStream in = http.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
                return out.toString("UTF-8");
            } finally {
                http.disconnect();
            }
        } catch (IOException e) {
            return null;
        }
    }

    static Dibujo.Info read(Context c, boolean en) {
        Dibujo.Info s = new Dibujo.Info();
        s.en = en;
        boolean placed = !where(c).isEmpty();
        s.city = placed ? Lugar.city() : (en ? "No location" : "Sin ubicaci\u00f3n");
        s.windName = en ? "Wind" : "Viento";
        s.headline = placed ? (en ? "Loading the weather\u2026" : "Cargando el tiempo\u2026")
            : (en ? "Choose your city in Permissions and location." : "Elige tu ciudad en Permisos y ubicaci\u00f3n.");
        Locale locale = en ? Locale.UK : new Locale("es", "ES");
        s.date = new SimpleDateFormat("EEEE, d MMMM|HH:mm", locale).format(new Date());
        // los datos de otra ciudad no se ensenan
        if (!placed || !where(c).equals(prefs(c).getString("where", ""))) return s;
        try {
            JSONObject all = new JSONObject(prefs(c).getString("forecast", ""));
            int air = -1;
            try {
                air = new JSONObject(prefs(c).getString("air", "")).getJSONObject("current").getInt("european_aqi");
            } catch (JSONException ignored) {}
            fill(s, all, air, System.currentTimeMillis());
        } catch (JSONException e) {
            android.util.Log.w("Detalles", e);
        }
        return s;
    }

    private static long n(JSONObject o, String key) { return Math.round(o.optDouble(key, 0)); }

    private static void fill(Dibujo.Info s, JSONObject all, int air, long now) throws JSONException {
        boolean en = s.en;
        JSONObject current = all.getJSONObject("current"), daily = all.getJSONObject("daily"), hourly = all.getJSONObject("hourly");
        SimpleDateFormat utc = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US);
        utc.setTimeZone(TimeZone.getTimeZone("UTC"));
        String local = utc.format(new Date(now + all.getInt("utc_offset_seconds") * 1000L));
        JSONArray days = daily.getJSONArray("time");
        int today = 0;
        for (int i = 0; i < days.length(); i++) if (local.startsWith(days.getString(i))) today = i;

        s.ready = true;
        s.temp = String.valueOf(n(current, "temperature_2m"));
        long feels = n(current, "apparent_temperature");
        s.feels = String.valueOf(feels);
        s.warmth = feels >= 24 ? 1 : feels <= 10 ? -1 : 0;
        long wind = n(current, "wind_speed_10m"), humidity = n(current, "relative_humidity_2m"),
            pressure = n(current, "pressure_msl"), uv = n(current, "uv_index");
        s.wind = String.valueOf(wind);
        String[] from = en ? new String[] {"N", "NE", "E", "SE", "S", "SW", "W", "NW"} : new String[] {"N", "NE", "E", "SE", "S", "SO", "O", "NO"};
        String point = from[(int) Math.round(current.optDouble("wind_direction_10m", 0) / 45) % 8];
        s.windName = en ? point + " wind" : "Viento " + point;
        s.humidity = String.valueOf(humidity);
        s.pressure = String.valueOf(pressure);
        s.uv = String.valueOf(uv);
        s.uvName = uv < 3 ? (en ? "Low" : "Bajo") : uv < 6 ? (en ? "Medium" : "Medio") : uv < 8 ? (en ? "Strong" : "Alto")
            : (en ? "Very high" : "Muy alto");
        s.visibility = current.has("visibility") ? String.valueOf(Math.round(current.optDouble("visibility") / 1000)) : "-";
        s.max = String.valueOf(Math.round(daily.getJSONArray("temperature_2m_max").getDouble(today)));
        s.min = String.valueOf(Math.round(daily.getJSONArray("temperature_2m_min").getDouble(today)));

        String rise = daily.getJSONArray("sunrise").getString(today), set = daily.getJSONArray("sunset").getString(today);
        s.sunrise = rise.substring(11);
        s.sunset = set.substring(11);
        int a = minutes(rise), b = minutes(set), m = minutes(local);
        s.up = m >= a && m <= b;
        // de dia, por donde va el sol; de noche, por donde va la luna
        s.sun = s.up ? (m - a) / (float) Math.max(1, b - a)
            : ((m - b + 1440) % 1440) / (float) Math.max(1, (a - b + 1440) % 1440);

        if (air >= 0) {
            s.air = String.valueOf(air);
            int level = air <= 20 ? 0 : air <= 40 ? 1 : air <= 60 ? 2 : air <= 80 ? 3 : air <= 100 ? 4 : 5;
            s.airName = (en ? new String[] {"Good", "Fair", "Moderate", "Poor", "Very poor", "Extreme"}
                : new String[] {"Buena", "Aceptable", "Moderada", "Mala", "Muy mala", "P\u00e9sima"})[level];
            s.airNote = s.airName + ". " + (level <= 1 ? (en ? "Good moment to be outside" : "Buen momento para estar fuera")
                : level == 2 ? (en ? "Sensitive people, take it easy" : "Si eres sensible, sin esfuerzos largos")
                : (en ? "Better avoid exercise outside" : "Mejor no hacer deporte fuera"));
        } else s.airNote = en ? "No data" : "Sin datos";
        s.windNote = (en ? "From the " : "Sopla del ") + point + ". " + (wind < 12 ? (en ? "Calm" : "En calma")
            : wind < 30 ? (en ? "A light breeze" : "Brisa suave") : wind < 60 ? (en ? "Windy" : "Hace viento") : (en ? "Gale force" : "Muy fuerte"));
        s.humidityNote = humidity < 35 ? (en ? "Dry air" : "Aire seco") : humidity <= 65 ? (en ? "Comfortable" : "Agradable")
            : (en ? "Damp air" : "Ambiente h\u00famedo");
        s.pressureNote = pressure < 1005 ? (en ? "Low: unsettled weather" : "Baja: tiempo inestable")
            : pressure > 1022 ? (en ? "High: stable weather" : "Alta: tiempo estable") : (en ? "Normal" : "Normal");

        // el dia por partes y las proximas horas
        JSONArray time = hourly.getJSONArray("time"), temp = hourly.getJSONArray("temperature_2m"),
            code = hourly.getJSONArray("weather_code"), rain = hourly.getJSONArray("precipitation_probability"),
            gust = hourly.getJSONArray("wind_speed_10m");
        String date = days.getString(today);
        String[] names = en ? new String[] {"Early hours", "Morning", "Afternoon", "Night"}
            : new String[] {"Madrugada", "Ma\u00f1ana", "Tarde", "Noche"};
        int[] starts = {0, 7, 13, 20, 24};
        java.util.List<String[]> parts = new java.util.ArrayList<String[]>();
        int wettest = 0, wettestAt = -1;
        for (int k = 0; k < 4; k++) {
            double low = 1e9, high = -1e9, blow = 0;
            int wet = 0, worst = 0;
            for (int i = 0; i < time.length(); i++) {
                String t = time.getString(i);
                if (!t.startsWith(date)) continue;
                int hour = Integer.parseInt(t.substring(11, 13));
                if (hour < starts[k] || hour >= starts[k + 1]) continue;
                low = Math.min(low, temp.optDouble(i));
                high = Math.max(high, temp.optDouble(i));
                blow = Math.max(blow, gust.optDouble(i));
                worst = Math.max(worst, code.optInt(i));
                wet = Math.max(wet, rain.optInt(i));
                if (rain.optInt(i) > wettest) {
                    wettest = rain.optInt(i);
                    wettestAt = hour;
                }
            }
            if (high < -1e8) continue;
            parts.add(new String[] {names[k] + "  \u00b7  " + starts[k] + "\u2013" + starts[k + 1] + " h",
                sky(worst, en) + (en ? ", from " : ", de ") + Math.round(low) + "\u00b0" + (en ? " to " : " a ") + Math.round(high) + "\u00b0. "
                + (en ? "Chance of rain " : "Probabilidad de lluvia ") + wet + " %, " + (en ? "wind up to " : "viento hasta ")
                + Math.round(blow) + " km/h."});
        }
        s.day = parts.toArray(new String[0][]);

        java.util.List<String[]> next = new java.util.ArrayList<String[]>();
        String hourNow = local.substring(0, 13);
        for (int i = 0; i < time.length() && next.size() < 6; i += next.isEmpty() ? 1 : 3) {
            String t = time.getString(i);
            if (next.isEmpty() && t.substring(0, 13).compareTo(hourNow) < 0) continue;
            next.add(new String[] {next.isEmpty() ? (en ? "Now" : "Ahora") : t.substring(11, 13) + " h",
                Math.round(temp.optDouble(i)) + "\u00b0", rain.optInt(i) + "%"});
        }
        s.hours = next.toArray(new String[0][]);

        int main = current.optInt("weather_code");
        s.headline = (en ? "Today in " : "Hoy en ") + s.city + ": " + sky(main, en).toLowerCase() + (en ? ", " : ", con ")
            + s.temp + (en ? "\u00b0C now and a high of " : "\u00b0C ahora y una m\u00e1xima de ") + s.max + "\u00b0.";
        long top = Long.parseLong(s.max), bottom = Long.parseLong(s.min);
        String wear = top < 12 ? (en ? "Wear a warm coat." : "Ab\u00edgate bien.") : bottom < 12
            ? (en ? "Take a jacket for the cool hours." : "Lleva una chaqueta para las horas frescas.")
            : top > 30 ? (en ? "Light clothes and plenty of water." : "Ropa ligera y mucha agua.")
            : (en ? "Comfortable temperatures." : "Temperaturas agradables.");
        s.note = wear + (wettest >= 40 ? (en ? " Take an umbrella: up to " : " Coge paraguas: hasta un ") + wettest
            + (en ? "% chance of rain around " : " % de lluvia hacia las ") + wettestAt + " h." : "");
    }

    private static int minutes(String iso) {
        return Integer.parseInt(iso.substring(11, 13)) * 60 + Integer.parseInt(iso.substring(14, 16));
    }

    static String sky(int code, boolean en) {
        if (code == 0) return en ? "Clear sky" : "Cielo despejado";
        if (code <= 2) return en ? "Partly cloudy" : "Algo nublado";
        if (code == 3) return en ? "Overcast" : "Muy nublado";
        if (code <= 48) return en ? "Fog" : "Niebla";
        if (code <= 57) return en ? "Drizzle" : "Llovizna";
        if (code <= 67 || code >= 80 && code <= 82) return en ? "Rain" : "Lluvia";
        if (code <= 86) return en ? "Snow" : "Nieve";
        return en ? "Thunderstorm" : "Tormenta";
    }
}

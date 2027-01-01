package com.blackbearblan.widgets.w.clima;

import android.content.Context;
import android.content.SharedPreferences;
import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.T;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** El tiempo de ahora, por horas y de los proximos dias, con el pronostico escrito en palabras. */
final class Datos {
    private static final String API = "https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0"
        + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day"
        + "&hourly=temperature_2m,precipitation_probability,weather_code"
        + "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset,uv_index_max"
        + "&timezone=auto&forecast_days=8";

    boolean known, located = true, day = true;
    int code, temp, feels, humidity, wind, rain, uv, max, min;
    String sunrise = "--:--", sunset = "--:--", updated = "--:--", firstRain;
    String[] hours = new String[4];
    int[] hourTemps = new int[4];
    final String[] days = new String[7];
    final int[] dayKind = new int[7], dayMax = new int[7], dayMin = new int[7];

    static String s(String es, String en) { return T.en() ? en : es; }

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("clima", 0); }

    /** Opacidad de las tarjetas: 0 transparente, 255 del todo. */
    static int alpha(Context c) { return prefs(c).getInt("alpha", 210); }

    /** Color de los textos: 0 automatico, 1 blanco, 2 negro. */
    static int tone(Context c) { return prefs(c).getInt("tone", 0); }

    static boolean moving(Context c) { return prefs(c).getBoolean("moving", true); }

    /** "B" es la puerta corredera; si no, la ventana que encoge. */
    static boolean door(Context c) { return prefs(c).getBoolean("door", true); }

    static Locale locale() { return T.en() ? Locale.ENGLISH : new Locale("es", "ES"); }

    static String today(String pattern) {
        String d = new SimpleDateFormat(pattern, locale()).format(new Date()).replace(".", "");
        return d.isEmpty() ? d : d.substring(0, 1).toUpperCase(locale()) + d.substring(1);
    }

    int kind() { return known ? ClimaArt.kind(code, day) : ClimaArt.PARTLY; }

    /** El dibujo de ahora: de noche, aunque este cubierto, asoma la luna para que se vea que es de noche. */
    int icon() { return known && !day && kind() == ClimaArt.CLOUDY ? ClimaArt.MOON_CLOUD : kind(); }

    /** El momento del dia: 0 de dia, 1 por la tarde (desde las 15:00), 2 de noche. */
    int moment() {
        String now = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        return momentAt(now, known ? sunrise : "08:00", known ? sunset : "20:00");
    }

    /** Las horas van como "HH:mm", asi que se pueden comparar como texto. */
    static int momentAt(String now, String sunrise, String sunset) {
        if (now.compareTo(sunrise) < 0 || now.compareTo(sunset) >= 0) return 2;
        return now.compareTo("15:00") >= 0 ? 1 : 0;
    }

    boolean wetNow() {
        int k = kind();
        return known && (k == ClimaArt.DRIZZLE || k == ClimaArt.RAIN || k == ClimaArt.STORM);
    }

    static String name(int kind) {
        String[] es = {"Despejado", "Parcialmente nublado", "Nublado", "Niebla", "Llovizna", "Lluvia", "Tormenta", "Nieve",
            "Aguanieve", "Granizo", "Noche despejada", "Noche con nubes"};
        String[] en = {"Clear", "Partly cloudy", "Overcast", "Fog", "Drizzle", "Rain", "Storm", "Snow", "Sleet", "Hail",
            "Clear night", "Cloudy night"};
        return s(es[kind], en[kind]);
    }

    /** El pronostico en una o dos frases, escrito con los datos de cada hora. */
    String story() {
        if (!known) return located ? s("Sin datos del tiempo todav\u00eda. Toca para probar otra vez.",
            "No weather data yet. Tap to retry.") : s("Elige tu ubicaci\u00f3n tocando el nombre de la ciudad.",
            "Choose your location by tapping the city name.");
        String[] es = {"Cielo despejado", "Nubes y claros", "Cielo cubierto", "Hay niebla", "Llovizna", "Est\u00e1 lloviendo",
            "Hay tormenta", "Est\u00e1 nevando", "Cae aguanieve", "Cae granizo", "Noche despejada", "Noche con algunas nubes"};
        String[] en = {"Clear sky", "Sun and clouds", "Overcast", "Foggy", "Drizzle", "It is raining", "Thunderstorm",
            "It is snowing", "Sleet", "Hail", "Clear night", "A few clouds tonight"};
        String say = s(es[kind()], en[kind()]) + ". ";
        boolean wet = kind() >= ClimaArt.DRIZZLE && kind() <= ClimaArt.HAIL && kind() != ClimaArt.SNOW;
        if (wet) say += s("Lleva paraguas si vas a salir.", "Take an umbrella if you go out.");
        else if (firstRain != null) say += s("Se esperan lluvias a partir de las ", "Rain expected from ") + firstRain
            + s(". Lleva paraguas si vas a salir.", ". Take an umbrella if you go out.");
        else say += s("No se esperan lluvias en las pr\u00f3ximas horas.", "No rain expected in the next hours.");
        return say;
    }

    String rainShort() {
        return firstRain != null ? s("Lluvia a partir de las ", "Rain from ") + firstRain
            : s("M\u00e1xima ", "High ") + max + "\u00b0 \u00b7 " + s("M\u00ednima ", "Low ") + min + "\u00b0";
    }

    /** Lo ultimo guardado; con "net", si tiene mas de 20 minutos, se vuelve a pedir. */
    static Datos load(Context c, boolean net) {
        Datos d = new Datos();
        String url = Lugar.url(API);
        if (!url.startsWith("http")) {
            d.located = false;
            return d;
        }
        String json = prefs(c).getString("wx", null);
        long at = prefs(c).getLong("wxAt", 0);
        boolean same = url.equals(prefs(c).getString("wxUrl", ""));
        if (net && (json == null || !same || System.currentTimeMillis() - at > 1200000)) {
            try {
                HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
                h.setConnectTimeout(3000);
                h.setReadTimeout(3000);
                InputStream in = h.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] part = new byte[4096];
                for (int n; (n = in.read(part)) > 0; ) out.write(part, 0, n);
                in.close();
                json = out.toString("UTF-8");
                at = System.currentTimeMillis();
                same = true;
                prefs(c).edit().putString("wx", json).putLong("wxAt", at).putString("wxUrl", url).apply();
            } catch (Exception e) {
                android.util.Log.w("Clima", e);
            }
        }
        if (json != null && same) {
            try {
                d.read(new JSONObject(json));
                d.updated = new SimpleDateFormat("HH:mm", Locale.US).format(new Date(at));
            } catch (Exception e) {
                android.util.Log.w("Clima", e);
            }
        }
        return d;
    }

    private void read(JSONObject all) throws Exception {
        JSONObject now = all.getJSONObject("current"), h = all.getJSONObject("hourly"), dd = all.getJSONObject("daily");
        temp = (int) Math.round(now.getDouble("temperature_2m"));
        feels = (int) Math.round(now.optDouble("apparent_temperature", temp));
        humidity = now.optInt("relative_humidity_2m");
        wind = (int) Math.round(now.optDouble("wind_speed_10m", 0));
        code = now.getInt("weather_code");
        day = now.optInt("is_day", 1) == 1;

        // la hora de ahora, en el huso del lugar elegido
        String stamp = now.getString("time").substring(0, 13);
        JSONArray times = h.getJSONArray("time");
        int from = 0;
        while (from < times.length() - 1 && !times.getString(from).startsWith(stamp)) from++;
        for (int i = 0; i < 4; i++) {
            int k = Math.min(from + 1 + i, times.length() - 1);
            hours[i] = times.getString(k).substring(11, 16);
            hourTemps[i] = (int) Math.round(h.getJSONArray("temperature_2m").getDouble(k));
        }
        for (int k = from + 1; k < Math.min(from + 13, times.length()); k++) {
            int w = h.getJSONArray("weather_code").optInt(k);
            if (h.getJSONArray("precipitation_probability").optInt(k) >= 50 && w >= 51) {
                firstRain = times.getString(k).substring(11, 16);
                break;
            }
        }

        max = (int) Math.round(dd.getJSONArray("temperature_2m_max").getDouble(0));
        min = (int) Math.round(dd.getJSONArray("temperature_2m_min").getDouble(0));
        rain = dd.getJSONArray("precipitation_probability_max").optInt(0);
        uv = (int) Math.round(dd.getJSONArray("uv_index_max").optDouble(0, 0));
        sunrise = dd.getJSONArray("sunrise").getString(0).substring(11, 16);
        sunset = dd.getJSONArray("sunset").getString(0).substring(11, 16);
        SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.US), out = new SimpleDateFormat("EEE d", locale());
        for (int i = 0; i < 7; i++) {
            String label = out.format(in.parse(dd.getJSONArray("time").getString(i + 1))).replace(".", "");
            days[i] = label.substring(0, 1).toUpperCase(locale()) + label.substring(1);
            dayKind[i] = ClimaArt.kind(dd.getJSONArray("weather_code").getInt(i + 1), true);
            dayMax[i] = (int) Math.round(dd.getJSONArray("temperature_2m_max").getDouble(i + 1));
            dayMin[i] = (int) Math.round(dd.getJSONArray("temperature_2m_min").getDouble(i + 1));
        }
        known = true;
    }

    /** Un tiempo inventado para la vista previa de la galeria. */
    static Datos sample() {
        Datos d = new Datos();
        d.known = true;
        d.code = 2;
        d.temp = 14;
        d.max = 16;
        d.min = 8;
        d.firstRain = "17:00";
        return d;
    }
}

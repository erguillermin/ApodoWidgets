package com.blackbearblan.widgets.w.hoy;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

/** Cuentas sobre los datos del tiempo: dia o noche, textos y horas. */
final class Sky {
    boolean night;
    String sunrise = "--:--", sunset = "--:--", length = "-";
    /** Parte recorrida del dia, o de la noche, de 0 a 1. */
    float progress;
    /** Proximo amanecer o anochecer, para cambiar la foto a su hora. */
    long next;

    private static long at(String local, int offset) throws ParseException {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.parse(local).getTime() - offset * 1000L;
    }

    static Sky of(JSONObject forecast, long now) {
        Sky s = new Sky();
        try {
            int offset = forecast.getInt("utc_offset_seconds");
            JSONObject daily = forecast.getJSONObject("daily");
            JSONArray up = daily.getJSONArray("sunrise"), down = daily.getJSONArray("sunset");
            int today = today(forecast, now);
            long rise = at(up.getString(today), offset), set = at(down.getString(today), offset);
            s.sunrise = up.getString(today).substring(11);
            s.sunset = down.getString(today).substring(11);
            long minutes = (set - rise) / 60000;
            s.length = minutes / 60 + " h " + minutes % 60 + " min";
            s.night = now < rise || now >= set;
            if (!s.night) {
                s.progress = (now - rise) / (float) (set - rise);
                s.next = set;
            } else if (now < rise) {
                long before = set - 86400000L;
                s.progress = (now - before) / (float) (rise - before);
                s.next = rise;
            } else {
                long after = today + 1 < up.length() ? at(up.getString(today + 1), offset) : rise + 86400000L;
                s.progress = (now - set) / (float) (after - set);
                s.next = after;
            }
            s.progress = Math.max(0, Math.min(1, s.progress));
        } catch (JSONException | ParseException e) {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            s.night = hour < 8 || hour >= 19;
        }
        return s;
    }

    /** Posicion de la fecha de hoy en los datos guardados. */
    static int today(JSONObject forecast, long now) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            String date = f.format(new Date(now + forecast.getInt("utc_offset_seconds") * 1000L));
            JSONArray days = forecast.getJSONObject("daily").getJSONArray("time");
            for (int i = 0; i < days.length(); i++)
                if (days.getString(i).equals(date)) return i;
        } catch (JSONException ignored) {}
        return 0;
    }

    /** A partir de aqui (km/h) se considera viento huracanado. */
    static final double GALE = 60, GUST = 90;

    /** Que paisaje toca: "" es despejado. */
    static String scene(int code, double wind, double gust) {
        if (code >= 96) return "hail";
        if (code >= 95) return "storm";
        if (code >= 71 && code <= 77 || code == 85 || code == 86) return "snow";
        if (wind >= GALE || gust >= GUST) return "wind";
        if (code == 56 || code == 57 || code == 66 || code == 67) return "sleet";
        if (code >= 51 && code <= 55) return "drizzle";
        if (code >= 61 && code <= 65 || code >= 80 && code <= 82) return "rain";
        if (code == 45 || code == 48) return "fog";
        if (code == 3) return "cloud";
        if (code == 1 || code == 2) return "part";
        return "";
    }

    static String phrase(String scene, int code, boolean night) {
        if (scene.equals("hail")) return com.blackbearblan.widgets.T.t("HAY\nGRANIZO");
        if (scene.equals("storm")) return com.blackbearblan.widgets.T.t("HAY\nTORMENTA");
        if (scene.equals("snow")) return com.blackbearblan.widgets.T.t("EST\u00c1\nNEVANDO");
        if (scene.equals("wind")) return com.blackbearblan.widgets.T.t("VIENTO\nHURACANADO");
        if (scene.equals("sleet")) return com.blackbearblan.widgets.T.t("LLUVIA\nHELADA");
        if (scene.equals("drizzle")) return com.blackbearblan.widgets.T.t("CAE\nLLOVIZNA");
        if (scene.equals("rain")) return com.blackbearblan.widgets.T.t("EST\u00c1\nLLOVIENDO");
        if (scene.equals("fog")) return com.blackbearblan.widgets.T.t("HAY\nNIEBLA");
        if (scene.equals("cloud")) return com.blackbearblan.widgets.T.t("MUY\nNUBLADO");
        if (scene.equals("part")) return com.blackbearblan.widgets.T.t("ALGO\nNUBLADO");
        return night ? com.blackbearblan.widgets.T.t("NOCHE\nDESPEJADA") : com.blackbearblan.widgets.T.t("CIELO\nDESPEJADO");
    }

    /** Indice europeo de calidad del aire. */
    static String air(int index) {
        if (index < 0) return com.blackbearblan.widgets.T.t("Sin datos");
        return index <= 20 ? com.blackbearblan.widgets.T.t("Buena") : index <= 40 ? com.blackbearblan.widgets.T.t("Aceptable") : index <= 60 ? com.blackbearblan.widgets.T.t("Moderada") : index <= 80 ? com.blackbearblan.widgets.T.t("Mala")
            : index <= 100 ? com.blackbearblan.widgets.T.t("Muy mala") : com.blackbearblan.widgets.T.t("P\u00e9sima");
    }
}

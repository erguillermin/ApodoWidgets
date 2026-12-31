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

    static String phrase(int code, boolean night) {
        if (code == 0) return night ? com.blackbearblan.widgets.T.t("NOCHE\nDESPEJADA") : com.blackbearblan.widgets.T.t("CIELO\nDESPEJADO");
        if (code <= 2) return com.blackbearblan.widgets.T.t("ALGO\nNUBLADO");
        if (code == 3) return com.blackbearblan.widgets.T.t("MUY\nNUBLADO");
        if (code <= 48) return com.blackbearblan.widgets.T.t("HAY\nNIEBLA");
        if (code <= 57) return com.blackbearblan.widgets.T.t("CAE\nLLOVIZNA");
        if (code <= 67 || code >= 80 && code <= 82) return com.blackbearblan.widgets.T.t("EST\u00c1\nLLOVIENDO");
        if (code <= 86) return com.blackbearblan.widgets.T.t("EST\u00c1\nNEVANDO");
        return com.blackbearblan.widgets.T.t("HAY\nTORMENTA");
    }

    /** Indice europeo de calidad del aire. */
    static String air(int index) {
        if (index < 0) return com.blackbearblan.widgets.T.t("Sin datos");
        return index <= 20 ? com.blackbearblan.widgets.T.t("Buena") : index <= 40 ? com.blackbearblan.widgets.T.t("Aceptable") : index <= 60 ? com.blackbearblan.widgets.T.t("Moderada") : index <= 80 ? com.blackbearblan.widgets.T.t("Mala")
            : index <= 100 ? com.blackbearblan.widgets.T.t("Muy mala") : com.blackbearblan.widgets.T.t("P\u00e9sima");
    }
}

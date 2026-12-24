package com.blackbearblan.widgets;

import java.io.*;
import java.net.*;
import org.json.JSONObject;

/** Tiempo actual y del dia en la ubicacion elegida; null si no hay ubicacion o internet. */
public final class Clima {
    public static JSONObject hoy() {
        try {
            HttpURLConnection h = (HttpURLConnection) new URL(Lugar.url("https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0"
                + "&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min"
                + "&hourly=temperature_2m&forecast_days=1&timezone=auto")).openConnection();
            h.setConnectTimeout(4000);
            h.setReadTimeout(4000);
            BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
            StringBuilder s = new StringBuilder();
            for (String line; (line = r.readLine()) != null; ) s.append(line);
            r.close();
            return new JSONObject(s.toString());
        } catch (Exception e) {
            return null;
        }
    }
}

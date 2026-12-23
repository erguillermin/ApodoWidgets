package com.blackbearblan.widgets;

import android.appwidget.*;
import android.content.*;
import java.util.Locale;

/** Ubicacion elegida en este telefono; la usan todos los widgets del tiempo. */
public final class Lugar {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("lugar", 0); }

    public static String city() {
        return prefs(WidgetApp.context).getString("city", "Elige ubicaci\u00f3n");
    }

    /** Pone en las consultas del tiempo las coordenadas de este telefono. */
    public static String url(String url) {
        if (!url.contains("open-meteo.com/v1/forecast")) return url;
        SharedPreferences p = prefs(WidgetApp.context);
        if (!p.contains("lat")) return "sin-ubicacion";
        String where = String.format(Locale.US, "latitude=%.3f&longitude=%.3f", p.getFloat("lat", 0), p.getFloat("lon", 0));
        return url.replaceAll("latitude=[^&]*&longitude=[^&]*", where).replaceAll("timezone=[^&]*", "timezone=auto");
    }

    static void save(Context c, double lat, double lon, String city) {
        prefs(c).edit().putFloat("lat", (float) lat).putFloat("lon", (float) lon).putString("city", city).apply();
        c.getSharedPreferences("curve", 0).edit().clear().apply();
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (AppWidgetProviderInfo info : m.getInstalledProviders()) {
            if (!info.provider.getPackageName().equals(c.getPackageName())) continue;
            int[] ids = m.getAppWidgetIds(info.provider);
            if (ids.length > 0)
                c.sendBroadcast(new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(info.provider)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
        }
    }
}

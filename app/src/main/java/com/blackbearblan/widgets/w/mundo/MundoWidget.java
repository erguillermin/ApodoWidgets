package com.blackbearblan.widgets.w.mundo;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;

/** Mundo Clima: el tiempo de tu zona en grande y dos ciudades que eliges. */
public class MundoWidget extends AppWidgetProvider {
    private static final String LOAD = "com.blackbearblan.widgets.w.mundo.LOAD";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("mundo", 0); }

    static Arte.Look look(Context c) {
        SharedPreferences p = prefs(c);
        Arte.Look l = new Arte.Look();
        l.back = p.getInt("back", l.back);
        l.opacity = p.getInt("opacity", l.opacity);
        l.text = p.getInt("text", l.text);
        l.icon = p.getInt("icon", l.icon);
        l.fahrenheit = p.getBoolean("f", false);
        return l;
    }

    static String name(Context c, int i) { return prefs(c).getString("name" + i, i == 1 ? "New York" : com.blackbearblan.widgets.T.t("S\u00eddney")); }

    /** Coordenadas del hueco: 0 es tu zona, 1 y 2 las ciudades elegidas. Vacio si no hay ubicacion. */
    private static String where(Context c, int i) {
        float lat, lon;
        if (i == 0) {
            SharedPreferences p = Lugar.prefs(c);
            if (!p.contains("lat")) return "";
            lat = p.getFloat("lat", 0);
            lon = p.getFloat("lon", 0);
        } else {
            lat = prefs(c).getFloat("lat" + i, i == 1 ? 40.713f : -33.868f);
            lon = prefs(c).getFloat("lon" + i, i == 1 ? -74.006f : 151.209f);
        }
        return String.format(Locale.US, "latitude=%.3f&longitude=%.3f", lat, lon);
    }

    private static boolean stale(Context c) {
        for (int i = 0; i < 3; i++)
            if (!where(c, i).equals(prefs(c).getString("where" + i, ""))) return true;
        return System.currentTimeMillis() - prefs(c).getLong("at", 0) > 15 * 60000L;
    }

    private static Arte.Place place(Context c, int i) {
        Arte.Place place = new Arte.Place();
        place.name = i == 0 ? (where(c, 0).isEmpty() ? com.blackbearblan.widgets.T.t("Sin ubicaci\u00f3n") : Lugar.city()) : name(c, i);
        if (i == 0 && where(c, 0).isEmpty()) place.state = com.blackbearblan.widgets.T.t("Toca para elegirla");
        // los datos de otra ciudad no se muestran
        if (where(c, i).equals(prefs(c).getString("where" + i, "")) && !where(c, i).isEmpty()) {
            try {
                place.read(new JSONObject(prefs(c).getString("data" + i, "")));
            } catch (JSONException ignored) {}
        }
        if (i == 0) {
            long at = prefs(c).getLong("at", 0);
            if (at > 0 && !Double.isNaN(place.temp)) place.time = DateFormat.getTimeFormat(c).format(new Date(at));
            String air = prefs(c).getString("air", "");
            if (!air.isEmpty() && !Double.isNaN(place.temp)) place.air = air;
        }
        return place;
    }

    /** Un trozo del widget, con el ancho y alto en pixeles que se piden; part: 0 grande, 1 y 2 ciudades, 3 boton. */
    private static Bitmap piece(Context c, int part, int width, int height, float scale) {
        Bitmap out = Bitmap.createBitmap(Math.max(1, width), Math.max(1, height), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        float high = part == 0 ? Arte.BIG : part == 3 ? Arte.BUTTON : Arte.SMALL;
        canvas.translate((width - Arte.WIDE * scale) / 2, (height - high * scale) / 2);
        canvas.scale(scale, scale);
        Arte.Look l = look(c);
        if (part == 0) Arte.big(canvas, l, place(c, 0));
        else if (part == 3) Arte.button(canvas, l);
        else Arte.small(canvas, l, place(c, part));
        return out;
    }

    /** El widget entero en una imagen, para el menu y los ajustes. */
    public static Bitmap picture(Context c, int width) {
        float scale = width / Arte.WIDE;
        Bitmap out = Bitmap.createBitmap(width, Math.round(Arte.HIGH * scale), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.scale(scale, scale);
        Arte.Look l = look(c);
        Arte.big(canvas, l, place(c, 0));
        canvas.translate(0, Arte.BIG + Arte.GAP);
        Arte.small(canvas, l, place(c, 1));
        canvas.translate(0, Arte.SMALL + Arte.GAP);
        Arte.small(canvas, l, place(c, 2));
        canvas.translate(0, Arte.SMALL);
        Arte.button(canvas, l);
        return out;
    }

    static void redraw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, MundoWidget.class))) draw(c, m, id);
    }

    private static PendingIntent settings(Context c, int code, Class<?> screen) {
        return PendingIntent.getActivity(c, code, new Intent(c, screen).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void draw(Context c, AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (w <= 0) w = 320;
        if (h <= 0) h = 520;
        // tope de resolucion para que las cuatro imagenes quepan en el envio al escritorio
        float d = Math.min(c.getResources().getDisplayMetrics().density, 2f);
        int width = Math.round(w * d), height = Math.round(h * d);
        float scale = Math.min(width / Arte.WIDE, height / Arte.HIGH);
        width = Math.round(Arte.WIDE * scale);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.mundo_widget);
        int[] views = {R.id.mundo_big, R.id.mundo_one, R.id.mundo_two, R.id.mundo_more};
        float[] highs = {Arte.BIG + Arte.GAP, Arte.SMALL + Arte.GAP, Arte.SMALL, Arte.BUTTON};
        for (int i = 0; i < 4; i++)
            v.setImageViewBitmap(views[i], piece(c, i, width, Math.round(highs[i] * scale), scale));
        v.setOnClickPendingIntent(R.id.mundo_big, where(c, 0).isEmpty() ? settings(c, 801, LugarActivity.class)
            : PendingIntent.getBroadcast(c, 802, new Intent(c, MundoWidget.class).setAction(LOAD),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        PendingIntent mine = settings(c, 803, MundoAjustes.class);
        v.setOnClickPendingIntent(R.id.mundo_one, mine);
        v.setOnClickPendingIntent(R.id.mundo_two, mine);
        v.setOnClickPendingIntent(R.id.mundo_more, mine);
        com.blackbearblan.widgets.Pro.update(m, id, v);
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) draw(c, m, id);
        if (stale(c)) later(c);
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        draw(c, m, id);
    }

    @Override public void onReceive(Context c, Intent intent) {
        if (!LOAD.equals(intent.getAction())) {
            super.onReceive(c, intent);
            return;
        }
        redraw(c);
        later(c);
    }

    private boolean loading;

    private void later(Context context) {
        if (loading) return;
        loading = true;
        final Context c = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    load(c);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    /** Pide el tiempo de los tres sitios y repinta. Fuera del hilo principal. */
    static void load(Context c) {
        SharedPreferences.Editor edit = prefs(c).edit();
        boolean any = false;
        for (int i = 0; i < 3; i++) {
            String here = where(c, i);
            if (here.isEmpty()) continue;
            String data = get("https://api.open-meteo.com/v1/forecast?" + here
                + "&current=temperature_2m,weather_code,is_day,relative_humidity_2m,wind_speed_10m,visibility"
                + "&daily=temperature_2m_min&forecast_days=1&timezone=auto");
            if (data == null) continue;
            any = true;
            edit.putString("data" + i, data).putString("where" + i, here);
            if (i == 0) {
                String air = get("https://air-quality-api.open-meteo.com/v1/air-quality?" + here + "&current=european_aqi");
                try {
                    edit.putString("air", String.valueOf(new JSONObject(air).getJSONObject("current").getInt("european_aqi")));
                } catch (Exception e) {
                    edit.remove("air");
                }
            }
        }
        if (any) edit.putLong("at", System.currentTimeMillis()).apply();
        redraw(c);
    }

    static String get(String address) {
        try {
            HttpURLConnection http = (HttpURLConnection) new URL(address).openConnection();
            http.setConnectTimeout(2500);
            http.setReadTimeout(2500);
            if (http.getResponseCode() != 200) return null;
            InputStream in = http.getInputStream();
            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
                return out.toString("UTF-8");
            } finally {
                in.close();
            }
        } catch (IOException e) {
            return null;
        }
    }
}

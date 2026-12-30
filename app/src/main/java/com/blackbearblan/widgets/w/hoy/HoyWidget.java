package com.blackbearblan.widgets.w.hoy;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;

/** El tiempo de hoy sobre un paisaje que cambia entre el dia y la noche. */
public class HoyWidget extends AppWidgetProvider {
    private static final String LOAD = "com.blackbearblan.widgets.w.hoy.LOAD";

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("hoy", 0); }

    private static String where(Context c) {
        SharedPreferences p = Lugar.prefs(c);
        return p.contains("lat") ? String.format(Locale.US, "latitude=%.3f&longitude=%.3f", p.getFloat("lat", 0), p.getFloat("lon", 0)) : "";
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) draw(c, m, id);
        boolean moved = !where(c).equals(prefs(c).getString("where", ""));
        if (!where(c).isEmpty() && (moved || System.currentTimeMillis() - prefs(c).getLong("at", 0) > 15 * 60000L)) load(c);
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
        if (!where(c).isEmpty()) load(c);
    }

    private void redraw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, HoyWidget.class))) draw(c, m, id);
    }

    private boolean loading;

    private void load(Context context) {
        if (loading) return;
        loading = true;
        final Context c = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    String here = where(c);
                    String forecast = get("https://api.open-meteo.com/v1/forecast?" + here
                        + "&current=temperature_2m,weather_code,pressure_msl,wind_speed_10m,wind_gusts_10m"
                        + "&daily=sunrise,sunset,temperature_2m_min,temperature_2m_max&forecast_days=2&timezone=auto");
                    if (forecast != null) {
                        SharedPreferences.Editor edit = prefs(c).edit();
                        String air = get("https://air-quality-api.open-meteo.com/v1/air-quality?" + here + "&current=european_aqi");
                        if (air != null) edit.putString("air", air);
                        else if (!here.equals(prefs(c).getString("where", ""))) edit.remove("air");
                        edit.putString("forecast", forecast).putString("where", here).putLong("at", System.currentTimeMillis()).apply();
                        redraw(c);
                    }
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    private static String get(String address) {
        try {
            HttpURLConnection http = (HttpURLConnection) new URL(address).openConnection();
            http.setConnectTimeout(4000);
            http.setReadTimeout(4000);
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

    private static PendingIntent screen(Context c, int code, Intent intent) {
        return PendingIntent.getActivity(c, code, intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent reload(Context c, int code) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, HoyWidget.class).setAction(LOAD),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void draw(Context c, AppWidgetManager m, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ho_widget);
        float d = Math.min(c.getResources().getDisplayMetrics().density, 2.75f);
        Bundle options = m.getAppWidgetOptions(id);
        int width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (width <= 0) width = 320;
        if (height <= 0) height = 530;
        boolean bar = height >= 470, now = height >= 400;
        v.setViewVisibility(R.id.ho_bar, bar ? View.VISIBLE : View.GONE);
        v.setViewVisibility(R.id.ho_now, now ? View.VISIBLE : View.GONE);
        int header = height - 52 - 134 - (now ? 100 : 0) - (bar ? 44 : 0);
        v.setViewVisibility(R.id.ho_phrase, header >= 175 ? View.VISIBLE : View.GONE);

        JSONObject forecast = null;
        // los datos de otra ciudad no se muestran
        if (where(c).equals(prefs(c).getString("where", "")) && !where(c).isEmpty()) {
            try {
                forecast = new JSONObject(prefs(c).getString("forecast", ""));
            } catch (JSONException ignored) {}
        }
        long time = System.currentTimeMillis();
        Sky sky = Sky.of(forecast == null ? new JSONObject() : forecast, time);

        String temp = "--", phrase = com.blackbearblan.widgets.T.t("CARGANDO\nEL TIEMPO"), min = "-", max = "-", pressure = "-", wind = "-";
        int index = -1;
        String scene = "";
        if (forecast != null) {
            try {
                JSONObject current = forecast.getJSONObject("current"), daily = forecast.getJSONObject("daily");
                int today = Sky.today(forecast, time);
                temp = Math.round(current.getDouble("temperature_2m")) + "\u00b0";
                int code = current.getInt("weather_code");
                scene = Sky.scene(code, current.optDouble("wind_speed_10m", 0), current.optDouble("wind_gusts_10m", 0));
                phrase = Sky.phrase(scene, code, sky.night);
                min = Math.round(daily.getJSONArray("temperature_2m_min").getDouble(today)) + "\u00b0";
                max = Math.round(daily.getJSONArray("temperature_2m_max").getDouble(today)) + "\u00b0";
                pressure = Math.round(current.getDouble("pressure_msl")) + " hPa";
                wind = Math.round(current.getDouble("wind_speed_10m")) + " km/h";
                index = new JSONObject(prefs(c).getString("air", "")).getJSONObject("current").getInt("european_aqi");
            } catch (JSONException ignored) {}
        } else if (where(c).isEmpty()) phrase = com.blackbearblan.widgets.T.t("ELIGE TU\nCIUDAD");

        v.setImageViewBitmap(R.id.ho_photo, photo(c, picture(scene, sky.night), (int) (width * d), (int) (Math.max(120, header) * d), d));
        v.setTextViewText(R.id.ho_city, where(c).isEmpty() ? com.blackbearblan.widgets.T.t("SIN UBICACI\u00d3N") : Lugar.city().toUpperCase(com.blackbearblan.widgets.T.locale()));
        v.setTextViewText(R.id.ho_temp, temp);
        v.setTextViewText(R.id.ho_phrase, phrase);
        v.setTextViewText(R.id.ho_rise, sky.sunrise);
        v.setTextViewText(R.id.ho_set, sky.sunset);
        v.setTextViewText(R.id.ho_min, min);
        v.setTextViewText(R.id.ho_pressure, pressure);
        v.setTextViewText(R.id.ho_wind, wind);
        v.setImageViewBitmap(R.id.ho_sun, com.blackbearblan.widgets.Tinta.b(c, HoyWidget.class, ring(sky, d)));
        v.setTextViewText(R.id.ho_air, Sky.air(index));
        v.setTextViewText(R.id.ho_max, com.blackbearblan.widgets.T.t("M\u00e1xima de hoy ") + max);
        v.setImageViewBitmap(R.id.ho_gauge, com.blackbearblan.widgets.Tinta.b(c, HoyWidget.class, gauge(index, d)));

        v.setOnClickPendingIntent(R.id.ho_city, screen(c, 401, new Intent(c, LugarActivity.class)));
        v.setOnClickPendingIntent(R.id.ho_today, reload(c, 411));
        Style.u(m, id, v);

        // la foto cambia a la hora del amanecer y del anochecer
        if (sky.next > time)
            ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).set(AlarmManager.RTC, sky.next + 60000, reload(c, 412));
    }

    /** La imagen de cada tiempo, de dia y de noche. */
    private static int picture(String scene, boolean night) {
        switch (scene) {
            case "part": return night ? R.drawable.ho_part_night : R.drawable.ho_part_day;
            case "cloud": return night ? R.drawable.ho_cloud_night : R.drawable.ho_cloud_day;
            case "fog": return night ? R.drawable.ho_fog_night : R.drawable.ho_fog_day;
            case "drizzle": return night ? R.drawable.ho_drizzle_night : R.drawable.ho_drizzle_day;
            case "rain": return night ? R.drawable.ho_rain_night : R.drawable.ho_rain_day;
            case "sleet": return night ? R.drawable.ho_sleet_night : R.drawable.ho_sleet_day;
            case "snow": return night ? R.drawable.ho_snow_night : R.drawable.ho_snow_day;
            case "storm": return night ? R.drawable.ho_storm_night : R.drawable.ho_storm_day;
            case "hail": return night ? R.drawable.ho_hail_night : R.drawable.ho_hail_day;
            case "wind": return night ? R.drawable.ho_wind_night : R.drawable.ho_wind_day;
            default: return night ? R.drawable.ho_night : R.drawable.ho_day;
        }
    }

    private static Bitmap photo(Context c, int image, int width, int height, float d) {
        Bitmap source = BitmapFactory.decodeResource(c.getResources(), image);
        Bitmap out = Bitmap.createBitmap(Math.max(1, width), Math.max(1, height), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Path round = new Path();
        float r = 28 * d;
        round.addRoundRect(new RectF(0, 0, width, height), new float[] {r, r, r, r, 44 * d, 44 * d, 44 * d, 44 * d}, Path.Direction.CW);
        canvas.clipPath(round);
        // se ajusta al ancho sin deformar, conservando el fundido de abajo
        float scale = Math.max(width / (float) source.getWidth(), height / (float) source.getHeight());
        float w = source.getWidth() * scale, h = source.getHeight() * scale;
        canvas.drawBitmap(source, null, new RectF((width - w) / 2, height - h, (width + w) / 2, height),
            new Paint(Paint.FILTER_BITMAP_FLAG));
        // por debajo de la frase la foto se va haciendo transparente
        Paint fade = new Paint();
        fade.setShader(new LinearGradient(0, height * .78f, 0, height, 0xFFFFFFFF, 0x26FFFFFF, Shader.TileMode.CLAMP));
        fade.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        canvas.drawRect(0, 0, width, height, fade);
        return out;
    }

    private static Paint stroke(int color, float width) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        return p;
    }

    private static Paint text(int color, float size) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        return p;
    }

    /** Aro con lo que va recorrido del dia o de la noche. */
    private static Bitmap ring(Sky sky, float d) {
        Bitmap out = Bitmap.createBitmap((int) (84 * d), (int) (84 * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        RectF box = new RectF(5 * d, 5 * d, 79 * d, 79 * d);
        canvas.drawOval(box, stroke(0x3324D3EA, 2 * d));
        canvas.drawArc(box, -90, 360 * sky.progress, false, stroke(0xFF24D3EA, 4 * d));
        canvas.drawText(sky.length.equals("-") ? "-" : Math.round(sky.progress * 100) + "%", 42 * d, 44 * d, text(0xFFF2F4F5, 18 * d));
        canvas.drawText(sky.night ? com.blackbearblan.widgets.T.t("de la noche") : com.blackbearblan.widgets.T.t("del d\u00eda"), 42 * d, 58 * d, text(0xFF8D949A, 9 * d));
        return out;
    }

    /** Circulo que se llena segun la contaminacion. */
    private static Bitmap gauge(int index, float d) {
        Bitmap out = Bitmap.createBitmap((int) (68 * d), (int) (68 * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawCircle(34 * d, 34 * d, 31 * d, stroke(0xFF565C61, 3 * d));
        if (index >= 0) {
            canvas.save();
            Path circle = new Path();
            circle.addCircle(34 * d, 34 * d, 27 * d, Path.Direction.CW);
            canvas.clipPath(circle);
            Paint fill = new Paint();
            fill.setColor(0xFF00CFE8);
            float level = Math.max(.18f, Math.min(1, index / 100f));
            canvas.drawRect(0, (61 - 54 * level) * d, 68 * d, 68 * d, fill);
            canvas.restore();
        }
        Paint number = text(0xFFFFFFFF, 26 * d);
        number.setShadowLayer(3 * d, 0, 0, 0x99000000);
        canvas.drawText(index < 0 ? "-" : String.valueOf(index), 34 * d, 43 * d, number);
        return out;
    }
}

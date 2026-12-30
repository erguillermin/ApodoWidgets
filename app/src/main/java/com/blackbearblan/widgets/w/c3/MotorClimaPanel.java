package com.blackbearblan.widgets.w.c3;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.Style;
import com.blackbearblan.widgets.T;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.Locale;

/** Datos, grafica y pintado del widget de tres paneles. */
public final class MotorClimaPanel {
    private static final String API = "https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0&current=temperature_2m,surface_pressure&hourly=temperature_2m&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1";
    static final String PREFS = "clima_tres_paneles_prefs";
    static final int[] COLORS = {0xFF34D399, 0xFF4A9DFF, 0xFFFF7A3D};

    private MotorClimaPanel() {}

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, 0); }

    /** Descarga; hay que llamarlo fuera del hilo principal. */
    static void load(Context c) {
        try {
            HttpURLConnection http = (HttpURLConnection) new URL(Lugar.url(API)).openConnection();
            http.setConnectTimeout(6000);
            http.setReadTimeout(8000);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = http.getInputStream()) {
                byte[] buffer = new byte[4096];
                for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            } finally {
                http.disconnect();
            }
            JSONObject all = new JSONObject(out.toString("UTF-8"));
            JSONObject now = all.getJSONObject("current"), daily = all.getJSONObject("daily");
            JSONArray hours = all.getJSONObject("hourly").getJSONArray("temperature_2m");
            StringBuilder list = new StringBuilder();
            for (int i = 0; i < 24 && i < hours.length(); i++) list.append(i == 0 ? "" : ",").append(hours.getDouble(i));
            prefs(c).edit()
                .putInt("temp_now", (int) Math.round(now.getDouble("temperature_2m")))
                .putInt("presion_hpa", (int) Math.round(now.getDouble("surface_pressure")))
                .putInt("temp_min", (int) Math.round(daily.getJSONArray("temperature_2m_min").getDouble(0)))
                .putInt("temp_max", (int) Math.round(daily.getJSONArray("temperature_2m_max").getDouble(0)))
                .putString("hours", list.toString())
                .apply();
        } catch (Exception ignored) {
            // sin datos nuevos se queda lo ultimo que se vio
        }
    }

    static void draw(Context c, boolean fresh) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, ClimaVerdeWidget.class));
        SharedPreferences p = prefs(c);
        int line = Math.max(0, Math.min(2, p.getInt("linea", 0)));
        float[] hours = hours(p.getString("hours", ""));
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int selected = p.getInt("sel", -1);
        if (selected < 0 || selected > 7) selected = hour / 3;
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.c3_widget_clima_verde);
            v.setTextViewText(R.id.panel_txt_titulo, Lugar.city());
            v.setTextViewText(R.id.panel_txt_estado, fresh ? T.t("Actualizado") : "");
            v.setTextViewText(R.id.panel_txt_temp_grande, p.contains("temp_now") ? p.getInt("temp_now", 0) + "\u00b0" : "--\u00b0");
            v.setTextViewText(R.id.panel_txt_subtitulo, p.contains("temp_min")
                ? T.t("Rango ") + p.getInt("temp_min", 0) + "\u00b0 \u2013 " + p.getInt("temp_max", 0) + "\u00b0" : "");
            v.setTextViewText(R.id.panel_txt_min_valor, p.contains("temp_min") ? p.getInt("temp_min", 0) + "\u00b0" : "--");
            v.setTextViewText(R.id.panel_txt_presion_valor, p.contains("presion_hpa") ? p.getInt("presion_hpa", 0) + " hPa" : "--");

            Bundle size = m.getAppWidgetOptions(id);
            int wide = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0), high = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide <= 0) wide = 330;
            if (high <= 0) high = 420;
            v.setImageViewBitmap(R.id.panel_img_curva, com.blackbearblan.widgets.Tinta.b(c, ClimaVerdeWidget.class, chart((wide - 32) * 2, Math.max(120, high - 200) * 2, hours, selected, COLORS[line])));

            int[] dots = {R.id.panel_color_verde, R.id.panel_color_azul, R.id.panel_color_naranja};
            int[] off = {R.drawable.c3_punto_verde, R.drawable.c3_punto_azul, R.drawable.c3_punto_naranja};
            int[] on = {R.drawable.c3_punto_verde_on, R.drawable.c3_punto_azul_on, R.drawable.c3_punto_naranja_on};
            for (int i = 0; i < 3; i++) {
                v.setImageViewResource(dots[i], i == line ? on[i] : off[i]);
                v.setOnClickPendingIntent(dots[i], tap(c, "linea", i, 40 + i));
            }
            v.setOnClickPendingIntent(R.id.panel_antes, tap(c, "sel", (selected + 7) % 8, 50));
            v.setOnClickPendingIntent(R.id.panel_despues, tap(c, "sel", (selected + 1) % 8, 51));
            v.setOnClickPendingIntent(R.id.panel_raiz, tap(c, "nada", 0, 52));
            Style.u(m, id, v);
        }
    }

    private static PendingIntent tap(Context c, String what, int value, int code) {
        Intent i = new Intent(c, ClimaVerdeWidget.class).setAction(ClimaVerdeWidget.ACTION_REFRESH).putExtra("que", what).putExtra("valor", value);
        return PendingIntent.getBroadcast(c, 61000 + code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static float[] hours(String list) {
        String[] parts = list.split(",");
        if (parts.length < 24) return null;
        float[] out = new float[24];
        try {
            for (int i = 0; i < 24; i++) out[i] = Float.parseFloat(parts[i].trim());
        } catch (NumberFormatException e) {
            return null;
        }
        return out;
    }

    /** Ejemplo para el menu de la app. */
    public static Bitmap sample() {
        float[] day = {8, 7, 6, 4, 4, 3, 3, 4, 5, 7, 9, 10, 11, 12, 14, 15, 15, 14, 13, 11, 10, 8, 8, 8};
        return chart(600, 320, day, 5, COLORS[0]);
    }

    private static int alpha(int color, int a) { return color & 0xFFFFFF | a << 24; }

    /** Las horas de hoy de tres en tres: rejilla, relleno, linea de color y punto elegido. Medidas al doble. */
    static Bitmap chart(int width, int height, float[] day, int selected, int color) {
        Bitmap b = Bitmap.createBitmap(Math.max(200, width), Math.max(160, height), Bitmap.Config.ARGB_8888);
        float w = b.getWidth(), h = b.getHeight();
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFFCBD5E1);
        p.setTextSize(22);
        if (day == null) {
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(T.t("Cargando las horas..."), w / 2, h / 2, p);
            return b;
        }
        float low = 99, top = -99;
        for (int i = 0; i < 8; i++) {
            low = Math.min(low, day[i * 3]);
            top = Math.max(top, day[i * 3]);
        }
        if (top - low < 3) top = low + 3;
        float left = 30, right = w - 62, ceiling = 24, floor = h - 98;
        Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
        grid.setStyle(Paint.Style.STROKE);
        grid.setStrokeWidth(1.6f);
        grid.setColor(0x30FFFFFF);
        grid.setPathEffect(new DashPathEffect(new float[] {8, 10}, 0));
        for (int i = 0; i < 4; i++) {
            float y = ceiling + (floor - ceiling) * i / 3f;
            c.drawLine(left, y, right + 6, y, grid);
            c.drawText(Math.round(top - (top - low) * i / 3f) + "\u00b0", right + 18, y + 8, p);
        }
        float[] x = new float[8], y = new float[8];
        for (int i = 0; i < 8; i++) {
            x[i] = left + (right - left) * i / 7f;
            y[i] = floor - (floor - ceiling) * (day[i * 3] - low) / (top - low);
        }
        Path line = new Path();
        line.moveTo(x[0], y[0]);
        for (int i = 0; i < 7; i++) {
            int a = Math.max(0, i - 1), d = Math.min(7, i + 2);
            line.cubicTo(x[i] + (x[i + 1] - x[a]) / 6, y[i] + (y[i + 1] - y[a]) / 6,
                x[i + 1] - (x[d] - x[i]) / 6, y[i + 1] - (y[d] - y[i]) / 6, x[i + 1], y[i + 1]);
        }
        Path under = new Path(line);
        under.lineTo(x[7], floor);
        under.lineTo(x[0], floor);
        under.close();
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(0, ceiling, 0, floor, alpha(color, 0x80), alpha(color, 0), Shader.TileMode.CLAMP));
        c.drawPath(under, p);
        p.setShader(null);
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeWidth(7);
        stroke.setColor(color);
        c.drawPath(line, stroke);
        int s = Math.max(0, Math.min(7, selected));
        c.drawLine(x[s], y[s], x[s], floor, grid);
        p.setColor(alpha(color, 0x44));
        c.drawCircle(x[s], y[s], 24, p);
        p.setColor(alpha(color, 0x99));
        c.drawCircle(x[s], y[s], 14, p);
        p.setColor(0xFFFFFFFF);
        c.drawCircle(x[s], y[s], 7, p);
        // las horas, con la elegida en un circulo blanco
        p.setTextAlign(Paint.Align.CENTER);
        float labels = h - 62, size = Math.min(19, (right - left) / 7f / 3.1f);
        for (int i = 0; i < 8; i++) {
            float at = left + (right + 24 - left) * i / 7f;
            if (i == s) {
                p.setColor(0xFFFFFFFF);
                c.drawCircle(at, labels, size * 1.55f, p);
            }
            p.setColor(i == s ? 0xFF18191E : 0xFFF1F5F9);
            p.setTextSize(size);
            c.drawText(String.format(Locale.US, "%02d:00", i * 3), at, labels + size * .36f, p);
        }
        p.setColor(0xFFF8FAFC);
        p.setTextSize(22);
        c.drawText(String.format(Locale.US, "<   %02d:00 \u00b7 %.1f\u00b0C   >", s * 3, day[s * 3]), w / 2, h - 8, p);
        return b;
    }
}

package com.blackbearblan.widgets.w.c3;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.widget.RemoteViews;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class MotorClimaPanel {
    private static final String API_URL = "https://api.open-meteo.com/v1/forecast?latitude=40.382&longitude=-3.720&current=temperature_2m,surface_pressure&hourly=temperature_2m&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FMadrid&forecast_days=1";
    private static final String PREFS = "clima_tres_paneles_prefs";

    public static void actualizar(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr, final Class<?> cls, final String str, final int i, final String str2, final int i2) {
        if (iArr != null && iArr.length != 0) {
            pintar(context, appWidgetManager, iArr, cls, str, i, str2, i2, false);
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.c3.MotorClimaPanel.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        String descargar = MotorClimaPanel.descargar(MotorClimaPanel.API_URL);
                        Double extraerNumero = MotorClimaPanel.extraerNumero(descargar, "\"current\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        if (extraerNumero == null) {
                            extraerNumero = MotorClimaPanel.extraerNumero(descargar, "\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        }
                        Double extraerNumero2 = MotorClimaPanel.extraerNumero(descargar, "\"surface_pressure\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero3 = MotorClimaPanel.extraerNumero(descargar, "\"temperature_2m_min\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero4 = MotorClimaPanel.extraerNumero(descargar, "\"temperature_2m_max\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        if (extraerNumero != null) {
                            int round = Math.round(extraerNumero.floatValue());
                            int round2 = extraerNumero3 != null ? Math.round(extraerNumero3.floatValue()) : round - 5;
                            int round3 = extraerNumero4 != null ? Math.round(extraerNumero4.floatValue()) : round + 4;
                            int i3 = round3 <= round2 ? round2 + 6 : round3;
                            int round4 = extraerNumero2 != null ? Math.round(extraerNumero2.floatValue()) : 1018;
                            SharedPreferences.Editor edit = context.getSharedPreferences(MotorClimaPanel.PREFS, 0).edit();
                            edit.putInt("temp_now", round);
                            edit.putInt("temp_min", round2);
                            edit.putInt("temp_max", i3);
                            edit.putInt("presion_hpa", round4);
                            Matcher hours = Pattern.compile("\"hourly\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(descargar);
                            if (hours.find()) edit.putString("hours", hours.group(1));
                            Double offset = MotorClimaPanel.extraerNumero(descargar, "\"utc_offset_seconds\"\\s*:\\s*(-?\\d+)");
                            if (offset != null) edit.putInt("offset", offset.intValue());
                            edit.apply();
                        }
                    } catch (Exception e) {
                    }
                    Handler handler = new Handler(Looper.getMainLooper());
                    final Context context2 = context;
                    final AppWidgetManager appWidgetManager2 = appWidgetManager;
                    final int[] iArr2 = iArr;
                    final Class cls2 = cls;
                    final String str3 = str;
                    final int i4 = i;
                    final String str4 = str2;
                    final int i5 = i2;
                    handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.c3.MotorClimaPanel.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MotorClimaPanel.pintar(context2, appWidgetManager2, iArr2, cls2, str3, i4, str4, i5, true);
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintar(Context context, AppWidgetManager appWidgetManager, int[] iArr, Class<?> cls, String str, int i, String str2, int i2, boolean z) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i3 = sharedPreferences.getInt("temp_now", 11);
        int i4 = sharedPreferences.getInt("temp_min", 4);
        int i5 = sharedPreferences.getInt("temp_max", 14);
        int i6 = i5 <= i4 ? i4 + 6 : i5;
        int i7 = sharedPreferences.getInt("presion_hpa", 1018);
        float[] hours = hours(sharedPreferences.getString("hours", ""));
        int offset = sharedPreferences.getInt("offset", java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 1000);
        float now = ((System.currentTimeMillis() / 1000 + offset) % 86400) / 3600f;
        for (int i8 : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), i);
            remoteViews.setTextViewText(R.id.panel_txt_titulo, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            remoteViews.setTextViewText(R.id.panel_txt_estado, z ? com.blackbearblan.widgets.T.t("Actualizado") : "Sync...");
            remoteViews.setTextViewText(R.id.panel_txt_temp_grande, String.valueOf(i3) + "°");
            remoteViews.setTextViewText(R.id.panel_txt_subtitulo, com.blackbearblan.widgets.T.t("Rango ") + i4 + "° – " + i6 + "°");
            android.os.Bundle size = appWidgetManager.getAppWidgetOptions(i8);
            int wide = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0), high = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide <= 0) wide = 300;
            if (high <= 0) high = 270;
            int room = Math.max(60, high - 170);
            remoteViews.setImageViewBitmap(R.id.panel_img_curva,
                curve((wide - 32) * 2, room * 2, hours, hours == null ? -1 : now, str2));
            remoteViews.setTextViewText(R.id.panel_txt_min_valor, String.valueOf(i4) + "°");
            remoteViews.setTextViewText(R.id.panel_txt_presion_valor, String.valueOf(i7) + " hPa");
            Intent intent = new Intent(context, cls);
            intent.setAction(str);
            remoteViews.setOnClickPendingIntent(R.id.panel_raiz, PendingIntent.getBroadcast(context, (i8 * 100) + i2, intent, 201326592));
            com.blackbearblan.widgets.Style.u(appWidgetManager, i8, remoteViews);
        }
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

    /** Punto de control de la curva suave antes (-1) o despues (1) de la hora i. */
    private static float control(float[] y, int i, int side) {
        return y[i] + side * (y[Math.min(23, i + 1)] - y[Math.max(0, i - 1)]) / 6;
    }

    /** Ejemplo para el menu de la app. */
    public static Bitmap sample() {
        float[] day = {6, 5, 5, 4, 4, 4, 5, 6, 8, 9, 11, 12, 13, 14, 14, 13, 12, 11, 10, 9, 8, 8, 7, 7};
        return curve(520, 190, day, 11, "#F59E0B");
    }

    /** La temperatura hora a hora de hoy, con un punto en la hora actual; now va de 0 a 24. */
    static Bitmap curve(int width, int height, float[] temps, float now, String color) {
        Bitmap bitmap = Bitmap.createBitmap(Math.max(100, width), Math.max(100, height), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        width = bitmap.getWidth();
        height = bitmap.getHeight();
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(Color.parseColor("#CBD5E1"));
        text.setTextSize(20);
        if (temps == null) {
            canvas.drawText(com.blackbearblan.widgets.T.t("Cargando las horas..."), 20, height / 2, text);
            return bitmap;
        }
        float low = temps[0], top = temps[0];
        for (float t : temps) {
            low = Math.min(low, t);
            top = Math.max(top, t);
        }
        if (top - low < 4) top = low + 4;
        float left = 26, right = width - 26, ceiling = 40, floor = height - 32;
        Path path = new Path();
        float[] x = new float[24], y = new float[24];
        for (int i = 0; i < 24; i++) {
            x[i] = left + (right - left) * i / 23f;
            y[i] = floor - (floor - ceiling) * (temps[i] - low) / (top - low);
        }
        path.moveTo(x[0], y[0]);
        for (int i = 1; i < 24; i++) {
            float third = (x[i] - x[i - 1]) / 3;
            path.cubicTo(x[i - 1] + third, control(y, i - 1, 1), x[i] - third, control(y, i, -1), x[i], y[i]);
        }
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeWidth(5);
        line.setColor(Color.parseColor("#475569"));
        canvas.drawPath(path, line);
        for (int h = 0; h <= 18; h += 6) canvas.drawText(h + " h", x[h] - (h == 0 ? 8 : 16), height - 6, text);
        canvas.drawText("23 h", x[23] - 30, height - 6, text);
        if (now < 0) return bitmap;
        float at = Math.min(23, now);
        int i = Math.min(22, (int) at);
        float part = at - i, rest = 1 - part;
        float px = x[i] + (x[i + 1] - x[i]) * part;
        // el punto va exactamente sobre la curva
        float py = rest * rest * rest * y[i] + 3 * rest * rest * part * control(y, i, 1)
            + 3 * rest * part * part * control(y, i + 1, -1) + part * part * part * y[i + 1];
        // lo que ya ha pasado del dia, en color
        canvas.save();
        Path done = new Path();
        done.addRect(new android.graphics.RectF(0, 0, px, height), Path.Direction.CW);
        canvas.clipPath(done);
        line.setStrokeWidth(6);
        line.setColor(Color.parseColor(color));
        canvas.drawPath(path, line);
        canvas.restore();
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(-1);
        canvas.drawCircle(px, py, 11, dot);
        dot.setColor(Color.parseColor(color));
        canvas.drawCircle(px, py, 6, dot);
        String label = Math.round(temps[i] + (temps[i + 1] - temps[i]) * part) + "\u00b0";
        text.setColor(-1);
        text.setTextSize(26);
        float half = text.measureText(label) / 2;
        canvas.drawText(label, Math.max(2, Math.min(width - 2 - half * 2, px - half)), py - 17, text);
        return bitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Double extraerNumero(String str, String str2) {
        if (str == null) {
            return null;
        }
        Matcher matcher = Pattern.compile(str2).matcher(str);
        if (!matcher.find()) {
            return null;
        }
        try {
            return Double.valueOf(Double.parseDouble(matcher.group(1)));
        } catch (Exception e) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String descargar(String str) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(str)).openConnection();
        httpURLConnection.setConnectTimeout(10000);
        httpURLConnection.setReadTimeout(12000);
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)");
        InputStream inputStream = httpURLConnection.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (true) {
            int read = inputStream.read(bArr);
            if (read != -1) {
                byteArrayOutputStream.write(bArr, 0, read);
            } else {
                inputStream.close();
                httpURLConnection.disconnect();
                return byteArrayOutputStream.toString("UTF-8");
            }
        }
    }
}

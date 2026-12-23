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
import android.graphics.PathMeasure;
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
    private static final String API_URL = "https://api.open-meteo.com/v1/forecast?latitude=40.382&longitude=-3.720&current=temperature_2m,surface_pressure&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FMadrid&forecast_days=1";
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
        float f = (i3 - i4) / (i6 - i4);
        if (f < 0.0f) {
            f = 0.0f;
        }
        if (f > 1.0f) {
            f = 1.0f;
        }
        Bitmap crearCurvaTemperatura = crearCurvaTemperatura(520, 140, f, String.valueOf(i4) + "°", String.valueOf(i6) + "°", str2);
        for (int i8 : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), i);
            remoteViews.setTextViewText(R.id.panel_txt_titulo, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            remoteViews.setTextViewText(R.id.panel_txt_estado, z ? "Actualizado" : "Sync...");
            remoteViews.setTextViewText(R.id.panel_txt_temp_grande, String.valueOf(i3) + "°");
            remoteViews.setTextViewText(R.id.panel_txt_subtitulo, "Rango " + i4 + "° – " + i6 + "°");
            remoteViews.setImageViewBitmap(R.id.panel_img_curva, crearCurvaTemperatura);
            remoteViews.setTextViewText(R.id.panel_txt_min_valor, String.valueOf(i4) + "°");
            remoteViews.setTextViewText(R.id.panel_txt_presion_valor, String.valueOf(i7) + " hPa");
            Intent intent = new Intent(context, cls);
            intent.setAction(str);
            remoteViews.setOnClickPendingIntent(R.id.panel_raiz, PendingIntent.getBroadcast(context, (i8 * 100) + i2, intent, 201326592));
            com.blackbearblan.widgets.Style.u(appWidgetManager, i8, remoteViews);
        }
    }

    private static Bitmap crearCurvaTemperatura(int i, int i2, float f, String str, String str2, String str3) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        float f2 = i - 32.0f;
        float f3 = i2 * 0.75f;
        float f4 = i2 * 0.22f;
        float f5 = (32.0f + f2) * 0.5f;
        Path path = new Path();
        path.moveTo(32.0f, f3);
        path.cubicTo(((f5 - 32.0f) * 0.45f) + 32.0f, f3, f5 - ((f5 - 32.0f) * 0.45f), f4, f5, f4);
        path.cubicTo(f5 + ((f2 - f5) * 0.45f), f4, f2 - ((f2 - f5) * 0.45f), f3, f2, f3);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5.0f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.parseColor("#334155"));
        canvas.drawPath(path, paint);
        PathMeasure pathMeasure = new PathMeasure(path, false);
        float length = pathMeasure.getLength();
        Path path2 = new Path();
        pathMeasure.getSegment(0.0f, length * f, path2, true);
        int parseColor = Color.parseColor(str3);
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.STROKE);
        paint2.setStrokeWidth(6.0f);
        paint2.setStrokeCap(Paint.Cap.ROUND);
        paint2.setColor(parseColor);
        canvas.drawPath(path2, paint2);
        float[] fArr = new float[2];
        pathMeasure.getPosTan(length * f, fArr, null);
        Paint paint3 = new Paint(1);
        paint3.setColor(-1);
        canvas.drawCircle(fArr[0], fArr[1], 10.0f, paint3);
        Paint paint4 = new Paint(1);
        paint4.setColor(parseColor);
        canvas.drawCircle(fArr[0], fArr[1], 5.0f, paint4);
        Paint paint5 = new Paint(1);
        paint5.setColor(Color.parseColor("#CBD5E1"));
        paint5.setTextSize(19.0f);
        canvas.drawText(str, 32.0f, i2 * 0.95f, paint5);
        canvas.drawText(str2, f2 - paint5.measureText(str2), i2 * 0.95f, paint5);
        return createBitmap;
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

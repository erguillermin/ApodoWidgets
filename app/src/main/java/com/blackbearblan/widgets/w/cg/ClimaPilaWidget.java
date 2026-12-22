package com.blackbearblan.widgets.w.cg;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.RemoteViews;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class ClimaPilaWidget extends AppWidgetProvider {
    private static final String ACTION_ROTAR_PILA = "com.blackbearblan.widgets.w.cg.ACTION_ROTAR_PILA";
    private static final String API_URL = "https://api.open-meteo.com/v1/forecast?latitude=40.382&longitude=-3.720&current=temperature_2m,surface_pressure&hourly=temperature_2m&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FMadrid&forecast_days=1";
    private static final String PREFS = "clima_carabanchel_prefs";

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_ROTAR_PILA.equals(intent.getAction())) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            sharedPreferences.edit().putInt("pila_idx", (sharedPreferences.getInt("pila_idx", 0) + 1) % 3).apply();
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ClimaPilaWidget.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                pintar(context, appWidgetManager, appWidgetIds);
            }
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintar(context, appWidgetManager, iArr);
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.cg.ClimaPilaWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        String descargar = ClimaPilaWidget.descargar(ClimaPilaWidget.API_URL);
                        Double extraerNumero = ClimaPilaWidget.extraerNumero(descargar, "\"current\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        if (extraerNumero == null) {
                            extraerNumero = ClimaPilaWidget.extraerNumero(descargar, "\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        }
                        Double extraerNumero2 = ClimaPilaWidget.extraerNumero(descargar, "\"surface_pressure\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero3 = ClimaPilaWidget.extraerNumero(descargar, "\"temperature_2m_min\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero4 = ClimaPilaWidget.extraerNumero(descargar, "\"temperature_2m_max\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        String extraerListaHoras = ClimaPilaWidget.extraerListaHoras(descargar, "\"hourly\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*\\[([^\\]]+)\\]");
                        if (extraerNumero != null) {
                            int round = Math.round(extraerNumero.floatValue());
                            int round2 = extraerNumero3 != null ? Math.round(extraerNumero3.floatValue()) : round - 5;
                            int round3 = extraerNumero4 != null ? Math.round(extraerNumero4.floatValue()) : round + 4;
                            int round4 = extraerNumero2 != null ? Math.round(extraerNumero2.floatValue()) : 1018;
                            SharedPreferences.Editor edit = context.getSharedPreferences(ClimaPilaWidget.PREFS, 0).edit();
                            edit.putInt("t_now", round);
                            edit.putInt("t_min", round2);
                            edit.putInt("t_max", round3);
                            edit.putInt("hpa", round4);
                            if (extraerListaHoras != null && extraerListaHoras.length() > 0) {
                                edit.putString("horas_csv", extraerListaHoras);
                            }
                            edit.apply();
                        }
                    } catch (Exception e) {
                    }
                    Handler handler = new Handler(Looper.getMainLooper());
                    final Context context2 = context;
                    final AppWidgetManager appWidgetManager2 = appWidgetManager;
                    final int[] iArr2 = iArr;
                    handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.cg.ClimaPilaWidget.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ClimaPilaWidget.pintar(context2, appWidgetManager2, iArr2);
                        }
                    });
                }
            }).start();
        }
    }

    private static String fechaMayusCorta() {
        return new SimpleDateFormat("EEE, d MMM", new Locale("es", "ES")).format(new Date()).replace(".", "").toUpperCase(new Locale("es", "ES"));
    }

    private static float[] obtenerSerie(SharedPreferences sharedPreferences, int i, int i2, int i3) {
        String string = sharedPreferences.getString("horas_csv", "");
        ArrayList arrayList = new ArrayList();
        if (string != null && string.length() > 0) {
            String[] split = string.split(",");
            for (String str : split) {
                try {
                    arrayList.add(Float.valueOf(Float.parseFloat(str.trim())));
                } catch (Exception e) {
                }
            }
        }
        float[] fArr = new float[18];
        if (arrayList.size() < 18) {
            for (int i4 = 0; i4 < 18; i4++) {
                fArr[i4] = (((float) Math.sin((i4 / 17) * 3.141592653589793d)) * (i3 - i2) * 0.85f) + i2 + ((i - i2) * 0.15f);
            }
            return fArr;
        }
        for (int i5 = 0; i5 < 18; i5++) {
            fArr[i5] = ((Float) arrayList.get(i5 + 5)).floatValue();
        }
        return fArr;
    }

    private static Path construirCurvaSuave(float[] fArr, float[] fArr2, int i, int i2) {
        Path path = new Path();
        if (i2 > i) {
            path.moveTo(fArr[i], fArr2[i]);
            while (i < i2) {
                float f = fArr[i];
                float f2 = fArr2[i];
                path.quadTo(f, f2, (fArr[i + 1] + f) * 0.5f, (fArr2[i + 1] + f2) * 0.5f);
                i++;
            }
            path.lineTo(fArr[i2], fArr2[i2]);
        }
        return path;
    }

    private static Bitmap crearMiniCurva(float[] fArr, int i, int i2) {
        float f;
        int parseColor;
        int parseColor2;
        Bitmap createBitmap = Bitmap.createBitmap(320, 84, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(0);
        float f2 = Float.MAX_VALUE;
        float f3 = -3.4028235E38f;
        int length = fArr.length;
        int i3 = 0;
        while (i3 < length) {
            float f4 = fArr[i3];
            if (f4 < f2) {
                f2 = f4;
            }
            if (f4 <= f3) {
                f4 = f3;
            }
            i3++;
            f3 = f4;
        }
        if (f3 - f2 < 4.0f) {
            float f5 = 0.5f * (f3 + f2);
            f = f5 - 2.0f;
            f3 = f5 + 2.0f;
        } else {
            f = f2;
        }
        int length2 = fArr.length;
        int max = Math.max(0, Math.min(length2 - 1, i));
        float f6 = 84 - 8.0f;
        float f7 = 320 - (2.0f * 8.0f);
        float f8 = f6 - 12.0f;
        float[] fArr2 = new float[length2];
        float[] fArr3 = new float[length2];
        for (int i4 = 0; i4 < length2; i4++) {
            fArr2[i4] = ((i4 * f7) / Math.max(1, length2 - 1)) + 8.0f;
            fArr3[i4] = f6 - (((fArr[i4] - f) / (f3 - f)) * f8);
        }
        if (i2 == 1) {
            parseColor = Color.parseColor("#38BDF8");
        } else {
            parseColor = i2 == 2 ? Color.parseColor("#FBBF24") : Color.parseColor("#FB923C");
        }
        if (i2 == 1) {
            parseColor2 = Color.parseColor("#6638BDF8");
        } else {
            parseColor2 = i2 == 2 ? Color.parseColor("#66FBBF24") : Color.parseColor("#66F97316");
        }
        if (max >= 1) {
            Path construirCurvaSuave = construirCurvaSuave(fArr2, fArr3, 0, max);
            construirCurvaSuave.lineTo(fArr2[max], f6);
            construirCurvaSuave.lineTo(fArr2[0], f6);
            construirCurvaSuave.close();
            Paint paint = new Paint(1);
            paint.setShader(new LinearGradient(0.0f, 12.0f, 0.0f, f6, new int[]{parseColor2, 0}, (float[]) null, Shader.TileMode.CLAMP));
            canvas.drawPath(construirCurvaSuave, paint);
            Path construirCurvaSuave2 = construirCurvaSuave(fArr2, fArr3, 0, max);
            Paint paint2 = new Paint(1);
            paint2.setColor(parseColor);
            paint2.setStrokeWidth(2.4f);
            paint2.setStyle(Paint.Style.STROKE);
            paint2.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(construirCurvaSuave2, paint2);
        }
        if (max < length2 - 1) {
            Path construirCurvaSuave3 = construirCurvaSuave(fArr2, fArr3, max, length2 - 1);
            Paint paint3 = new Paint(1);
            paint3.setColor(Color.parseColor("#4494A3B8"));
            paint3.setStrokeWidth(1.3f);
            paint3.setStyle(Paint.Style.STROKE);
            paint3.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(construirCurvaSuave3, paint3);
        }
        Paint paint4 = new Paint(1);
        paint4.setColor(-1);
        canvas.drawCircle(fArr2[max], fArr3[max], 3.0f, paint4);
        return createBitmap;
    }

    private static PendingIntent crearIntentRotar(Context context) {
        Intent intent = new Intent(context, (Class<?>) ClimaPilaWidget.class);
        intent.setAction(ACTION_ROTAR_PILA);
        int i = 134217728;
        if (Build.VERSION.SDK_INT >= 23) {
            i = 201326592;
        }
        return PendingIntent.getBroadcast(context, 709, intent, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintar(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        String str;
        String str2;
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i = sharedPreferences.getInt("t_now", 11);
        int i2 = sharedPreferences.getInt("t_min", 4);
        int i3 = sharedPreferences.getInt("t_max", 14);
        int i4 = sharedPreferences.getInt("hpa", 1018);
        int i5 = sharedPreferences.getInt("pila_idx", 0) % 3;
        float[] obtenerSerie = obtenerSerie(sharedPreferences, i, i2, i3);
        int i6 = Calendar.getInstance().get(11);
        Bitmap crearMiniCurva = crearMiniCurva(obtenerSerie, Math.max(0, Math.min(obtenerSerie.length - 1, i6 - 6)), i5);
        PendingIntent crearIntentRotar = crearIntentRotar(context);
        String fechaMayusCorta = fechaMayusCorta();
        if (i5 == 1) {
            str = "Extremos térmicos · " + i2 + "° / " + i3 + "°";
            str2 = "Amplitud diaria en Madrid · Hora " + String.format("%02d:00", Integer.valueOf(i6));
        } else if (i5 == 2) {
            str = "Presión atmosférica · " + i4 + " hPa";
            str2 = "Lectura actual en Madrid · Toca para volver";
        } else {
            str = "Madrid · " + i + "° actuales";
            str2 = "Máx " + i3 + "° · Mín " + i2 + "° · " + i4 + " hPa";
        }
        for (int i7 : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.cg_widget_clima_pila);
            remoteViews.setTextViewText(R.id.txt_pila_fecha, fechaMayusCorta);
            remoteViews.setTextViewText(R.id.txt_pila_contador, String.valueOf(i5 + 1) + " / 3  ›");
            remoteViews.setTextViewText(R.id.txt_pila_titulo, str);
            remoteViews.setTextViewText(R.id.txt_pila_subtitulo, str2);
            remoteViews.setImageViewBitmap(R.id.img_pila_curva, crearMiniCurva);
            remoteViews.setOnClickPendingIntent(R.id.pila_tarjeta_frente, crearIntentRotar);
            appWidgetManager.updateAppWidget(i7, remoteViews);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String extraerListaHoras(String str, String str2) {
        if (str == null) {
            return null;
        }
        Matcher matcher = Pattern.compile(str2).matcher(str);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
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
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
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

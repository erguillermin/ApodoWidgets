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
import android.graphics.RectF;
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
public class ClimaCarabanchelWidget extends AppWidgetProvider {
    private static final String ACTION_TOGGLE_HOY = "com.blackbearblan.widgets.w.cg.ACTION_TOGGLE_HOY";
    private static final String API_URL = "https://api.open-meteo.com/v1/forecast?latitude=40.382&longitude=-3.720&current=temperature_2m,surface_pressure&hourly=temperature_2m&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FMadrid&forecast_days=1";
    private static final String PREFS = "clima_carabanchel_prefs";

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_TOGGLE_HOY.equals(intent.getAction())) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            sharedPreferences.edit().putBoolean("ver_dia_actual", sharedPreferences.getBoolean("ver_dia_actual", false) ? false : true).apply();
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ClimaCarabanchelWidget.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                pintar(context, appWidgetManager, appWidgetIds, com.blackbearblan.widgets.T.t("Temp. mínima"));
            }
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintar(context, appWidgetManager, iArr, com.blackbearblan.widgets.T.t("Temp. mínima"));
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.cg.ClimaCarabanchelWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        String descargar = ClimaCarabanchelWidget.descargar(ClimaCarabanchelWidget.API_URL);
                        Double extraerNumero = ClimaCarabanchelWidget.extraerNumero(descargar, "\"current\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        if (extraerNumero == null) {
                            extraerNumero = ClimaCarabanchelWidget.extraerNumero(descargar, "\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        }
                        Double extraerNumero2 = ClimaCarabanchelWidget.extraerNumero(descargar, "\"surface_pressure\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero3 = ClimaCarabanchelWidget.extraerNumero(descargar, "\"temperature_2m_min\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero4 = ClimaCarabanchelWidget.extraerNumero(descargar, "\"temperature_2m_max\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        String extraerListaHoras = ClimaCarabanchelWidget.extraerListaHoras(descargar, "\"hourly\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*\\[([^\\]]+)\\]");
                        if (extraerNumero != null) {
                            int round = Math.round(extraerNumero.floatValue());
                            int round2 = extraerNumero3 != null ? Math.round(extraerNumero3.floatValue()) : round - 5;
                            int round3 = extraerNumero4 != null ? Math.round(extraerNumero4.floatValue()) : round + 4;
                            int round4 = extraerNumero2 != null ? Math.round(extraerNumero2.floatValue()) : 1018;
                            SharedPreferences.Editor edit = context.getSharedPreferences(ClimaCarabanchelWidget.PREFS, 0).edit();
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
                    handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.cg.ClimaCarabanchelWidget.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ClimaCarabanchelWidget.pintar(context2, appWidgetManager2, iArr2, com.blackbearblan.widgets.T.t("Temp. mínima"));
                        }
                    });
                }
            }).start();
        }
    }

    private static Bitmap crearFondoPildoraDegradado(boolean z) {
        Bitmap createBitmap = Bitmap.createBitmap(220, 92, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(0);
        RectF rectF = new RectF(1.5f, 1.5f, 220 - 1.5f, 92 - 1.5f);
        Paint paint = new Paint(1);
        if (z) {
            paint.setShader(new LinearGradient(0.0f, 0.0f, 220, 92, new int[]{Color.parseColor("#8A4A230D"), Color.parseColor("#3B282019"), Color.parseColor("#1D222E")}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        } else {
            paint.setShader(new LinearGradient(0.0f, 0.0f, 220, 92, new int[]{Color.parseColor("#2A3346"), Color.parseColor("#202636"), Color.parseColor("#5C351609")}, new float[]{0.0f, 0.58f, 1.0f}, Shader.TileMode.CLAMP));
        }
        // fondo quitado: lo pone el widget
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.STROKE);
        paint2.setStrokeWidth(1.4f);
        paint2.setShader(new LinearGradient(0.0f, 0.0f, 220, 92, new int[]{Color.parseColor("#55FDBA74"), Color.parseColor("#26FFFFFF")}, (float[]) null, Shader.TileMode.CLAMP));
        // fondo quitado: lo pone el widget
        return createBitmap;
    }

    private static String obtenerDiaActualTexto() {
        String trim = new SimpleDateFormat("EEE d MMM", com.blackbearblan.widgets.T.locale()).format(new Date()).replace(".", "").trim();
        return trim.length() == 0 ? com.blackbearblan.widgets.T.t("Hoy") : String.valueOf(Character.toUpperCase(trim.charAt(0))) + trim.substring(1);
    }

    private static PendingIntent crearPendingIntentHoy(Context context) {
        Intent intent = new Intent(context, (Class<?>) ClimaCarabanchelWidget.class);
        intent.setAction(ACTION_TOGGLE_HOY);
        int i = 134217728;
        if (Build.VERSION.SDK_INT >= 23) {
            i = 201326592;
        }
        return PendingIntent.getBroadcast(context, 1042, intent, i);
    }

    private static float[] obtenerSerieHoras(SharedPreferences sharedPreferences, int i, int i2, int i3) {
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

    private static Bitmap crearGraficaTransparente(float[] fArr, int i, int i2) {
        float f;
        float f2;
        Bitmap createBitmap = Bitmap.createBitmap(280, 168, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(0);
        float f3 = Float.MAX_VALUE;
        float f4 = -3.4028235E38f;
        int length = fArr.length;
        int i3 = 0;
        while (i3 < length) {
            float f5 = fArr[i3];
            if (f5 < f3) {
                f3 = f5;
            }
            if (f5 <= f4) {
                f5 = f4;
            }
            i3++;
            f4 = f5;
        }
        if (f4 - f3 < 6.0f) {
            float f6 = 0.5f * (f4 + f3);
            f = f6 + 3.0f;
            f2 = f6 - 3.0f;
        } else {
            f = f4;
            f2 = f3;
        }
        int length2 = fArr.length;
        float f7 = 168 - 8.0f;
        float f8 = 280 - (2.0f * 10.0f);
        float f9 = f7 - 22.0f;
        Paint paint = new Paint();
        paint.setColor(Color.parseColor("#38FFFFFF"));
        paint.setStrokeWidth(1.0f);
        canvas.drawLine(10.0f, 22.0f, 280 - 10.0f, 22.0f, paint);
        canvas.drawLine(10.0f, (22.0f + f7) * 0.5f, 280 - 10.0f, (22.0f + f7) * 0.5f, paint);
        canvas.drawLine(10.0f, f7, 280 - 10.0f, f7, paint);
        int max = Math.max(0, Math.min(length2 - 1, i));
        float[] fArr2 = new float[length2];
        float[] fArr3 = new float[length2];
        for (int i4 = 0; i4 < length2; i4++) {
            fArr2[i4] = ((i4 * f8) / Math.max(1, length2 - 1)) + 10.0f;
            fArr3[i4] = f7 - (((fArr[i4] - f2) / (f - f2)) * f9);
        }
        if (max >= 1) {
            Path construirCurvaSuave = construirCurvaSuave(fArr2, fArr3, 0, max);
            construirCurvaSuave.lineTo(fArr2[max], f7);
            construirCurvaSuave.lineTo(fArr2[0], f7);
            construirCurvaSuave.close();
            Paint paint2 = new Paint(1);
            paint2.setShader(new LinearGradient(0.0f, 22.0f, 0.0f, f7, new int[]{Color.parseColor("#E0F97316"), Color.parseColor("#88EA580C"), Color.parseColor("#00EA580C")}, new float[]{0.0f, 0.58f, 1.0f}, Shader.TileMode.CLAMP));
            paint2.setStyle(Paint.Style.FILL);
            canvas.drawPath(construirCurvaSuave, paint2);
        }
        if (max >= 1) {
            Path construirCurvaSuave2 = construirCurvaSuave(fArr2, fArr3, 0, max);
            Paint paint3 = new Paint(1);
            paint3.setColor(Color.parseColor("#55FB923C"));
            paint3.setStrokeWidth(7.0f);
            paint3.setStyle(Paint.Style.STROKE);
            paint3.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(construirCurvaSuave2, paint3);
            Paint paint4 = new Paint(1);
            paint4.setColor(Color.parseColor("#FF7A1A"));
            paint4.setStrokeWidth(3.4f);
            paint4.setStyle(Paint.Style.STROKE);
            paint4.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(construirCurvaSuave2, paint4);
        }
        if (max < length2 - 1) {
            Path construirCurvaSuave3 = construirCurvaSuave(fArr2, fArr3, max, length2 - 1);
            Paint paint5 = new Paint(1);
            paint5.setColor(Color.parseColor("#6694A3B8"));
            paint5.setStrokeWidth(1.8f);
            paint5.setStyle(Paint.Style.STROKE);
            paint5.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(construirCurvaSuave3, paint5);
        }
        float f10 = fArr2[max];
        float f11 = fArr3[max];
        Paint paint6 = new Paint(1);
        paint6.setColor(Color.parseColor("#88FB923C"));
        canvas.drawCircle(f10, f11, 8.2f, paint6);
        Paint paint7 = new Paint(1);
        paint7.setColor(Color.parseColor("#FFFFFF"));
        canvas.drawCircle(f10, f11, 3.8f, paint7);
        Paint paint8 = new Paint(1);
        paint8.setColor(Color.parseColor("#FDBA74"));
        paint8.setTextSize(11.5f);
        String str = String.valueOf(i2) + "°";
        float measureText = paint8.measureText(str);
        canvas.drawText(str, Math.max(10.0f, Math.min((280 - 10.0f) - measureText, f10 - (measureText * 0.5f))), Math.max(12.0f, f11 - 12.0f), paint8);
        return createBitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintar(Context context, AppWidgetManager appWidgetManager, int[] iArr, String str) {
        String str2;
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i = sharedPreferences.getInt("t_now", 11);
        int i2 = sharedPreferences.getInt("t_min", 4);
        int i3 = sharedPreferences.getInt("t_max", 14);
        int i4 = sharedPreferences.getInt("hpa", 1018);
        if (sharedPreferences.getBoolean("ver_dia_actual", false)) {
            str2 = "⌃ " + com.blackbearblan.widgets.T.t("Hoy") + " · " + obtenerDiaActualTexto();
        } else {
            str2 = "⌄ " + com.blackbearblan.widgets.T.t("Hoy");
        }
        PendingIntent crearPendingIntentHoy = crearPendingIntentHoy(context);
        float[] obtenerSerieHoras = obtenerSerieHoras(sharedPreferences, i, i2, i3);
        int i5 = Calendar.getInstance().get(11);
        Bitmap crearGraficaTransparente = crearGraficaTransparente(obtenerSerieHoras, Math.max(0, Math.min(obtenerSerieHoras.length - 1, i5 - 6)), i);
        Bitmap crearFondoPildoraDegradado = crearFondoPildoraDegradado(true);
        Bitmap crearFondoPildoraDegradado2 = crearFondoPildoraDegradado(false);
        for (int i6 : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.cg_widget_clima);
            remoteViews.setTextViewText(R.id.txt_lugar, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            remoteViews.setTextViewText(R.id.txt_pildora_hoy, str2);
            remoteViews.setOnClickPendingIntent(R.id.txt_pildora_hoy, crearPendingIntentHoy);
            remoteViews.setTextViewText(R.id.txt_temp_actual, String.valueOf(i) + "°");
            remoteViews.setTextViewText(R.id.txt_rango, com.blackbearblan.widgets.T.t("Máx ") + i3 + com.blackbearblan.widgets.T.t("° · Mín ") + i2 + "°");
            remoteViews.setImageViewBitmap(R.id.img_grafica_horas, com.blackbearblan.widgets.Tinta.b(context, ClimaCarabanchelWidget.class, crearGraficaTransparente));
            remoteViews.setImageViewBitmap(R.id.img_bg_pildora_min, crearFondoPildoraDegradado);
            remoteViews.setImageViewBitmap(R.id.img_bg_pildora_pres, crearFondoPildoraDegradado2);
            remoteViews.setTextViewText(R.id.txt_h1, "06:00");
            remoteViews.setTextViewText(R.id.txt_h2, "12:00");
            remoteViews.setTextViewText(R.id.txt_h3, String.format("%02d:00", Integer.valueOf(i5)));
            remoteViews.setTextViewText(R.id.txt_h4, "22:00");
            remoteViews.setTextViewText(R.id.txt_min_valor, String.valueOf(i2) + "°");
            remoteViews.setTextViewText(R.id.txt_estado, str);
            remoteViews.setTextViewText(R.id.txt_presion_valor, String.valueOf(i4) + " hPa");
            com.blackbearblan.widgets.Style.u(appWidgetManager, i6, remoteViews);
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

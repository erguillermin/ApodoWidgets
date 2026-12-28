package com.blackbearblan.widgets.w.c1;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.SharedPreferences;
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
public class ClimaUnicoWidget extends AppWidgetProvider {
    private static final String API_URL = "https://api.open-meteo.com/v1/forecast?latitude=40.382&longitude=-3.720&current=temperature_2m,surface_pressure&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FMadrid&forecast_days=1";
    private static final String PREFS = "clima_un_panel_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        actualizar(context, appWidgetManager, iArr);
    }

    public static void actualizar(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintar(context, appWidgetManager, iArr, false);
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.c1.ClimaUnicoWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        String descargar = ClimaUnicoWidget.descargar(ClimaUnicoWidget.API_URL);
                        Double extraerNumero = ClimaUnicoWidget.extraerNumero(descargar, "\"current\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        if (extraerNumero == null) {
                            extraerNumero = ClimaUnicoWidget.extraerNumero(descargar, "\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        }
                        Double extraerNumero2 = ClimaUnicoWidget.extraerNumero(descargar, "\"surface_pressure\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero3 = ClimaUnicoWidget.extraerNumero(descargar, "\"temperature_2m_min\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero4 = ClimaUnicoWidget.extraerNumero(descargar, "\"temperature_2m_max\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        if (extraerNumero != null) {
                            int round = Math.round(extraerNumero.floatValue());
                            int round2 = extraerNumero3 != null ? Math.round(extraerNumero3.floatValue()) : round - 5;
                            int round3 = extraerNumero4 != null ? Math.round(extraerNumero4.floatValue()) : round + 4;
                            int i = round3 <= round2 ? round2 + 6 : round3;
                            int round4 = extraerNumero2 != null ? Math.round(extraerNumero2.floatValue()) : 1018;
                            SharedPreferences.Editor edit = context.getSharedPreferences(ClimaUnicoWidget.PREFS, 0).edit();
                            edit.putInt("temp_now", round);
                            edit.putInt("temp_min", round2);
                            edit.putInt("temp_max", i);
                            edit.putInt("presion_hpa", round4);
                            edit.apply();
                        }
                    } catch (Exception e) {
                    }
                    Handler handler = new Handler(Looper.getMainLooper());
                    final Context context2 = context;
                    final AppWidgetManager appWidgetManager2 = appWidgetManager;
                    final int[] iArr2 = iArr;
                    handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.c1.ClimaUnicoWidget.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ClimaUnicoWidget.pintar(context2, appWidgetManager2, iArr2, true);
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintar(Context context, AppWidgetManager appWidgetManager, int[] iArr, boolean z) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i = sharedPreferences.getInt("temp_now", 11);
        int i2 = sharedPreferences.getInt("temp_min", 4);
        int i3 = sharedPreferences.getInt("temp_max", 14);
        if (i3 <= i2) {
            i3 = i2 + 6;
        }
        int i4 = sharedPreferences.getInt("presion_hpa", 1018);
        for (int i5 : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.c1_widget_clima_unico);
            remoteViews.setTextViewText(R.id.panel_txt_titulo, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            remoteViews.setTextViewText(R.id.panel_txt_estado, z ? com.blackbearblan.widgets.T.t("Actualizado") : "Sync...");
            remoteViews.setTextViewText(R.id.panel_txt_temp_grande, String.valueOf(i) + "°");
            remoteViews.setTextViewText(R.id.panel_txt_subtitulo, com.blackbearblan.widgets.T.t("Rango ") + i2 + "° – " + i3 + "°");
            remoteViews.setTextViewText(R.id.panel_txt_min_valor, String.valueOf(i2) + "°");
            remoteViews.setTextViewText(R.id.panel_txt_presion_valor, String.valueOf(i4) + " hPa");
            com.blackbearblan.widgets.Style.u(appWidgetManager, i5, remoteViews);
        }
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

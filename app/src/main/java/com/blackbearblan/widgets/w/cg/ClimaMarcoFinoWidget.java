package com.blackbearblan.widgets.w.cg;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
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
public class ClimaMarcoFinoWidget extends AppWidgetProvider {
    private static final String API_URL = "https://api.open-meteo.com/v1/forecast?latitude=40.382&longitude=-3.720&current=temperature_2m,surface_pressure&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FMadrid&forecast_days=1";
    private static final String PREFS = "clima_carabanchel_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintar(context, appWidgetManager, iArr);
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.cg.ClimaMarcoFinoWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        String descargar = ClimaMarcoFinoWidget.descargar(ClimaMarcoFinoWidget.API_URL);
                        Double extraerNumero = ClimaMarcoFinoWidget.extraerNumero(descargar, "\"current\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        if (extraerNumero == null) {
                            extraerNumero = ClimaMarcoFinoWidget.extraerNumero(descargar, "\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        }
                        Double extraerNumero2 = ClimaMarcoFinoWidget.extraerNumero(descargar, "\"surface_pressure\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero3 = ClimaMarcoFinoWidget.extraerNumero(descargar, "\"temperature_2m_min\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        Double extraerNumero4 = ClimaMarcoFinoWidget.extraerNumero(descargar, "\"temperature_2m_max\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
                        if (extraerNumero != null) {
                            int round = Math.round(extraerNumero.floatValue());
                            int round2 = extraerNumero3 != null ? Math.round(extraerNumero3.floatValue()) : round - 5;
                            int round3 = extraerNumero4 != null ? Math.round(extraerNumero4.floatValue()) : round + 4;
                            int round4 = extraerNumero2 != null ? Math.round(extraerNumero2.floatValue()) : 1018;
                            SharedPreferences.Editor edit = context.getSharedPreferences(ClimaMarcoFinoWidget.PREFS, 0).edit();
                            edit.putInt("t_now", round);
                            edit.putInt("t_min", round2);
                            edit.putInt("t_max", round3);
                            edit.putInt("hpa", round4);
                            edit.apply();
                        }
                    } catch (Exception e) {
                    }
                    Handler handler = new Handler(Looper.getMainLooper());
                    final Context context2 = context;
                    final AppWidgetManager appWidgetManager2 = appWidgetManager;
                    final int[] iArr2 = iArr;
                    handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.cg.ClimaMarcoFinoWidget.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ClimaMarcoFinoWidget.pintar(context2, appWidgetManager2, iArr2);
                        }
                    });
                }
            }).start();
        }
    }

    private static Bitmap crearFondoMarcoFino() {
        Bitmap createBitmap = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(0);
        RectF rectF = new RectF(48.0f, 38.0f, 640 - 48.0f, 480 - 38.0f);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#C40A0D14"));
        // fondo quitado: lo pone el widget
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.STROKE);
        paint2.setStrokeWidth(1.3f);
        paint2.setColor(Color.parseColor("#2EE2E8F0"));
        // fondo quitado: lo pone el widget
        return createBitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintar(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i = sharedPreferences.getInt("t_now", 11);
        int i2 = sharedPreferences.getInt("t_min", 4);
        int i3 = sharedPreferences.getInt("t_max", 14);
        int i4 = sharedPreferences.getInt("hpa", 1018);
        Bitmap crearFondoMarcoFino = crearFondoMarcoFino();
        for (int i5 : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.cg_widget_clima_card);
            remoteViews.setImageViewBitmap(R.id.card_root, crearFondoMarcoFino);
            remoteViews.setTextViewText(R.id.txt_card_h2, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            remoteViews.setTextViewText(R.id.txt_card_hoy, com.blackbearblan.widgets.T.t("Máx ") + i3 + com.blackbearblan.widgets.T.t("° · Mín ") + i2 + "°");
            remoteViews.setTextViewText(R.id.txt_card_lugar, String.valueOf(i) + "°");
            remoteViews.setTextViewText(R.id.txt_card_h3, com.blackbearblan.widgets.T.t("Mín ") + i2 + "°");
            remoteViews.setTextViewText(R.id.txt_card_h4, String.valueOf(i4) + " hPa");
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

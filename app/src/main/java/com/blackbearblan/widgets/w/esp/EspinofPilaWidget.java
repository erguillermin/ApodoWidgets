package com.blackbearblan.widgets.w.esp;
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
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes.dex */
public class EspinofPilaWidget extends AppWidgetProvider {
    private static final String ACTION_ROTAR_EPILA = "com.blackbearblan.widgets.w.esp.ACTION_ROTAR_EPILA";
    private static final String PREFS = "espinof_pila_prefs";

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_ROTAR_EPILA.equals(intent.getAction())) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            sharedPreferences.edit().putInt("epila_idx", (sharedPreferences.getInt("epila_idx", 0) + 1) % 3).apply();
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) EspinofPilaWidget.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                pintar(context, appWidgetManager, appWidgetIds);
            }
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintar(context, appWidgetManager, iArr);
        }
    }

    private static String fechaCortaMayus() {
        return new SimpleDateFormat("EEE, d MMM", new Locale("es", "ES")).format(new Date()).replace(".", "").toUpperCase(new Locale("es", "ES"));
    }

    private static Bitmap crearPortadaTarjeta(int i) {
        int parseColor;
        int parseColor2;
        String str;
        int parseColor3;
        int i2;
        Bitmap createBitmap = Bitmap.createBitmap(440, 132, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(0);
        RectF rectF = new RectF(0.0f, 0.0f, 440, 132);
        Path path = new Path();
        path.addRoundRect(rectF, 20.0f, 20.0f, Path.Direction.CW);
        canvas.clipPath(path);
        if (i == 1) {
            parseColor = Color.parseColor("#6B3E26");
            parseColor2 = Color.parseColor("#182635");
            int parseColor4 = Color.parseColor("#88FDBA74");
            str = "CINE · CARTELERA";
            parseColor3 = Color.parseColor("#F59E0B");
            i2 = parseColor4;
        } else if (i == 2) {
            parseColor = Color.parseColor("#254B6E");
            parseColor2 = Color.parseColor("#101D2C");
            int parseColor5 = Color.parseColor("#887DD3FC");
            str = "SERIES · PLATAFORMAS";
            parseColor3 = Color.parseColor("#38BDF8");
            i2 = parseColor5;
        } else {
            parseColor = Color.parseColor("#7A4628");
            parseColor2 = Color.parseColor("#162332");
            int parseColor6 = Color.parseColor("#88FDBA74");
            str = "ESPINOF · DESTACADO";
            parseColor3 = Color.parseColor("#FB923C");
            i2 = parseColor6;
        }
        Paint paint = new Paint(1);
        paint.setShader(new LinearGradient(0.0f, 0.0f, 440, 132, parseColor, parseColor2, Shader.TileMode.CLAMP));
        canvas.drawRect(rectF, paint);
        Paint paint2 = new Paint(1);
        paint2.setShader(new RadialGradient(440 * 0.72f, 132 * 0.36f, 132 * 0.75f, i2, 0, Shader.TileMode.CLAMP));
        canvas.drawRect(rectF, paint2);
        Path path2 = new Path();
        path2.moveTo(0.0f, 132 * 0.66f);
        path2.quadTo(440 * 0.28f, 132 * 0.44f, 440 * 0.56f, 132 * 0.64f);
        path2.quadTo(440 * 0.8f, 132 * 0.78f, 440, 132 * 0.54f);
        path2.lineTo(440, 132);
        path2.lineTo(0.0f, 132);
        path2.close();
        Paint paint3 = new Paint(1);
        paint3.setColor(Color.parseColor("#5512202F"));
        canvas.drawPath(path2, paint3);
        Path path3 = new Path();
        path3.moveTo(0.0f, 132 * 0.78f);
        path3.quadTo(440 * 0.34f, 132 * 0.6f, 440 * 0.68f, 132 * 0.75f);
        path3.quadTo(440 * 0.88f, 132 * 0.84f, 440, 132 * 0.68f);
        path3.lineTo(440, 132);
        path3.lineTo(0.0f, 132);
        path3.close();
        Paint paint4 = new Paint(1);
        paint4.setColor(Color.parseColor("#990B141F"));
        canvas.drawPath(path3, paint4);
        Paint paint5 = new Paint(1);
        paint5.setColor(Color.parseColor("#66FFF7ED"));
        canvas.drawCircle(440 * 0.74f, 132 * 0.34f, 14.0f, paint5);
        Paint paint6 = new Paint(1);
        paint6.setColor(parseColor3);
        canvas.drawRoundRect(new RectF(18.0f, 18.0f, 54.0f, 23.0f), 3.0f, 3.0f, paint6);
        Paint paint7 = new Paint(1);
        paint7.setColor(-1);
        paint7.setTextSize(15.0f);
        canvas.drawText(str, 64.0f, 25.0f, paint7);
        Paint paint8 = new Paint(1);
        paint8.setColor(Color.parseColor("#E2E8F0"));
        paint8.setTextSize(12.0f);
        canvas.drawText("Escena visual · Toca para cambiar", 18.0f, 132 - 16.0f, paint8);
        return createBitmap;
    }

    private static PendingIntent crearIntentRotar(Context context) {
        Intent intent = new Intent(context, (Class<?>) EspinofPilaWidget.class);
        intent.setAction(ACTION_ROTAR_EPILA);
        int i = 134217728;
        if (Build.VERSION.SDK_INT >= 23) {
            i = 201326592;
        }
        return PendingIntent.getBroadcast(context, 809, intent, i);
    }

    private static void pintar(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        String str;
        String str2;
        String str3;
        int i = context.getSharedPreferences(PREFS, 0).getInt("epila_idx", 0) % 3;
        String fechaCortaMayus = fechaCortaMayus();
        PendingIntent crearIntentRotar = crearIntentRotar(context);
        Bitmap crearPortadaTarjeta = crearPortadaTarjeta(i);
        if (i == 1) {
            str = String.valueOf(fechaCortaMayus) + " · CINE Y ESTRENOS";
            str2 = "Cartelera, rodajes y grandes estrenos en salas";
            str3 = "Selección editorial de Espinof · Pulsa para ver el siguiente";
        } else if (i == 2) {
            str = String.valueOf(fechaCortaMayus) + " · SERIES Y PLATAFORMAS";
            str2 = "Temporadas, análisis y novedades televisivas";
            str3 = "Seguimiento de series en Espinof · Pulsa para volver al inicio";
        } else {
            str = String.valueOf(fechaCortaMayus) + " · DESTACADO";
            str2 = "Últimas noticias de cine y series en Espinof";
            str3 = "Estrenos, críticas y novedades del audiovisual";
        }
        for (int i2 : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.esp_widget_espinof_pila);
            remoteViews.setTextViewText(R.id.txt_epila_fecha, str);
            remoteViews.setTextViewText(R.id.txt_epila_contador, String.valueOf(i + 1) + " / 3  ›");
            remoteViews.setTextViewText(R.id.txt_epila_titulo, str2);
            remoteViews.setTextViewText(R.id.txt_epila_subtitulo, str3);
            remoteViews.setImageViewBitmap(R.id.img_epila_portada, crearPortadaTarjeta);
            remoteViews.setOnClickPendingIntent(R.id.epila_tarjeta_frente, crearIntentRotar);
            com.blackbearblan.widgets.Style.u(appWidgetManager, i2, remoteViews);
        }
    }
}

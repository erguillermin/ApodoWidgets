package com.blackbearblan.widgets.w.pt;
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
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.widget.RemoteViews;

/* loaded from: classes.dex */
public class PanelDetalleWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH_DETALLE = "com.blackbearblan.widgets.w.pt.ACTION_REFRESH_DETALLE";
    private static final String PREFS = "panel_tarjetas_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        actualizar(context, appWidgetManager, iArr);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH_DETALLE.equals(action) || "android.appwidget.action.APPWIDGET_UPDATE".equals(action)) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            actualizar(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) PanelDetalleWidget.class)));
        }
    }

    private void actualizar(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            String string = sharedPreferences.getString("ciudad_termometro", ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            int i = sharedPreferences.getInt("temp_num", 11);
            String string2 = sharedPreferences.getString("temp_actual", String.valueOf(i) + "°");
            String string3 = sharedPreferences.getString("sensacion_termica", com.blackbearblan.widgets.T.t("Sens. ") + (i - 1) + "°");
            String string4 = sharedPreferences.getString("humedad", "68%");
            String string5 = sharedPreferences.getString("presion", "1018");
            Bitmap crearGotaLine = crearGotaLine(54, 54);
            Bitmap crearManometroLine = crearManometroLine(54, 54);
            for (int i2 : iArr) {
                RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.pt_widget_panel_detalle);
                remoteViews.setTextViewText(R.id.det_txt_ciudad, string);
                remoteViews.setTextViewText(R.id.det_txt_temp, string2);
                remoteViews.setTextViewText(R.id.det_txt_sensacion, string3);
                remoteViews.setImageViewBitmap(R.id.det_img_humedad, com.blackbearblan.widgets.Tinta.b(context, PanelDetalleWidget.class, crearGotaLine));
                remoteViews.setTextViewText(R.id.det_txt_humedad, string4);
                remoteViews.setImageViewBitmap(R.id.det_img_presion, com.blackbearblan.widgets.Tinta.b(context, PanelDetalleWidget.class, crearManometroLine));
                remoteViews.setTextViewText(R.id.det_txt_presion, string5);
                Intent intent = new Intent(context, (Class<?>) PanelDetalleWidget.class);
                intent.setAction(ACTION_REFRESH_DETALLE);
                remoteViews.setOnClickPendingIntent(R.id.det_tarjeta, PendingIntent.getBroadcast(context, (i2 * 60) + 1, intent, 201326592));
                com.blackbearblan.widgets.Style.u(appWidgetManager, i2, remoteViews);
            }
        }
    }

    private Bitmap crearGotaLine(int i, int i2) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3.6f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(Color.parseColor("#E5E7EB"));
        float f = i * 0.5f;
        Path path = new Path();
        path.moveTo(f, i2 * 0.14f);
        path.cubicTo(i * 0.8f, i2 * 0.45f, i * 0.8f, i2 * 0.82f, f, i2 * 0.86f);
        path.cubicTo(i * 0.2f, i2 * 0.82f, i * 0.2f, i2 * 0.45f, f, i2 * 0.14f);
        path.close();
        canvas.drawPath(path, paint);
        return createBitmap;
    }

    private Bitmap crearManometroLine(int i, int i2) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3.6f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.parseColor("#E5E7EB"));
        float f = i * 0.5f;
        float f2 = i2 * 0.54f;
        float f3 = i * 0.34f;
        canvas.drawArc(new RectF(f - f3, f2 - f3, f + f3, f2 + f3), 150.0f, 240.0f, false, paint);
        canvas.drawLine(f, f2, f + (f3 * 0.55f), f2 - (f3 * 0.55f), paint);
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.FILL);
        paint2.setColor(Color.parseColor("#E5E7EB"));
        canvas.drawCircle(f, f2, 3.2f, paint2);
        return createBitmap;
    }
}

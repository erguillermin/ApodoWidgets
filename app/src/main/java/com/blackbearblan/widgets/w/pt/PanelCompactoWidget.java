package com.blackbearblan.widgets.w.pt;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.RemoteViews;
import java.util.Locale;

/* loaded from: classes.dex */
public class PanelCompactoWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH_COMPACTO = "com.blackbearblan.widgets.w.pt.ACTION_REFRESH_COMPACTO";
    private static final String PREFS = "panel_tarjetas_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        actualizar(context, appWidgetManager, iArr, null);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) PanelCompactoWidget.class));
        if ("android.intent.action.BATTERY_CHANGED".equals(action)) {
            actualizar(context, appWidgetManager, appWidgetIds, intent);
        } else if (ACTION_REFRESH_COMPACTO.equals(action) || "android.appwidget.action.APPWIDGET_UPDATE".equals(action)) {
            actualizar(context, appWidgetManager, appWidgetIds, null);
        }
    }

    private void actualizar(Context context, AppWidgetManager appWidgetManager, int[] iArr, Intent intent) {
        if (iArr != null && iArr.length != 0) {
            if (intent == null) {
                intent = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
            }
            int i = 84;
            boolean z = false;
            float f = 0.0f;
            if (intent != null) {
                int intExtra = intent.getIntExtra("level", -1);
                int intExtra2 = intent.getIntExtra("scale", 100);
                if (intExtra >= 0 && intExtra2 > 0) {
                    i = Math.max(0, Math.min(100, (intExtra * 100) / intExtra2));
                }
                int intExtra3 = intent.getIntExtra("status", -1);
                z = intExtra3 == 2 || intExtra3 == 5;
                int intExtra4 = intent.getIntExtra("temperature", -1);
                if (intExtra4 > 0) {
                    f = intExtra4 / 10.0f;
                }
            }
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            String string = sharedPreferences.getString("lugar", ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            String string2 = sharedPreferences.getString("temp_actual", "11°");
            int i2 = sharedPreferences.getInt("temp_min", 4);
            int i3 = sharedPreferences.getInt("temp_max", 13);
            int i4 = sharedPreferences.getInt("temp_num", 11);
            String string3 = sharedPreferences.getString("maps_destino", ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            String string4 = sharedPreferences.getString("maps_uri", ("geo:0,0?q=" + com.blackbearblan.widgets.Lugar.city() + ""));
            int max = Math.max(8, Math.min(100, ((i4 - i2) * 100) / Math.max(1, i3 - i2)));
            for (int i5 : iArr) {
                RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.pt_widget_panel_compacto);
                remoteViews.setTextViewText(R.id.comp_txt_tiempo_lugar, com.blackbearblan.widgets.T.t("Tiempo · ") + string);
                remoteViews.setTextViewText(R.id.comp_txt_tiempo_rango, com.blackbearblan.widgets.T.t("Mín ") + i2 + com.blackbearblan.widgets.T.t("°  ·  Máx ") + i3 + "°");
                remoteViews.setTextViewText(R.id.comp_txt_tiempo_actual, string2);
                remoteViews.setProgressBar(R.id.comp_barra_rango_temp, 100, max, false);
                Intent intent2 = new Intent(context, (Class<?>) PanelCompactoWidget.class);
                intent2.setAction(ACTION_REFRESH_COMPACTO);
                PendingIntent broadcast = PendingIntent.getBroadcast(context, (i5 * 20) + 1, intent2, 201326592);
                remoteViews.setOnClickPendingIntent(R.id.comp_tarjeta_tiempo, broadcast);
                remoteViews.setTextViewText(R.id.comp_txt_maps_destino, string3);
                Intent intent3 = new Intent("android.intent.action.VIEW", Uri.parse(string4));
                intent3.addFlags(268435456);
                remoteViews.setOnClickPendingIntent(R.id.comp_tarjeta_maps, PendingIntent.getActivity(context, (i5 * 20) + 2, intent3, 201326592));
                remoteViews.setTextViewText(R.id.comp_txt_bateria_pct, String.valueOf(i) + "%");
                remoteViews.setTextViewText(R.id.comp_txt_bateria_estado, z ? com.blackbearblan.widgets.T.t("Cargando") : com.blackbearblan.widgets.T.t("En uso"));
                remoteViews.setTextViewText(R.id.comp_txt_bateria_temp, f > 0.0f ? String.format(Locale.US, com.blackbearblan.widgets.T.t("%.1f°C · batería"), Float.valueOf(f)) : com.blackbearblan.widgets.T.t("Nivel de batería"));
                remoteViews.setProgressBar(R.id.comp_barra_bateria, 100, i, false);
                remoteViews.setOnClickPendingIntent(R.id.comp_tarjeta_bateria, broadcast);
                com.blackbearblan.widgets.Style.u(appWidgetManager, i5, remoteViews);
            }
        }
    }
}

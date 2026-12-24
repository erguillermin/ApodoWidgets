package com.blackbearblan.widgets.w.ccb;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

/* loaded from: classes.dex */
public class ClimaCarabanchelProvider extends AppWidgetProvider {
    private static final String ACTION_TOGGLE = "com.blackbearblan.widgets.w.ccb.TOGGLE";
    private static final String KEY_SPLIT = "esta_dividido";
    private static final String PREFS = "clima_carabanchel_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        render(context, appWidgetManager, iArr);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_TOGGLE.equals(intent.getAction())) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            sharedPreferences.edit().putBoolean(KEY_SPLIT, sharedPreferences.getBoolean(KEY_SPLIT, false) ? false : true).apply();
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ClimaCarabanchelProvider.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                render(context, appWidgetManager, appWidgetIds);
            }
        }
    }

    private static void render(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        boolean z = context.getSharedPreferences(PREFS, 0).getBoolean(KEY_SPLIT, false);
        Intent intent = new Intent(context, (Class<?>) ClimaCarabanchelProvider.class);
        intent.setAction(ACTION_TOGGLE);
        PendingIntent broadcast = PendingIntent.getBroadcast(context, 803, intent, 201326592);
        for (int i : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.ccb_widget_clima_carabanchel);
            remoteViews.setViewVisibility(R.id.bloque_clima_central, z ? 0 : 8);
            remoteViews.setTextViewText(R.id.tv_superior_titulo, com.blackbearblan.widgets.Lugar.city().toUpperCase());
            remoteViews.setTextViewText(R.id.tv_superior_sub, z ? "Panel dividido · Detalle abierto" : "Intervalos nubosos · 13°");
            remoteViews.setTextViewText(R.id.tv_superior_badge, "13°");
            remoteViews.setTextViewText(R.id.tv_clima_ciudad, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            remoteViews.setTextViewText(R.id.tv_clima_temp, "13°");
            remoteViews.setTextViewText(R.id.tv_clima_desc, "Nubes y claros · Sensación 12°");
            remoteViews.setTextViewText(R.id.tv_clima_extra, "Humedad 68% · Viento 11 km/h");
            remoteViews.setImageViewResource(R.id.iv_clima_icono, R.drawable.ccb_ic_clima_sol_nube);
            remoteViews.setTextViewText(R.id.tv_inferior_estado, z ? "TOCA PARA UNIR" : "TOCA PARA DIVIDIR");
            remoteViews.setTextViewText(R.id.tv_inferior_pista, z ? "Cerrar" : "Icono · 13°");
            remoteViews.setOnClickPendingIntent(R.id.widget_clima_root, broadcast);
            com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
        }
    }
}

package com.blackbearblan.widgets.w.gwp;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.widget.RemoteViews;

/* loaded from: classes.dex */
public class BateriaWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH_BATERIA = "com.blackbearblan.widgets.w.gwp.ACTION_REFRESH_BATERIA";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        for (int i : iArr) {
            updateBatteryCard(context, appWidgetManager, i);
        }
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        AppWidgetManager appWidgetManager;
        int[] appWidgetIds;
        super.onReceive(context, intent);
        String action = intent != null ? intent.getAction() : null;
        if (("android.appwidget.action.APPWIDGET_UPDATE".equals(action) || "android.intent.action.ACTION_POWER_CONNECTED".equals(action) || "android.intent.action.ACTION_POWER_DISCONNECTED".equals(action) || ACTION_REFRESH_BATERIA.equals(action)) && (appWidgetIds = (appWidgetManager = AppWidgetManager.getInstance(context)).getAppWidgetIds(new ComponentName(context, (Class<?>) BateriaWidgetProvider.class))) != null) {
            for (int i : appWidgetIds) {
                updateBatteryCard(context, appWidgetManager, i);
            }
        }
    }

    private void updateBatteryCard(Context context, AppWidgetManager appWidgetManager, int i) {
        int i2;
        CharSequence charSequence;
        int i3 = 100;
        int i4 = -1;
        Intent registerReceiver = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        if (registerReceiver != null) {
            i4 = registerReceiver.getIntExtra("level", -1);
            i3 = registerReceiver.getIntExtra("scale", 100);
            i2 = registerReceiver.getIntExtra("status", 1);
        } else {
            i2 = 1;
        }
        int round = (i4 < 0 || i3 <= 0) ? 0 : Math.round((i4 * 100.0f) / i3);
        if (i2 == 2) {
            charSequence = com.blackbearblan.widgets.T.t("Cargando · Toca para refrescar");
        } else if (i2 == 5) {
            charSequence = com.blackbearblan.widgets.T.t("Carga completa · Toca para refrescar");
        } else {
            charSequence = com.blackbearblan.widgets.T.t("En bateria · Toca para refrescar");
        }
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.gwp_widget_bateria);
        remoteViews.setImageViewBitmap(R.id.bateria_bg, GlassStyleHelper.buildGlassCardBitmap(720, 460, Color.parseColor("#C2061329"), Color.parseColor("#B80C254A"), Color.parseColor("#CC040D1C"), Color.parseColor("#663B82F6"), Color.parseColor("#6693C5FD")));
        remoteViews.setTextViewText(R.id.bateria_pct, String.valueOf(round) + "%");
        remoteViews.setTextViewText(R.id.bateria_estado, charSequence);
        remoteViews.setOnClickPendingIntent(R.id.bateria_root, GlassStyleHelper.buildRefreshIntent(context, BateriaWidgetProvider.class, ACTION_REFRESH_BATERIA, 102));
        com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
    }
}

package com.blackbearblan.widgets.w.c3;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class ClimaNaranjaWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH = "com.blackbearblan.widgets.w.c3.ACTION_REFRESH_NARANJA";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        MotorClimaPanel.actualizar(context, appWidgetManager, iArr, ClimaNaranjaWidget.class, ACTION_REFRESH, R.layout.c3_widget_clima_naranja, "#FB923C", 1);
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager m, int id, android.os.Bundle options) {
        onUpdate(context, m, new int[] {id});
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH.equals(action) || "android.appwidget.action.APPWIDGET_UPDATE".equals(action)) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            MotorClimaPanel.actualizar(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ClimaNaranjaWidget.class)), ClimaNaranjaWidget.class, ACTION_REFRESH, R.layout.c3_widget_clima_naranja, "#FB923C", 1);
        }
    }
}

package com.blackbearblan.widgets.w.c3;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class ClimaVerdeWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH = "com.blackbearblan.widgets.w.c3.ACTION_REFRESH_VERDE";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        MotorClimaPanel.actualizar(context, appWidgetManager, iArr, ClimaVerdeWidget.class, ACTION_REFRESH, R.layout.c3_widget_clima_verde, "#34D399", 3);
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
            MotorClimaPanel.actualizar(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ClimaVerdeWidget.class)), ClimaVerdeWidget.class, ACTION_REFRESH, R.layout.c3_widget_clima_verde, "#34D399", 3);
        }
    }
}

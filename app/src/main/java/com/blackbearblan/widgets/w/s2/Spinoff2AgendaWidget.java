package com.blackbearblan.widgets.w.s2;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes.dex */
public class Spinoff2AgendaWidget extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.blackbearblan.widgets.w.s2.AGENDA_REFRESH";
    private static final String PREFS = "spinoff2_agenda_prefs";

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        AppWidgetManager appWidgetManager;
        int[] appWidgetIds;
        super.onReceive(context, intent);
        if (intent != null && ACTION_REFRESH.equals(intent.getAction()) && (appWidgetIds = (appWidgetManager = AppWidgetManager.getInstance(context)).getAppWidgetIds(new ComponentName(context, (Class<?>) Spinoff2AgendaWidget.class))) != null && appWidgetIds.length > 0) {
            pintarAgenda(context, appWidgetManager, appWidgetIds);
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintarAgenda(context, appWidgetManager, iArr);
        }
    }

    private static void pintarAgenda(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        String format = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String upperCase = new SimpleDateFormat("EEE d MMM", com.blackbearblan.widgets.T.locale()).format(new Date()).toUpperCase(com.blackbearblan.widgets.T.locale());
        String trim = sharedPreferences.getString("tasks_" + format, "").trim();
        if (trim.isEmpty()) {
            trim = sharedPreferences.getString("tasks_default", "").trim();
        }
        if (trim.isEmpty()) {
            trim = com.blackbearblan.widgets.T.t("Sin tareas para hoy");
        }
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.s2_widget_spinoff2_agenda);
        remoteViews.setTextViewText(R.id.s2a_date_label, com.blackbearblan.widgets.T.t("HOY · ") + upperCase);
        remoteViews.setTextViewText(R.id.s2a_body_text, trim);
        remoteViews.setOnClickPendingIntent(R.id.s2a_btn_refresh, PendingIntent.getBroadcast(context, 501, new Intent(context, (Class<?>) Spinoff2AgendaWidget.class).setAction(ACTION_REFRESH), Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728));
        for (int i : iArr) {
            com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
        }
    }
}

package com.blackbearblan.widgets.w.gcw;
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
public class DashboardCardsWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH_CARDS = "com.blackbearblan.widgets.w.gcw.ACTION_REFRESH_CARDS";
    private static final String PREFS = "dashboard_cards_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        updateAll(context, appWidgetManager, iArr, null);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) DashboardCardsWidget.class));
        if ("android.intent.action.BATTERY_CHANGED".equals(action)) {
            updateAll(context, appWidgetManager, appWidgetIds, intent);
        } else if (ACTION_REFRESH_CARDS.equals(action) || "android.appwidget.action.APPWIDGET_UPDATE".equals(action)) {
            updateAll(context, appWidgetManager, appWidgetIds, null);
        }
    }

    private void updateAll(Context context, AppWidgetManager appWidgetManager, int[] iArr, Intent intent) {
        String str;
        if (iArr != null && iArr.length != 0) {
            if (intent == null) {
                intent = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
            }
            int i = 88;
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
            String string = sharedPreferences.getString("weather_city", ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            String string2 = sharedPreferences.getString("weather_temp", "11°");
            int i2 = sharedPreferences.getInt("weather_min", 4);
            int i3 = sharedPreferences.getInt("weather_max", 13);
            int i4 = sharedPreferences.getInt("weather_cur_num", 11);
            String string3 = sharedPreferences.getString("weather_desc", com.blackbearblan.widgets.T.t("Despejado · amplitud térmica"));
            String string4 = sharedPreferences.getString("maps_place", ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            String string5 = sharedPreferences.getString("maps_eta", "18 min");
            String string6 = sharedPreferences.getString("maps_uri", ("geo:0,0?q=" + com.blackbearblan.widgets.Lugar.city() + ""));
            int max = Math.max(8, Math.min(100, ((i4 - i2) * 100) / Math.max(1, i3 - i2)));
            int length = iArr.length;
            int i5 = 0;
            while (true) {
                int i6 = i5;
                if (i6 < length) {
                    int i7 = iArr[i6];
                    RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.gcw_widget_dashboard_cards);
                    remoteViews.setTextViewText(R.id.txt_weather_title, com.blackbearblan.widgets.T.t("Tiempo · ") + string);
                    remoteViews.setTextViewText(R.id.txt_weather_minmax, com.blackbearblan.widgets.T.t("Mín ") + i2 + com.blackbearblan.widgets.T.t("°  ·  Máx ") + i3 + "°");
                    remoteViews.setTextViewText(R.id.txt_weather_temp, string2);
                    remoteViews.setTextViewText(R.id.txt_weather_desc, string3);
                    remoteViews.setProgressBar(R.id.bar_temp_range, 100, max, false);
                    Intent intent2 = new Intent(context, (Class<?>) DashboardCardsWidget.class);
                    intent2.setAction(ACTION_REFRESH_CARDS);
                    PendingIntent broadcast = PendingIntent.getBroadcast(context, (i7 * 10) + 1, intent2, 201326592);
                    remoteViews.setOnClickPendingIntent(R.id.card_weather, broadcast);
                    remoteViews.setTextViewText(R.id.txt_maps_place, string4);
                    remoteViews.setTextViewText(R.id.txt_maps_eta, string5);
                    Intent intent3 = new Intent("android.intent.action.VIEW", Uri.parse(string6));
                    intent3.addFlags(268435456);
                    remoteViews.setOnClickPendingIntent(R.id.card_maps, PendingIntent.getActivity(context, (i7 * 10) + 2, intent3, 201326592));
                    remoteViews.setTextViewText(R.id.txt_battery_pct, String.valueOf(i) + "%");
                    remoteViews.setTextViewText(R.id.txt_battery_status, z ? com.blackbearblan.widgets.T.t("Cargando") : com.blackbearblan.widgets.T.t("En uso"));
                    if (f > 0.0f) {
                        str = String.format(Locale.US, com.blackbearblan.widgets.T.t("%.1f°C · nivel actual"), Float.valueOf(f));
                    } else {
                        str = com.blackbearblan.widgets.T.t("Nivel actual");
                    }
                    remoteViews.setTextViewText(R.id.txt_battery_detail, str);
                    remoteViews.setProgressBar(R.id.bar_battery_level, 100, i, false);
                    remoteViews.setOnClickPendingIntent(R.id.card_battery, broadcast);
                    com.blackbearblan.widgets.Style.u(appWidgetManager, i7, remoteViews);
                    i5 = i6 + 1;
                } else {
                    return;
                }
            }
        }
    }
}

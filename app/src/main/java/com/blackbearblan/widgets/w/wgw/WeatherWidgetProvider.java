package com.blackbearblan.widgets.w.wgw;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class WeatherWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.blackbearblan.widgets.w.wgw.REFRESH";
    private static final String LAT = "40.388";
    private static final String LON = "-3.736";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        onUpdateStatic(context, appWidgetManager, iArr);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        onReceiveStatic(context, intent);
    }

    static void onReceiveStatic(Context context, Intent intent) {
        if (ACTION_REFRESH.equals(intent.getAction()) || "android.appwidget.action.APPWIDGET_UPDATE".equals(intent.getAction())) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            fetchBoth(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherWidgetProvider.class)), appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherCompactProvider.class)));
        }
    }

    static void onUpdateStatic(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        fetchBoth(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherWidgetProvider.class)), appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherCompactProvider.class)));
    }

    private static void fetchBoth(final Context context, final AppWidgetManager manager, final int[] big, final int[] small) {
        new Thread(new Runnable() {
            public void run() {
                org.json.JSONObject json = com.blackbearblan.widgets.Clima.hoy();
                draw(context, manager, big, R.layout.wgw_widget_weather, R.id.widget_root, WeatherWidgetProvider.class, json);
                draw(context, manager, small, R.layout.wgw_widget_weather_compact, R.id.widget_root_compact, WeatherCompactProvider.class, json);
            }
        }).start();
    }

    private static void draw(Context context, AppWidgetManager manager, int[] ids, int layout, int root, Class<?> cls, org.json.JSONObject json) {
        if (ids.length == 0) return;
        android.widget.RemoteViews v = new android.widget.RemoteViews(context.getPackageName(), layout);
        Intent refresh = new Intent(context, cls).setAction(ACTION_REFRESH);
        v.setOnClickPendingIntent(root, android.app.PendingIntent.getBroadcast(context, 81, refresh,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE));
        String state = com.blackbearblan.widgets.T.t("Sin datos"), temp = "--\u00b0", range = com.blackbearblan.widgets.T.t("Toca para actualizar");
        if (json != null) {
            try {
                org.json.JSONObject now = json.getJSONObject("current"), day = json.getJSONObject("daily");
                state = describeCode(now.getInt("weather_code"));
                temp = Math.round(now.getDouble("temperature_2m")) + "\u00b0";
                range = com.blackbearblan.widgets.T.t("M\u00edn ") + Math.round(day.getJSONArray("temperature_2m_min").getDouble(0))
                    + com.blackbearblan.widgets.T.t("\u00b0  M\u00e1x ") + Math.round(day.getJSONArray("temperature_2m_max").getDouble(0)) + "\u00b0";
            } catch (org.json.JSONException ignored) {}
        }
        v.setTextViewText(R.id.tv_cond, state);
        v.setTextViewText(R.id.tv_temp, temp);
        v.setTextViewText(R.id.tv_minmax, range);
        com.blackbearblan.widgets.Style.u(manager, ids, v);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String describeCode(int i) {
        return i == 0 ? com.blackbearblan.widgets.T.t("Despejado") : i <= 3 ? com.blackbearblan.widgets.T.t("Nublado") : i <= 48 ? com.blackbearblan.widgets.T.t("Niebla") : i <= 67 ? com.blackbearblan.widgets.T.t("Lluvia") : i <= 77 ? com.blackbearblan.widgets.T.t("Nieve") : i <= 82 ? com.blackbearblan.widgets.T.t("Chubascos") : com.blackbearblan.widgets.T.t("Tormenta");
    }
}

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
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class Spinoff2SkyWidget extends AppWidgetProvider {
    private static final String ACTION_CYCLE = "com.blackbearblan.widgets.w.s2.SKY_CYCLE_MODE";
    private static final double LAT = 40.388d;
    private static final double LON = -3.733d;
    private static final String PREFS = "spinoff2_sky_prefs";

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_CYCLE.equals(intent.getAction())) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            sharedPreferences.edit().putInt("sky_mode", (sharedPreferences.getInt("sky_mode", 0) + 1) % 3).apply();
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) Spinoff2SkyWidget.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                pintarYActualizarMeteo(context, appWidgetManager, appWidgetIds);
            }
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintarYActualizarMeteo(context, appWidgetManager, iArr);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String describirClima(int i) {
        return i == 0 ? com.blackbearblan.widgets.T.t("Despejado") : (i == 1 || i == 2) ? com.blackbearblan.widgets.T.t("Poco nuboso") : i == 3 ? com.blackbearblan.widgets.T.t("Nublado") : (i == 45 || i == 48) ? com.blackbearblan.widgets.T.t("Niebla") : (i < 51 || i > 57) ? (i < 61 || i > 67) ? (i < 71 || i > 77) ? (i < 80 || i > 82) ? i >= 95 ? com.blackbearblan.widgets.T.t("Tormenta") : "Variable" : com.blackbearblan.widgets.T.t("Chubascos") : com.blackbearblan.widgets.T.t("Nieve") : com.blackbearblan.widgets.T.t("Lluvia") : com.blackbearblan.widgets.T.t("Llovizna");
    }

    private static void pintarYActualizarMeteo(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        pintarDesdePrefs(context, appWidgetManager, iArr);
        new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.s2.Spinoff2SkyWidget.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url("https://api.open-meteo.com/v1/forecast?latitude=40.388&longitude=-3.733&current=temperature_2m,weather_code&timezone=Europe%2FMadrid")).openConnection();
                    httpURLConnection.setConnectTimeout(6000);
                    httpURLConnection.setReadTimeout(6000);
                    httpURLConnection.setRequestMethod("GET");
                    if (httpURLConnection.getResponseCode() == 200) {
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        while (true) {
                            String readLine = bufferedReader.readLine();
                            if (readLine == null) {
                                break;
                            } else {
                                sb.append(readLine);
                            }
                        }
                        bufferedReader.close();
                        JSONObject optJSONObject = new JSONObject(sb.toString()).optJSONObject("current");
                        if (optJSONObject != null) {
                            int round = (int) Math.round(optJSONObject.optDouble("temperature_2m", Double.NaN));
                            int optInt = optJSONObject.optInt("weather_code", -1);
                            if (round > -90 && round < 70 && optInt >= 0) {
                                context.getSharedPreferences(Spinoff2SkyWidget.PREFS, 0).edit().putString("cached_meteo", String.valueOf(round) + "° · " + Spinoff2SkyWidget.describirClima(optInt)).apply();
                                Spinoff2SkyWidget.pintarDesdePrefs(context, appWidgetManager, iArr);
                            }
                        }
                    }
                    httpURLConnection.disconnect();
                } catch (Exception e) {
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintarDesdePrefs(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        String str;
        boolean z = true;
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i = sharedPreferences.getInt("sky_mode", 0);
        String string = sharedPreferences.getString("ubicacion_label", com.blackbearblan.widgets.Lugar.city().toUpperCase());
        String string2 = sharedPreferences.getString("cached_meteo", com.blackbearblan.widgets.T.t("--° · Actualizando"));
        int i2 = Calendar.getInstance().get(11);
        boolean z2 = i2 >= 7 && i2 < 20;
        if (i == 1) {
            str = com.blackbearblan.widgets.T.t("DÍA");
        } else if (i == 2) {
            str = com.blackbearblan.widgets.T.t("NOCHE");
            z = false;
        } else {
            str = "AUTO";
            z = z2;
        }
        Locale locale = com.blackbearblan.widgets.T.locale();
        String upperCase = new SimpleDateFormat("EEE d MMM", locale).format(new Date()).replace(".", "").toUpperCase(locale);
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.s2_widget_spinoff2_sky);
        remoteViews.setTextViewText(R.id.s2s_meta_line, String.valueOf(upperCase) + " · " + string);
        remoteViews.setTextViewText(R.id.s2s_meteo_hero, string2);
        remoteViews.setTextViewText(R.id.s2s_mode_btn, str);
        if (z) {
            remoteViews.setInt(R.id.s2s_root, "setBackgroundResource", R.drawable.s2_s2s_bg_day);
            remoteViews.setInt(R.id.s2s_bar, "setBackgroundResource", R.drawable.s2_s2s_pill_orange);
            remoteViews.setTextViewText(R.id.s2s_time_info, com.blackbearblan.widgets.T.t("Gradiente de día · Toca para alternar modo"));
        } else {
            remoteViews.setInt(R.id.s2s_root, "setBackgroundResource", R.drawable.s2_s2s_bg_night);
            remoteViews.setInt(R.id.s2s_bar, "setBackgroundResource", R.drawable.s2_s2s_pill_blue);
            remoteViews.setTextViewText(R.id.s2s_time_info, com.blackbearblan.widgets.T.t("Gradiente de noche · Toca para alternar modo"));
        }
        remoteViews.setOnClickPendingIntent(R.id.s2s_root, PendingIntent.getBroadcast(context, 601, new Intent(context, (Class<?>) Spinoff2SkyWidget.class).setAction(ACTION_CYCLE), Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728));
        for (int i3 : iArr) {
            com.blackbearblan.widgets.Style.u(appWidgetManager, i3, remoteViews);
        }
    }
}

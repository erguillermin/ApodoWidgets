package com.blackbearblan.widgets.w.csn;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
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
public class ClimaSolNocheWidget extends AppWidgetProvider {
    private static final String ACTION_CYCLE_MODE = "com.blackbearblan.widgets.w.csn.ACTION_CYCLE_MODE";
    private static final double DEFAULT_LAT = 40.388d;
    private static final double DEFAULT_LON = -3.733d;
    private static final String PREFS = "clima_sol_noche_prefs";

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (ACTION_CYCLE_MODE.equals(intent != null ? intent.getAction() : null)) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            sharedPreferences.edit().putInt("mode", (sharedPreferences.getInt("mode", 0) + 1) % 3).apply();
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ClimaSolNocheWidget.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                pintarWidget(context, appWidgetManager, appWidgetIds);
                return;
            }
            return;
        }
        super.onReceive(context, intent);
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintarWidget(context, appWidgetManager, iArr);
            final Context applicationContext = context.getApplicationContext();
            final BroadcastReceiver.PendingResult goAsync = goAsync();
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.csn.ClimaSolNocheWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        SharedPreferences sharedPreferences = applicationContext.getSharedPreferences(ClimaSolNocheWidget.PREFS, 0);
                        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url("https://api.open-meteo.com/v1/forecast?latitude=" + ClimaSolNocheWidget.parseCoord(sharedPreferences.getString("lat", null), ClimaSolNocheWidget.DEFAULT_LAT) + "&longitude=" + ClimaSolNocheWidget.parseCoord(sharedPreferences.getString("lon", null), ClimaSolNocheWidget.DEFAULT_LON) + "&current=temperature_2m,weather_code&timezone=Europe%2FMadrid")).openConnection();
                        httpURLConnection.setConnectTimeout(5000);
                        httpURLConnection.setReadTimeout(5000);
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
                                double optDouble = optJSONObject.optDouble("temperature_2m", -999.0d);
                                int optInt = optJSONObject.optInt("weather_code", -1);
                                if (optDouble > -90.0d && optDouble < 70.0d && optInt >= 0) {
                                    sharedPreferences.edit().putString("last_weather", String.valueOf(Math.round(optDouble)) + "° · " + ClimaSolNocheWidget.estadoClima(optInt)).apply();
                                    ClimaSolNocheWidget.pintarWidget(applicationContext, appWidgetManager, iArr);
                                }
                            }
                        }
                        httpURLConnection.disconnect();
                    } catch (Exception e) {
                    } finally {
                        goAsync.finish();
                    }
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static double parseCoord(String str, double d) {
        if (str != null) {
            try {
                return Double.parseDouble(str);
            } catch (Exception e) {
                return d;
            }
        }
        return d;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String estadoClima(int i) {
        return i == 0 ? com.blackbearblan.widgets.T.t("Despejado") : (i == 1 || i == 2) ? com.blackbearblan.widgets.T.t("Poco nuboso") : i == 3 ? com.blackbearblan.widgets.T.t("Nublado") : (i == 45 || i == 48) ? com.blackbearblan.widgets.T.t("Niebla") : (i < 51 || i > 57) ? (i < 61 || i > 67) ? (i < 71 || i > 77) ? (i < 80 || i > 82) ? i >= 95 ? com.blackbearblan.widgets.T.t("Tormenta") : "Variable" : com.blackbearblan.widgets.T.t("Chubascos") : com.blackbearblan.widgets.T.t("Nieve") : com.blackbearblan.widgets.T.t("Lluvia") : com.blackbearblan.widgets.T.t("Llovizna");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintarWidget(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        String str;
        boolean z = true;
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i = sharedPreferences.getInt("mode", 0);
        String string = sharedPreferences.getString("ubicacion", com.blackbearblan.widgets.Lugar.city().toUpperCase());
        String string2 = sharedPreferences.getString("last_weather", "--°");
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
        String upperCase = new SimpleDateFormat("d MMM", locale).format(new Date()).replace(".", "").toUpperCase(locale);
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.csn_widget_clima_sol_noche);
        remoteViews.setTextViewText(R.id.csn_meta_small, String.valueOf(upperCase) + " · " + string);
        remoteViews.setTextViewText(R.id.csn_weather_big, string2);
        remoteViews.setTextViewText(R.id.csn_mode_badge, str);
        if (z) {
            remoteViews.setInt(R.id.csn_root, "setBackgroundResource", R.drawable.csn_csn_bg_day);
            remoteViews.setInt(R.id.csn_bar, "setBackgroundResource", R.drawable.csn_csn_pill_day);
            remoteViews.setTextViewText(R.id.csn_cycle_hint, com.blackbearblan.widgets.T.t("Sol / Día · Toca para alternar"));
        } else {
            remoteViews.setInt(R.id.csn_root, "setBackgroundResource", R.drawable.csn_csn_bg_night);
            remoteViews.setInt(R.id.csn_bar, "setBackgroundResource", R.drawable.csn_csn_pill_night);
            remoteViews.setTextViewText(R.id.csn_cycle_hint, com.blackbearblan.widgets.T.t("Noche · Toca para alternar"));
        }
        int i3 = 134217728;
        if (Build.VERSION.SDK_INT >= 23) {
            i3 = 201326592;
        }
        remoteViews.setOnClickPendingIntent(R.id.csn_root, PendingIntent.getBroadcast(context, 701, new Intent(context, (Class<?>) ClimaSolNocheWidget.class).setAction(ACTION_CYCLE_MODE), i3));
        for (int i4 : iArr) {
            com.blackbearblan.widgets.Style.u(appWidgetManager, i4, remoteViews);
        }
    }
}

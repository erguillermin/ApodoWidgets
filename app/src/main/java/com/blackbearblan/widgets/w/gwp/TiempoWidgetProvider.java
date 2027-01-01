package com.blackbearblan.widgets.w.gwp;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.RemoteViews;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class TiempoWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH_TIEMPO = "com.blackbearblan.widgets.w.gwp.ACTION_REFRESH_TIEMPO";
    private static final String PREFS = "glass_tiempo_prefs";
    private static final String WEATHER_URL = "https://api.open-meteo.com/v1/forecast?latitude=40.4168&longitude=-3.7038&current_weather=true&hourly=temperature_2m&timezone=Europe%2FMadrid&forecast_days=1";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        for (int i : iArr) {
            renderCached(context, appWidgetManager, i);
        }
        fetchHourlyWeatherAsync(context, null);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        BroadcastReceiver.PendingResult pendingResult = null;
        String action = intent != null ? intent.getAction() : null;
        if ("android.appwidget.action.APPWIDGET_UPDATE".equals(action) || ACTION_REFRESH_TIEMPO.equals(action)) {
            try {
                pendingResult = goAsync();
            } catch (Throwable th) {
            }
        }
        super.onReceive(context, intent);
        if ("android.appwidget.action.APPWIDGET_UPDATE".equals(action) || ACTION_REFRESH_TIEMPO.equals(action)) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) TiempoWidgetProvider.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                for (int i : appWidgetIds) {
                    renderCached(context, appWidgetManager, i);
                }
                fetchHourlyWeatherAsync(context, pendingResult);
                return;
            }
            if (pendingResult != null) {
                pendingResult.finish();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void renderCached(Context context, AppWidgetManager appWidgetManager, int i) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        String string = sharedPreferences.getString("temp", "--°");
        String string2 = sharedPreferences.getString("detail", (com.blackbearblan.widgets.T.t("Actualizando · ") + com.blackbearblan.widgets.Lugar.city() + ""));
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.gwp_widget_tiempo);
        remoteViews.setImageViewBitmap(R.id.tiempo_bg, GlassStyleHelper.buildGlassCardBitmap(900, 460, Color.parseColor("#B85A1E04"), Color.parseColor("#B0B44709"), Color.parseColor("#C43D1403"), Color.parseColor("#66FF9A3C"), Color.parseColor("#66FFD1A3")));
        remoteViews.setTextViewText(R.id.tiempo_temp, string);
        remoteViews.setTextViewText(R.id.tiempo_detalle, string2);
        remoteViews.setOnClickPendingIntent(R.id.tiempo_root, GlassStyleHelper.buildRefreshIntent(context, TiempoWidgetProvider.class, ACTION_REFRESH_TIEMPO, 101));
        remoteViews.setTextViewText(R.id.tiempo_titulo, com.blackbearblan.widgets.Lugar.city().toUpperCase() + (com.blackbearblan.widgets.T.en() ? " · WEATHER" : " · TIEMPO"));
        com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
    }

    private void fetchHourlyWeatherAsync(Context context, final BroadcastReceiver.PendingResult pendingResult) {
        final Context applicationContext = context.getApplicationContext();
        new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.gwp.TiempoWidgetProvider.1
            @Override // java.lang.Runnable
            public void run() {
                HttpsURLConnection httpsURLConnection = null;
                int i = 0;
                try {
                    httpsURLConnection = (HttpsURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(TiempoWidgetProvider.WEATHER_URL)).openConnection();
                    httpsURLConnection.setConnectTimeout(10000);
                    httpsURLConnection.setReadTimeout(10000);
                    httpsURLConnection.setRequestMethod("GET");
                    httpsURLConnection.setRequestProperty("User-Agent", "GlassWidgetsPack/1.0");
                    int responseCode = httpsURLConnection.getResponseCode();
                    if (responseCode == 200) {
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpsURLConnection.getInputStream()));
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
                        JSONObject jSONObject = new JSONObject(sb.toString());
                        JSONObject optJSONObject = jSONObject.optJSONObject("current_weather");
                        double optDouble = optJSONObject != null ? optJSONObject.optDouble("temperature", Double.NaN) : Double.NaN;
                        double optDouble2 = optJSONObject != null ? optJSONObject.optDouble("windspeed", 0.0d) : 0.0d;
                        String str = "";
                        JSONObject optJSONObject2 = jSONObject.optJSONObject("hourly");
                        if (optJSONObject2 != null) {
                            JSONArray optJSONArray = optJSONObject2.optJSONArray("time");
                            JSONArray optJSONArray2 = optJSONObject2.optJSONArray("temperature_2m");
                            if (optJSONArray != null && optJSONArray2 != null && optJSONArray.length() == optJSONArray2.length()) {
                                String format = new SimpleDateFormat("yyyy-MM-dd'T'HH:", Locale.US).format(new Date());
                                int i2 = 0;
                                while (true) {
                                    if (i2 >= optJSONArray.length()) {
                                        break;
                                    }
                                    if (optJSONArray.optString(i2, "").startsWith(format) && i2 + 1 < optJSONArray2.length()) {
                                        str = com.blackbearblan.widgets.T.t(" · Prox. h: ") + ((int) Math.round(optJSONArray2.optDouble(i2 + 1, optDouble))) + "°";
                                        break;
                                    }
                                    i2++;
                                }
                            }
                        }
                        if (!Double.isNaN(optDouble)) {
                            applicationContext.getSharedPreferences(TiempoWidgetProvider.PREFS, 0).edit().putString("temp", String.valueOf(Math.round(optDouble)) + "°").putString("detail", com.blackbearblan.widgets.T.t("Viento ") + Math.round(optDouble2) + " km/h" + str + " · " + new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date())).apply();
                        }
                    } else {
                        applicationContext.getSharedPreferences(TiempoWidgetProvider.PREFS, 0).edit().putString("detail", "HTTP " + responseCode + com.blackbearblan.widgets.T.t(" · Toca (") + new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()) + ")").apply();
                    }
                    if (httpsURLConnection != null) {
                        httpsURLConnection.disconnect();
                    }
                    try {
                        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(applicationContext);
                        int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(applicationContext, (Class<?>) TiempoWidgetProvider.class));
                        if (appWidgetIds != null) {
                            for (int i3 : appWidgetIds) {
                                TiempoWidgetProvider.this.renderCached(applicationContext, appWidgetManager, i3);
                            }
                        }
                    } catch (Throwable th5) {
                    }
                    if (pendingResult != null) {
                        try {
                            pendingResult.finish();
                        } catch (Throwable th6) {
                        }
                    }
                } catch (Throwable error) {
                    if (httpsURLConnection != null) {
                        httpsURLConnection.disconnect();
                    }
                    if (pendingResult != null) {
                        pendingResult.finish();
                    }
                }
            }
        }).start();
    }
}

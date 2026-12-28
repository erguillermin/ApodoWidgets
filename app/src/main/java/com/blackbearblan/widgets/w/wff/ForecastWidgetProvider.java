package com.blackbearblan.widgets.w.wff;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class ForecastWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_NEXT_DAY = "com.blackbearblan.widgets.w.wff.NEXT_DAY";
    private static final String KEY_DAY = "day_offset";
    private static final String KEY_JSON = "cached_json";
    private static final String LAT = "40.388";
    private static final String LON = "-3.736";
    private static final String PREFS = "weather_forecast_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        fetchAndRender(context, appWidgetManager, iArr, false);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) ForecastWidgetProvider.class));
        if (appWidgetIds != null && appWidgetIds.length != 0) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            int i = sharedPreferences.getInt(KEY_DAY, 0);
            if (ACTION_NEXT_DAY.equals(action)) {
                int i2 = (i + 1) % 3;
                sharedPreferences.edit().putInt(KEY_DAY, i2).apply();
                String string = sharedPreferences.getString(KEY_JSON, "");
                if (string.length() > 0) {
                    render(context, appWidgetManager, appWidgetIds, string, i2);
                    return;
                }
            }
            fetchAndRender(context, appWidgetManager, appWidgetIds, true);
        }
    }

    private static void fetchAndRender(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr, boolean z) {
        if (iArr != null && iArr.length != 0) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            final int i = sharedPreferences.getInt(KEY_DAY, 0);
            final String string = sharedPreferences.getString(KEY_JSON, "");
            if (!z && string.length() > 0) {
                render(context, appWidgetManager, iArr, string, i);
            } else {
                new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.wff.ForecastWidgetProvider.1
                    @Override // java.lang.Runnable
                    public void run() {
                        String str;
                        String str2 = string;
                        try {
                            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&current=temperature_2m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=Europe/Madrid&forecast_days=3", ForecastWidgetProvider.LAT, ForecastWidgetProvider.LON))).openConnection();
                            httpURLConnection.setConnectTimeout(6000);
                            httpURLConnection.setReadTimeout(6000);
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
                            httpURLConnection.disconnect();
                            if (sb.length() > 0) {
                                str = sb.toString();
                                try {
                                    context.getSharedPreferences(ForecastWidgetProvider.PREFS, 0).edit().putString(ForecastWidgetProvider.KEY_JSON, str).apply();
                                } catch (Exception e) {
                                }
                            } else {
                                str = str2;
                            }
                        } catch (Exception e2) {
                            str = str2;
                        }
                        ForecastWidgetProvider.render(context, appWidgetManager, iArr, str, i);
                    }
                }).start();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void render(Context context, AppWidgetManager appWidgetManager, int[] iArr, String str, int i) {
        String str2;
        String str3;
        if (i == 0) {
            str2 = com.blackbearblan.widgets.T.t("Hoy");
        } else {
            str2 = i == 1 ? com.blackbearblan.widgets.T.t("Mañana") : com.blackbearblan.widgets.T.t("Pasado");
        }
        str3 = "3°";
        String str4 = com.blackbearblan.widgets.T.t("Mín 1°  Máx 14°");
        String str5 = com.blackbearblan.widgets.T.t("Nublado");
        try {
            Matcher matcher = Pattern.compile("\"current\":\\{[^}]*?\"temperature_2m\":(-?[0-9]+(?:\\.[0-9]+)?)").matcher(str);
            Matcher matcher2 = Pattern.compile("\"current\":\\{[^}]*?\"weather_code\":([0-9]+)").matcher(str);
            float[] parseFloatArray = parseFloatArray(str, "temperature_2m_max");
            float[] parseFloatArray2 = parseFloatArray(str, "temperature_2m_min");
            int[] parseIntArray = parseIntArray(str);
            if (i == 0) {
                str3 = matcher.find() ? String.valueOf(Math.round(Float.parseFloat(matcher.group(1)))) + "°" : "3°";
                if (matcher2.find()) {
                    str5 = describeCode(Integer.parseInt(matcher2.group(1)));
                }
            } else {
                if (parseFloatArray != null && i < parseFloatArray.length) {
                    str3 = String.valueOf(Math.round(parseFloatArray[i])) + "°";
                }
                if (parseIntArray != null && i < parseIntArray.length) {
                    str5 = describeCode(parseIntArray[i]);
                }
            }
            if (parseFloatArray2 != null && parseFloatArray != null && i < parseFloatArray2.length && i < parseFloatArray.length) {
                str4 = com.blackbearblan.widgets.T.t("Mín ") + Math.round(parseFloatArray2[i]) + com.blackbearblan.widgets.T.t("°  Máx ") + Math.round(parseFloatArray[i]) + "°";
            }
        } catch (Exception e) {
        }
        Intent intent = new Intent(context, (Class<?>) ForecastWidgetProvider.class);
        intent.setAction(ACTION_NEXT_DAY);
        PendingIntent broadcast = PendingIntent.getBroadcast(context, 202, intent, 201326592);
        for (int i2 : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.wff_widget_forecast);
            remoteViews.setTextViewText(R.id.tv_temp, str3);
            remoteViews.setTextViewText(R.id.tv_minmax, str4);
            remoteViews.setTextViewText(R.id.tv_cond, String.valueOf(str5) + " · " + str2);
            remoteViews.setOnClickPendingIntent(R.id.widget_root, broadcast);
            com.blackbearblan.widgets.Style.u(appWidgetManager, i2, remoteViews);
        }
    }

    private static float[] parseFloatArray(String str, String str2) {
        Matcher matcher = Pattern.compile("\"" + str2 + "\":\\[([^\\]]+)\\]").matcher(str);
        if (!matcher.find()) {
            return null;
        }
        String[] split = matcher.group(1).split(",");
        float[] fArr = new float[split.length];
        for (int i = 0; i < split.length; i++) {
            fArr[i] = Float.parseFloat(split[i].trim());
        }
        return fArr;
    }

    private static int[] parseIntArray(String str) {
        int indexOf = str.indexOf("\"daily\":");
        if (indexOf >= 0) {
            str = str.substring(indexOf);
        }
        Matcher matcher = Pattern.compile("\"weather_code\":\\[([^\\]]+)\\]").matcher(str);
        if (!matcher.find()) {
            return null;
        }
        String[] split = matcher.group(1).split(",");
        int[] iArr = new int[split.length];
        for (int i = 0; i < split.length; i++) {
            iArr[i] = Integer.parseInt(split[i].trim());
        }
        return iArr;
    }

    private static String describeCode(int i) {
        return i == 0 ? com.blackbearblan.widgets.T.t("Despejado") : i <= 3 ? com.blackbearblan.widgets.T.t("Nublado") : i <= 48 ? com.blackbearblan.widgets.T.t("Niebla") : i <= 67 ? com.blackbearblan.widgets.T.t("Lluvia") : i <= 77 ? com.blackbearblan.widgets.T.t("Nieve") : i <= 82 ? com.blackbearblan.widgets.T.t("Chubascos") : com.blackbearblan.widgets.T.t("Tormenta");
    }
}

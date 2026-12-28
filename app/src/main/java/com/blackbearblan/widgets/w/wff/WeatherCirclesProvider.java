package com.blackbearblan.widgets.w.wff;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class WeatherCirclesProvider extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.blackbearblan.widgets.w.wff.REFRESH_CIRCLES";
    private static final String LAT = "40.388";
    private static final String LON = "-3.736";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        updateCircles(context, appWidgetManager, iArr);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        AppWidgetManager appWidgetManager;
        int[] appWidgetIds;
        super.onReceive(context, intent);
        if ((ACTION_REFRESH.equals(intent.getAction()) || "android.appwidget.action.APPWIDGET_UPDATE".equals(intent.getAction())) && (appWidgetIds = (appWidgetManager = AppWidgetManager.getInstance(context)).getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherCirclesProvider.class))) != null && appWidgetIds.length > 0) {
            updateCircles(context, appWidgetManager, appWidgetIds);
        }
    }

    private static void updateCircles(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.wff.WeatherCirclesProvider.1
            @Override // java.lang.Runnable
            public void run() {
                String[] strArr = new String[5];
                strArr[0] = "14°";
                strArr[1] = "15°";
                strArr[2] = "12°";
                strArr[3] = "13°";
                strArr[4] = "14°";
                int[] iArr2 = new int[5];
                iArr2[0] = 2;
                iArr2[2] = 61;
                iArr2[3] = 2;
                iArr2[4] = 1;
                String[] strArr2 = new String[5];
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEE", com.blackbearblan.widgets.T.locale());
                Calendar calendar = Calendar.getInstance();
                for (int i = 0; i < 5; i++) {
                    if (i == 0) {
                        strArr2[i] = com.blackbearblan.widgets.T.t("Hoy");
                    } else {
                        String replace = simpleDateFormat.format(new Date(calendar.getTimeInMillis())).replace(".", "");
                        if (replace.length() > 0) {
                            strArr2[i] = String.valueOf(replace.substring(0, 1).toUpperCase(com.blackbearblan.widgets.T.locale())) + replace.substring(1, Math.min(3, replace.length()));
                        } else {
                            strArr2[i] = com.blackbearblan.widgets.T.t("Día ") + (i + 1);
                        }
                    }
                    calendar.add(6, 1);
                }
                try {
                    HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&daily=weather_code,temperature_2m_max&timezone=Europe/Madrid&forecast_days=5", WeatherCirclesProvider.LAT, WeatherCirclesProvider.LON))).openConnection();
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
                    String sb2 = sb.toString();
                    Matcher matcher = Pattern.compile("\"temperature_2m_max\":\\[([^\\]]+)\\]").matcher(sb2);
                    if (matcher.find()) {
                        String[] split = matcher.group(1).split(",");
                        for (int i2 = 0; i2 < Math.min(5, split.length); i2++) {
                            strArr[i2] = String.valueOf(Math.round(Float.parseFloat(split[i2].trim()))) + "°";
                        }
                    }
                    int indexOf = sb2.indexOf("\"daily\":");
                    if (indexOf >= 0) {
                        sb2 = sb2.substring(indexOf);
                    }
                    Matcher matcher2 = Pattern.compile("\"weather_code\":\\[([^\\]]+)\\]").matcher(sb2);
                    if (matcher2.find()) {
                        String[] split2 = matcher2.group(1).split(",");
                        for (int i3 = 0; i3 < Math.min(5, split2.length); i3++) {
                            iArr2[i3] = Integer.parseInt(split2[i3].trim());
                        }
                    }
                } catch (Exception e) {
                }
                int[] iArr3 = {R.id.c1_temp, R.id.c2_temp, R.id.c3_temp, R.id.c4_temp, R.id.c5_temp};
                int[] iArr4 = {R.id.c1_icon, R.id.c2_icon, R.id.c3_icon, R.id.c4_icon, R.id.c5_icon};
                int[] iArr5 = {R.id.c1_label, R.id.c2_label, R.id.c3_label, R.id.c4_label, R.id.c5_label};
                Intent intent = new Intent(context, (Class<?>) WeatherCirclesProvider.class);
                intent.setAction(WeatherCirclesProvider.ACTION_REFRESH);
                PendingIntent broadcast = PendingIntent.getBroadcast(context, 303, intent, 201326592);
                for (int i4 : iArr) {
                    RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.wff_widget_circles);
                    for (int i5 = 0; i5 < 5; i5++) {
                        remoteViews.setTextViewText(iArr3[i5], strArr[i5]);
                        remoteViews.setImageViewResource(iArr4[i5], WeatherCirclesProvider.iconForCode(iArr2[i5]));
                        remoteViews.setTextViewText(iArr5[i5], strArr2[i5]);
                    }
                    remoteViews.setOnClickPendingIntent(R.id.widget_circles_root, broadcast);
                    com.blackbearblan.widgets.Style.u(appWidgetManager, i4, remoteViews);
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int iconForCode(int i) {
        return i <= 1 ? R.drawable.wff_ic_sun_mini : i <= 48 ? R.drawable.wff_ic_cloud_mini : R.drawable.wff_ic_rain_mini;
    }
}

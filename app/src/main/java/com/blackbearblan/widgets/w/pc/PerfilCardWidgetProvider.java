package com.blackbearblan.widgets.w.pc;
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
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class PerfilCardWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_TAB_HOME = "com.blackbearblan.widgets.w.pc.TAB_HOME";
    public static final String ACTION_TAB_MAIL = "com.blackbearblan.widgets.w.pc.TAB_MAIL";
    public static final String ACTION_TAB_WEATHER = "com.blackbearblan.widgets.w.pc.TAB_WEATHER";
    private static final String KEY_FETCH_TS = "fetch_ts";
    private static final String KEY_MAX = "temp_max";
    private static final String KEY_MIN = "temp_min";
    private static final String KEY_TAB = "active_tab";
    private static final String KEY_TEMP = "temp_now";
    private static final String PREFS_NAME = "perfil_card_independiente_prefs";
    private static final String URL_BEHANCE = "https://www.behance.net/";
    private static final String URL_X = "https://x.com/Blackbearblan";
    private static final String WEATHER_URL = "https://api.open-meteo.com/v1/forecast?latitude=40.388&longitude=-3.739&current=temperature_2m&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FMadrid";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        for (int i : iArr) {
            actualizarWidget(context, appWidgetManager, i);
        }
        refrescarClimaSiToca(context.getApplicationContext());
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, 0);
            if (ACTION_TAB_HOME.equals(action)) {
                sharedPreferences.edit().putString(KEY_TAB, "home").apply();
            } else if (ACTION_TAB_MAIL.equals(action)) {
                sharedPreferences.edit().putString(KEY_TAB, "mail").apply();
            } else if (ACTION_TAB_WEATHER.equals(action)) {
                sharedPreferences.edit().putString(KEY_TAB, "weather").apply();
                refrescarClimaSiToca(context.getApplicationContext());
            } else {
                return;
            }
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) PerfilCardWidgetProvider.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                onUpdate(context, appWidgetManager, appWidgetIds);
            }
        }
    }

    private static void refrescarClimaSiToca(final Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, 0);
        if (System.currentTimeMillis() - sharedPreferences.getLong(KEY_FETCH_TS, 0L) >= 900000 || !sharedPreferences.contains(KEY_TEMP)) {
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.pc.PerfilCardWidgetProvider.1
                @Override // java.lang.Runnable
                public void run() {
                    Throwable th;
                    HttpURLConnection httpURLConnection;
                    HttpURLConnection httpURLConnection2;
                    try {
                        httpURLConnection2 = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(PerfilCardWidgetProvider.WEATHER_URL)).openConnection();
                        try {
                            httpURLConnection2.setConnectTimeout(6000);
                            httpURLConnection2.setReadTimeout(6000);
                            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection2.getInputStream()));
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
                            String sb2 = sb.toString();
                            String extractFirstNumber = PerfilCardWidgetProvider.extractFirstNumber(sb2, "\"current\"\\s*:\\s*\\{[^}]*\"temperature_2m\"\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?)");
                            String extractFirstNumber2 = PerfilCardWidgetProvider.extractFirstNumber(sb2, "\"temperature_2m_max\"\\s*:\\s*\\[\\s*(-?[0-9]+(?:\\.[0-9]+)?)");
                            String extractFirstNumber3 = PerfilCardWidgetProvider.extractFirstNumber(sb2, "\"temperature_2m_min\"\\s*:\\s*\\[\\s*(-?[0-9]+(?:\\.[0-9]+)?)");
                            if (extractFirstNumber != null) {
                                context.getSharedPreferences(PerfilCardWidgetProvider.PREFS_NAME, 0).edit().putString(PerfilCardWidgetProvider.KEY_TEMP, String.valueOf(Math.round(Float.parseFloat(extractFirstNumber))) + "°C").putString(PerfilCardWidgetProvider.KEY_MAX, extractFirstNumber2 != null ? String.valueOf(Math.round(Float.parseFloat(extractFirstNumber2))) + "°" : "--°").putString(PerfilCardWidgetProvider.KEY_MIN, extractFirstNumber3 != null ? String.valueOf(Math.round(Float.parseFloat(extractFirstNumber3))) + "°" : "--°").putLong(PerfilCardWidgetProvider.KEY_FETCH_TS, System.currentTimeMillis()).apply();
                                AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
                                int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) PerfilCardWidgetProvider.class));
                                if (appWidgetIds != null && appWidgetIds.length > 0) {
                                    for (int i : appWidgetIds) {
                                        PerfilCardWidgetProvider.actualizarWidget(context, appWidgetManager, i);
                                    }
                                }
                            }
                            if (httpURLConnection2 != null) {
                                httpURLConnection2.disconnect();
                            }
                        } catch (Exception e) {
                            if (httpURLConnection2 != null) {
                                httpURLConnection2.disconnect();
                            }
                        } catch (Throwable th2) {
                            th = th2;
                            httpURLConnection = httpURLConnection2;
                            if (httpURLConnection != null) {
                                httpURLConnection.disconnect();
                                throw th;
                            }
                            throw th;
                        }
                    } catch (Exception e2) {
                        httpURLConnection2 = null;
                    } catch (Throwable th3) {
                        th = th3;
                        httpURLConnection = null;
                    }
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String extractFirstNumber(String str, String str2) {
        Matcher matcher = Pattern.compile(str2).matcher(str);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void actualizarWidget(Context context, AppWidgetManager appWidgetManager, int i) {
        int i2;
        int i3;
        int i4;
        int i5 = R.drawable.pc_bg_tab_active;
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.pc_widget_perfil_card);
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, 0);
        String string = sharedPreferences.getString(KEY_TAB, "home");
        remoteViews.setImageViewResource(R.id.img_avatar, R.drawable.pc_avatar_perfil);
        remoteViews.setImageViewResource(R.id.btn_tab_home, R.drawable.pc_ic_nav_home);
        remoteViews.setImageViewResource(R.id.btn_tab_mail, R.drawable.pc_ic_nav_mail);
        remoteViews.setImageViewResource(R.id.btn_tab_weather, R.drawable.pc_ic_nav_weather);
        remoteViews.setImageViewResource(R.id.btn_icono_x, R.drawable.pc_ic_x_line);
        remoteViews.setImageViewResource(R.id.btn_icono_behance, R.drawable.pc_ic_behance_line);
        remoteViews.setInt(R.id.btn_tab_home, "setBackgroundResource", "home".equals(string) ? R.drawable.pc_bg_tab_active : R.drawable.pc_pill_translucent);
        remoteViews.setInt(R.id.btn_tab_mail, "setBackgroundResource", "mail".equals(string) ? R.drawable.pc_bg_tab_active : R.drawable.pc_pill_translucent);
        if (!"weather".equals(string)) {
            i5 = R.drawable.pc_pill_translucent;
        }
        remoteViews.setInt(R.id.btn_tab_weather, "setBackgroundResource", i5);
        boolean dark = com.blackbearblan.widgets.Style.dark(context, PerfilCardWidgetProvider.class.getName());
        remoteViews.setInt(R.id.btn_tab_home, "setColorFilter", dark && !"home".equals(string) ? 0xFF26262C : 0);
        remoteViews.setInt(R.id.btn_tab_mail, "setColorFilter", dark && !"mail".equals(string) ? 0xFF26262C : 0);
        remoteViews.setInt(R.id.btn_tab_weather, "setColorFilter", dark && !"weather".equals(string) ? 0xFF26262C : 0);
        remoteViews.setViewVisibility(R.id.vista_home, "home".equals(string) ? 0 : 8);
        remoteViews.setViewVisibility(R.id.vista_mail, "mail".equals(string) ? 0 : 8);
        remoteViews.setViewVisibility(R.id.vista_weather, "weather".equals(string) ? 0 : 8);
        Intent registerReceiver = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        if (registerReceiver == null) {
            i2 = -1;
            i3 = 100;
            i4 = -1;
        } else {
            i4 = registerReceiver.getIntExtra("level", -1);
            i3 = registerReceiver.getIntExtra("scale", 100);
            i2 = registerReceiver.getIntExtra("status", -1);
        }
        int i6 = (i4 < 0 || i3 <= 0) ? 0 : (i4 * 100) / i3;
        boolean z = i2 == 2 || i2 == 5;
        remoteViews.setTextViewText(R.id.txt_bateria_pct, com.blackbearblan.widgets.T.t("Batería: ") + i6 + "%");
        remoteViews.setTextViewText(R.id.txt_bateria_estado, z ? com.blackbearblan.widgets.T.t("Cargando ahora") : com.blackbearblan.widgets.T.t("Con batería"));
        String string2 = sharedPreferences.getString(KEY_TEMP, "--°C");
        String string3 = sharedPreferences.getString(KEY_MAX, "--°");
        String string4 = sharedPreferences.getString(KEY_MIN, "--°");
        remoteViews.setTextViewText(R.id.txt_clima_ubi, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
        remoteViews.setTextViewText(R.id.txt_clima_temp, com.blackbearblan.widgets.T.t("Actual: ") + string2);
        remoteViews.setTextViewText(R.id.txt_clima_minmax, com.blackbearblan.widgets.T.t("Hoy — Máx: ") + string3 + com.blackbearblan.widgets.T.t("  ·  Mín: ") + string4);
        remoteViews.setOnClickPendingIntent(R.id.btn_tab_home, broadcastIntent(context, i + 1, ACTION_TAB_HOME));
        remoteViews.setOnClickPendingIntent(R.id.btn_tab_mail, broadcastIntent(context, i + 2, ACTION_TAB_MAIL));
        remoteViews.setOnClickPendingIntent(R.id.btn_tab_weather, broadcastIntent(context, i + 3, ACTION_TAB_WEATHER));
        remoteViews.setOnClickPendingIntent(R.id.btn_icono_x, PendingIntent.getActivity(context, i + 4, new Intent("android.intent.action.VIEW", Uri.parse(URL_X)), 201326592));
        remoteViews.setOnClickPendingIntent(R.id.btn_icono_behance, PendingIntent.getActivity(context, i + 5, new Intent("android.intent.action.VIEW", Uri.parse(URL_BEHANCE)), 201326592));
        com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
    }

    private static PendingIntent broadcastIntent(Context context, int i, String str) {
        Intent intent = new Intent(context, (Class<?>) PerfilCardWidgetProvider.class);
        intent.setAction(str);
        return PendingIntent.getBroadcast(context, i, intent, 201326592);
    }
}

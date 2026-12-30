package com.blackbearblan.widgets.w.rd;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.RemoteViews;

/* loaded from: classes.dex */
public class RailDockWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_TAB_HOME = "com.blackbearblan.widgets.w.rd.TAB_HOME";
    public static final String ACTION_TAB_MAIL = "com.blackbearblan.widgets.w.rd.TAB_MAIL";
    public static final String ACTION_TAB_WEATHER = "com.blackbearblan.widgets.w.rd.TAB_WEATHER";
    private static final String KEY_TAB = "active_tab";
    private static final String PREFS_NAME = "rail_dock_prefs";
    private static final String URL_BEHANCE = "https://www.behance.net/";
    private static final String URL_X = "https://x.com/Blackbearblan";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        for (int i : iArr) {
            actualizarWidget(context, appWidgetManager, i);
        }
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, 0);
            if (ACTION_TAB_HOME.equals(action)) {
                sharedPreferences.edit().putString(KEY_TAB, "home").commit();
            } else if (ACTION_TAB_MAIL.equals(action)) {
                sharedPreferences.edit().putString(KEY_TAB, "mail").commit();
            } else if (ACTION_TAB_WEATHER.equals(action)) {
                sharedPreferences.edit().putString(KEY_TAB, "weather").commit();
            } else {
                return;
            }
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) RailDockWidgetProvider.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                for (int i : appWidgetIds) {
                    actualizarWidget(context, appWidgetManager, i);
                }
            }
        }
    }

    private static void actualizarWidget(Context context, AppWidgetManager appWidgetManager, int i) {
        int i2 = R.drawable.rd_bg_tab_active;
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.rd_widget_rail_dock);
        String string = context.getSharedPreferences(PREFS_NAME, 0).getString(KEY_TAB, "home");
        remoteViews.setImageViewResource(R.id.img_avatar, R.drawable.rd_avatar_perfil);
        remoteViews.setImageViewResource(R.id.btn_tab_home, R.drawable.rd_ic_nav_home);
        remoteViews.setImageViewResource(R.id.btn_tab_mail, R.drawable.rd_ic_nav_mail);
        remoteViews.setImageViewResource(R.id.btn_tab_weather, R.drawable.rd_ic_nav_weather);
        remoteViews.setImageViewResource(R.id.btn_icono_x, R.drawable.rd_ic_x_line);
        remoteViews.setImageViewResource(R.id.btn_icono_behance, R.drawable.rd_ic_behance_line);
        remoteViews.setInt(R.id.btn_tab_home, "setBackgroundResource", "home".equals(string) ? R.drawable.rd_bg_tab_active : R.drawable.rd_pill_translucent);
        remoteViews.setInt(R.id.btn_tab_mail, "setBackgroundResource", "mail".equals(string) ? R.drawable.rd_bg_tab_active : R.drawable.rd_pill_translucent);
        if (!"weather".equals(string)) {
            i2 = R.drawable.rd_pill_translucent;
        }
        remoteViews.setInt(R.id.btn_tab_weather, "setBackgroundResource", i2);
        boolean dark = com.blackbearblan.widgets.Style.dark(context, RailDockWidgetProvider.class.getName());
        remoteViews.setInt(R.id.btn_tab_home, "setColorFilter", dark && !"home".equals(string) ? 0xFF26262C : 0);
        remoteViews.setInt(R.id.btn_tab_mail, "setColorFilter", dark && !"mail".equals(string) ? 0xFF26262C : 0);
        remoteViews.setInt(R.id.btn_tab_weather, "setColorFilter", dark && !"weather".equals(string) ? 0xFF26262C : 0);
        if ("mail".equals(string)) {
            remoteViews.setTextViewText(R.id.txt_pildora_cabecera, com.blackbearblan.widgets.T.t("Gmail · Últimos 3 correos"));
            remoteViews.setTextViewText(R.id.txt_pildora_cuerpo, com.blackbearblan.widgets.T.t("1. Sin sincronizar — Conecta fuente local\n2. Correo #2 — Pendiente\n3. Correo #3 — Pendiente"));
        } else if ("weather".equals(string)) {
            remoteViews.setTextViewText(R.id.txt_pildora_cabecera, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            remoteViews.setTextViewText(R.id.txt_pildora_cuerpo, com.blackbearblan.widgets.T.t("Hoy · Máx: --°  ·  Mín: --°\nEstado: Sin proveedor meteorológico en APK"));
        } else {
            remoteViews.setTextViewText(R.id.txt_pildora_cabecera, com.blackbearblan.widgets.T.t("Estado del sistema"));
            remoteViews.setTextViewText(R.id.txt_pildora_cuerpo, com.blackbearblan.widgets.T.t("Batería: consulta rápida activa\nTiempo en pantalla: no expuesto por API de widget sin permisos especiales"));
        }
        remoteViews.setOnClickPendingIntent(R.id.btn_tab_home, broadcastIntent(context, (i * 10) + 1, ACTION_TAB_HOME));
        remoteViews.setOnClickPendingIntent(R.id.btn_tab_mail, broadcastIntent(context, (i * 10) + 2, ACTION_TAB_MAIL));
        remoteViews.setOnClickPendingIntent(R.id.btn_tab_weather, broadcastIntent(context, (i * 10) + 3, ACTION_TAB_WEATHER));
        remoteViews.setOnClickPendingIntent(R.id.btn_icono_x, PendingIntent.getActivity(context, (i * 10) + 4, new Intent("android.intent.action.VIEW", Uri.parse(URL_X)), 201326592));
        remoteViews.setOnClickPendingIntent(R.id.btn_icono_behance, PendingIntent.getActivity(context, (i * 10) + 5, new Intent("android.intent.action.VIEW", Uri.parse(URL_BEHANCE)), 201326592));
        com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
    }

    private static PendingIntent broadcastIntent(Context context, int i, String str) {
        Intent intent = new Intent(context, (Class<?>) RailDockWidgetProvider.class);
        intent.setAction(str);
        return PendingIntent.getBroadcast(context, i, intent, 201326592);
    }
}

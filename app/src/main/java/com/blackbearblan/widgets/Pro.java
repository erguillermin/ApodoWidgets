package com.blackbearblan.widgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.widget.RemoteViews;
import android.widget.Toast;

/** Que es gratis y que es Pro. Todo lo que se pinta en un widget pasa por aqui. */
public final class Pro {
    private Pro() {}

    private static final String[] FREE = {".RelojWidget", ".AlarmaWidget", ".Spinoff2CalendarWidget",
        ".ClimaPanelCardWidget", ".BateriaWidgetProvider", ".MusicaWidget"};

    /** La version de prueba: es la unica en la que se puede activar Pro sin pagar. */
    static boolean testing(Context c) {
        return (c.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    public static boolean has(Context c) {
        return c != null && testing(c) && c.getSharedPreferences("pro", 0).getBoolean("on", false);
    }

    static boolean free(String widget) {
        for (String f : FREE) if (widget.endsWith(f)) return true;
        return false;
    }

    static boolean locked(Context c, String widget) {
        return !free(widget) && !has(c);
    }

    /** Lleva a la tarjeta "Hazte Pro". */
    private static Intent card(Context c) {
        return new Intent(c, MainActivity.class).putExtra("tab", 1)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    }

    public static void open(Context c) {
        Toast.makeText(c, Lang.t("Disponible en Pro"), Toast.LENGTH_SHORT).show();
        c.startActivity(card(c));
    }

    private static boolean locked(AppWidgetManager m, int id) {
        Context c = WidgetApp.context;
        if (c == null) return false;
        AppWidgetProviderInfo info = m.getAppWidgetInfo(id);
        return info != null && locked(c, info.provider.getClassName());
    }

    private static RemoteViews padlock() {
        Context c = WidgetApp.context;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.pro_candado);
        v.setTextViewText(R.id.pro_titulo, Lang.t("Widget Pro"));
        v.setTextViewText(R.id.pro_texto, Lang.t("Toca para desbloquear"));
        v.setOnClickPendingIntent(R.id.pro_raiz, PendingIntent.getActivity(c, 900, card(c),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }

    public static void update(AppWidgetManager m, int id, RemoteViews v) {
        m.updateAppWidget(id, locked(m, id) ? padlock() : v);
    }

    public static void update(AppWidgetManager m, int[] ids, RemoteViews v) {
        for (int id : ids) update(m, id, v);
    }

    public static void partial(AppWidgetManager m, int id, RemoteViews v) {
        if (!locked(m, id)) m.partiallyUpdateAppWidget(id, v);
    }

    public static void partial(AppWidgetManager m, int[] ids, RemoteViews v) {
        for (int id : ids) partial(m, id, v);
    }

    /** Solo en la version de prueba: cambia entre gratis y Pro y repinta los widgets. */
    static void set(Context c, boolean on) {
        c.getSharedPreferences("pro", 0).edit().putBoolean("on", on).commit();
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (AppWidgetProviderInfo p : m.getInstalledProviders()) {
            if (!p.provider.getPackageName().equals(c.getPackageName())) continue;
            ComponentName name = p.provider;
            int[] ids = m.getAppWidgetIds(name);
            if (ids.length > 0)
                c.sendBroadcast(new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(name)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
        }
    }
}

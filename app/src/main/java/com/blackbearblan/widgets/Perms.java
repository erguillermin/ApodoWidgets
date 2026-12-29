package com.blackbearblan.widgets;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.view.View;
import android.widget.RemoteViews;

/** Pone un candado en el widget al que le falta un permiso; al tocarlo se abre donde se concede. */
public final class Perms {
    private static boolean gmail(String cls) {
        return cls.contains(".w.gml.") || cls.endsWith(".rw.Rail") || cls.endsWith(".MensajesWidgetProvider");
    }

    private static boolean weather(String cls) {
        return cls.matches(".*\\.w\\.(cg|ccb|c1|c3|tcu|wgw|wff|pt|gcw|med|hoy|detalles)\\..*") || cls.endsWith(".TiempoWidgetProvider")
            || cls.endsWith(".Spinoff2SkyWidget") || cls.endsWith(".rw.Rail");
    }

    static boolean notificationsAllowed(Context c) {
        String on = android.provider.Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        return on != null && on.contains(c.getPackageName() + "/");
    }

    public static void mark(Context c, String cls, RemoteViews v) {
        Intent open = null;
        int code = 0;
        if ((cls.endsWith(".MusicaWidget") || cls.endsWith(".TarjetaWidget") || cls.endsWith(".VinilWidget") || cls.endsWith(".BibliotecaWidget") || cls.endsWith(".KaraokeWidget")) && !notificationsAllowed(c)) {
            open = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
            code = 73;
        } else if (gmail(cls) && !notificationsAllowed(c) && !Imap.connected(c)) {
            open = new Intent(c, GmailSetupActivity.class).putExtra("direct", true);
            code = 71;
        } else if (weather(cls) && !Lugar.prefs(c).contains("lat")) {
            open = new Intent(c, LugarActivity.class);
            code = 72;
        }
        v.setViewVisibility(R.id.w_perm, open == null ? View.GONE : View.VISIBLE);
        if (open != null) {
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            v.setOnClickPendingIntent(R.id.w_perm, PendingIntent.getActivity(c, code, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
    }

    /** Pone o quita los candados de todos los widgets colocados. */
    public static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (AppWidgetProviderInfo info : m.getInstalledProviders()) {
            if (!info.provider.getPackageName().equals(c.getPackageName())) continue;
            int[] ids = m.getAppWidgetIds(info.provider);
            if (ids.length == 0) continue;
            RemoteViews v = new RemoteViews(c.getPackageName(), info.initialLayout);
            mark(c, info.provider.getClassName(), v);
            com.blackbearblan.widgets.Pro.partial(m, ids, v);
        }
    }
}

package com.blackbearblan.widgets.w.cg;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.Perms;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

/** La tarjeta del tiempo: casillas, barras y un boton que la amplia. */
public class ClimaPanelCardWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager m, int[] ids) {
        final Context c = context.getApplicationContext();
        draw(c);
        if (!TarjetaClima.old(c)) return;
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    if (TarjetaClima.load(c)) draw(c);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    /** La muestra del menu de widgets. */
    public static Bitmap picture(Context c) {
        TarjetaClima.dots = TarjetaClima.prefs(c).getBoolean("puntos", true);
        return TarjetaClima.widget(720, 840, 2, TarjetaClima.sample(), com.blackbearblan.widgets.Lang.english(c), false, 100);
    }

    static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, ClimaPanelCardWidget.class));
        if (ids.length == 0) return;
        TarjetaClima.Info s = TarjetaClima.read(c, Lugar.city());
        boolean dark = TarjetaClima.prefs(c).getBoolean("negro", false);
        int opacity = TarjetaClima.prefs(c).getInt("opacidad", 92);
        TarjetaClima.dots = TarjetaClima.prefs(c).getBoolean("puntos", true);
        float sharp = Math.min(c.getResources().getDisplayMetrics().density, 2.2f);
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0), high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide < 100) wide = 330;
            if (high < 100) high = 390;
            float k = sharp * Math.min(1.1f, Math.min(wide / 330f, high / 360f));
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.tt_widget);
            v.setImageViewBitmap(R.id.tt_art, TarjetaClima.widget(Math.round(wide * sharp), Math.round(high * sharp), k, s, T.en(), dark, opacity));
            PendingIntent open = PendingIntent.getActivity(c, 62000,
                new Intent(c, TarjetaClimaActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.tt_abrir, open);
            v.setOnClickPendingIntent(R.id.tt_art, open);
            Perms.mark(c, ClimaPanelCardWidget.class.getName(), v);
            com.blackbearblan.widgets.Pro.update(m, id, v);
        }
    }
}

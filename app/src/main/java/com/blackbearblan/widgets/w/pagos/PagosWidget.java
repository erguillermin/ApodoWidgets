package com.blackbearblan.widgets.w.pagos;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

import java.util.List;

/** El widget de tarjetas: tocar abre la pantalla completa, los tres puntos abren sus ajustes. */
public class PagosWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    /** La muestra del menu de widgets. */
    public static Bitmap picture(Context c) {
        Tarjetas.Card card = new Tarjetas.Card();
        card.type = "Visa";
        card.last = "1234";
        card.name = com.blackbearblan.widgets.Lang.english(c) ? "Your name" : "Tu nombre";
        return Tarjetas.widget(720, 500, card, 55, 100, 1, 0, com.blackbearblan.widgets.Lang.english(c));
    }

    static void draw(Context c) {
        draw(c, PagosWidget.class, false);
        draw(c, TarjetaFotoWidget.class, true);
    }

    private static void draw(Context c, Class<?> widget, boolean photo) {
        String store = Tarjetas.store(photo);
        int code = photo ? 63010 : 63000;
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, widget));
        if (ids.length == 0) return;
        List<Tarjetas.Card> all = Tarjetas.all(c, store);
        int at = all.isEmpty() ? 0 : Tarjetas.prefs(c, store).getInt("actual", 0) % all.size();
        Tarjetas.Card card = all.isEmpty() ? null : all.get(at);
        float sharp = Math.min(c.getResources().getDisplayMetrics().density, 2.2f);
        PendingIntent settings = PendingIntent.getActivity(c, code,
            new Intent(c, PagosActivity.class).putExtra("foto", photo).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent full = PendingIntent.getActivity(c, code + 2,
            new Intent(c, PagosPantalla.class).putExtra("foto", photo).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0), high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide < 100) wide = 330;
            if (high < 80) high = 230;
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.pg_widget);
            v.setImageViewBitmap(R.id.pg_art, Tarjetas.widget(Math.round(wide * sharp), Math.round(high * sharp), card,
                Tarjetas.opacity(c, store), Tarjetas.backdrop(c, store), all.size(), at, T.en()));
            v.setOnClickPendingIntent(R.id.pg_art, card == null ? settings : full);
            v.setOnClickPendingIntent(R.id.pg_ajustes, settings);
            m.updateAppWidget(id, v);
        }
    }
}

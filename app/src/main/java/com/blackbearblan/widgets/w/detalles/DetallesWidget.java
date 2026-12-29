package com.blackbearblan.widgets.w.detalles;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.Perms;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

/** El widget de casillas con los detalles del tiempo. */
public class DetallesWidget extends AppWidgetProvider {
    private static final String COLOR = "com.blackbearblan.widgets.DETALLES_COLOR";

    @Override public void onReceive(Context context, Intent i) {
        if (COLOR.equals(i.getAction())) {
            Dibujo.choose(context, i.getBooleanExtra("gris", false));
            draw(context.getApplicationContext());
            return;
        }
        super.onReceive(context, i);
    }

    private static PendingIntent color(Context c, boolean gris) {
        return PendingIntent.getBroadcast(c, gris ? 94002 : 94001,
            new Intent(c, DetallesWidget.class).setAction(COLOR).putExtra("gris", gris),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override public void onUpdate(Context context, AppWidgetManager m, int[] ids) {
        final Context c = context.getApplicationContext();
        draw(c);
        if (Datos.where(c).isEmpty() || !Datos.old(c)) return;
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    if (Datos.load(c)) draw(c);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, DetallesWidget.class));
        if (ids.length == 0) return;
        Dibujo.Info s = Datos.read(c, T.en());
        Dibujo.use(c);
        float sharp = Math.min(c.getResources().getDisplayMetrics().density, 2.2f);
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            int high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide < 100) wide = 360;
            if (high < 100) high = 600;
            int w = Math.round(wide * sharp), h = Math.round(high * sharp);
            Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Dibujo.widget(new Canvas(b), w, h, s);
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.dt_widget);
            v.setImageViewBitmap(R.id.dt_art, b);
            PendingIntent open = PendingIntent.getActivity(c, 94000,
                new Intent(c, DetallesActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.dt_root, open);
            v.setOnClickPendingIntent(R.id.dt_info, open);
            v.setOnClickPendingIntent(R.id.dt_oscuro, color(c, false));
            v.setOnClickPendingIntent(R.id.dt_gris, color(c, true));
            Perms.mark(c, DetallesWidget.class.getName(), v);
            com.blackbearblan.widgets.Pro.update(m, id, v);
        }
    }
}

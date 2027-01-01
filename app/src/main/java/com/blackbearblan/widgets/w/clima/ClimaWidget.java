package com.blackbearblan.widgets.w.clima;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.*;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.LugarActivity;
import com.blackbearblan.widgets.R;

/** Clima MOV: icono de cristal en movimiento, temperatura grande y una ventana con el resto. */
public class ClimaWidget extends AppWidgetProvider {
    private static final String TOCADO = "com.blackbearblan.widgets.w.clima.REFRESH";

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) update(c, m, id, Datos.load(c, false));
        ClimaServicio.start(c);
        refresh(c.getApplicationContext());
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        update(c, m, id, Datos.load(c, false));
    }

    @Override public void onDisabled(Context c) {
        c.stopService(new Intent(c, ClimaServicio.class));
    }

    @Override public void onReceive(Context c, Intent intent) {
        if (TOCADO.equals(intent.getAction())) refresh(c.getApplicationContext());
        else super.onReceive(c, intent);
    }

    static int[] ids(Context c, AppWidgetManager m) {
        return m.getAppWidgetIds(new ComponentName(c, ClimaWidget.class));
    }

    static int[] size(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        return w <= 0 || h <= 0 ? new int[] {300, 500} : new int[] {w, h};
    }

    /** Lado del icono en pixeles: como mucho 420, que cada foto tiene que viajar a la pantalla de inicio. */
    static int side(Context c, int[] size) {
        float d = Math.min(2f, c.getResources().getDisplayMetrics().density);
        return Math.max(96, Math.min(420, Math.round(Math.min(size[0] * .9f, size[1] * .39f) * d)));
    }

    static void update(Context c, AppWidgetManager m, int id, Datos now) {
        int[] size = size(m, id);
        float d = Math.min(2f, c.getResources().getDisplayMetrics().density);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.cm_widget);
        Bitmap back = Bitmap.createBitmap(Math.round(size[0] * d), Math.round(size[1] * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(back);
        canvas.scale(d, d);
        new Pincel(c).widget(canvas, size[0], size[1], now, Lugar.city(), Datos.alpha(c), true,
            Datos.s("Ver 7 d\u00edas", "7 days"));
        v.setImageViewBitmap(R.id.cm_fondo, back);
        int side = side(c, size);
        Bitmap icon = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        new ClimaArt(side).draw(icon, now.icon(), 0);
        v.setImageViewBitmap(R.id.cm_icono, icon);
        taps(c, v, now);
        m.updateAppWidget(id, v);
    }

    private static void taps(Context c, RemoteViews v, Datos now) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent place = PendingIntent.getActivity(c, 9501, new Intent(c, LugarActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags);
        PendingIntent open = PendingIntent.getActivity(c, 9502, new Intent(c, ClimaVentana.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK), flags);
        // tocar el dibujo pone en marcha el movimiento: es la forma que Android siempre permite
        PendingIntent move;
        if (!Datos.moving(c)) move = PendingIntent.getBroadcast(c, 9503, new Intent(c, ClimaWidget.class).setAction(TOCADO), flags);
        else if (Build.VERSION.SDK_INT >= 26) move = PendingIntent.getForegroundService(c, 9504, new Intent(c, ClimaServicio.class), flags);
        else move = PendingIntent.getService(c, 9504, new Intent(c, ClimaServicio.class), flags);
        v.setOnClickPendingIntent(R.id.cm_ciudad, place);
        v.setOnClickPendingIntent(R.id.cm_ajustes, PendingIntent.getActivity(c, 9505, new Intent(c, ClimaAjustes.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags));
        v.setOnClickPendingIntent(R.id.cm_icono, now.located ? move : place);
        v.setOnClickPendingIntent(R.id.cm_centro, now.located ? open : place);
        v.setOnClickPendingIntent(R.id.cm_hoy, open);
    }

    private void refresh(final Context c) {
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    Datos now = Datos.load(c, true);
                    AppWidgetManager m = AppWidgetManager.getInstance(c);
                    for (int id : ids(c, m)) update(c, m, id, now);
                } catch (Exception e) {
                    android.util.Log.w("Clima", e);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    static void redraw(final Context c) {
        new Thread(new Runnable() {
            public void run() {
                Datos now = Datos.load(c, false);
                AppWidgetManager m = AppWidgetManager.getInstance(c);
                for (int id : ids(c, m)) update(c, m, id, now);
            }
        }).start();
    }

    /** Vista previa para la galeria. */
    public static Bitmap picture(Context c, int w, int h) {
        float d = 2f;
        Bitmap b = Bitmap.createBitmap(Math.round(w * d), Math.round(h * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        canvas.scale(d, d);
        Datos now = Datos.sample();
        new Pincel(c).widget(canvas, w, h, now, Datos.s("Tu ciudad", "Your city"), 235, false,
            Datos.s("Ver 7 d\u00edas", "7 days"));
        int side = Math.round(Math.min(w * .9f, h * .39f) * d);
        Bitmap icon = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        new ClimaArt(side).draw(icon, now.icon(), 0);
        canvas.drawBitmap(icon, null, new RectF((w - side / d) / 2, h * .07f, (w + side / d) / 2, h * .07f + side / d),
            new Paint(Paint.FILTER_BITMAP_FLAG));
        return b;
    }
}

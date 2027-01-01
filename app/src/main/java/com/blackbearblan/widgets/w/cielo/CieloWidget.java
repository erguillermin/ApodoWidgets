package com.blackbearblan.widgets.w.cielo;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.LugarActivity;
import com.blackbearblan.widgets.R;

/** El tiempo con iconos en 3D. El movimiento lo lleva CieloServicio. */
public class CieloWidget extends AppWidgetProvider {
    private static final String TOCADO = "com.blackbearblan.widgets.w.cielo.REFRESH";

    @Override public void onUpdate(final Context c, final AppWidgetManager m, final int[] ids) {
        for (int id : ids) update(c, m, id, Cielo.load(c, false));
        CieloServicio.start(c);
        refresh(c.getApplicationContext());
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        update(c, m, id, Cielo.load(c, false));
    }

    @Override public void onDisabled(Context c) {
        c.stopService(new Intent(c, CieloServicio.class));
    }

    @Override public void onReceive(Context c, Intent intent) {
        if (TOCADO.equals(intent.getAction())) refresh(c.getApplicationContext());
        else super.onReceive(c, intent);
    }

    static int[] ids(Context c, AppWidgetManager m) {
        return m.getAppWidgetIds(new ComponentName(c, CieloWidget.class));
    }

    static int[] size(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        return w <= 0 || h <= 0 ? new int[] {300, 420} : new int[] {w, h};
    }

    /** El icono ocupa el ancho del widget y algo menos de la mitad de su alto. Conserva su forma. */
    static Bitmap icon(Context c, CieloArt art, int kind, int[] size, float t) {
        float d = Math.min(2f, c.getResources().getDisplayMetrics().density);
        float w = size[0] * .92f * d, h = size[1] * .48f * d;
        // como mucho 520 px de ancho: cada foto tiene que viajar hasta la pantalla de inicio
        float k = Math.min(Math.min(w / CieloArt.W, h / CieloArt.H), 520 / CieloArt.W);
        Bitmap b = Bitmap.createBitmap(Math.max(1, Math.round(CieloArt.W * k)), Math.max(1, Math.round(CieloArt.H * k)),
            Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        canvas.scale(k, k);
        art.draw(canvas, kind, t);
        return b;
    }

    private static void taps(Context c, RemoteViews v, Cielo now) {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent place = PendingIntent.getActivity(c, 9201, new Intent(c, LugarActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags);
        // tocar el dibujo pone en marcha el movimiento: es la forma que Android siempre permite
        PendingIntent move;
        if (!Cielo.moving(c)) move = PendingIntent.getBroadcast(c, 9202, new Intent(c, CieloWidget.class).setAction(TOCADO), flags);
        else if (Build.VERSION.SDK_INT >= 26) move = PendingIntent.getForegroundService(c, 9204, new Intent(c, CieloServicio.class), flags);
        else move = PendingIntent.getService(c, 9204, new Intent(c, CieloServicio.class), flags);
        v.setOnClickPendingIntent(R.id.cl_ciudad, place);
        v.setOnClickPendingIntent(R.id.cl_ajustes, PendingIntent.getActivity(c, 9203, new Intent(c, CieloAjustes.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags));
        v.setOnClickPendingIntent(R.id.cl_fondo, now.located ? move : place);
        v.setOnClickPendingIntent(R.id.cl_icono, now.located ? move : place);
    }

    static void update(Context c, AppWidgetManager m, int id, Cielo now) {
        int[] size = size(m, id);
        float d = Math.min(2f, c.getResources().getDisplayMetrics().density);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.cl_widget);
        Bitmap back = Bitmap.createBitmap(Math.round(size[0] * d), Math.round(size[1] * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(back);
        canvas.scale(d, d);
        now.card(canvas, size[0], size[1], Lugar.city());
        v.setImageViewBitmap(R.id.cl_fondo, back);
        v.setImageViewBitmap(R.id.cl_icono, icon(c, new CieloArt(c), now.kind(), size, 0));
        taps(c, v, now);
        m.updateAppWidget(id, v);
    }

    private void refresh(final Context c) {
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    Cielo now = Cielo.load(c, true);
                    AppWidgetManager m = AppWidgetManager.getInstance(c);
                    for (int id : ids(c, m)) update(c, m, id, now);
                } catch (Exception e) {
                    android.util.Log.w("Cielo", e);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    /** Vuelve a dibujar todos, despues de cambiar los ajustes. */
    static void redraw(final Context c) {
        new Thread(new Runnable() {
            public void run() {
                Cielo now = Cielo.load(c, false);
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
        Cielo now = Cielo.sample();
        now.card(canvas, w, h, Cielo.s("Tu ciudad", "Your city"));
        float k = Math.min(w * .92f / CieloArt.W, h * .48f / CieloArt.H);
        canvas.translate((w - CieloArt.W * k) / 2, h * .12f);
        canvas.scale(k, k);
        new CieloArt(c).draw(canvas, now.kind(), 0);
        return b;
    }
}

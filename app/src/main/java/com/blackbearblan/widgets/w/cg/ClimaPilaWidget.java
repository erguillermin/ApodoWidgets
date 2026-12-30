package com.blackbearblan.widgets.w.cg;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.Pronostico;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.Style;
import com.blackbearblan.widgets.TiempoArt;

/** Tres tarjetas (linea, grafica y aire): cada toque pasa a la siguiente y la dibuja. */
public class ClimaPilaWidget extends AppWidgetProvider {
    private static final String NEXT = "com.blackbearblan.widgets.w.cg.ACTION_ROTAR_PILA";
    private static volatile boolean busy;

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { work(c, false); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { work(c, false); }

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (NEXT.equals(i.getAction())) work(c, true);
    }

    private void work(Context context, final boolean next) {
        if (next && busy) return;
        busy = true;
        final Context c = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread() {
            @Override public void run() {
                try {
                    AppWidgetManager m = AppWidgetManager.getInstance(c);
                    int[] ids = m.getAppWidgetIds(new ComponentName(c, ClimaPilaWidget.class));
                    TiempoArt.Day[] days = Pronostico.load(c);
                    TiempoArt.Air air = Pronostico.air(c);
                    int front = c.getSharedPreferences("pronostico", 0).getInt("pila", 0) % 3;
                    if (next && days != null) {
                        // la de delante sale y las demas avanzan
                        for (int step = 1; step <= 10; step++) {
                            float x = step / 10f, t = 1 - (1 - x) * (1 - x);
                            for (int id : ids) Style.u(m, id, views(c, m, id, days, air, front, t, 0, true));
                            SystemClock.sleep(16);
                        }
                        front = (front + 1) % 3;
                        c.getSharedPreferences("pronostico", 0).edit().putInt("pila", front).apply();
                        for (int id : ids) Style.u(m, id, views(c, m, id, days, air, front, 0, 0, true));
                        // y la nueva se dibuja
                        long start = SystemClock.uptimeMillis();
                        for (long at = 0; at < TiempoArt.LASTS[front]; at = SystemClock.uptimeMillis() - start) {
                            for (int id : ids) m.partiallyUpdateAppWidget(id, views(c, m, id, days, air, front, 0, at, true));
                            SystemClock.sleep(25);
                        }
                    }
                    for (int id : ids) Style.u(m, id, views(c, m, id, days, air, front, 0, 9999, false));
                } catch (Exception e) {
                    android.util.Log.w("ClimaPila", e);
                } finally {
                    busy = false;
                    if (pending != null) pending.finish();
                }
            }
        }.start();
    }

    private RemoteViews views(Context c, AppWidgetManager m, int id, TiempoArt.Day[] days, TiempoArt.Air air,
                              int front, float t, float ms, boolean moving) {
        Bundle size = m.getAppWidgetOptions(id);
        int wide = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int high = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (wide < 100) wide = 320;
        if (high < 100) high = 240;
        // limitado para que la animacion sea ligera
        float u = Math.min(c.getResources().getDisplayMetrics().density, (moving ? 560f : 900f) / wide);
        float w = (wide - 16) * u, h = Math.max(150, high - 16 - 24) * u;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.cg_widget_clima_pila);
        v.setTextViewText(R.id.txt_pila_cabecera, days == null
            ? Lugar.city() + com.blackbearblan.widgets.T.t(" \u00b7 toca para reintentar") : Lugar.city());
        Bitmap b = Bitmap.createBitmap(Math.round(w), Math.round(h), Bitmap.Config.ARGB_8888);
        if (days != null) TiempoArt.deck(new Canvas(b), w, h, u, Lugar.city(), days, air, front, t, ms);
        v.setImageViewBitmap(R.id.img_pila, com.blackbearblan.widgets.Tinta.b(c, ClimaPilaWidget.class, b));
        v.setOnClickPendingIntent(R.id.pila_root, PendingIntent.getBroadcast(c, 0,
            new Intent(c, ClimaPilaWidget.class).setAction(NEXT),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }
}

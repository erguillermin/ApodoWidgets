package com.blackbearblan.widgets.w.pt;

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

/** Termometro: al tocar, sube poco a poco la columna de la maxima y despues la de la minima. */
public class PanelTermometroWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH_TERMOMETRO = "com.blackbearblan.widgets.w.pt.ACTION_REFRESH_TERMOMETRO";
    private static volatile boolean busy;

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { work(c, false); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { work(c, false); }

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ACTION_REFRESH_TERMOMETRO.equals(i.getAction())) work(c, true);
    }

    private static float ease(float x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    private void work(Context context, final boolean rise) {
        if (rise && busy) return;
        busy = true;
        final Context c = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread() {
            @Override public void run() {
                try {
                    AppWidgetManager m = AppWidgetManager.getInstance(c);
                    int[] ids = m.getAppWidgetIds(new ComponentName(c, PanelTermometroWidget.class));
                    TiempoArt.Day[] days = Pronostico.load(c);
                    TiempoArt.Day today = days == null ? null : days[0];
                    if (rise && today != null) {
                        for (int id : ids) Style.u(m, id, views(c, m, id, today, 0, 0));
                        // 1,1 s la maxima y 1,1 s la minima
                        long start = SystemClock.uptimeMillis();
                        for (long at = 0; at < 2400; at = SystemClock.uptimeMillis() - start) {
                            for (int id : ids) m.partiallyUpdateAppWidget(id,
                                views(c, m, id, today, ease(at / 1100f), ease((at - 1200) / 1100f)));
                            SystemClock.sleep(30);
                        }
                    }
                    for (int id : ids) Style.u(m, id, views(c, m, id, today, 1, 1));
                } catch (Exception e) {
                    android.util.Log.w("Termometro", e);
                } finally {
                    busy = false;
                    if (pending != null) pending.finish();
                }
            }
        }.start();
    }

    private RemoteViews views(Context c, AppWidgetManager m, int id, TiempoArt.Day today, float max, float min) {
        Bundle size = m.getAppWidgetOptions(id);
        int wide = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int high = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (wide < 100) wide = 250;
        if (high < 100) high = 200;
        float u = Math.min(c.getResources().getDisplayMetrics().density, 560f / wide);
        float w = (wide - 8) * u, h = Math.max(150, high - 8) * u;
        Bitmap b = Bitmap.createBitmap(Math.round(w), Math.round(h), Bitmap.Config.ARGB_8888);
        TiempoArt.Day shown = today == null ? new TiempoArt.Day() : today;
        TiempoArt.gauge(new Canvas(b), w, h, u, today == null ? com.blackbearblan.widgets.T.t("Toca para reintentar") : Lugar.city(), shown,
            today == null ? 0 : max, today == null ? 0 : min);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.pt_widget_panel_termometro);
        v.setImageViewBitmap(R.id.term_img, com.blackbearblan.widgets.Tinta.b(c, PanelTermometroWidget.class, b));
        v.setOnClickPendingIntent(R.id.term_tarjeta, PendingIntent.getBroadcast(c, 1,
            new Intent(c, PanelTermometroWidget.class).setAction(ACTION_REFRESH_TERMOMETRO),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }
}

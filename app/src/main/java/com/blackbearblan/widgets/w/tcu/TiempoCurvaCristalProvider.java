package com.blackbearblan.widgets.w.tcu;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.widget.RemoteViews;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* loaded from: classes.dex */
public class TiempoCurvaCristalProvider extends AppWidgetProvider {
    public static final String ACTION_CYCLE_CRISTAL = "com.blackbearblan.widgets.w.tcu.ACTION_CYCLE_CRISTAL";
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor();
    private static final String PREFS = "tiempo_curva_cristal_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        for (int i : iArr) {
            renderAndPush(context, appWidgetManager, i, 0);
        }
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        int intExtra;
        super.onReceive(context, intent);
        if (ACTION_CYCLE_CRISTAL.equals(intent.getAction()) && (intExtra = intent.getIntExtra("appWidgetId", 0)) != 0) {
            renderAndPush(context, AppWidgetManager.getInstance(context), intExtra, context.getSharedPreferences(PREFS, 0).getInt("sel_" + intExtra, 0) + 1);
        }
    }

    private void renderAndPush(final Context context, final AppWidgetManager appWidgetManager, final int i, final int i2) {
        POOL.execute(new Runnable() { // from class: com.blackbearblan.widgets.w.tcu.TiempoCurvaCristalProvider.1
            @Override // java.lang.Runnable
            public void run() {
                List<TempPoint> loadPoints = TempCurveRenderer.loadPoints();
                int max = Math.max(1, loadPoints.size());
                int i3 = ((i2 % max) + max) % max;
                context.getSharedPreferences(TiempoCurvaCristalProvider.PREFS, 0).edit().putInt("sel_" + i, i3).apply();
                Bitmap renderTransparent = TempCurveRenderer.renderTransparent(loadPoints, i3);
                RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.tcu_widget_tiempo_curva);
                remoteViews.setImageViewBitmap(R.id.iv_curva_temp, renderTransparent);
                Intent intent = new Intent(context, (Class<?>) TiempoCurvaCristalProvider.class);
                intent.setAction(TiempoCurvaCristalProvider.ACTION_CYCLE_CRISTAL);
                intent.putExtra("appWidgetId", i);
                remoteViews.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getBroadcast(context, i + 5000, intent, 201326592));
                com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
            }
        });
    }
}

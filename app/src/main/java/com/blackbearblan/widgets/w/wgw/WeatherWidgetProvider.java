package com.blackbearblan.widgets.w.wgw;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class WeatherWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.blackbearblan.widgets.w.wgw.REFRESH";
    private static final String LAT = "40.388";
    private static final String LON = "-3.736";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        onUpdateStatic(context, appWidgetManager, iArr);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        onReceiveStatic(context, intent);
    }

    static void onReceiveStatic(Context context, Intent intent) {
        if (ACTION_REFRESH.equals(intent.getAction()) || "android.appwidget.action.APPWIDGET_UPDATE".equals(intent.getAction())) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            fetchBoth(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherWidgetProvider.class)), appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherCompactProvider.class)));
        }
    }

    static void onUpdateStatic(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        fetchBoth(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherWidgetProvider.class)), appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) WeatherCompactProvider.class)));
    }

    private static void fetchBoth(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr, final int[] iArr2) {
        new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.wgw.WeatherWidgetProvider.1
            /* JADX WARN: Removed duplicated region for block: B:21:0x011c  */
            /* JADX WARN: Removed duplicated region for block: B:27:0x0126  */
            /* JADX WARN: Removed duplicated region for block: B:33:0x012c A[ORIG_RETURN, RETURN] */
            @Override // java.lang.Runnable
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void run() {
                /*
                    Method dump skipped, instructions count: 392
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: com.blackbearblan.widgets.w.wgw.WeatherWidgetProvider.AnonymousClass1.run():void");
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String describeCode(int i) {
        return i == 0 ? "Despejado" : i <= 3 ? "Nublado" : i <= 48 ? "Niebla" : i <= 67 ? "Lluvia" : i <= 77 ? "Nieve" : i <= 82 ? "Chubascos" : "Tormenta";
    }
}

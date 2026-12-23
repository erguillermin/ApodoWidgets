package com.blackbearblan.widgets.w.gwp;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class MensajesWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH_MENSAJES = "com.blackbearblan.widgets.w.gwp.ACTION_REFRESH_MENSAJES";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        for (int i : iArr) {
            updateMessagesCard(context, appWidgetManager, i);
        }
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        AppWidgetManager appWidgetManager;
        int[] appWidgetIds;
        super.onReceive(context, intent);
        String action = intent != null ? intent.getAction() : null;
        if (("android.appwidget.action.APPWIDGET_UPDATE".equals(action) || ACTION_REFRESH_MENSAJES.equals(action)) && (appWidgetIds = (appWidgetManager = AppWidgetManager.getInstance(context)).getAppWidgetIds(new ComponentName(context, (Class<?>) MensajesWidgetProvider.class))) != null) {
            for (int i : appWidgetIds) {
                updateMessagesCard(context, appWidgetManager, i);
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:53:0x003f  */
    /* JADX WARN: Removed duplicated region for block: B:65:0x00ea  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void updateMessagesCard(android.content.Context r10, android.appwidget.AppWidgetManager r11, int r12) {
        /*
            Method dump skipped, instructions count: 251
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.blackbearblan.widgets.w.gwp.MensajesWidgetProvider.updateMessagesCard(android.content.Context, android.appwidget.AppWidgetManager, int):void");
    }
}

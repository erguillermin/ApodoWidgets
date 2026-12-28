package com.blackbearblan.widgets.w.s2;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/* loaded from: classes.dex */
public class Spinoff2CalendarWidget extends AppWidgetProvider {
    private static final String ACTION_NEXT = "com.blackbearblan.widgets.w.s2.CAL_NEXT_MONTH";
    private static final String ACTION_PREV = "com.blackbearblan.widgets.w.s2.CAL_PREV_MONTH";
    private static final String ACTION_TODAY = "com.blackbearblan.widgets.w.s2.CAL_GO_TODAY";
    private static final String PREFS = "spinoff2_cal_prefs";
    private static final int[] ROW_IDS = {R.id.s2c_row_0, R.id.s2c_row_1, R.id.s2c_row_2, R.id.s2c_row_3, R.id.s2c_row_4, R.id.s2c_row_5};
    private static final int[][] BOX_IDS = {new int[]{R.id.c00_box, R.id.c01_box, R.id.c02_box, R.id.c03_box, R.id.c04_box, R.id.c05_box, R.id.c06_box}, new int[]{R.id.c10_box, R.id.c11_box, R.id.c12_box, R.id.c13_box, R.id.c14_box, R.id.c15_box, R.id.c16_box}, new int[]{R.id.c20_box, R.id.c21_box, R.id.c22_box, R.id.c23_box, R.id.c24_box, R.id.c25_box, R.id.c26_box}, new int[]{R.id.c30_box, R.id.c31_box, R.id.c32_box, R.id.c33_box, R.id.c34_box, R.id.c35_box, R.id.c36_box}, new int[]{R.id.c40_box, R.id.c41_box, R.id.c42_box, R.id.c43_box, R.id.c44_box, R.id.c45_box, R.id.c46_box}, new int[]{R.id.c50_box, R.id.c51_box, R.id.c52_box, R.id.c53_box, R.id.c54_box, R.id.c55_box, R.id.c56_box}};
    private static final int[][] TXT_IDS = {new int[]{R.id.c00_txt, R.id.c01_txt, R.id.c02_txt, R.id.c03_txt, R.id.c04_txt, R.id.c05_txt, R.id.c06_txt}, new int[]{R.id.c10_txt, R.id.c11_txt, R.id.c12_txt, R.id.c13_txt, R.id.c14_txt, R.id.c15_txt, R.id.c16_txt}, new int[]{R.id.c20_txt, R.id.c21_txt, R.id.c22_txt, R.id.c23_txt, R.id.c24_txt, R.id.c25_txt, R.id.c26_txt}, new int[]{R.id.c30_txt, R.id.c31_txt, R.id.c32_txt, R.id.c33_txt, R.id.c34_txt, R.id.c35_txt, R.id.c36_txt}, new int[]{R.id.c40_txt, R.id.c41_txt, R.id.c42_txt, R.id.c43_txt, R.id.c44_txt, R.id.c45_txt, R.id.c46_txt}, new int[]{R.id.c50_txt, R.id.c51_txt, R.id.c52_txt, R.id.c53_txt, R.id.c54_txt, R.id.c55_txt, R.id.c56_txt}};
    private static final int[][] DOT_IDS = {new int[]{R.id.c00_dot, R.id.c01_dot, R.id.c02_dot, R.id.c03_dot, R.id.c04_dot, R.id.c05_dot, R.id.c06_dot}, new int[]{R.id.c10_dot, R.id.c11_dot, R.id.c12_dot, R.id.c13_dot, R.id.c14_dot, R.id.c15_dot, R.id.c16_dot}, new int[]{R.id.c20_dot, R.id.c21_dot, R.id.c22_dot, R.id.c23_dot, R.id.c24_dot, R.id.c25_dot, R.id.c26_dot}, new int[]{R.id.c30_dot, R.id.c31_dot, R.id.c32_dot, R.id.c33_dot, R.id.c34_dot, R.id.c35_dot, R.id.c36_dot}, new int[]{R.id.c40_dot, R.id.c41_dot, R.id.c42_dot, R.id.c43_dot, R.id.c44_dot, R.id.c45_dot, R.id.c46_dot}, new int[]{R.id.c50_dot, R.id.c51_dot, R.id.c52_dot, R.id.c53_dot, R.id.c54_dot, R.id.c55_dot, R.id.c56_dot}};

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            int i = sharedPreferences.getInt("month_offset", 0);
            if (ACTION_PREV.equals(action)) {
                sharedPreferences.edit().putInt("month_offset", i - 1).apply();
            } else if (ACTION_NEXT.equals(action)) {
                sharedPreferences.edit().putInt("month_offset", i + 1).apply();
            } else if (ACTION_TODAY.equals(action)) {
                sharedPreferences.edit().putInt("month_offset", 0).apply();
            } else {
                return;
            }
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) Spinoff2CalendarWidget.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                pintarCalendario(context, appWidgetManager, appWidgetIds);
            }
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintarCalendario(context, appWidgetManager, iArr);
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager, int i, Bundle bundle) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, i, bundle);
        int i2 = bundle != null ? bundle.getInt("appWidgetMinHeight", 310) : 310;
        context.getSharedPreferences(PREFS, 0).edit().putBoolean("solo_semana", i2 > 0 && i2 < 175).apply();
        pintarCalendario(context, appWidgetManager, new int[]{i});
    }

    private static boolean tienePuntoNaranja(int i, int i2, Set<String> set) {
        String format = String.format(Locale.US, "%02d-%02d", Integer.valueOf(i), Integer.valueOf(i2));
        return (set != null && set.contains(format)) || "01-01".equals(format) || "01-06".equals(format) || "05-01".equals(format) || "05-02".equals(format) || "08-15".equals(format) || "10-12".equals(format) || "11-01".equals(format) || "11-09".equals(format) || "12-06".equals(format) || "12-08".equals(format) || "12-25".equals(format);
    }

    private static void pintarCalendario(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i = sharedPreferences.getInt("month_offset", 0);
        boolean z = sharedPreferences.getBoolean("solo_semana", false);
        Set<String> stringSet = sharedPreferences.getStringSet("orange_days", new HashSet());
        Calendar calendar = Calendar.getInstance();
        int i2 = calendar.get(1);
        int i3 = calendar.get(2);
        int i4 = calendar.get(5);
        Calendar calendar2 = Calendar.getInstance();
        calendar2.set(5, 1);
        calendar2.add(2, i);
        int i5 = calendar2.get(1);
        int i6 = calendar2.get(2);
        int actualMaximum = calendar2.getActualMaximum(5);
        int i7 = calendar2.get(7);
        int i8 = i7 == 1 ? 6 : i7 - 2;
        int i9 = 0;
        if (i5 == i2 && i6 == i3) {
            i9 = Math.max(0, Math.min(5, ((i8 + i4) - 1) / 7));
        }
        String format = new SimpleDateFormat("MMMM yyyy", com.blackbearblan.widgets.T.locale()).format(calendar2.getTime());
        if (format.length() > 0) {
            format = String.valueOf(format.substring(0, 1).toUpperCase(com.blackbearblan.widgets.T.locale())) + format.substring(1);
        }
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.s2_widget_spinoff2_calendar);
        remoteViews.setTextViewText(R.id.s2c_month_title, format);
        int i10 = 0;
        while (true) {
            int i11 = i10;
            if (i11 >= 6) {
                break;
            }
            remoteViews.setViewVisibility(ROW_IDS[i11], !z || i11 == i9 ? 0 : 8);
            int i12 = 0;
            while (true) {
                int i13 = i12;
                if (i13 >= 7) {
                    break;
                }
                int i14 = (((i11 * 7) + i13) - i8) + 1;
                int i15 = BOX_IDS[i11][i13];
                int i16 = TXT_IDS[i11][i13];
                int i17 = DOT_IDS[i11][i13];
                if (i14 >= 1 && i14 <= actualMaximum) {
                    remoteViews.setInt(i15, "setBackgroundResource", i5 == i2 && i6 == i3 && i14 == i4 ? R.drawable.s2_s2c_today_bg : R.drawable.s2_s2c_day_bg);
                    remoteViews.setFloat(i15, "setAlpha", 1.0f);
                    remoteViews.setTextViewText(i16, String.valueOf(i14));
                    remoteViews.setViewVisibility(i17, tienePuntoNaranja(i6 + 1, i14, stringSet) ? 0 : 8);
                } else {
                    remoteViews.setInt(i15, "setBackgroundResource", R.drawable.s2_s2c_day_bg);
                    remoteViews.setFloat(i15, "setAlpha", 0.25f);
                    remoteViews.setTextViewText(i16, "");
                    remoteViews.setViewVisibility(i17, 8);
                }
                i12 = i13 + 1;
            }
            i10 = i11 + 1;
        }
        int i18 = Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728;
        remoteViews.setOnClickPendingIntent(R.id.s2c_btn_prev, PendingIntent.getBroadcast(context, 401, new Intent(context, (Class<?>) Spinoff2CalendarWidget.class).setAction(ACTION_PREV), i18));
        remoteViews.setOnClickPendingIntent(R.id.s2c_btn_next, PendingIntent.getBroadcast(context, 402, new Intent(context, (Class<?>) Spinoff2CalendarWidget.class).setAction(ACTION_NEXT), i18));
        remoteViews.setOnClickPendingIntent(R.id.s2c_btn_today, PendingIntent.getBroadcast(context, 403, new Intent(context, (Class<?>) Spinoff2CalendarWidget.class).setAction(ACTION_TODAY), i18));
        for (int i19 : iArr) {
            com.blackbearblan.widgets.Style.u(appWidgetManager, i19, remoteViews);
        }
    }
}

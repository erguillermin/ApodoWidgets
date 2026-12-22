package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.*;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.widget.*;
import java.util.*;

/** Galeria Material You: una tarjeta por cada widget incluido en la app. */
public final class WidgetGallery {
    private static int color(Activity a, int dynamic, String fallback) {
        return Build.VERSION.SDK_INT >= 31 ? a.getColor(dynamic) : Color.parseColor(fallback);
    }

    private static GradientDrawable round(Activity a, int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * a.getResources().getDisplayMetrics().density);
        return g;
    }

    public static void fill(final Activity a, LinearLayout box) {
        for (int i = 0; i < box.getChildCount(); i++) box.getChildAt(i).setVisibility(View.GONE);
        final AppWidgetManager m = AppWidgetManager.getInstance(a);
        int card = color(a, android.R.color.system_neutral1_800, "#2B2930");
        int text = color(a, android.R.color.system_neutral1_50, "#F4EFF4");
        int accent = color(a, android.R.color.system_accent1_200, "#D0BCFF");
        int onAccent = color(a, android.R.color.system_accent1_800, "#381E72");
        int d = (int) a.getResources().getDisplayMetrics().density;

        List<AppWidgetProviderInfo> list = new ArrayList<AppWidgetProviderInfo>();
        for (AppWidgetProviderInfo p : m.getInstalledProviders())
            if (p.provider.getPackageName().equals(a.getPackageName())) list.add(p);

        for (final AppWidgetProviderInfo p : list) {
            LinearLayout item = new LinearLayout(a);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(20 * d, 18 * d, 20 * d, 14 * d);
            item.setBackground(round(a, card, 28));
            TextView name = new TextView(a);
            name.setText(p.loadLabel(a.getPackageManager()));
            name.setTextColor(text);
            name.setTextSize(18);
            item.addView(name);
            Button add = new Button(a);
            add.setText("Añadir a la pantalla");
            add.setAllCaps(false);
            add.setTextColor(onAccent);
            add.setBackground(round(a, accent, 24));
            add.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (Build.VERSION.SDK_INT >= 26 && m.isRequestPinAppWidgetSupported())
                        m.requestPinAppWidget(p.provider, null, null);
                    else Toast.makeText(a, "Añádelo desde el menú de widgets", Toast.LENGTH_LONG).show();
                }
            });
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, 48 * d);
            bp.topMargin = 12 * d;
            item.addView(add, bp);
            if (p.provider.getClassName().endsWith(".rw.Rail")) {
                TextView link = new TextView(a);
                link.setText("Permitir avisos de Gmail");
                link.setTextColor(accent);
                link.setPadding(0, 12 * d, 0, 0);
                link.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        a.startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
                    }
                });
                item.addView(link);
            }
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
            ip.bottomMargin = 12 * d;
            box.addView(item, ip);
        }
    }
}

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
    private static final int INK = 0xFF1A1206;

    /** Pinta las tarjetas con el color de acento elegido en la app. */
    public static void tint(LinearLayout box, int accent) {
        for (int i = 0; i < box.getChildCount(); i++) {
            View v = box.getChildAt(i);
            if ("card".equals(v.getTag())) v.setBackground(round((Activity) v.getContext(), accent, 28));
        }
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
        int d = (int) a.getResources().getDisplayMetrics().density;

        List<AppWidgetProviderInfo> list = new ArrayList<AppWidgetProviderInfo>();
        for (AppWidgetProviderInfo p : m.getInstalledProviders())
            if (p.provider.getPackageName().equals(a.getPackageName())) list.add(p);

        for (final AppWidgetProviderInfo p : list) {
            LinearLayout item = new LinearLayout(a);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(22 * d, 14 * d, 14 * d, 18 * d);
            item.setMinimumHeight(96 * d);
            item.setTag("card");
            LinearLayout row = new LinearLayout(a);
            TextView name = new TextView(a);
            name.setText(p.loadLabel(a.getPackageManager()));
            name.setTextColor(INK);
            name.setTextSize(20);
            name.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            name.setPadding(0, 8 * d, 8 * d, 0);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
            ImageButton add = new ImageButton(a);
            add.setImageResource(R.drawable.ic_install);
            add.setContentDescription("Instalar");
            add.setBackground(round(a, 0x26000000, 24));
            add.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (Build.VERSION.SDK_INT >= 26 && m.isRequestPinAppWidgetSupported())
                        m.requestPinAppWidget(p.provider, null, null);
                    else Toast.makeText(a, "Añádelo desde el menú de widgets", Toast.LENGTH_LONG).show();
                }
            });
            row.addView(add, new LinearLayout.LayoutParams(48 * d, 48 * d));
            item.addView(row);
            if (p.provider.getClassName().endsWith(".rw.Rail")) {
                TextView link = new TextView(a);
                link.setText("Permitir avisos de Gmail");
                link.setTextColor(INK);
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
        // Tarjetas mas anchas y color inicial
        android.view.ViewGroup.MarginLayoutParams wide = (android.view.ViewGroup.MarginLayoutParams) box.getLayoutParams();
        wide.leftMargin = -8 * d;
        wide.rightMargin = -8 * d;
        box.setLayoutParams(wide);
        tint(box, 0xFFF59E0B);
    }
}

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

    private static final int INK = 0xFFFFF4EA;

    /** Naranja translucido con un degradado suave. */
    private static GradientDrawable glass(Activity a) {
        float d = a.getResources().getDisplayMetrics().density;
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[] {0x8CFF8A3D, 0x59F4621F, 0x33D9480F});
        g.setCornerRadius(34 * d);
        g.setStroke(Math.round(d), 0x40FFB380);
        return g;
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
            LinearLayout row = new LinearLayout(a);
            // Pieza grande: el widget
            TextView name = new TextView(a);
            name.setText(p.provider.getClassName().endsWith(".ProfileWidgetProvider")
                ? "Perfil sencillo" : p.loadLabel(a.getPackageManager()));
            name.setTextColor(INK);
            name.setTextSize(17);
            name.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            name.setGravity(android.view.Gravity.CENTER_VERTICAL);
            name.setPadding(22 * d, 0, 12 * d, 0);
            name.setBackground(glass(a));
            row.addView(name, new LinearLayout.LayoutParams(0, 68 * d, 1));
            // Pieza pequena: instalar
            ImageButton add = new ImageButton(a);
            add.setImageResource(R.drawable.ic_install);
            add.setContentDescription("Instalar");
            add.setBackground(glass(a));
            LinearLayout.LayoutParams small = new LinearLayout.LayoutParams(68 * d, 68 * d);
            small.leftMargin = 10 * d;
            row.addView(add, small);
            item.addView(row);
            add.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (Build.VERSION.SDK_INT >= 26 && m.isRequestPinAppWidgetSupported())
                        m.requestPinAppWidget(p.provider, null, null);
                    else Toast.makeText(a, "Añádelo desde el menú de widgets", Toast.LENGTH_LONG).show();
                }
            });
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
    }
}

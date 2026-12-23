package com.blackbearblan.widgets;

import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;

/** Aplica el color y la transparencia elegidos antes de dibujar cada widget. */
public final class Style {
    private static int original(int layout) {
        if (layout == R.layout.c1_widget_clima_unico) return R.drawable.glass_widget;
        if (layout == R.layout.c3_widget_clima_azul) return R.drawable.glass_widget;
        if (layout == R.layout.c3_widget_clima_naranja) return R.drawable.glass_widget;
        if (layout == R.layout.c3_widget_clima_verde) return R.drawable.glass_widget;
        if (layout == R.layout.cg_widget_clima) return R.drawable.cg_bg_widget_oscuro;
        if (layout == R.layout.cg_widget_clima_card) return R.drawable.glass_widget;
        if (layout == R.layout.cg_widget_clima_pila) return R.drawable.glass_widget;
        if (layout == R.layout.csn_widget_clima_sol_noche) return R.drawable.csn_csn_bg_night;
        if (layout == R.layout.esp_widget_espinof_pila) return R.drawable.glass_widget;
        if (layout == R.layout.esp_widget_espinof_portada_real) return R.drawable.glass_widget;
        if (layout == R.layout.rd_widget_rail_dock) return R.drawable.rd_bg_dock_unified;
        if (layout == R.layout.s2_widget_spinoff2) return R.drawable.glass_widget;
        if (layout == R.layout.s2_widget_spinoff2_agenda) return R.drawable.s2_s2a_card_bg;
        if (layout == R.layout.s2_widget_spinoff2_sky) return R.drawable.s2_s2s_bg_night;
        if (layout == R.layout.wff_widget_forecast) return R.drawable.glass_widget;
        if (layout == R.layout.wgw_widget_weather) return R.drawable.glass_widget;
        if (layout == R.layout.wgw_widget_weather_compact) return R.drawable.glass_widget;
        if (layout == R.layout.widget_forecast) return R.drawable.glass_widget;
        if (layout == R.layout.widget_profile) return R.drawable.glass_widget;
        return 0;
    }

    private static void apply(int id, RemoteViews v) {
        Context c = WidgetApp.context;
        AppWidgetProviderInfo info = AppWidgetManager.getInstance(c).getAppWidgetInfo(id);
        if (info == null) return;
        String key = info.provider.getClassName();
        SharedPreferences p = c.getSharedPreferences("style", 0);
        boolean custom = p.contains("c_" + key);
        v.setImageViewResource(R.id.w_bg, custom ? R.drawable.style_fill : original(v.getLayoutId()));
        v.setInt(R.id.w_bg, "setColorFilter", custom ? p.getInt("c_" + key, 0) : 0);
        v.setInt(R.id.w_bg, "setImageAlpha", custom ? p.getInt("a_" + key, 55) * 255 / 100 : 255);
    }

    public static void u(AppWidgetManager m, int id, RemoteViews v) {
        apply(id, v);
        m.updateAppWidget(id, v);
    }

    public static void u(AppWidgetManager m, int[] ids, RemoteViews v) {
        if (ids.length > 0) apply(ids[0], v);
        m.updateAppWidget(ids, v);
    }

    public static void u(AppWidgetManager m, ComponentName name, RemoteViews v) {
        u(m, m.getAppWidgetIds(name), v);
    }
}

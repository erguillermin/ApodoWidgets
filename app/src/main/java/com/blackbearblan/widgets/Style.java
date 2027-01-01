package com.blackbearblan.widgets;

import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;

/** Aplica el color y la transparencia elegidos antes de dibujar cada widget. */
public final class Style {
    private static int original(int layout) {
        if (layout == R.layout.gmail_live) return R.drawable.glass_widget;
        if (layout == R.layout.c1_widget_clima_unico) return R.drawable.glass_widget;
        if (layout == R.layout.c3_widget_clima_verde) return R.drawable.glass_widget;
        if (layout == R.layout.cg_widget_clima) return R.drawable.cg_bg_widget_oscuro;
        if (layout == R.layout.cg_widget_clima_card) return R.drawable.glass_widget;
        if (layout == R.layout.cg_widget_clima_pila) return R.drawable.glass_widget;
        if (layout == R.layout.csn_widget_clima_sol_noche) return R.drawable.csn_csn_bg_night;
        if (layout == R.layout.esp_widget_espinof_portada_real) return R.drawable.glass_widget;
        if (layout == R.layout.gcw_widget_dashboard_cards) return R.drawable.glass_widget;
        if (layout == R.layout.gwp_widget_bateria) return R.drawable.glass_widget;
        if (layout == R.layout.gwp_widget_tiempo) return R.drawable.glass_widget;
        if (layout == R.layout.pt_widget_panel_compacto) return R.drawable.glass_widget;
        if (layout == R.layout.pt_widget_panel_detalle) return R.drawable.glass_widget;
        if (layout == R.layout.pt_widget_panel_tarjetas) return R.drawable.glass_widget;
        if (layout == R.layout.pt_widget_panel_termometro) return R.drawable.glass_widget;
        if (layout == R.layout.rd_widget_rail_dock) return R.drawable.rd_bg_dock_unified;
        if (layout == R.layout.s2_widget_spinoff2) return R.drawable.glass_widget;
        if (layout == R.layout.s2_widget_spinoff2_agenda) return R.drawable.s2_s2a_card_bg;
        if (layout == R.layout.s2_widget_spinoff2_sky) return R.drawable.s2_s2s_bg_night;
        if (layout == R.layout.wff_widget_forecast) return R.drawable.glass_widget;
        if (layout == R.layout.wgw_widget_weather) return R.drawable.glass_widget;
        if (layout == R.layout.wgw_widget_weather_compact) return R.drawable.glass_widget;
        if (layout == R.layout.widget_forecast) return R.drawable.glass_widget;
        if (layout == R.layout.widget_profile) return R.drawable.glass_widget;
        if (layout == R.layout.widget_tiempo_curva) return R.drawable.glass_widget;
        if (layout == R.layout.med_widget) return R.drawable.med_bg;
        if (layout == R.layout.correo_widget) return R.drawable.co_bg;
        if (layout == R.layout.med_clasico) return R.drawable.med_bg;
        if (layout == R.layout.ho_widget) return R.drawable.ho_bg;
        if (layout == R.layout.mp_widget) return R.drawable.mp_bg;
        if (layout == R.layout.nw_widget) return R.drawable.nw_bg;
        return 0;
    }

    private static int[][] layers(int layout) {
        if (layout == R.layout.c1_widget_clima_unico) return new int[][] {{R.id.st1, R.drawable.c1_bg_sub_tarjeta},{R.id.st2, R.drawable.c1_bg_sub_tarjeta}};
        if (layout == R.layout.c3_widget_clima_verde) return new int[][] {{R.id.panel_caja_min, R.drawable.c3_bg_sub_tarjeta},{R.id.panel_caja_presion, R.drawable.c3_bg_sub_tarjeta}};
        if (layout == R.layout.cg_widget_clima) return new int[][] {{R.id.tarjeta_clima, R.drawable.cg_bg_tarjeta_clima},{R.id.tarjeta_inferior, R.drawable.cg_bg_tarjeta_inferior},{R.id.st3, R.drawable.cg_bg_panel_grafica}};
        if (layout == R.layout.cg_widget_clima_card) return new int[][] {{R.id.st4, R.drawable.cg_bg_card_base_fino},{R.id.st5, R.drawable.cg_bg_card_base_fino},{R.id.st6, R.drawable.cg_bg_pildora_cobre},{R.id.st7, R.drawable.cg_bg_pildora_azul}};
        if (layout == R.layout.csn_widget_clima_sol_noche) return new int[][] {{R.id.csn_bar, R.drawable.csn_csn_pill_night}};
        if (layout == R.layout.esp_widget_espinof_portada) return new int[][] {{R.id.esp_contenedor, R.drawable.esp_fondo_noticia_principal},{R.id.st12, R.drawable.esp_fondo_noticia_capa},{R.id.esp_tarjeta_secundaria, R.drawable.esp_fondo_noticia_secundaria}};
        if (layout == R.layout.esp_widget_espinof_portada_real) return new int[][] {{R.id.st13, R.drawable.news_scrim}};
        if (layout == R.layout.esp_widget_espinof_texto) return new int[][] {{R.id.txt_contenedor, R.drawable.esp_fondo_noticia_principal},{R.id.txt_fila_dos, R.drawable.esp_fondo_noticia_secundaria},{R.id.txt_fila_tres, R.drawable.esp_fondo_noticia_secundaria}};
        if (layout == R.layout.gcw_widget_dashboard_cards) return new int[][] {{R.id.card_weather, R.drawable.gcw_card_dark_bg},{R.id.card_maps, R.drawable.gcw_card_dark_bg},{R.id.card_battery, R.drawable.gcw_card_dark_bg}};
        if (layout == R.layout.pc_widget_perfil_card) return new int[][] {{R.id.rail_lateral, R.drawable.pc_bg_rail_dark},{R.id.panel_contenido, R.drawable.pc_bg_panel_dark}};
        if (layout == R.layout.pt_widget_panel_compacto) return new int[][] {{R.id.comp_tarjeta_tiempo, R.drawable.pt_tarjeta_oscura},{R.id.comp_tarjeta_maps, R.drawable.pt_tarjeta_oscura},{R.id.comp_tarjeta_bateria, R.drawable.pt_tarjeta_oscura}};
        if (layout == R.layout.pt_widget_panel_detalle) return new int[][] {{R.id.det_tarjeta, R.drawable.pt_tarjeta_oscura},{R.id.op0, R.drawable.pt_circulo_cristal},{R.id.op1, R.drawable.pt_circulo_cristal}};
        if (layout == R.layout.pt_widget_panel_tarjetas) return new int[][] {{R.id.tarjeta_tiempo, R.drawable.pt_tarjeta_oscura},{R.id.tarjeta_maps, R.drawable.pt_tarjeta_oscura},{R.id.tarjeta_bateria, R.drawable.pt_tarjeta_oscura}};
        if (layout == R.layout.rd_widget_rail_dock) return new int[][] {{R.id.st14, R.drawable.st_solid13},{R.id.pildora_unica, R.drawable.rd_bg_info_pill}};
        if (layout == R.layout.rw_rail) return new int[][] {{R.id.st15, R.drawable.rw_bg_rail},{R.id.panel, R.drawable.rw_bg_panel}};
        if (layout == R.layout.s2_widget_spinoff2) return new int[][] {{R.id.st16, R.drawable.news_scrim}};
        if (layout == R.layout.s2_widget_spinoff2_agenda) return new int[][] {{R.id.s2a_side_line, R.drawable.s2_s2a_accent_bar}};
        if (layout == R.layout.s2_widget_spinoff2_calendar) return new int[][] {{R.id.c00_box, R.drawable.s2_s2c_day_bg},{R.id.c01_box, R.drawable.s2_s2c_day_bg},{R.id.c02_box, R.drawable.s2_s2c_day_bg},{R.id.c03_box, R.drawable.s2_s2c_day_bg},{R.id.c04_box, R.drawable.s2_s2c_day_bg},{R.id.c05_box, R.drawable.s2_s2c_day_bg},{R.id.c06_box, R.drawable.s2_s2c_day_bg},{R.id.c10_box, R.drawable.s2_s2c_day_bg},{R.id.c11_box, R.drawable.s2_s2c_day_bg},{R.id.c12_box, R.drawable.s2_s2c_day_bg},{R.id.c13_box, R.drawable.s2_s2c_day_bg},{R.id.c14_box, R.drawable.s2_s2c_day_bg},{R.id.c15_box, R.drawable.s2_s2c_day_bg},{R.id.c16_box, R.drawable.s2_s2c_day_bg},{R.id.c20_box, R.drawable.s2_s2c_day_bg},{R.id.c21_box, R.drawable.s2_s2c_day_bg},{R.id.c22_box, R.drawable.s2_s2c_day_bg},{R.id.c23_box, R.drawable.s2_s2c_day_bg},{R.id.c24_box, R.drawable.s2_s2c_day_bg},{R.id.c25_box, R.drawable.s2_s2c_day_bg},{R.id.c26_box, R.drawable.s2_s2c_day_bg},{R.id.c30_box, R.drawable.s2_s2c_day_bg},{R.id.c31_box, R.drawable.s2_s2c_day_bg},{R.id.c32_box, R.drawable.s2_s2c_day_bg},{R.id.c33_box, R.drawable.s2_s2c_day_bg},{R.id.c34_box, R.drawable.s2_s2c_day_bg},{R.id.c35_box, R.drawable.s2_s2c_day_bg},{R.id.c36_box, R.drawable.s2_s2c_day_bg},{R.id.c40_box, R.drawable.s2_s2c_day_bg},{R.id.c41_box, R.drawable.s2_s2c_day_bg},{R.id.c42_box, R.drawable.s2_s2c_day_bg},{R.id.c43_box, R.drawable.s2_s2c_day_bg},{R.id.c44_box, R.drawable.s2_s2c_day_bg},{R.id.c45_box, R.drawable.s2_s2c_day_bg},{R.id.c46_box, R.drawable.s2_s2c_day_bg},{R.id.c50_box, R.drawable.s2_s2c_day_bg},{R.id.c51_box, R.drawable.s2_s2c_day_bg},{R.id.c52_box, R.drawable.s2_s2c_day_bg},{R.id.c53_box, R.drawable.s2_s2c_day_bg},{R.id.c54_box, R.drawable.s2_s2c_day_bg},{R.id.c55_box, R.drawable.s2_s2c_day_bg},{R.id.c56_box, R.drawable.s2_s2c_day_bg}};
        if (layout == R.layout.s2_widget_spinoff2_hub) return new int[][] {{R.id.hb_card, R.drawable.glass_widget},{R.id.hb_pill, R.drawable.hub_pill}};
        if (layout == R.layout.s2_widget_spinoff2_pila) return new int[][] {{R.id.s2p_root, R.drawable.s2_s2p_front},{R.id.st17, R.drawable.s2_s2p_back_1},{R.id.st18, R.drawable.s2_s2p_back_2}};
        if (layout == R.layout.s2_widget_spinoff2_sky) return new int[][] {{R.id.s2s_bar, R.drawable.s2_s2s_pill_blue}};
        if (layout == R.layout.wff_widget_circles) return new int[][] {{R.id.st19, R.drawable.wff_circle_ring_bg},{R.id.st20, R.drawable.wff_circle_ring_bg},{R.id.st21, R.drawable.wff_circle_ring_bg},{R.id.st22, R.drawable.wff_circle_ring_bg},{R.id.st23, R.drawable.wff_circle_ring_bg}};
        if (layout == R.layout.wff_widget_forecast) return new int[][] {{R.id.top_panel, R.drawable.wff_top_box_bg}};
        if (layout == R.layout.wgw_widget_weather) return new int[][] {{R.id.top_panel, R.drawable.wgw_top_box_bg}};
        return new int[0][];
    }

    private static final int[] CARDS = {R.drawable.card_0, R.drawable.card_1, R.drawable.card_2, R.drawable.card_3, R.drawable.card_4, R.drawable.card_5, R.drawable.card_6, R.drawable.card_7, R.drawable.card_8, R.drawable.card_9, R.drawable.card_10};

    /**
     * Letra y barras oscuras? "l_" es lo elegido: 0 automatica, 1 blanca, 2 negra.
     * En automatica solo se oscurecen sobre un fondo claro, opaco y sin tarjeta oscura encima.
     */
    public static boolean dark(Context c, String key) {
        SharedPreferences p = c.getSharedPreferences("style", 0);
        int choice = p.getInt("l_" + key, 0);
        if (choice != 0) return choice == 2;
        if (!p.contains("c_" + key) || p.getInt("k_" + key, 0) >= 30) return false;
        int alpha = p.getInt("a_" + key, 55);
        // casi transparente: manda el color general del fondo de pantalla
        return alpha < 40 ? paleWallpaper(c) : pale(p.getInt("c_" + key, 0), alpha);
    }

    public static boolean paleWallpaper(Context c) {
        if (android.os.Build.VERSION.SDK_INT < 27) return false;
        try {
            android.app.WallpaperColors colors = android.app.WallpaperManager.getInstance(c)
                .getWallpaperColors(android.app.WallpaperManager.FLAG_SYSTEM);
            return colors != null && pale(colors.getPrimaryColor().toArgb(), 100);
        } catch (RuntimeException e) {
            return false;
        }
    }

    static boolean pale(int color, int alpha) {
        int light = (299 * (color >> 16 & 255) + 587 * (color >> 8 & 255) + 114 * (color & 255)) / 1000;
        return alpha >= 40 && light > 153;
    }

    static boolean hasCards(int layout) {
        return layers(layout).length > 0;
    }

    private static void apply(int id, RemoteViews v) {
        Context c = WidgetApp.context;
        AppWidgetProviderInfo info = AppWidgetManager.getInstance(c).getAppWidgetInfo(id);
        if (info == null) return;
        String key = info.provider.getClassName();
        Perms.mark(c, key, v);
        SharedPreferences p = c.getSharedPreferences("style", 0);
        boolean custom = p.contains("c_" + key);
        v.setImageViewResource(R.id.w_bg, custom ? R.drawable.style_fill : original(v.getLayoutId()));
        v.setInt(R.id.w_bg, "setColorFilter", custom ? p.getInt("c_" + key, 0) : 0);
        v.setInt(R.id.w_bg, "setImageAlpha", custom ? p.getInt("a_" + key, 55) * 255 / 100 : 255);
        // tarjetas interiores: con la opacidad elegida, o el diseño original
        int cards = p.getInt("k_" + key, -1);
        if (custom || p.getBoolean("t_" + key, false))
            for (int[] layer : layers(v.getLayoutId()))
                v.setInt(layer[0], "setBackgroundResource", !custom ? layer[1] : cards >= 0 ? CARDS[cards / 10] : 0);
        // widgets sin tarjetas propias: se les puede poner una
        if ((custom || p.getBoolean("t_" + key, false)) && layers(v.getLayoutId()).length == 0) {
            boolean show = custom && cards > 0;
            if (show) v.setImageViewResource(R.id.w_card, CARDS[cards / 10]);
            v.setViewVisibility(R.id.w_card, show ? android.view.View.VISIBLE : android.view.View.GONE);
        }
        // letras, lineas e iconos: oscuros si el fondo es claro
        boolean dark = custom && dark(c, key);
        // estos dos dibujan su propio fondo encima del elegido
        if (v.getLayoutId() == R.layout.gwp_widget_bateria)
            v.setViewVisibility(R.id.bateria_bg, custom ? android.view.View.GONE : android.view.View.VISIBLE);
        if (v.getLayoutId() == R.layout.gwp_widget_tiempo)
            v.setViewVisibility(R.id.tiempo_bg, custom ? android.view.View.GONE : android.view.View.VISIBLE);
        if (custom || p.getBoolean("t_" + key, false)) {
            int[][] layers = layers(v.getLayoutId());
            int[] removed = new int[custom && cards < 30 ? layers.length : 0];
            for (int i = 0; i < removed.length; i++) removed[i] = layers[i][0];
            Tinta.layout(c, v, dark, removed);
        }
        if (custom) p.edit().putBoolean("t_" + key, true).apply();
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

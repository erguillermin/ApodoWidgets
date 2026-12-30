package com.blackbearblan.widgets;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RemoteViews;
import android.widget.TextView;

/** Pasa a oscuro las letras, lineas e iconos claros cuando el fondo del widget es claro. */
public final class Tinta {
    private Tinta() {}

    /** Blanco o gris claro: lo que no se ve sobre fondo claro. Los colores vivos se respetan. */
    static boolean faint(int color) {
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
        return (color >>> 24) > 0 && Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) < 60
            && (299 * r + 587 * g + 114 * b) / 1000 > 110;
    }

    public static int ink(int color) {
        if (!faint(color)) return color;
        int light = (299 * (color >> 16 & 255) + 587 * (color >> 8 & 255) + 114 * (color & 255)) / 1000;
        int alpha = Math.max(0xB0, color >>> 24);
        return alpha << 24 | (light > 220 && (color >>> 24) > 0xC0 ? 0x141416 : 0x4A4A52);
    }

    /** Para los colores que pone el codigo de cada widget. */
    public static int c(boolean dark, int color) { return dark ? ink(color) : color; }

    /** Para los dibujos hechos por la app (solo lineas y letras, nunca fotos). */
    public static Bitmap b(Context c, Class<?> widget, Bitmap picture) {
        if (picture == null || !Style.dark(c, widget.getName())) return picture;
        int w = picture.getWidth(), h = picture.getHeight();
        int[] px = new int[w * h];
        picture.getPixels(px, 0, w, 0, 0, w, h);
        int solid = 0;    // si el dibujo trae su propio fondo oscuro, sus letras ya se ven
        for (int color : px) if ((color >>> 24) > 150 && !faint(color)) solid++;
        if (solid * 4 > px.length) return picture;
        for (int i = 0; i < px.length; i++) {
            int color = px[i];
            if (!faint(color)) continue;
            int light = (299 * (color >> 16 & 255) + 587 * (color >> 8 & 255) + 114 * (color & 255)) / 1000;
            int grey = 20 + (255 - light) * 6 / 10;
            int alpha = Math.min(255, (color >>> 24) * 13 / 10);
            px[i] = alpha << 24 | grey << 16 | grey << 8 | grey;
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(px, 0, w, 0, 0, w, h);
        return out;
    }

    /** Recorre el diseno del widget y ajusta lo claro. Con "dark" falso devuelve los colores originales. */
    static void layout(Context c, RemoteViews v, boolean dark, int[] removed) {
        int layout = v.getLayoutId();
        // sobre fotos las letras siguen blancas; los medidores, correo y noticias pintan ellos lo suyo
        if (layout == R.layout.esp_widget_espinof_pila || layout == R.layout.esp_widget_espinof_portada
            || layout == R.layout.esp_widget_espinof_portada_real || layout == R.layout.s2_widget_spinoff2
            || layout == R.layout.s2_widget_spinoff2_pila || layout == R.layout.med_widget
            || layout == R.layout.med_clasico) return;
        try {
            View root = LayoutInflater.from(c).inflate(layout, new FrameLayout(c), false);
            walk(root, v, dark, removed, false);
        } catch (RuntimeException e) {
            android.util.Log.w("Tinta", e);
        }
    }

    private static void walk(View view, RemoteViews v, boolean dark, int[] removed, boolean onDark) {
        int id = view.getId();
        if (id == R.id.w_bg || id == R.id.w_card) return;
        boolean gone = false;
        for (int other : removed) if (other == id) gone = true;
        // lo que queda detras del fondo elegido no cuenta: lo tapa
        Drawable back = gone || view.findViewById(R.id.w_bg) != null ? null : view.getBackground();
        // encima de un boton o pildora oscura y opaca las letras se quedan claras
        if (back != null) onDark = darkShape(back);
        // las cajas de "Hoy" son translucidas: con fondo claro se aclaran tambien
        int box = id == R.id.ho_box_pill ? (dark ? R.drawable.ho_pill_claro : R.drawable.ho_pill)
            : id == R.id.ho_box_data || id == R.id.ho_now ? (dark ? R.drawable.ho_card_claro : R.drawable.ho_card) : 0;
        if (box != 0) {
            v.setInt(id, "setBackgroundResource", box);
            onDark = false;
        }
        boolean apply = dark && !onDark;
        if (id != View.NO_ID && !managed(v.getLayoutId(), id)) {
            if (view instanceof TextView) {
                int color = ((TextView) view).getCurrentTextColor();
                if (faint(color)) v.setTextColor(id, c(apply, color));
            } else if (view instanceof ImageView && !picture(id)) {
                Drawable art = ((ImageView) view).getDrawable();
                if (art != null && monochromeLight(art)) v.setInt(id, "setColorFilter", apply ? 0xFF26262C : 0);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), v, dark, removed, onDark);
        }
    }

    /** Huecos para fotos o dibujos: nunca se tinen. */
    private static boolean picture(int id) {
        return WidgetApp.context.getResources().getResourceEntryName(id).matches(".*(avatar|foto|img|art|image|photo|map).*");
    }

    /** Textos cuyo color cambia el propio widget segun su estado. */
    private static boolean managed(int layout, int id) {
        // estos van encima de la foto del paisaje: siempre blancos
        // pestanas cuya pastilla cambia al tocar: su color lo pone el widget
        if (id == R.id.btn_tab_home || id == R.id.btn_tab_mail || id == R.id.btn_tab_weather) return true;
        if (id == R.id.ho_city || id == R.id.ho_temp || id == R.id.ho_phrase) return true;
        if (layout == R.layout.nw_widget) {
            String name = WidgetApp.context.getResources().getResourceEntryName(id);
            return name.matches("nw_[tl]\\d");
        }
        return false;
    }

    private static int[] sample(Drawable art) {
        Bitmap small = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888);
        android.graphics.Rect before = art.copyBounds();
        art.setBounds(0, 0, 24, 24);
        art.draw(new Canvas(small));
        art.setBounds(before);
        int[] px = new int[24 * 24];
        small.getPixels(px, 0, 24, 0, 0, 24, 24);
        return px;
    }

    private static boolean darkShape(Drawable art) {
        int middle = sample(art)[12 * 24 + 12];
        return (middle >>> 24) > 110 && !faint(middle);
    }

    private static boolean monochromeLight(Drawable art) {
        int painted = 0, light = 0;
        for (int color : sample(art)) {
            if ((color >>> 24) < 40) continue;
            painted++;
            if (faint(color)) light++;
        }
        return painted > 0 && light * 10 >= painted * 9 && painted < 24 * 24 * 3 / 4;
    }
}

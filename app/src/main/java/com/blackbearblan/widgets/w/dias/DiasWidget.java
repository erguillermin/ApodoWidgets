package com.blackbearblan.widgets.w.dias;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.R;

/** Calendario que se desliza por los dias. Al tocarlo se activa en su sitio y sigue al dedo. */
public class DiasWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    /** El dia elegido se recuerda hasta que cambia la fecha; entonces vuelve a hoy. */
    static Dial.State saved(Context c) {
        Dial.State s = new Dial.State();
        SharedPreferences p = Dial.prefs(c);
        if (p.getInt("on", 0) == Dial.julian(0)) {
            s.day = s.before = p.getInt("day", 0);
            s.knob = s.day;
            s.first = p.getInt("first", -3);
        }
        return s;
    }

    static void save(Context c, Dial.State s) {
        Dial.prefs(c).edit().putInt("on", Dial.julian(0)).putInt("day", Math.round(s.knob))
            .putInt("first", Math.round(s.first)).apply();
    }

    /** Alto del dibujo, en unidades de 360 de ancho. */
    static float high(int width, int height) { return Math.max(300, Math.min(700, height * Dial.WIDE / width)); }

    /** Ancho y alto del widget, en dp. */
    static int[] size(Context c, int id) {
        Bundle o = AppWidgetManager.getInstance(c).getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        return w <= 0 || h <= 0 ? new int[] {320, 380} : new int[] {w, h};
    }

    /** El dibujo del widget con el ancho y alto pedidos. */
    public static Bitmap picture(Context c, int width, int height) {
        float high = high(width, height);
        Dial.State s = saved(c);
        int rows = Dial.rows(high);
        s.first = Math.min(s.knob, Math.max(s.first, s.knob - rows + 1));
        int pixels = 720;
        Bitmap bitmap = Bitmap.createBitmap(pixels, Math.round(high * pixels / Dial.WIDE), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(pixels / Dial.WIDE, pixels / Dial.WIDE);
        new Dial(c).draw(canvas, high, s);
        return bitmap;
    }

    static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, DiasWidget.class))) {
            int[] size = size(c, id);
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.dias_widget);
            v.setImageViewBitmap(R.id.dias_image, picture(c, size[0], size[1]));
            v.setViewVisibility(R.id.dias_image, View.VISIBLE);
            v.setOnClickPendingIntent(R.id.dias_image, PendingIntent.getActivity(c, 7000 + id,
                new Intent(c, DiasActivity.class).putExtra("id", id)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | (android.os.Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0)));
            v.setOnClickPendingIntent(R.id.dias_more, PendingIntent.getActivity(c, 71,
                new Intent(c, DiasAjustes.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            m.updateAppWidget(id, v);
        }
    }

    /** Oculta el dibujo mientras la ventana deslizante esta encima, para no verlo doble. */
    static void hide(Context c, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.dias_widget);
        v.setViewVisibility(R.id.dias_image, View.INVISIBLE);
        AppWidgetManager.getInstance(c).partiallyUpdateAppWidget(id, v);
    }
}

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
        Dial.style(c);
        Dial.State s = new Dial.State();
        SharedPreferences p = Dial.prefs(c);
        if (p.getInt("on", 0) == Dial.julian(0)) {
            s.day = s.before = p.getInt("day", 0);
            s.knob = s.day;
            s.first = p.getInt("first", Dial.HOME);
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
            back(c, v, size, saved(c).day != 0);
            m.updateAppWidget(id, v);
        }
    }

    /** Coloca la zona tactil justo encima del boton de volver dibujado. */
    private static void back(Context c, RemoteViews v, int[] size, boolean show) {
        v.setViewVisibility(R.id.dias_back_box, show ? View.VISIBLE : View.GONE);
        if (!show) return;
        float high = high(size[0], size[1]);
        // el dibujo va centrado en el hueco
        float unit = Math.min(size[0] / Dial.WIDE, size[1] / high);
        float x = (size[0] - Dial.WIDE * unit) / 2, y = (size[1] - high * unit) / 2;
        float d = c.getResources().getDisplayMetrics().density;
        v.setViewPadding(R.id.dias_back_box,
            Math.max(0, Math.round((x + (Dial.backLeft() - 8) * unit) * d)), Math.max(0, Math.round((y + (Dial.backTop(high) - 6) * unit) * d)),
            Math.max(0, Math.round((size[0] - x - (Dial.backRight() + 4) * unit) * d)),
            Math.max(0, Math.round((size[1] - y - (Dial.backBottom(high) + 8) * unit) * d)));
        v.setOnClickPendingIntent(R.id.dias_back, PendingIntent.getBroadcast(c, 72,
            new Intent(c, DiasWidget.class).setAction(BACK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
    }

    private static final String BACK = "com.blackbearblan.widgets.DIAS_BACK";
    private static boolean gliding;

    @Override public void onReceive(final Context c, Intent intent) {
        if (!BACK.equals(intent.getAction())) { super.onReceive(c, intent); return; }
        if (gliding) return;
        gliding = true;
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try { glide(c.getApplicationContext()); }
                finally {
                    gliding = false;
                    pending.finish();
                }
            }
        }).start();
    }

    /** Desliza el widget hasta hoy, fotograma a fotograma, como si se moviera con el dedo. */
    private static void glide(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, DiasWidget.class));
        Dial.State s = saved(c);
        float knob = s.knob, first = s.first;
        Dial dial = new Dial(c);
        long length = Math.min(1500, 450 + Math.round(Math.abs(knob) * 40));
        long start = android.os.SystemClock.uptimeMillis();
        while (true) {
            float t = Math.min(1, (android.os.SystemClock.uptimeMillis() - start) / (float) length);
            float ease = t * t * (3 - 2 * t);
            s.knob = knob * (1 - ease);
            s.first = first + (Dial.HOME - first) * ease;
            s.day = s.before = Math.round(s.knob);
            for (int id : ids) {
                int[] size = size(c, id);
                RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.dias_widget);
                v.setImageViewBitmap(R.id.dias_image, frame(dial, s, size, 480));
                m.partiallyUpdateAppWidget(id, v);
            }
            if (t >= 1) break;
            android.os.SystemClock.sleep(40);
        }
        s.knob = 0;
        s.first = Dial.HOME;
        save(c, s);
        draw(c);
    }

    private static Bitmap frame(Dial dial, Dial.State s, int[] size, int pixels) {
        float high = high(size[0], size[1]);
        int rows = Dial.rows(high);
        float keep = s.first;
        s.first = Math.min(s.knob, Math.max(s.first, s.knob - rows + 1));
        Bitmap bitmap = Bitmap.createBitmap(pixels, Math.round(high * pixels / Dial.WIDE), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(pixels / Dial.WIDE, pixels / Dial.WIDE);
        dial.draw(canvas, high, s);
        s.first = keep;
        return bitmap;
    }

    /** Oculta el dibujo mientras la ventana deslizante esta encima, para no verlo doble. */
    static void hide(Context c, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.dias_widget);
        v.setViewVisibility(R.id.dias_image, View.INVISIBLE);
        AppWidgetManager.getInstance(c).partiallyUpdateAppWidget(id, v);
    }
}

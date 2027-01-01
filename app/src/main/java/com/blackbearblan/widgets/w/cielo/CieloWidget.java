package com.blackbearblan.widgets.w.cielo;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.LugarActivity;
import com.blackbearblan.widgets.R;

/** El tiempo con iconos en 3D que se mueven siempre. */
public class CieloWidget extends AppWidgetProvider {
    private static final String PLAY = "com.blackbearblan.widgets.w.cielo.REFRESH";

    @Override public void onUpdate(final Context c, final AppWidgetManager m, final int[] ids) {
        for (int id : ids) update(c, m, id, Cielo.load(c, false));
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    Cielo now = Cielo.load(c.getApplicationContext(), true);
                    for (int id : ids) update(c, m, id, now);
                    // recien puesto, se vuelve a montar cuando ya esta en pantalla
                    android.os.SystemClock.sleep(1500);
                    for (int id : ids) update(c, m, id, now);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        update(c, m, id, Cielo.load(c, false));
    }

    @Override public void onReceive(Context c, Intent intent) {
        if (PLAY.equals(intent.getAction())) refresh(c.getApplicationContext());
        else super.onReceive(c, intent);
    }

    private static int[] size(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        return w <= 0 || h <= 0 ? new int[] {300, 420} : new int[] {w, h};
    }

    private static void taps(Context c, RemoteViews v, Cielo now) {
        PendingIntent place = PendingIntent.getActivity(c, 9201, new Intent(c, LugarActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent play = PendingIntent.getBroadcast(c, 9202, new Intent(c, CieloWidget.class).setAction(PLAY),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.cl_ciudad, place);
        v.setOnClickPendingIntent(R.id.cl_ajustes, PendingIntent.getActivity(c, 9203, new Intent(c, CieloAjustes.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        v.setOnClickPendingIntent(R.id.cl_fondo, now.located ? play : place);
    }

    /** Una foto de un trozo del dibujo (de "top" a "bottom", sobre 700), a la escala k. */
    private static Bitmap shot(CieloArt art, int layer, int kind, float t, float top, float bottom, float k) {
        Bitmap b = Bitmap.createBitmap(Math.max(1, Math.round(CieloArt.W * k)), Math.max(1, Math.round((bottom - top) * k)),
            Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        canvas.scale(k, k);
        canvas.translate(0, -top);
        art.layer = layer;
        art.draw(canvas, kind, t);
        return b;
    }

    /**
     * En algunos moviles el pase de fotos se queda parado un par de segundos cada vez que vuelve a
     * empezar. Por eso las mismas fotos se ponen varias veces seguidas: la vuelta tarda mas de un
     * minuto en llegar. Una foto repetida no ocupa mas memoria.
     */
    private static final int ROUNDS = 10;

    private static void addAll(Context c, RemoteViews v, int flipper, Bitmap[] photos) {
        for (int r = 0; r < ROUNDS; r++)
            for (Bitmap photo : photos) add(c, v, flipper, photo);
    }

    private static void add(Context c, RemoteViews v, int flipper, Bitmap photo) {
        RemoteViews one = new RemoteViews(c.getPackageName(), R.layout.cl_foto);
        one.setImageViewBitmap(R.id.cl_foto, photo);
        v.addView(flipper, one);
    }

    /** Coloca una capa justo en su sitio dentro del hueco del icono. */
    private static void place(Context c, RemoteViews v, int flipper, int[] size, float top, float bottom) {
        float d = c.getResources().getDisplayMetrics().density;
        float s = Math.min(size[0] * .92f / CieloArt.W, size[1] * .48f / CieloArt.H);
        float left = (size[0] - CieloArt.W * s) / 2, high = size[1] * .12f + (size[1] * .48f - CieloArt.H * s) / 2;
        v.setViewPadding(flipper, Math.round(left * d), Math.round((high + top * s) * d), Math.round(left * d),
            Math.round((size[1] - high - bottom * s) * d));
    }

    /**
     * Las fotos se mandan todas de una vez y la pantalla de inicio las va pasando sola: asi se mueve
     * siempre, sin que la aplicacion tenga que seguir encendida.
     */
    private static void update(Context c, AppWidgetManager m, int id, Cielo now) {
        int[] size = size(m, id);
        DisplayMetrics screen = c.getResources().getDisplayMetrics();
        float d = Math.min(2f, screen.density);
        // Se alternan dos disenos iguales: asi la pantalla de inicio monta el widget desde cero y el pase
        // de fotos arranca solo, sin tener que tocarlo
        boolean other = !Cielo.prefs(c).getBoolean("b" + id, false);
        Cielo.prefs(c).edit().putBoolean("b" + id, other).apply();
        RemoteViews v = new RemoteViews(c.getPackageName(), other ? R.layout.cl_widget_b : R.layout.cl_widget);
        Bitmap back = Bitmap.createBitmap(Math.round(size[0] * d), Math.round(size[1] * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(back);
        canvas.scale(d, d);
        now.card(canvas, size[0], size[1], Lugar.city());
        v.setImageViewBitmap(R.id.cl_fondo, back);

        CieloArt art = new CieloArt(c);
        int kind = now.kind();
        boolean storm = kind == CieloArt.STORM;
        boolean slow = kind == CieloArt.SNOW || kind == CieloArt.SLEET;
        boolean falls = slow || kind == CieloArt.DRIZZLE || kind == CieloArt.RAIN || kind == CieloArt.HAIL;
        // Android limita lo que pueden pesar las fotos de un widget: segun la pantalla
        float budget = Math.min(13000000f, screen.widthPixels * screen.heightPixels * 4 * 1.5f * .8f)
            - back.getByteCount();

        v.removeAllViews(R.id.cl_lluvia);
        v.removeAllViews(R.id.cl_nube);
        v.removeAllViews(R.id.cl_rayo);
        if (falls) {
            int frames = slow ? 20 : 12, each = slow ? 96 : 80;
            art.period = frames * each / 1000f;
            float k = .36f;
            place(c, v, R.id.cl_lluvia, size, 200, 700);
            v.setInt(R.id.cl_lluvia, "setFlipInterval", each);
            Bitmap[] photos = new Bitmap[frames];
            for (int i = 0; i < frames; i++) {
                photos[i] = shot(art, CieloArt.PARTS, kind, i * each / 1000f, 200, 700, k);
                budget -= photos[i].getByteCount();
            }
            addAll(c, v, R.id.cl_lluvia, photos);
            art.period = CieloArt.LOOP;
        }
        if (storm) {
            // un rayo cada cuatro segundos; el resto del tiempo, una foto vacia que se repite
            Bitmap nothing = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            place(c, v, R.id.cl_rayo, size, 0, 700);
            v.setInt(R.id.cl_rayo, "setFlipInterval", 115);
            Bitmap[] photos = new Bitmap[35];
            for (int i = 0; i < 35; i++) {
                if (i >= 12) {
                    photos[i] = nothing;
                    continue;
                }
                photos[i] = shot(art, CieloArt.BOLT, kind, i * .115f, 0, 700, .4f);
                budget -= photos[i].getByteCount();
            }
            addAll(c, v, R.id.cl_rayo, photos);
        }
        int frames = storm ? 16 : 20;
        float k = (float) Math.sqrt(budget / (frames * 4 * CieloArt.W * 620));
        k = Math.max(.3f, Math.min(.65f, k));
        place(c, v, R.id.cl_nube, size, 0, 620);
        v.setInt(R.id.cl_nube, "setFlipInterval", Math.round(CieloArt.LOOP * 1000 / frames));
        Bitmap[] clouds = new Bitmap[frames];
        for (int i = 0; i < frames; i++)
            clouds[i] = shot(art, CieloArt.BACK, kind, i * CieloArt.LOOP / frames, 0, 620, k);
        addAll(c, v, R.id.cl_nube, clouds);

        taps(c, v, now);
        m.updateAppWidget(id, v);
    }

    /** Al tocar se vuelve a pedir el tiempo. */
    private void refresh(final Context c) {
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    Cielo now = Cielo.load(c, true);
                    AppWidgetManager m = AppWidgetManager.getInstance(c);
                    for (int id : m.getAppWidgetIds(new ComponentName(c, CieloWidget.class))) update(c, m, id, now);
                } catch (Exception e) {
                    android.util.Log.w("Cielo", e);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    /** Vuelve a dibujar todos, despues de cambiar los ajustes. */
    static void redraw(final Context c) {
        new Thread(new Runnable() {
            public void run() {
                Cielo now = Cielo.load(c, false);
                AppWidgetManager m = AppWidgetManager.getInstance(c);
                for (int id : m.getAppWidgetIds(new ComponentName(c, CieloWidget.class))) update(c, m, id, now);
            }
        }).start();
    }

    /** Vista previa para la galeria. */
    public static Bitmap picture(Context c, int w, int h) {
        float d = 2f;
        Bitmap b = Bitmap.createBitmap(Math.round(w * d), Math.round(h * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        canvas.scale(d, d);
        Cielo now = Cielo.sample();
        now.card(canvas, w, h, Cielo.s("Tu ciudad", "Your city"));
        float k = Math.min(w * .92f / CieloArt.W, h * .48f / CieloArt.H);
        canvas.translate((w - CieloArt.W * k) / 2, h * .12f);
        canvas.scale(k, k);
        new CieloArt(c).draw(canvas, now.kind(), 0);
        return b;
    }
}

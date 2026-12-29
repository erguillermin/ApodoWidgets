package com.blackbearblan.widgets.w.musica;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

/** Reproductor: la caratula se convierte en un disco que gira. */
public class MusicaWidget extends AppWidgetProvider {
    private static final String TOGGLE = "musica.TOGGLE", KEY = "musica.KEY";
    private static volatile boolean moving;

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        final Context c = context.getApplicationContext();
        if (KEY.equals(intent.getAction())) {
            Now.press(c, intent.getIntExtra("key", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            Watch.later();
        } else if (TOGGLE.equals(intent.getAction()) && !moving) {
            moving = true;
            final PendingResult pending = goAsync();
            new Thread(new Runnable() {
                public void run() {
                    try {
                        turn(c);
                    } finally {
                        moving = false;
                        draw(c);
                        if (pending != null) pending.finish();
                    }
                }
            }).start();
        }
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    /** Lado de la tarjeta en dp segun el hueco que tenga el widget. */
    private static int size(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        int room = w > 0 && h > 0 ? Math.min(w, h) : 230;
        return room >= 330 ? 330 : room >= 280 ? 280 : room >= 230 ? 230 : room >= 190 ? 190 : 150;
    }

    private static int layout(int size) {
        return size == 330 ? R.layout.mu_330 : size == 280 ? R.layout.mu_280 : size == 230 ? R.layout.mu_230
            : size == 190 ? R.layout.mu_190 : R.layout.mu_150;
    }

    private static int pixels(Context c, int size) {
        return Math.min(640, Math.round(size * c.getResources().getDisplayMetrics().density));
    }

    private static String clock(long ms) {
        long s = ms / 1000;
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    private static int[] ids(Context c) {
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, MusicaWidget.class));
    }

    /** La transicion, fotograma a fotograma. */
    private static void turn(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        boolean toCover = !Now.prefs(c).getBoolean("cover", false);
        Now now = Now.read(c);
        String time = clock(now.position) + (now.duration > 0 ? " / " + clock(now.duration) : "");
        float progress = now.duration > 0 ? now.position / (float) now.duration : 0;
        int frames = 14;
        for (int f = 0; f <= frames; f++) {
            float t = f / (float) frames;
            t = t * t * (3 - 2 * t);
            if (toCover) t = 1 - t;
            for (int id : ids(c)) {
                int size = size(m, id);
                RemoteViews v = new RemoteViews(c.getPackageName(), layout(size));
                v.setImageViewBitmap(R.id.mu_anim, Art.frame(now.art, Math.min(400, pixels(c, size)), t,
                    artist(now), title(now), time, progress));
                v.setViewVisibility(R.id.mu_anim, View.VISIBLE);
                v.setViewVisibility(R.id.mu_player, View.INVISIBLE);
                com.blackbearblan.widgets.Pro.partial(m, id, v);
            }
            try { Thread.sleep(28); } catch (InterruptedException e) { break; }
        }
        Now.prefs(c).edit().putBoolean("cover", toCover).apply();
    }

    private static String title(Now now) { return now.title.isEmpty() ? com.blackbearblan.widgets.T.t("Tu m\u00fasica") : now.title; }

    private static String artist(Now now) {
        return now.title.isEmpty() ? com.blackbearblan.widgets.T.t("Toca para empezar") : now.artist;
    }

    static void draw(Context c) {
        if (moving) return;
        int[] ids = ids(c);
        if (ids.length == 0) return;
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        Now now = Now.read(c);
        boolean cover = Now.prefs(c).getBoolean("cover", false);
        for (int id : ids) {
            int size = size(m, id);
            int side = pixels(c, size);
            RemoteViews v = new RemoteViews(c.getPackageName(), layout(size));
            v.setViewVisibility(R.id.mu_player, cover ? View.INVISIBLE : View.VISIBLE);
            v.setViewVisibility(R.id.mu_anim, cover ? View.VISIBLE : View.GONE);
            if (cover) v.setImageViewBitmap(R.id.mu_anim, Art.frame(now.art, side, 0, "", "", "", 0));
            else {
                v.setImageViewBitmap(R.id.mu_back, Art.back(side));
                Bitmap disc = Art.disc(now.art, Math.min(500, side));
                v.setImageViewBitmap(R.id.mu_disc_a, disc);
                v.setImageViewBitmap(R.id.mu_disc_b, disc);
                v.setImageViewBitmap(R.id.mu_still, disc);
                v.setImageViewBitmap(R.id.mu_hole, Art.hole((int) (side * Art.HOLE * 2)));
                v.setViewVisibility(R.id.mu_spin, now.playing ? View.VISIBLE : View.GONE);
                v.setViewVisibility(R.id.mu_still, now.playing ? View.GONE : View.VISIBLE);
                v.setViewVisibility(R.id.mu_wave, now.playing ? View.VISIBLE : View.GONE);
                v.setViewVisibility(R.id.mu_flat, now.playing ? View.GONE : View.VISIBLE);
                v.setTextViewText(R.id.mu_artist, artist(now));
                v.setTextViewText(R.id.mu_title, title(now));
                v.setChronometer(R.id.mu_time, SystemClock.elapsedRealtime() - now.position, null, now.playing);
                v.setTextViewText(R.id.mu_total, now.duration > 0 ? " / " + clock(now.duration) : "");
                v.setProgressBar(R.id.mu_bar, 1000, now.duration > 0 ? (int) (now.position * 1000 / now.duration) : 0, false);
            }
            PendingIntent toggle = send(c, 600, new Intent(c, MusicaWidget.class).setAction(TOGGLE));
            v.setOnClickPendingIntent(R.id.mu_anim, toggle);
            v.setOnClickPendingIntent(R.id.mu_toggle, toggle);
            v.setOnClickPendingIntent(R.id.mu_prev, key(c, 601, KeyEvent.KEYCODE_MEDIA_PREVIOUS));
            v.setOnClickPendingIntent(R.id.mu_next, key(c, 602, KeyEvent.KEYCODE_MEDIA_NEXT));
            Intent open = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            // sin nada que mostrar, el centro abre la app de musica
            v.setOnClickPendingIntent(R.id.mu_play, now.title.isEmpty()
                ? PendingIntent.getActivity(c, 604, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)
                : key(c, 603, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            Perms.mark(c, MusicaWidget.class.getName(), v);
            com.blackbearblan.widgets.Pro.update(m, id, v);
        }
    }

    /** Solo la barrita, sin volver a mandar las imagenes. */
    static void progress(Context c) {
        if (moving || Now.prefs(c).getBoolean("cover", false)) return;
        int[] ids = ids(c);
        if (ids.length == 0) return;
        Now now = Now.read(c);
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), layout(size(m, id)));
            v.setProgressBar(R.id.mu_bar, 1000, now.duration > 0 ? (int) (now.position * 1000 / now.duration) : 0, false);
            com.blackbearblan.widgets.Pro.partial(m, id, v);
        }
    }

    private static PendingIntent key(Context c, int code, int key) {
        return send(c, code, new Intent(c, MusicaWidget.class).setAction(KEY).putExtra("key", key));
    }

    private static PendingIntent send(Context c, int code, Intent i) {
        return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}

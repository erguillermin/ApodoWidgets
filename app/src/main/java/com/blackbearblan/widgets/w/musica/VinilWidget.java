package com.blackbearblan.widgets.w.musica;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.Perms;
import com.blackbearblan.widgets.R;

/** El tocadiscos del video en la pantalla de inicio. Cada boton es una pieza propia, para que el toque acierte. */
public class VinilWidget extends AppWidgetProvider {
    private static final String KEY = "vinil.KEY";
    private static final int[] SPIN = {R.id.vn_s0, R.id.vn_s1, R.id.vn_s2, R.id.vn_s3, R.id.vn_s4, R.id.vn_s5, R.id.vn_s6,
        R.id.vn_s7, R.id.vn_s8, R.id.vn_s9, R.id.vn_s10, R.id.vn_s11, R.id.vn_s12, R.id.vn_s13, R.id.vn_s14, R.id.vn_s15};
    private static final int[] WAVES = {R.id.vn_w0, R.id.vn_w1, R.id.vn_w2, R.id.vn_w3, R.id.vn_w4, R.id.vn_w5};
    private static String drawn = "";

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        Context c = context.getApplicationContext();
        if (KEY.equals(intent.getAction())) {
            int key = intent.getIntExtra("key", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            if (Local.current() != null) Local.press(key);
            else Now.press(c, key);
            Watch.later();
            // por si el reproductor no avisa del cambio
            final Context app = c;
            final PendingResult done = goAsync();
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                public void run() {
                    draw(app);
                    done.finish();
                }
            }, 600);
        }
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        drawn = "";
        draw(c);
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        drawn = "";
        draw(c);
    }

    private static PendingIntent key(Context c, int code, int key) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, VinilWidget.class).setAction(KEY).putExtra("key", key),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static VinilArt.Song song(Now now) {
        VinilArt.Song s = new VinilArt.Song();
        s.title = now.title.isEmpty() ? "Tu m\u00fasica" : now.title;
        s.artist = now.title.isEmpty() ? "\u2014" : now.artist;
        s.album = now.album.isEmpty() ? "\u2014" : now.album;
        s.art = now.art;
        return s;
    }

    private static String player(Context c, Now now) {
        try {
            android.content.pm.PackageManager p = c.getPackageManager();
            return p.getApplicationLabel(p.getApplicationInfo(now.app, 0)).toString();
        } catch (Exception e) {
            return "Newidget";
        }
    }

    private static Bitmap bitmap(int w, int h) { return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); }

    private static Bitmap button(int kind) {
        Bitmap b = bitmap(90, 90);
        VinilArt.button(new Canvas(b), 90, kind);
        return b;
    }

    private static Bitmap bar(VinilArt.Song s, Now now) {
        Bitmap b = bitmap(450, 45);
        VinilArt.progress(new Canvas(b), 450, 45, s, now.position, now.duration);
        return b;
    }

    public static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, VinilWidget.class));
        if (ids.length == 0) return;
        Now now = Now.read(c);
        // si nada ha cambiado solo avanza la barra: redibujarlo todo haria saltar el giro
        String same = now.title + "|" + now.artist + "|" + now.playing + "|" + now.real + "|" + ids.length;
        if (same.equals(drawn)) {
            progress(c);
            return;
        }
        drawn = same;
        VinilArt.Song s = song(now);
        float density = c.getResources().getDisplayMetrics().density;
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            int high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide < 100) wide = 340;
            if (high < 60) high = 170;
            float u = Math.min(density, 640f / wide);
            int w = Math.round(wide * u), h = Math.round(high * u);
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.vn_widget);

            Bitmap back = bitmap(w, h);
            VinilArt.widgetBack(new Canvas(back), w, h, s, 18 * u);
            v.setImageViewBitmap(R.id.vn_bg, back);

            Bitmap deck = bitmap(360, 360);
            VinilArt.deck(new Canvas(deck), 360, s, now.playing);
            v.setImageViewBitmap(R.id.vn_disc, deck);
            // parado: una galleta quieta; sonando: dieciseis que se turnan
            Bitmap still = bitmap(300, 300);
            VinilArt.spin(new Canvas(still), 300, s, -18);
            v.setImageViewBitmap(R.id.vn_label, still);
            v.setViewVisibility(R.id.vn_label, now.playing ? View.INVISIBLE : View.VISIBLE);
            v.setViewVisibility(R.id.vn_spin, now.playing ? View.VISIBLE : View.INVISIBLE);
            for (int i = 0; i < SPIN.length; i++) {
                if (!now.playing) continue;
                Bitmap frame = bitmap(260, 260);
                VinilArt.spin(new Canvas(frame), 260, s, i * 360f / SPIN.length);
                v.setImageViewBitmap(SPIN[i], frame);
            }

            int right = Math.round(w * .54f);
            Bitmap head = bitmap(right, Math.round(h * .46f));
            VinilArt.heading(new Canvas(head), head.getWidth(), head.getHeight(), s, player(c, now));
            v.setImageViewBitmap(R.id.vn_head, head);

            for (int i = 0; i < WAVES.length; i++) {
                Bitmap wave = bitmap(right, Math.max(12, Math.round(h * .11f)));
                VinilArt.wave(new Canvas(wave), wave.getWidth(), wave.getHeight(), s, i * 1.05f, now.playing);
                v.setImageViewBitmap(WAVES[i], wave);
            }

            v.setImageViewBitmap(R.id.vn_prev, button(-1));
            v.setImageViewBitmap(R.id.vn_play, button(now.playing ? 0 : 2));
            v.setImageViewBitmap(R.id.vn_next, button(1));
            v.setImageViewBitmap(R.id.vn_prog, bar(s, now));

            PendingIntent full = PendingIntent.getActivity(c, 800,
                new Intent(c, VinilActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.vn_deck, full);
            v.setOnClickPendingIntent(R.id.vn_head, full);
            v.setOnClickPendingIntent(R.id.vn_prev, key(c, 805, KeyEvent.KEYCODE_MEDIA_PREVIOUS));
            v.setOnClickPendingIntent(R.id.vn_play, key(c, 806, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            v.setOnClickPendingIntent(R.id.vn_next, key(c, 807, KeyEvent.KEYCODE_MEDIA_NEXT));
            Perms.mark(c, VinilWidget.class.getName(), v);
            m.updateAppWidget(id, v);
        }
    }

    static void progress(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, VinilWidget.class));
        if (ids.length == 0) return;
        Now now = Now.read(c);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.vn_widget);
        v.setImageViewBitmap(R.id.vn_prog, bar(song(now), now));
        for (int id : ids) m.partiallyUpdateAppWidget(id, v);
    }
}

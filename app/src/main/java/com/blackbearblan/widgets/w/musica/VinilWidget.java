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
import android.widget.RemoteViews;

import com.blackbearblan.widgets.Perms;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

/** La tarjeta de vinilo en la pantalla de inicio: un dibujo y encima las zonas que se tocan. */
public class VinilWidget extends AppWidgetProvider {
    private static final String KEY = "vinil.KEY", VOLUME = "vinil.VOLUME";
    private static final int[] LEVELS = {R.id.vn_v1, R.id.vn_v2, R.id.vn_v3, R.id.vn_v4,
        R.id.vn_v5, R.id.vn_v6, R.id.vn_v7, R.id.vn_v8};

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        final Context c = context.getApplicationContext();
        String action = intent.getAction();
        if (VOLUME.equals(action)) {
            int step = intent.getIntExtra("step", 0);
            Mando.volume(c, step != 0 ? Mando.volume(c) + step * .07f : intent.getIntExtra("level", 4) / 8f);
            draw(c);
        } else if (KEY.equals(action)) {
            Mando.press(c, intent.getIntExtra("key", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            Watch.later();
            // por si el reproductor no avisa del cambio
            final PendingResult done = goAsync();
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                public void run() {
                    draw(c);
                    done.finish();
                }
            }, 600);
        }
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    private static PendingIntent send(Context c, int code, String action, String name, int value) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, VinilWidget.class).setAction(action).putExtra(name, value),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, VinilWidget.class));
        if (ids.length == 0) return;
        Now now = Mando.read(c);
        VinilArt.Song s = new VinilArt.Song();
        s.title = now.title.isEmpty() ? T.t("Tu m\u00fasica") : now.title;
        s.artist = now.title.isEmpty() ? T.t("Toca para empezar") : now.artist;
        s.art = now.art;
        String app = now.app.isEmpty() ? "Newidget" : Mando.player(c, now.app);
        float density = c.getResources().getDisplayMetrics().density;
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            int high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide < 100) wide = 340;
            if (high < 60) high = 170;
            float u = Math.min(density, 720f / wide);
            Bitmap card = Bitmap.createBitmap(Math.round(wide * u), Math.round(high * u), Bitmap.Config.ARGB_8888);
            VinilArt.card(new Canvas(card), card.getWidth(), card.getHeight(), s, app, now.playing,
                now.position, now.duration, Mando.volume(c));
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.vn_widget);
            v.setImageViewBitmap(R.id.vn_bg, card);

            PendingIntent full = PendingIntent.getActivity(c, 800,
                new Intent(c, VinilActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.vn_cover, full);
            v.setOnClickPendingIntent(R.id.vn_head, full);
            v.setOnClickPendingIntent(R.id.vn_prev, send(c, 805, KEY, "key", KeyEvent.KEYCODE_MEDIA_PREVIOUS));
            v.setOnClickPendingIntent(R.id.vn_play, send(c, 806, KEY, "key", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            v.setOnClickPendingIntent(R.id.vn_next, send(c, 807, KEY, "key", KeyEvent.KEYCODE_MEDIA_NEXT));
            v.setOnClickPendingIntent(R.id.vn_out, PendingIntent.getActivity(c, 808, Mando.output(c, now.app),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            v.setOnClickPendingIntent(R.id.vn_down, send(c, 809, VOLUME, "step", -1));
            v.setOnClickPendingIntent(R.id.vn_up, send(c, 810, VOLUME, "step", 1));
            for (int i = 0; i < LEVELS.length; i++)
                v.setOnClickPendingIntent(LEVELS[i], send(c, 820 + i, VOLUME, "level", i + 1));
            Perms.mark(c, VinilWidget.class.getName(), v);
            com.blackbearblan.widgets.Pro.update(m, id, v);
        }
    }

    static void progress(Context c) { draw(c); }
}

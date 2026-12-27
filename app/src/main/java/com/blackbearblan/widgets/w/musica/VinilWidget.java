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

/** Reproductor con la funda y el vinilo; la pestana verde abre la pantalla completa. */
public class VinilWidget extends AppWidgetProvider {
    private static final String KEY = "vinil.KEY", LIKE = "vinil.LIKE", BIN = "vinil.BIN";

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        Context c = context.getApplicationContext();
        String action = intent.getAction();
        if (KEY.equals(action)) {
            Now.press(c, intent.getIntExtra("key", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            Watch.later();
        } else if (LIKE.equals(action)) {
            Now now = Now.read(c);
            java.util.Set<String> all = new java.util.HashSet<String>(c.getSharedPreferences("vinil", 0)
                .getStringSet("gustan", java.util.Collections.<String>emptySet()));
            String key = now.artist + "|" + now.title;
            if (!now.title.isEmpty() && !all.remove(key)) all.add(key);
            c.getSharedPreferences("vinil", 0).edit().putStringSet("gustan", all).apply();
            draw(c);
        } else if (BIN.equals(action)) {
            Now now = Now.read(c);
            Coleccion.forget(c, now.artist, now.album, now.title);
            android.widget.Toast.makeText(c, "Car\u00e1tula quitada de tu colecci\u00f3n", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    private static PendingIntent send(Context c, int code, Intent i) {
        return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static VinilArt.Song song(Now now) {
        VinilArt.Song s = new VinilArt.Song();
        s.title = now.title.isEmpty() ? "Tu m\u00fasica" : now.title;
        s.artist = now.title.isEmpty() ? "Toca play para empezar" : now.artist;
        s.album = now.album;
        s.art = now.art;
        return s;
    }

    public static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, VinilWidget.class));
        if (ids.length == 0) return;
        Now now = Now.read(c);
        boolean liked = c.getSharedPreferences("vinil", 0)
            .getStringSet("gustan", java.util.Collections.<String>emptySet()).contains(now.artist + "|" + now.title);
        float density = c.getResources().getDisplayMetrics().density;
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            int high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide < 100) wide = 340;
            if (high < 60) high = 150;
            float u = Math.min(density, 760f / wide);
            int w = Math.round(wide * u), h = Math.round(high * u);
            Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            VinilArt.card(new Canvas(b), w, h, song(now), now.position, now.duration, now.playing, liked);
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.vn_widget);
            v.setImageViewBitmap(R.id.vn_img, b);
            // las zonas que se tocan se ajustan a la tarjeta dibujada
            float k = Math.min(wide / VinilArt.W, high / VinilArt.H);
            int side = Math.round((wide - VinilArt.W * k) / 2 * density);
            int top = Math.round((high - VinilArt.H * k) / 2 * density);
            v.setViewPadding(R.id.vn_zones, side, top, side, top);
            PendingIntent full = PendingIntent.getActivity(c, 800,
                new Intent(c, VinilActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.vn_cover, full);
            v.setOnClickPendingIntent(R.id.vn_top, full);
            v.setOnClickPendingIntent(R.id.vn_play, send(c, 801, new Intent(c, VinilWidget.class).setAction(KEY)
                .putExtra("key", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE).setData(android.net.Uri.parse("vinil:play"))));
            v.setOnClickPendingIntent(R.id.vn_next, send(c, 802, new Intent(c, VinilWidget.class).setAction(KEY)
                .putExtra("key", KeyEvent.KEYCODE_MEDIA_NEXT).setData(android.net.Uri.parse("vinil:next"))));
            v.setOnClickPendingIntent(R.id.vn_bin, send(c, 803, new Intent(c, VinilWidget.class).setAction(BIN)));
            v.setOnClickPendingIntent(R.id.vn_heart, send(c, 804, new Intent(c, VinilWidget.class).setAction(LIKE)));
            Perms.mark(c, VinilWidget.class.getName(), v);
            m.updateAppWidget(id, v);
        }
    }
}

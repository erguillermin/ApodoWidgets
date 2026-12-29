package com.blackbearblan.widgets.w.musica;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.Perms;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

/** La biblioteca de musica en la pantalla de inicio. */
public class BibliotecaWidget extends AppWidgetProvider {
    private static final String PLAY = "biblioteca.PLAY";
    static final String SLEEP = "biblioteca.SLEEP";
    private static String drawn = "";

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        final Context c = context.getApplicationContext();
        if (SLEEP.equals(intent.getAction())) {
            c.getSharedPreferences("vinil", 0).edit().putInt("sleep", 0).apply();
            Mando.pause(c);
        } else if (PLAY.equals(intent.getAction())) {
            Mando.press(c, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            Watch.later();
            final PendingResult done = goAsync();
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                public void run() {
                    draw(c);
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

    private static PendingIntent open(Context c, int code, boolean player) {
        return PendingIntent.getActivity(c, code, new Intent(c, BibliotecaActivity.class)
            .setAction(player ? "player" : "library").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Cuando llegan caratulas nuevas. */
    static void redraw(Context c) {
        drawn = "";
        draw(c);
    }

    public static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, BibliotecaWidget.class));
        if (ids.length == 0) return;
        Now now = Mando.read(c);
        String same = now.title + "|" + now.artist + "|" + now.playing + "|" + now.real + "|" + ids.length + "|" + Lista.mark(c);
        if (same.equals(drawn)) return;
        drawn = same;
        BiblioArt.State s = new BiblioArt.State();
        Biblio.load(c, 0, "").fill(c, s, 6);
        s.song.title = now.title.isEmpty() ? T.t("Tu m\u00fasica") : now.title;
        s.song.artist = now.title.isEmpty() ? T.t("Toca para empezar") : now.artist;
        s.song.art = now.art;
        s.playing = now.playing;
        float density = c.getResources().getDisplayMetrics().density;
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            int high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide < 100) wide = 340;
            if (high < 100) high = 520;
            // siempre ocupa el hueco entero: con menos alto se ensenan menos cosas
            float unit = wide / BiblioArt.WIDE;
            float units = Math.max(100, high / unit);
            float k = Math.min(density * unit, 720 / BiblioArt.WIDE);
            Bitmap picture = Bitmap.createBitmap(Math.round(BiblioArt.WIDE * k), Math.round(units * k), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(picture);
            canvas.scale(k, k);
            Path round = new Path();
            round.addRoundRect(new RectF(0, 0, BiblioArt.WIDE, units), 30, 30, Path.Direction.CW);
            canvas.clipPath(round);
            BiblioArt.widget(canvas, units, s);

            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.bt_widget);
            v.setImageViewBitmap(R.id.bt_image, picture);
            v.setOnClickPendingIntent(R.id.bt_image, open(c, 900, false));
            // zonas del mini reproductor, donde esta dibujado
            float mini = BiblioArt.mini(units);
            zone(v, R.id.bt_mini_box, density, wide, high, 8 * unit, (mini + 4) * unit, 312 * unit, (mini + 86) * unit);
            zone(v, R.id.bt_play_box, density, wide, high, 316 * unit, (mini + 10) * unit, 376 * unit, (mini + 78) * unit);
            v.setOnClickPendingIntent(R.id.bt_mini, open(c, 901, true));
            v.setOnClickPendingIntent(R.id.bt_play, PendingIntent.getBroadcast(c, 902,
                new Intent(c, BibliotecaWidget.class).setAction(PLAY),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            Perms.mark(c, BibliotecaWidget.class.getName(), v);
            com.blackbearblan.widgets.Pro.update(m, id, v);
        }
    }

    private static void zone(RemoteViews v, int box, float d, int wide, int high, float l, float t, float r, float b) {
        v.setViewPadding(box, Math.max(0, Math.round(l * d)), Math.max(0, Math.round(t * d)),
            Math.max(0, Math.round((wide - r) * d)), Math.max(0, Math.round((high - b) * d)));
    }
}

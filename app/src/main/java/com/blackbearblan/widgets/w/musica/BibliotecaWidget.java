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

    public static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, BibliotecaWidget.class));
        if (ids.length == 0) return;
        Now now = Mando.read(c);
        String same = now.title + "|" + now.artist + "|" + now.playing + "|" + now.real + "|" + ids.length;
        if (same.equals(drawn)) return;
        drawn = same;
        BiblioArt.State s = new BiblioArt.State();
        Biblio.load(c, 0, "").fill(c, s);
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
            // el dibujo nunca es mas bajo de 560: en un hueco pequeno se ve entero y mas estrecho
            float units = Math.max(560, high * BiblioArt.WIDE / wide);
            float unit = Math.min(wide / BiblioArt.WIDE, high / units);
            float k = Math.min(density * unit, 640 / BiblioArt.WIDE);
            Bitmap picture = Bitmap.createBitmap(Math.round(BiblioArt.WIDE * k), Math.round(units * k), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(picture);
            canvas.scale(k, k);
            Path round = new Path();
            round.addRoundRect(new RectF(0, 0, BiblioArt.WIDE, units), 30, 30, Path.Direction.CW);
            canvas.clipPath(round);
            BiblioArt.library(canvas, units, s);
            BiblioArt.player(canvas, units, s);

            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.bt_widget);
            v.setImageViewBitmap(R.id.bt_image, picture);
            v.setOnClickPendingIntent(R.id.bt_image, open(c, 900, false));
            // zonas del mini reproductor, donde esta dibujado
            float left = (wide - BiblioArt.WIDE * unit) / 2, top = (high - units * unit) / 2;
            zone(v, R.id.bt_mini_box, density, wide, high, left + 8 * unit, top + (units - 172) * unit,
                left + 312 * unit, top + (units - 84) * unit);
            zone(v, R.id.bt_play_box, density, wide, high, left + 316 * unit, top + (units - 160) * unit,
                left + 376 * unit, top + (units - 96) * unit);
            v.setOnClickPendingIntent(R.id.bt_mini, open(c, 901, true));
            v.setOnClickPendingIntent(R.id.bt_play, PendingIntent.getBroadcast(c, 902,
                new Intent(c, BibliotecaWidget.class).setAction(PLAY),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            Perms.mark(c, BibliotecaWidget.class.getName(), v);
            m.updateAppWidget(id, v);
        }
    }

    private static void zone(RemoteViews v, int box, float d, int wide, int high, float l, float t, float r, float b) {
        v.setViewPadding(box, Math.max(0, Math.round(l * d)), Math.max(0, Math.round(t * d)),
            Math.max(0, Math.round((wide - r) * d)), Math.max(0, Math.round((high - b) * d)));
    }
}

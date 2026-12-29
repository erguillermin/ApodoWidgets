package com.blackbearblan.widgets.w.musica;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.View;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.Perms;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

/** Caratula con la letra por palabras y el vinilo asomando y girando. */
public class KaraokeWidget extends AppWidgetProvider {
    private static final String PLAY = "karaoke.PLAY";
    private static final int[] SIZES = {250, 300, 340, 380};
    private static final int[] LAYOUTS = {R.layout.lt_250, R.layout.lt_300, R.layout.lt_340, R.layout.lt_380};
    private static final Handler main = new Handler(Looper.getMainLooper());

    private static Context app;
    private static Now last;            // lo ultimo leido, para no decodificar la caratula en cada paso
    private static String shown = "";
    private static long second = -1;

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        final Context c = context.getApplicationContext();
        if (!PLAY.equals(intent.getAction())) return;
        Mando.press(c, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
        Watch.later();
        final PendingResult done = goAsync();
        main.postDelayed(new Runnable() {
            public void run() {
                draw(c);
                done.finish();
            }
        }, 600);
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    private static int[] ids(Context c) {
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, KaraokeWidget.class));
    }

    /** El tamano mas grande que cabe en el hueco. */
    private static int pick(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (wide < 100) wide = 340;
        if (high < 100) high = 240;
        int best = 0;
        for (int i = 0; i < SIZES.length; i++)
            if (SIZES[i] <= wide + 8 && SIZES[i] * KaraokeArt.HIGH / KaraokeArt.WIDE <= high + 8) best = i;
        return best;
    }

    public static void draw(Context c) {
        app = c.getApplicationContext();
        main.removeCallbacks(tick);
        int[] ids = ids(c);
        if (ids.length == 0) return;
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        Now now = Mando.read(c);
        last = now;
        boolean none = now.title.isEmpty();
        Bitmap face = none ? null : Foto.of(c, now.artist, redraw);
        if (face == null) face = now.art;
        float density = c.getResources().getDisplayMetrics().density;
        shown = "";
        second = -1;
        for (int id : ids) {
            int size = pick(m, id);
            float k = Math.min(1f, SIZES[size] * density / KaraokeArt.WIDE);
            int w = Math.round(KaraokeArt.WIDE * k), h = Math.round(KaraokeArt.HIGH * k);
            Bitmap base = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(base);
            canvas.scale(k, k);
            KaraokeArt.base(canvas, face, none ? T.t("Tu m\u00fasica") : now.title, none ? T.t("Toca para empezar") : now.artist);
            Bitmap card = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            canvas = new Canvas(card);
            canvas.scale(k, k);
            KaraokeArt.card(canvas, now.art, now.playing);
            int side = Math.max(8, Math.round(KaraokeArt.LABEL * 2 * k));
            Bitmap label = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
            KaraokeArt.label(new Canvas(label), now.art, side);

            RemoteViews v = new RemoteViews(c.getPackageName(), LAYOUTS[size]);
            v.setImageViewBitmap(R.id.lt_base, base);
            v.setImageViewBitmap(R.id.lt_card, card);
            v.setImageViewBitmap(R.id.lt_disc_a, label);
            v.setImageViewBitmap(R.id.lt_disc_b, label);
            v.setImageViewBitmap(R.id.lt_still, label);
            v.setViewVisibility(R.id.lt_spin, now.playing ? View.VISIBLE : View.GONE);
            v.setViewVisibility(R.id.lt_still, now.playing ? View.GONE : View.VISIBLE);
            v.setTextViewTextSize(R.id.lt_time, TypedValue.COMPLEX_UNIT_DIP, 36 * SIZES[size] / KaraokeArt.WIDE);

            PendingIntent full = PendingIntent.getActivity(c, 900,
                new Intent(c, KaraokeActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.lt_root, full);
            v.setOnClickPendingIntent(R.id.lt_pause, PendingIntent.getBroadcast(c, 901,
                new Intent(c, KaraokeWidget.class).setAction(PLAY),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            Perms.mark(c, KaraokeWidget.class.getName(), v);
            com.blackbearblan.widgets.Pro.update(m, id, v);
        }
        step();
    }

    private static final Runnable redraw = new Runnable() {
        public void run() { if (app != null) draw(app); }
    };

    private static final Runnable tick = new Runnable() {
        public void run() { step(); }
    };

    /** Solo cambia la letra y el tiempo, y solo cuando de verdad cambian. */
    private static void step() {
        main.removeCallbacks(tick);
        if (app == null || last == null) return;
        int[] ids = ids(app);
        if (ids.length == 0) return;
        Now now = last;
        long position = now.position;
        boolean playing = now.playing;
        MediaController player = Now.player(app);
        if (Local.current() != null) {
            position = Local.position();
            playing = Local.playing();
        } else if (player != null && player.getPlaybackState() != null) {
            PlaybackState state = player.getPlaybackState();
            playing = state.getState() == PlaybackState.STATE_PLAYING;
            position = Math.max(0, state.getPosition());
            if (playing && state.getLastPositionUpdateTime() > 0)
                position += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime()) * state.getPlaybackSpeed());
        }
        boolean on = ((PowerManager) app.getSystemService(Context.POWER_SERVICE)).isInteractive();
        if (on) paint(ids, now, position);
        // sin sonar no hace falta seguir: al darle a play llega el aviso del reproductor
        if (playing) main.postDelayed(tick, on ? 300 : 3000);
    }

    private static void paint(int[] ids, Now now, long position) {
        Letra lyrics = Letra.of(app, now, redraw);
        String line;
        int sung;
        if (now.title.isEmpty()) {
            line = "";
            sung = 0;
        } else if (lyrics.times.isEmpty()) {
            line = lyrics.lines.isEmpty() ? lyrics.status
                : (T.en() ? "Lyrics without timing" : "Letra sin tiempos");
            sung = 99;
        } else {
            int at = lyrics.at(position);
            line = at < 0 || lyrics.lines.get(at).trim().isEmpty() ? "\u266a" : lyrics.lines.get(at).trim();
            sung = 99;
            if (at >= 0) {
                // la letra trae la hora de cada frase; las palabras se reparten dentro de ella
                long from = lyrics.times.get(at);
                long to = at + 1 < lyrics.times.size() ? lyrics.times.get(at + 1) : from + 5000;
                int count = line.split("\\s+").length;
                long length = Math.max(1, Math.min(to - from, count * 550L + 400));
                sung = 1 + (int) (count * Math.max(0, position - from) / length);
                sung = Math.min(sung, count);
            }
        }
        String key = line + "#" + sung;
        long s = position / 1000;
        boolean text = !key.equals(shown), clock = s != second;
        if (!text && !clock) return;
        shown = key;
        second = s;
        AppWidgetManager m = AppWidgetManager.getInstance(app);
        float density = app.getResources().getDisplayMetrics().density;
        for (int id : ids) {
            int size = pick(m, id);
            RemoteViews v = new RemoteViews(app.getPackageName(), LAYOUTS[size]);
            v.setTextViewText(R.id.lt_time, s < 60 ? s + "s" : s / 60 + "m " + s % 60 + "s");
            if (text) {
                float k = Math.min(1f, SIZES[size] * density / KaraokeArt.WIDE);
                Bitmap words = Bitmap.createBitmap(Math.round(KaraokeArt.WIDE * k), Math.round(KaraokeArt.HIGH * k),
                    Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(words);
                canvas.scale(k, k);
                if (!line.isEmpty()) KaraokeArt.words(canvas, line, sung);
                v.setImageViewBitmap(R.id.lt_words, words);
            }
            com.blackbearblan.widgets.Pro.partial(m, id, v);
        }
    }
}

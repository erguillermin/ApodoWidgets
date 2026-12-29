package com.blackbearblan.widgets.w.musica;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.media.Rating;
import android.media.session.*;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

/** Reproductor horizontal con caratula sobresaliente. */
public class TarjetaWidget extends AppWidgetProvider {
    private static final String KEY = "tarjeta.KEY", LIKE = "tarjeta.LIKE";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("tarjeta", 0); }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        Context c = context.getApplicationContext();
        if (KEY.equals(intent.getAction())) {
            Now.press(c, intent.getIntExtra("key", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            Watch.later();
        } else if (LIKE.equals(intent.getAction())) {
            like(c);
            draw(c);
        }
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    private static String song(Now now) { return now.artist + "|" + now.title; }

    /** Marca la cancion y, si el reproductor lo admite, se lo dice. */
    private static void like(Context c) {
        Now now = Now.read(c);
        if (now.title.isEmpty()) return;
        boolean liked = !song(now).equals(prefs(c).getString("liked", ""));
        prefs(c).edit().putString("liked", liked ? song(now) : "").apply();
        MediaController player = Now.player(c);
        if (player != null && player.getRatingType() == Rating.RATING_HEART)
            player.getTransportControls().setRating(Rating.newHeartRating(liked));
    }

    private static int[] ids(Context c) {
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, TarjetaWidget.class));
    }

    private static int size(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        // manda el ancho; al bajar el alto la tarjeta no encoge, solo sobresale menos la caratula
        int room = w > 0 && h > 0 ? Math.min(w, h * 556 / 170) : 340;
        return room >= 420 ? 420 : room >= 380 ? 380 : room >= 340 ? 340 : room >= 300 ? 300 : 250;
    }

    /** El widget completo; tambien sirve de vista previa en los ajustes. */
    static RemoteViews views(Context c, int size, Now now) { return views(c, size, now, 0); }

    /** high es el alto disponible en dp, o 0 si no hay limite. */
    static RemoteViews views(Context c, int size, Now now, int high) {
        // lo que queda fuera por arriba y por abajo, en unidades del dibujo (556 de ancho)
        float hidden = high > 0 ? Math.max(0, (275f * size / 556 - high) / 2) * 556 / size : 0;
        int layout = size == 420 ? R.layout.tj_420 : size == 380 ? R.layout.tj_380 : size == 340 ? R.layout.tj_340
            : size == 300 ? R.layout.tj_300 : R.layout.tj_250;
        RemoteViews v = new RemoteViews(c.getPackageName(), layout);
        SharedPreferences p = prefs(c);
        boolean white = p.getBoolean("white", false);
        int ink = white ? 0xFFFFFFFF : 0xFF111111, paper = white ? 0xFF111111 : 0xFFFFFFFF;
        int width = Math.min(820, Math.round(size * c.getResources().getDisplayMetrics().density));
        v.setImageViewBitmap(R.id.tj_bg, TarjetaArt.draw(now.art, width, p.getInt("opacity", 100), p.getInt("shadow", 50), white, hidden));
        v.setTextViewText(R.id.tj_artist, now.title.isEmpty() ? com.blackbearblan.widgets.T.t("Tu m\u00fasica") : now.artist);
        v.setTextViewText(R.id.tj_title, now.title.isEmpty() ? com.blackbearblan.widgets.T.t("Toca play para empezar") : now.title);
        for (int text : new int[] {R.id.tj_artist, R.id.tj_title, R.id.tj_time, R.id.tj_left}) v.setTextColor(text, ink);
        for (int icon : new int[] {R.id.tj_heart, R.id.tj_plus, R.id.tj_share, R.id.tj_prev, R.id.tj_next, R.id.tj_circle})
            v.setInt(icon, "setColorFilter", ink);
        v.setInt(R.id.tj_play, "setColorFilter", paper);
        v.setImageViewResource(R.id.tj_play, now.playing ? R.drawable.tj_pause : R.drawable.tj_play);
        v.setImageViewResource(R.id.tj_heart, !now.title.isEmpty() && song(now).equals(p.getString("liked", ""))
            ? R.drawable.tj_heart_on : R.drawable.tj_heart);
        int progress = now.duration > 0 ? (int) (now.position * 1000 / now.duration) : 0;
        v.setViewVisibility(R.id.tj_bar_dark, white ? View.GONE : View.VISIBLE);
        v.setViewVisibility(R.id.tj_bar_light, white ? View.VISIBLE : View.GONE);
        v.setProgressBar(R.id.tj_bar_dark, 1000, progress, false);
        v.setProgressBar(R.id.tj_bar_light, 1000, progress, false);
        long clock = SystemClock.elapsedRealtime();
        v.setChronometer(R.id.tj_time, clock - now.position, null, now.playing);
        v.setBoolean(R.id.tj_left, "setCountDown", true);
        v.setChronometer(R.id.tj_left, clock + Math.max(0, now.duration - now.position), null, now.playing);
        v.setViewVisibility(R.id.tj_left, now.duration > 0 ? View.VISIBLE : View.GONE);
        return v;
    }

    private static PendingIntent activity(Context c, int code, Intent i) {
        return PendingIntent.getActivity(c, code, i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent send(Context c, int code, Intent i) {
        return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent key(Context c, int code, int key) {
        return send(c, code, new Intent(c, TarjetaWidget.class).setAction(KEY).putExtra("key", key));
    }

    public static void draw(Context c) {
        int[] ids = ids(c);
        if (ids.length == 0) return;
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        Now now = Now.read(c);
        Intent music = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC);
        Intent own = now.app.isEmpty() ? null : c.getPackageManager().getLaunchIntentForPackage(now.app);
        String text = now.title.isEmpty() ? com.blackbearblan.widgets.T.t("Estoy escuchando m\u00fasica") : now.artist + " - " + now.title;
        Intent share = Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), com.blackbearblan.widgets.T.t("Compartir"));
        for (int id : ids) {
            RemoteViews v = views(c, size(m, id), now,
                m.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0));
            v.setOnClickPendingIntent(R.id.tj_art, activity(c, 700, own != null ? own : music));
            v.setOnClickPendingIntent(R.id.tj_plus, activity(c, 701, own != null ? own : music));
            v.setOnClickPendingIntent(R.id.tj_share, activity(c, 702, share));
            v.setOnClickPendingIntent(R.id.tj_heart, send(c, 703, new Intent(c, TarjetaWidget.class).setAction(LIKE)));
            PendingIntent settings = activity(c, 704, new Intent(c, TarjetaActivity.class));
            v.setOnClickPendingIntent(R.id.tj_artist, settings);
            v.setOnClickPendingIntent(R.id.tj_title, settings);
            v.setOnClickPendingIntent(R.id.tj_prev, key(c, 705, KeyEvent.KEYCODE_MEDIA_PREVIOUS));
            v.setOnClickPendingIntent(R.id.tj_next, key(c, 706, KeyEvent.KEYCODE_MEDIA_NEXT));
            PendingIntent play = key(c, 707, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            v.setOnClickPendingIntent(R.id.tj_play, play);
            v.setOnClickPendingIntent(R.id.tj_circle, play);
            Perms.mark(c, TarjetaWidget.class.getName(), v);
            com.blackbearblan.widgets.Pro.update(m, id, v);
        }
    }

    static void progress(Context c) {
        int[] ids = ids(c);
        if (ids.length == 0) return;
        Now now = Now.read(c);
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int progress = now.duration > 0 ? (int) (now.position * 1000 / now.duration) : 0;
        for (int id : ids) {
            int size = size(m, id);
            RemoteViews v = new RemoteViews(c.getPackageName(), size == 420 ? R.layout.tj_420 : size == 380 ? R.layout.tj_380
                : size == 340 ? R.layout.tj_340 : size == 300 ? R.layout.tj_300 : R.layout.tj_250);
            v.setProgressBar(R.id.tj_bar_dark, 1000, progress, false);
            v.setProgressBar(R.id.tj_bar_light, 1000, progress, false);
            com.blackbearblan.widgets.Pro.partial(m, id, v);
        }
    }
}

package com.blackbearblan.widgets.w.musica;

import android.content.*;
import android.media.MediaMetadata;
import android.media.session.*;
import android.os.*;
import java.util.*;

/** Avisa al widget cuando cambia la cancion. Lo arranca el servicio de avisos. */
public final class Watch {
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<MediaController, MediaController.Callback> watched = new HashMap<MediaController, MediaController.Callback>();
    private static MediaSessionManager.OnActiveSessionsChangedListener listener;
    private static Context app;

    private static final Runnable redraw = new Runnable() {
        public void run() { if (app == null) return; Now.read(app); MusicaWidget.draw(app); TarjetaWidget.draw(app); VinilWidget.draw(app); BibliotecaWidget.draw(app); KaraokeWidget.draw(app); }
    };

    // mientras suena, la barrita avanza
    private static final Runnable tick = new Runnable() {
        public void run() {
            if (app == null) return;
            MediaController player = Now.player(app);
            PowerManager power = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (player != null && player.getPlaybackState() != null && power.isInteractive()
                    && player.getPlaybackState().getState() == PlaybackState.STATE_PLAYING) { MusicaWidget.progress(app); TarjetaWidget.progress(app); VinilWidget.progress(app); }
            main.postDelayed(this, 5000);
        }
    };

    static void later() {
        main.removeCallbacks(redraw);
        main.postDelayed(redraw, 250);
    }

    public static void start(Context c) {
        stop();
        app = c.getApplicationContext();
        try {
            MediaSessionManager m = (MediaSessionManager) app.getSystemService(Context.MEDIA_SESSION_SERVICE);
            listener = new MediaSessionManager.OnActiveSessionsChangedListener() {
                public void onActiveSessionsChanged(List<MediaController> all) {
                    follow(all);
                    later();
                }
            };
            m.addOnActiveSessionsChangedListener(listener, new ComponentName(app, com.blackbearblan.widgets.w.rw.Mails.class), main);
            follow(Now.sessions(app));
            later();
            main.post(tick);
        } catch (RuntimeException ignored) {}
    }

    public static void stop() {
        main.removeCallbacks(tick);
        if (app != null && listener != null)
            ((MediaSessionManager) app.getSystemService(Context.MEDIA_SESSION_SERVICE)).removeOnActiveSessionsChangedListener(listener);
        listener = null;
        follow(null);
    }

    private static void follow(List<MediaController> all) {
        for (Map.Entry<MediaController, MediaController.Callback> e : watched.entrySet()) e.getKey().unregisterCallback(e.getValue());
        watched.clear();
        if (all == null) return;
        for (MediaController c : all) {
            MediaController.Callback callback = new MediaController.Callback() {
                @Override public void onPlaybackStateChanged(PlaybackState s) { later(); }
                @Override public void onMetadataChanged(MediaMetadata m) { later(); }
                @Override public void onQueueChanged(List<android.media.session.MediaSession.QueueItem> q) { later(); }
                @Override public void onSessionDestroyed() { later(); }
            };
            c.registerCallback(callback, main);
            watched.put(c, callback);
        }
    }
}

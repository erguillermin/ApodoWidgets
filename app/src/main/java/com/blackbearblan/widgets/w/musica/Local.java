package com.blackbearblan.widgets.w.musica;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.AudioAttributes;
import android.media.MediaMetadata;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;

import java.util.List;

/** Toca la musica guardada en el movil y la anuncia como un reproductor mas. */
final class Local {
    private Local() {}

    private static MediaPlayer player;
    private static MediaSession session;
    private static List<Coleccion.Item> queue;
    private static int at;
    static boolean shuffle, repeat;
    static float speed = 1;
    private static Context app;

    static void play(Context c, List<Coleccion.Item> songs, int index) {
        app = c.getApplicationContext();
        queue = songs;
        at = index;
        if (session == null) {
            session = new MediaSession(app, "Newidget");
            session.setCallback(new MediaSession.Callback() {
                @Override public void onPlay() { toggle(true); }
                @Override public void onPause() { toggle(false); }
                @Override public void onSkipToNext() { skip(1); }
                @Override public void onSkipToPrevious() { skip(-1); }
                @Override public void onSeekTo(long ms) {
                    if (player != null) player.seekTo((int) ms);
                    state();
                }
            });
        }
        start();
    }

    private static void start() {
        release();
        final Coleccion.Item it = queue.get(at);
        if (it.uri == null) return;
        try {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            player.setDataSource(app, it.uri);
            player.prepare();
            player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                public void onCompletion(MediaPlayer m) {
                    if (repeat) start();
                    else skip(1);
                }
            });
            player.start();
            apply();
            Bitmap art = it.song(app).art;
            session.setMetadata(new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, it.title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, it.artist)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, it.album)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, player.getDuration())
                .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art).build());
            session.setActive(true);
            state();
        } catch (Exception e) {
            android.util.Log.w("Local", e);
            release();
        }
    }

    private static void release() {
        if (player != null) player.release();
        player = null;
    }

    private static void toggle(boolean on) {
        if (player == null) return;
        if (on) {
            player.start();
            apply();
        }
        else player.pause();
        state();
    }

    /** Otra del mismo artista, dando la vuelta. */
    private static void skip(int way) {
        if (queue == null || queue.isEmpty()) return;
        if (shuffle && queue.size() > 1) way = 1 + (int) (Math.random() * (queue.size() - 1));
        for (int i = 0; i < queue.size(); i++) {
            at = (at + way + queue.size()) % queue.size();
            if (queue.get(at).uri != null) break;
        }
        start();
    }

    static Coleccion.Item current() { return player == null ? null : queue.get(at); }
    static boolean playing() { return player != null && player.isPlaying(); }
    static long position() { return player == null ? 0 : player.getCurrentPosition(); }
    static long duration() { return player == null ? 0 : player.getDuration(); }

    static void press(int key) {
        if (key == android.view.KeyEvent.KEYCODE_MEDIA_NEXT) skip(1);
        else if (key == android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS) skip(-1);
        else toggle(!playing());
    }

    static void seek(long ms) {
        if (player != null) player.seekTo((int) ms);
        state();
    }

    static void speed(float to) {
        speed = to;
        apply();
        state();
    }

    private static void apply() {
        // cambiar la velocidad en pausa la pondria a sonar
        if (player == null || !player.isPlaying()) return;
        try {
            player.setPlaybackParams(player.getPlaybackParams().setSpeed(speed));
        } catch (RuntimeException ignored) {}
    }

    /** Se calla cuando se manda sonar otra cosa. */
    static void stop() {
        release();
        if (session != null) session.setActive(false);
    }

    private static void state() {
        if (session == null || player == null) return;
        session.setPlaybackState(new PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_PLAY_PAUSE
                | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS | PlaybackState.ACTION_SEEK_TO)
            .setState(player.isPlaying() ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED,
                player.getCurrentPosition(), speed).build());
    }
}

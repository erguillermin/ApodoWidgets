package com.blackbearblan.widgets.w.musica;

import android.content.*;
import android.graphics.*;
import android.media.*;
import android.media.session.*;
import android.net.Uri;
import android.os.SystemClock;
import android.view.KeyEvent;
import java.io.*;
import java.util.List;

/** Lo que esta sonando en el reproductor que use la persona, sea cual sea. */
final class Now {
    String title = "", artist = "", album = "", app = "";
    long position, duration;
    boolean playing, real;             // real: la caratula es de verdad, no la de relleno
    Bitmap art;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("musica", 0); }

    static List<MediaController> sessions(Context c) {
        try {
            MediaSessionManager m = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
            return m.getActiveSessions(new ComponentName(c, com.blackbearblan.widgets.w.rw.Mails.class));
        } catch (RuntimeException e) {
            return null;                    // sin permiso de acceso a avisos
        }
    }

    /** El reproductor que suena; si no suena ninguno, el ultimo usado. */
    static MediaController player(Context c) {
        List<MediaController> all = sessions(c);
        if (all == null || all.isEmpty()) return null;
        for (MediaController m : all)
            if (m.getPlaybackState() != null && m.getPlaybackState().getState() == PlaybackState.STATE_PLAYING) return m;
        return all.get(0);
    }

    private static String first(MediaMetadata m, String... keys) {
        for (String key : keys) {
            CharSequence v = m.getText(key);
            if (v != null && v.length() > 0) return v.toString();
        }
        return "";
    }

    static Now read(Context c) {
        Now now = new Now();
        SharedPreferences p = prefs(c);
        MediaController player = player(c);
        MediaMetadata m = player == null ? null : player.getMetadata();
        File saved = new File(c.getFilesDir(), "musica.png");
        if (m != null) {
            now.app = player.getPackageName();
            now.title = first(m, MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
            now.artist = first(m, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST,
                MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
            now.album = first(m, MediaMetadata.METADATA_KEY_ALBUM);
            now.duration = Math.max(0, m.getLong(MediaMetadata.METADATA_KEY_DURATION));
            PlaybackState state = player.getPlaybackState();
            if (state != null) {
                now.playing = state.getState() == PlaybackState.STATE_PLAYING;
                now.position = Math.max(0, state.getPosition());
                if (now.playing && state.getLastPositionUpdateTime() > 0)
                    now.position += (long) ((SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime()) * state.getPlaybackSpeed());
                if (now.duration > 0) now.position = Math.min(now.position, now.duration);
            }
            now.art = art(c, m);
            // se guarda para verlo aunque el reproductor se cierre
            String key = now.app + "|" + now.title + "|" + now.artist + "|" + (now.art != null);
            if (!key.equals(p.getString("key", ""))) {
                if (now.art == null) saved.delete();
                else try (OutputStream out = new FileOutputStream(saved)) {
                    Coleccion.remember(c, now);
                    now.art.compress(Bitmap.CompressFormat.PNG, 100, out);
                } catch (IOException ignored) {}
                p.edit().putString("album", now.album).putString("key", key).putString("title", now.title).putString("artist", now.artist)
                    .putString("app", now.app).putLong("duration", now.duration).apply();
            }
            p.edit().putLong("position", now.position).apply();
        } else {
            now.title = p.getString("title", "");
            now.album = p.getString("album", "");
            now.artist = p.getString("artist", "");
            now.app = p.getString("app", "");
            now.duration = p.getLong("duration", 0);
            now.position = p.getLong("position", 0);
        }
        if (now.art == null) now.art = BitmapFactory.decodeFile(saved.getPath());
        now.real = now.art != null;
        if (now.art == null) now.art = Art.placeholder();
        return now;
    }

    private static Bitmap art(Context c, MediaMetadata m) {
        for (String key : new String[] {MediaMetadata.METADATA_KEY_ALBUM_ART, MediaMetadata.METADATA_KEY_ART,
                MediaMetadata.METADATA_KEY_DISPLAY_ICON}) {
            Bitmap b = m.getBitmap(key);
            if (b != null) return small(b);
        }
        String uri = first(m, MediaMetadata.METADATA_KEY_ALBUM_ART_URI, MediaMetadata.METADATA_KEY_ART_URI,
            MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI);
        if (uri.startsWith("content:") || uri.startsWith("file:")) {
            try (InputStream in = c.getContentResolver().openInputStream(Uri.parse(uri))) {
                Bitmap b = BitmapFactory.decodeStream(in);
                if (b != null) return small(b);
            } catch (IOException | RuntimeException ignored) {}
        }
        return null;
    }

    private static Bitmap small(Bitmap b) {
        if (android.os.Build.VERSION.SDK_INT >= 26 && b.getConfig() == Bitmap.Config.HARDWARE) b = b.copy(Bitmap.Config.ARGB_8888, false);
        float k = 600f / Math.max(b.getWidth(), b.getHeight());
        return k >= 1 ? b : Bitmap.createScaledBitmap(b, Math.round(b.getWidth() * k), Math.round(b.getHeight() * k), true);
    }

    /** Aleatorio o repetir: no todos los reproductores lo dejan cambiar desde fuera. */
    static boolean mode(Context c, boolean shuffle, boolean on) {
        MediaController player = player(c);
        if (player == null) return false;
        PlaybackState state = player.getPlaybackState();
        String word = shuffle ? "shuffle" : "repeat";
        if (state != null) for (PlaybackState.CustomAction a : state.getCustomActions())
            if ((a.getAction() + " " + a.getName()).toLowerCase().contains(word)) {
                player.getTransportControls().sendCustomAction(a, a.getExtras());
                return true;
            }
        // la orden que entienden los reproductores hechos con las librerias de Google
        String base = "android.support.v4.media.session.action.";
        android.os.Bundle extra = new android.os.Bundle();
        extra.putInt(base + (shuffle ? "ARGUMENT_SHUFFLE_MODE" : "ARGUMENT_REPEAT_MODE"), on ? (shuffle ? 1 : 2) : 0);
        player.getTransportControls().sendCustomAction(base + (shuffle ? "SET_SHUFFLE_MODE" : "SET_REPEAT_MODE"), extra);
        return true;
    }

    /** Play, pausa, anterior o siguiente; sin permiso se manda como boton de auriculares. */
    static void press(Context c, int key) {
        MediaController player = player(c);
        if (player != null) {
            MediaController.TransportControls t = player.getTransportControls();
            PlaybackState state = player.getPlaybackState();
            if (key == KeyEvent.KEYCODE_MEDIA_NEXT) t.skipToNext();
            else if (key == KeyEvent.KEYCODE_MEDIA_PREVIOUS) t.skipToPrevious();
            else if (state != null && state.getState() == PlaybackState.STATE_PLAYING) t.pause();
            else t.play();
            return;
        }
        AudioManager audio = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, key));
        audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, key));
    }
}

package com.blackbearblan.widgets.w.musica;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.view.KeyEvent;

/** Lo que suena y sus botones, venga de otra aplicacion o de la musica del movil. */
final class Mando {
    private Mando() {}

    static Now read(Context c) {
        Now now = Now.read(c);
        Coleccion.Item mine = Local.current();
        // si otra aplicacion se ha puesto a sonar, manda ella
        if (mine != null && (!now.playing || now.app.equals(c.getPackageName()))) {
            now.title = mine.title;
            now.artist = mine.artist;
            now.album = mine.album;
            now.app = c.getPackageName();
            now.playing = Local.playing();
            now.position = Local.position();
            now.duration = Local.duration();
            now.art = mine.song(c).art;
            now.real = true;
        } else if (mine != null) Local.stop();
        return now;
    }

    static void press(Context c, int key) {
        if (Local.current() != null) Local.press(key);
        else Now.press(c, key);
    }

    static void seek(Context c, long ms) {
        MediaController player = Now.player(c);
        if (Local.current() != null) Local.seek(ms);
        else if (player != null) player.getTransportControls().seekTo(ms);
    }

    static void pause(Context c) {
        if (read(c).playing) press(c, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
    }

    static float volume(Context c) {
        AudioManager a = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        return a.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) Math.max(1, a.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
    }

    static void volume(Context c, float level) {
        AudioManager a = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        try {
            a.setStreamVolume(AudioManager.STREAM_MUSIC,
                Math.round(Math.max(0, Math.min(1, level)) * a.getStreamMaxVolume(AudioManager.STREAM_MUSIC)), 0);
        } catch (SecurityException ignored) {}
    }

    /** Elegir por donde suena: altavoz, auriculares o Bluetooth. */
    static Intent output(Context c, String app) {
        Intent panel = new Intent("com.android.settings.panel.action.MEDIA_OUTPUT")
            .putExtra("com.android.settings.panel.extra.PACKAGE_NAME", app);
        if (panel.resolveActivity(c.getPackageManager()) == null)
            panel = new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
        return panel.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    static String player(Context c, String app) {
        try {
            android.content.pm.PackageManager p = c.getPackageManager();
            return p.getApplicationLabel(p.getApplicationInfo(app, 0)).toString();
        } catch (Exception e) {
            return "Newidget";
        }
    }
}

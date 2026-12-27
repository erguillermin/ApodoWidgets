package com.blackbearblan.widgets.w.musica;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.media.session.MediaController;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.blackbearblan.widgets.Hoja;
import com.blackbearblan.widgets.Perms;
import com.blackbearblan.widgets.R;

import java.util.ArrayList;
import java.util.List;

/** Pantalla completa: el disco que gira, las caratulas por artista y los botones. */
public class VinilActivity extends Activity {
    private static final float TURN = 6750;         // una vuelta
    private android.graphics.Bitmap shown, previous;
    private long changedAt;
    private String showing = "";
    private boolean allowed, follow;
    private float arm;

    private final VinilArt.Screen state = new VinilArt.Screen();
    private List<List<Coleccion.Item>> artists = new ArrayList<List<Coleccion.Item>>();
    private int artist, album;
    private String heard = "", missed = "";
    private float angle, down;
    private long last, read, spinUntil, slidAt;
    private int way;
    private Disc view;
    private boolean fromMenu;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(0);
        getWindow().setNavigationBarColor(0);
        view = new Disc(this);
        FrameLayout root = new FrameLayout(this);
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        state.alpha = getSharedPreferences("vinil", 0).getInt("fondo", 255);
        state.hint = "Pon m\u00fasica y las car\u00e1tulas ir\u00e1n apareciendo";
        // la primera vez se pide ver la musica del movil
        if (checkSelfPermission(music()) != PackageManager.PERMISSION_GRANTED
                && !getSharedPreferences("vinil", 0).getBoolean("asked", false)) {
            getSharedPreferences("vinil", 0).edit().putBoolean("asked", true).apply();
            requestPermissions(new String[] {music()}, 1);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        spinUntil = SystemClock.uptimeMillis() + (long) TURN;
        heard = "";
        follow = true;
        allowed = Now.sessions(this) != null;
        state.notice = allowed ? "" : "Toca aqu\u00ed para ver lo que suena en Spotify";
        if (allowed) Watch.start(this);
        load();
    }

    private static String music() {
        return Build.VERSION.SDK_INT >= 33 ? "android.permission.READ_MEDIA_AUDIO"
            : Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    @Override public void onRequestPermissionsResult(int code, String[] what, int[] result) {
        // si el movil ya no vuelve a preguntar, se abren los ajustes de la aplicacion
        if (fromMenu && result.length > 0 && result[0] != PackageManager.PERMISSION_GRANTED
                && !shouldShowRequestPermissionRationale(music()))
            startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:" + getPackageName())));
        fromMenu = false;
        load();
    }

    private final Runnable reload = new Runnable() {
        public void run() {
            if (!isFinishing()) load();
        }
    };

    private void load() {
        final Context c = getApplicationContext();
        new Thread() {
            @Override public void run() {
                final List<List<Coleccion.Item>> all = Coleccion.artists(c);
                runOnUiThread(new Runnable() {
                    public void run() {
                        Coleccion.Item before = item();
                        artists = all;
                        artist = Math.min(artist, Math.max(0, all.size() - 1));
                        album = 0;
                        if (before != null) for (int a = 0; a < all.size(); a++) {
                            if (!all.get(a).get(0).artist.equalsIgnoreCase(before.artist)) continue;
                            artist = a;
                            for (int i = 0; i < all.get(a).size(); i++)
                                if (all.get(a).get(i).album.equalsIgnoreCase(before.album)) album = i;
                        }
                        if (follow) heard = "";
                        follow = false;
                        read = 0;
                        choose();
                        view.invalidate();
                    }
                });
            }
        }.start();
    }

    private Coleccion.Item item() {
        if (artists.isEmpty()) return null;
        List<Coleccion.Item> list = artists.get(artist);
        album = Math.max(0, Math.min(album, list.size() - 1));
        return list.get(album);
    }

    /** Pone en pantalla la elegida y sus dos vecinas. */
    private void choose() {
        Coleccion.Item it = item();
        state.song = it == null ? null : it.song(this);
        state.around = null;
        if (it == null) return;
        List<Coleccion.Item> list = artists.get(artist);
        state.around = new VinilArt.Song[] {list.size() > 1 ? list.get((album + list.size() - 1) % list.size()).song(this) : null,
            list.size() > 2 ? list.get((album + 1) % list.size()).song(this) : null};
        state.liked = liked(state.song.artist, state.song.title);
        search(it.artist);
    }

    /** Los demas discos del artista, de internet; al llegar uno se vuelve a leer la coleccion. */
    private void search(String who) {
        // los discos bajados se piden despues al ultimo reproductor usado, sea el que sea
        String player = Now.prefs(this).getString("app", "");
        if (player.equals(getPackageName())) player = "";
        Online.fetch(this, who, player, new Runnable() {
            public void run() { runOnUiThread(reload); }
        });
    }

    private boolean liked(String who, String what) {
        return getSharedPreferences("vinil", 0).getStringSet("gustan", java.util.Collections.<String>emptySet())
            .contains(who + "|" + what);
    }

    /** Lo que suena ahora; si cambia, se muestra su artista. */
    private void listen() {
        Now now = Now.read(this);
        Coleccion.Item mine = Local.current();
        // si otra aplicacion se ha puesto a sonar, manda ella
        if (mine != null && (!now.playing || now.app.equals(getPackageName()))) {
            now.title = mine.title;
            now.artist = mine.artist;
            now.album = mine.album;
            now.playing = Local.playing();
            now.position = Local.position();
            now.duration = Local.duration();
        } else if (mine != null) Local.stop();
        state.playing = now.playing;
        state.position = now.position;
        state.duration = now.duration;
        String key = now.artist + "|" + now.title;
        if (now.title.isEmpty() || key.equals(heard)) return;
        heard = key;
        search(now.artist);
        for (int a = 0; a < artists.size(); a++) {
            List<Coleccion.Item> list = artists.get(a);
            if (!list.get(0).artist.equalsIgnoreCase(now.artist)) continue;
            artist = a;
            album = 0;
            for (int i = 0; i < list.size(); i++)
                if (list.get(i).title.equalsIgnoreCase(now.title) || !now.album.isEmpty()
                        && list.get(i).album.equalsIgnoreCase(now.album)) album = i;
            choose();
            // en el disco se ve la cancion que suena, con su caratula
            state.song.title = now.title;
            if (!now.app.equals(getPackageName()) && now.real) state.song.art = now.art;
            state.liked = liked(now.artist, now.title);
            spin(0);
            return;
        }
        // todavia no estaba en la coleccion
        if (now.playing && !key.equals(missed)) {
            missed = key;
            follow = true;
            load();
        }
    }

    private void spin(int direction) {
        way = direction;
        slidAt = SystemClock.uptimeMillis();
        spinUntil = slidAt + (long) TURN;
        view.invalidate();
    }

    private void move(int artistStep, int albumStep) {
        if (artists.isEmpty()) return;
        if (artistStep != 0) {
            artist = (artist + artistStep + artists.size()) % artists.size();
            album = 0;
        } else {
            int n = artists.get(artist).size();
            album = (album + albumStep + n) % n;
        }
        choose();
        spin(artistStep + albumStep);
    }

    /** Manda sonar la elegida: aqui si es del movil, o en su aplicacion. */
    private void start() {
        Coleccion.Item it = item();
        if (it == null) return;
        if (it.uri != null) {
            MediaController other = Now.player(this);
            if (other != null && !other.getPackageName().equals(getPackageName())) other.getTransportControls().pause();
            Local.play(this, artists.get(artist), album);
        } else {
            Local.stop();
            MediaController player = Now.player(this);
            if (player != null && player.getPackageName().equals(getPackageName())) player = null;
            String search = it.artist + " " + it.title;
            Bundle extra = new Bundle();
            extra.putString(MediaStore.EXTRA_MEDIA_ARTIST, it.artist);
            extra.putString(MediaStore.EXTRA_MEDIA_ALBUM, it.album);
            if (player != null) player.getTransportControls().playFromSearch(search, extra);
            else {
                Intent play = new Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH)
                    .putExtra(android.app.SearchManager.QUERY, search).putExtras(extra);
                if (!it.app.isEmpty()) play.setPackage(it.app);
                try {
                    startActivity(play);
                } catch (RuntimeException e) {
                    Toast.makeText(this, "Abre tu reproductor y vuelve a tocar la car\u00e1tula", Toast.LENGTH_LONG).show();
                }
            }
        }
        heard = "";
    }

    private void press(int key) {
        if (Local.current() != null) Local.press(key);
        else Now.press(this, key);
        read = 0;
        spinUntil = SystemClock.uptimeMillis() + (long) TURN;
    }

    private void options() {
        final int[] levels = {255, 180, 100, 0};
        Hoja.show(this, "Opciones", new String[] {"Fondo opaco", "Fondo semitransparente", "Fondo muy transparente",
            "Fondo totalmente transparente", "Ver la m\u00fasica del m\u00f3vil", "Permitir leer lo que suena",
            Online.enabled(this) ? "No buscar car\u00e1tulas en internet" : "Buscar car\u00e1tulas en internet"},
            new int[] {R.drawable.es_image, R.drawable.es_image, R.drawable.es_image, R.drawable.es_image,
                R.drawable.es_music, R.drawable.es_key, R.drawable.es_image},
            new Hoja.Pick() {
                public void on(int i) {
                    if (i < levels.length) {
                        state.alpha = levels[i];
                        getSharedPreferences("vinil", 0).edit().putInt("fondo", levels[i]).apply();
                        view.invalidate();
                    } else if (i == 4) {
                        if (checkSelfPermission(music()) == PackageManager.PERMISSION_GRANTED) load();
                        else {
                            fromMenu = true;
                            requestPermissions(new String[] {music()}, 1);
                        }
                    } else if (i == 5) allow();
                    else {
                        getSharedPreferences("vinil", 0).edit().putBoolean("internet", !Online.enabled(VinilActivity.this)).apply();
                        heard = "";
                        choose();
                    }
                }
            });
    }

    private void mode(boolean shuffle) {
        boolean on = shuffle ? !state.shuffle : !state.repeat;
        if (Local.current() != null) {
            if (shuffle) Local.shuffle = on;
            else Local.repeat = on;
        } else if (!Now.mode(this, shuffle, on)) {
            Toast.makeText(this, "Pon algo a sonar primero", Toast.LENGTH_SHORT).show();
            return;
        }
        if (shuffle) state.shuffle = on;
        else state.repeat = on;
        view.invalidate();
    }

    private void allow() {
        Toast.makeText(this, "Activa \"Newidget: m\u00fasica y Gmail\"", Toast.LENGTH_LONG).show();
        startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
    }

    private void tap(float x, float y) {
        // las mismas medidas con las que se dibuja: sin las barras del sistema
        VinilArt.Zones z = VinilArt.zones(view.getWidth() - view.getPaddingLeft() - view.getPaddingRight(),
            view.getHeight() - view.getPaddingTop() - view.getPaddingBottom(), getResources().getDisplayMetrics().density);
        if (!allowed && z.notice.contains(x, y)) allow();
        else if (z.menu.contains(x, y)) options();
        else if (z.heart.contains(x, y)) like();
        else if (z.left.contains(x, y)) move(-1, 0);
        else if (z.right.contains(x, y)) move(1, 0);
        else if (z.centre.contains(x, y)) start();
        else if (inside(z.before, x, y)) move(0, -1);
        else if (inside(z.after, x, y)) move(0, 1);
        else if (z.back.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        else if (z.next.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_NEXT);
        else if (z.shuffle.contains(x, y)) mode(true);
        else if (z.repeat.contains(x, y)) mode(false);
        else if (z.play.contains(x, y) || z.disc.contains(x, y)) {
            // para o sigue lo que este sonando; si no hay nada, pone la elegida
            if (Local.current() != null || Now.player(this) != null) press(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            else if (item() != null) start();
            else press(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
        } else if (z.bar.contains(x, y) && state.duration > 0) {
            long to = (long) (state.duration * Math.max(0, Math.min(1, (x - z.bar.left) / z.bar.width())));
            MediaController player = Now.player(this);
            if (Local.current() != null) Local.seek(to);
            else if (player != null) player.getTransportControls().seekTo(to);
            read = 0;
        }
    }

    private static boolean inside(RectF box, float x, float y) { return box.contains(x, y); }

    private void like() {
        if (state.song == null) return;
        String key = state.song.artist + "|" + state.song.title;
        java.util.Set<String> all = new java.util.HashSet<String>(getSharedPreferences("vinil", 0)
            .getStringSet("gustan", java.util.Collections.<String>emptySet()));
        if (!all.remove(key)) all.add(key);
        getSharedPreferences("vinil", 0).edit().putStringSet("gustan", all).apply();
        state.liked = all.contains(key);
        VinilWidget.draw(this);
        view.invalidate();
    }

    private final class Disc extends View {
        Disc(Context c) {
            super(c);
            setFitsSystemWindows(true);
        }

        @Override protected void onDraw(Canvas canvas) {
            long time = SystemClock.uptimeMillis();
            if (time - read > 500) {
                read = time;
                listen();
            }
            boolean spinning = state.playing || time < spinUntil;
            if (spinning && last > 0) angle = (angle + Math.min(100, time - last) * 360 / TURN) % 360;
            last = time;
            state.angle = angle;
            float slid = Math.min(1, (time - slidAt) / 350f);
            state.slide = way == 0 ? 0 : Math.signum(way) * (1 - slid) * (1 - slid);
            // al cambiar de cancion o de disco: fondo fundido y el nombre cruzando el vinilo
            String key = state.song == null ? "" : state.song.artist + "|" + state.song.title;
            if (!key.equals(showing)) {
                showing = key;
                changedAt = time;
                previous = shown;
                shown = state.song == null ? null : state.song.art;
            } else if (state.song != null) shown = state.song.art;
            state.change = Math.min(1, (time - changedAt) / 1600f);
            arm += ((state.playing ? 1 : 0) - arm) * .12f;
            state.arm = arm;
            state.time = time / 1000f;
            state.status = Online.status;
            float u = getResources().getDisplayMetrics().density;
            // el fondo llega hasta los bordes; lo demas respeta las barras del sistema
            VinilArt.backdrop(canvas, getWidth(), getHeight(), shown, previous, state.change * 1.6f, state.alpha);
            canvas.save();
            canvas.translate(getPaddingLeft(), getPaddingTop());
            VinilArt.screen(canvas, getWidth() - getPaddingLeft() - getPaddingRight(),
                getHeight() - getPaddingTop() - getPaddingBottom(), u, state);
            canvas.restore();
            if (spinning || slid < 1 || state.change < 1 || Math.abs((state.playing ? 1 : 0) - arm) > .01f) postInvalidateOnAnimation();
            else postInvalidateDelayed(700);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX() - getPaddingLeft(), y = e.getY() - getPaddingTop();
            if (e.getAction() == MotionEvent.ACTION_DOWN) down = x;
            else if (e.getAction() == MotionEvent.ACTION_UP) {
                // deslizar sobre las caratulas pasa de disco
                if (Math.abs(x - down) > 60 * getResources().getDisplayMetrics().density) move(0, x < down ? 1 : -1);
                else tap(x, y);
            }
            return true;
        }
    }
}

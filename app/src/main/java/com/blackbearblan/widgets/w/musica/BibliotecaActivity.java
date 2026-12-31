package com.blackbearblan.widgets.w.musica;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.SearchManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.media.session.MediaController;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.blackbearblan.widgets.Hoja;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

import java.util.List;

/** La biblioteca a pantalla completa; el mini reproductor sube y se hace grande. */
public class BibliotecaActivity extends Activity {
    private final BiblioArt.State state = new BiblioArt.State();
    private Biblio data = new Biblio();
    private Now now = new Now();
    private Page view;
    private FrameLayout root;
    private LetraVista words;
    private String find = "", heard = "", listed = "";
    private long read, started;
    private float from, to;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(BiblioArt.PAPER);
        getWindow().setNavigationBarColor(0xFFFFFFFF);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            | (Build.VERSION.SDK_INT >= 26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0));
        view = new Page(this);
        root = new FrameLayout(this);
        root.setBackgroundColor(BiblioArt.PAPER);
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        // desde el mini reproductor del widget sube solo
        if (saved == null && "player".equals(getIntent().getAction())) view.postDelayed(new Runnable() {
            public void run() { slide(1); }
        }, 250);
        else if (saved != null) state.open = to = saved.getFloat("open");
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putFloat("open", to);
    }

    @Override protected void onPause() {
        super.onPause();
        Portadas.arrived = null;
    }

    @Override protected void onResume() {
        super.onResume();
        Portadas.arrived = reload;
        state.allowed = Now.sessions(this) != null;
        if (state.allowed) Watch.start(this);
        read = 0;
        load();
        // la primera vez se pide ver la musica del movil
        if (checkSelfPermission(music()) != PackageManager.PERMISSION_GRANTED
                && !getSharedPreferences("vinil", 0).getBoolean("asked", false)) {
            getSharedPreferences("vinil", 0).edit().putBoolean("asked", true).apply();
            requestPermissions(new String[] {music()}, 1);
        }
    }

    private static String music() {
        return Build.VERSION.SDK_INT >= 33 ? "android.permission.READ_MEDIA_AUDIO" : Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    @Override public void onRequestPermissionsResult(int code, String[] what, int[] result) { load(); }

    private void load() {
        final Context c = getApplicationContext();
        final int tab = state.tab;
        final String word = find;
        new Thread() {
            @Override public void run() {
                final Biblio found = Biblio.load(c, tab, word);
                final BiblioArt.State filled = new BiblioArt.State();
                found.fill(c, filled);
                runOnUiThread(new Runnable() {
                    public void run() {
                        data = found;
                        state.recent = filled.recent;
                        state.artists = filled.artists;
                        state.listName = filled.listName;
                        state.scroll1 = Math.min(state.scroll1, BiblioArt.limit(state.recent.size()));
                        state.scroll2 = Math.min(state.scroll2, BiblioArt.limit(state.artists.size()));
                        view.invalidate();
                    }
                });
            }
        }.start();
    }

    private final Runnable reload = new Runnable() {
        public void run() { if (!isFinishing()) load(); }
    };

    private void listen() {
        now = Mando.read(this);
        state.song.title = now.title.isEmpty() ? T.t("Tu m\u00fasica") : now.title;
        state.song.artist = now.title.isEmpty() ? T.t("Toca para empezar") : now.artist;
        state.song.art = now.art;
        state.playing = now.playing;
        state.duration = now.duration;
        state.speed = Local.current() != null ? Local.speed : state.speed;
        state.sleep = getSharedPreferences("vinil", 0).getInt("sleep", 0);
        String key = now.artist + "|" + now.title;
        state.liked = liked().contains(key);
        String list = Lista.mark(this);
        if (!list.equals(listed)) {
            listed = list;
            load();
        }
        if (now.title.isEmpty() || key.equals(heard)) return;
        heard = key;
        // portadas que falten y la coleccion al dia
        String player = now.app.equals(getPackageName()) ? "" : now.app;
        Online.fetch(this, now.artist, player, new Runnable() {
            public void run() { runOnUiThread(reload); }
        });
        load();
    }

    private java.util.Set<String> liked() {
        return getSharedPreferences("vinil", 0).getStringSet("gustan", java.util.Collections.<String>emptySet());
    }

    /** El corazon del reproductor: guarda o quita la que suena. */
    private void like() {
        if (now.title.isEmpty()) return;
        String key = now.artist + "|" + now.title;
        java.util.Set<String> all = new java.util.HashSet<String>(liked());
        boolean on = !all.remove(key);
        if (on) all.add(key);
        android.content.SharedPreferences.Editor edit = getSharedPreferences("vinil", 0).edit().putStringSet("gustan", all);
        if (!on) {
            java.util.Set<String> old = new java.util.HashSet<String>(getSharedPreferences("vinil", 0)
                .getStringSet("favoritas", java.util.Collections.<String>emptySet()));
            old.remove(key);
            edit.putStringSet("favoritas", old);
        }
        edit.apply();
        state.liked = on;
        toast(on ? (T.en() ? "Saved to Favourites" : "Guardada en Favoritas") : (T.en() ? "Removed from Favourites" : "Quitada de Favoritas"));
        load();
    }

    /** Elegir reproductor: se recuerda, se abre y su lista sale en la biblioteca. */
    private void players() {
        final List<String> apps = Lista.players(this);
        if (apps.isEmpty()) {
            openPlayer();
            return;
        }
        String[] names = new String[apps.size()];
        int[] icons = new int[apps.size()];
        android.graphics.drawable.Drawable[] pictures = new android.graphics.drawable.Drawable[apps.size()];
        for (int i = 0; i < apps.size(); i++) {
            names[i] = Lista.label(getPackageManager(), apps.get(i)) + (apps.get(i).equals(Lista.chosen(this)) ? "  \u2713" : "");
            icons[i] = R.drawable.es_music;
            try {
                pictures[i] = getPackageManager().getApplicationIcon(apps.get(i));
            } catch (PackageManager.NameNotFoundException ignored) {}
        }
        Hoja.show(this, T.en() ? "Choose your player" : "Elige tu reproductor", names, icons, pictures, new Hoja.Pick() {
            public void on(int i) {
                Lista.choose(BibliotecaActivity.this, apps.get(i));
                Intent open = getPackageManager().getLaunchIntentForPackage(apps.get(i));
                if (open == null) return;
                toast(T.en() ? "Play a playlist there and come back" : "Pon all\u00ed una lista y vuelve aqu\u00ed");
                startActivity(open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
        });
    }

    private void slide(float target) {
        from = state.open;
        to = target;
        started = SystemClock.uptimeMillis();
        view.invalidate();
    }

    /** Manda sonar la elegida: aqui si es del movil, o en su aplicacion. */
    private void start(List<Coleccion.Item> list, int at) {
        Coleccion.Item it = list.get(at);
        MediaController other = Now.player(this);
        if (other != null && other.getPackageName().equals(getPackageName())) other = null;
        MediaController listed = it.queue >= 0 ? Lista.controller(this) : null;
        if (listed != null) {
            Local.stop();
            listed.getTransportControls().skipToQueueItem(it.queue);
        } else if (it.uri != null) {
            if (other != null) other.getTransportControls().pause();
            Local.play(this, list, at);
        } else {
            Local.stop();
            String search = it.artist + " " + it.title;
            Bundle extra = new Bundle();
            extra.putString(MediaStore.EXTRA_MEDIA_ARTIST, it.artist);
            extra.putString(MediaStore.EXTRA_MEDIA_ALBUM, it.album);
            if (other != null) other.getTransportControls().playFromSearch(search, extra);
            else {
                Intent play = new Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH)
                    .putExtra(SearchManager.QUERY, search).putExtras(extra);
                String where = Lista.chosen(this).isEmpty() ? it.app : Lista.chosen(this);
                if (!where.isEmpty()) play.setPackage(where);
                try {
                    startActivity(play);
                } catch (RuntimeException e) {
                    toast(T.en() ? "Open your player and tap the cover again" : "Abre tu reproductor y vuelve a tocar la car\u00e1tula");
                }
            }
        }
        Watch.later();
        read = 0;
        slide(1);
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private void press(int key) {
        Mando.press(this, key);
        Watch.later();
        read = 0;
    }

    private void jump(long by) {
        if (now.duration <= 0) return;
        Mando.seek(this, Math.max(0, Math.min(now.duration, state.position + by)));
        read = 0;
    }

    private void speed() {
        float[] all = {1, 1.25f, 1.5f, 2, .75f};
        float next = 1;
        for (int i = 0; i < all.length; i++) if (all[i] == state.speed) next = all[(i + 1) % all.length];
        if (Local.current() != null) Local.speed(next);
        else {
            MediaController player = Now.player(this);
            if (player == null || Build.VERSION.SDK_INT < 29) {
                toast(T.en() ? "This player does not allow changing speed" : "Este reproductor no deja cambiar la velocidad");
                return;
            }
            player.getTransportControls().setPlaybackSpeed(next);
        }
        state.speed = next;
        view.invalidate();
    }

    /** Temporizador para dormir: apagado, 15, 30 y 60 minutos. */
    private void sleep() {
        int next = state.sleep == 0 ? 15 : state.sleep == 15 ? 30 : state.sleep == 30 ? 60 : 0;
        AlarmManager alarms = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        PendingIntent stop = PendingIntent.getBroadcast(this, 903,
            new Intent(this, BibliotecaWidget.class).setAction(BibliotecaWidget.SLEEP),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarms.cancel(stop);
        if (next > 0) alarms.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + next * 60000L, stop);
        getSharedPreferences("vinil", 0).edit().putInt("sleep", next).apply();
        state.sleep = next;
        toast(next == 0 ? (T.en() ? "Sleep timer off" : "Temporizador apagado")
            : (T.en() ? "Music stops in " + next + " minutes" : "La m\u00fasica se parar\u00e1 en " + next + " minutos"));
        view.invalidate();
    }

    private void lyrics(boolean open) {
        if (open && words == null) {
            Letra.retry(now);
            words = new LetraVista(this, new Runnable() {
                public void run() { lyrics(false); }
            });
            root.addView(words, new FrameLayout.LayoutParams(-1, -1));
            words.setAlpha(0);
            words.animate().alpha(1).setDuration(220);
            words.requestApplyInsets();
        } else if (!open && words != null) {
            final View gone = words;
            words = null;
            gone.animate().alpha(0).setDuration(180).withEndAction(new Runnable() {
                public void run() { root.removeView(gone); }
            });
        }
        view.invalidate();
    }

    private void openPlayer() {
        Intent app = now.app.isEmpty() || now.app.equals(getPackageName()) ? null
            : getPackageManager().getLaunchIntentForPackage(now.app);
        if (app == null) app = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC);
        try {
            startActivity(app.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            toast(T.en() ? "No music app found" : "No encuentro una app de m\u00fasica");
        }
    }

    private void options() {
        boolean en = T.en();
        Hoja.show(this, en ? "Options" : "Opciones", new String[] {
            en ? "Show the music on this phone" : "Ver la m\u00fasica del m\u00f3vil",
            en ? "Allow reading what is playing" : "Permitir leer lo que suena",
            Online.enabled(this) ? (en ? "Turn off internet covers and lyrics" : "No buscar car\u00e1tulas ni letras")
                : (en ? "Search covers and lyrics online" : "Buscar car\u00e1tulas y letras"),
            en ? "Open the music app" : "Abrir la app de m\u00fasica",
            en ? "Exit" : "Salir"},
            new int[] {R.drawable.es_music, R.drawable.es_key, R.drawable.es_image, R.drawable.es_music, R.drawable.es_grid},
            new Hoja.Pick() {
                public void on(int i) {
                    if (i == 0) {
                        if (checkSelfPermission(music()) == PackageManager.PERMISSION_GRANTED) load();
                        else if (shouldShowRequestPermissionRationale(music())
                                || !getSharedPreferences("vinil", 0).getBoolean("asked", false))
                            requestPermissions(new String[] {music()}, 1);
                        else startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            android.net.Uri.parse("package:" + getPackageName())));
                    } else if (i == 1) startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
                    else if (i == 2) {
                        getSharedPreferences("vinil", 0).edit().putBoolean("internet", !Online.enabled(BibliotecaActivity.this)).apply();
                        heard = "";
                    } else if (i == 3) players();
                    else leave();
                }
            });
    }

    private void tab(int which) {
        state.tab = which;
        state.scroll1 = state.scroll2 = 0;
        load();
    }

    private void search() {
        final EditText box = new EditText(this);
        box.setText(find);
        box.setSingleLine();
        new AlertDialog.Builder(this).setTitle(T.en() ? "Search" : "Buscar").setView(box)
            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) {
                    find = box.getText().toString().trim();
                    tab(find.isEmpty() ? 0 : 1);
                }
            }).show();
    }

    private void leave() {
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override public void onBackPressed() {
        if (words != null) lyrics(false);
        else if (to > 0) slide(0);
        else if (state.tab != 0) tab(0);
        else leave();
    }

    private final class Page extends View {
        private float downX, downY, lastX;
        private int dragging;            // 1 y 2: filas

        Page(Context c) {
            super(c);
            setFitsSystemWindows(true);
        }

        private float unit() { return (getWidth() - getPaddingLeft() - getPaddingRight()) / BiblioArt.WIDE; }

        /** En pantallas muy bajas o apaisadas todo se encoge para que quepa. */
        private float scale() {
            return Math.min(unit(), (getHeight() - getPaddingTop() - getPaddingBottom()) / 640f);
        }

        private float left() { return (getWidth() - BiblioArt.WIDE * scale()) / 2; }

        private float high() { return (getHeight() - getPaddingTop() - getPaddingBottom()) / scale(); }

        @Override protected void onDraw(Canvas c) {
            long time = SystemClock.uptimeMillis();
            if (time - read > 500) {
                read = time;
                listen();
            }
            state.position = now.playing ? Math.min(now.position + time - read, Math.max(now.duration, 0)) : now.position;
            boolean moving = state.open != to;
            if (moving) {
                float t = Math.min(1, (time - started) / (to > from ? 420f : 320f));
                float ease = 1 - (1 - t) * (1 - t) * (1 - t);
                state.open = t >= 1 ? to : from + (to - from) * ease;
            }
            c.save();
            c.translate(left(), getPaddingTop());
            c.scale(scale(), scale());
            BiblioArt.library(c, high(), state);
            BiblioArt.player(c, high(), state);
            c.restore();
            if (words != null) words.show(Letra.of(BibliotecaActivity.this, now, new Runnable() {
                public void run() { view.invalidate(); }
            }), state.position);
            if (moving) postInvalidateOnAnimation();
            else postInvalidateDelayed(state.playing || words != null ? 250 : 700);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float k = scale(), x = (e.getX() - left()) / k, y = (e.getY() - getPaddingTop()) / k;
            float high = high();
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downX = lastX = x;
                downY = y;
                dragging = 0;
            } else if (e.getActionMasked() == MotionEvent.ACTION_MOVE && state.open == 0) {
                if (dragging == 0 && Math.abs(x - downX) > 10) {
                    float two = BiblioArt.second(high);
                    if (downY > 125 && downY < 125 + BiblioArt.COVER + 50) dragging = 1;
                    else if (downY > two && downY < Math.min(two + BiblioArt.COVER + 45, high - 176)) dragging = 2;
                }
                if (dragging == 1) state.scroll1 = Math.max(0, Math.min(BiblioArt.limit(state.recent.size()), state.scroll1 + lastX - x));
                if (dragging == 2) state.scroll2 = Math.max(0, Math.min(BiblioArt.limit(state.artists.size()), state.scroll2 + lastX - x));
                lastX = x;
                invalidate();
            } else if (e.getActionMasked() == MotionEvent.ACTION_UP && dragging == 0) {
                if (state.open > .5f) sheet(x, y, high, y - downY);
                else page(x, y, high, y - downY);
                invalidate();
            }
            return true;
        }

        private void page(float x, float y, float high, float pulled) {
            if (y < 80 && x > 330) leave();
            else if (y < 80 && x > 280) options();
            else if (y > high - 76) {
                int i = (int) (x / (BiblioArt.WIDE / 4));
                if (i == 0) {
                    find = "";
                    tab(0);
                } else if (i == 1) search();
                else if (i == 2) tab(2);
                else slide(1);
            } else if (y > high - 176) {
                if (x > 315) press(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
                else slide(1);
            } else if (pulled < -60 && downY > high - 200) slide(1);
            else {
                float two = BiblioArt.second(high);
                if (y > 130 && y < 130 + BiblioArt.COVER + 45) {
                    int i = index(x + state.scroll1, data.recent.size());
                    if (i >= 0) start(data.recent, i);
                } else if (y > two && y < two + BiblioArt.COVER + 45) {
                    if (!data.queue.isEmpty()) {
                        int i = index(x + state.scroll2, data.queue.size());
                        if (i >= 0) start(data.queue, i);
                    } else {
                        int i = index(x + state.scroll2, data.artists.size());
                        if (i >= 0) start(data.artists.get(i), 0);
                    }
                }
            }
        }

        private int index(float x, int count) {
            int i = (int) Math.floor((x - BiblioArt.EDGE) / (BiblioArt.COVER + BiblioArt.GAP));
            return x >= BiblioArt.EDGE && i < count ? i : -1;
        }

        private void sheet(float x, float y, float high, float pulled) {
            float below = 72 + Math.min(342, high - 440);
            if (pulled > 70 || y < 70 && x < 80) slide(0);
            else if (y < 70 && x > BiblioArt.WIDE - 70) leave();
            else if (y < 70 && Math.abs(x - BiblioArt.WIDE / 2) < 40) like();
            else if (y > high - 80) {
                if (x < 80) speed();
                else if (x < 155) sleep();
                else if (x < 240) lyrics(true);
                else if (x < 312) startActivity(Mando.output(BibliotecaActivity.this, now.app));
                else options();
            } else if (Math.abs(y - (below + 114)) < 22 && now.duration > 0) {
                Mando.seek(BibliotecaActivity.this, (long) (now.duration * Math.max(0, Math.min(1, (x - 28) / (BiblioArt.WIDE - 56)))));
                read = 0;
            } else if (Math.abs(y - (below + 190)) < 42) {
                float at = x - BiblioArt.WIDE / 2;
                if (Math.abs(at) < 45) press(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
                else if (Math.abs(at) < 118) jump(at < 0 ? -15000 : 15000);
                else press(at < 0 ? KeyEvent.KEYCODE_MEDIA_PREVIOUS : KeyEvent.KEYCODE_MEDIA_NEXT);
            }
        }
    }
}

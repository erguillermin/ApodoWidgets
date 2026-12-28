package com.blackbearblan.widgets.w.musica;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.blackbearblan.widgets.Hoja;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

import java.util.HashSet;
import java.util.Set;

/** La pantalla grande: el disco con la foto del artista girando sobre su propio reflejo. */
public class KaraokeActivity extends Activity {
    private final KaraokeArt.Screen state = new KaraokeArt.Screen();
    private Now now = new Now();
    private Stage view;
    private FrameLayout root;
    private LetraVista words;
    private Bitmap used;
    private long read, last;
    private boolean allowed;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(0);
        getWindow().setNavigationBarColor(0);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        view = new Stage(this);
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFF1D1918);
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        root.setAlpha(0);
        root.animate().alpha(1).setDuration(280);
    }

    @Override protected void onResume() {
        super.onResume();
        allowed = Now.sessions(this) != null;
        if (allowed) Watch.start(this);
        read = 0;
        last = 0;
        view.invalidate();
    }

    private final Runnable redraw = new Runnable() {
        public void run() {
            read = 0;
            view.invalidate();
        }
    };

    private void listen() {
        now = Mando.read(this);
        state.playing = now.playing;
        state.duration = now.duration;
        state.liked = liked().contains(now.artist + "|" + now.title);
        Bitmap art = now.title.isEmpty() ? null : Foto.of(this, now.artist, redraw);
        if (art == null) art = now.art;
        // la caratula se decodifica de nuevo en cada lectura: se compara por cancion y tamano
        if (used == null || !now.title.equals(tag) || art.getWidth() != used.getWidth() || art.getHeight() != used.getHeight()) {
            tag = now.title;
            used = art;
            state.art = art;
            Bitmap small = KaraokeArt.blurred(art);
            state.small = small.getWidth();
            state.behind = new BitmapShader(small, Shader.TileMode.MIRROR, Shader.TileMode.MIRROR);
        }
    }

    private String tag = "";

    private Set<String> liked() {
        return getSharedPreferences("vinil", 0).getStringSet("gustan", java.util.Collections.<String>emptySet());
    }

    private void keep() {
        if (now.title.isEmpty()) return;
        String key = now.artist + "|" + now.title;
        Set<String> all = new HashSet<String>(liked());
        boolean on = !all.remove(key);
        if (on) all.add(key);
        getSharedPreferences("vinil", 0).edit().putStringSet("gustan", all).apply();
        Toast.makeText(this, on ? (T.en() ? "Saved to your favourites" : "Guardada en tus favoritas")
            : (T.en() ? "Removed from your favourites" : "Quitada de tus favoritas"), Toast.LENGTH_SHORT).show();
    }

    private void share() {
        if (now.title.isEmpty()) return;
        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, now.title + " \u00b7 " + now.artist), T.en() ? "Share song" : "Compartir canci\u00f3n"));
    }

    private void more() {
        boolean en = T.en();
        Hoja.show(this, en ? "Options" : "Opciones", new String[] {
            en ? "Lyrics" : "Letra", en ? "Audio output" : "Salida de audio", en ? "Open the player" : "Abrir el reproductor"},
            new int[] {R.drawable.es_music, R.drawable.es_music, R.drawable.es_grid}, new Hoja.Pick() {
                public void on(int index) {
                    if (index == 0) lyrics(true);
                    else if (index == 1) startActivity(Mando.output(KaraokeActivity.this, now.app));
                    else {
                        Intent open = now.app.isEmpty() ? null : getPackageManager().getLaunchIntentForPackage(now.app);
                        if (open == null) open = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC);
                        try {
                            startActivity(open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                        } catch (RuntimeException ignored) {}
                    }
                }
            });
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

    private void leave() {
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override public void onBackPressed() {
        if (words != null) lyrics(false);
        else leave();
    }

    private void press(int key) {
        Mando.press(this, key);
        Watch.later();
        read = 0;
    }

    private final class Stage extends View {
        private int top, bottom;

        Stage(Context c) { super(c); }

        @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
            top = insets.getSystemWindowInsetTop();
            bottom = insets.getSystemWindowInsetBottom();
            invalidate();
            return insets;
        }

        @Override protected void onDraw(Canvas c) {
            long time = SystemClock.uptimeMillis();
            if (time - read > 500) {
                read = time;
                listen();
            }
            // disco, fondo y barritas solo se mueven si suena
            if (state.playing && last > 0) {
                long step = Math.min(100, time - last);
                state.turn = (state.turn + step * .023f) % 360;
                state.drift = (state.drift + step * .013f) % 360;
                state.wave += step;
            }
            last = time;
            state.position = now.playing ? Math.min(now.position + time - read, Math.max(now.duration, 0)) : now.position;
            if (words != null) words.show(Letra.of(KaraokeActivity.this, now, redraw), state.position);
            KaraokeArt.screen(c, getWidth(), getHeight(), KaraokeArt.zones(getWidth(), getHeight(), top, bottom), state);
            if (state.playing) postInvalidateOnAnimation();
            else postInvalidateDelayed(600);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() != MotionEvent.ACTION_UP) return true;
            float x = e.getX(), y = e.getY();
            KaraokeArt.Zones z = KaraokeArt.zones(getWidth(), getHeight(), top, bottom);
            if (z.close.contains(x, y)) leave();
            else if (z.share.contains(x, y)) share();
            else if (z.save.contains(x, y)) keep();
            else if (z.more.contains(x, y)) more();
            else if (z.back.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
            else if (z.play.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            else if (z.next.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_NEXT);
            else if (z.bar.contains(x, y) && now.duration > 0) {
                float from = z.ox + 83 * z.s, length = 553 * z.s;
                Mando.seek(KaraokeActivity.this, (long) (now.duration * Math.max(0, Math.min(1, (x - from) / length))));
                read = 0;
            } else if (!allowed) {
                Toast.makeText(KaraokeActivity.this, T.en() ? "Turn on \"Newidget: music and Gmail\""
                    : "Activa \"Newidget: m\u00fasica y Gmail\"", Toast.LENGTH_LONG).show();
                startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            }
            read = 0;
            invalidate();
            return true;
        }
    }
}

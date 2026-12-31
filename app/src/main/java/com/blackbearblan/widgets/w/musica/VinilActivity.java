package com.blackbearblan.widgets.w.musica;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.blackbearblan.widgets.T;

import java.util.HashSet;
import java.util.Set;

/** La pantalla grande: entra el disco saliendo de su funda y se queda la noche con la luna. */
public class VinilActivity extends Activity {
    private final VinilArt.Screen state = new VinilArt.Screen();
    private final VinilArt.Song song = new VinilArt.Song();
    private Now now = new Now();
    private Stage view;
    private FrameLayout root;
    private LetraVista words;
    private long opened, read, changed;
    private boolean allowed;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(0xFF08080A);
        getWindow().setNavigationBarColor(0xFF060607);
        opened = SystemClock.uptimeMillis();
        // al girar el telefono no se repite la entrada
        if (saved != null) opened -= (long) VinilArt.INTRO;
        view = new Stage(this);
        root = new FrameLayout(this);
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
    }

    @Override protected void onResume() {
        super.onResume();
        allowed = Now.sessions(this) != null;
        if (allowed) Watch.start(this);
        read = 0;
        view.invalidate();
    }

    private void listen() {
        now = Mando.read(this);
        String title = now.title.isEmpty() ? T.t("Tu m\u00fasica") : now.title;
        song.title = state.title = title;
        song.artist = state.artist = now.title.isEmpty() ? "" : now.artist;
        song.art = now.art;
        state.playing = now.playing;
        state.duration = now.duration;
        state.liked = marked("gustan");
        state.starred = marked("favoritas");
        if (!allowed) state.artist = T.en() ? "Tap here to allow reading what is playing" : "Toca aqu\u00ed para permitir ver lo que suena";
    }

    private boolean marked(String set) {
        return getSharedPreferences("vinil", 0).getStringSet(set, java.util.Collections.<String>emptySet())
            .contains(now.artist + "|" + now.title);
    }

    private void mark(String set) {
        if (now.title.isEmpty()) return;
        String key = now.artist + "|" + now.title;
        Set<String> all = new HashSet<String>(getSharedPreferences("vinil", 0)
            .getStringSet(set, java.util.Collections.<String>emptySet()));
        boolean on = !all.remove(key);
        if (on) all.add(key);
        getSharedPreferences("vinil", 0).edit().putStringSet(set, all).apply();
        if (set.equals("favoritas")) Toast.makeText(this, on ? (T.en() ? "Added to favourites" : "A\u00f1adida a favoritas")
            : (T.en() ? "Removed from favourites" : "Quitada de favoritas"), Toast.LENGTH_SHORT).show();
        read = 0;
    }

    private final Runnable redraw = new Runnable() {
        public void run() { view.invalidate(); }
    };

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
        private RectF bar = new RectF();
        private boolean ready;

        Stage(Context c) {
            super(c);
            setFitsSystemWindows(true);
        }

        @Override protected void onDraw(Canvas c) {
            // la noche se pinta antes de empezar, para que la entrada no de un tiron
            if (!ready) {
                ready = true;
                long before = SystemClock.uptimeMillis();
                VinilArt.night(getWidth(), getHeight());
                opened += SystemClock.uptimeMillis() - before;
            }
            long time = SystemClock.uptimeMillis();
            float since = time - opened;
            if (time - read > 500) {
                read = time;
                listen();
            }
            state.time = time / 1000f;
            // la posicion avanza entre lectura y lectura
            state.position = now.playing ? Math.min(now.position + time - read, Math.max(now.duration, 0)) : now.position;
            Letra letra = Letra.of(VinilActivity.this, now, redraw);
            int at = letra.at(state.position);
            String line = at >= 0 ? letra.lines.get(at) : letra.lines.isEmpty() ? letra.status : "";
            if (!line.equals(state.line)) {
                state.line = line;
                changed = time;
            }
            state.lineFade = (time - changed) / 450f;
            if (words != null) words.show(letra, state.position);

            int w = getWidth(), h = getHeight();
            int wide = w - getPaddingLeft() - getPaddingRight(), high = h - getPaddingTop() - getPaddingBottom();
            if (since > VinilArt.INTRO - 500) {
                Rect all = new Rect(0, 0, w, h);
                c.drawBitmap(VinilArt.night(w, h), null, all, null);
                c.save();
                c.translate(getPaddingLeft(), getPaddingTop());
                VinilArt.screen(c, wide, high, state);
                c.restore();
            }
            if (since < VinilArt.INTRO) {
                int alpha = Math.round(255 * Math.max(0, Math.min(1, (VinilArt.INTRO - since) / 500)));
                c.saveLayerAlpha(0, 0, w, h, alpha, Canvas.ALL_SAVE_FLAG);
                VinilArt.intro(c, w, h, song, since);
                c.restore();
            }
            if (since < VinilArt.INTRO || state.playing || state.lineFade < 1 || words != null) postInvalidateOnAnimation();
            else postInvalidateDelayed(600);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() != MotionEvent.ACTION_UP) return true;
            float x = e.getX() - getPaddingLeft(), y = e.getY() - getPaddingTop();
            float w = getWidth() - getPaddingLeft() - getPaddingRight(), h = getHeight() - getPaddingTop() - getPaddingBottom();
            // un toque durante la entrada la salta
            if (SystemClock.uptimeMillis() - opened < VinilArt.INTRO) {
                opened = SystemClock.uptimeMillis() - (long) VinilArt.INTRO;
                invalidate();
                return true;
            }
            VinilArt.Zones z = VinilArt.zones(w, h);
            bar = z.bar;
            if (z.close.contains(x, y)) leave();
            else if (z.lyrics.contains(x, y)) lyrics(true);
            else if (z.heart.contains(x, y)) mark("gustan");
            else if (z.star.contains(x, y)) mark("favoritas");
            else if (z.back.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
            else if (z.play.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            else if (z.next.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_NEXT);
            else if (bar.contains(x, y) && now.duration > 0) {
                float left = w / 2 - 240 * Math.min(w / 540f, h / 800f);
                Mando.seek(VinilActivity.this, (long) (now.duration * Math.max(0, Math.min(1, (x - left) / (w - 2 * left)))));
                read = 0;
            } else if (!allowed && y < h * .25f) {
                Toast.makeText(VinilActivity.this, T.en() ? "Turn on \"Newidget: music and Gmail\"" : "Activa \"Newidget: m\u00fasica y Gmail\"", Toast.LENGTH_LONG).show();
                startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            }
            invalidate();
            return true;
        }
    }
}

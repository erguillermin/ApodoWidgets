package com.blackbearblan.widgets.w.musica;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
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

/** La pantalla grande: el disco sale de su funda y gira mientras suena. */
public class VinilActivity extends Activity {
    private final VinilArt.Screen state = new VinilArt.Screen();
    private final VinilArt.Song song = new VinilArt.Song();
    private Now now = new Now();
    private Stage view;
    private FrameLayout root;
    private LetraVista words;
    private long opened, read, last;
    private boolean allowed;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setBackgroundDrawable(new ColorDrawable(0xFFCBD0CB));
        getWindow().setStatusBarColor(0xFFCBD0CB);
        getWindow().setNavigationBarColor(0xFFCBD0CB);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            | (Build.VERSION.SDK_INT >= 26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0));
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
        song.title = title;
        song.artist = now.title.isEmpty() ? "" : now.artist;
        song.art = now.art;
        state.playing = now.playing;
        state.duration = now.duration;
        state.liked = marked("gustan");
        if (!allowed) song.artist = T.en() ? "Tap here to allow reading what is playing" : "Toca aqu\u00ed para permitir ver lo que suena";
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
        Stage(Context c) {
            super(c);
            setFitsSystemWindows(true);
        }

        @Override protected void onDraw(Canvas c) {
            long time = SystemClock.uptimeMillis();
            if (time - read > 500) {
                read = time;
                listen();
            }
            state.ms = time - opened;
            boolean entering = state.ms < VinilArt.INTRO;
            // el disco y la onda avanzan solo si suena (y durante la entrada)
            if ((state.playing || entering) && last > 0) {
                long step = Math.min(100, time - last);
                state.turn = (state.turn + step * .11f) % 360;
                state.wave += step;
            }
            last = time;
            // la posicion avanza entre lectura y lectura
            state.position = now.playing ? Math.min(now.position + time - read, Math.max(now.duration, 0)) : now.position;
            if (words != null) words.show(Letra.of(VinilActivity.this, now, redraw), state.position);
            VinilArt.screen(c, getWidth(), getHeight(), getPaddingTop(), song, state);
            if (entering || state.playing) postInvalidateOnAnimation();
            else postInvalidateDelayed(words != null ? 250 : 600);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() != MotionEvent.ACTION_UP) return true;
            float x = e.getX(), y = e.getY();
            VinilArt.Zones z = VinilArt.zones(getWidth(), getHeight(), getPaddingTop());
            if (z.close.contains(x, y)) leave();
            else if (z.list.contains(x, y)) lyrics(true);
            else if (z.heart.contains(x, y)) mark("gustan");
            else if (z.back.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
            else if (z.play.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            else if (z.next.contains(x, y)) press(KeyEvent.KEYCODE_MEDIA_NEXT);
            else if (z.bar.contains(x, y) && now.duration > 0) {
                float from = getWidth() * .12f, length = getWidth() * .76f;
                Mando.seek(VinilActivity.this, (long) (now.duration * Math.max(0, Math.min(1, (x - from) / length))));
                read = 0;
            } else if (!allowed && y > z.line) {
                Toast.makeText(VinilActivity.this, T.en() ? "Turn on \"Newidget: music and Gmail\"" : "Activa \"Newidget: m\u00fasica y Gmail\"", Toast.LENGTH_LONG).show();
                startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            }
            invalidate();
            return true;
        }
    }
}

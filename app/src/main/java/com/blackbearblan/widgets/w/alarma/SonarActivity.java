package com.blackbearblan.widgets.w.alarma;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import com.blackbearblan.widgets.T;

import java.text.SimpleDateFormat;
import java.util.Date;

/** La pantalla que sale cuando suena: hora grande, posponer y el aro de descartar. */
public class SonarActivity extends Activity {
    private final BroadcastReceiver quiet = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { finish(); }
    };

    private final class Face extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF less = new RectF(), more = new RectF(), snooze = new RectF();
        private float ringX, ringY, ringR;

        Face(Context c) { super(c); }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), u = Math.min(w / 390f, h / 780f);
            boolean en = T.en();
            int minutes = Alarmas.prefs(SonarActivity.this).getInt("posponer", 5);
            Fondo.paint(c, w, h, 255);
            text(c, "\u25f7  " + (en ? "Clock" : "Reloj"), 42 * u, h * .065f, 15 * u, 0xFFB9B2D6, Paint.Align.LEFT, false);
            text(c, en ? "Alarm" : "Alarma", w / 2, h * .24f, 27 * u, Color.WHITE, Paint.Align.CENTER, false);
            Date now = new Date();
            text(c, new SimpleDateFormat("HH:mm", T.locale()).format(now), w / 2, h * .335f, 76 * u, Color.WHITE, Paint.Align.CENTER, true);
            text(c, new SimpleDateFormat("EEE, d MMM", T.locale()).format(now), w / 2, h * .385f, 20 * u, 0xFF9A92B8, Paint.Align.CENTER, false);

            float y = h * .55f;
            less.set(w / 2 - 142 * u, y - 21 * u, w / 2 - 100 * u, y + 21 * u);
            snooze.set(w / 2 - 85 * u, y - 26 * u, w / 2 + 85 * u, y + 26 * u);
            more.set(w / 2 + 100 * u, y - 21 * u, w / 2 + 142 * u, y + 21 * u);
            p.setColor(0x38786CC8);
            c.drawOval(less, p);
            c.drawRoundRect(snooze, 26 * u, 26 * u, p);
            c.drawOval(more, p);
            text(c, "\u2212", less.centerX(), y + 8 * u, 24 * u, minutes > 5 ? Color.WHITE : 0xFF6D6790, Paint.Align.CENTER, false);
            text(c, "+", more.centerX(), y + 8 * u, 24 * u, minutes < 30 ? Color.WHITE : 0xFF6D6790, Paint.Align.CENTER, false);
            text(c, en ? "Snooze " + minutes + " mins" : "Posponer " + minutes + " min", w / 2, y + 6 * u, 17 * u, Color.WHITE, Paint.Align.CENTER, false);

            ringX = w / 2;
            ringY = h * .8f;
            ringR = 78 * u;
            // el aro respira mientras suena
            float beat = (float) Math.sin(SystemClock.uptimeMillis() / 380.0) * 3 * u;
            p.setColor(0xFF191A45);
            c.drawCircle(ringX, ringY, ringR + beat, p);
            p.setColor(0xFF000000);
            c.drawCircle(ringX, ringY, 56 * u, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.2f * u);
            p.setColor(0xFF7C74C9);
            c.drawCircle(ringX, ringY, 56 * u, p);
            p.setStyle(Paint.Style.FILL);
            text(c, en ? "Dismiss" : "Descartar", ringX, ringY + 6 * u, 17 * u, Color.WHITE, Paint.Align.CENTER, false);
            postInvalidateDelayed(40);
        }

        private void text(Canvas c, String s, float x, float y, float size, int color, Paint.Align align, boolean thin) {
            p.setColor(color);
            p.setTextSize(size);
            p.setTextAlign(align);
            p.setTypeface(Typeface.create(thin ? "sans-serif-light" : "sans-serif", Typeface.NORMAL));
            c.drawText(s, x, y, p);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() != MotionEvent.ACTION_UP) return true;
            float x = e.getX(), y = e.getY();
            int minutes = Alarmas.prefs(SonarActivity.this).getInt("posponer", 5);
            if (less.contains(x, y)) minutes = Math.max(5, minutes - 5);
            else if (more.contains(x, y)) minutes = Math.min(30, minutes + 5);
            else if (snooze.contains(x, y)) send(Timbre.SNOOZE);
            else if (Math.hypot(x - ringX, y - ringY) < ringR) send(Timbre.STOP);
            Alarmas.prefs(SonarActivity.this).edit().putInt("posponer", minutes).commit();
            invalidate();
            return true;
        }
    }

    private void send(String action) {
        startService(new Intent(this, Timbre.class).setAction(action));
        finish();
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        Face face = new Face(this);
        face.setContentDescription(T.en() ? "Alarm ringing" : "Alarma sonando");
        setContentView(face);
        IntentFilter f = new IntentFilter(Timbre.DONE);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(quiet, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(quiet, f);
    }

    @Override protected void onResume() {
        super.onResume();
        if (!Timbre.ringing) finish();
    }

    @Override protected void onDestroy() {
        unregisterReceiver(quiet);
        super.onDestroy();
    }
}

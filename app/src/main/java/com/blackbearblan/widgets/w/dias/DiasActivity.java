package com.blackbearblan.widgets.w.dias;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

/** Ventana transparente justo encima del widget, donde los dias siguen al dedo. */
public class DiasActivity extends Activity {
    private Dial dial;
    private Slider slider;
    private Rect bounds;
    private int id;

    private final class Slider extends View {
        final Dial.State s = DiasWidget.saved(DiasActivity.this);
        private float knobGoal = s.knob, firstGoal = s.first, lastY, downX, downY, finger;
        private long changed, frame;
        private boolean dragging, onDial, moved;

        Slider(Context c) { super(c); }

        private float high() { return getHeight() * Dial.WIDE / getWidth(); }

        @Override protected void onDraw(Canvas c) {
            long now = SystemClock.uptimeMillis();
            float dt = frame == 0 ? .016f : Math.min(.05f, (now - frame) / 1000f);
            frame = now;
            int rows = Dial.rows(high());
            if (dragging && onDial) {
                // cerca de los bordes la lista avanza sola
                float over = finger < Dial.TOP + 14 ? finger - (Dial.TOP + 14)
                    : finger > high() - 50 ? finger - (high() - 50) : 0;
                firstGoal += Math.max(-1, Math.min(1, over / 40)) * 11 * dt;
                knobGoal = firstGoal + Math.max(0, Math.min(rows - 1, (finger - Dial.TOP) / Dial.STEP));
            }
            float follow = 1 - (float) Math.exp(-dt * 16);
            s.knob += (knobGoal - s.knob) * follow;
            s.first += (firstGoal - s.first) * follow;
            int day = Math.round(s.knob);
            if (day != s.day) {
                s.before = s.day;
                s.day = day;
                changed = now;
            }
            s.change = changed == 0 ? 1 : (now - changed) / 240f;
            s.pressed = dragging;
            float k = getWidth() / Dial.WIDE;
            c.scale(k, k);
            dial.draw(c, high(), s);
            if (dragging || s.change < 1 || Math.abs(knobGoal - s.knob) > .002f || Math.abs(firstGoal - s.first) > .002f)
                postInvalidateOnAnimation();
            else frame = 0;
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float k = getWidth() / Dial.WIDE, x = e.getX() / k, y = e.getY() / k;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragging = true;
                    moved = false;
                    downX = x;
                    downY = lastY = y;
                    finger = y;
                    // la franja izquierda mueve el boton; la derecha arrastra la lista
                    onDial = x < Dial.LINE + 34;
                    break;
                case MotionEvent.ACTION_MOVE:
                    finger = y;
                    if (Math.abs(y - downY) > 8 || Math.abs(x - downX) > 8) moved = true;
                    if (!onDial && moved) {
                        float by = (lastY - y) / Dial.STEP;
                        firstGoal += by;
                        knobGoal += by;
                    }
                    lastY = y;
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    if (!moved && x > 290 && y < 50) {
                        startActivity(new Intent(DiasActivity.this, DiasAjustes.class));
                        finish();
                    }
                    knobGoal = Math.round(knobGoal);
                    firstGoal = Math.round(firstGoal);
                    break;
            }
            invalidate();
            return true;
        }
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        final float d = getResources().getDisplayMetrics().density;
        id = getIntent().getIntExtra("id", 0);
        bounds = getIntent().getSourceBounds();
        dial = new Dial(this);
        slider = new Slider(this);
        final FrameLayout screen = new FrameLayout(this) {
            @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
                int width, height, left, top;
                if (bounds != null && bounds.width() > 150 * d && bounds.height() > 180 * d) {
                    int[] at = new int[2];
                    getLocationOnScreen(at);
                    width = bounds.width();
                    height = bounds.height();
                    left = bounds.left - at[0];
                    top = bounds.top - at[1];
                } else {
                    // si el widget es muy pequeno, se abre mas grande en el centro
                    width = Math.min(r - l - (int) (32 * d), (int) (360 * d));
                    height = Math.min(b - t - (int) (64 * d), width * 7 / 6);
                    left = (r - l - width) / 2;
                    top = (b - t - height) / 2;
                }
                slider.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
                slider.layout(left, top, left + width, top + height);
            }
        };
        screen.addView(slider);
        screen.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        setContentView(screen);
        if (!Dial.allowed(this)) requestPermissions(new String[] {Manifest.permission.READ_CALENDAR}, 1);
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        dial.load(this);
        slider.invalidate();
    }

    @Override protected void onResume() {
        super.onResume();
        if (id != 0) slider.postDelayed(new Runnable() {
            public void run() { if (!isFinishing()) DiasWidget.hide(DiasActivity.this, id); }
        }, 120);
    }

    @Override protected void onPause() {
        super.onPause();
        slider.s.knob = slider.knobGoal;
        slider.s.first = slider.firstGoal;
        DiasWidget.save(this, slider.s);
        DiasWidget.draw(this);
    }

    @Override protected void onStop() {
        super.onStop();
        DiasWidget.draw(this);
        finish();
    }
}

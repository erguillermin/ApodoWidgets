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
import android.view.VelocityTracker;
import android.view.View;
import android.widget.FrameLayout;

/** Ventana transparente justo encima del widget, donde los dias siguen al dedo. */
public class DiasActivity extends Activity {
    private Dial dial;
    private Slider slider;
    private Rect bounds;
    private int id;
    private boolean shown, closing;

    private final class Slider extends View {
        final Dial.State s = DiasWidget.saved(DiasActivity.this);
        private float knobGoal = s.knob, firstGoal = s.first, lastY, downX, downY, finger, speed;
        private long changed, frame;
        private long gliding, length;
        private float knobFrom, firstFrom;
        private boolean dragging, onDial, moved, fitted;
        private VelocityTracker tracker;

        Slider(Context c) { super(c); }

        private float high() { return getHeight() * Dial.WIDE / getWidth(); }

        @Override protected void onDraw(Canvas c) {
            long now = SystemClock.uptimeMillis();
            float dt = frame == 0 ? .016f : Math.min(.05f, (now - frame) / 1000f);
            frame = now;
            int rows = Dial.rows(high());
            if (!fitted) {
                // las mismas filas que ensena el widget, para que no salte al activarse
                fitted = true;
                s.first = firstGoal = Math.min(s.knob, Math.max(s.first, s.knob - rows + 1));
            }
            if (dragging && onDial && moved) {
                // cerca de los bordes la lista avanza sola
                float over = finger < Dial.TOP + 30 ? finger - (Dial.TOP + 30)
                    : finger > high() - 66 ? finger - (high() - 66) : 0;
                firstGoal += Math.max(-1, Math.min(1, over / 40)) * 18 * dt;
                knobGoal = firstGoal + Math.max(0, Math.min(rows - 1, (finger - Dial.TOP) / Dial.STEP));
            } else if (!dragging && speed != 0) {
                // al soltar con impulso, la lista sigue y se va frenando
                firstGoal += speed * dt;
                knobGoal += speed * dt;
                speed *= (float) Math.exp(-dt * 3.5f);
                if (Math.abs(speed) < 1.5f) {
                    speed = 0;
                    knobGoal = Math.round(knobGoal);
                    firstGoal = Math.round(firstGoal);
                }
            }
            if (gliding != 0) {
                // vuelta a hoy, con la misma suavidad que al arrastrar
                float t = Math.min(1, (now - gliding) / (float) length);
                float ease = t * t * (3 - 2 * t);
                knobGoal = knobFrom * (1 - ease);
                firstGoal = firstFrom + (Dial.HOME - firstFrom) * ease;
                if (t >= 1) gliding = 0;
            }
            float follow = 1 - (float) Math.exp(-dt * 30);
            s.knob += (knobGoal - s.knob) * follow;
            s.first += (firstGoal - s.first) * follow;
            int day = Math.round(s.knob);
            if (day != s.day) {
                s.before = s.day;
                s.day = day;
                changed = now;
            }
            s.change = changed == 0 ? 1 : (now - changed) / 180f;
            s.pressed = dragging;
            float k = getWidth() / Dial.WIDE;
            c.scale(k, k);
            dial.draw(c, high(), s);
            if (gliding != 0 || dragging || speed != 0 || s.change < 1 || Math.abs(knobGoal - s.knob) > .002f || Math.abs(firstGoal - s.first) > .002f)
                postInvalidateOnAnimation();
            else frame = 0;
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float k = getWidth() / Dial.WIDE, x = e.getX() / k, y = e.getY() / k;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    reveal();
                    dragging = true;
                    moved = false;
                    speed = 0;
                    gliding = 0;
                    downX = x;
                    downY = lastY = y;
                    finger = y;
                    // la franja izquierda mueve el boton; la derecha arrastra la lista
                    onDial = x < Dial.LINE + (Dial.style(DiasActivity.this) ? 34 : 62);
                    tracker = VelocityTracker.obtain();
                    tracker.addMovement(e);
                    break;
                case MotionEvent.ACTION_MOVE:
                    finger = y;
                    if (tracker != null) tracker.addMovement(e);
                    if (Math.abs(y - downY) > 3 || Math.abs(x - downX) > 3) moved = true;
                    if (!onDial && moved) {
                        float by = (lastY - y) * 1.6f / Dial.STEP;
                        firstGoal += by;
                        knobGoal += by;
                    }
                    lastY = y;
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    if (tracker != null) {
                        tracker.computeCurrentVelocity(1000);
                        float days = -tracker.getYVelocity() / k / Dial.STEP;
                        if (!onDial && moved && Math.abs(days) > 4) speed = Math.max(-45, Math.min(45, days * 1.3f));
                        tracker.recycle();
                        tracker = null;
                    }
                    if (!moved && x > 290 && y < 50) {
                        startActivity(new Intent(DiasActivity.this, DiasAjustes.class));
                        finish();
                    } else if (!moved && s.day != 0 && x > Dial.backLeft() - 10 && x < Dial.backRight() + 8
                            && y > Dial.backTop(high()) - 8 && y < Dial.backBottom(high()) + 10) {
                        knobFrom = knobGoal;
                        firstFrom = firstGoal;
                        length = Math.min(1500, 450 + Math.round(Math.abs(knobFrom) * 40));
                        gliding = SystemClock.uptimeMillis();
                        break;
                    } else if (!moved && onDial) {
                        // un toque sobre un dia lleva el boton hasta el
                        knobGoal = firstGoal + Math.max(0, Math.min(Dial.rows(high()) - 1, (y - Dial.TOP) / Dial.STEP));
                    }
                    if (speed == 0) {
                        knobGoal = Math.round(knobGoal);
                        firstGoal = Math.round(firstGoal);
                    }
                    break;
            }
            invalidate();
            return true;
        }
    }

    /**
     * La capa empieza invisible: el lanzador anima la ventana al abrirla y, si ya estuviera
     * dibujada, se veria doble. Cuando termina (o al primer toque) aparece y se oculta el widget.
     */
    private void reveal() {
        if (shown || closing) return;
        shown = true;
        slider.setAlpha(1);
        slider.invalidate();
        if (id != 0) slider.postDelayed(new Runnable() {
            public void run() { if (!closing && !isFinishing()) DiasWidget.hide(DiasActivity.this, id); }
        }, 50);
    }

    /** Primero vuelve el widget y despues se retira la capa, sin animacion. */
    private void close() {
        if (closing) return;
        closing = true;
        keep();
        slider.postDelayed(new Runnable() {
            public void run() {
                slider.setAlpha(0);
                finish();
                overridePendingTransition(0, 0);
            }
        }, 90);
    }

    private void keep() {
        slider.s.knob = slider.knobGoal;
        slider.s.first = slider.firstGoal;
        DiasWidget.save(this, slider.s);
        DiasWidget.draw(this);
    }

    @Override public void onBackPressed() { close(); }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        overridePendingTransition(0, 0);
        final float d = getResources().getDisplayMetrics().density;
        id = getIntent().getIntExtra("id", 0);
        bounds = getIntent().getSourceBounds();
        dial = new Dial(this);
        slider = new Slider(this);
        final int[] size = id != 0 ? DiasWidget.size(this, id) : new int[] {320, 380};
        final FrameLayout screen = new FrameLayout(this) {
            @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
                // la misma forma que el dibujo del widget, centrada en su hueco
                float shape = DiasWidget.high(size[0], size[1]) / Dial.WIDE;
                int width, height, left, top;
                if (bounds != null && bounds.width() > 150 * d && bounds.height() > 180 * d) {
                    int[] at = new int[2];
                    getLocationOnScreen(at);
                    width = Math.min(bounds.width(), Math.round(bounds.height() / shape));
                    height = Math.round(width * shape);
                    left = bounds.left - at[0] + (bounds.width() - width) / 2;
                    top = bounds.top - at[1] + (bounds.height() - height) / 2;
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

            @Override public boolean onTouchEvent(MotionEvent e) {
                // cualquier toque fuera lo cierra al momento
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) close();
                return true;
            }
        };
        slider.setAlpha(0);
        screen.addView(slider);
        setContentView(screen);
        slider.postDelayed(new Runnable() { public void run() { reveal(); } }, 320);
        if (!Dial.allowed(this)) requestPermissions(new String[] {Manifest.permission.READ_CALENDAR}, 1);
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        dial.load(this);
        slider.invalidate();
    }

    @Override protected void onStop() {
        super.onStop();
        if (!closing) {
            closing = true;
            keep();
        }
        finish();
    }
}

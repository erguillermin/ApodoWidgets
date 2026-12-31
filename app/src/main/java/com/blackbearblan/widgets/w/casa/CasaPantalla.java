package com.blackbearblan.widgets.w.casa;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

/** La pantalla grande: foto, brillo, ambientes y aparatos. Deslizando la foto se cambia de habitacion. */
public class CasaPantalla extends Activity {
    private Room view;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(0xFF050C0C);
        getWindow().setNavigationBarColor(0xFF050C0C);
        view = new Room(this);
        view.setFitsSystemWindows(true);
        setContentView(view);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Salas.forget();
        view.load();
    }

    @Override
    protected void onPause() {
        super.onPause();
        CasaWidget.refresh(this);
    }

    /** Se dibuja en 720 x 1180 y se ajusta a la pantalla. */
    private class Room extends View {
        private float shown, slide, scale = 1, left, top, downX, downY, drag = -1;

        Room(Context c) { super(c); }

        void load() {
            shown = Salas.level(getContext(), Salas.room(getContext()));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            Context x = getContext();
            int room = Salas.room(x);
            float target = drag >= 0 ? drag : Salas.level(x, room);
            shown += (target - shown) * .18f;
            if (Math.abs(target - shown) < .5f) shown = target;
            slide *= .78f;
            if (Math.abs(slide) < 1) slide = 0;
            background(c);
            int h = getHeight() - getPaddingTop() - getPaddingBottom();
            scale = Math.min(getWidth() / 720f, h / 1180f);
            left = (getWidth() - 720 * scale) / 2;
            top = getPaddingTop();
            c.save();
            c.translate(left + slide * scale, top);
            c.scale(scale, scale);
            page(c, x, room);
            c.restore();
            if (shown != target || slide != 0) postInvalidateOnAnimation();
        }

        private void background(Canvas c) {
            float w = getWidth(), h = getHeight();
            c.drawColor(0xFF050C0C);
            float[][] blobs = {{0, .2f, .8f}, {.75f, .28f, .6f}, {.25f, .55f, .8f}, {1, .65f, .6f}};
            int[] colors = {0xCC3E524E, 0xAA463E2C, 0xAA303C3A, 0x99243436};
            Paint p = new Paint();
            for (int i = 0; i < blobs.length; i++) {
                p.setShader(new RadialGradient(w * blobs[i][0], h * blobs[i][1], w * blobs[i][2], colors[i], colors[i] & 0x00FFFFFF, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
            }
        }

        private void page(Canvas c, Context x, int room) {
            int level = Salas.level(x, room), scene = Salas.scene(x, room);
            int layer = c.saveLayer(0, 0, 720, 640, null);
            Salas.drawRoom(x, c, room, new RectF(0, 0, 720, 640), shown);
            Paint p = new Paint();
            p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
            p.setShader(new LinearGradient(0, 360, 0, 640, 0xFF000000, 0x00000000, Shader.TileMode.CLAMP));
            c.drawRect(0, 360, 720, 640, p);
            c.restoreToCount(layer);

            Dibujo.circle(c, 64, 72, 32, 0x66000000, Dibujo.white(100));
            Dibujo.text(c, "\u2039", 62, 88, 52, Dibujo.white(255), false, Paint.Align.CENTER);
            Dibujo.circle(c, 656, 72, 32, 0x66000000, Dibujo.white(100));
            for (int i = -1; i <= 1; i++) Dibujo.circle(c, 656 + i * 11, 72, 3.5f, Dibujo.white(255), 0);
            Dibujo.text(c, Salas.name(x, room), 360, 80, 32, Dibujo.white(255), true, Paint.Align.CENTER);
            Dibujo.text(c, Salas.status(x, room, level), 360, 110, 17, Dibujo.white(200), false, Paint.Align.CENTER);
            for (int i = 0; i < Salas.N; i++)
                Dibujo.box(c, 326 + i * 26, 126, 342 + i * 26, 134, 4, Dibujo.white(i == room ? 255 : 90), 0);

            Dibujo.box(c, 30, 520, 690, 600, 30, 0x66000000, Dibujo.white(55));
            Dibujo.text(c, Salas.s("Brillo", "Light"), 56, 567, 18, Dibujo.white(210), false, Paint.Align.LEFT);
            Dibujo.bar(c, 140, 560, 556, 8, shown);
            if (shown > 0) Dibujo.circle(c, 140 + 420 * shown / 100f, 560, 14, Dibujo.white(255), 0);
            Dibujo.text(c, Math.round(shown) + " %", 668, 567, 18, Dibujo.white(255), false, Paint.Align.RIGHT);

            Dibujo.text(c, Salas.s("Ambientes", "Scenes"), 30, 646, 24, Dibujo.white(255), true, Paint.Align.LEFT);
            for (int i = 0; i < Salas.SCENES; i++) {
                float l = 30 + i * 168;
                boolean on = i == scene;
                Dibujo.box(c, l, 668, l + 156, 782, 28, Dibujo.white(on ? 62 : 16), Dibujo.white(on ? 190 : 35));
                Dibujo.icon(c, i, l + 78, 710, 38, Dibujo.white(255));
                Dibujo.text(c, Salas.sceneName(i), l + 78, 762, 17, Dibujo.white(on ? 255 : 190), on, Paint.Align.CENTER);
            }

            Dibujo.text(c, Salas.s("Aparatos", "Devices"), 30, 830, 24, Dibujo.white(255), true, Paint.Align.LEFT);
            for (int i = 0; i < Salas.DEVICES; i++) {
                float l = 30 + (i % 2) * 336, t = 852 + (i / 2) * 150;
                boolean on = Salas.device(x, room, i);
                Dibujo.box(c, l, t, l + 324, t + 138, 28, Dibujo.white(on ? 30 : 12), Dibujo.white(on ? 70 : 30));
                Dibujo.circle(c, l + 52, t + 48, 30, Dibujo.white(on ? 255 : 18), on ? 0 : Dibujo.white(50));
                Dibujo.icon(c, 4 + i, l + 52, t + 48, 32, on ? 0xFF141C1C : 0xFFD2D7D7);
                Dibujo.toggle(c, l + 236, t + 30, 68, 36, on);
                Dibujo.text(c, Salas.deviceName(x, room, i), l + 22, t + 112, 20, Dibujo.white(255), true, Paint.Align.LEFT);
                Dibujo.text(c, on ? "ON" : "OFF", l + 302, t + 112, 15, Dibujo.white(160), false, Paint.Align.RIGHT);
            }
        }

        private void apply(int scene) {
            int room = Salas.room(getContext());
            Salas.scene(getContext(), room, scene);
            Salas.send(getContext(), Salas.sceneLink(getContext(), room, scene));
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            float x = (e.getX() - left) / scale, y = (e.getY() - top) / scale;
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = x;
                downY = y;
                if (y >= 510 && y <= 610 && x >= 120 && x <= 580) drag = level(x);
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (drag >= 0) drag = level(x);
            } else if (action == MotionEvent.ACTION_CANCEL) {
                drag = -1;
            } else if (action == MotionEvent.ACTION_UP) {
                if (drag >= 0) {
                    // las rutinas son por ambientes: se queda en el mas cercano
                    int scene = Salas.nearest(drag);
                    drag = -1;
                    apply(scene);
                } else if (downY < 500 && Math.abs(x - downX) > 110) {
                    change(x < downX ? 1 : -1);
                } else if (Math.abs(x - downX) < 30 && Math.abs(y - downY) < 30) {
                    tap(x, y);
                }
            }
            invalidate();
            return true;
        }

        private float level(float x) { return Math.max(0, Math.min(100, (x - 140) / 420f * 100)); }

        private void change(int direction) {
            int next = Salas.room(getContext()) + direction;
            if (next < 0 || next >= Salas.N) return;
            Salas.room(getContext(), next);
            shown = Salas.level(getContext(), next);
            slide = 720 * direction;
        }

        private void tap(float x, float y) {
            Context c = getContext();
            int room = Salas.room(c);
            if (y < 130 && x < 120) {
                finish();
            } else if (y < 130 && x > 600) {
                startActivity(new Intent(c, CasaActivity.class));
            } else if (y >= 668 && y <= 782 && x >= 30 && x < 702) {
                apply(Math.min(Salas.SCENES - 1, (int) ((x - 30) / 168)));
            } else if (y >= 852 && y < 1140 && x >= 30 && x <= 690) {
                int i = (x > 360 ? 1 : 0) + (y > 995 ? 2 : 0);
                boolean on = !Salas.device(c, room, i);
                Salas.device(c, room, i, on);
                Salas.send(c, Salas.deviceLink(c, room, i, on));
            }
        }
    }
}

package com.blackbearblan.widgets.w.pagos;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

import com.blackbearblan.widgets.Lang;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

/** La pantalla completa de las tarjetas: se abre desde el widget y se pasa de una a otra deslizando. */
public class PagosPantalla extends Activity {
    private Page page;
    private boolean en, closing;
    private String store;
    private int had;    // cuantas tarjetas habia la ultima vez

    /** Las guardadas, o una de ejemplo para que el panel se vea tambien sin ninguna. */
    private List<Tarjetas.Card> cards() {
        List<Tarjetas.Card> all = Tarjetas.all(this, store);
        if (all.isEmpty()) {
            Tarjetas.Card sample = new Tarjetas.Card();
            sample.type = "Visa";
            all.add(sample);
        }
        return all;
    }

    private final class Page extends View {
        private final Pantalla.Zones zones = new Pantalla.Zones();
        private float downX, downY, slide, angle;
        private final Capsula capsule = new Capsula(this, en);
        private ValueAnimator turning;

        /** Gira la tarjeta hasta ese angulo; de frente es 0 (o 360) y de espaldas 180. */
        private void turn(float to, long time, long wait) {
            if (turning != null) turning.cancel();
            turning = ValueAnimator.ofFloat(angle, to);
            turning.setDuration(Math.round(time * (1.4f - Tarjetas.speed(PagosPantalla.this, store) / 100f)));
            turning.setStartDelay(wait);
            turning.setInterpolator(new AccelerateDecelerateInterpolator());
            turning.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                public void onAnimationUpdate(ValueAnimator v) {
                    angle = (Float) v.getAnimatedValue();
                    invalidate();
                }
            });
            turning.start();
        }

        private boolean back;    // hacia que cara va
        private int dragging;    // 1 tarjeta, 2 fondo, 3 reflejo, 4 velocidad

        Page() { super(PagosPantalla.this); }

        private int at(int count) {    // sin tarjetas guardadas solo esta la de ejemplo
            return count > 0 ? Tarjetas.prefs(PagosPantalla.this, store).getInt("actual", 0) % count : 0;
        }

        private void choose(int which) {
            if (turning != null) turning.cancel();
            angle = 0;
            back = false;
            Tarjetas.prefs(PagosPantalla.this, store).edit().putInt("actual", which).apply();
            PagosWidget.draw(getApplicationContext());
        }

        @Override protected void onDraw(Canvas c) {
            List<Tarjetas.Card> all = cards();
            zones.photo = getIntent().getBooleanExtra("foto", false);
            int opacity = Tarjetas.opacity(PagosPantalla.this, store), backdrop = Tarjetas.backdrop(PagosPantalla.this, store);
            zones.hideHolder = capsule.visible();    // la barra se ha convertido en la capsula
            if (zones.photo)
                Oscura.draw(c, getWidth(), getHeight(), all, at(all.size()), slide, angle, opacity, backdrop,
                    Tarjetas.shine(PagosPantalla.this, store), Tarjetas.speed(PagosPantalla.this, store), en, zones);
            else Pantalla.draw(c, getWidth(), getHeight(), all, at(all.size()), slide, angle, opacity, backdrop, en, zones);
            capsule.draw(c, getWidth(), getHeight(), unit());
        }

        private float unit() { return Math.min(getWidth() / 540f, getHeight() / 1140f); }

        /** Guarda como se ve la barra y la convierte en la capsula. */
        private void openCapsule() {
            Bitmap all = Bitmap.createBitmap(Math.max(1, getWidth()), Math.max(1, getHeight()), Bitmap.Config.ARGB_8888);
            draw(new Canvas(all));
            RectF r = zones.holder;
            int l = Math.max(0, (int) r.left), t = Math.max(0, (int) r.top);
            Bitmap bar = Bitmap.createBitmap(all, l, t, Math.min(all.getWidth() - l, (int) r.width()), Math.min(all.getHeight() - t, (int) r.height()));
            float x, y;
            if (zones.photo) {    // sale de la casilla "Foto"
                x = zones.tiles[3].centerX();
                y = zones.tiles[3].centerY();
            } else {    // sale de "Anadir"
                x = r.left + 184 * unit();
                y = r.top + 50 * unit();
            }
            capsule.open(bar, r, x, y, getHeight(), zones.photo, unit());
        }

        private void set(float x) {
            RectF bar = dragging == 1 ? zones.cardBar : dragging == 2 ? zones.backBar : dragging == 3 ? zones.shineBar : zones.speedBar;
            int value = Math.max(0, Math.min(100, Math.round(100 * (x - bar.left) / bar.width())));
            Tarjetas.prefs(PagosPantalla.this, store).edit().putInt(new String[] {"opacidad", "fondo", "reflejo", "velocidad"}[dragging - 1], value).apply();
        }

        private void manage() {
            startActivity(new Intent(PagosPantalla.this, PagosActivity.class).putExtra("foto", getIntent().getBooleanExtra("foto", false)).putExtra("panel", true));
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX(), y = e.getY(), k = getResources().getDisplayMetrics().density;
            int action = e.getAction();
            if (capsule.visible()) {    // abierta, solo se toca la capsula
                if (action == MotionEvent.ACTION_UP) {
                    int asked = capsule.tap(x, y);
                    if (asked == Capsula.PHOTO) pickFace();
                    else if (asked == Capsula.ADD) manage();
                    performClick();
                }
                return true;
            }
            if (action == MotionEvent.ACTION_DOWN) {
                downX = x;
                downY = y;
                dragging = zones.cardBar.contains(x, y) ? 1 : zones.backBar.contains(x, y) ? 2
                    : zones.shineBar.contains(x, y) ? 3 : zones.speedBar.contains(x, y) ? 4 : 0;
                if (dragging > 0) set(x);
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (dragging > 0) set(x);
                else if (zones.card.contains(downX, downY)) slide = (x - downX) * .5f;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                float moved = x - downX;
                slide = 0;
                int count = Tarjetas.all(PagosPantalla.this, store).size();
                boolean tap = action == MotionEvent.ACTION_UP && Math.abs(moved) < 12 * k && Math.abs(y - downY) < 12 * k;
                if (dragging > 0) PagosWidget.draw(getApplicationContext());
                else if (zones.card.contains(downX, downY) && Math.abs(moved) > 50 * k && count > 1) choose((at(count) + (moved < 0 ? 1 : count - 1)) % count);
                else if (tap && zones.close.contains(x, y)) leave();
                else if (tap && zones.manage.contains(x, y)) manage();
                else if (tap && zones.card.contains(x, y)) face(!back);
                else if (tap && zones.front.contains(x, y)) { if (back) face(false); }
                else if (tap && zones.rear.contains(x, y)) { if (!back) face(true); }
                else if (tap) {
                    for (int i = 0; i < zones.tiles.length; i++) {
                        if (!zones.tiles[i].contains(x, y)) continue;
                        if (zones.tileCard[i] == -1) {
                            if (zones.photo) startActivity(new Intent(PagosPantalla.this, PagosActivity.class).putExtra("foto", true).putExtra("camara", true).putExtra("panel", true));
                            else manage();
                        }
                        else if (zones.tileCard[i] >= 0 && zones.tileCard[i] != at(count)) choose(zones.tileCard[i]);
                        else if (zones.tileCard[i] >= 0) openCapsule();    // la casilla ya elegida abre la capsula
                    }
                }
                dragging = 0;
                performClick();
            }
            invalidate();
            return true;
        }

        private void face(boolean rear) {
            back = rear;
            angle = ((angle % 360) + 360) % 360;
            if (back && angle > 180) angle -= 360;
            turn(back ? 180 : 360, 800, 0);    // siempre en el mismo sentido
        }

        @Override public boolean performClick() { return super.performClick(); }
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        en = Lang.english(this);
        store = Tarjetas.store(getIntent().getBooleanExtra("foto", false));
        boolean dark = getIntent().getBooleanExtra("foto", false);
        getWindow().setStatusBarColor(dark ? 0xFF0B0B0C : 0xFF776658);
        getWindow().setNavigationBarColor(dark ? 0xFF060607 : 0xFF2C3648);
        page = new Page();
        setContentView(page);
        had = Tarjetas.all(this, store).size();
        if (saved != null) return;
        // al abrirse da la vuelta entera y se queda de frente
        page.turn(360, 1500, 450);    // empieza cuando la pantalla ya esta quieta
        // crece desde el sitio del widget
        Rect from = getIntent().getSourceBounds();
        float w = getResources().getDisplayMetrics().widthPixels, h = getResources().getDisplayMetrics().heightPixels;
        page.setPivotX(from != null ? from.exactCenterX() : w / 2);
        page.setPivotY(from != null ? from.exactCenterY() : h / 2);
        page.setScaleX(.4f);
        page.setScaleY(.3f);
        page.setAlpha(0);
        page.animate().scaleX(1).scaleY(1).alpha(1).setDuration(420).setInterpolator(new DecelerateInterpolator(1.8f));
    }

    @Override protected void onResume() {
        super.onResume();
        int now = Tarjetas.all(this, store).size();
        if (now > had && had >= 0) {    // acaba de guardar una: se presenta girando
            page.angle = 0;
            page.back = false;
            page.turn(360, 1500, 250);
        }
        had = now;
        page.invalidate();
    }

    private void leave() {
        if (closing) return;
        closing = true;
        page.animate().scaleX(.4f).scaleY(.3f).alpha(0).setDuration(260).withEndAction(new Runnable() {
            public void run() {
                finish();
                overridePendingTransition(0, 0);
            }
        });
    }

    private void pickFace() {
        try {
            startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 81);
        } catch (Exception e) {
            android.widget.Toast.makeText(this, en ? "No gallery app found" : "No encuentro la galer\u00eda", android.widget.Toast.LENGTH_LONG).show();
        }
    }

    /** La foto de perfil: se recorta en cuadrado y se guarda pequena dentro de la app. */
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 81 || result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(data.getData())) { BitmapFactory.decodeStream(in, null, o); }
            o.inSampleSize = 1;
            while (Math.min(o.outWidth, o.outHeight) / (o.inSampleSize * 2) >= 300) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            Bitmap b;
            try (InputStream in = getContentResolver().openInputStream(data.getData())) { b = BitmapFactory.decodeStream(in, null, o); }
            int side = Math.min(b.getWidth(), b.getHeight());
            b = Bitmap.createScaledBitmap(Bitmap.createBitmap(b, (b.getWidth() - side) / 2, (b.getHeight() - side) / 2, side, side), 300, 300, true);
            try (FileOutputStream out = new FileOutputStream(Capsula.photo(this))) { b.compress(Bitmap.CompressFormat.JPEG, 90, out); }
            page.capsule.refresh();
        } catch (Exception e) {
            android.util.Log.w("Capsula", e);
        }
    }

    @Override public void onBackPressed() {
        if (page.capsule.visible()) page.capsule.close();
        else leave();
    }
}

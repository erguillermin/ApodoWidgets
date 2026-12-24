package com.blackbearblan.widgets.w.med;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

/** Ventana sobre la pantalla de inicio donde se desliza el dedo por las horas. */
public class MedidorActivity extends Activity {
    private ImageView image;
    private float hour;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int d = (int) getResources().getDisplayMetrics().density;
        hour = MedidorWidget.prefs(this).getInt("hour", 0);
        FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(0xB3000000);
        screen.setPadding(14 * d, 14 * d, 14 * d, 14 * d);
        screen.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        image = new ImageView(this);
        image.setAdjustViewBounds(true);
        image.setBackgroundResource(com.blackbearblan.widgets.R.drawable.med_bg);
        image.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                int count = MedidorWidget.count(MedidorActivity.this);
                if (count == 0 || v.getWidth() == 0) return true;
                float at = MedidorWidget.hourAt(e.getX() * 720 / v.getWidth());
                hour = Math.max(0, Math.min(at, count - 1));
                if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                    hour = Math.round(hour);
                    save();
                }
                redraw();
                return true;
            }
        });
        screen.addView(image, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        setContentView(screen);
        redraw();
        new Thread(new Runnable() {
            public void run() {
                if (System.currentTimeMillis() - MedidorWidget.prefs(MedidorActivity.this).getLong("at", 0) > 1800000L
                        && MedidorWidget.fetch(MedidorActivity.this))
                    runOnUiThread(new Runnable() { public void run() { redraw(); } });
            }
        }).start();
    }

    private void redraw() {
        image.setImageBitmap(MedidorWidget.draw(this, hour, true));
    }

    /** Deja el widget en la hora elegida. */
    private void save() {
        MedidorWidget.prefs(this).edit().putInt("hour", Math.round(hour)).apply();
        AppWidgetManager m = AppWidgetManager.getInstance(this);
        MedidorWidget.show(this, m, m.getAppWidgetIds(new ComponentName(this, MedidorWidget.class)), Math.round(hour));
    }
}

package com.blackbearblan.widgets.w.c3;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/** Tres paneles: temperatura, grafica de las horas, minima y presion. */
public class ClimaVerdeWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH = "com.blackbearblan.widgets.w.c3.ACTION_REFRESH_VERDE";

    @Override public void onUpdate(Context context, AppWidgetManager m, int[] ids) { refresh(context.getApplicationContext()); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        MotorClimaPanel.draw(c.getApplicationContext(), false);
    }

    @Override public void onReceive(Context context, Intent i) {
        if (!ACTION_REFRESH.equals(i.getAction())) {
            super.onReceive(context, i);
            return;
        }
        Context c = context.getApplicationContext();
        String what = i.getStringExtra("que");
        int value = i.getIntExtra("valor", 0);
        if ("linea".equals(what) || "sel".equals(what)) {
            MotorClimaPanel.prefs(c).edit().putInt(what, value).apply();
            MotorClimaPanel.draw(c, false);
        } else {
            // tocar el fondo vuelve a la hora actual y pide datos nuevos
            MotorClimaPanel.prefs(c).edit().remove("sel").apply();
            refresh(c);
        }
    }

    private void refresh(final Context c) {
        MotorClimaPanel.draw(c, false);
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    MotorClimaPanel.load(c);
                    MotorClimaPanel.draw(c, true);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }
}

package com.blackbearblan.widgets.w.alarma;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Cuando toca una alarma, y cuando hay que volver a programarlas (reinicio, cambio de hora). */
public class AlarmaReceiver extends BroadcastReceiver {
    static final String FIRE = "alarma.SONAR", AGAIN = "alarma.REPETIR", TOGGLE = "alarma.ACTIVAR", DAY = "alarma.DIA";

    @Override public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        if (FIRE.equals(action) || AGAIN.equals(action)) {
            int id = intent.getIntExtra("id", 0);
            Alarmas.One a = Alarmas.find(c, id);
            if (a == null) return;
            Intent ring = new Intent(c, Timbre.class).putExtra("id", id);
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(ring);
            else c.startService(ring);
            Alarmas.rang(c, id);
        } else if (DAY.equals(action)) {
            Alarmas.One a = Alarmas.find(c, intent.getIntExtra("id", 0));
            if (a != null) Alarmas.toggleDay(c, a, 1 << intent.getIntExtra("dia", 0));
        } else if (TOGGLE.equals(action)) {
            Alarmas.One a = Alarmas.find(c, intent.getIntExtra("id", 0));
            if (a == null) return;
            // si estaba pospuesta, tocar la apaga
            a.on = Alarmas.prefs(c).getLong("repetir" + a.id, 0) <= System.currentTimeMillis() && !a.on;
            Alarmas.save(c, a);
        } else {
            if (Intent.ACTION_TIME_CHANGED.equals(action) || Intent.ACTION_TIMEZONE_CHANGED.equals(action))
                Alarmas.clockChanged(c);
            Alarmas.schedule(c);
        }
    }
}

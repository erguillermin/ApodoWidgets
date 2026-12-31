package com.blackbearblan.widgets.w.casa;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Los toques del widget. No es exportado: solo lo usa la propia app. */
public class CasaAccion extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        final Context c = context.getApplicationContext();
        String what = intent.getStringExtra("que");
        int value = intent.getIntExtra("valor", 0);
        if (what == null) return;
        final int room = Salas.room(c);
        if (what.equals("sala")) {
            if (value >= 0 && value < Salas.N) Salas.room(c, value);
            CasaWidget.refresh(c);
            return;
        }
        final int scene;
        if (what.equals("switch")) scene = Salas.level(c, room) > 0 ? Salas.OFF : Salas.BRIGHT;
        else if (what.equals("paso")) scene = Salas.step(c, room, value);
        else if (value >= 0 && value < Salas.SCENES) scene = value;
        else return;
        final int from = Salas.level(c, room), to = Salas.LEVEL[scene];
        Salas.scene(c, room, scene);
        final PendingResult pending = goAsync();
        new Thread() {
            public void run() {
                try {
                    if (from != to) {
                        for (int i = 1; i <= 8; i++) {
                            float t = i / 8f, ease = t * t * (3 - 2 * t);
                            CasaWidget.frame(c, from + (to - from) * ease);
                            Thread.sleep(40);
                        }
                    }
                    CasaWidget.refresh(c);
                    String link = Salas.sceneLink(c, room, scene);
                    if (link.length() > 0 && !Salas.open(link)) Salas.failed(c);
                } catch (InterruptedException ignored) {
                } finally {
                    pending.finish();
                }
            }
        }.start();
    }
}

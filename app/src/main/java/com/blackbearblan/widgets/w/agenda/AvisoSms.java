package com.blackbearblan.widgets.w.agenda;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Al llegar un SMS actualiza el numero rojo del widget. */
public class AvisoSms extends BroadcastReceiver {
    @Override
    public void onReceive(final Context c, Intent intent) {
        final PendingResult pending = goAsync();
        new Thread() {
            public void run() {
                // se espera a que la app de SMS guarde el mensaje
                try { Thread.sleep(4000); } catch (InterruptedException ignored) {}
                AgendaWidget.refresh(c);
                pending.finish();
            }
        }.start();
    }
}

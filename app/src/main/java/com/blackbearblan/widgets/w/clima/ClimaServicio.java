package com.blackbearblan.widgets.w.clima;

import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.SystemClock;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.R;

/**
 * Mueve los widgets del tiempo mientras la pantalla esta encendida y desbloqueada. Android obliga a
 * avisar de ello con una notificacion fija.
 */
public class ClimaServicio extends Service {
    private static final int NOTICE = 9400;
    private volatile Thread thread;

    /** Si Android no deja arrancar ahora, se arrancara al tocar el dibujo. */
    static void start(Context c) {
        if (!Datos.moving(c) || ClimaWidget.ids(c, AppWidgetManager.getInstance(c)).length == 0) return;
        try {
            Intent i = new Intent(c, ClimaServicio.class);
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
            else c.startService(i);
        } catch (Exception e) {
            android.util.Log.w("Clima", e);
        }
    }

    /** Despues de reiniciar el movil o actualizar la aplicacion. */
    public static class Arranque extends BroadcastReceiver {
        @Override public void onReceive(Context c, Intent i) {
            start(c.getApplicationContext());
        }
    }

    @Override public IBinder onBind(Intent i) { return null; }

    private Notification notice() {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("clima",
                Datos.s("Clima MOV en movimiento", "Clima MOV moving"), NotificationManager.IMPORTANCE_MIN));
            b = new Notification.Builder(this, "clima");
        } else b = new Notification.Builder(this);
        return b.setSmallIcon(android.R.drawable.ic_menu_day)
            .setContentTitle(Datos.s("Clima MOV en movimiento", "Clima MOV moving"))
            .setContentText(Datos.s("Toca para apagarlo o ajustarlo", "Tap to turn off or adjust"))
            .setContentIntent(PendingIntent.getActivity(this, 9401, new Intent(this, ClimaAjustes.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE))
            .setOngoing(true).build();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            // 1 << 30 es FOREGROUND_SERVICE_TYPE_SPECIAL_USE (Android 14)
            if (Build.VERSION.SDK_INT >= 34) startForeground(NOTICE, notice(), 1 << 30);
            else startForeground(NOTICE, notice());
        } catch (Exception e) {
            android.util.Log.w("Clima", e);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!Datos.moving(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (thread == null) {
            thread = new Thread(new Runnable() {
                public void run() { loop(); }
            });
            thread.start();
        }
        return START_STICKY;
    }

    @Override public void onDestroy() {
        thread = null;
        super.onDestroy();
    }

    private void loop() {
        Context c = getApplicationContext();
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        PowerManager power = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        KeyguardManager lock = (KeyguardManager) c.getSystemService(Context.KEYGUARD_SERVICE);
        ClimaArt art = null;
        Bitmap picture = null;
        int drawn = 0;
        Datos now = null;
        long loaded = 0, start = SystemClock.uptimeMillis();
        while (thread == Thread.currentThread()) {
            long frame = SystemClock.uptimeMillis();
            try {
                // apagada o bloqueada no se dibuja nada
                if (!power.isInteractive() || lock.isKeyguardLocked()) {
                    SystemClock.sleep(1000);
                    continue;
                }
                int[] ids = ClimaWidget.ids(c, m);
                if (ids.length == 0) {
                    stopSelf();
                    return;
                }
                if (now == null || frame - loaded > 600000) {
                    now = Datos.load(c, true);
                    loaded = now.known ? frame : frame - 540000; // sin datos, otro intento en un minuto
                    for (int id : ids) ClimaWidget.update(c, m, id, now);
                }
                float t = (frame - start) % 8000L / 1000f;
                for (int id : ids) {
                    int side = ClimaWidget.side(c, ClimaWidget.size(m, id));
                    if (art == null || side != drawn) {
                        art = new ClimaArt(side);
                        picture = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
                        drawn = side;
                    }
                    art.draw(picture, now.icon(), t);
                    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.cm_widget);
                    v.setImageViewBitmap(R.id.cm_icono, picture);
                    m.partiallyUpdateAppWidget(id, v);
                }
            } catch (Exception e) {
                android.util.Log.w("Clima", e);
                SystemClock.sleep(1000);
            }
            SystemClock.sleep(Math.max(8, 60 - (SystemClock.uptimeMillis() - frame)));
        }
    }
}

package com.blackbearblan.widgets.w.mapa;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.location.*;
import android.os.*;
import com.blackbearblan.widgets.R;

/** Sigue la posicion mientras el mapa esta en directo. Se para solo a la hora. */
public class MapaService extends Service implements LocationListener {
    static final String STOP = "com.blackbearblan.widgets.w.mapa.STOP";
    static volatile boolean running;

    private final Handler main = new Handler(Looper.getMainLooper());
    private LocationManager locations;
    private Location last;
    private long drawn;
    private volatile boolean fetching;
    private boolean listening;

    // aunque estes quieto, se vuelve a intentar lo que falte
    private final Runnable retry = new Runnable() {
        public void run() {
            download();
            main.postDelayed(this, 10000);
        }
    };

    private final Runnable timeout = new Runnable() { public void run() { stopSelf(); } };

    // con la pantalla apagada no se gasta bateria
    private final BroadcastReceiver screen = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())) listen(false);
            else listen(true);
        }
    };

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        locations = (LocationManager) getSystemService(LOCATION_SERVICE);
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        registerReceiver(screen, filter);
    }

    @Override public int onStartCommand(Intent intent, int flags, int start) {
        if (intent == null || STOP.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        try {
            if (Build.VERSION.SDK_INT >= 29) startForeground(31, notice(), ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
            else startForeground(31, notice());
        } catch (RuntimeException e) {
            stopSelf();
            return START_NOT_STICKY;
        }
        running = true;
        main.removeCallbacks(timeout);
        main.postDelayed(timeout, 60 * 60000L);
        main.removeCallbacks(retry);
        main.postDelayed(retry, 10000);
        listen(true);
        MapaWidget.draw(this);
        return START_NOT_STICKY;
    }

    private Notification notice() {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(
                new NotificationChannel("mapa", com.blackbearblan.widgets.T.t("Mapa en directo"), NotificationManager.IMPORTANCE_LOW));
            b = new Notification.Builder(this, "mapa");
        } else b = new Notification.Builder(this);
        PendingIntent stop = PendingIntent.getService(this, 504, new Intent(this, MapaService.class).setAction(STOP),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return b.setSmallIcon(R.drawable.mp_ic_arrow).setContentTitle(com.blackbearblan.widgets.T.t("Mapa en directo"))
            .setContentText(com.blackbearblan.widgets.T.t("Toca para parar")).setContentIntent(stop).setOngoing(true).build();
    }

    private void listen(boolean on) {
        if (on == listening) return;
        listening = on;
        if (!on) {
            locations.removeUpdates(this);
            return;
        }
        for (String provider : new String[] {LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
            try {
                locations.requestLocationUpdates(provider, 3000, 0, this, Looper.getMainLooper());
                Location known = locations.getLastKnownLocation(provider);
                if (known != null && last == null) onLocationChanged(known);
            } catch (SecurityException | IllegalArgumentException ignored) {}
        }
    }

    @Override public void onLocationChanged(Location l) {
        // una lectura de antena no pisa una de GPS reciente
        if (last != null && LocationManager.NETWORK_PROVIDER.equals(l.getProvider())
                && LocationManager.GPS_PROVIDER.equals(last.getProvider()) && l.getTime() - last.getTime() < 15000) return;
        float bearing = -1;
        if (l.hasBearing() && l.getSpeed() > 1) bearing = l.getBearing();
        else if (last != null && last.distanceTo(l) > 8) bearing = (last.bearingTo(l) + 360) % 360;
        last = l;
        Store.move(this, l.getLatitude(), l.getLongitude(), bearing, l.hasSpeed() ? l.getSpeed() : 0);
        long now = SystemClock.elapsedRealtime();
        if (now - drawn >= 2500) {
            drawn = now;
            MapaWidget.draw(this);
        }
        download();
    }

    private void download() {
        if (fetching) return;
        fetching = true;
        final Context c = getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                try {
                    Store.fetch(c, new Runnable() {
                        public void run() { MapaWidget.draw(c); }
                    });
                } finally {
                    fetching = false;
                }
            }
        }).start();
    }

    @Override public void onStatusChanged(String p, int s, Bundle e) {}
    @Override public void onProviderEnabled(String p) {}
    @Override public void onProviderDisabled(String p) {}

    @Override public void onDestroy() {
        running = false;
        main.removeCallbacks(timeout);
        main.removeCallbacks(retry);
        listen(false);
        unregisterReceiver(screen);
        MapaWidget.draw(this);
        super.onDestroy();
    }
}

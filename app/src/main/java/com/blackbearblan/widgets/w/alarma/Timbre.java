package com.blackbearblan.widgets.w.alarma;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Vibrator;

import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

/** Hace sonar la alarma hasta que se descarta o se pospone (como mucho 10 minutos). */
public class Timbre extends Service {
    static final String STOP = "alarma.PARAR", SNOOZE = "alarma.POSPONER", DONE = "alarma.CALLADA";
    static boolean ringing;

    private final Handler main = new Handler(Looper.getMainLooper());
    private MediaPlayer player;
    private PowerManager.WakeLock awake;
    private int id;
    private float volume;

    private final Runnable louder = new Runnable() {
        public void run() {
            volume = Math.min(1, volume + .05f);
            if (player != null) player.setVolume(volume, volume);
            if (volume < 1) main.postDelayed(this, 1000);
        }
    };
    private final Runnable giveUp = new Runnable() {
        public void run() { end(); }
    };

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if (STOP.equals(action) || SNOOZE.equals(action)) {
            if (SNOOZE.equals(action) && ringing) Alarmas.snooze(this, id);
            end();
            return START_NOT_STICKY;
        }
        id = intent == null ? id : intent.getIntExtra("id", id);
        show();
        if (!ringing) {
            ringing = true;
            awake = ((PowerManager) getSystemService(POWER_SERVICE))
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "newidget:alarma");
            awake.acquire(11 * 60000L);
            sound();
            Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v != null) v.vibrate(new long[] {0, 700, 900}, 0,
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
        }
        main.removeCallbacks(giveUp);
        main.postDelayed(giveUp, 10 * 60000L);
        return START_REDELIVER_INTENT;
    }

    private void sound() {
        Uri own = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.al_bip);
        Uri system = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM);
        if (system == null || !play(system)) play(own);
        volume = .2f;
        if (player != null) player.setVolume(volume, volume);
        main.postDelayed(louder, 1000);
    }

    private boolean play(Uri what) {
        MediaPlayer p = new MediaPlayer();
        try {
            p.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            p.setDataSource(this, what);
            p.setLooping(true);
            p.prepare();
            p.start();
            player = p;
            return true;
        } catch (Exception e) {
            android.util.Log.w("Timbre", e);
            p.release();
            return false;
        }
    }

    private PendingIntent button(String action, int code) {
        return PendingIntent.getService(this, code, new Intent(this, Timbre.class).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @SuppressWarnings("deprecation")
    private void show() {
        NotificationManager n = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("alarma",
                T.en() ? "Alarms" : "Alarmas", NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(null, null);
            n.createNotificationChannel(channel);
            b = new Notification.Builder(this, "alarma");
        } else b = new Notification.Builder(this).setPriority(Notification.PRIORITY_MAX);
        PendingIntent full = PendingIntent.getActivity(this, 90001,
            new Intent(this, SonarActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("id", id),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Alarmas.One a = Alarmas.find(this, id);
        b.setSmallIcon(R.drawable.es_clock)
            .setContentTitle(T.en() ? "Alarm" : "Alarma")
            .setContentText(a == null ? "" : Alarmas.time(a.hour, a.minute))
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(full)
            .setFullScreenIntent(full, true)
            .addAction(new Notification.Action.Builder(null, T.en() ? "Snooze" : "Posponer", button(SNOOZE, 90002)).build())
            .addAction(new Notification.Action.Builder(null, T.en() ? "Dismiss" : "Descartar", button(STOP, 90003)).build());
        if (Build.VERSION.SDK_INT >= 29) startForeground(9001, b.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(9001, b.build());
    }

    private void end() {
        ringing = false;
        sendBroadcast(new Intent(DONE).setPackage(getPackageName()));
        stopForeground(true);
        stopSelf();
    }

    @Override public void onDestroy() {
        ringing = false;
        main.removeCallbacksAndMessages(null);
        if (player != null) player.release();
        player = null;
        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) v.cancel();
        if (awake != null && awake.isHeld()) awake.release();
        super.onDestroy();
    }
}

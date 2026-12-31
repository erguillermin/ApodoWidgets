package com.blackbearblan.widgets.w.med;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Canvas;
import android.media.AudioManager;
import android.net.Uri;
import android.os.*;
import android.provider.CallLog;
import android.provider.Settings;
import android.view.*;
import android.widget.Toast;
import com.blackbearblan.widgets.*;
import java.util.Calendar;
import java.util.Locale;
import org.json.JSONArray;

/** Ventana de informacion: mosaico animado sobre la pantalla de inicio. */
public class InfoActivity extends Activity {
    private final Bento bento = new Bento();
    private Board board;
    private AudioManager audio;
    private long begun, closing;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        board = new Board(this);
        setContentView(board);
        begun = SystemClock.uptimeMillis();
        new Thread(new Runnable() {
            public void run() {
                if (System.currentTimeMillis() - MedidorWidget.prefs(InfoActivity.this).getLong("at", 0) > 1800000L
                        && MedidorWidget.fetch(InfoActivity.this))
                    runOnUiThread(new Runnable() { public void run() { load(); } });
            }
        }).start();
    }

    @Override protected void onResume() {
        super.onResume();
        load();
    }

    @Override public void onBackPressed() { leave(); }

    /** La misma transicion al reves y despues se cierra. */
    private void leave() {
        if (closing != 0) return;
        closing = SystemClock.uptimeMillis();
        board.invalidate();
    }

    private class Board extends View {
        private float scale, left, top;
        private boolean sliding;

        Board(Context c) { super(c); }

        @Override protected void onDraw(Canvas c) {
            long now = SystemClock.uptimeMillis();
            long t = Math.min(now - begun, Bento.END);
            float alpha = 1;
            if (closing != 0) {
                float gone = (now - closing) / 500f;
                if (gone >= 1) {
                    finish();
                    overridePendingTransition(0, 0);
                    return;
                }
                t = (long) (Math.min(t, 3900) - gone * 1700);
                alpha = 1 - gone * gone;
            }
            c.drawColor(((int) (242 * alpha * Math.min(1, (now - begun) / 250f)) << 24) | 0x0F0F0F);
            scale = Math.min(getWidth() / (Bento.W + 40), getHeight() / (Bento.H + 80));
            left = (getWidth() - Bento.W * scale) / 2;
            top = (getHeight() - Bento.H * scale) / 2;
            c.save();
            c.translate(left, top);
            c.scale(scale, scale);
            bento.draw(c, Math.max(0, t));
            c.restore();
            if (closing != 0 || now - begun < Bento.END) postInvalidateOnAnimation();
        }

        private void slide(float y) {
            float level = Math.max(0, Math.min(1, (Bento.AREA[Bento.VOLUME].bottom - y) / Bento.AREA[Bento.VOLUME].height()));
            int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            try {
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(level * max), 0);
            } catch (SecurityException ignored) {}
            bento.volume = level;
            invalidate();
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = (e.getX() - left) / scale, y = (e.getY() - top) / scale;
            // mientras se estan colocando, un toque las deja ya en su sitio
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                if (SystemClock.uptimeMillis() - begun < 3900) {
                    begun = SystemClock.uptimeMillis() - Bento.END;
                    invalidate();
                    return false;
                }
                sliding = Bento.AREA[Bento.VOLUME].contains(x, y);
            }
            if (sliding) {
                slide(y);
                return true;
            }
            if (e.getAction() == MotionEvent.ACTION_UP) {
                for (int id = 0; id <= Bento.CLOSE; id++)
                    if (Bento.AREA[id].contains(x, y)) {
                        tap(id);
                        return true;
                    }
                leave();
            }
            return true;
        }
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException ignored) {
            Toast.makeText(this, com.blackbearblan.widgets.Lang.t("No se puede abrir en este tel\u00e9fono"), Toast.LENGTH_SHORT).show();
        }
    }

    private Intent appSettings() {
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName()));
    }

    private void tap(int id) {
        if (id == Bento.CHART) open(new Intent(this, bento.temps.length < 2 ? com.blackbearblan.widgets.LugarActivity.class : MedidorActivity.class));
        else if (id == Bento.MAIL) {
            Intent gmail = getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
            if (!bento.mailAllowed) open(new Intent(this, GmailSetupActivity.class).putExtra("direct", true));
            else if (gmail != null) open(gmail);
        } else if (id == Bento.CALLS) {
            if (bento.callsAllowed) open(new Intent(Intent.ACTION_VIEW).setType(CallLog.Calls.CONTENT_TYPE));
            else requestPermissions(new String[] {Manifest.permission.READ_CALL_LOG}, 1);
        } else if (id == Bento.BATTERY) open(new Intent(Intent.ACTION_POWER_USAGE_SUMMARY));
        else if (id == Bento.STORAGE) open(new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS));
        else if (id == Bento.PERMS) open(appSettings());
        else if (id == Bento.SOUND) open(new Intent(Settings.ACTION_SOUND_SETTINGS));
        else if (id == Bento.CLOSE) leave();
    }

    /** Recoge los datos del telefono. */
    private void load() {
        Locale es = com.blackbearblan.widgets.T.locale();
        Calendar now = Calendar.getInstance();
        bento.day = now.get(Calendar.DAY_OF_MONTH);
        bento.daysInMonth = now.getActualMaximum(Calendar.DAY_OF_MONTH);
        bento.weekday = new java.text.SimpleDateFormat("EEEE", es).format(now.getTime());
        bento.month = new java.text.SimpleDateFormat("MMMM", es).format(now.getTime());
        bento.city = Lugar.city();

        int count = MedidorWidget.count(this);
        float[] temps = new float[count];
        try {
            JSONArray all = new JSONArray(MedidorWidget.prefs(this).getString("temps", "[]"));
            for (int i = 0; i < count; i++) temps[i] = (float) all.getDouble(i);
        } catch (org.json.JSONException ignored) {}
        bento.temps = temps;

        Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        bento.battery = b == null ? 0 : b.getIntExtra("level", 0) * 100 / Math.max(1, b.getIntExtra("scale", 100));
        bento.charging = b != null && b.getIntExtra("plugged", 0) != 0;

        StatFs disk = new StatFs(Environment.getDataDirectory().getPath());
        bento.storage = (int) (100 - disk.getAvailableBytes() * 100 / Math.max(1, disk.getTotalBytes()));
        bento.volume = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
            / (float) Math.max(1, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));

        String on = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        bento.mailAllowed = com.blackbearblan.widgets.Imap.connected(this) || on != null && on.contains(getPackageName() + "/");
        bento.mails = GmailStore.latest(this).toArray(new String[0][]);

        bento.callsAllowed = checkSelfPermission(Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED;
        bento.missed = 0;
        if (bento.callsAllowed) {
            // perdidas de las ultimas 24 horas
            try {
                Cursor c = getContentResolver().query(CallLog.Calls.CONTENT_URI,
                    new String[] {CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.DATE},
                    CallLog.Calls.TYPE + "=" + CallLog.Calls.MISSED_TYPE + " AND " + CallLog.Calls.DATE + ">"
                        + (System.currentTimeMillis() - 86400000L), null, CallLog.Calls.DATE + " DESC");
                if (c != null) {
                    bento.missed = c.getCount();
                    if (c.moveToFirst()) {
                        String who = c.getString(0);
                        if (who == null || who.isEmpty()) who = c.getString(1);
                        bento.caller = who == null || who.isEmpty() ? com.blackbearblan.widgets.T.en() ? "Private number" : "N\u00famero oculto" : who;
                        bento.when = (com.blackbearblan.widgets.T.en() ? "Last at " : "\u00daltima a las ") + android.text.format.DateFormat.getTimeFormat(this).format(c.getLong(2));
                    }
                    c.close();
                }
            } catch (RuntimeException ignored) {}
        }
        board.invalidate();
    }

    @Override public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        if (results.length == 0) return;
        if (results[0] == PackageManager.PERMISSION_GRANTED) load();
        // si Android ya no pregunta, se abren los permisos de la app
        else if (!shouldShowRequestPermissionRationale(Manifest.permission.READ_CALL_LOG)) open(appSettings());
    }
}

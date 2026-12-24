package com.blackbearblan.widgets.w.med;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
import android.provider.Settings;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import com.blackbearblan.widgets.*;

/** Tarjetas de informacion que entran deslizandose sobre la pantalla de inicio. */
public class InfoActivity extends Activity {
    private LinearLayout box;
    private boolean entered, leaving;
    private int d;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(16 * d, 48 * d, 16 * d, 32 * d);
        box.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { leave(); }
        });
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xB3000000);
        scroll.addView(box);
        setContentView(scroll);
    }

    @Override protected void onResume() {
        super.onResume();
        build();
    }

    @Override public void onBackPressed() { leave(); }

    /** Las tarjetas salen por donde entraron y despues se cierra la ventana. */
    private void leave() {
        if (leaving) return;
        leaving = true;
        int width = getResources().getDisplayMetrics().widthPixels;
        for (int i = 0; i < box.getChildCount(); i++)
            box.getChildAt(i).animate().translationX(-width).alpha(0).setStartDelay(i * 50).setDuration(250);
        box.postDelayed(new Runnable() {
            public void run() { finish(); }
        }, 250 + box.getChildCount() * 50);
    }

    private void build() {
        box.removeAllViews();
        calls();
        mail();
        battery();
        volume();
        if (entered) return;
        entered = true;
        int width = getResources().getDisplayMetrics().widthPixels;
        for (int i = 0; i < box.getChildCount(); i++) {
            View card = box.getChildAt(i);
            card.setTranslationX(-width);
            card.setAlpha(0);
            card.animate().translationX(0).alpha(1).setStartDelay(i * 90).setDuration(520)
                .setInterpolator(new DecelerateInterpolator(2.2f));
        }
    }

    private TextView text(LinearLayout card, String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, 2 * d, 0, 2 * d);
        card.addView(t);
        return t;
    }

    private LinearLayout card(String title, int accent, final Runnable tap) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(22 * d, 18 * d, 22 * d, 18 * d);
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xF21B1B1C);
        g.setCornerRadius(26 * d);
        g.setStroke(d, 0x1FFFFFFF);
        card.setBackground(g);
        card.setClickable(true);
        if (tap != null) card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { tap.run(); }
        });
        text(card, title, 14, accent, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 12 * d;
        box.addView(card, p);
        return card;
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException ignored) {
            Toast.makeText(this, "No se puede abrir en este tel\u00e9fono", Toast.LENGTH_SHORT).show();
        }
    }

    private void calls() {
        final boolean allowed = checkSelfPermission(Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED;
        LinearLayout card = card("Llamadas perdidas", 0xFFF5284B, new Runnable() {
            public void run() {
                if (allowed) open(new Intent(Intent.ACTION_VIEW).setType(CallLog.Calls.CONTENT_TYPE));
                else requestPermissions(new String[] {Manifest.permission.READ_CALL_LOG}, 1);
            }
        });
        if (!allowed) {
            text(card, "Toca para permitir ver las llamadas", 16, 0xFFF4F4F5, false);
            return;
        }
        int shown = 0;
        try {
            Cursor c = getContentResolver().query(CallLog.Calls.CONTENT_URI,
                new String[] {CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.DATE},
                CallLog.Calls.TYPE + "=" + CallLog.Calls.MISSED_TYPE, null, CallLog.Calls.DATE + " DESC");
            if (c != null) {
                while (shown < 3 && c.moveToNext()) {
                    String who = c.getString(0);
                    if (who == null || who.isEmpty()) who = c.getString(1);
                    if (who == null || who.isEmpty()) who = "N\u00famero oculto";
                    String when = android.text.format.DateUtils.getRelativeTimeSpanString(c.getLong(2)).toString();
                    text(card, who + "  \u00b7  " + when, 16, 0xFFF4F4F5, false);
                    shown++;
                }
                c.close();
            }
        } catch (RuntimeException ignored) {}
        if (shown == 0) text(card, "No hay llamadas perdidas", 16, 0xFFF4F4F5, false);
    }

    private void mail() {
        String on = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        final boolean allowed = on != null && on.contains(getPackageName() + "/");
        LinearLayout card = card("Gmail", 0xFFFF9500, new Runnable() {
            public void run() {
                Intent gmail = getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
                if (!allowed) open(new Intent(InfoActivity.this, GmailSetupActivity.class).putExtra("direct", true));
                else if (gmail != null) open(gmail);
            }
        });
        if (!allowed) {
            text(card, "Toca para permitir ver los correos nuevos", 16, 0xFFF4F4F5, false);
            return;
        }
        java.util.List<String[]> mails = GmailStore.latest(this);
        for (String[] m : mails) {
            text(card, m[1], 16, 0xFFF4F4F5, true);
            text(card, m[2], 14, 0xFF8A8A8F, false).setMaxLines(1);
        }
        if (mails.isEmpty()) text(card, "Los correos que lleguen aparecer\u00e1n aqu\u00ed", 16, 0xFFF4F4F5, false);
    }

    private void battery() {
        Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = b == null ? 0 : b.getIntExtra("level", 0) * 100 / Math.max(1, b.getIntExtra("scale", 100));
        LinearLayout card = card("Bater\u00eda", 0xFF10D17A, new Runnable() {
            public void run() { open(new Intent(Intent.ACTION_POWER_USAGE_SUMMARY)); }
        });
        text(card, level + "%" + (b != null && b.getIntExtra("plugged", 0) != 0 ? "  \u00b7  Cargando" : ""), 26, 0xFFF4F4F5, true);
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(level);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF10D17A));
        card.addView(bar, new LinearLayout.LayoutParams(-1, 14 * d));
    }

    private void volume() {
        final AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        LinearLayout card = card("Volumen", 0xFF38BDF8, null);
        SeekBar bar = new SeekBar(this);
        bar.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        bar.setProgress(audio.getStreamVolume(AudioManager.STREAM_MUSIC));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF38BDF8));
        bar.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
        bar.setPadding(8 * d, 14 * d, 8 * d, 8 * d);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean byUser) {
                if (byUser) {
                    try {
                        audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0);
                    } catch (SecurityException ignored) {}
                }
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        card.addView(bar, new LinearLayout.LayoutParams(-1, -2));
    }

    @Override public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        // si Android ya no pregunta, se abren los permisos de la app
        if (results.length > 0 && results[0] != PackageManager.PERMISSION_GRANTED
                && !shouldShowRequestPermissionRationale(Manifest.permission.READ_CALL_LOG))
            open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
    }
}

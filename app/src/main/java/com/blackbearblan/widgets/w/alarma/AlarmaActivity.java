package com.blackbearblan.widgets.w.alarma;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.blackbearblan.widgets.Lang;

import java.util.Calendar;

/** Pantalla completa: poner alarmas y sus dias, cronometro y ajustes del widget. */
public class AlarmaActivity extends Activity {
    private boolean en, closing;
    private float d;
    private FrameLayout root;
    private LinearLayout page, tabs;
    private int tab;
    private Rueda hours, minutes;
    private int editing, days = 31;
    private int keepHour = -1, keepMinute;    // la hora de las ruedas mientras se redibuja
    private TextView watch;
    private final Handler main = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        overridePendingTransition(0, 0);
        en = Lang.english(this);
        d = getResources().getDisplayMetrics().density;
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.BLACK);

        root = new FrameLayout(this);
        root.setBackground(new Fondo());
        root.setFitsSystemWindows(true);
        ScrollView scroll = new ScrollView(this);
        page = column();
        page.setPadding(px(20), px(14), px(20), px(96));
        scroll.addView(page);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        tabs = new LinearLayout(this);
        tabs.setPadding(px(6), px(6), px(6), px(6));
        tabs.setBackground(shape(0xF2171233, 34, 0x2EFFFFFF));
        FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(-1, px(68), Gravity.BOTTOM);
        bottom.setMargins(px(20), 0, px(20), px(12));
        root.addView(tabs, bottom);
        setContentView(root);
        tab = saved != null ? saved.getInt("tab") : getIntent().getIntExtra("tab", 0);
        pick(getIntent());
        show(false);
        if (saved == null) reveal();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS}, 1);
        Alarmas.schedule(this);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab", tab);
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        tab = i.getIntExtra("tab", 0);
        pick(i);
        show(true);
    }

    /** Se abre mostrando la alarma que ya hay, para que cambiar sus dias o su hora la cambie a ella. */
    private void pick(Intent i) {
        Alarmas.One a = Alarmas.main(this);
        int day = i.getIntExtra("dia", -1);
        editing = a == null ? 0 : a.id;
        days = a != null ? a.days : day >= 0 ? 1 << day : 31;
        keepHour = -1;
    }

    @Override protected void onResume() {
        super.onResume();
        Alarmas.schedule(this);
        main.post(tick);
    }

    @Override protected void onPause() {
        super.onPause();
        main.removeCallbacks(tick);
    }

    /** La pantalla se abre en circulo desde abajo y las tarjetas suben una detras de otra. */
    private void reveal() {
        root.setVisibility(View.INVISIBLE);
        root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            public void onGlobalLayout() {
                root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                root.setVisibility(View.VISIBLE);
                Animator open = ViewAnimationUtils.createCircularReveal(root, root.getWidth() / 2, root.getHeight() * 3 / 4,
                    px(20), (float) Math.hypot(root.getWidth(), root.getHeight()));
                open.setDuration(520);
                open.setInterpolator(new DecelerateInterpolator());
                open.start();
                rise(140);
            }
        });
    }

    private void rise(long wait) {
        for (int i = 0; i < page.getChildCount(); i++) {
            View v = page.getChildAt(i);
            v.setAlpha(0);
            v.setTranslationY(px(46));
            v.animate().alpha(1).translationY(0).setStartDelay(wait + 55L * i).setDuration(330)
                .setInterpolator(new DecelerateInterpolator());
        }
    }

    private void close() {
        if (closing) return;
        closing = true;
        Animator shut = ViewAnimationUtils.createCircularReveal(root, root.getWidth() / 2, root.getHeight() * 3 / 4,
            (float) Math.hypot(root.getWidth(), root.getHeight()), 0);
        shut.setDuration(320);
        shut.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                root.setVisibility(View.INVISIBLE);
                finish();
                overridePendingTransition(0, 0);
            }
        });
        shut.start();
    }

    @Override public void onBackPressed() { close(); }

    // ---- piezas ----

    private int px(float v) { return Math.round(v * d); }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private GradientDrawable shape(int fill, float radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius * d);
        if (stroke != 0) g.setStroke(Math.max(1, px(1)), stroke);
        return g;
    }

    private GradientDrawable violet(float radius) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] {0xFF9B6CFF, 0xFF4A5CF0});
        g.setCornerRadius(radius * d);
        return g;
    }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    private TextView pill(String s, boolean strong, View.OnClickListener click) {
        TextView t = text(s, 15, 0xFFFFFFFF, strong);
        t.setGravity(Gravity.CENTER);
        t.setPadding(px(14), px(14), px(14), px(14));
        t.setBackground(strong ? violet(30) : shape(0x24B9A8FF, 30, 0x2EFFFFFF));
        t.setOnClickListener(click);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h, float top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = px(top);
        return p;
    }

    private LinearLayout card() {
        LinearLayout box = column();
        box.setPadding(px(16), px(14), px(16), px(14));
        box.setBackground(shape(0x24B9A8FF, 22, 0x2EFFFFFF));
        page.addView(box, lp(-1, -2, 12));
        return box;
    }

    // ---- pantallas ----

    private void show(boolean animate) {
        page.removeAllViews();
        watch = null;
        hours = null;
        String[] names = en ? new String[] {"Alarm", "Stopwatch", "Settings"} : new String[] {"Alarma", "Cron\u00f3metro", "Ajustes"};
        tabs.removeAllViews();
        for (int i = 0; i < 3; i++) {
            final int at = i;
            TextView t = text(names[i], 13.5f, i == tab ? 0xFFFFFFFF : AlarmaArt.SOFT, i == tab);
            t.setGravity(Gravity.CENTER);
            if (i == tab) t.setBackground(violet(28));
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (at == tab) return;
                    tab = at;
                    show(true);
                }
            });
            tabs.addView(t, new LinearLayout.LayoutParams(0, -1, 1));
        }
        LinearLayout head = row();
        LinearLayout both = column();
        both.addView(text(names[tab], 26, 0xFFFFFFFF, true));
        both.addView(text(tab == 0 ? (en ? "Time and days" : "Hora y d\u00edas") : tab == 1 ? (en ? "Times and laps" : "Tiempo y vueltas")
            : (en ? "Widget and sound" : "Widget y sonido"), 12.5f, AlarmaArt.SOFT, false));
        head.addView(both, new LinearLayout.LayoutParams(0, -2, 1));
        TextView x = text("\u2715", 17, 0xFFFFFFFF, false);
        x.setGravity(Gravity.CENTER);
        x.setBackground(shape(0x24B9A8FF, 30, 0x2EFFFFFF));
        x.setContentDescription(en ? "Close" : "Cerrar");
        x.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { close(); }
        });
        head.addView(x, px(44), px(44));
        page.addView(head);
        if (tab == 0) alarms();
        else if (tab == 1) stopwatch();
        else settings();
        if (animate) rise(0);
    }

    private void alarms() {
        LinearLayout pick = card();
        LinearLayout wheels = row();
        wheels.setGravity(Gravity.CENTER);
        Alarmas.One now = editing == 0 ? null : Alarmas.find(this, editing);
        hours = new Rueda(this, 24, keepHour >= 0 ? keepHour : now == null ? 7 : now.hour);
        minutes = new Rueda(this, 60, keepHour >= 0 ? keepMinute : now == null ? 0 : now.minute);
        keepHour = -1;
        hours.setContentDescription(en ? "Hour" : "Hora");
        minutes.setContentDescription(en ? "Minutes" : "Minutos");
        wheels.addView(hours, px(110), px(190));
        wheels.addView(text(":", 42, 0xFFFFFFFF, false));
        wheels.addView(minutes, px(110), px(190));
        pick.addView(wheels);
        TextView hint = text(now == null ? (en ? "Slide the numbers up or down" : "Desliza los n\u00fameros arriba o abajo")
            : (en ? "Editing the " : "Cambiando la alarma de las ") + Alarmas.time(now.hour, now.minute) + (en ? " alarm. Days save when tapped." : ". Los d\u00edas se guardan al tocarlos."),
            11.5f, AlarmaArt.SOFT, false);
        hint.setGravity(Gravity.CENTER);
        pick.addView(hint, lp(-1, -2, 4));
        LinearLayout week = row();
        for (int i = 0; i < 7; i++) {
            final int bit = 1 << i;
            final TextView t = text(Alarmas.initial(i, en), 14, 0xFFFFFFFF, true);
            t.setGravity(Gravity.CENTER);
            t.setBackground((days & bit) != 0 ? violet(30) : shape(0x1FFFFFFF, 30, 0));
            t.setContentDescription(Alarmas.days(bit, en));
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Alarmas.One a = editing == 0 ? null : Alarmas.find(AlarmaActivity.this, editing);
                    if (a == null) {
                        days ^= bit;
                        t.setBackground((days & bit) != 0 ? violet(30) : shape(0x1FFFFFFF, 30, 0));
                        return;
                    }
                    keepHour = hours.value();
                    keepMinute = minutes.value();
                    Alarmas.toggleDay(AlarmaActivity.this, a, bit);
                    days = a.days;
                    say(a.on ? Alarmas.days(a.days, en) : (en ? "Alarm switched off" : "Alarma apagada"));
                    show(false);
                }
            });
            FrameLayout slot = new FrameLayout(this);
            slot.addView(t, new FrameLayout.LayoutParams(px(36), px(36), Gravity.CENTER));
            week.addView(slot, new LinearLayout.LayoutParams(0, px(40), 1));
        }
        pick.addView(week, lp(-1, -2, 12));
        pick.addView(pill(editing == 0 ? (en ? "Set alarm" : "Poner alarma") : (en ? "Save changes" : "Guardar cambios"), true,
            new View.OnClickListener() {
                public void onClick(View v) {
                    Alarmas.One a = new Alarmas.One();
                    a.id = editing;
                    a.hour = hours.value();
                    a.minute = minutes.value();
                    a.days = days;
                    Alarmas.save(AlarmaActivity.this, a);
                    Alarmas.prefs(AlarmaActivity.this).edit().putInt("principal", a.id).commit();
                    AlarmaWidget.draw(getApplicationContext());
                    editing = a.id;
                    say((en ? "Alarm set at " : "Alarma puesta a las ") + Alarmas.time(a.hour, a.minute));
                    show(false);
                }
            }), lp(-1, -2, 14));
        if (now != null) pick.addView(pill(en ? "Add another alarm" : "A\u00f1adir otra alarma", false, new View.OnClickListener() {
            public void onClick(View v) {
                editing = 0;
                days = 31;
                show(false);
            }
        }), lp(-1, -2, 8));

        for (final Alarmas.One a : Alarmas.all(this)) {
            LinearLayout box = card();
            LinearLayout line = row();
            LinearLayout both = column();
            both.addView(text(Alarmas.time(a.hour, a.minute), 30, a.on ? 0xFFFFFFFF : AlarmaArt.SOFT, true));
            both.addView(text(Alarmas.days(a.days, en), 12, AlarmaArt.SOFT, false));
            line.addView(both, new LinearLayout.LayoutParams(0, -2, 1));
            TextView onoff = text(a.on ? (en ? "On" : "Activada") : (en ? "Off" : "Apagada"), 13, 0xFFFFFFFF, true);
            onoff.setGravity(Gravity.CENTER);
            onoff.setBackground(a.on ? violet(20) : shape(0x26FFFFFF, 20, 0));
            onoff.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    a.on = !a.on;
                    Alarmas.prefs(AlarmaActivity.this).edit().putInt("principal", a.id).commit();
                    Alarmas.save(AlarmaActivity.this, a);
                    show(false);
                }
            });
            line.addView(onoff, px(84), px(38));
            TextView bin = text("\u2715", 15, AlarmaArt.SOFT, false);
            bin.setGravity(Gravity.CENTER);
            bin.setContentDescription(en ? "Delete alarm" : "Borrar alarma");
            bin.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Alarmas.delete(AlarmaActivity.this, a.id);
                    if (editing == a.id) editing = 0;
                    show(false);
                }
            });
            line.addView(bin, px(40), px(40));
            box.addView(line);
            box.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    editing = a.id;
                    days = a.days;
                    show(false);
                    ((ScrollView) page.getParent()).smoothScrollTo(0, 0);
                }
            });
        }
    }

    // ---- cronometro ----

    private long elapsed() {
        long total = Alarmas.prefs(this).getLong("cron_suma", 0);
        if (Alarmas.prefs(this).getBoolean("cron_marcha", false)) {
            long from = Alarmas.prefs(this).getLong("cron_desde", 0);
            total += Math.max(0, SystemClock.elapsedRealtime() - from);
        }
        return total;
    }

    private static String clock(long ms) {
        long s = ms / 1000;
        String tail = String.format(java.util.Locale.ROOT, "%02d:%02d.%02d", s / 60 % 60, s % 60, ms / 10 % 100);
        return s >= 3600 ? s / 3600 + ":" + tail : tail;
    }

    private final Runnable tick = new Runnable() {
        public void run() {
            if (watch != null) watch.setText(clock(elapsed()));
            main.postDelayed(this, 37);
        }
    };

    private void stopwatch() {
        final boolean running = Alarmas.prefs(this).getBoolean("cron_marcha", false);
        LinearLayout face = card();
        watch = text(clock(elapsed()), 50, 0xFFFFFFFF, false);
        watch.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        watch.setGravity(Gravity.CENTER);
        watch.setPadding(0, px(46), 0, px(46));
        face.addView(watch, lp(-1, -2, 0));
        LinearLayout buttons = row();
        buttons.addView(pill(running ? (en ? "Lap" : "Vuelta") : (en ? "Reset" : "Borrar"), false, new View.OnClickListener() {
            public void onClick(View v) {
                if (running) {
                    String laps = Alarmas.prefs(AlarmaActivity.this).getString("cron_vueltas", "");
                    Alarmas.prefs(AlarmaActivity.this).edit()
                        .putString("cron_vueltas", laps + (laps.isEmpty() ? "" : ",") + elapsed()).apply();
                } else Alarmas.prefs(AlarmaActivity.this).edit().remove("cron_suma").remove("cron_vueltas").apply();
                show(false);
            }
        }), new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams right = new LinearLayout.LayoutParams(0, -2, 1);
        right.leftMargin = px(10);
        buttons.addView(pill(running ? (en ? "Pause" : "Pausar") : (en ? "Start" : "Empezar"), true, new View.OnClickListener() {
            public void onClick(View v) {
                if (running) Alarmas.prefs(AlarmaActivity.this).edit().putLong("cron_suma", elapsed()).putBoolean("cron_marcha", false).commit();
                else Alarmas.prefs(AlarmaActivity.this).edit().putLong("cron_desde", SystemClock.elapsedRealtime()).putBoolean("cron_marcha", true).commit();
                AlarmaWidget.draw(AlarmaActivity.this);
                show(false);
            }
        }), right);
        face.addView(buttons);
        String laps = Alarmas.prefs(this).getString("cron_vueltas", "");
        if (laps.isEmpty()) return;
        String[] all = laps.split(",");
        LinearLayout list = card();
        for (int i = all.length - 1; i >= 0; i--) {
            long total = Long.parseLong(all[i]), before = i == 0 ? 0 : Long.parseLong(all[i - 1]);
            LinearLayout line = row();
            line.setPadding(0, px(7), 0, px(7));
            line.addView(text((en ? "Lap " : "Vuelta ") + (i + 1), 14, AlarmaArt.SOFT, false), new LinearLayout.LayoutParams(0, -2, 1));
            line.addView(text("+" + clock(total - before) + "     ", 14, AlarmaArt.MINT, false));
            line.addView(text(clock(total), 14, 0xFFFFFFFF, true));
            list.addView(line);
        }
    }

    // ---- ajustes ----

    private void settings() {
        LinearLayout look = card();
        final int now = Alarmas.prefs(this).getInt("opacidad", 100);
        final TextView label = text(label(now), 15, 0xFFFFFFFF, true);
        look.addView(label);
        look.addView(text(en ? "Lower it to see your wallpaper through the widget" : "B\u00e1jala para ver tu fondo de pantalla a trav\u00e9s del widget",
            12, AlarmaArt.SOFT, false));
        final ImageView preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        // cuadros detras, para que se note la transparencia
        preview.setBackground(new android.graphics.drawable.ColorDrawable(0xFF6D7A8C));
        SeekBar bar = new SeekBar(this);
        bar.setMax(100);
        bar.setProgress(now);
        bar.setContentDescription(en ? "Opacity" : "Opacidad");
        thin(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                Alarmas.prefs(AlarmaActivity.this).edit().putInt("opacidad", v).apply();
                label.setText(label(v));
                picture(preview);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { AlarmaWidget.draw(AlarmaActivity.this); }
        });
        if (!com.blackbearblan.widgets.Pro.has(this)) bar.setOnTouchListener(new android.view.View.OnTouchListener() {
            public boolean onTouch(android.view.View v, android.view.MotionEvent m) {
                if (m.getAction() == android.view.MotionEvent.ACTION_UP)
                    com.blackbearblan.widgets.Pro.open(AlarmaActivity.this);
                return true;
            }
        });
        look.addView(bar, lp(-1, -2, 12));
        picture(preview);
        look.addView(preview, lp(-1, -2, 12));

        LinearLayout sound = card();
        sound.addView(text(en ? "Snooze" : "Posponer", 15, 0xFFFFFFFF, true));
        LinearLayout choices = row();
        final int snooze = Alarmas.prefs(this).getInt("posponer", 5);
        for (final int m : new int[] {5, 10, 15}) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.setMargins(px(3), 0, px(3), 0);
            choices.addView(pill(m + " min", m == snooze, new View.OnClickListener() {
                public void onClick(View v) {
                    Alarmas.prefs(AlarmaActivity.this).edit().putInt("posponer", m).apply();
                    show(false);
                }
            }), p);
        }
        sound.addView(choices, lp(-1, -2, 10));
        sound.addView(pill(en ? "Test: ring in 1 minute" : "Probar: que suene en 1 minuto", false, new View.OnClickListener() {
            public void onClick(View v) {
                Calendar t = Calendar.getInstance();
                t.add(Calendar.MINUTE, 1);
                Alarmas.One a = new Alarmas.One();
                a.hour = t.get(Calendar.HOUR_OF_DAY);
                a.minute = t.get(Calendar.MINUTE);
                Alarmas.save(AlarmaActivity.this, a);
                say((en ? "It will ring at " : "Sonar\u00e1 a las ") + Alarmas.time(a.hour, a.minute)
                    + (en ? ". Lock the screen and wait" : ". Bloquea la pantalla y espera"));
            }
        }), lp(-1, -2, 12));

        LinearLayout allow = card();
        allow.addView(text(en ? "So it never fails" : "Para que no falle", 15, 0xFFFFFFFF, true));
        allow.addView(text(en ? "Allow notifications and set battery to unrestricted." : "Permite las notificaciones y pon la bater\u00eda sin restricciones.",
            12, AlarmaArt.SOFT, false));
        allow.addView(pill(en ? "Open app permissions" : "Abrir permisos de la app", false, new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
            }
        }), lp(-1, -2, 12));
        if (Build.VERSION.SDK_INT >= 31 && !((android.app.AlarmManager) getSystemService(ALARM_SERVICE)).canScheduleExactAlarms())
            allow.addView(pill(en ? "Allow exact alarms" : "Permitir alarmas exactas", true, new View.OnClickListener() {
                public void onClick(View v) {
                    startActivity(new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
                }
            }), lp(-1, -2, 10));
        if (Build.VERSION.SDK_INT >= 34 && !((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).canUseFullScreenIntent())
            allow.addView(pill(en ? "Allow full screen alarm" : "Permitir alarma a pantalla completa", true, new View.OnClickListener() {
                public void onClick(View v) {
                    startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                        Uri.parse("package:" + getPackageName())));
                }
            }), lp(-1, -2, 10));
    }

    /** Linea fina y translucida con un punto pequeno; el hueco para el dedo sigue siendo alto. */
    private void thin(SeekBar bar) {
        LayerDrawable line = new LayerDrawable(new android.graphics.drawable.Drawable[] {
            shape(0x2EFFFFFF, 2, 0), new ClipDrawable(shape(0x73FFFFFF, 2, 0), Gravity.START, ClipDrawable.HORIZONTAL)});
        line.setId(0, android.R.id.background);
        line.setId(1, android.R.id.progress);
        for (int i = 0; i < 2; i++) {
            line.setLayerHeight(i, px(2));
            line.setLayerGravity(i, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        }
        bar.setProgressDrawable(line);
        GradientDrawable dot = shape(0xD9FFFFFF, 10, 0);
        dot.setSize(px(10), px(10));
        bar.setThumb(dot);
        bar.setSplitTrack(false);
        bar.setPadding(px(6), px(14), px(6), px(14));
    }

    private String label(int v) {
        return (en ? "Background opacity: " : "Opacidad del fondo: ") + v + " %";
    }

    private void picture(ImageView into) {
        Bitmap b = Bitmap.createBitmap(540, 585, Bitmap.Config.ARGB_8888);
        AlarmaArt.draw(new Canvas(b), 540, 585, AlarmaWidget.state(this, en));
        into.setImageBitmap(b);
    }

    private void say(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}

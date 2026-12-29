package com.blackbearblan.widgets.w.alarma;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;

import java.util.Calendar;
import java.util.List;

/** El widget de alarma: proxima alarma, dias, interruptor, cronometro y boton de pantalla completa. */
public class AlarmaWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c); }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    static AlarmaArt.State state(Context c, boolean en) {
        AlarmaArt.State s = new AlarmaArt.State();
        s.en = en;
        s.opacity = Alarmas.prefs(c).getInt("opacidad", 100);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        s.greeting = hour >= 6 && hour < 12 ? (en ? "Good morning" : "Buenos d\u00edas")
            : hour >= 12 && hour < 21 ? (en ? "Good afternoon" : "Buenas tardes") : (en ? "Good night" : "Buenas noches");
        List<Alarmas.One> all = Alarmas.all(c);
        Alarmas.One main = Alarmas.main(c);
        if (main != null) {
            s.days = main.days;
            s.sw = main.on;
            s.which = Alarmas.time(main.hour, main.minute);
        }
        s.any = !all.isEmpty();
        long[] next = Alarmas.soonest(c);
        if (next != null) {
            Calendar t = Calendar.getInstance();
            t.setTimeInMillis(next[0]);
            s.time = Alarmas.time(t.get(Calendar.HOUR_OF_DAY), t.get(Calendar.MINUTE));
            s.on = true;
            s.ring = Math.min(1, (next[0] - System.currentTimeMillis()) / 86400000f);
        } else if (s.any) {
            s.line = en ? "Switched off" : "Est\u00e1 apagada";
        } else s.line = en ? "Tap the button to set one" : "Pulsa el bot\u00f3n para poner una";
        s.running = Alarmas.prefs(c).getBoolean("cron_marcha", false);
        return s;
    }

    private static PendingIntent open(Context c, int tab) {
        return PendingIntent.getActivity(c, 92000 + tab,
            new Intent(c, AlarmaActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP).putExtra("tab", tab),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void draw(Context c) {
        // antes del primer desbloqueo no hay widgets que pintar
        if (Build.VERSION.SDK_INT >= 24 && !((android.os.UserManager) c.getSystemService(Context.USER_SERVICE)).isUserUnlocked()) return;
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        if (m == null) return;
        int[] ids = m.getAppWidgetIds(new ComponentName(c, AlarmaWidget.class));
        if (ids.length == 0) return;
        AlarmaArt.State s = state(c, T.en());
        long[] next = Alarmas.soonest(c);
        float density = c.getResources().getDisplayMetrics().density;
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            int high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (wide < 100) wide = 360;
            if (high < 100) high = 390;
            // no hacen falta mas de dos puntos por unidad
            float sharp = Math.min(density, 2.2f);
            int w = Math.round(wide * sharp), h = Math.round(high * sharp);
            Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            AlarmaArt.draw(new Canvas(b), w, h, s);

            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.al_widget);
            v.setImageViewBitmap(R.id.al_art, b);
            // la hora actual, en el mismo sitio que deja libre el dibujo
            float z = Math.min(wide / 360f, high / 390f), card = high * .33f - 8 * z;
            v.setTextViewTextSize(R.id.al_clock, TypedValue.COMPLEX_UNIT_DIP, Math.min(40 * z, card * .32f));
            v.setViewPadding(R.id.al_clock, Math.round((wide * .045f + 14 * z) * density), Math.round((4 * z + card * .23f) * density), 0, 0);
            if (next != null && Build.VERSION.SDK_INT >= 24) {
                float k = Math.min(wide / 360f, high / 390f);
                v.setViewVisibility(R.id.al_left, View.VISIBLE);
                v.setChronometer(R.id.al_left, SystemClock.elapsedRealtime() + next[0] - System.currentTimeMillis(),
                    s.en ? "Rings in %s" : "Suena en %s", true);
                v.setChronometerCountDown(R.id.al_left, true);
                v.setTextViewTextSize(R.id.al_left, TypedValue.COMPLEX_UNIT_DIP, 11 * k);
                int left = Math.round((wide * .045f + 14 * k) * density);
                v.setViewPadding(R.id.al_left, left, 0, 0, Math.round(10 * k * density));
            } else v.setViewVisibility(R.id.al_left, View.GONE);

            v.setOnClickPendingIntent(R.id.al_head, open(c, 0));
            v.setOnClickPendingIntent(R.id.al_next, open(c, 0));
            // cada circulo de dia se puede tocar; los margenes son los mismos que en el dibujo
            float z2 = Math.min(wide / 360f, high / 390f);
            int edge = Math.round((wide * .045f + 10 * z2) * density);
            v.setViewPadding(R.id.al_days, edge, 0, edge, 0);
            Alarmas.One main = Alarmas.main(c);
            int[] dayIds = {R.id.al_d0, R.id.al_d1, R.id.al_d2, R.id.al_d3, R.id.al_d4, R.id.al_d5, R.id.al_d6};
            for (int i = 0; i < 7; i++) {
                PendingIntent tap = main == null
                    // todavia no hay alarma: se abre con ese dia ya marcado para elegir la hora
                    ? PendingIntent.getActivity(c, 93100 + i, new Intent(c, AlarmaActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP).putExtra("dia", i),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)
                    : PendingIntent.getBroadcast(c, 93100 + i, new Intent(c, AlarmaReceiver.class).setAction(AlarmaReceiver.DAY)
                        .putExtra("id", main.id).putExtra("dia", i), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                v.setOnClickPendingIntent(dayIds[i], tap);
            }
            v.setOnClickPendingIntent(R.id.al_open, open(c, 0));
            v.setOnClickPendingIntent(R.id.al_watch, open(c, 1));
            // el interruptor actua sobre la misma alarma que los dias; si hay una pospuesta, sobre esa
            int who = main != null ? main.id : 0;
            for (Alarmas.One a : Alarmas.all(c))
                if (Alarmas.prefs(c).getLong("repetir" + a.id, 0) > System.currentTimeMillis()) who = a.id;
            if (who == 0) v.setOnClickPendingIntent(R.id.al_switch, open(c, 0));
            else v.setOnClickPendingIntent(R.id.al_switch, PendingIntent.getBroadcast(c, 93000,
                new Intent(c, AlarmaReceiver.class).setAction(AlarmaReceiver.TOGGLE).putExtra("id", who),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            com.blackbearblan.widgets.Pro.update(m, id, v);
        }
    }
}

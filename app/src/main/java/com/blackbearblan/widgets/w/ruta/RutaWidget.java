package com.blackbearblan.widgets.w.ruta;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Las rutas guardadas, una por medio de transporte. */
public class RutaWidget extends AppWidgetProvider {
    static final String[] KEYS = {"coche", "bus", "metro", "tren"};

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { refresh(c); }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] rows = {R.id.fila_coche, R.id.fila_bus, R.id.fila_metro, R.id.fila_tren};
        int[] names = {R.id.txt_coche, R.id.txt_bus, R.id.txt_metro, R.id.txt_tren};
        int[] times = {R.id.hora_coche, R.id.hora_bus, R.id.hora_metro, R.id.hora_tren};
        String[] labels = {com.blackbearblan.widgets.T.t("Coche"), com.blackbearblan.widgets.T.t("Autob\u00fas"), "Metro", com.blackbearblan.widgets.T.t("Tren")};
        SharedPreferences p = c.getSharedPreferences("ruta", 0);
        SimpleDateFormat clock = new SimpleDateFormat("HH:mm", Locale.getDefault());
        SimpleDateFormat day = new SimpleDateFormat("d MMM", Locale.getDefault());
        for (int id : m.getAppWidgetIds(new ComponentName(c, RutaWidget.class))) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ruta_widget);
            for (int i = 0; i < KEYS.length; i++) {
                String to = p.getString("to_" + KEYS[i], "");
                if (to.isEmpty()) {
                    v.setTextViewText(names[i], labels[i]);
                    v.setTextViewText(times[i], com.blackbearblan.widgets.T.t("A\u00f1adir ruta"));
                } else {
                    Date from = new Date(p.getLong("dep_" + KEYS[i], 0));
                    String when = day.format(from).equals(day.format(new Date())) ? "" : day.format(from) + " \u00b7 ";
                    v.setTextViewText(names[i], to);
                    v.setTextViewText(times[i], when + clock.format(from) + " \u2192 "
                        + clock.format(new Date(p.getLong("arr_" + KEYS[i], 0))));
                }
                Intent open = new Intent(c, RutaActivity.class).setData(Uri.parse("ruta:" + KEYS[i]));
                v.setOnClickPendingIntent(rows[i], PendingIntent.getActivity(c, 900 + i, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            }
            Style.u(m, id, v);
        }
    }
}

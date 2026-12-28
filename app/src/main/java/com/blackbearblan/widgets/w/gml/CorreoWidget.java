package com.blackbearblan.widgets.w.gml;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Correo con semana, lista que se desliza y barra inferior. */
public class CorreoWidget extends AppWidgetProvider {
    private static final String DAY = "com.blackbearblan.widgets.w.gml.CORREO_DAY";
    private static final int[] CELLS = {R.id.co_d0, R.id.co_d1, R.id.co_d2, R.id.co_d3, R.id.co_d4, R.id.co_d5, R.id.co_d6};
    private static final int[] NAMES = {R.id.co_n0, R.id.co_n1, R.id.co_n2, R.id.co_n3, R.id.co_n4, R.id.co_n5, R.id.co_n6};
    private static final int[] NUMBERS = {R.id.co_f0, R.id.co_f1, R.id.co_f2, R.id.co_f3, R.id.co_f4, R.id.co_f5, R.id.co_f6};
    private static final int[] DOTS = {R.id.co_p0, R.id.co_p1, R.id.co_p2, R.id.co_p3, R.id.co_p4, R.id.co_p5, R.id.co_p6};

    static Calendar startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /** El dia que se esta viendo; sin elegir, hoy. */
    static Calendar selected(Context c) {
        long at = c.getSharedPreferences("correo", 0).getLong("day", 0);
        return startOfDay(at == 0 ? System.currentTimeMillis() : at);
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        show(c, m, ids);
        // con la bandeja conectada se piden los correos; al terminar se vuelve a dibujar
        if (System.currentTimeMillis() - GmailStore.prefs(c).getLong("synced", 0) > 60000 && Imap.connected(c)) {
            GmailStore.prefs(c).edit().putLong("synced", System.currentTimeMillis()).apply();
            sync(c);
        }
    }

    private void show(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) draw(c, m, id);
        if (android.os.Build.VERSION.SDK_INT < 31) m.notifyAppWidgetViewDataChanged(ids, R.id.co_list);
    }

    private void sync(Context c) {
        final PendingResult pending = goAsync();
        Imap.syncLater(c.getApplicationContext(), new Runnable() {
            public void run() {
                if (pending != null) pending.finish();
            }
        });
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        draw(c, m, id);
    }

    @Override public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        if (!DAY.equals(intent.getAction())) return;
        long day = intent.getLongExtra("day", 0);
        c.getSharedPreferences("correo", 0).edit().putLong("day", day).apply();
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        show(c, m, m.getAppWidgetIds(new ComponentName(c, CorreoWidget.class)));
        // el boton "Todos" tambien pide los correos nuevos
        if (day == 0 && Imap.connected(c)) sync(c);
    }

    private PendingIntent day(Context c, int code, long day) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, CorreoWidget.class).setAction(DAY).putExtra("day", day),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private PendingIntent screen(Context c, int code, Intent intent) {
        return PendingIntent.getActivity(c, code, intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void draw(Context c, AppWidgetManager m, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.correo_widget);
        Locale es = com.blackbearblan.widgets.T.locale();
        Calendar sel = selected(c);
        String month = new SimpleDateFormat("MMMM yyyy", es).format(sel.getTime());
        v.setTextViewText(R.id.co_month, month.substring(0, 1).toUpperCase(es) + month.substring(1));

        Calendar monday = (Calendar) sel.clone();
        monday.add(Calendar.DAY_OF_MONTH, -((sel.get(Calendar.DAY_OF_WEEK) + 5) % 7));
        List<String[]> mails = GmailStore.all(c);
        String[] names = com.blackbearblan.widgets.T.en() ? new String[] {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}
            : new String[] {"Lun", "Mar", "Mi\u00e9", "Jue", "Vie", "S\u00e1b", "Dom"};
        for (int i = 0; i < 7; i++) {
            Calendar d = (Calendar) monday.clone();
            d.add(Calendar.DAY_OF_MONTH, i);
            boolean on = d.equals(sel), any = false;
            for (String[] mail : mails) any |= startOfDay(GmailStore.time(mail)).equals(d);
            v.setInt(CELLS[i], "setBackgroundResource", on ? R.drawable.co_day_on : R.drawable.co_day);
            v.setTextViewText(NAMES[i], names[i]);
            v.setTextViewText(NUMBERS[i], String.valueOf(d.get(Calendar.DAY_OF_MONTH)));
            v.setTextColor(NAMES[i], on ? 0xFF0B1A22 : 0xFF8B919C);
            v.setTextColor(NUMBERS[i], on ? 0xFF081016 : 0xFFF2F4F7);
            v.setTextColor(DOTS[i], !any ? 0x00000000 : on ? 0xFF081016 : 0xFF4DD8FF);
            v.setOnClickPendingIntent(CELLS[i], day(c, 200 + i, d.getTimeInMillis()));
        }
        Calendar before = (Calendar) sel.clone(), after = (Calendar) sel.clone();
        before.add(Calendar.DAY_OF_MONTH, -7);
        after.add(Calendar.DAY_OF_MONTH, 7);
        v.setOnClickPendingIntent(R.id.co_prev, day(c, 210, before.getTimeInMillis()));
        v.setOnClickPendingIntent(R.id.co_next, day(c, 211, after.getTimeInMillis()));
        v.setOnClickPendingIntent(R.id.co_now, day(c, 212, 0));
        v.setTextViewText(R.id.co_now, com.blackbearblan.widgets.T.t("Todos"));
        v.setTextViewText(R.id.co_empty, c.getSharedPreferences("correo", 0).getLong("day", 0) != 0 ? com.blackbearblan.widgets.T.t("No hay correos este d\u00eda")
            : Imap.connected(c) ? com.blackbearblan.widgets.T.t("Cargando tu bandeja...") : com.blackbearblan.widgets.T.t("Toca los ajustes, abajo a la derecha, para conectar tu bandeja"));

        // al encogerlo se quitan piezas, el texto no se reduce
        int height = m.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 500);
        v.setViewVisibility(R.id.co_week, height == 0 || height >= 340 ? View.VISIBLE : View.GONE);
        v.setViewVisibility(R.id.co_nav, height == 0 || height >= 420 ? View.VISIBLE : View.GONE);

        if (android.os.Build.VERSION.SDK_INT >= 31) {
            // dias y lista viajan en la misma actualizacion, asi no se quedan desparejados
            RemoteViews.RemoteCollectionItems.Builder list = new RemoteViews.RemoteCollectionItems.Builder()
                .setViewTypeCount(3).setHasStableIds(false);
            List<String[]> rows = CorreoService.rows(c);
            for (int i = 0; i < rows.size() && i < 100; i++) list.addItem(i, CorreoService.row(c, rows.get(i)));
            v.setRemoteAdapter(R.id.co_list, list.build());
        } else {
            Intent service = new Intent(c, CorreoService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            service.setData(Uri.parse(service.toUri(Intent.URI_INTENT_SCHEME)));
            v.setRemoteAdapter(R.id.co_list, service);
        }
        v.setEmptyView(R.id.co_list, R.id.co_empty);

        Intent gmail = c.getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
        if (gmail == null) gmail = new Intent(c, GmailSetupActivity.class);
        // la plantilla debe admitir cambios para que funcionen los toques de la lista
        int mutable = android.os.Build.VERSION.SDK_INT >= 31 ? 0x02000000 : 0;
        v.setPendingIntentTemplate(R.id.co_list, PendingIntent.getActivity(c, 220, gmail, PendingIntent.FLAG_UPDATE_CURRENT | mutable));
        v.setOnClickPendingIntent(R.id.co_gmail, screen(c, 221, new Intent(gmail)));
        v.setOnClickPendingIntent(R.id.co_write, screen(c, 222,
            new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).setPackage("com.google.android.gm")));
        v.setOnClickPendingIntent(R.id.co_people, screen(c, 223, new Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI)));
        v.setOnClickPendingIntent(R.id.co_setup, screen(c, 224, new Intent(c, GmailSetupActivity.class)));
        Intent app = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        if (app != null) v.setOnClickPendingIntent(R.id.co_home, screen(c, 225, app));
        Style.u(m, id, v);
    }
}

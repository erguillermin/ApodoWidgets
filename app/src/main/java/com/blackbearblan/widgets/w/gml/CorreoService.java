package com.blackbearblan.widgets.w.gml;

import android.content.*;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import com.blackbearblan.widgets.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Filas de la lista de correo. */
public class CorreoService extends RemoteViewsService {
    @Override public RemoteViewsFactory onGetViewFactory(Intent intent) {
        final Context c = getApplicationContext();
        return new RemoteViewsFactory() {
            private final List<String[]> rows = new ArrayList<String[]>();

            public void onCreate() {}
            public void onDestroy() {}

            public void onDataSetChanged() {
                rows.clear();
                rows.addAll(rows(c));
            }

            public int getCount() { return rows.size(); }

            public RemoteViews getViewAt(int position) {
                if (position >= rows.size()) return null;
                return row(c, rows.get(position));
            }

            public RemoteViews getLoadingView() { return null; }
            public int getViewTypeCount() { return 3; }
            public long getItemId(int position) { return position; }
            public boolean hasStableIds() { return false; }
        };
    }

    /** Correos que tocan ahora: todos, o solo los del dia elegido. null es la linea de "ahora". */
    static List<String[]> rows(Context c) {
        List<String[]> rows = new ArrayList<String[]>();
        Calendar day = CorreoWidget.selected(c);
        boolean every = c.getSharedPreferences("correo", 0).getLong("day", 0) == 0;
        for (String[] mail : GmailStore.all(c))
            if (every || CorreoWidget.startOfDay(GmailStore.time(mail)).equals(day)) rows.add(mail);
        // la linea roja de "ahora" va encima del correo mas reciente de hoy
        if (!rows.isEmpty() && CorreoWidget.startOfDay(GmailStore.time(rows.get(0))).equals(CorreoWidget.startOfDay(System.currentTimeMillis())))
            rows.add(0, null);
        return rows;
    }

    static RemoteViews row(Context c, String[] mail) {
        SimpleDateFormat clock = new SimpleDateFormat("HH:mm", com.blackbearblan.widgets.T.locale());
        if (mail == null) {
            RemoteViews line = new RemoteViews(c.getPackageName(), R.layout.correo_item_now);
            line.setTextViewText(R.id.co_hour, clock.format(new Date()));
            return line;
        }
        String from = mail[1], subject = mail[2], preview = mail.length > 4 ? mail[4] : "";
        long at = GmailStore.time(mail);
        boolean today = CorreoWidget.startOfDay(at).equals(CorreoWidget.startOfDay(System.currentTimeMillis()));
        String time = today ? clock.format(new Date(at))
            : new SimpleDateFormat("d MMM", com.blackbearblan.widgets.T.locale()).format(new Date(at)).replace(".", "");
        boolean unread = mail.length > 5 && mail[5].equals("1");
        // tarjeta grande para lo nuevo; pequena para lo ya leido
        boolean big = unread || !preview.isEmpty();
        RemoteViews v = new RemoteViews(c.getPackageName(), big ? R.layout.correo_item : R.layout.correo_item_small);
        v.setTextViewText(R.id.co_hour, time);
        if (!big) {
            v.setTextViewText(R.id.co_time, from);
            v.setTextViewText(R.id.co_subject, subject);
        } else {
            boolean fresh = unread || System.currentTimeMillis() - at < 3600000L;
            v.setTextViewText(R.id.co_time, (today ? com.blackbearblan.widgets.T.t("Recibido a las ") : com.blackbearblan.widgets.T.t("Recibido el ")) + time);
            v.setTextViewText(R.id.co_tag, fresh ? com.blackbearblan.widgets.T.t("Nuevo") : com.blackbearblan.widgets.T.t("Recibido"));
            v.setTextColor(R.id.co_tag, fresh ? 0xFF5FE3A1 : 0xFFF5B04C);
            v.setInt(R.id.co_tag, "setBackgroundResource", fresh ? R.drawable.co_tag_new : R.drawable.co_tag_old);
            v.setTextViewText(R.id.co_subject, subject);
            v.setTextViewText(R.id.co_preview, preview);
            v.setViewVisibility(R.id.co_preview, preview.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
            v.setTextViewText(R.id.co_from, from);
            v.setTextViewText(R.id.co_initials, initials(from));
        }
        v.setOnClickFillInIntent(R.id.co_row, new Intent());
        return v;
    }

    private static String initials(String name) {
        StringBuilder out = new StringBuilder();
        for (String word : name.trim().split("\\s+"))
            if (!word.isEmpty() && Character.isLetterOrDigit(word.charAt(0)) && out.length() < 2)
                out.append(Character.toUpperCase(word.charAt(0)));
        return out.length() == 0 ? "@" : out.toString();
    }
}

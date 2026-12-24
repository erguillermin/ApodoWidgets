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
            private final SimpleDateFormat clock = new SimpleDateFormat("HH:mm", new Locale("es", "ES"));

            public void onCreate() {}
            public void onDestroy() {}

            public void onDataSetChanged() {
                rows.clear();
                Calendar day = CorreoWidget.selected(c);
                for (String[] mail : GmailStore.all(c))
                    if (CorreoWidget.startOfDay(GmailStore.time(mail)).equals(day)) rows.add(mail);
                // la linea roja de "ahora" va encima del correo mas reciente de hoy
                if (!rows.isEmpty() && day.equals(CorreoWidget.startOfDay(System.currentTimeMillis()))) rows.add(0, null);
            }

            public int getCount() { return rows.size(); }

            public RemoteViews getViewAt(int position) {
                if (position >= rows.size()) return null;
                String[] mail = rows.get(position);
                if (mail == null) {
                    RemoteViews line = new RemoteViews(c.getPackageName(), R.layout.correo_item_now);
                    line.setTextViewText(R.id.co_hour, clock.format(new Date()));
                    return line;
                }
                String from = mail[1], subject = mail[2], preview = mail.length > 4 ? mail[4] : "";
                String time = clock.format(new Date(GmailStore.time(mail)));
                RemoteViews v = new RemoteViews(c.getPackageName(),
                    preview.isEmpty() ? R.layout.correo_item_small : R.layout.correo_item);
                v.setTextViewText(R.id.co_hour, time);
                if (preview.isEmpty()) {
                    v.setTextViewText(R.id.co_time, time);
                    v.setTextViewText(R.id.co_subject, subject + " \u00b7 " + from);
                } else {
                    boolean fresh = System.currentTimeMillis() - GmailStore.time(mail) < 3600000L;
                    v.setTextViewText(R.id.co_time, "Recibido a las " + time);
                    v.setTextViewText(R.id.co_tag, fresh ? "Nuevo" : "Recibido");
                    v.setTextColor(R.id.co_tag, fresh ? 0xFF5FE3A1 : 0xFFF5B04C);
                    v.setInt(R.id.co_tag, "setBackgroundResource", fresh ? R.drawable.co_tag_new : R.drawable.co_tag_old);
                    v.setTextViewText(R.id.co_subject, subject);
                    v.setTextViewText(R.id.co_preview, preview);
                    v.setTextViewText(R.id.co_from, from);
                    v.setTextViewText(R.id.co_initials, initials(from));
                }
                v.setOnClickFillInIntent(R.id.co_row, new Intent());
                return v;
            }

            public RemoteViews getLoadingView() { return null; }
            public int getViewTypeCount() { return 3; }
            public long getItemId(int position) { return position; }
            public boolean hasStableIds() { return false; }
        };
    }

    private static String initials(String name) {
        StringBuilder out = new StringBuilder();
        for (String word : name.trim().split("\\s+"))
            if (!word.isEmpty() && Character.isLetterOrDigit(word.charAt(0)) && out.length() < 2)
                out.append(Character.toUpperCase(word.charAt(0)));
        return out.length() == 0 ? "@" : out.toString();
    }
}

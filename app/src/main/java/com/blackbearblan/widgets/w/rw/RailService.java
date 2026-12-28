package com.blackbearblan.widgets.w.rw;

import android.content.*;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import com.blackbearblan.widgets.GmailStore;
import com.blackbearblan.widgets.R;
import java.text.SimpleDateFormat;
import java.util.*;

/** Filas de correo del widget Rail. */
public class RailService extends RemoteViewsService {
    static RemoteViews row(Context c, String[] mail) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.rw_mail_item);
        long at = GmailStore.time(mail);
        boolean today = android.text.format.DateUtils.isToday(at);
        v.setTextViewText(R.id.rw_when, new SimpleDateFormat(today ? "HH:mm" : "d MMM", com.blackbearblan.widgets.T.locale()).format(new Date(at)));
        boolean unread = mail.length > 5 && mail[5].equals("1");
        v.setTextViewText(R.id.rw_from, (unread ? "\u25CF " : "") + mail[1]);
        v.setTextViewText(R.id.rw_subject, mail[2]);
        v.setOnClickFillInIntent(R.id.rw_row, new Intent());
        return v;
    }

    @Override public RemoteViewsFactory onGetViewFactory(Intent intent) {
        final Context c = getApplicationContext();
        return new RemoteViewsFactory() {
            private List<String[]> rows = new ArrayList<String[]>();

            public void onCreate() {}
            public void onDestroy() {}
            public void onDataSetChanged() { rows = GmailStore.all(c); }
            public int getCount() { return rows.size(); }
            public RemoteViews getViewAt(int i) { return i < rows.size() ? row(c, rows.get(i)) : null; }
            public RemoteViews getLoadingView() { return null; }
            public int getViewTypeCount() { return 1; }
            public long getItemId(int i) { return i; }
            public boolean hasStableIds() { return false; }
        };
    }
}

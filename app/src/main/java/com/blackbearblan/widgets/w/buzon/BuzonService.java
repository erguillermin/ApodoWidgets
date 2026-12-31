package com.blackbearblan.widgets.w.buzon;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import com.blackbearblan.widgets.GmailStore;
import com.blackbearblan.widgets.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/** Las tarjetas de correo del widget Buzon. */
public class BuzonService extends RemoteViewsService {
    static final int LIMIT = 60;
    private static final int[] ROUND = {R.drawable.bz_av0, R.drawable.bz_av1, R.drawable.bz_av2, R.drawable.bz_av3, R.drawable.bz_av4};

    @Override public RemoteViewsFactory onGetViewFactory(Intent intent) {
        final Context c = getApplicationContext();
        return new RemoteViewsFactory() {
            private List<String[]> mails = new ArrayList<String[]>();

            public void onCreate() {}
            public void onDestroy() {}
            public void onDataSetChanged() { mails = mails(c); }
            public int getCount() { return mails.size(); }
            public RemoteViews getViewAt(int position) {
                List<String[]> now = mails;
                return position >= now.size() ? null : row(c, now.get(position), Buzon.stars(c));
            }
            public RemoteViews getLoadingView() { return null; }
            public int getViewTypeCount() { return 2; }
            public long getItemId(int position) { return position; }
            public boolean hasStableIds() { return false; }
        };
    }

    static List<String[]> mails(Context c) {
        List<String[]> all = GmailStore.all(c);
        return new ArrayList<String[]>(all.subList(0, Math.min(LIMIT, all.size())));
    }

    static String key(String[] mail) { return mail[1] + "|" + mail[2]; }

    /** Textos cortos, para que la lista entera quepa en una actualizacion. */
    private static String cut(String s) { return s.length() > 100 ? s.substring(0, 100) : s; }

    static RemoteViews row(Context c, String[] mail, Set<String> stars) {
        boolean dark = Buzon.dark(c);
        RemoteViews v = new RemoteViews(c.getPackageName(), dark ? R.layout.bz_fila_negra : R.layout.bz_fila);
        String from = cut(mail[1].trim()), subject = cut(mail[2]), preview = cut(mail.length > 4 ? mail[4] : "");
        long at = GmailStore.time(mail);
        String initial = "@";
        for (int i = 0; i < from.length(); i++)
            if (Character.isLetterOrDigit(from.charAt(i))) {
                initial = String.valueOf(Character.toUpperCase(from.charAt(i)));
                break;
            }
        v.setTextViewText(R.id.bz_inicial, initial);
        v.setInt(R.id.bz_inicial, "setBackgroundResource", ROUND[(from.hashCode() & 0x7FFFFFFF) % ROUND.length]);
        v.setTextViewText(R.id.bz_de, from);
        v.setTextViewText(R.id.bz_asunto, subject);
        v.setTextViewText(R.id.bz_texto, preview);
        v.setViewVisibility(R.id.bz_texto, preview.isEmpty() ? View.GONE : View.VISIBLE);
        v.setTextViewText(R.id.bz_hora, new SimpleDateFormat(DateUtils.isToday(at) ? "HH:mm" : "d MMM",
            com.blackbearblan.widgets.T.locale()).format(new Date(at)).replace(".", ""));
        v.setImageViewResource(R.id.bz_estrella, stars.contains(key(mail)) ? R.drawable.bz_estrella_on
            : dark ? R.drawable.bz_estrella_negra : R.drawable.bz_estrella);
        v.setOnClickFillInIntent(R.id.bz_fila, new Intent().putExtra("subject", subject));
        v.setOnClickFillInIntent(R.id.bz_estrella, new Intent().putExtra("star", key(mail)));
        return v;
    }
}

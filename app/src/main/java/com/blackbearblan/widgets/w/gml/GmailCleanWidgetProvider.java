package com.blackbearblan.widgets.w.gml;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class GmailCleanWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        List<String[]> mails = GmailStore.latest(c);
        String account = GmailStore.prefs(c).getString("account", "");
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.gmail_live);
        v.setTextViewText(R.id.gm_account, account.isEmpty() ? com.blackbearblan.widgets.T.t("Todas las cuentas  \u25be") : account + "  \u25be");
        int[] rows = {R.id.gm_row1, R.id.gm_row2, R.id.gm_row3}, texts = {R.id.gm_1, R.id.gm_2, R.id.gm_3};
        int[] times = {R.id.gm_time1, R.id.gm_time2, R.id.gm_time3}, icons = {R.id.gm_go1, R.id.gm_go2, R.id.gm_go3};
        int[] lines = {R.id.gm_line1, R.id.gm_line2, R.id.gm_line3};
        SimpleDateFormat when = new SimpleDateFormat("HH:mm\nd MMM", com.blackbearblan.widgets.T.locale());
        for (int i = 0; i < 3; i++) {
            boolean there = i < mails.size(), hint = i == 0 && mails.isEmpty();
            v.setViewVisibility(rows[i], there || hint ? View.VISIBLE : View.INVISIBLE);
            v.setViewVisibility(lines[i], there ? View.VISIBLE : View.INVISIBLE);
            v.setViewVisibility(times[i], there ? View.VISIBLE : View.GONE);
            v.setViewVisibility(icons[i], there ? View.VISIBLE : View.GONE);
            v.setTextViewText(texts[i], there ? mails.get(i)[1] + "\n" + mails.get(i)[2]
                : hint ? com.blackbearblan.widgets.T.t("Toca Ajustes para configurar. Los correos nuevos aparecer\u00e1n aqu\u00ed") : "");
            if (!there) continue;
            String[] mail = mails.get(i);
            v.setTextViewText(times[i], when.format(new Date(GmailStore.time(mail))).replace(".", ""));
            v.setOnClickPendingIntent(icons[i], PendingIntent.getActivity(c, 63 + i,
                new Intent(c, MailOpen.class).putExtra("from", mail[1]).putExtra("subject", mail[2])
                    .setData(android.net.Uri.parse("mail:" + i)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        v.setTextViewText(R.id.gm_settings, com.blackbearblan.widgets.T.en() ? "Settings" : "Ajustes");
        v.setOnClickPendingIntent(R.id.gm_settings, PendingIntent.getActivity(c, 66, new Intent(c, GmailSetupActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        v.setOnClickPendingIntent(R.id.gm_head, PendingIntent.getActivity(c, 61, new Intent(c, GmailSetupActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        Intent gmail = c.getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
        if (gmail != null)
            v.setOnClickPendingIntent(R.id.gm_list, PendingIntent.getActivity(c, 62, gmail, PendingIntent.FLAG_IMMUTABLE));
        Style.u(m, ids, v);
    }
}

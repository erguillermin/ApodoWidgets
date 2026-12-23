package com.blackbearblan.widgets.w.gml;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.util.List;

public class GmailCleanWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        List<String[]> mails = GmailStore.latest(c);
        String account = GmailStore.prefs(c).getString("account", "");
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.gmail_live);
        v.setTextViewText(R.id.gm_account, account.isEmpty() ? "Todas las cuentas  \u25be" : account + "  \u25be");
        int[] rows = {R.id.gm_1, R.id.gm_2, R.id.gm_3};
        for (int i = 0; i < 3; i++)
            v.setTextViewText(rows[i], i < mails.size() ? mails.get(i)[1] + "\n" + mails.get(i)[2]
                : i == 0 ? "Toca arriba para configurar. Los correos nuevos aparecer\u00e1n aqu\u00ed" : "");
        v.setOnClickPendingIntent(R.id.gm_head, PendingIntent.getActivity(c, 61, new Intent(c, GmailSetupActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        Intent gmail = c.getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
        if (gmail != null)
            v.setOnClickPendingIntent(R.id.gm_list, PendingIntent.getActivity(c, 62, gmail, PendingIntent.FLAG_IMMUTABLE));
        Style.u(m, ids, v);
    }
}

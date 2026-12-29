package com.blackbearblan.widgets.w.gwp;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

public class MensajesWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH_MENSAJES = "com.blackbearblan.widgets.w.gwp.ACTION_REFRESH_MENSAJES";

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        StringBuilder list = new StringBuilder();
        for (String[] mail : GmailStore.latest(c))
            list.append(mail[1]).append('\n').append(mail[2]).append("\n\n");
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.gwp_widget_mensajes);
        v.setTextViewText(R.id.mensajes_lista, list.length() > 0 ? list.toString().trim()
            : com.blackbearblan.widgets.T.t("Los correos nuevos aparecer\u00e1n aqu\u00ed. Toca para configurar."));
        v.setOnClickPendingIntent(R.id.mensajes_root, PendingIntent.getActivity(c, 63, new Intent(c, GmailSetupActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        Perms.mark(c, MensajesWidgetProvider.class.getName(), v);
        com.blackbearblan.widgets.Pro.update(m, ids, v);
    }

    @Override public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        if (ACTION_REFRESH_MENSAJES.equals(intent.getAction())) {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            onUpdate(c, m, m.getAppWidgetIds(new ComponentName(c, MensajesWidgetProvider.class)));
        }
    }
}

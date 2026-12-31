package com.blackbearblan.widgets.w.agenda;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/** La lista de mensajes del widget: todos, o los del dia tocado. */
public class ListaService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Lista(getApplicationContext());
    }

    /** La misma lista, ya montada, para Android 12 o posterior. */
    static RemoteViews.RemoteCollectionItems items(Context c) {
        Lista list = new Lista(c);
        list.onDataSetChanged();
        RemoteViews.RemoteCollectionItems.Builder all = new RemoteViews.RemoteCollectionItems.Builder()
            .setViewTypeCount(1).setHasStableIds(false);
        for (int i = 0; i < list.getCount(); i++) all.addItem(i, list.getViewAt(i));
        return all.build();
    }

    private static final class Lista implements RemoteViewsFactory {
        private final Context c;
        private List<Datos.Message> messages = new ArrayList<Datos.Message>();
        private boolean day, oneDay;

        Lista(Context c) { this.c = c; }

        @Override public void onCreate() {}
        @Override public void onDestroy() {}

        @Override
        public void onDataSetChanged() {
            day = Tema.day(c);
            Calendar chosen = AgendaWidget.selected(c);
            oneDay = chosen != null;
            List<Datos.Message> found = oneDay ? Datos.day(c, chosen) : Datos.threads(c);
            messages = new ArrayList<Datos.Message>(found.subList(0, Math.min(100, found.size())));
        }

        @Override
        public RemoteViews getViewAt(int position) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ag_fila);
            List<Datos.Message> now = messages;
            if (position >= now.size()) return v;
            Datos.Message m = now.get(position);
            String name = Datos.name(c, m.address);
            v.setInt(R.id.ag_fila, "setBackgroundResource", day ? R.drawable.ag_fila_dia : R.drawable.ag_fila_noche);
            v.setInt(R.id.ag_ini, "setBackgroundResource", day ? R.drawable.ag_ini_dia : R.drawable.ag_ini_noche);
            v.setTextViewText(R.id.ag_ini, MensajesActivity.initials(name));
            v.setTextViewText(R.id.ag_nom, name);
            v.setTextViewText(R.id.ag_txt, (m.mine ? Tema.s("T\u00fa: ", "You: ") : "") + (m.body.length() > 160 ? m.body.substring(0, 160) : m.body).replace('\n', ' '));
            String format = oneDay || DateUtils.isToday(m.date) ? "HH:mm" : "d MMM";
            v.setTextViewText(R.id.ag_hora, new SimpleDateFormat(format, T.locale()).format(new Date(m.date)));
            v.setTextColor(R.id.ag_ini, Tema.fg(day));
            v.setTextColor(R.id.ag_nom, Tema.fg(day));
            v.setTextColor(R.id.ag_txt, Tema.muted(day));
            v.setTextColor(R.id.ag_hora, Tema.muted(day));
            v.setViewVisibility(R.id.ag_punto, m.unread > 0 ? View.VISIBLE : View.INVISIBLE);
            v.setOnClickFillInIntent(R.id.ag_fila, new Intent().putExtra("hilo", m.thread).putExtra("numero", m.address));
            return v;
        }

        @Override public int getCount() { return messages.size(); }
        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) { return position; }
        @Override public boolean hasStableIds() { return false; }
    }
}

package com.blackbearblan.widgets.w.s2;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.NewsWidget;

/** Pildora que se encoge a un circulo mientras se despliega la tarjeta. */
public class Spinoff2HubWidget extends NewsWidget {
    private static final String TOGGLE = "com.blackbearblan.widgets.TOGGLE";

    private static final String READ = "com.blackbearblan.widgets.READ";

    @Override public void onReceive(final Context c, Intent i) {
        super.onReceive(c, i);
        if (READ.equals(i.getAction())) {
            unfold(c);
            return;
        }
        if (NEXT.equals(i.getAction())) notifyList(c);
        if (!TOGGLE.equals(i.getAction())) return;
        final boolean open = !prefs(c).getBoolean("open", false);
        prefs(c).edit().putBoolean("open", open).putBoolean("reading", false).apply();
        final PendingResult pending = goAsync();
        new Thread(new Runnable() { public void run() {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            try {
                for (int f = 0; f <= 6; f++) {
                    float t = f / 6f;
                    t = 1 - (1 - t) * (1 - t);
                    for (int id : m.getAppWidgetIds(new ComponentName(c, Spinoff2HubWidget.class))) {
                        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.s2_widget_spinoff2_hub);
                        frame(c, m, id, v, open ? t : 1 - t);
                        com.blackbearblan.widgets.Pro.partial(m, id, v);
                    }
                    Thread.sleep(8);
                }
            } catch (InterruptedException ignored) {
            } finally {
                pending.finish();
            }
        }}).start();
    }

    private void notifyList(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        m.notifyAppWidgetViewDataChanged(m.getAppWidgetIds(new ComponentName(c, getClass())), R.id.hb_list);
    }

    /** La capsula de lectura se despliega hacia abajo, o se recoge. */
    private void unfold(final Context c) {
        final boolean open = !prefs(c).getBoolean("reading", false);
        prefs(c).edit().putBoolean("reading", open).apply();
        final PendingResult pending = goAsync();
        new Thread(new Runnable() { public void run() {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            float d = c.getResources().getDisplayMetrics().density;
            try {
                if (open) notifyList(c);
                for (int f = 1; f <= 12; f++) {
                    float x = f / 12f, t = x * x * (3 - 2 * x);
                    if (!open) t = 1 - t;
                    for (int id : m.getAppWidgetIds(new ComponentName(c, Spinoff2HubWidget.class))) {
                        int high = Math.max(200, m.getAppWidgetOptions(id)
                            .getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 280)) - 70;
                        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.s2_widget_spinoff2_hub);
                        v.setViewVisibility(R.id.hb_reader, t > 0.04f ? View.VISIBLE : View.GONE);
                        v.setViewPadding(R.id.hb_readwrap, 0, (int) (6 * d), 0, (int) ((1 - t) * high * .85f * d));
                        com.blackbearblan.widgets.Pro.partial(m, id, v);
                    }
                    Thread.sleep(18);
                }
            } catch (InterruptedException ignored) {
            } finally {
                pending.finish();
            }
        }}).start();
    }

    static void frame(Context c, AppWidgetManager m, int id, RemoteViews v, float p) {
        float d = c.getResources().getDisplayMetrics().density;
        Bundle o = m.getAppWidgetOptions(id);
        int width = Math.max(180, o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320));
        v.setViewPadding(R.id.hb_pillwrap, (int) (p * (width - 64) * d), 0, 0, 0);
        v.setViewPadding(R.id.hb_cardwrap, 0, 0, (int) ((72 + (1 - p) * width / 2) * d), 0);
        v.setViewVisibility(R.id.hb_card, p > 0.25f ? View.VISIBLE : View.GONE);
        v.setViewVisibility(R.id.hb_label, p < 0.35f ? View.VISIBLE : View.GONE);
    }

    @Override protected void show(Context c, AppWidgetManager m, int id, News news) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.s2_widget_spinoff2_hub);
        v.setTextViewText(R.id.hb_title, news.title(0));
        v.setTextViewText(R.id.hb_label, news.medium);
        Bitmap photo = news.photo(0);
        if (photo != null) v.setImageViewBitmap(R.id.hb_img, photo);
        frame(c, m, id, v, prefs(c).getBoolean("open", false) ? 1 : 0);
        v.setOnClickPendingIntent(R.id.hb_pill, action(c, TOGGLE, 2));
        v.setOnClickPendingIntent(R.id.hb_card, action(c, READ, 4));
        v.setOnClickPendingIntent(R.id.hb_next, action(c, READ, 4));
        boolean reading = prefs(c).getBoolean("reading", false);
        v.setViewVisibility(R.id.hb_reader, reading ? View.VISIBLE : View.GONE);
        v.setTextViewText(R.id.hb_read_title, news.title(0));
        v.setRemoteAdapter(R.id.hb_list, new Intent(c, HubLector.class)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id).setData(Uri.parse("lector:" + id)));
        v.setOnClickPendingIntent(R.id.hb_read_next, action(c, NEXT, 3));
        v.setOnClickPendingIntent(R.id.hb_read_web, news.open(0));
        prefs(c).edit().putString("link", news.link()).putString("summary", news.summary()).apply();
        com.blackbearblan.widgets.Style.u(m, id, v);
        if (prefs(c).getBoolean("reading", false)) m.notifyAppWidgetViewDataChanged(id, R.id.hb_list);
    }
}

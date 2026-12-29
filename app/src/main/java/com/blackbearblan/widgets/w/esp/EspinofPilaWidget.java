package com.blackbearblan.widgets.w.esp;

import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

/** Baraja de noticias: tocar la tarjeta pasa a la siguiente; "Leer" abre la noticia. */
public class EspinofPilaWidget extends NewsWidget {
    private static final int STEPS = 10;
    private static volatile boolean moving;

    @Override protected void show(Context c, AppWidgetManager m, int id, News news) {
        Style.u(m, id, views(c, m, id, news, stack(news), 0));
    }

    private static final class Stack {
        final Bitmap[] photos = new Bitmap[5];
        final String[] titles = new String[5];
        final String[] counts = new String[5];
    }

    private static Stack stack(News news) {
        Stack s = new Stack();
        int total = news.total();
        for (int i = 0; i < 5; i++) {
            // con pocas noticias no se repiten detras
            if (i > 0 && total < 2) break;
            s.titles[i] = news.title(i % total);
            s.photos[i] = news.photo(i % total);
            s.counts[i] = ((news.index + i) % total + 1) + " / " + total;
        }
        return s;
    }

    private RemoteViews views(Context c, AppWidgetManager m, int id, News news, Stack s, float t) {
        float u = c.getResources().getDisplayMetrics().density;
        Bundle size = m.getAppWidgetOptions(id);
        int wide = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int high = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (wide < 100) wide = 300;
        if (high < 100) high = 180;
        // lo que queda para la baraja, limitado para que la animacion sea ligera
        float w = (wide - 16) * u, h = (high - 16 - 28) * u;
        float shrink = Math.min(1, (t > 0 ? 560f : 800f) / w);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.esp_widget_espinof_pila);
        v.setTextViewText(R.id.txt_epila_cabecera,
            news.medium.toUpperCase(java.util.Locale.getDefault()) + "  \u25be");
        v.setImageViewBitmap(R.id.img_epila_portada, PilaArt.draw(Math.round(w * shrink), Math.round(h * shrink),
            u * shrink, s.photos, s.titles, s.counts, t));
        v.setOnClickPendingIntent(R.id.txt_epila_cabecera, news.choose());
        v.setOnClickPendingIntent(R.id.img_epila_portada, action(c, NEXT, 41));
        v.setOnClickPendingIntent(R.id.txt_epila_leer, news.open(0));
        return v;
    }

    @Override public void onReceive(Context context, Intent intent) {
        if (!NEXT.equals(intent.getAction())) {
            super.onReceive(context, intent);
            return;
        }
        if (moving) return;
        moving = true;
        final Context c = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread() {
            @Override public void run() {
                try {
                    slide(c);
                } catch (Exception e) {
                    android.util.Log.w("Pila", e);
                } finally {
                    moving = false;
                    if (pending != null) pending.finish();
                }
            }
        }.start();
    }

    private void slide(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, getClass()));
        News news = read(c);
        if (news.total() > 1) {
            Stack s = stack(news);
            for (int i = 1; i <= STEPS; i++) {
                // arranca deprisa y frena al llegar
                float x = i / (float) STEPS, t = 1 - (1 - x) * (1 - x);
                for (int id : ids) com.blackbearblan.widgets.Pro.update(m, id, views(c, m, id, news, s, t));
                SystemClock.sleep(16);
            }
        }
        SharedPreferences p = prefs(c);
        p.edit().putInt("index", (news.index + 1) % news.total()).apply();
        News next = read(c);
        for (int id : ids) show(c, m, id, next);
        fetch(c, false);
    }
}

package com.blackbearblan.widgets.w.nyt;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.util.*;

/** Noticias en cristal oscuro, con titular y resumen centrados. */
public class NoticiasWidget extends AppWidgetProvider {
    private static final String TAB = "com.blackbearblan.widgets.w.nyt.TAB";
    private static final String STEP = "com.blackbearblan.widgets.w.nyt.STEP";
    private static final String LOAD = "com.blackbearblan.widgets.w.nyt.LOAD";
    private static final int[] TABS = {R.id.nw_t0, R.id.nw_t1, R.id.nw_t2};
    private static final int[] LINES = {R.id.nw_l0, R.id.nw_l1, R.id.nw_l2};

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) draw(c, m, id);
        int tab = Feed.prefs(c).getInt("tab", 0);
        if (System.currentTimeMillis() - Feed.prefs(c).getLong("at" + tab, 0) > 15 * 60000L) load(c, tab);
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        draw(c, m, id);
    }

    @Override public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        if (TAB.equals(action)) {
            int tab = intent.getIntExtra("n", 0);
            Feed.prefs(c).edit().putInt("tab", tab).putInt("story", 0).apply();
            redraw(c);
            load(c, tab);
        } else if (STEP.equals(action)) {
            int count = Math.max(1, Feed.stored(c, Feed.prefs(c).getInt("tab", 0)).size());
            int story = (Feed.prefs(c).getInt("story", 0) + intent.getIntExtra("n", 1) + count) % count;
            Feed.prefs(c).edit().putInt("story", story).apply();
            redraw(c);
        } else if (LOAD.equals(action)) {
            Feed.prefs(c).edit().putInt("story", 0).apply();
            load(c, Feed.prefs(c).getInt("tab", 0));
        } else super.onReceive(c, intent);
    }

    private void redraw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, NoticiasWidget.class))) draw(c, m, id);
    }

    private boolean loading;

    /** Baja las noticias de la pestana fuera del hilo principal. */
    private void load(final Context context, final int tab) {
        if (loading) return;
        loading = true;
        final Context c = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    Feed.load(c, tab);
                    redraw(c);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    private static PendingIntent send(Context c, int code, String action, int n) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, NoticiasWidget.class).setAction(action).putExtra("n", n),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent web(Context c, int code, String url) {
        return PendingIntent.getActivity(c, code, new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static String ago(long time) {
        if (time == 0) return "";
        long minutes = Math.max(0, (System.currentTimeMillis() - time) / 60000);
        return minutes < 60 ? minutes + " min" : minutes < 1440 ? minutes / 60 + " h" : minutes / 1440 + " d";
    }

    private void draw(Context c, AppWidgetManager m, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.nw_widget);
        float d = Math.min(c.getResources().getDisplayMetrics().density, 2.75f);
        Bundle options = m.getAppWidgetOptions(id);
        int width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (width <= 0) width = 320;
        if (height <= 0) height = 500;
        boolean buttons = height >= 300;
        v.setViewVisibility(R.id.nw_buttons, buttons ? View.VISIBLE : View.GONE);

        int tab = Feed.prefs(c).getInt("tab", 0);
        for (int i = 0; i < 3; i++) {
            v.setTextViewText(TABS[i], com.blackbearblan.widgets.T.t(Feed.TABS[i]));
            boolean dark = com.blackbearblan.widgets.Style.dark(c, NoticiasWidget.class.getName());
            v.setTextColor(TABS[i], com.blackbearblan.widgets.Tinta.c(dark, i == tab ? 0xFFFFFFFF : 0x80FFFFFF));
            v.setInt(LINES[i], "setBackgroundColor", com.blackbearblan.widgets.Tinta.c(dark, i == tab ? 0xFFFFFFFF : 0x40FFFFFF));
            v.setOnClickPendingIntent(TABS[i], send(c, 300 + i, TAB, i));
        }

        List<Feed.Story> all = Feed.stored(c, tab);
        int at = all.isEmpty() ? 0 : Feed.prefs(c).getInt("story", 0) % all.size();
        Feed.Story story = all.isEmpty() ? null : all.get(at);
        String title = story == null ? com.blackbearblan.widgets.T.t("Cargando noticias") : story.title;
        String summary = story == null ? com.blackbearblan.widgets.T.t("Si no aparecen, revisa internet y toca el bot\u00f3n de actualizar.") : story.summary;

        // alto que queda para el texto despues del resto de piezas
        int room = height - 20 - 22 - 29 - 14 - 32 - (buttons ? 92 : 0);
        v.setImageViewBitmap(R.id.nw_text, com.blackbearblan.widgets.Tinta.b(c, NoticiasWidget.class, text(title, summary, (int) ((width - 40) * d), (int) (Math.max(70, room) * d), d)));
        v.setContentDescription(R.id.nw_text, title + ". " + summary);

        int total = all.size();
        v.setTextViewText(R.id.nw_count, total == 0 ? "-" : (at + 1) + "/" + total);
        v.setTextViewText(R.id.nw_age, story == null || story.time == 0 ? "-" : ago(story.time));
        v.setTextViewText(R.id.nw_after, total == 0 ? "-" : (at + 1) % total + 1 + "/" + total);
        v.setOnClickPendingIntent(R.id.nw_prev, send(c, 310, STEP, -1));
        v.setOnClickPendingIntent(R.id.nw_load, send(c, 311, LOAD, 0));
        v.setOnClickPendingIntent(R.id.nw_next, send(c, 312, STEP, 1));
        String link = story == null ? "https://www.nytimes.com" : story.link;
        v.setOnClickPendingIntent(R.id.nw_open, web(c, 320, link));
        v.setOnClickPendingIntent(R.id.nw_text, web(c, 320, link));

        Style.u(m, id, v);
    }

    private static Paint paint(float size, int color, Typeface face) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        p.setTextSize(size);
        p.setColor(color);
        p.setTypeface(face);
        return p;
    }

    /** Titular y resumen centrados; la imagen mide solo lo que ocupa el texto. */
    private static Bitmap text(String title, String summary, int width, int height, float d) {
        Paint head = paint(27 * d, 0xFFFFFFFF, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        Paint body = paint(14.5f * d, 0xDBEBF0F5, Typeface.create("sans-serif", Typeface.NORMAL));
        head.setTextAlign(Paint.Align.CENTER);
        body.setTextAlign(Paint.Align.CENTER);
        float headLine = 32 * d, bodyLine = 20 * d, gap = 8 * d;
        List<String> heads = Lines.wrap(title, ruler(head), width, Math.max(1, Math.min(4, (int) (height / headLine))));
        float used = heads.size() * headLine + gap;
        int fits = Math.min(8, (int) ((height - used) / bodyLine));
        List<String> bodies = fits > 0 ? Lines.wrap(summary, ruler(body), width - 16 * d, fits) : new ArrayList<String>();
        used += bodies.size() * bodyLine;

        Bitmap out = Bitmap.createBitmap(Math.max(1, width), Math.max(1, (int) used), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        float y = 0;
        for (String line : heads) {
            canvas.drawText(line, width / 2f, y + 25 * d, head);
            y += headLine;
        }
        y += gap;
        for (String line : bodies) {
            canvas.drawText(line, width / 2f, y + 15 * d, body);
            y += bodyLine;
        }
        return out;
    }

    private static Lines.Ruler ruler(final Paint p) {
        return new Lines.Ruler() {
            public float width(String s) { return p.measureText(s); }
        };
    }
}

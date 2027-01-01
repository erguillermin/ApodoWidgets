package com.blackbearblan.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import java.io.*;
import java.util.*;
import org.json.*;

/** Noticias del medio que se elija, compartido por todos los widgets de noticias. */
public abstract class NewsWidget extends AppWidgetProvider {
    protected static final String NEXT = "com.blackbearblan.widgets.NEXT";
    protected static final String REFRESH = "com.blackbearblan.widgets.REFRESH";
    private static final int COUNT = 5;

    protected abstract void show(Context c, AppWidgetManager m, int id, News news);

    /** Lo que hay que pintar. */
    protected static final class News {
        public String medium;
        public int index;
        final List<String[]> items = new ArrayList<String[]>();
        private Context c;
        private Class<?> owner;

        public int total() { return Math.max(1, items.size()); }
        public String count() { return (index + 1) + " / " + total(); }

        public String title(int offset) {
            if (offset >= items.size()) return offset == 0 ? com.blackbearblan.widgets.T.t("Cargando ") + medium + "..." : "";
            return items.get((index + offset) % items.size())[0];
        }

        public Bitmap photo(int offset) {
            if (offset >= items.size()) return null;
            return BitmapFactory.decodeFile(picture(c, owner, items.get((index + offset) % items.size())[1]).getPath());
        }

        /** Abre la noticia; mientras no haya ninguna, abre la eleccion de medio. */
        public PendingIntent open(int offset) {
            if (offset >= items.size()) return choose();
            String link = items.get((index + offset) % items.size())[1];
            return PendingIntent.getActivity(c, link.hashCode(), new Intent(Intent.ACTION_VIEW, Uri.parse(link)),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        }

        public String link() { return items.isEmpty() ? "" : items.get(index)[1]; }
        public String summary() { return items.isEmpty() ? "" : items.get(index)[3]; }

        public PendingIntent choose() {
            return PendingIntent.getActivity(c, owner.getName().hashCode(), new Intent(c, MediosActivity.class)
                    .setData(Uri.parse("medio:" + owner.getName())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        }
    }

    static SharedPreferences prefs(Context c, Class<?> owner) {
        return c.getSharedPreferences("news_" + owner.getSimpleName(), 0);
    }

    static String medium(Context c, Class<?> owner) { return prefs(c, owner).getString("name", T.en() ? "BBC News" : "Espinof"); }

    private static String feed(Context c, Class<?> owner) {
        return prefs(c, owner).getString("feed", T.en() ? "https://feeds.bbci.co.uk/news/rss.xml" : "https://www.espinof.com/index.xml");
    }

    protected SharedPreferences prefs(Context c) { return prefs(c, getClass()); }

    private static File picture(Context c, Class<?> owner, String link) {
        return new File(c.getCacheDir(), "news_" + owner.getSimpleName() + "_" + link.hashCode() + ".jpg");
    }

    protected PendingIntent action(Context c, String name, int code) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, getClass()).setAction(name),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override public void onReceive(Context c, Intent i) {
        String what = i.getAction();
        if (NEXT.equals(what)) {
            SharedPreferences p = prefs(c);
            p.edit().putInt("index", (p.getInt("index", 0) + 1) % COUNT).apply();
            draw(c);
            load(c, false);
        } else if (REFRESH.equals(what)) {
            load(c, true);
        } else super.onReceive(c, i);
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        draw(c);
        load(c, false);
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { draw(c); }

    protected News read(Context c) {
        News news = new News();
        news.c = c;
        news.owner = getClass();
        news.medium = medium(c, getClass());
        try {
            JSONArray saved = new JSONArray(prefs(c).getString("items", "[]"));
            for (int i = 0; i < saved.length(); i++) {
                JSONArray one = saved.getJSONArray(i);
                news.items.add(new String[] {one.getString(0), one.getString(1), one.optString(2), one.optString(3)});
            }
        } catch (JSONException ignored) {}
        news.index = news.items.isEmpty() ? 0 : prefs(c).getInt("index", 0) % news.items.size();
        return news;
    }

    private void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, getClass()));
        if (ids.length == 0) return;
        News news = read(c);
        for (int id : ids) show(c, m, id, news);
    }

    private void load(Context context, final boolean force) {
        final Context c = context.getApplicationContext();
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    fetch(c, force);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    protected void fetch(Context c, boolean force) {
        SharedPreferences p = prefs(c);
        String feed = feed(c, getClass());
        if (force || !feed.equals(p.getString("loaded", "")) || System.currentTimeMillis() - p.getLong("at", 0) > 15 * 60000L) {
            try {
                List<String[]> found = Rss.parse(Medios.text(feed), COUNT);
                if (!found.isEmpty()) {
                    JSONArray save = new JSONArray();
                    for (String[] one : found) save.put(new JSONArray(Arrays.asList(one)));
                    // si mientras tanto se ha elegido otro medio, estas noticias ya no valen
                    if (!feed.equals(feed(c, getClass()))) return;
                    p.edit().putString("items", save.toString()).putString("loaded", feed)
                        .putLong("at", System.currentTimeMillis()).apply();
                    draw(c);
                }
            } catch (Exception e) {
                android.util.Log.w("NewsWidget", e);
            }
        }
        // las fotos que se ven ahora y la siguiente
        News news = read(c);
        boolean added = false;
        Set<String> keep = new HashSet<String>();
        for (String[] one : news.items) keep.add(picture(c, getClass(), one[1]).getName());
        File[] old = c.getCacheDir().listFiles();
        if (old != null)
            for (File file : old)
                if (file.getName().startsWith("news_" + getClass().getSimpleName() + "_") && !keep.contains(file.getName())) file.delete();
        for (int offset : new int[] {0, 1, 2, 3, 4}) {
            if (news.items.isEmpty()) break;
            String[] one = news.items.get((news.index + offset) % news.items.size());
            File file = picture(c, getClass(), one[1]);
            if (file.exists()) continue;
            try {
                String image = one[2];
                if (image.isEmpty()) image = preview(Medios.text(one[1]));
                if (image.isEmpty()) continue;
                save(Medios.bytes(new java.net.URL(new java.net.URL(one[1]), image).toString()), file);
                added = true;
            } catch (Exception e) {
                android.util.Log.w("NewsWidget", e);
            }
        }
        if (added) draw(c);
    }

    /** La foto que la propia pagina ofrece para compartir. */
    private static String preview(String page) {
        java.util.regex.Matcher meta = java.util.regex.Pattern.compile("<meta\\b[^>]*(?:og:image|twitter:image)[\"'][^>]*>").matcher(page);
        while (meta.find()) {
            java.util.regex.Matcher content = java.util.regex.Pattern.compile("content=[\"']([^\"']+)[\"']").matcher(meta.group());
            if (content.find()) return Rss.entities(content.group(1));
        }
        return "";
    }

    private static void save(byte[] data, File file) throws IOException {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, o);
        o.inSampleSize = Math.max(1, o.outWidth / 600);
        o.inJustDecodeBounds = false;
        Bitmap b = BitmapFactory.decodeByteArray(data, 0, data.length, o);
        if (b == null) return;
        FileOutputStream f = new FileOutputStream(file);
        b.compress(Bitmap.CompressFormat.JPEG, 85, f);
        f.close();
    }
}

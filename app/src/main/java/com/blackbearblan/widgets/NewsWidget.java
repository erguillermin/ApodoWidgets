package com.blackbearblan.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.blackbearblan.widgets.R;
import java.io.*;
import java.net.*;
import java.util.regex.*;

/** Noticias de Espinof con su imagen. */
public abstract class NewsWidget extends AppWidgetProvider {
    protected static final String NEXT = "com.blackbearblan.widgets.NEXT";

    protected abstract void show(Context c, AppWidgetManager m, int id, String title, String link, Bitmap photo, String count);

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (NEXT.equals(i.getAction())) {
            SharedPreferences p = prefs(c);
            p.edit().putInt("index", (p.getInt("index", 0) + 1) % 5).apply();
            load(c);
        }
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { load(c); }

    protected SharedPreferences prefs(Context c) { return c.getSharedPreferences("news_" + getClass().getSimpleName(), 0); }

    protected PendingIntent action(Context c, String name, int code) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, getClass()).setAction(name),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    protected static PendingIntent web(Context c, String link) {
        return PendingIntent.getActivity(c, link.hashCode(), new Intent(Intent.ACTION_VIEW, Uri.parse(link)),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    protected void load(final Context c) {
        final PendingResult pending = goAsync();
        new Thread(new Runnable() { public void run() {
            try {
                AppWidgetManager m = AppWidgetManager.getInstance(c);
                SharedPreferences p = prefs(c);
                int index = p.getInt("index", 0);
                String title = p.getString("t" + index, "Cargando noticias...");
                String link = p.getString("l" + index, "https://www.espinof.com/");
                File file = new File(c.getCacheDir(), getClass().getSimpleName() + index + ".jpg");
                try {
                    String xml = new String(bytes("https://www.espinof.com/index.xml"), "UTF-8");
                    Matcher items = Pattern.compile("<(item|entry)[ >].*?</\\1>", Pattern.DOTALL).matcher(xml);
                    for (int n = 0; n <= index; n++) if (!items.find()) throw new IOException("sin noticias");
                    String item = items.group();
                    title = clean(find(item, "<title[^>]*>(.*?)</title>"));
                    String url = find(item, "<link[^>]*href=\"([^\"]+)\"");
                    if (url == null) url = clean(find(item, "<link[^>]*>(.*?)</link>"));
                    boolean changed = !url.equals(link) || !file.exists();
                    link = url;
                    p.edit().putString("t" + index, title).putString("l" + index, link).apply();
                    if (changed) {
                        file.delete();
                        String img = find(new String(bytes(link), "UTF-8"), "property=\"og:image\"[^>]*content=\"([^\"]+)\"");
                        if (img == null) img = find(item.replace("&lt;", "<").replace("&quot;", "\""), "<img[^>]*src=\"([^\"]+)\"");
                        if (img != null) save(bytes(img.replace("&amp;", "&")), file);
                    }
                } catch (Exception e) {
                    android.util.Log.w("NewsWidget", e);
                }
                Bitmap photo = BitmapFactory.decodeFile(file.getPath());
                for (int id : m.getAppWidgetIds(new ComponentName(c, NewsWidget.this.getClass())))
                    show(c, m, id, title, link, photo, (index + 1) + " / 5");
            } finally {
                pending.finish();
            }
        }}).start();
    }

    private static String find(String text, String regex) {
        Matcher m = Pattern.compile(regex, Pattern.DOTALL).matcher(text);
        return m.find() ? m.group(1) : null;
    }

    private static String clean(String s) {
        if (s == null) return "";
        return s.replace("<![CDATA[", "").replace("]]>", "").replace("&quot;", "\"").replace("&#39;", "'").replace("&amp;", "&").trim();
    }

    private static byte[] bytes(String url) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(url)).openConnection();
        h.setConnectTimeout(2500);
        h.setReadTimeout(3000);
        h.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) Chrome/131 Mobile");
        InputStream in = h.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        in.close();
        return out.toByteArray();
    }

    private static void save(byte[] data, File file) throws IOException {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, o);
        o.inSampleSize = Math.max(1, o.outWidth / 480);
        o.inJustDecodeBounds = false;
        Bitmap b = BitmapFactory.decodeByteArray(data, 0, data.length, o);
        if (b == null) return;
        FileOutputStream f = new FileOutputStream(file);
        b.compress(Bitmap.CompressFormat.JPEG, 85, f);
        f.close();
    }
}

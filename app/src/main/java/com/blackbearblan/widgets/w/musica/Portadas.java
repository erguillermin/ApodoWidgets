package com.blackbearblan.widgets.w.musica;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** La caratula de cada cancion de la lista: la que de el reproductor o, si no, la de Deezer. */
final class Portadas {
    private Portadas() {}

    private static final int SIDE = 220;
    private static final Map<String, Bitmap> ready = new ConcurrentHashMap<String, Bitmap>();
    private static final Set<String> asked = new HashSet<String>();
    private static final ExecutorService queue = Executors.newFixedThreadPool(3);
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static Context app;

    /** A quien avisar cuando llegan caratulas nuevas (la pantalla abierta). */
    static volatile Runnable arrived;

    private static final Runnable tell = new Runnable() {
        public void run() {
            Runnable r = arrived;
            if (r != null) r.run();
            if (app != null) BibliotecaWidget.redraw(app);
        }
    };

    static Bitmap of(Context context, final Coleccion.Item it) {
        final Context c = context.getApplicationContext();
        app = c;
        final String key = Integer.toHexString((Online.plain(it.artist) + "|" + Online.plain(it.title)).hashCode());
        Bitmap b = ready.get(key);
        if (b != null) return b;
        if (it.icon != null) return keep(key, it.icon);
        File dir = new File(c.getFilesDir(), "lista");
        dir.mkdirs();
        final File file = new File(dir, key + ".jpg");
        b = BitmapFactory.decodeFile(file.getPath());
        if (b != null) return keep(key, b);
        final String picture = it.picture, artist = it.artist, title = it.title;
        synchronized (asked) {
            if (!asked.add(key)) return Art.placeholder();
        }
        queue.execute(new Runnable() {
            public void run() {
                try {
                    Bitmap found = null;
                    if (picture.startsWith("content:")) try (InputStream in = c.getContentResolver().openInputStream(Uri.parse(picture))) {
                        found = BitmapFactory.decodeStream(in);
                    } catch (Exception ignored) {}
                    if (found == null && Online.enabled(c)) {
                        String from = picture.startsWith("https://") ? picture : search(artist, title);
                        if (from != null) {
                            byte[] image = get(from);
                            found = BitmapFactory.decodeByteArray(image, 0, image.length);
                        }
                    }
                    if (found == null) return;
                    found = keep(key, found);
                    try (FileOutputStream out = new FileOutputStream(file)) {
                        found.compress(Bitmap.CompressFormat.JPEG, 88, out);
                    }
                    // varias de golpe se pintan juntas
                    main.removeCallbacks(tell);
                    main.postDelayed(tell, 600);
                } catch (Exception e) {
                    android.util.Log.w("Portadas", e);
                    synchronized (asked) { asked.remove(key); }
                }
            }
        });
        return Art.placeholder();
    }

    private static Bitmap keep(String key, Bitmap b) {
        if (android.os.Build.VERSION.SDK_INT >= 26 && b.getConfig() == Bitmap.Config.HARDWARE) b = b.copy(Bitmap.Config.ARGB_8888, false);
        float k = SIDE / (float) Math.max(b.getWidth(), b.getHeight());
        if (k < 1) b = Bitmap.createScaledBitmap(b, Math.max(1, Math.round(b.getWidth() * k)), Math.max(1, Math.round(b.getHeight() * k)), true);
        if (ready.size() > 320) ready.clear();
        ready.put(key, b);
        return b;
    }

    private static String search(String artist, String title) throws Exception {
        String main = artist.split("(?i)\\s*(,|;| feat\\.? | ft\\.? )")[0].trim();
        String q = (main.isEmpty() ? "" : "artist:\"" + main.replace("\"", " ") + "\" ") + "track:\"" + title.replace("\"", " ") + "\"";
        JSONArray all = new JSONObject(new String(get("https://api.deezer.com/search?limit=1&q=" + Uri.encode(q)), "UTF-8"))
            .optJSONArray("data");
        if (all == null || all.length() == 0) return null;
        String cover = all.getJSONObject(0).getJSONObject("album").optString("cover_medium");
        return cover.startsWith("https://") ? cover : null;
    }

    private static byte[] get(String address) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(address).openConnection();
        h.setConnectTimeout(8000);
        h.setReadTimeout(12000);
        h.setRequestProperty("User-Agent", "Newidget/1.0 (https://github.com/erguillermin/ApodoWidgets)");
        try {
            if (h.getResponseCode() != 200) throw new java.io.IOException("HTTP " + h.getResponseCode());
            try (InputStream in = h.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] part = new byte[16384];
                for (int n; (n = in.read(part)) > 0 && out.size() < 3000000; ) out.write(part, 0, n);
                return out.toByteArray();
            }
        } finally {
            h.disconnect();
        }
    }
}

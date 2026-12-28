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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** La foto del artista, del buscador publico de Deezer. Solo se manda el nombre del artista. */
final class Foto {
    private Foto() {}

    private static final Map<String, Bitmap> ready = new HashMap<String, Bitmap>();
    private static final Set<String> asked = new HashSet<String>();

    /** La foto si ya esta; si no, null, y la pide para luego (avisa al llegar). */
    static synchronized Bitmap of(Context context, String artist, final Runnable arrived) {
        final Context c = context.getApplicationContext();
        final String main = artist.split("(?i)\\s*(,|;| feat\\.? | ft\\.? )")[0].trim();
        final String key = Online.plain(main);
        if (key.isEmpty() || artist.equals("<unknown>")) return null;
        Bitmap b = ready.get(key);
        if (b != null) return b;
        final File file = new File(c.getFilesDir(), "artista_" + key + ".jpg");
        b = BitmapFactory.decodeFile(file.getPath());
        if (b != null) {
            if (ready.size() > 8) ready.clear();
            ready.put(key, b);
            return b;
        }
        if (!Online.enabled(c) || !asked.add(key)) return null;
        new Thread() {
            @Override public void run() {
                try {
                    byte[] json = get("https://api.deezer.com/search/artist?limit=5&q=" + Uri.encode(main));
                    JSONArray all = new JSONObject(new String(json, "UTF-8")).getJSONArray("data");
                    for (int i = 0; i < all.length(); i++) {
                        JSONObject o = all.getJSONObject(i);
                        String picture = o.optString("picture_xl");
                        // tiene que llamarse igual; "/artist//" es la silueta de quien no tiene foto
                        if (!Online.plain(o.optString("name")).equals(key) || !picture.startsWith("https://")
                                || picture.contains("/artist//")) continue;
                        byte[] image = get(picture);
                        if (BitmapFactory.decodeByteArray(image, 0, image.length) == null) break;
                        try (FileOutputStream out = new FileOutputStream(file)) {
                            out.write(image);
                        }
                        new Handler(Looper.getMainLooper()).post(arrived);
                        break;
                    }
                } catch (Exception e) {
                    android.util.Log.w("Foto", e);
                    synchronized (Foto.class) { asked.remove(key); }     // fallo la red: se reintenta
                }
            }
        }.start();
        return null;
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
                for (int n; (n = in.read(part)) > 0 && out.size() < 4000000; ) out.write(part, 0, n);
                return out.toByteArray();
            }
        } finally {
            h.disconnect();
        }
    }
}

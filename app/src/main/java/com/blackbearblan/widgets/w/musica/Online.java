package com.blackbearblan.widgets.w.musica;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Busca las caratulas de los discos de un artista en MusicBrainz y Cover Art Archive (abiertos y sin clave).
 * Solo se manda el nombre del artista. Vale para cualquier reproductor.
 */
final class Online {
    private Online() {}

    private static final String AGENT = "Newidget/1.0 (https://github.com/erguillermin/ApodoWidgets)";
    private static final ExecutorService queue = Executors.newSingleThreadExecutor();
    private static final Set<String> running = new HashSet<String>();
    private static long last;
    static volatile String status = "";   // se ensena en la pantalla, para saber que pasa

    static boolean enabled(Context c) { return c.getSharedPreferences("vinil", 0).getBoolean("internet", true); }

    /** Para comparar nombres: sin ano delante, sin parentesis y solo letras y numeros. */
    static String plain(String s) {
        return s.toLowerCase().replaceAll("^\\s*(19|20)\\d\\d\\s*[-_.]\\s*", "").replaceAll("[\\(\\[].*?[\\)\\]]", "")
            .replaceAll("[^\\p{L}\\p{N}]", "");
    }

    /** Baja en segundo plano los discos del artista; avisa en ese mismo hilo cada vez que llega uno. */
    static void fetch(Context context, final String artist, final String player, final Runnable arrived) {
        final Context c = context.getApplicationContext();
        if (!enabled(c) || artist.trim().isEmpty() || artist.equals("<unknown>")) return;
        final String key = "visto:" + plain(artist);
        synchronized (running) {
            long seen = c.getSharedPreferences("vinil", 0).getLong(key, 0);
            // una vez por artista; si fallo la red se reintenta la proxima vez
            if (System.currentTimeMillis() - seen < 30L * 86400000 || !running.add(key)) return;
        }
        queue.execute(new Runnable() {
            public void run() {
                try {
                    status = (com.blackbearblan.widgets.T.en() ? "Looking for albums by " : "Buscando discos de ") + artist + "\u2026";
                    // "Uno, Otro" o "Uno feat. Otro": si no sale nada, se prueba con el primero
                    String main = artist.split("(?i)\\s*(,|;| feat\\.? | ft\\.? )")[0].trim();
                    int found = albums(c, artist, artist, player, arrived);
                    if (found == 0 && !main.equals(artist)) found = albums(c, main, artist, player, arrived);
                    if (found > 0) c.getSharedPreferences("vinil", 0).edit().putLong(key, System.currentTimeMillis()).apply();
                    status = found > 0 ? "" : com.blackbearblan.widgets.T.en() ? "No covers for " + artist + " in the catalogue" : "No hay portadas de " + artist + " en el cat\u00e1logo";
                } catch (Exception e) {
                    android.util.Log.w("Online", e);
                    status = (com.blackbearblan.widgets.T.en() ? "Covers: connection failed (" : "Car\u00e1tulas: fallo de conexi\u00f3n (") + e.getClass().getSimpleName() + " " + e.getMessage() + ")";
                } finally {
                    synchronized (running) { running.remove(key); }
                    if (arrived != null) arrived.run();
                }
            }
        });
    }

    private static int albums(Context c, String artist, String as, String player, Runnable arrived) throws Exception {
        String query = "artist:\"" + artist.replace("\\", " ").replace("\"", " ") + "\" AND primarytype:album";
        byte[] json = get("https://musicbrainz.org/ws/2/release-group?fmt=json&limit=40&query=" + Uri.encode(query));
        if (json == null) throw new IOException("sin respuesta");
        JSONArray all = new JSONObject(new String(json, "UTF-8")).getJSONArray("release-groups");
        Set<String> done = new HashSet<String>();
        int failed = 0;
        IOException why = null;
        for (int i = 0; i < all.length() && done.size() < 12 && failed < 4; i++) {
            JSONObject o = all.getJSONObject(i);
            JSONArray credit = o.optJSONArray("artist-credit");
            if (credit == null || !plain(credit.getJSONObject(0).optString("name")).equals(plain(artist))) continue;
            String title = o.getString("title");
            if (done.contains(plain(title))) continue;
            byte[] image;
            try {
                image = get("https://coverartarchive.org/release-group/" + o.getString("id") + "/front-500");
            } catch (IOException e) {
                failed++;                           // una portada que falla no corta las demas
                why = e;
                continue;
            }
            if (image == null) continue;            // ese disco no tiene portada subida
            Bitmap art = BitmapFactory.decodeByteArray(image, 0, image.length);
            if (art == null) continue;
            done.add(plain(title));
            Coleccion.add(c, as, title, player, art);
            if (arrived != null) arrived.run();
        }
        if (done.isEmpty() && why != null) throw why;
        return done.size();
    }

    /** null si no existe; sigue los saltos a otros servidores, siempre por https. */
    private static byte[] get(String address) throws IOException {
        for (int hop = 0; hop < 5; hop++) {
            // MusicBrainz pide como mucho una consulta por segundo
            long wait = last + 1100 - System.currentTimeMillis();
            if (address.contains("musicbrainz.org") && wait > 0) try { Thread.sleep(wait); } catch (InterruptedException ignored) {}
            if (address.contains("musicbrainz.org")) last = System.currentTimeMillis();
            HttpURLConnection http = (HttpURLConnection) new URL(address).openConnection();
            http.setConnectTimeout(10000);
            http.setReadTimeout(15000);
            http.setInstanceFollowRedirects(false);
            http.setRequestProperty("User-Agent", AGENT);
            try {
                int code = http.getResponseCode();
                if (code >= 300 && code < 400) {
                    String next = http.getHeaderField("Location");
                    if (next == null) return null;
                    address = new URL(new URL(address), next).toString().replaceFirst("^http:", "https:");
                    continue;
                }
                if (code == 404 || code == 400) return null;
                if (code != 200) throw new IOException("respuesta " + code);
                try (InputStream in = http.getInputStream()) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] part = new byte[16384];
                    for (int n; (n = in.read(part)) > 0; ) {
                        out.write(part, 0, n);
                        if (out.size() > 8000000) return null;
                    }
                    return out.toByteArray();
                }
            } finally {
                http.disconnect();
            }
        }
        return null;
    }
}

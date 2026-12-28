package com.blackbearblan.widgets.w.musica;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import com.blackbearblan.widgets.T;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** La letra de la cancion, de LRCLIB (base de datos abierta, hecha por sus usuarios). */
final class Letra {
    final List<String> lines = new ArrayList<String>();
    final List<Long> times = new ArrayList<Long>();      // vacia si no va sincronizada
    String status = "";

    private static final Map<String, Letra> known = new HashMap<String, Letra>();
    private static final Pattern STAMP = Pattern.compile("^\\[(\\d+):(\\d+(?:\\.\\d+)?)\\]\\s*(.*)$");

    /** La linea que toca en ese momento, o -1. */
    int at(long position) {
        int found = -1;
        for (int i = 0; i < times.size() && times.get(i) <= position + 200; i++) found = i;
        return found;
    }

    /** Devuelve al momento lo que haya y avisa cuando llegue el resto. */
    static Letra of(Context c, final Now now, final Runnable arrived) {
        if (now.title.isEmpty()) return message(T.en() ? "Play a song to see its lyrics" : "Pon una canci\u00f3n para ver su letra");
        if (!Online.enabled(c)) return message(T.en() ? "Internet search is turned off" : "La b\u00fasqueda en internet est\u00e1 apagada");
        final String key = now.artist + "|" + now.title;
        synchronized (known) {
            Letra l = known.get(key);
            if (l != null) return l;
            if (known.size() > 30) known.clear();
            known.put(key, message(T.en() ? "Looking for the lyrics\u2026" : "Buscando la letra\u2026"));
        }
        final String title = now.title, artist = now.artist, album = now.album;
        final long seconds = now.duration / 1000;
        new Thread() {
            @Override public void run() {
                final Letra l = fetch(title, artist, album, seconds);
                synchronized (known) {
                    known.put(key, l);
                }
                new Handler(Looper.getMainLooper()).post(arrived);
            }
        }.start();
        synchronized (known) {
            return known.get(key);
        }
    }

    /** Para volver a intentarlo tras un fallo de conexion. */
    static void retry(Now now) {
        synchronized (known) {
            Letra l = known.get(now.artist + "|" + now.title);
            if (l != null && l.lines.isEmpty()) known.remove(now.artist + "|" + now.title);
        }
    }

    // siempre el mismo objeto para el mismo aviso: la pantalla solo se rehace si cambia
    private static final Map<String, Letra> messages = new java.util.concurrent.ConcurrentHashMap<String, Letra>();

    private static Letra message(String text) {
        Letra l = messages.get(text);
        if (l == null) {
            l = new Letra();
            l.status = text;
            messages.put(text, l);
        }
        return l;
    }

    private static String clean(String title) {
        // fuera los anadidos tipo "(Remastered)" o "- Radio Edit"
        return title.replaceAll("\\s*[\\(\\[].*?[\\)\\]]", "").replaceAll("\\s+-\\s+.*$", "").trim();
    }

    private static Letra fetch(String title, String artist, String album, long seconds) {
        String none = T.en() ? "No lyrics found for this song" : "No hay letra de esta canci\u00f3n";
        try {
            Uri.Builder exact = Uri.parse("https://lrclib.net/api/get").buildUpon()
                .appendQueryParameter("track_name", title).appendQueryParameter("artist_name", artist);
            if (!album.isEmpty()) exact.appendQueryParameter("album_name", album);
            if (seconds > 0) exact.appendQueryParameter("duration", String.valueOf(seconds));
            String body = download(exact.toString());
            JSONObject found = body == null ? null : new JSONObject(body);
            if (found == null || text(found, "syncedLyrics").isEmpty() && text(found, "plainLyrics").isEmpty()) {
                body = download(Uri.parse("https://lrclib.net/api/search").buildUpon()
                    .appendQueryParameter("track_name", clean(title))
                    .appendQueryParameter("artist_name", artist.split("(?i)\\s*(,|;| feat\\.? | ft\\.? )")[0]).toString());
                if (body != null) {
                    JSONArray all = new JSONArray(body);
                    for (int i = 0; i < all.length(); i++) {
                        JSONObject o = all.getJSONObject(i);
                        if (!text(o, "syncedLyrics").isEmpty() && (seconds == 0 || Math.abs(o.optDouble("duration") - seconds) < 4)) {
                            found = o;
                            break;
                        }
                        if (found == null && !text(o, "plainLyrics").isEmpty()) found = o;
                    }
                }
            }
            if (found == null) return message(none);
            Letra l = new Letra();
            for (String row : text(found, "syncedLyrics").split("\n")) {
                Matcher m = STAMP.matcher(row.trim());
                if (!m.matches()) continue;
                l.times.add(Long.parseLong(m.group(1)) * 60000 + Math.round(Double.parseDouble(m.group(2)) * 1000));
                l.lines.add(m.group(3));
            }
            if (l.lines.isEmpty())
                for (String row : text(found, "plainLyrics").split("\n")) l.lines.add(row);
            if (l.lines.size() == 1 && l.lines.get(0).isEmpty()) l.lines.clear();
            if (l.lines.isEmpty()) l.status = found.optBoolean("instrumental")
                ? (T.en() ? "Instrumental" : "Es instrumental") : none;
            return l;
        } catch (Exception e) {
            android.util.Log.w("Letra", e);
            return message(T.en() ? "Could not get the lyrics. Check your internet" : "No se pudo traer la letra. Revisa internet");
        }
    }

    private static String text(JSONObject o, String key) { return o.isNull(key) ? "" : o.optString(key); }

    /** null si no existe. */
    private static String download(String url) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setConnectTimeout(8000);
        h.setReadTimeout(12000);
        h.setRequestProperty("User-Agent", "Newidget/1.0 (https://github.com/erguillermin/ApodoWidgets)");
        try {
            if (h.getResponseCode() == 404) return null;
            if (h.getResponseCode() != 200) throw new java.io.IOException("HTTP " + h.getResponseCode());
            try (InputStream in = h.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) > 0 && out.size() < 600000; ) out.write(buffer, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            h.disconnect();
        }
    }
}

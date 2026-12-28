package com.blackbearblan.widgets.w.musica;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Las caratulas: las de la musica del movil y las de lo que se ha ido escuchando. */
final class Coleccion {
    private Coleccion() {}

    static final class Item {
        String title = "", artist = "", album = "", app = "", file = "";
        Uri uri;            // solo la musica guardada en el movil
        long albumId;
        // de la lista del reproductor o de favoritas: su caratula se busca aparte
        boolean remote;
        long queue = -1;
        Bitmap icon;
        String picture = "";

        VinilArt.Song song(Context c) {
            VinilArt.Song s = new VinilArt.Song();
            s.title = title;
            s.artist = artist;
            s.album = album;
            s.art = art(c);
            return s;
        }

        private Bitmap art(Context c) {
            if (remote) return Portadas.of(c, this);
            String key = uri != null ? "local" + albumId : file;
            String online = name(artist, album, title);
            Bitmap b = loaded.get(key);
            if (b != null) return b;
            try {
                if (uri == null) b = BitmapFactory.decodeFile(new File(dir(c), file).getPath());
                else if (Build.VERSION.SDK_INT >= 29)
                    b = c.getContentResolver().loadThumbnail(uri, new android.util.Size(500, 500), null);
                else try (InputStream in = c.getContentResolver().openInputStream(
                        ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId))) {
                    b = BitmapFactory.decodeStream(in);
                }
            } catch (Exception ignored) {}
            // si el archivo no trae portada, la que se haya bajado de internet
            if (b == null && uri != null) b = BitmapFactory.decodeFile(new File(dir(c), online).getPath());
            if (loaded.size() > 60) loaded.clear();
            if (b == null) return Art.placeholder();
            loaded.put(key, b);
            return b;
        }
    }

    private static final Map<String, Bitmap> loaded = new java.util.concurrent.ConcurrentHashMap<String, Bitmap>();

    private static File dir(Context c) {
        File d = new File(c.getFilesDir(), "caratulas");
        d.mkdirs();
        return d;
    }

    private static JSONArray history(Context c) {
        try {
            return new JSONArray(c.getSharedPreferences("vinil", 0).getString("historia", "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private static String name(String artist, String album, String title) {
        return Integer.toHexString((Online.plain(artist) + "|" + Online.plain(album.isEmpty() ? title : album)).hashCode()) + ".png";
    }

    /** Apunta la caratula de lo que suena (una por disco). */
    static synchronized void remember(Context c, Now now) {
        // la musica del movil ya sale desde sus propios archivos
        if (now.title.isEmpty() || now.art == null || now.app.equals(c.getPackageName())) return;
        store(c, now.artist, now.album, now.title, now.app, now.art, true);
    }

    /** Un disco bajado de internet: va al final y no pisa lo ya escuchado. */
    static synchronized void add(Context c, String artist, String album, String app, Bitmap art) {
        store(c, artist, album, album, app, art, false);
    }

    private static void store(Context c, String artist, String album, String title, String app, Bitmap art, boolean first) {
        try {
            String file = name(artist, album, title);
            JSONArray old = history(c), all = new JSONArray();
            boolean there = false;
            for (int i = 0; i < old.length(); i++) there |= old.getJSONObject(i).getString("file").equals(file);
            if (there && !first) return;
            try (OutputStream out = new FileOutputStream(new File(dir(c), file))) {
                art.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            JSONObject mine = new JSONObject().put("title", title).put("artist", artist).put("album", album)
                .put("app", app).put("file", file);
            if (first) all.put(mine);
            for (int i = 0; i < old.length(); i++) {
                JSONObject o = old.getJSONObject(i);
                if (o.getString("file").equals(file)) continue;
                if (all.length() < 300) all.put(o);
                else new File(dir(c), o.getString("file")).delete();
            }
            if (!first && all.length() < 300) all.put(mine);
            loaded.remove(file);
            c.getSharedPreferences("vinil", 0).edit().putString("historia", all.toString()).apply();
        } catch (Exception e) {
            android.util.Log.w("Coleccion", e);
        }
    }

    /** La papelera: quita de la coleccion la caratula de esta cancion. */
    static synchronized void forget(Context c, String artist, String album, String title) {
        String file = name(artist, album, title);
        try {
            JSONArray old = history(c), all = new JSONArray();
            for (int i = 0; i < old.length(); i++)
                if (!old.getJSONObject(i).getString("file").equals(file)) all.put(old.getJSONObject(i));
            new File(dir(c), file).delete();
            loaded.remove(file);
            c.getSharedPreferences("vinil", 0).edit().putString("historia", all.toString()).apply();
        } catch (Exception ignored) {}
    }

    /** Primero lo escuchado (lo mas reciente delante) y luego el resto del movil. Fuera del hilo principal. */
    static List<List<Item>> artists(Context c) {
        Map<String, List<Item>> by = new TreeMap<String, List<Item>>(String.CASE_INSENSITIVE_ORDER);
        final List<String> recent = new ArrayList<String>();
        JSONArray past = history(c);
        for (int i = 0; i < past.length(); i++) {
            JSONObject o = past.optJSONObject(i);
            if (o == null) continue;
            Item it = new Item();
            it.title = o.optString("title");
            it.artist = o.optString("artist");
            it.album = o.optString("album");
            it.app = o.optString("app");
            it.file = o.optString("file");
            add(by, it);
            if (!recent.contains(it.artist.toLowerCase())) recent.add(it.artist.toLowerCase());
        }
        String[] columns = {MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM, MediaStore.Audio.Media.ALBUM_ID};
        // sin permiso la consulta falla o viene vacia: se queda solo lo escuchado
        try (Cursor q = c.getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, columns,
                MediaStore.Audio.Media.IS_MUSIC + " != 0", null, MediaStore.Audio.Media.ALBUM)) {
            int albums = 0;
            java.util.Set<Long> seen = new java.util.HashSet<Long>();
            while (q != null && q.moveToNext() && albums < 400) {
                long album = q.getLong(4);
                // audios sueltos sin artista (notas de voz, tonos): fuera
                if (String.valueOf(q.getString(2)).startsWith("<") || !seen.add(album)) continue;
                albums++;
                Item it = new Item();
                it.uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, q.getLong(0));
                it.title = String.valueOf(q.getString(1));
                it.artist = String.valueOf(q.getString(2));
                it.album = String.valueOf(q.getString(3));
                it.albumId = album;
                List<Item> same = by.get(it.artist);
                if (same != null) for (int i = same.size() - 1; i >= 0; i--)
                    if (same.get(i).uri == null && Online.plain(same.get(i).album).equals(Online.plain(it.album))) same.remove(i);
                add(by, it);
            }
        } catch (Exception ignored) {}
        List<List<Item>> all = new ArrayList<List<Item>>();
        for (String who : recent) if (by.containsKey(who)) all.add(by.remove(who));
        all.addAll(by.values());
        return all;
    }

    private static void add(Map<String, List<Item>> by, Item it) {
        List<Item> list = by.get(it.artist);
        if (list == null) by.put(it.artist, list = new ArrayList<Item>());
        list.add(it);
    }
}

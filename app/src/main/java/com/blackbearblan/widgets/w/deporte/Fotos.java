package com.blackbearblan.widgets.w.deporte;

import java.io.*;
import java.net.*;
import java.text.Normalizer;
import org.json.*;

/** Foto de un jugador cuando ESPN no la tiene: primero TheSportsDB y despues Wikipedia. */
final class Fotos {
    private Fotos() {}

    private static final String AGENT = "ApodoWidgets/1.0 (+https://github.com/erguillermin/ApodoWidgets)";

    private static JSONObject json(String address) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(address).openConnection();
        h.setRequestProperty("User-Agent", AGENT);
        h.setConnectTimeout(8000);
        h.setReadTimeout(12000);
        try {
            if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
            InputStream in = h.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] block = new byte[8192];
            for (int n; (n = in.read(block)) > 0; ) out.write(block, 0, n);
            in.close();
            return new JSONObject(out.toString("UTF-8"));
        } finally {
            h.disconnect();
        }
    }

    private static String plain(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    /** El apellido tiene que coincidir, para no poner la cara de otra persona. */
    private static boolean same(String wanted, String found) {
        String[] words = plain(wanted).split("\\s+");
        return plain(found).contains(words[words.length - 1]);
    }

    private static String sportsDb(String name) {
        try {
            JSONArray all = json("https://www.thesportsdb.com/api/v1/json/123/searchplayers.php?p="
                + URLEncoder.encode(name, "UTF-8")).optJSONArray("player");
            for (int i = 0; all != null && i < all.length(); i++) {
                JSONObject p = all.getJSONObject(i);
                if (!"Soccer".equals(p.optString("strSport")) || !same(name, p.optString("strPlayer"))) continue;
                for (String field : new String[] {"strCutout", "strThumb"}) {
                    String url = p.isNull(field) ? "" : p.optString(field);
                    if (url.startsWith("http")) return url;
                }
            }
        } catch (Exception e) {
            android.util.Log.w("Fotos", e);
        }
        return "";
    }

    private static String wikipedia(String name) {
        try {
            JSONObject query = json("https://en.wikipedia.org/w/api.php?action=query&format=json&generator=search"
                + "&gsrlimit=3&prop=pageimages%7Cdescription&piprop=thumbnail&pithumbsize=330&gsrsearch="
                + URLEncoder.encode(name + " footballer", "UTF-8")).optJSONObject("query");
            JSONObject pages = query == null ? null : query.optJSONObject("pages");
            if (pages == null) return "";
            for (java.util.Iterator<String> keys = pages.keys(); keys.hasNext(); ) {
                JSONObject page = pages.getJSONObject(keys.next());
                JSONObject thumb = page.optJSONObject("thumbnail");
                if (thumb != null && same(name, page.optString("title"))
                        && plain(page.optString("description")).contains("football"))
                    return thumb.optString("source");
            }
        } catch (Exception e) {
            android.util.Log.w("Fotos", e);
        }
        return "";
    }

    static String find(String name) {
        String url = sportsDb(name);
        return url.isEmpty() ? wikipedia(name) : url;
    }
}

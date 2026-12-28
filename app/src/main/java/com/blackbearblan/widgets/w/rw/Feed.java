package com.blackbearblan.widgets.w.rw;
import com.blackbearblan.widgets.R;

import android.content.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

/** Descarga las 3 ultimas publicaciones de X o Behance y las guarda. */
class Feed {
    static final String X_USER = "Blackbearblan";

    static String get(String url) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(url)).openConnection();
        h.setConnectTimeout(3500);
        h.setReadTimeout(3500);
        h.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) Chrome/130 Mobile");
        if (h.getResponseCode() != 200) throw new IOException("Error " + h.getResponseCode());
        BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
        StringBuilder s = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) s.append(line).append('\n');
        r.close();
        return s.toString();
    }

    static List<String> tweets() throws Exception {
        String html = get("https://syndication.twitter.com/srv/timeline-profile/screen-name/" + X_USER);
        int a = html.indexOf('>', html.indexOf("id=\"__NEXT_DATA__\"")) + 1;
        JSONArray e = new JSONObject(html.substring(a, html.indexOf("</script>", a)))
            .getJSONObject("props").getJSONObject("pageProps").getJSONObject("timeline").getJSONArray("entries");
        SimpleDateFormat f = new SimpleDateFormat("EEE MMM dd HH:mm:ss Z yyyy", Locale.US);
        TreeMap<Long, String> byDate = new TreeMap<Long, String>(Collections.<Long>reverseOrder());
        for (int i = 0; i < e.length(); i++) {
            JSONObject t = e.getJSONObject(i).getJSONObject("content").optJSONObject("tweet");
            if (t == null) continue;
            String text = t.optString("full_text", t.optString("text"));
            byDate.put(f.parse(t.getString("created_at")).getTime(), text.replace('\n', ' ').replace("&amp;", "&"));
        }
        return new ArrayList<String>(byDate.values());
    }

    static List<String> projects(String user) throws Exception {
        String xml = get("https://www.behance.net/feeds/user?username=" + URLEncoder.encode(user, "UTF-8"));
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("<item>.*?<title>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</title>", java.util.regex.Pattern.DOTALL)
            .matcher(xml);
        List<String> out = new ArrayList<String>();
        while (m.find()) out.add(m.group(1).replace("&amp;", "&"));
        return out;
    }

    static void load(Context c, String tab) {
        SharedPreferences p = Rail.prefs(c);
        SharedPreferences.Editor e = p.edit();
        try {
            String user = p.getString("behance", "");
            if (tab.equals("be") && user.isEmpty()) return;
            List<String> items = tab.equals("x") ? tweets() : projects(user);
            for (int i = 0; i < 3; i++) e.putString(tab + i, i < items.size() ? items.get(i) : "");
            e.putString(tab + "err", items.isEmpty() ? com.blackbearblan.widgets.T.t("No hay publicaciones visibles") : "");
        } catch (Exception ex) {
            e.putString(tab + "err", com.blackbearblan.widgets.T.t("No se pudo actualizar. Toca el icono para reintentar"));
        }
        e.apply();
    }
}

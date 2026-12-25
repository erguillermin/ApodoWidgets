package com.blackbearblan.widgets.w.nyt;

import android.content.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/** Titulares de los canales RSS publicos de The New York Times. */
final class Feed {
    static final String[] TABS = {"Portada", "Mundo", "Tecnolog\u00eda"};
    private static final String[] URLS = {"HomePage", "World", "Technology"};

    static final class Story {
        String title = "", summary = "", link = "", image = "";
        long time;
    }

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("noticias", 0); }

    static List<Story> stored(Context c, int tab) {
        List<Story> out = new ArrayList<Story>();
        for (String row : prefs(c).getString("feed" + tab, "").split("\u0002")) {
            String[] p = row.split("\u0001", -1);
            if (p.length < 5) continue;
            Story s = new Story();
            s.title = p[0];
            s.summary = p[1];
            s.link = p[2];
            s.image = p[3];
            try { s.time = Long.parseLong(p[4]); } catch (NumberFormatException ignored) {}
            out.add(s);
        }
        return out;
    }

    /** Descarga y guarda el canal. Si falla se conserva lo que habia. */
    static boolean load(Context c, int tab) {
        try {
            InputStream in = open("https://rss.nytimes.com/services/xml/rss/nyt/" + URLS[tab] + ".xml");
            List<Story> found;
            try { found = parse(in); } finally { in.close(); }
            if (found.isEmpty()) return false;
            StringBuilder out = new StringBuilder();
            for (Story s : found)
                out.append(clean(s.title)).append('\u0001').append(clean(s.summary)).append('\u0001').append(clean(s.link))
                    .append('\u0001').append(clean(s.image)).append('\u0001').append(s.time).append('\u0002');
            prefs(c).edit().putString("feed" + tab, out.toString()).putLong("at" + tab, System.currentTimeMillis()).apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static InputStream open(String address) throws IOException {
        HttpURLConnection http = (HttpURLConnection) new URL(address).openConnection();
        http.setConnectTimeout(5000);
        http.setReadTimeout(5000);
        http.setRequestProperty("User-Agent", "ApodoWidgets/1.0");
        if (http.getResponseCode() != 200) throw new IOException("http " + http.getResponseCode());
        return http.getInputStream();
    }

    static List<Story> parse(InputStream in) throws Exception {
        NodeList items = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in).getElementsByTagName("item");
        SimpleDateFormat date = new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss Z", Locale.US);
        List<Story> out = new ArrayList<Story>();
        for (int i = 0; i < items.getLength() && out.size() < 15; i++) {
            Element item = (Element) items.item(i);
            Story s = new Story();
            s.title = text(item, "title");
            s.summary = text(item, "description");
            s.link = text(item, "link");
            NodeList media = item.getElementsByTagName("media:content");
            if (media.getLength() > 0) s.image = ((Element) media.item(0)).getAttribute("url");
            try { s.time = date.parse(text(item, "pubDate")).getTime(); } catch (java.text.ParseException ignored) {}
            if (!s.title.isEmpty() && s.link.startsWith("https://")) out.add(s);
        }
        return out;
    }

    private static String text(Element item, String tag) {
        NodeList n = item.getElementsByTagName(tag);
        return n.getLength() == 0 ? "" : n.item(0).getTextContent().trim();
    }

    private static String clean(String s) {
        return s.replace('\u0001', ' ').replace('\u0002', ' ').replace('\n', ' ');
    }
}

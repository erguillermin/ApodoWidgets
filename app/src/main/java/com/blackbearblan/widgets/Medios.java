package com.blackbearblan.widgets;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.regex.*;

/** Los medios que se pueden elegir y la forma de descargar sus noticias. */
public final class Medios {
    /** {grupo, nombre, direccion del RSS} */
    public static final String[][] LIST = {
        {"Espa\u00f1a", "El Pa\u00eds", "https://feeds.elpais.com/mrss-s/pages/ep/site/elpais.com/portada"},
        {"Espa\u00f1a", "El Mundo", "https://e00-elmundo.uecdn.es/elmundo/rss/portada.xml"},
        {"Espa\u00f1a", "ABC", "https://www.abc.es/rss/2.0/portada/"},
        {"Espa\u00f1a", "La Vanguardia", "https://www.lavanguardia.com/rss/home.xml"},
        {"Espa\u00f1a", "20minutos", "https://www.20minutos.es/rss/"},
        {"Espa\u00f1a", "elDiario.es", "https://www.eldiario.es/rss/"},
        {"Espa\u00f1a", "El Confidencial", "https://rss.elconfidencial.com/espana/"},
        {"Espa\u00f1a", "RTVE", "https://api2.rtve.es/rss/temas_noticias.xml"},
        {"Espa\u00f1a", "Europa Press", "https://www.europapress.es/rss/rss.aspx"},
        {"Mundo", "New York Times", "https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml"},
        {"Mundo", "BBC Mundo", "https://feeds.bbci.co.uk/mundo/rss.xml"},
        {"Mundo", "BBC News", "https://feeds.bbci.co.uk/news/rss.xml"},
        {"Mundo", "The Guardian", "https://www.theguardian.com/international/rss"},
        {"Mundo", "Le Monde", "https://www.lemonde.fr/rss/une.xml"},
        {"Mundo", "DW Espa\u00f1ol", "https://rss.dw.com/rdf/rss-sp-all"},
        {"Mundo", "France 24", "https://www.france24.com/es/rss"},
        {"Mundo", "Infobae", "https://www.infobae.com/arc/outboundfeeds/rss/"},
        {"Deportes", "Marca", "https://e00-marca.uecdn.es/rss/portada.xml"},
        {"Deportes", "AS", "https://feeds.as.com/mrss-s/pages/as/site/as.com/portada"},
        {"Tecnolog\u00eda", "Xataka", "https://www.xataka.com/index.xml"},
        {"Tecnolog\u00eda", "Xataka Android", "https://www.xatakandroid.com/index.xml"},
        {"Tecnolog\u00eda", "Genbeta", "https://www.genbeta.com/index.xml"},
        {"Tecnolog\u00eda", "Hipertextual", "https://hipertextual.com/feed"},
        {"Cine y series", "Espinof", "https://www.espinof.com/index.xml"},
    };

    static byte[] bytes(String address) throws IOException {
        // se siguen las redirecciones a mano y siempre por https
        for (int hop = 0; hop < 5; hop++) {
            HttpURLConnection h = (HttpURLConnection) new URL(address.replaceFirst("^http://", "https://")).openConnection();
            h.setConnectTimeout(3500);
            h.setReadTimeout(4000);
            h.setInstanceFollowRedirects(false);
            h.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) Chrome/131 Mobile");
            h.setRequestProperty("Accept-Language", T.en() ? "en-GB,en;q=0.9" : "es-ES,es;q=0.9,en;q=0.8");
            int code = h.getResponseCode();
            if (code >= 300 && code < 400 && h.getHeaderField("Location") != null) {
                address = new URL(new URL(address), h.getHeaderField("Location")).toString();
                continue;
            }
            if (code != 200) throw new IOException("HTTP " + code);
            InputStream in = h.getInputStream();
            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) > 0; ) {
                    out.write(buffer, 0, n);
                    if (out.size() > 4000000) break;
                }
                return out.toByteArray();
            } finally {
                in.close();
            }
        }
        throw new IOException("demasiadas redirecciones");
    }

    /** El texto en la codificacion que declare el propio documento. */
    public static String text(String address) throws IOException {
        byte[] data = bytes(address);
        String head = new String(data, 0, Math.min(data.length, 300), "ISO-8859-1");
        Matcher m = Pattern.compile("(?:encoding|charset)=[\"']?([\\w-]+)").matcher(head);
        try {
            return new String(data, m.find() ? m.group(1) : "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return new String(data, "UTF-8");
        }
    }

    private static boolean works(String feed) {
        try {
            return !Rss.parse(text(feed), 1).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /** De lo que escriba la persona a una direccion de noticias; null si no se puede leer. Usa internet. */
    public static String find(String typed) {
        typed = typed.trim();
        if (typed.indexOf('.') < 0 || typed.indexOf(' ') >= 0) {
            // no es una web: se buscan noticias con ese nombre
            try {
                String feed = "https://news.google.com/rss/search?q=" + URLEncoder.encode(typed, "UTF-8") + (T.en() ? "&hl=en-GB&gl=GB&ceid=GB:en" : "&hl=es&gl=ES&ceid=ES:es");
                return works(feed) ? feed : null;
            } catch (UnsupportedEncodingException e) {
                return null;
            }
        }
        String web = typed.startsWith("http") ? typed : "https://" + typed;
        try {
            String page = text(web);
            if (!Rss.parse(page, 1).isEmpty()) return web;
            Matcher links = Pattern.compile("<link\\b[^>]*application/(?:rss|atom)\\+xml[^>]*>").matcher(page);
            while (links.find()) {
                Matcher href = Pattern.compile("href=[\"']([^\"']+)[\"']").matcher(links.group());
                if (!href.find()) continue;
                String feed = new URL(new URL(web), Rss.entities(href.group(1))).toString();
                if (works(feed)) return feed;
            }
        } catch (Exception ignored) {}
        for (String path : new String[] {"/rss", "/feed", "/rss.xml", "/index.xml"}) {
            String feed = web.replaceAll("/+$", "") + path;
            if (works(feed)) return feed;
        }
        return null;
    }
}

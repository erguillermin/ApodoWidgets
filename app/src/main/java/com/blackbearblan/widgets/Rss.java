package com.blackbearblan.widgets;

import java.util.*;
import java.util.regex.*;

/** Lee titulares de un RSS o Atom. Sin dependencias de Android. */
public final class Rss {
    /** Cada noticia es {titulo, enlace, imagen}. */
    public static List<String[]> parse(String xml, int max) {
        List<String[]> out = new ArrayList<String[]>();
        Matcher items = Pattern.compile("<(item|entry)(\\s[^>]*)?>(.*?)</\\1>", Pattern.DOTALL).matcher(xml);
        while (out.size() < max && items.find()) {
            String item = items.group(3);
            String title = text(tag(item, "title"));
            String link = null;
            // en Atom el enlace es un atributo; se prefiere el que lleva a la noticia
            Matcher links = Pattern.compile("<link\\b([^>]*?)/?>").matcher(item);
            while (links.find()) {
                String href = attribute(links.group(1), "href"), rel = attribute(links.group(1), "rel");
                if (href != null && (rel == null || rel.equals("alternate"))) { link = entities(href); break; }
            }
            if (link == null) link = text(tag(item, "link"));
            if (link.isEmpty()) link = text(tag(item, "guid"));
            if (title.isEmpty() || !link.startsWith("http")) continue;
            String body = tag(item, "content:encoded");
            if (body.isEmpty()) body = tag(item, "description");
            if (body.isEmpty()) body = tag(item, "summary");
            if (body.isEmpty()) body = tag(item, "content");
            String summary = text(body);
            if (summary.length() > 1500) summary = summary.substring(0, 1500) + "\u2026";
            out.add(new String[] {title, link, image(item), summary});
        }
        return out;
    }

    private static String image(String item) {
        Matcher media = Pattern.compile("<(media:content|media:thumbnail|enclosure)\\b([^>]*?)/?>").matcher(item);
        while (media.find()) {
            String url = attribute(media.group(2), "url"), type = attribute(media.group(2), "type"),
                medium = attribute(media.group(2), "medium");
            if (url == null || (type != null && !type.startsWith("image")) || "video".equals(medium)) continue;
            return entities(url);
        }
        Matcher img = Pattern.compile("<img\\b[^>]*?\\ssrc=[\"']([^\"']+)[\"']").matcher(entities(item));
        return img.find() ? entities(img.group(1)) : "";
    }

    private static String tag(String item, String name) {
        Matcher m = Pattern.compile("<" + name + "(\\s[^>]*)?>(.*?)</" + name + ">", Pattern.DOTALL).matcher(item);
        return m.find() ? m.group(2) : "";
    }

    private static String attribute(String attributes, String name) {
        Matcher m = Pattern.compile("(?:^|\\s)" + name + "\\s*=\\s*([\"'])(.*?)\\1").matcher(attributes);
        return m.find() ? m.group(2) : null;
    }

    private static String text(String s) {
        String t = s.replace("<![CDATA[", "").replace("]]>", "");
        return entities(entities(t).replaceAll("<[^>]+>", " ")).replaceAll("\\s+", " ").trim();
    }

    private static final String NAMES = "amp=& lt=< gt=> quot=\" apos=' nbsp=\u0020 aacute=\u00e1 eacute=\u00e9 iacute=\u00ed"
        + " oacute=\u00f3 uacute=\u00fa ntilde=\u00f1 Aacute=\u00c1 Eacute=\u00c9 Iacute=\u00cd Oacute=\u00d3 Uacute=\u00da"
        + " Ntilde=\u00d1 uuml=\u00fc iquest=\u00bf iexcl=\u00a1 laquo=\u00ab raquo=\u00bb hellip=\u2026 ndash=\u2013"
        + " mdash=\u2014 lsquo=\u2018 rsquo=\u2019 ldquo=\u201c rdquo=\u201d euro=\u20ac";

    static String entities(String s) {
        if (s.indexOf('&') < 0) return s;
        Matcher m = Pattern.compile("&(#x?[0-9a-fA-F]+|\\w+);").matcher(s);
        StringBuffer out = new StringBuffer();
        while (m.find()) {
            String name = m.group(1), value = m.group();
            try {
                if (name.startsWith("#x")) value = new String(Character.toChars(Integer.parseInt(name.substring(2), 16)));
                else if (name.startsWith("#")) value = new String(Character.toChars(Integer.parseInt(name.substring(1))));
                else {
                    int at = (" " + NAMES).indexOf(" " + name + "=");
                    if (at >= 0) value = NAMES.substring(at + name.length() + 1, at + name.length() + 2);
                }
            } catch (IllegalArgumentException ignored) {}
            m.appendReplacement(out, Matcher.quoteReplacement(value));
        }
        m.appendTail(out);
        return out.toString();
    }
}

package com.blackbearblan.widgets.w.nyt;

import java.util.*;

/** Parte un texto en lineas que quepan en el ancho; si no cabe todo, acaba en puntos suspensivos. */
final class Lines {
    interface Ruler { float width(String text); }

    static List<String> wrap(String text, Ruler ruler, float width, int max) {
        List<String> out = new ArrayList<String>();
        LinkedList<String> words = new LinkedList<String>(Arrays.asList(text.trim().split("\\s+")));
        words.remove("");
        while (!words.isEmpty() && out.size() < max) {
            String line = words.removeFirst();
            while (!words.isEmpty() && ruler.width(line + " " + words.getFirst()) <= width) line += " " + words.removeFirst();
            boolean cut = out.size() == max - 1 && !words.isEmpty();
            if (cut || ruler.width(line) > width) {
                while (line.length() > 1 && ruler.width(line + "\u2026") > width) line = line.substring(0, line.length() - 1);
                line = line.trim() + "\u2026";
            }
            out.add(line);
        }
        return out;
    }
}

package com.blackbearblan.widgets.w.pagos;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Saca del texto leido en la foto el tipo de tarjeta y los 4 ultimos numeros. El numero entero no sale de aqui. */
final class Lector {
    private Lector() {}

    static final class Read {
        String type = "", last = "";
    }

    static Read read(String text) {
        Read out = new Read();
        String first = "";
        // el numero: de 13 a 19 cifras, seguidas o en grupos, en una misma linea
        for (String line : text.split("\n")) {
            Matcher m = Pattern.compile("\\d(?:[ -]?\\d){12,18}").matcher(line);
            if (m.find()) {
                String n = m.group().replaceAll("\\D", "");
                first = n.substring(0, 2);
                out.last = n.substring(n.length() - 4);
                break;
            }
        }
        // algunas tarjetas ponen cada grupo de 4 en una linea
        if (out.last.isEmpty()) {
            Matcher m = Pattern.compile("(?m)(?<![\\d/])\\d{4}(?![\\d/])").matcher(text);
            int count = 0;
            while (m.find()) {
                if (count == 0) first = m.group().substring(0, 2);
                if (++count == 4) out.last = m.group();
            }
            if (count < 4) first = "";
        }
        String up = text.toUpperCase(java.util.Locale.ROOT);
        if (up.contains("MASTERCARD") || up.contains("MASTER CARD")) out.type = "Mastercard";
        else if (up.contains("AMERICAN EXPRESS") || up.contains("AMEX")) out.type = "Amex";
        else if (up.contains("VISA")) out.type = "Visa";
        else if (first.startsWith("4")) out.type = "Visa";
        else if (first.startsWith("34") || first.startsWith("37")) out.type = "Amex";
        else if (first.startsWith("5") || first.startsWith("2")) out.type = "Mastercard";
        return out;
    }
}

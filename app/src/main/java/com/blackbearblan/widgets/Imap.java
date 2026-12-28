package com.blackbearblan.widgets;

import android.content.Context;
import android.util.Base64;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.*;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocketFactory;

/** Lee la bandeja de entrada de Gmail en modo de solo lectura. */
public final class Imap {
    static final int LIMIT = 200;
    private static long last;

    public static boolean connected(Context c) { return GmailStore.prefs(c).contains("secret"); }

    /** Actualiza en segundo plano, como mucho una vez cada quince segundos. */
    public static synchronized void syncLater(final Context c, final Runnable done) {
        long now = System.currentTimeMillis();
        if (!connected(c) || now - last < 15000) {
            if (done != null) done.run();
            return;
        }
        last = now;
        new Thread(new Runnable() {
            public void run() {
                try {
                    sync(c);
                } finally {
                    if (done != null) done.run();
                }
            }
        }).start();
    }

    /** Descarga la bandeja. Devuelve null si va bien, o el motivo del fallo. */
    static String sync(Context c) {
        String user = GmailStore.prefs(c).getString("imap_user", "");
        String error;
        try {
            String password = Secret.open(GmailStore.prefs(c).getString("secret", ""));
            SSLSocket socket = (SSLSocket) SSLSocketFactory.getDefault().createSocket("imap.gmail.com", 993);
            try {
                socket.setSoTimeout(8000);
                SSLParameters check = socket.getSSLParameters();
                check.setEndpointIdentificationAlgorithm("HTTPS");
                socket.setSSLParameters(check);
                List<String> lines = read(socket.getInputStream(), socket.getOutputStream(), user, password);
                if (!connected(c)) return null;
                GmailStore.prefs(c).edit().putString("inbox", android.text.TextUtils.join("\u0002", lines))
                    .remove("imap_error").apply();
                GmailStore.refresh(c);
                return null;
            } finally {
                socket.close();
            }
        } catch (SecurityException e) {
            error = com.blackbearblan.widgets.T.t("Google no acepta el correo o la contrase\u00f1a de aplicaci\u00f3n");
        } catch (Exception e) {
            error = com.blackbearblan.widgets.T.t("No se ha podido conectar. Revisa internet");
        }
        GmailStore.prefs(c).edit().putString("imap_error", error).apply();
        return error;
    }

    private static String line(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int b; (b = in.read()) != '\n'; ) {
            if (b < 0) throw new EOFException();
            if (b != '\r') out.write(b);
        }
        return out.toString("UTF-8");
    }

    private static void command(OutputStream out, String text) throws IOException {
        out.write((text + "\r\n").getBytes("UTF-8"));
        out.flush();
    }

    private static String quote(String s) {
        return "\"" + s.replace("\r", "").replace("\n", "").replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    static List<String> read(InputStream raw, OutputStream out, String user, String password) throws Exception {
        InputStream in = new BufferedInputStream(raw);
        line(in);
        command(out, "a1 LOGIN " + quote(user) + " " + quote(password));
        String answer;
        do answer = line(in); while (!answer.startsWith("a1 "));
        if (!answer.startsWith("a1 OK")) throw new SecurityException("login");

        // EXAMINE abre la bandeja sin marcar nada como leido
        command(out, "a2 EXAMINE INBOX");
        int total = 0;
        do {
            answer = line(in);
            Matcher m = Pattern.compile("^\\* (\\d+) EXISTS").matcher(answer);
            if (m.find()) total = Integer.parseInt(m.group(1));
        } while (!answer.startsWith("a2 "));
        if (!answer.startsWith("a2 OK")) throw new IOException("inbox");

        List<String> mails = new ArrayList<String>();
        if (total == 0) return mails;
        command(out, "a3 FETCH " + Math.max(1, total - LIMIT + 1) + ":" + total
            + " (FLAGS INTERNALDATE BODY.PEEK[HEADER.FIELDS (FROM SUBJECT)])");
        Pattern literal = Pattern.compile("\\{(\\d+)\\}$");
        while (true) {
            answer = line(in);
            if (answer.startsWith("a3 ")) break;
            StringBuilder meta = new StringBuilder(answer);
            String headers = "";
            for (Matcher m = literal.matcher(answer); m.find(); m = literal.matcher(answer)) {
                byte[] data = new byte[Integer.parseInt(m.group(1))];
                new DataInputStream(in).readFully(data);
                headers = new String(data, "UTF-8");
                answer = line(in);
                meta.append(' ').append(answer);
            }
            if (headers.isEmpty()) continue;
            mails.add(0, entry(user, meta.toString(), headers));
        }
        if (!answer.startsWith("a3 OK")) throw new IOException("fetch");
        command(out, "a4 LOGOUT");
        return mails;
    }

    private static String entry(String user, String meta, String headers) {
        String from = "", subject = "";
        for (String header : headers.replaceAll("\r?\n[ \t]+", " ").split("\r?\n")) {
            if (header.regionMatches(true, 0, "From:", 0, 5)) from = decode(header.substring(5).trim());
            if (header.regionMatches(true, 0, "Subject:", 0, 8)) subject = decode(header.substring(8).trim());
        }
        int angle = from.indexOf('<');
        if (angle > 0) from = from.substring(0, angle).trim();
        from = from.replace("\"", "").replace("<", "").replace(">", "");
        long time = System.currentTimeMillis();
        Matcher date = Pattern.compile("INTERNALDATE \"([^\"]+)\"").matcher(meta);
        if (date.find()) {
            try {
                time = new SimpleDateFormat("d-MMM-yyyy HH:mm:ss Z", Locale.US).parse(date.group(1).trim()).getTime();
            } catch (java.text.ParseException ignored) {}
        }
        String unread = meta.contains("\\Seen") ? "0" : "1";
        return clean(user) + "\u0001" + clean(from.isEmpty() ? com.blackbearblan.widgets.T.t("Sin remitente") : from) + "\u0001"
            + clean(subject.isEmpty() ? com.blackbearblan.widgets.T.t("(sin asunto)") : subject) + "\u0001" + time + "\u0001\u0001" + unread;
    }

    private static String clean(String s) {
        return s.replace('\u0001', ' ').replace('\u0002', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    /** Asuntos y nombres con acentos llegan codificados (RFC 2047). */
    static String decode(String text) {
        text = text.replaceAll("\\?=\\s+=\\?", "?==?");
        Matcher m = Pattern.compile("=\\?([^?]+)\\?([bBqQ])\\?([^?]*)\\?=").matcher(text);
        StringBuilder out = new StringBuilder();
        ByteArrayOutputStream pending = new ByteArrayOutputStream();
        String charset = null;
        int end = 0;
        while (m.find()) {
            String next = m.group(1).replaceAll("\\*.*", "");
            // los trozos seguidos se unen antes de leerlos, para no partir letras
            if (charset != null && (m.start() != end || !charset.equalsIgnoreCase(next))) flush(out, pending, charset);
            out.append(text, end, m.start());
            charset = next;
            String body = m.group(3);
            try {
                if (m.group(2).equalsIgnoreCase("b")) pending.write(Base64.decode(body, Base64.DEFAULT));
                else
                    for (int i = 0; i < body.length(); i++) {
                        char ch = body.charAt(i);
                        if (ch == '_') pending.write(' ');
                        else if (ch == '=' && i + 2 < body.length()) {
                            pending.write(Integer.parseInt(body.substring(i + 1, i + 3), 16));
                            i += 2;
                        } else pending.write(ch);
                    }
            } catch (Exception e) {
                pending.write('?');
            }
            end = m.end();
        }
        if (charset != null) flush(out, pending, charset);
        out.append(text.substring(end));
        return out.toString();
    }

    private static void flush(StringBuilder out, ByteArrayOutputStream bytes, String charset) {
        try {
            out.append(bytes.toString(charset));
        } catch (UnsupportedEncodingException e) {
            out.append(bytes.toString());
        }
        bytes.reset();
    }
}

package com.blackbearblan.widgets;

import android.app.Notification;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.service.notification.StatusBarNotification;
import java.util.*;

/** Correos recibidos como aviso de Gmail: cuenta, remitente y asunto. */
public final class GmailStore {
    public static SharedPreferences prefs(Context c) { return c.getSharedPreferences("gmail", 0); }

    public static void add(Context c, StatusBarNotification s) {
        Notification n = s.getNotification();
        if (!s.getPackageName().equals("com.google.android.gm") || (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
        CharSequence from = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence subject = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        CharSequence account = n.extras.getCharSequence(Notification.EXTRA_SUB_TEXT);
        if (from == null || subject == null) return;
        String mail = (account == null ? "" : account.toString()) + "\u0001" + from + "\u0001" + subject.toString().replace('\n', ' ');
        List<String> all = new ArrayList<String>(Arrays.asList(prefs(c).getString("all", "").split("\u0002")));
        all.remove("");
        for (String old : all)
            if (old.equals(mail) || old.startsWith(mail + "\u0001")) return;
        CharSequence big = n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
        String preview = big == null ? "" : big.toString();
        if (preview.startsWith(subject.toString())) preview = preview.substring(subject.length());
        preview = preview.replace('\n', ' ').replace('\u0001', ' ').replace('\u0002', ' ').trim();
        if (preview.length() > 120) preview = preview.substring(0, 120);
        all.add(0, mail + "\u0001" + s.getPostTime() + "\u0001" + preview);
        while (all.size() > 100) all.remove(all.size() - 1);
        prefs(c).edit().putString("all", android.text.TextUtils.join("\u0002", all)).apply();
        refresh(c);
    }

    public static List<String[]> latest(Context c) {
        String account = prefs(c).getString("account", "");
        List<String[]> out = new ArrayList<String[]>();
        for (String line : prefs(c).getString("all", "").split("\u0002")) {
            String[] part = line.split("\u0001", -1);
            if (part.length >= 3 && (account.isEmpty() || part[0].equalsIgnoreCase(account)) && out.size() < 3) out.add(part);
        }
        // si la cuenta elegida no coincide con ningun aviso, se muestran todos
        if (out.isEmpty())
            for (String line : prefs(c).getString("all", "").split("\u0002")) {
                String[] part = line.split("\u0001", -1);
                if (part.length >= 3 && out.size() < 3) out.add(part);
            }
        return out;
    }

    /** Todos los correos guardados de la cuenta elegida, del mas nuevo al mas antiguo. */
    public static List<String[]> all(Context c) {
        String account = prefs(c).getString("account", "");
        List<String[]> mine = new ArrayList<String[]>(), every = new ArrayList<String[]>();
        for (String line : prefs(c).getString("all", "").split("\u0002")) {
            String[] part = line.split("\u0001", -1);
            if (part.length < 3) continue;
            every.add(part);
            if (account.isEmpty() || part[0].equalsIgnoreCase(account)) mine.add(part);
        }
        List<String[]> out = mine.isEmpty() ? every : mine;
        Collections.sort(out, new Comparator<String[]>() {
            public int compare(String[] a, String[] b) { return Long.valueOf(time(b)).compareTo(time(a)); }
        });
        return out;
    }

    public static long time(String[] mail) {
        try {
            return mail.length > 3 ? Long.parseLong(mail[3]) : System.currentTimeMillis();
        } catch (NumberFormatException e) {
            return System.currentTimeMillis();
        }
    }

    public static int count(Context c) {
        String all = prefs(c).getString("all", "");
        return all.isEmpty() ? 0 : all.split("\u0002").length;
    }

    public static void refresh(Context c) {
        ComponentName list = new ComponentName(c, com.blackbearblan.widgets.w.gml.CorreoWidget.class);
        int[] shown = AppWidgetManager.getInstance(c).getAppWidgetIds(list);
        if (shown.length > 0)
            c.sendBroadcast(new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(list)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, shown));
        c.sendBroadcast(new Intent(com.blackbearblan.widgets.w.gwp.MensajesWidgetProvider.ACTION_REFRESH_MENSAJES)
            .setClass(c, com.blackbearblan.widgets.w.gwp.MensajesWidgetProvider.class));
        ComponentName name = new ComponentName(c, com.blackbearblan.widgets.w.gml.GmailCleanWidgetProvider.class);
        int[] ids = AppWidgetManager.getInstance(c).getAppWidgetIds(name);
        if (ids.length > 0)
            c.sendBroadcast(new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(name)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
    }
}

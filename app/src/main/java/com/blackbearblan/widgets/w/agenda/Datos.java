package com.blackbearblan.widgets.w.agenda;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract;
import android.provider.ContactsContract;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Citas del calendario y SMS del telefono. Todo se lee en el momento y no sale del movil. */
final class Datos {
    private Datos() {}

    static boolean has(Context c, String permission) {
        return c.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }
    static boolean calendar(Context c) { return has(c, Manifest.permission.READ_CALENDAR); }
    static boolean sms(Context c) { return has(c, Manifest.permission.READ_SMS); }

    static final class Event {
        String title;
        long begin, end;
        boolean allDay;
    }

    static int julian(Calendar day) {
        Calendar noon = (Calendar) day.clone();
        noon.set(Calendar.HOUR_OF_DAY, 12);
        long local = noon.getTimeInMillis() + noon.getTimeZone().getOffset(noon.getTimeInMillis());
        return (int) (local / 86400000L) + 2440588;
    }

    /** Citas de cada dia (por numero juliano) entre los dos dias. */
    static Map<Integer, List<Event>> events(Context c, int from, int to) {
        Map<Integer, List<Event>> found = new HashMap<Integer, List<Event>>();
        if (!calendar(c)) return found;
        Uri.Builder uri = CalendarContract.Instances.CONTENT_BY_DAY_URI.buildUpon();
        ContentUris.appendId(uri, from);
        ContentUris.appendId(uri, to);
        String[] columns = {CalendarContract.Instances.TITLE, CalendarContract.Instances.BEGIN, CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY, CalendarContract.Instances.START_DAY, CalendarContract.Instances.END_DAY};
        try {
            Cursor q = c.getContentResolver().query(uri.build(), columns, CalendarContract.Instances.VISIBLE + "=1",
                null, "begin ASC");
            if (q == null) return found;
            while (q.moveToNext()) {
                Event e = new Event();
                e.title = q.getString(0) == null || q.getString(0).isEmpty() ? Tema.s("(Sin t\u00edtulo)", "(No title)") : q.getString(0);
                e.begin = q.getLong(1);
                e.end = q.getLong(2);
                e.allDay = q.getInt(3) == 1;
                for (int d = Math.max(from, q.getInt(4)); d <= Math.min(to, q.getInt(5)); d++) {
                    List<Event> list = found.get(d);
                    if (list == null) found.put(d, list = new ArrayList<Event>());
                    list.add(e);
                }
            }
            q.close();
        } catch (RuntimeException e) {
            android.util.Log.w("Agenda", e);
        }
        return found;
    }

    static final class Message {
        String address, body;
        long date, thread;
        boolean mine;
        int unread;
    }

    static int unread(Context c) {
        if (!sms(c)) return 0;
        try {
            Cursor q = c.getContentResolver().query(Uri.parse("content://sms/inbox"), new String[] {"_id"}, "read=0", null, null);
            if (q == null) return 0;
            int n = q.getCount();
            q.close();
            return n;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /** El ultimo mensaje de cada conversacion, con cuantos quedan sin leer. */
    static List<Message> threads(Context c) {
        Map<Long, Message> found = new LinkedHashMap<Long, Message>();
        for (Message m : query(c, null, null, 3000)) {
            Message first = found.get(m.thread);
            if (first == null) found.put(m.thread, m);
            else first.unread += m.unread;
        }
        return new ArrayList<Message>(found.values());
    }

    /** Los ultimos mensajes de una conversacion, del mas antiguo al mas nuevo. */
    static List<Message> conversation(Context c, long thread) {
        List<Message> list = query(c, "thread_id=?", new String[] {String.valueOf(thread)}, 200);
        java.util.Collections.reverse(list);
        return list;
    }

    /** Todos los SMS de un dia, del mas nuevo al mas antiguo. */
    static List<Message> day(Context c, Calendar when) {
        Calendar start = (Calendar) when.clone();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        Calendar end = (Calendar) start.clone();
        end.add(Calendar.DAY_OF_MONTH, 1);
        return query(c, "date>=? AND date<?",
            new String[] {String.valueOf(start.getTimeInMillis()), String.valueOf(end.getTimeInMillis())}, 200);
    }

    private static List<Message> query(Context c, String where, String[] args, int most) {
        List<Message> list = new ArrayList<Message>();
        if (!sms(c)) return list;
        try {
            Cursor q = c.getContentResolver().query(Uri.parse("content://sms"),
                new String[] {"thread_id", "address", "body", "date", "type", "read"}, where, args, "date DESC");
            if (q == null) return list;
            while (list.size() < most && q.moveToNext()) {
                Message m = new Message();
                m.thread = q.getLong(0);
                m.address = q.getString(1) == null ? "" : q.getString(1);
                m.body = q.getString(2) == null ? "" : q.getString(2);
                m.date = q.getLong(3);
                int type = q.getInt(4);
                if (type == 3) continue;    // borradores
                m.mine = type != 1;
                m.unread = !m.mine && q.getInt(5) == 0 ? 1 : 0;
                list.add(m);
            }
            q.close();
        } catch (RuntimeException e) {
            android.util.Log.w("Agenda", e);
        }
        return list;
    }

    private static final Map<String, String> NAMES = new java.util.concurrent.ConcurrentHashMap<String, String>();

    /** El nombre del contacto, o el numero si no esta guardado o no hay permiso. */
    static String name(Context c, String address) {
        String known = NAMES.get(address);
        if (known != null) return known;
        if (address.isEmpty() || !has(c, Manifest.permission.READ_CONTACTS)) return address;
        String name = address;
        try {
            Cursor q = c.getContentResolver().query(
                Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(address)),
                new String[] {ContactsContract.PhoneLookup.DISPLAY_NAME}, null, null, null);
            if (q != null) {
                if (q.moveToFirst() && q.getString(0) != null) name = q.getString(0);
                q.close();
            }
        } catch (RuntimeException ignored) {
        }
        NAMES.put(address, name);
        return name;
    }

    /** Bancos, tiendas, codigos...: remitentes con letras o numeros muy cortos. */
    static boolean notice(String address) {
        return address.matches(".*[A-Za-z].*") || address.replaceAll("\\D", "").length() < 7;
    }
}

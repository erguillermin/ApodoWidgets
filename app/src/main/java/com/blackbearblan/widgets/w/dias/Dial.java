package com.blackbearblan.widgets.w.dias;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.*;
import android.net.Uri;
import android.provider.CalendarContract;
import java.util.*;

/** Dibuja el calendario deslizante: la linea con la curva, los dias y los recordatorios del elegido. */
final class Dial {
    static final float WIDE = 360, TOP = 44, STEP = 36, LINE = 140;
    private static final float DEPTH = 31, REACH = 58;
    private static final String[] SHORT = {"dom", "lun", "mar", "mi\u00e9", "jue", "vie", "s\u00e1b"};
    private static final String[] LONG = {"DOMINGO", "LUNES", "MARTES", "MI\u00c9RCOLES", "JUEVES", "VIERNES", "S\u00c1BADO"};
    private static final String[] MONTH = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio",
        "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
    private static final String[] SHORT_EN = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    private static final String[] LONG_EN = {"SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"};
    private static final String[] MONTH_EN = {"January", "February", "March", "April", "May", "June", "July",
        "August", "September", "October", "November", "December"};
    /** Boton para volver a hoy, en unidades del dibujo. */
    static final float BACK_LEFT = 206, BACK_TOP = 10, BACK_RIGHT = 292, BACK_BOTTOM = 38;

    /** Lo que se ve en un momento dado. Los dias se cuentan desde hoy. */
    static final class State {
        float first = -3, knob = 0, change = 1;
        int day = 0, before = 0;
        boolean pressed;
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Map<Integer, List<String[]>> events = new HashMap<Integer, List<String[]>>();
    private boolean allowed, white;
    private int opacity = 80;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("dias", 0); }

    static boolean allowed(Context c) {
        return c.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED;
    }

    private static Calendar date(int offset) {
        Calendar day = Calendar.getInstance();
        day.set(Calendar.HOUR_OF_DAY, 12);
        day.add(Calendar.DAY_OF_MONTH, offset);
        return day;
    }

    /** Numero de dia juliano, el que usa el calendario de Android. */
    static int julian(int offset) {
        Calendar day = date(offset);
        long local = day.getTimeInMillis() + day.getTimeZone().getOffset(day.getTimeInMillis());
        return (int) (local / 86400000L) + 2440588;
    }

    Dial(Context c) { load(c); }

    /** Lee las preferencias y los eventos desde 90 dias atras hasta mas de un ano. */
    void load(Context c) {
        white = prefs(c).getBoolean("white", false);
        opacity = prefs(c).getInt("opacity", 80);
        allowed = allowed(c);
        Map<Integer, List<String[]>> found = new HashMap<Integer, List<String[]>>();
        if (allowed) {
            int today = julian(0);
            Uri.Builder uri = CalendarContract.Instances.CONTENT_BY_DAY_URI.buildUpon();
            ContentUris.appendId(uri, today - 90);
            ContentUris.appendId(uri, today + 400);
            String[] columns = {CalendarContract.Instances.TITLE, CalendarContract.Instances.START_DAY,
                CalendarContract.Instances.END_DAY, CalendarContract.Instances.START_MINUTE, CalendarContract.Instances.ALL_DAY};
            try {
                Cursor q = c.getContentResolver().query(uri.build(), columns, CalendarContract.Instances.VISIBLE + "=1",
                    null, "startDay ASC, startMinute ASC");
                if (q != null) {
                    while (q.moveToNext()) {
                        String title = q.getString(0) == null || q.getString(0).isEmpty() ? com.blackbearblan.widgets.T.t("(Sin t\u00edtulo)") : q.getString(0);
                        int minute = q.getInt(3);
                        String when = q.getInt(4) == 1 ? com.blackbearblan.widgets.T.t("Todo el d\u00eda") : String.format(Locale.ROOT, "%02d:%02d", minute / 60, minute % 60);
                        for (int day = Math.max(q.getInt(1), today - 90); day <= Math.min(q.getInt(2), today + 400); day++) {
                            List<String[]> list = found.get(day - today);
                            if (list == null) found.put(day - today, list = new ArrayList<String[]>());
                            list.add(new String[] {when, title});
                        }
                    }
                    q.close();
                }
            } catch (Exception ignored) {}
        }
        events = found;
    }

    private void fill(int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    private void stroke(int color, float width) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(width);
        paint.setColor(color);
    }

    private static int alpha(int color, float a) {
        return (int) ((color >>> 24) * Math.max(0, Math.min(1, a))) << 24 | (color & 0xFFFFFF);
    }

    private static int blend(int a, int b, float t) {
        int r = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int x = (a >>> shift) & 255, y = (b >>> shift) & 255;
            r |= Math.round(x + (y - x) * t) << shift;
        }
        return r;
    }

    private void text(Canvas c, String s, float x, float y, float size, int color, boolean bold) {
        fill(color);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        c.drawText(s, x, y, paint);
    }

    private String cut(String s, float room) {
        if (paint.measureText(s) <= room) return s;
        while (s.length() > 1 && paint.measureText(s + "\u2026") > room) s = s.substring(0, s.length() - 1);
        return s + "\u2026";
    }

    /** Cuanto se aparta la linea hacia la izquierda a esa distancia del boton. */
    private static float bend(float distance) {
        float d = Math.abs(distance) / REACH;
        return d >= 1 ? 0 : DEPTH * (.5f + .5f * (float) Math.cos(Math.PI * d));
    }

    static int rows(float high) { return Math.max(4, (int) ((high - TOP - 22) / STEP) + 1); }

    void draw(Canvas c, float high, State s) {
        int ink = white ? 0xFFFFFFFF : 0xFF332E70, soft = white ? 0xFFADABC0 : 0xFF9C9AB0;
        int blue = white ? 0xFF93A0FF : 0xFF5560E6;
        RectF panel = new RectF(0, 0, WIDE, high);
        fill((int) (opacity * 2.55f) << 24 | (white ? 0x14121F : 0xFFFFFF));
        c.drawRoundRect(panel, 30, 30, paint);

        // brillo suave junto a la linea: rosa en los extremos, azulado en medio
        float strength = .25f + .75f * opacity / 100f;
        for (int i = 0; i < 12; i++) {
            float x0 = 8 + i * (LINE - 8) / 12f;
            fill(0xFF000000);
            paint.setShader(new LinearGradient(0, 0, 0, high,
                new int[] {0x00F2909C, alpha(0x14F2909C, strength), alpha(0x147D86FF, strength), alpha(0x14F2909C, strength), 0x00F2909C},
                new float[] {0f, .2f, .5f, .8f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(x0, 0, LINE - 2, high, paint);
        }

        float knobY = TOP + (s.knob - s.first) * STEP;

        // marcas
        for (float y = 14; y < high - 10; y += STEP / 4) {
            float x = LINE - bend(y - knobY);
            stroke(white ? 0x40FFFFFF : 0x30332E70, 1);
            c.drawLine(x - 13, y, x - 5, y, paint);
        }

        // la linea y su curva
        Path line = new Path();
        line.moveTo(LINE, 0);
        for (float y = 0; y <= high; y += 3) line.lineTo(LINE - bend(y - knobY), y);
        stroke(0xFF000000, 2.6f);
        paint.setShader(new LinearGradient(0, 0, 0, high, new int[] {0x00E8808E, 0xFFE8808E, 0xFF5A62E8, 0xFF5A62E8, 0xFFE8808E, 0x00E8808E},
            new float[] {0f, .14f, .36f, .66f, .86f, 1f}, Shader.TileMode.CLAMP));
        c.drawPath(line, paint);

        // los dias
        for (int i = (int) Math.floor(s.first) - 1; i <= s.first + rows(high); i++) {
            float y = TOP + (i - s.first) * STEP;
            if (y < 8 || y > high - 8) continue;
            float near = Math.max(0, 1 - Math.abs(i - s.knob));
            float fade = Math.min(1, Math.min(y - 8, high - 8 - y) / 24);
            Calendar day = date(i);
            int number = day.get(Calendar.DAY_OF_MONTH);
            String label = i == 0 ? (com.blackbearblan.widgets.T.en() ? "Today " : "Hoy ") + number
                : (com.blackbearblan.widgets.T.en() ? SHORT_EN : SHORT)[day.get(Calendar.DAY_OF_WEEK) - 1] + " " + number;
            if (number == 1) label += " " + (com.blackbearblan.widgets.T.en() ? MONTH_EN : MONTH)[day.get(Calendar.MONTH)].substring(0, 3);
            if (events.containsKey(i)) {
                fill(alpha(0xFFF2C200, fade));
                c.drawCircle(17 - 2 * near, y - 4, 2.4f, paint);
            }
            text(c, label, 24 + 3 * near, y + 1 + 2 * near, 14 + 4 * near, alpha(blend(ink, blue, near), fade), true);
        }

        // boton
        fill(0x22332E70);
        c.drawCircle(LINE, knobY + 3, 20, paint);
        fill(0xFF332E70);
        c.drawCircle(LINE, knobY, 17, paint);
        if (s.pressed) {
            stroke(0x99FFFFFF, 1.6f);
            c.drawCircle(LINE, knobY, 12.5f, paint);
        }
        fill(0xFFFFFFFF);
        for (int way = -1; way <= 1; way += 2) {
            Path arrow = new Path();
            arrow.moveTo(LINE - 5, knobY + way * 2.5f);
            arrow.lineTo(LINE, knobY + way * 8);
            arrow.lineTo(LINE + 5, knobY + way * 2.5f);
            arrow.close();
            c.drawPath(arrow, paint);
        }

        // puntos de ajustes
        fill(ink);
        for (int i = 0; i < 3; i++) c.drawCircle(316 + i * 9, 24, 2.6f, paint);

        right(c, high, s, ink, soft);

        // volver a hoy
        if (s.day != 0) {
            fill(0xFF332E70);
            c.drawRoundRect(new RectF(BACK_LEFT, BACK_TOP, BACK_RIGHT, BACK_BOTTOM), 14, 14, paint);
            // flecha que da la vuelta
            stroke(0xFFFFFFFF, 1.8f);
            float ax = BACK_LEFT + 18, ay = (BACK_TOP + BACK_BOTTOM) / 2;
            c.drawArc(new RectF(ax - 6, ay - 6, ax + 6, ay + 6), -60, 280, false, paint);
            c.drawLine(ax + 3, ay - 5.2f, ax + 3.6f, ay - 10, paint);
            c.drawLine(ax + 3, ay - 5.2f, ax + 8, ay - 4, paint);
            text(c, com.blackbearblan.widgets.T.t("Hoy"), BACK_LEFT + 32, ay + 4.8f, 13.5f, 0xFFFFFFFF, true);
        }
    }

    /** El dia elegido en grande: las cifras que cambian suben y aparecen las nuevas. */
    private void right(Canvas c, float high, State s, int ink, int soft) {
        float x = 176, room = WIDE - x - 14, t = Math.max(0, Math.min(1, s.change));
        float t2 = t * t * (3 - 2 * t);
        Calendar day = date(s.day), old = date(s.before);
        float top = Math.max(52, high * .13f);
        int off = s.day;
        boolean en = com.blackbearblan.widgets.T.en();
        String when = off == 0 ? (en ? "TODAY" : "HOY") : off == 1 ? (en ? "TOMORROW" : "MA\u00d1ANA")
            : off == -1 ? (en ? "YESTERDAY" : "AYER")
            : off > 0 ? (en ? "IN " + off + " DAYS" : "EN " + off + " D\u00cdAS")
            : (en ? -off + " DAYS AGO" : "HACE " + -off + " D\u00cdAS");
        text(c, when, x, top, 11.5f, soft, false);
        text(c, (en ? MONTH_EN : MONTH)[day.get(Calendar.MONTH)] + " " + day.get(Calendar.YEAR), x, top + 21, 16, ink, true);

        text(c, (en ? LONG_EN : LONG)[day.get(Calendar.DAY_OF_WEEK) - 1], x, top + 58, 11.5f, soft, false);
        String now = String.valueOf(day.get(Calendar.DAY_OF_MONTH)), was = String.valueOf(old.get(Calendar.DAY_OF_MONTH));
        float big = 76, at = x - 3, base = top + 126;
        for (int i = 0; i < now.length(); i++) {
            String digit = now.substring(i, i + 1);
            String previous = i < was.length() ? was.substring(i, i + 1) : "";
            paint.setTextSize(big);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            float wide = paint.measureText(digit);
            if (digit.equals(previous) || t >= 1) text(c, digit, at, base, big, ink, true);
            else {
                float way = s.day > s.before ? 1 : -1;
                text(c, previous, at, base - way * 22 * t2, big, alpha(ink, 1 - t2 * 1.6f), true);
                text(c, digit, at, base + way * 22 * (1 - t2), big, alpha(ink, t2), true);
            }
            at += wide;
        }

        float y = top + 164;
        text(c, en ? "REMINDERS" : "RECORDATORIOS", x, y, 11.5f, soft, false);
        y += 24;
        List<String[]> list = events.get(s.day);
        if (!allowed) {
            text(c, com.blackbearblan.widgets.T.t("Toca \u00b7\u00b7\u00b7 y permite"), x, y, 14, alpha(ink, t2), true);
            text(c, com.blackbearblan.widgets.T.t("ver tu calendario"), x, y + 18, 14, alpha(ink, t2), true);
        } else if (list == null) {
            text(c, com.blackbearblan.widgets.T.t("Nada para este d\u00eda"), x, y, 14, alpha(ink, t2), true);
        } else {
            int fit = Math.max(1, (int) ((high - 48 - y) / 40) + 1);
            int shown = Math.min(fit, list.size());
            for (int i = 0; i < shown; i++) {
                text(c, list.get(i)[0], x, y, 11, alpha(soft, t2), false);
                paint.setTextSize(15);
                paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                text(c, cut(list.get(i)[1], room), x, y + 17, 15, alpha(ink, t2), true);
                y += 40;
            }
            if (list.size() > shown) text(c, "+" + (list.size() - shown) + com.blackbearblan.widgets.T.t(" m\u00e1s"), x, y - 4, 12, alpha(soft, t2), false);
        }
        fill(0xFFF2C200);
        c.drawCircle(x + 3, high - 22, 2.6f, paint);
        text(c, com.blackbearblan.widgets.T.t("d\u00edas con recordatorios"), x + 11, high - 18, 10.5f, soft, false);
    }
}

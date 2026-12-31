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
    static final float WIDE = 360;
    static float TOP = 32, STEP = 18, LINE = 120;
    /** Primer dia que se ve cuando el boton esta en hoy. */
    static int HOME = -6;
    private static boolean classic;
    private static final float DEPTH = 22, REACH = 61, KNOB_X = 146, KNOB = 28;
    private static final int LIME = 0xFFE9F446, GREEN = 0xFF28DC46;
    private static final String[] SHORT = {"dom", "lun", "mar", "mi\u00e9", "jue", "vie", "s\u00e1b"};
    private static final String[] LONG = {"DOMINGO", "LUNES", "MARTES", "MI\u00c9RCOLES", "JUEVES", "VIERNES", "S\u00c1BADO"};
    private static final String[] MONTH = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio",
        "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
    private static final String[] SHORT_EN = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    private static final String[] LONG_EN = {"SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"};
    private static final String[] MONTH_EN = {"January", "February", "March", "April", "May", "June", "July",
        "August", "September", "October", "November", "December"};
    /** Elige las medidas del diseno guardado: la regla o el clasico. */
    static boolean style(Context c) {
        classic = prefs(c).getBoolean("classic", false);
        TOP = classic ? 44 : 32;
        STEP = classic ? 36 : 18;
        LINE = classic ? 140 : 120;
        HOME = classic ? -3 : -6;
        return classic;
    }

    /** Boton para volver a hoy: en la regla va abajo, en el clasico arriba. */
    static float backLeft() { return classic ? 206 : 202; }
    static float backRight() { return classic ? 292 : 268; }
    static float backTop(float high) { return classic ? 10 : high - 56; }
    static float backBottom(float high) { return classic ? 38 : high - 26; }

    /** Lo que se ve en un momento dado. Los dias se cuentan desde hoy. */
    static final class State {
        State() { first = HOME; }
        float first, knob = 0, change = 1;
        int day = 0, before = 0;
        boolean pressed;
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Map<Integer, List<String[]>> events = new HashMap<Integer, List<String[]>>();
    private boolean allowed, white;
    private int opacity = 100;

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
        style(c);
        white = prefs(c).getBoolean("white", !classic);
        opacity = prefs(c).getInt("opacity", classic ? 80 : 100);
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

    private void text(Canvas c, String s, float x, float y, float size, int color, String face, Paint.Align align) {
        fill(color);
        paint.setTextSize(size);
        paint.setTextAlign(align);
        paint.setTypeface(Typeface.create(face, Typeface.NORMAL));
        c.drawText(s, x, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);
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

    static int rows(float high) { return Math.max(4, (int) ((high - TOP - (classic ? 22 : 24)) / STEP) + 1); }

    void draw(Canvas c, float high, State s) {
        if (classic) {
            drawClassic(c, high, s);
            return;
        }
        int back = white ? 0xFF1C1C1C : 0xFFF4F4F1;
        int ink = white ? 0xFFF5F5F5 : 0xFF1F1F1F, mid = white ? 0xFFBEBEBE : 0xFF4E4E4E, soft = white ? 0xFF828282 : 0xFF7C7C7C;
        int major = white ? 0xFF878787 : 0xFF777777, minor = white ? 0xFF525252 : 0xFFB0B0B0;
        RectF panel = new RectF(0, 0, WIDE, high);
        fill(alpha(back, opacity / 100f));
        c.drawRoundRect(panel, 28, 28, paint);
        stroke(white ? 0x1FFFFFFF : 0x1F000000, 1);
        c.drawRoundRect(panel, 28, 28, paint);

        float knobY = TOP + (s.knob - s.first) * STEP;
        float end = high - 20;

        // la linea con su curva
        Path line = new Path();
        line.moveTo(LINE - bend(10 - knobY), 10);
        for (float y = 12; y <= end; y += 2) line.lineTo(LINE - bend(y - knobY), y);

        // halo verde alrededor de la curva: varios trazos cada vez mas finos
        float[] wide = {40, 31, 23, 16, 10, 6};
        float[] soften = {.05f, .07f, .10f, .15f, .30f, .55f};
        for (int i = 0; i < wide.length; i++) {
            int tone = i < 4 ? GREEN : LIME;
            stroke(0xFF000000, wide[i]);
            paint.setShader(new LinearGradient(0, knobY - 62, 0, knobY + 62,
                new int[] {alpha(tone, 0), alpha(tone, soften[i]), alpha(tone, 0)}, null, Shader.TileMode.CLAMP));
            c.drawPath(line, paint);
        }

        // amarilla junto al boton y apagada lejos de el
        stroke(0xFF000000, 2.4f);
        paint.setShader(new LinearGradient(0, knobY - 190, 0, knobY + 190,
            new int[] {0x66777777, 0xCC9A9E45, LIME, LIME, 0xCC9A9E45, 0x66777777},
            new float[] {0f, .2f, .38f, .62f, .8f, 1f}, Shader.TileMode.CLAMP));
        c.drawPath(line, paint);

        // la regla: una rayita por dia, numero en los lunes y el dia 1
        int chosen = Math.round(s.knob);
        boolean en = com.blackbearblan.widgets.T.en();
        for (int i = (int) Math.floor(s.first) - 1; i <= s.first + rows(high) + 1; i++) {
            float y = TOP + (i - s.first) * STEP;
            if (y < 14 || y > end) continue;
            float fade = Math.max(0, Math.min(1, Math.min(y - 14, end - y) / 28));
            Calendar day = date(i);
            int number = day.get(Calendar.DAY_OF_MONTH);
            boolean big = day.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY || number == 1;
            float x = LINE - bend(y - knobY);
            stroke(alpha(big ? major : minor, fade), big ? 1.6f : 1.1f);
            c.drawLine(x - (big ? 26 : 23), y, x - 10, y, paint);
            if (events.containsKey(i)) {
                fill(alpha(0xFFF2C200, fade));
                c.drawCircle(x - 5.5f, y, 2, paint);
            }
            if (i == chosen)
                text(c, String.valueOf(number), x - 35, y + 6.5f, 18.5f, ink, "sans-serif-medium", Paint.Align.RIGHT);
            else if (big && Math.abs(i - s.knob) > 1.6f)
                text(c, String.valueOf(number), x - 35, y + 6, 16, alpha(mid, fade), "sans-serif-light", Paint.Align.RIGHT);
            if (number == 1)
                text(c, (en ? MONTH_EN : MONTH)[day.get(Calendar.MONTH)].substring(0, 3).toUpperCase(Locale.ROOT),
                    x - 61, y + 3.5f, 10, alpha(white ? 0xFF969F59 : 0xFF6F7A22, fade), "sans-serif-medium", Paint.Align.RIGHT);
        }

        knob(c, knobY, s.pressed);

        // puntos de ajustes
        fill(soft);
        for (int i = 0; i < 3; i++) c.drawCircle(318 + i * 9, 27, 2.4f, paint);

        right(c, high, s, ink, mid, soft);

        // volver a hoy
        if (s.day != 0) {
            RectF button = new RectF(backLeft(), backTop(high), backRight(), backBottom(high));
            fill(white ? 0xFF282828 : 0xFFFFFFFF);
            c.drawRoundRect(button, 15, 15, paint);
            stroke(white ? 0xFFC4E046 : 0xFF8FA51E, 1.2f);
            c.drawRoundRect(button, 15, 15, paint);
            text(c, com.blackbearblan.widgets.T.t("Hoy"), button.centerX(), button.centerY() + 4.8f, 13.5f,
                white ? 0xFFE6F0AA : 0xFF5C6B10, "sans-serif-medium", Paint.Align.CENTER);
        }
    }

    /** El boton redondo con relieve y sus dos flechas. */
    private void knob(Canvas c, float y, boolean pressed) {
        for (int i = 4; i >= 1; i--) {
            fill(0x22000000);
            c.drawCircle(KNOB_X + 3, y + 4, KNOB + i * 1.6f, paint);
        }
        fill(0xFF000000);
        paint.setShader(new LinearGradient(KNOB_X - KNOB, y - KNOB, KNOB_X + KNOB, y + KNOB,
            white ? 0xFF3C3C3C : 0xFFFFFFFF, white ? 0xFF1A1A1A : 0xFFCFCFCB, Shader.TileMode.CLAMP));
        c.drawCircle(KNOB_X, y, KNOB, paint);
        float in = KNOB - 6;
        paint.setShader(new LinearGradient(KNOB_X - in, y - in, KNOB_X + in, y + in,
            white ? (pressed ? 0xFF171717 : 0xFF222222) : 0xFFE4E4E0, white ? (pressed ? 0xFF2E2E2E : 0xFF2A2A2A) : 0xFFF6F6F3, Shader.TileMode.CLAMP));
        c.drawCircle(KNOB_X, y, in, paint);
        fill(pressed ? (white ? 0xFFD7EB78 : 0xFF6F8212) : 0xFF777777);
        for (int way = -1; way <= 1; way += 2) {
            Path arrow = new Path();
            arrow.moveTo(KNOB_X - 7, y + way * 4);
            arrow.lineTo(KNOB_X, y + way * 15.5f);
            arrow.lineTo(KNOB_X + 7, y + way * 4);
            arrow.close();
            c.drawPath(arrow, paint);
        }
    }

    /** El dia elegido en grande, con sus recordatorios. */
    private void right(Canvas c, float high, State s, int ink, int mid, int soft) {
        float x = 202, room = WIDE - x - 14, t = Math.max(0, Math.min(1, s.change));
        float show = .35f + .65f * t;
        float k = Math.max(.62f, Math.min(1, high / 500));
        float top = Math.max(48, high * .24f * k);
        Calendar day = date(s.day);
        int off = s.day;
        boolean en = com.blackbearblan.widgets.T.en();
        String when = off == 0 ? (en ? "TODAY" : "HOY") : off == 1 ? (en ? "TOMORROW" : "MA\u00d1ANA")
            : off == -1 ? (en ? "YESTERDAY" : "AYER")
            : off > 0 ? (en ? "IN " + off + " DAYS" : "EN " + off + " D\u00cdAS")
            : (en ? -off + " DAYS AGO" : "HACE " + -off + " D\u00cdAS");
        text(c, when, x, top, 11.5f, white ? 0xFFC4E046 : 0xFF6F8212, "sans-serif-medium", Paint.Align.LEFT);
        text(c, (en ? LONG_EN : LONG)[day.get(Calendar.DAY_OF_WEEK) - 1], x, top + 22 * k, 14, mid, "sans-serif-light", Paint.Align.LEFT);
        text(c, String.valueOf(day.get(Calendar.DAY_OF_MONTH)), x - 5, top + 119 * k, 109 * k, alpha(ink, show), "sans-serif-thin", Paint.Align.LEFT);
        text(c, (en ? MONTH_EN : MONTH)[day.get(Calendar.MONTH)] + " " + day.get(Calendar.YEAR), x, top + 150 * k, 15.5f, mid, "sans-serif-light", Paint.Align.LEFT);
        stroke(white ? 0xFF3A3A3A : 0xFFD4D4D0, 1);
        c.drawLine(x, top + 173 * k, WIDE - 24, top + 173 * k, paint);

        float y = top + 173 * k + 24;
        List<String[]> list = events.get(s.day);
        if (!allowed) {
            text(c, com.blackbearblan.widgets.T.t("Toca \u00b7\u00b7\u00b7 y permite"), x, y, 12.5f, alpha(soft, show), "sans-serif", Paint.Align.LEFT);
            text(c, com.blackbearblan.widgets.T.t("ver tu calendario"), x, y + 17, 12.5f, alpha(soft, show), "sans-serif", Paint.Align.LEFT);
        } else if (list == null) {
            text(c, com.blackbearblan.widgets.T.t("Nada para este d\u00eda"), x, y, 12.5f, alpha(soft, show), "sans-serif-light", Paint.Align.LEFT);
        } else {
            int fit = Math.max(1, (int) ((backTop(high) - 26 - y) / 42) + 1);
            int shown = Math.min(fit, list.size());
            for (int i = 0; i < shown; i++) {
                text(c, list.get(i)[0], x, y, 10.5f, alpha(soft, show), "sans-serif", Paint.Align.LEFT);
                paint.setTextSize(15);
                paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                String name = cut(list.get(i)[1], room);
                text(c, name, x, y + 18, 15, alpha(ink, show), "sans-serif-medium", Paint.Align.LEFT);
                y += 42;
            }
            if (list.size() > shown) text(c, "+" + (list.size() - shown) + com.blackbearblan.widgets.T.t(" m\u00e1s"), x, y - 6, 11, alpha(soft, show), "sans-serif", Paint.Align.LEFT);
        }
    }

    private void text(Canvas c, String s, float x, float y, float size, int color, boolean bold) {
        fill(color);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        c.drawText(s, x, y, paint);
    }

    /** La curva del diseno clasico, mas ancha. */
    private static float bendClassic(float distance) {
        float d = Math.abs(distance) / 58;
        return d >= 1 ? 0 : 31 * (.5f + .5f * (float) Math.cos(Math.PI * d));
    }

    private void drawClassic(Canvas c, float high, State s) {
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
            float x = LINE - bendClassic(y - knobY);
            stroke(white ? 0x40FFFFFF : 0x30332E70, 1);
            c.drawLine(x - 13, y, x - 5, y, paint);
        }

        // la linea y su curva
        Path line = new Path();
        line.moveTo(LINE, 0);
        for (float y = 0; y <= high; y += 3) line.lineTo(LINE - bendClassic(y - knobY), y);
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
            if (number == 1 && i != 0) label += " " + (com.blackbearblan.widgets.T.en() ? MONTH_EN : MONTH)[day.get(Calendar.MONTH)].substring(0, 3);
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

        rightClassic(c, high, s, ink, soft);

        // volver a hoy
        if (s.day != 0) {
            fill(0xFF332E70);
            c.drawRoundRect(new RectF(backLeft(), backTop(high), backRight(), backBottom(high)), 14, 14, paint);
            // flecha que da la vuelta
            stroke(0xFFFFFFFF, 1.8f);
            float ax = backLeft() + 18, ay = (backTop(high) + backBottom(high)) / 2;
            c.drawArc(new RectF(ax - 6, ay - 6, ax + 6, ay + 6), -60, 280, false, paint);
            c.drawLine(ax + 3, ay - 5.2f, ax + 3.6f, ay - 10, paint);
            c.drawLine(ax + 3, ay - 5.2f, ax + 8, ay - 4, paint);
            text(c, com.blackbearblan.widgets.T.t("Hoy"), backLeft() + 32, ay + 4.8f, 13.5f, 0xFFFFFFFF, true);
        }
    }

    /** El dia elegido en grande: las cifras que cambian suben y aparecen las nuevas. */
    private void rightClassic(Canvas c, float high, State s, int ink, int soft) {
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

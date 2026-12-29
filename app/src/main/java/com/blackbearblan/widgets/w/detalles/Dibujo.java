package com.blackbearblan.widgets.w.detalles;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/** Los dibujos: fondo gris, capsulas, iconos de linea, el widget y la pantalla completa. */
final class Dibujo {
    private Dibujo() {}

    static final class Info {
        boolean en, ready;
        String city = "", date = "", feels = "--", windName = "", wind = "-", humidity = "-", uv = "-", uvName = "",
            visibility = "-", pressure = "-", air = "-", airName = "", sunrise = "--:--", sunset = "--:--",
            temp = "--", max = "-", min = "-", headline = "", note = "";
        /** Texto sobre feels/aire/etc. para las capsulas pequenas. */
        String windNote = "", humidityNote = "", pressureNote = "", airNote = "";
        String[][] day = new String[0][];      // {parte del dia, detalle}
        String[][] hours = new String[0][];    // {hora, temperatura, lluvia}
        float sun = .5f;                       // por donde va el sol, de 0 a 1
        boolean up = true;
        int warmth = 1;                        // -1 frio, 0 templado, 1 calor
    }

    static final int WHITE = 0xFFFFFFFF, SOFT = 0xFFC4C4C6, FAINT = 0xFFA9ABAE;
    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** El gris que se aclara hacia abajo. */
    static void back(Canvas c, float w, float h) {
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(0, 0, 0, h, new int[] {0xFF353536, 0xFF4A4A4C, 0xFF828284}, new float[] {0, .45f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
    }

    private static void fill(Canvas c, RectF r, float radius, int color) {
        p.setColor(color);
        c.drawRoundRect(r, radius, radius, p);
    }

    private static void border(Canvas c, RectF r, float radius, float thick, int color) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(thick);
        p.setColor(color);
        c.drawRoundRect(r, radius, radius, p);
        p.setStyle(Paint.Style.FILL);
    }

    private static void glow(Canvas c, RectF r, float radius, float x, float y, float size, int color) {
        c.save();
        Path clip = new Path();
        clip.addRoundRect(r, radius, radius, Path.Direction.CW);
        c.clipPath(clip);
        p.setColor(0xFF000000);
        p.setShader(new RadialGradient(x, y, size, color, color & 0xFFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, size, p);
        p.setShader(null);
        c.restore();
    }

    private static void font(float size, int color, boolean bold) {
        p.setColor(color);
        p.setTextSize(size);
        p.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
    }

    private static float text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align) {
        font(size, color, bold);
        p.setTextAlign(align);
        c.drawText(s, x, y, p);
        return p.measureText(s);
    }

    /** Letras separadas, como el nombre de la ciudad en la capsula. */
    private static void spaced(Canvas c, String s, float x, float y, float size, int color, float gap) {
        for (int i = 0; i < s.length(); i++) {
            String one = s.substring(i, i + 1);
            x += text(c, one, x, y, size, color, false, Paint.Align.LEFT) + gap;
        }
    }

    /** Parte el texto en lineas; devuelve donde acaba. Con c nulo solo mide. */
    static float wrap(Canvas c, String s, float x, float y, float wide, float size, float line, int color, boolean bold) {
        font(size, color, bold);
        p.setTextAlign(Paint.Align.LEFT);
        String now = "";
        for (String word : s.split(" ")) {
            String next = now.isEmpty() ? word : now + " " + word;
            if (!now.isEmpty() && p.measureText(next) > wide) {
                if (c != null) c.drawText(now, x, y, p);
                y += line;
                now = word;
            } else now = next;
        }
        if (c != null && !now.isEmpty()) c.drawText(now, x, y, p);
        return y + line;
    }

    // ---- iconos de linea, en una caja de 22 x 22 centrada en (x, y) ----

    static final int THERMO = 0, WIND = 1, DROP = 2, SUN = 3, EYE = 4, PRESSURE = 5, LEAF = 6, RISE = 7, SET = 8, INFO = 9, CLOSE = 10;

    static void icon(Canvas c, int what, float x, float y, float u, int color) {
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.7f * u);
        p.setStrokeCap(Paint.Cap.ROUND);
        Path q = new Path();
        if (what == THERMO) {
            q.moveTo(x - 2.8f * u, y + 2 * u);
            q.lineTo(x - 2.8f * u, y - 8 * u);
            q.cubicTo(x - 2.8f * u, y - 11.5f * u, x + 2.8f * u, y - 11.5f * u, x + 2.8f * u, y - 8 * u);
            q.lineTo(x + 2.8f * u, y + 2 * u);
            q.cubicTo(x + 8 * u, y + 6 * u, x + 5 * u, y + 11 * u, x, y + 11 * u);
            q.cubicTo(x - 5 * u, y + 11 * u, x - 8 * u, y + 6 * u, x - 2.8f * u, y + 2 * u);
            c.drawPath(q, p);
            c.drawCircle(x, y + 6 * u, 1.6f * u, p);
            c.drawLine(x, y + 4 * u, x, y - 3 * u, p);
        } else if (what == WIND) {
            q.moveTo(x - 10 * u, y - 4 * u);
            q.lineTo(x + 3 * u, y - 4 * u);
            q.cubicTo(x + 9 * u, y - 4 * u, x + 7 * u, y - 12 * u, x + 1 * u, y - 8.5f * u);
            q.moveTo(x - 10 * u, y + 1 * u);
            q.lineTo(x + 7 * u, y + 1 * u);
            q.cubicTo(x + 12 * u, y + 1 * u, x + 11 * u, y + 7 * u, x + 6 * u, y + 5 * u);
            q.moveTo(x - 10 * u, y + 7 * u);
            q.lineTo(x, y + 7 * u);
            c.drawPath(q, p);
        } else if (what == DROP) {
            q.moveTo(x, y - 11 * u);
            q.cubicTo(x + 3 * u, y - 6 * u, x + 8.5f * u, y - 2 * u, x + 8.5f * u, y + 3 * u);
            q.cubicTo(x + 8.5f * u, y + 14 * u, x - 8.5f * u, y + 14 * u, x - 8.5f * u, y + 3 * u);
            q.cubicTo(x - 8.5f * u, y - 2 * u, x - 3 * u, y - 6 * u, x, y - 11 * u);
            q.moveTo(x - 8 * u, y + 4 * u);
            q.cubicTo(x - 2 * u, y, x + 2 * u, y + 7 * u, x + 8 * u, y + 2 * u);
            c.drawPath(q, p);
        } else if (what == SUN) {
            c.drawCircle(x, y, 4.6f * u, p);
            for (int i = 0; i < 8; i++) {
                float cos = (float) Math.cos(i * Math.PI / 4), sin = (float) Math.sin(i * Math.PI / 4);
                c.drawLine(x + cos * 8 * u, y + sin * 8 * u, x + cos * 10.5f * u, y + sin * 10.5f * u, p);
            }
        } else if (what == EYE) {
            q.moveTo(x - 11 * u, y + u);
            q.cubicTo(x - 5 * u, y - 8 * u, x + 5 * u, y - 8 * u, x + 11 * u, y + u);
            q.cubicTo(x + 5 * u, y + 10 * u, x - 5 * u, y + 10 * u, x - 11 * u, y + u);
            c.drawPath(q, p);
            c.drawCircle(x, y + u, 3.6f * u, p);
            c.drawLine(x, y - 9 * u, x, y - 11 * u, p);
            c.drawLine(x - 7 * u, y - 7 * u, x - 8 * u, y - 9 * u, p);
            c.drawLine(x + 7 * u, y - 7 * u, x + 8 * u, y - 9 * u, p);
        } else if (what == PRESSURE) {
            c.drawLine(x, y - 11 * u, x, y - 3 * u, p);
            c.drawLine(x - 3.5f * u, y - 6.5f * u, x, y - 3 * u, p);
            c.drawLine(x + 3.5f * u, y - 6.5f * u, x, y - 3 * u, p);
            for (int i = 0; i < 2; i++) {
                float at = y + (2 + i * 7) * u;
                q.moveTo(x - 10 * u, at);
                q.cubicTo(x - 4 * u, at - 4 * u, x + 3 * u, at + 4 * u, x + 10 * u, at);
            }
            c.drawPath(q, p);
        } else if (what == LEAF) {
            q.moveTo(x - 8 * u, y + 9 * u);
            q.cubicTo(x - 11 * u, y - 5 * u, x, y - 10 * u, x + 10 * u, y - 10 * u);
            q.cubicTo(x + 10 * u, y + 3 * u, x + 3 * u, y + 11 * u, x - 8 * u, y + 7 * u);
            q.moveTo(x - 10 * u, y + 11 * u);
            q.cubicTo(x - 4 * u, y + 2 * u, x, y, x + 4 * u, y - 3 * u);
            c.drawPath(q, p);
        } else if (what == RISE || what == SET) {
            c.drawLine(x - 11 * u, y + 9 * u, x + 11 * u, y + 9 * u, p);
            c.drawArc(new RectF(x - 6 * u, y, x + 6 * u, y + 12 * u), 180, 180, false, p);
            c.drawLine(x - 10 * u, y + 4 * u, x - 8 * u, y + 5 * u, p);
            c.drawLine(x + 10 * u, y + 4 * u, x + 8 * u, y + 5 * u, p);
            float tip = what == RISE ? y - 11 * u : y - 4 * u, back = what == RISE ? 3.5f * u : -3.5f * u;
            c.drawLine(x, y - 11 * u, x, y - 4 * u, p);
            c.drawLine(x - 3.5f * u, tip + back, x, tip, p);
            c.drawLine(x + 3.5f * u, tip + back, x, tip, p);
        } else if (what == INFO) {
            c.drawCircle(x, y, 10 * u, p);
            c.drawLine(x, y - u, x, y + 5 * u, p);
            c.drawLine(x, y - 5 * u, x, y - 4.6f * u, p);
        } else {
            c.drawLine(x - 6 * u, y - 6 * u, x + 6 * u, y + 6 * u, p);
            c.drawLine(x + 6 * u, y - 6 * u, x - 6 * u, y + 6 * u, p);
        }
        p.setStyle(Paint.Style.FILL);
    }

    // ---- widget ----

    static void widget(Canvas c, float w, float h, Info s) {
        float k = Math.min(w / 360f, h / 600f), u = h / 600f;
        c.save();
        Path edge = new Path();
        edge.addRoundRect(new RectF(0, 0, w, h), 30 * k, 30 * k, Path.Direction.CW);
        c.clipPath(edge);
        back(c, w, h);
        c.restore();

        float side = 14 * k, gap = 10 * k, mid = w / 2, radius = 22 * k;
        text(c, s.en ? "Weather details" : "Detalles del tiempo", side + 12 * k, 28 * u, 14 * k, SOFT, true, Paint.Align.LEFT);
        text(c, s.city, w - side - 38 * k, 28 * u, 11.5f * k, FAINT, false, Paint.Align.RIGHT);
        icon(c, INFO, w - side - 14 * k, 23 * u, k * 1.05f, WHITE);

        float top = 44 * u, row = 112 * u;
        int[] icons = {THERMO, WIND, DROP, SUN, EYE, PRESSURE};
        String[] names = {s.en ? "Feels like" : "Sensaci\u00f3n", s.windName, s.en ? "Humidity" : "Humedad", "UV",
            s.en ? "Visibility" : "Visibilidad", s.en ? "Air pressure" : "Presi\u00f3n"};
        String[] big = {s.feels, s.wind, s.humidity, s.uv, s.visibility, s.pressure};
        String[] tail = {"\u00b0", "km/h", "%", s.uvName, "km", "hPa"};
        for (int i = 0; i < 6; i++) {
            float x = i % 2 == 0 ? side : mid + gap / 2, y = top + (i / 2) * row;
            RectF r = new RectF(x, y, i % 2 == 0 ? mid - gap / 2 : w - side, y + row - gap);
            fill(c, r, radius, 0x24000000);
            fill(c, r, radius, 0x14FFFFFF);
            if (i == 0 && s.warmth != 0) glow(c, r, radius, r.left + r.width() * .52f, r.top + r.height() * .5f,
                r.width() * .42f, s.warmth > 0 ? 0x6AB0302C : 0x6A2C62B0);
            if (i == 3 && s.ready) beam(c, r, radius);
            float left = r.left + 15 * k, tall = r.height();
            icon(c, icons[i], left + 9 * k, r.top + tall * .22f, k * .95f, WHITE);
            text(c, names[i], left, r.top + tall * .54f, 12.5f * k, SOFT, false, Paint.Align.LEFT);
            float used = text(c, big[i], left, r.top + tall * .86f, Math.min(27 * k, tall * .28f), WHITE, true, Paint.Align.LEFT);
            text(c, tail[i], left + used + 3 * k, r.top + tall * .86f, (i == 0 ? 24 : 14) * k, WHITE, true, Paint.Align.LEFT);
        }

        // calidad del aire
        RectF a = new RectF(side, top + 3 * row, w - side, top + 3 * row + 56 * u);
        fill(c, a, radius, 0x24000000);
        fill(c, a, radius, 0x14FFFFFF);
        icon(c, LEAF, a.left + 25 * k, a.centerY(), k * .95f, WHITE);
        text(c, s.en ? "Air quality" : "Calidad del aire", a.left + 46 * k, a.centerY() + 4.5f * k, 12.5f * k, SOFT, false, Paint.Align.LEFT);
        font(13 * k, WHITE, true);
        float wide = p.measureText(s.airName);
        text(c, s.airName, a.right - 16 * k, a.centerY() + 5 * k, 13 * k, WHITE, true, Paint.Align.RIGHT);
        text(c, s.air, a.right - 24 * k - wide, a.centerY() + 8 * k, 22 * k, WHITE, true, Paint.Align.RIGHT);

        sunCard(c, new RectF(side, a.bottom + gap, w - side, h - 12 * k), radius, k, s);
    }

    /** El destello blanco de la casilla UV. */
    private static void beam(Canvas c, RectF r, float radius) {
        c.save();
        Path clip = new Path();
        clip.addRoundRect(r, radius, radius, Path.Direction.CW);
        c.clipPath(clip);
        float len = r.width() * .8f;
        c.rotate(-40, r.right, r.top);
        p.setColor(0xFF000000);
        for (int i = 0; i < 6; i++) {
            float half = r.height() * (.035f + i * .028f);
            p.setShader(new LinearGradient(r.right - len, r.top, r.right, r.top, 0x00FFFFFF, i == 0 ? 0x80FFFFFF : 0x22FFFFFF, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(r.right - len, r.top - half, r.right + len * .35f, r.top + half), p);
        }
        p.setShader(null);
        c.restore();
    }

    private static void sunCard(Canvas c, RectF r, float radius, float k, Info s) {
        fill(c, r, radius, 0x24000000);
        fill(c, r, radius, 0x14FFFFFF);
        float left = r.left + 18 * k, right = r.right - 18 * k;
        icon(c, RISE, left + 11 * k, r.top + 22 * k, k * .95f, WHITE);
        icon(c, SET, right - 11 * k, r.top + 22 * k, k * .95f, WHITE);
        float base = r.bottom - Math.min(52 * k, r.height() * .36f), from = r.left + 34 * k, to = r.right - 34 * k, peak = r.top + r.height() * .24f;
        // el arco: media elipse
        float rx = (to - from) / 2, ry = base - peak;
        Path dome = new Path();
        dome.moveTo(from, base);
        dome.cubicTo(from, base - ry * 1.333f * 1f, to, base - ry * 1.333f, to, base);
        p.setColor(0xFF000000);
        p.setShader(new LinearGradient(0, peak, 0, base - ry * .12f, 0x3CFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawPath(dome, p);
        p.setShader(new LinearGradient(0, peak, 0, base, 0x80FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.3f * k);
        c.drawPath(dome, p);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        if (s.up) {
            // el punto sigue la misma curva
            float t = Math.max(.04f, Math.min(.96f, s.sun)), m = 1 - t;
            float x = from * (m * m * m + 3 * m * m * t) + to * (3 * m * t * t + t * t * t);
            float y = base - ry * 1.333f * 3 * m * t * (m + t);
            glow(c, r, radius, x, y, 30 * k, 0x80FF9A1F);
            p.setColor(0xFF000000);
            p.setShader(new RadialGradient(x + 2 * k, y + 2 * k, 11 * k, 0xFFFF4A00, 0xFFFF9D20, Shader.TileMode.CLAMP));
            c.drawCircle(x, y, 9.5f * k, p);
            p.setShader(null);
        }
        float low = r.bottom - 34 * k;
        text(c, s.en ? "Sunrise" : "Amanecer", left, low, 12 * k, SOFT, false, Paint.Align.LEFT);
        text(c, s.sunrise, left, low + 22 * k, 15 * k, WHITE, true, Paint.Align.LEFT);
        text(c, s.en ? "Sunset" : "Atardecer", right, low, 12 * k, SOFT, false, Paint.Align.RIGHT);
        text(c, s.sunset, right, low + 22 * k, 15 * k, WHITE, true, Paint.Align.RIGHT);
    }

    // ---- pantalla completa ----

    /** La capsula de cristal: relleno gris claro, borde fino y luz arriba a la izquierda. */
    private static void capsule(Canvas c, RectF r, float radius, float d) {
        if (c == null) return;
        fill(c, r, radius, 0x1AFFFFFF);
        glow(c, r, radius, r.left + r.width() * .12f, r.top + 20 * d, r.width() * .62f, 0x26FFFFFF);
        border(c, r, radius, d, 0x2BFFFFFF);
    }

    /** Dibuja la pagina (con c nulo solo mide) y devuelve su alto. d = puntos por unidad. */
    static float page(Canvas c, float w, float d, float top, Info s) {
        float side = 20 * d, pad = 24 * d, inner = w - 2 * side - 2 * pad, radius = 40 * d;
        float y = top + 16 * d;
        float nameEnd = wrap(c, s.city, side + 2 * d, y + 30 * d, w * .55f, 30 * d, 34 * d, WHITE, true) - 34 * d;
        if (c != null) {
            int comma = s.date.indexOf('|');
            text(c, comma < 0 ? s.date : s.date.substring(0, comma), w - side, y + 56 * d, 12 * d, SOFT, false, Paint.Align.RIGHT);
            if (comma >= 0) text(c, s.date.substring(comma + 1), w - side, y + 73 * d, 12 * d, SOFT, false, Paint.Align.RIGHT);
            icon(c, CLOSE, w - side - 10 * d, y + 16 * d, d, WHITE);
        }
        y = Math.max(nameEnd, y + 76 * d) + 24 * d;

        // capsula grande: se mide primero para saber su alto
        float height = big(null, side + pad, y, inner, d, s, w - side - pad) - y;
        capsule(c, new RectF(side, y, w - side, y + height), radius, d);
        if (c != null) big(c, side + pad, y, inner, d, s, w - side - pad);
        y += height + 14 * d;

        // las horas
        RectF hr = new RectF(side, y, w - side, y + 118 * d);
        capsule(c, hr, 32 * d, d);
        if (c != null && s.hours.length > 0) {
            float step = (hr.width() - 20 * d) / s.hours.length;
            for (int i = 0; i < s.hours.length; i++) {
                float x = hr.left + 10 * d + step * (i + .5f);
                text(c, s.hours[i][0], x, hr.top + 30 * d, 11.5f * d, SOFT, false, Paint.Align.CENTER);
                text(c, s.hours[i][1], x, hr.top + 64 * d, 19 * d, WHITE, true, Paint.Align.CENTER);
                icon(c, DROP, x, hr.top + 82 * d, d * .42f, FAINT);
                text(c, s.hours[i][2], x, hr.top + 104 * d, 11 * d, SOFT, false, Paint.Align.CENTER);
            }
        }
        y += 132 * d;

        int[] icons = {PRESSURE, WIND, LEAF, DROP};
        String[] names = {s.en ? "PRESSURE" : "PRESI\u00d3N", s.en ? "WIND" : "VIENTO", s.en ? "AIR" : "AIRE", s.en ? "HUMIDITY" : "HUMEDAD"};
        String[] values = {s.pressure, s.wind, s.air, s.humidity};
        String[] units = {" hPa", " km/h", "", " %"};
        String[] notes = {s.pressureNote, s.windNote, s.airNote, s.humidityNote};
        float half = (w - 2 * side - 12 * d) / 2;
        for (int i = 0; i < 4; i += 2) {
            float tall = 0;
            for (int j = i; j < i + 2; j++)
                tall = Math.max(tall, wrap(null, notes[j], 0, 108 * d, half - 36 * d, 12.5f * d, 18 * d, SOFT, false) + 8 * d);
            tall = Math.max(tall, 142 * d);
            for (int j = i; j < i + 2; j++) {
                float x = side + (j - i) * (half + 12 * d);
                capsule(c, new RectF(x, y, x + half, y + tall), 32 * d, d);
                if (c == null) continue;
                icon(c, icons[j], x + 26 * d, y + 28 * d, d * .68f, SOFT);
                spaced(c, names[j], x + 40 * d, y + 32 * d, 10.5f * d, FAINT, 2.2f * d);
                float used = text(c, values[j], x + 18 * d, y + 74 * d, 30 * d, WHITE, true, Paint.Align.LEFT);
                text(c, units[j], x + 18 * d + used, y + 74 * d, 14 * d, WHITE, true, Paint.Align.LEFT);
                wrap(c, notes[j], x + 18 * d, y + 102 * d, half - 36 * d, 12.5f * d, 18 * d, SOFT, false);
            }
            y += tall + 12 * d;
        }
        return y + 20 * d;
    }

    private static float big(Canvas c, float x, float y, float inner, float d, Info s, float right) {
        if (c != null) {
            icon(c, SUN, x + 9 * d, y + 34 * d, d * .75f, SOFT);
            spaced(c, s.city.toUpperCase(), x + 28 * d, y + 39 * d, 12 * d, FAINT, 3.2f * d);
            fill(c, new RectF(right - 58 * d, y + 20 * d, right, y + 48 * d), 14 * d, 0xE8FFFFFF);
            text(c, s.en ? "TODAY" : "HOY", right - 29 * d, y + 38.5f * d, 11 * d, 0xFF333336, true, Paint.Align.CENTER);
        }
        float at = wrap(c, s.headline, x, y + 84 * d, inner, 21 * d, 29 * d, WHITE, true);
        at = wrap(c, s.note, x, at + 6 * d, inner, 14 * d, 20 * d, SOFT, false);
        for (String[] part : s.day) {
            at += 12 * d;
            if (c != null) text(c, part[0], x, at, 14 * d, WHITE, true, Paint.Align.LEFT);
            at = wrap(c, part[1], x, at + 21 * d, inner, 13.5f * d, 20 * d, SOFT, false) - 4 * d;
        }
        at += 36 * d;
        if (c != null) {
            float used = text(c, s.temp + "\u00b0", x, at, 40 * d, WHITE, true, Paint.Align.LEFT);
            text(c, "\u2191 " + s.max + "\u00b0   \u2193 " + s.min + "\u00b0", x + used + 16 * d, at, 15 * d, SOFT, false, Paint.Align.LEFT);
        }
        return at + 28 * d;
    }
}

package com.blackbearblan.widgets.w.reloj;

import android.graphics.*;
import java.util.Calendar;

/** Las esferas propias. Todo se dibuja en un lienzo de 900 x 900. */
final class Esferas {
    static final String[] NAMES = {"Ne\u00f3n", "Digital", "Cinta de horas", "Veloc\u00edmetro", "Deportiva", "Aurora", "Negro mate"};
    private static final String[] DAYS = {"DOM", "LUN", "MAR", "MI\u00c9", "JUE", "VIE", "S\u00c1B"};
    private static final String[] DAYS_EN = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};

    private final Canvas c;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    private Esferas(Canvas canvas) { c = canvas; }

    /**
     * minutes = minutos desde medianoche que se muestran. label null = sin alarma:
     * en su sitio va la informacion normal.
     */
    static void draw(Canvas canvas, int face, float hourAngle, float minuteAngle, float minutes, int color,
                     int battery, String label, String time) {
        Esferas e = new Esferas(canvas);
        float m = ((minutes % 1440) + 1440) % 1440;
        switch (face) {
            case 1: e.digital(m, color, battery, label, time); break;
            case 2: e.tape(m, color, label, time); break;
            case 3: e.gauge(m, color, label, time); break;
            case 4: e.sport(hourAngle, minuteAngle, color, battery, label, time); break;
            case 5: e.aurora(hourAngle, minuteAngle, color, label, time); break;
            default: e.matte(hourAngle, minuteAngle, color, label, time); break;
        }
    }

    private static String two(int v) { return (v < 10 ? "0" : "") + v; }

    private void fill(int color) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
    }

    private void stroke(int color, float width) {
        fill(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
    }

    private static int alpha(int color, int a) { return (color & 0xFFFFFF) | (a << 24); }

    private void text(String s, float x, float y, float size, int color, boolean bold) {
        fill(color);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif-light", Typeface.NORMAL));
        p.setTextSize(size);
        c.drawText(s, x, y, p);
    }

    private static float x(float deg, float r) { return 450 + r * (float) Math.sin(Math.toRadians(deg)); }
    private static float y(float deg, float r) { return 450 - r * (float) Math.cos(Math.toRadians(deg)); }

    private void spoke(float deg, float from, float to, int color, float width) {
        stroke(color, width);
        c.drawLine(x(deg, from), y(deg, from), x(deg, to), y(deg, to), p);
    }

    private void disc(int inner, int outer) {
        fill(0xFF000000);
        p.setShader(new RadialGradient(450, 380, 520, new int[] {inner, outer}, new float[] {0, 1},
            Shader.TileMode.CLAMP));
        c.drawCircle(450, 450, 430, p);
        p.setShader(null);
    }

    private boolean alarm(float top, int color, String label, String time) {
        if (label == null) return false;
        text(label, 450, top, 42, color, true);
        if (time != null) text(time, 450, top + 54, 46, 0xFFF2F4F7, true);
        return true;
    }

    private void digital(float m, int color, int battery, String label, String time) {
        disc(0xFF171B22, 0xFF050608);
        // puntos que se van encendiendo con los minutos
        int minute = (int) m % 60;
        for (int i = 0; i < 60; i++) {
            fill(i <= minute ? color : 0xFF2A2F38);
            c.drawCircle(x(i * 6, 398), y(i * 6, 398), i % 5 == 0 ? 9 : 5, p);
        }
        Calendar d = Calendar.getInstance();
        text((com.blackbearblan.widgets.T.en() ? DAYS_EN : DAYS)[d.get(Calendar.DAY_OF_WEEK) - 1] + " " + d.get(Calendar.DAY_OF_MONTH), 450, 190, 46, 0xFF9AA3AF, true);
        text(two((int) m / 60), 450, 420, 230, 0xFFF5F7FA, true);
        text(two(minute), 450, 620, 230, color, false);
        if (!alarm(690, color, label, time)) {
            stroke(0xFF2A2F38, 16);
            c.drawLine(350, 720, 550, 720, p);
            stroke(color, 16);
            c.drawLine(350, 720, 350 + 2 * Math.max(1, battery), 720, p);
            text(battery + " %", 450, 780, 34, 0xFF9AA3AF, false);
        }
    }

    private void tape(float m, int color, String label, String time) {
        disc(0xFF22262D, 0xFF0A0B0E);
        float hours = m / 60f;
        int h = (int) hours;
        text(two(h) + ":" + two((int) m % 60), 450, 330, 190, 0xFFF5F7FA, false);
        // una regla que se desliza bajo la marca central
        for (int i = -16; i <= 16; i++) {
            int quarter = (int) Math.floor(hours * 4) + i;
            float px = 450 + (quarter / 4f - hours) * 190;
            if (px < 80 || px > 820) continue;
            int fade = (int) (255 * Math.max(0, 1 - Math.abs(px - 450) / 390));
            boolean whole = ((quarter % 4) + 4) % 4 == 0;
            stroke(alpha(0xC9CFD8, fade), whole ? 7 : 4);
            c.drawLine(px, 420, px, whole ? 490 : 455, p);
            if (whole) text(two((((quarter / 4) % 24) + 24) % 24), px, 560, 52, alpha(0xC9CFD8, fade), false);
        }
        stroke(color, 10);
        c.drawLine(450, 390, 450, 505, p);
        if (!alarm(660, color, label, time)) {
            Calendar d = Calendar.getInstance();
            text((com.blackbearblan.widgets.T.en() ? DAYS_EN : DAYS)[d.get(Calendar.DAY_OF_WEEK) - 1] + " \u00b7 " + d.get(Calendar.DAY_OF_MONTH), 450, 690, 46, 0xFF8B93A0, false);
        }
    }

    private void gauge(float m, int color, String label, String time) {
        disc(0xFF10151C, 0xFF030405);
        float hours = m / 60f;
        int minute = (int) m % 60;
        // arco exterior: las 24 horas; arco interior: los minutos
        RectF outer = new RectF(70, 70, 830, 830), inner = new RectF(140, 140, 760, 760);
        stroke(0xFF252B34, 26);
        c.drawArc(outer, 135, 270, false, p);
        stroke(color, 26);
        c.drawArc(outer, 135, Math.max(1, 270 * hours / 24), false, p);
        stroke(0xFF1B2028, 10);
        c.drawArc(inner, 135, 270, false, p);
        stroke(0xFFE7EBF0, 10);
        c.drawArc(inner, 135, Math.max(1, 270 * minute / 60f), false, p);
        for (int i = 0; i <= 24; i += 4) {
            float a = 225 + 270 * i / 24f;
            text(String.valueOf(i), x(a, 262), y(a, 262) + 14, 38, 0xFF7D8694, false);
        }
        text(two((int) hours) + ":" + two(minute), 450, 500, 165, 0xFFF5F7FA, true);
        if (!alarm(590, color, label, time)) text(com.blackbearblan.widgets.T.en() ? "TIME" : "HORA", 450, 590, 36, 0xFF7D8694, true);
    }

    private void sport(float hourAngle, float minuteAngle, int color, int battery, String label, String time) {
        disc(0xFF1A2230, 0xFF05070A);
        for (int i = 0; i < 60; i++)
            spoke(i * 6, i % 5 == 0 ? 368 : 392, 408, i % 5 == 0 ? 0xFFE7EBF0 : 0xFF4B5566, i % 5 == 0 ? 10 : 4);
        Calendar d = Calendar.getInstance();
        // dos esferas pequenas: bateria y fecha
        stroke(0xFF2A3342, 14);
        c.drawCircle(285, 450, 92, p);
        stroke(color, 14);
        c.drawArc(new RectF(193, 358, 377, 542), -90, 3.6f * Math.max(1, battery), false, p);
        text(battery + "%", 285, 465, 44, 0xFFF2F4F7, true);
        stroke(0xFF2A3342, 14);
        c.drawCircle(615, 450, 92, p);
        text((com.blackbearblan.widgets.T.en() ? DAYS_EN : DAYS)[d.get(Calendar.DAY_OF_WEEK) - 1], 615, 432, 34, color, true);
        text(String.valueOf(d.get(Calendar.DAY_OF_MONTH)), 615, 490, 60, 0xFFF2F4F7, false);
        alarm(RelojArte.above(hourAngle, minuteAngle) ? 220 : 620, color, label, time);
        spoke(hourAngle, -40, 215, 0xFFF2F4F7, 18);
        spoke(minuteAngle, -50, 340, 0xFFF2F4F7, 11);
        fill(color);
        c.drawCircle(450, 450, 22, p);
        fill(0xFF05070A);
        c.drawCircle(450, 450, 8, p);
    }

    private void aurora(float hourAngle, float minuteAngle, int color, String label, String time) {
        disc(0xFF141226, 0xFF040309);
        int[] tones = {color, 0x7C5CFF, 0x22D3EE};
        // manchas de luz suaves que acompanan a las agujas
        float[] turns = {minuteAngle, hourAngle + 140, minuteAngle + 250};
        for (int i = 0; i < 3; i++) {
            float px = x(turns[i], 190), py = y(turns[i], 190);
            fill(0xFF000000);
            p.setShader(new RadialGradient(px, py, 250, new int[] {alpha(tones[i], 110), alpha(tones[i], 0)},
                new float[] {0, 1}, Shader.TileMode.CLAMP));
            c.drawCircle(450, 450, 430, p);
            p.setShader(null);
        }
        for (int i = 0; i < 4; i++) spoke(i * 90, 370, 404, 0xB3FFFFFF, 6);
        alarm(RelojArte.above(hourAngle, minuteAngle) ? 220 : 620, 0xFFFFFFFF, label, time);
        spoke(hourAngle, 0, 205, 0xFFFFFFFF, 16);
        spoke(minuteAngle, 0, 325, 0xFFFFFFFF, 8);
        fill(0xFFFFFFFF);
        c.drawCircle(450, 450, 16, p);
    }

    private void matte(float hourAngle, float minuteAngle, int color, String label, String time) {
        disc(0xFF2B2D31, 0xFF141518);
        stroke(0xFF0A0B0D, 26);
        c.drawCircle(450, 450, 416, p);
        stroke(0x66FFFFFF, 3);
        c.drawArc(new RectF(22, 22, 878, 878), 180, 100, false, p);
        for (int i = 0; i < 12; i++) {
            // marcas en relieve: sombra, cuerpo y filo de luz
            float a = i * 30, far = i % 3 == 0 ? 300 : 335;
            stroke(0x88000000, 22);
            c.drawLine(x(a, far) + 10, y(a, far) + 12, x(a, 378) + 10, y(a, 378) + 12, p);
            spoke(a, far, 378, 0xFF45484F, 20);
            spoke(a, far, 378, 0x55FFFFFF, 4);
        }
        alarm(RelojArte.above(hourAngle, minuteAngle) ? 220 : 620, color, label, time);
        stroke(0x77000000, 20);
        c.drawLine(462, 466, x(hourAngle, 210) + 12, y(hourAngle, 210) + 16, p);
        stroke(0x66000000, 13);
        c.drawLine(466, 472, x(minuteAngle, 320) + 16, y(minuteAngle, 320) + 22, p);
        spoke(hourAngle, -45, 215, 0xFF0C0D10, 20);
        spoke(hourAngle, 0, 212, 0x44FFFFFF, 3);
        spoke(minuteAngle, -70, 325, 0xFF9DA3AD, 10);
        fill(color);
        c.drawCircle(450, 450, 18, p);
    }
}

package com.blackbearblan.widgets.w.med;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Mosaico de tarjetas y su animacion. Se dibuja en una hoja de 915 x 977 puntos. */
final class Bento {
    static final float W = 915, H = 977;
    static final long END = 5200;
    static final int CHART = 0, DATE = 1, DAYS = 2, MAIL = 3, SOUND = 4, VOLUME = 5, PERMS = 6, CALLS = 7, BATTERY = 8, STORAGE = 9, CLOSE = 10;
    static final RectF[] AREA = {
        new RectF(3, 8, 435, 438), new RectF(465, 30, 735, 150), new RectF(750, 2, 912, 168), new RectF(461, 189, 824, 438),
        new RectF(848, 185, 912, 249), new RectF(849, 258, 912, 438), new RectF(3, 460, 161, 723), new RectF(178, 460, 590, 723),
        new RectF(612, 460, 912, 723), new RectF(3, 748, 397, 977), new RectF(797, 804, 905, 912)};

    private static final int MINT = 0xFFACE3C4, CARD = 0xFF1E1E1E, LIFT = 0xFF2D2D2D, WHITE = 0xFFF4F4F4, GREY = 0xFF8A8A8A, INK = 0xFF15201A;

    // datos del telefono
    String city = com.blackbearblan.widgets.T.t("Tu ciudad"), weekday = "", month = "";
    float[] temps = new float[0];
    int day = 1, daysInMonth = 30, battery, storage, missed;
    boolean charging, callsAllowed, mailAllowed;
    String[][] mails = new String[0][];
    String caller = "", when = "";
    float volume;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private float fade = 1;

    private static float ease(long t, long from, long length) {
        float x = Math.max(0, Math.min(1, (t - from) / (float) length));
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }

    private static float smooth(long t, long from, long length) {
        float x = Math.max(0, Math.min(1, (t - from) / (float) length));
        return x < .5f ? 4 * x * x * x : 1 - (-2 * x + 2) * (-2 * x + 2) * (-2 * x + 2) / 2;
    }

    private int tint(int color) {
        return (color & 0x00FFFFFF) | ((int) (((color >>> 24) & 255) * fade) << 24);
    }

    private void box(Canvas c, float l, float t, float right, float b, float radius, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(tint(color));
        r.set(l, t, right, b);
        c.drawRoundRect(r, radius, radius, p);
    }

    private void dot(Canvas c, float x, float y, float radius, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(tint(color));
        c.drawCircle(x, y, radius, p);
    }

    private void line(Canvas c, float x1, float y1, float x2, float y2, float width, int color) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(tint(color));
        c.drawLine(x1, y1, x2, y2, p);
    }

    private void write(Canvas c, String s, float x, float y, float size, int color, boolean bold, float max) {
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(size);
        p.setFakeBoldText(bold);
        p.setColor(tint(color));
        if (p.measureText(s) > max) {
            while (s.length() > 1 && p.measureText(s + "\u2026") > max) s = s.substring(0, s.length() - 1);
            s = s + "\u2026";
        }
        c.drawText(s, x, y, p);
        p.setFakeBoldText(false);
    }

    void draw(Canvas c, long t) {
        // las tarjetas llegan desde fuera, una detras de otra
        long[] start = {0, 2750, 2650, 2850, 3300, 3400, 2900, 2800, 2600, 2950, 3600};
        for (int id = DATE; id <= CLOSE; id++) {
            float in = ease(t, start[id], 1100);
            if (in <= 0) continue;
            RectF a = AREA[id];
            float cx = a.centerX(), cy = a.centerY(), scale = .72f + .28f * in;
            c.save();
            c.translate(cx + (cx - W / 2) * .9f * (1 - in), cy + (cy - H / 2) * .9f * (1 - in));
            c.scale(scale, scale);
            c.translate(-cx, -cy);
            fade = in;
            card(c, id, t);
            c.restore();
        }
        // la primera tarjeta empieza grande en el centro y se encoge a su esquina
        float zoom = smooth(t, 2100, 1200);
        float scale = 2.05f - 1.05f * zoom;
        RectF a = AREA[CHART];
        float cx = W / 2 + (a.centerX() - W / 2) * zoom, cy = H / 2 + (a.centerY() - H / 2) * zoom;
        c.save();
        c.translate(cx, cy);
        c.scale(scale, scale);
        c.translate(-a.centerX(), -a.centerY());
        fade = ease(t, 0, 300);
        chart(c, t);
        c.restore();
        fade = 1;
    }

    private void chart(Canvas c, long t) {
        box(c, 3, 8, 435, 438, 30, CARD);
        float shown = ease(t, 1300, 600);
        float keep = fade;
        fade = keep * shown;
        write(c, city, 36, 66 + 14 * (1 - shown), 23, WHITE, false, 370);
        fade = keep * ease(t, 1000, 800);
        write(c, com.blackbearblan.widgets.T.t("Temperatura de las pr\u00f3ximas 24 horas"), 36, 192, 20, GREY, false, 380);
        fade = keep;
        if (temps.length < 2) {
            write(c, "--\u00b0", 30, 145, 82, MINT, true, 380);
            write(c, com.blackbearblan.widgets.T.t("Sin datos. Toca para elegir ciudad"), 36, 320, 20, GREY, false, 380);
            return;
        }
        float value = temps[0] * ease(t, 0, 3000);
        write(c, Math.round(value) + "\u00b0", 30, 145, 82, MINT, true, 380);

        float min = temps[0], max = temps[0];
        for (float v : temps) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        float span = Math.max(1, max - min);
        int n = temps.length;
        float[] x = new float[n], y = new float[n];
        for (int i = 0; i < n; i++) {
            x[i] = 14 + i * 418f / (n - 1);
            y[i] = 406 - (temps[i] - min) / span * 170;
        }
        float drawn = 14 + 418 * smooth(t, 150, 2100);
        for (int g = 0; g < 4; g++)
            for (float gx = 150; gx < 420; gx += 14) line(c, gx, 258 + g * 30, gx + 6, 258 + g * 30, 1.5f, 0x33FFFFFF);
        Path path = new Path(), under = new Path();
        path.moveTo(x[0], y[0]);
        under.moveTo(x[0], 436);
        under.lineTo(x[0], y[0]);
        for (int i = 1; i < n; i++) {
            float mid = (x[i - 1] + x[i]) / 2;
            path.cubicTo(mid, y[i - 1], mid, y[i], x[i], y[i]);
            under.cubicTo(mid, y[i - 1], mid, y[i], x[i], y[i]);
        }
        under.lineTo(x[n - 1], 436);
        under.close();
        c.save();
        c.clipRect(0, 200, drawn, 438);
        p.setStyle(Paint.Style.FILL);
        p.setColor(tint(0x14FFFFFF));
        c.drawPath(under, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(6);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(tint(MINT));
        c.drawPath(path, p);
        c.restore();
        int mark = n * 2 / 3;
        if (drawn > x[mark]) {
            float drop = ease(t, 2500, 600);
            if (drop > 0) line(c, x[mark], y[mark], x[mark], y[mark] + (436 - y[mark]) * drop, 3, WHITE);
            dot(c, x[mark], y[mark], 10, WHITE);
            dot(c, x[mark], y[mark], 5, CARD);
            fade = keep * drop;
            write(c, Math.round(temps[mark]) + (com.blackbearblan.widgets.T.en() ? "\u00b0 in " : "\u00b0 en ") + mark + " h", x[mark] - 40, 224, 20, WHITE, false, 160);
            fade = keep;
        }
    }

    private void card(Canvas c, int id, long t) {
        float keep = fade;
        if (id == DATE) {
            dot(c, 527, 89, 56, MINT);
            String number = String.valueOf(Math.max(1, Math.round(day * ease(t, 2900, 1300))));
            write(c, number, number.length() > 1 ? 501 : 514, 105, 46, INK, false, 90);
            write(c, weekday, 596, 82, 25, WHITE, false, 140);
            write(c, month, 596, 114, 25, WHITE, false, 140);
        } else if (id == DAYS) {
            box(c, 750, 2, 912, 168, 22, CARD);
            dot(c, 773, 33, 8, WHITE);
            int left = daysInMonth - day;
            write(c, left + (left == 1 ? com.blackbearblan.widgets.T.t(" d\u00eda") : com.blackbearblan.widgets.T.t(" d\u00edas")), 766, 76, 25, WHITE, false, 140);
            write(c, com.blackbearblan.widgets.T.t("para fin de mes"), 766, 101, 16, GREY, false, 140);
            int lit = Math.round(day * ease(t, 3000, 1400));
            for (int i = 0; i < daysInMonth; i++)
                dot(c, 769 + (i % 11) * 12.6f, 120 + (i / 11) * 15, 4.5f, i < lit ? MINT : 0x33FFFFFF);
        } else if (id == MAIL) {
            box(c, 461, 189, 824, 438, 26, LIFT);
            box(c, 461, 318, 824, 438, 26, CARD);
            box(c, 461, 318, 824, 344, 0, CARD);
            if (!mailAllowed) {
                write(c, "Gmail", 490, 240, 22, GREY, false, 310);
                write(c, com.blackbearblan.widgets.T.t("Toca para permitir"), 490, 280, 28, WHITE, true, 310);
                write(c, com.blackbearblan.widgets.T.t("Ver los correos nuevos"), 490, 385, 22, GREY, false, 310);
                return;
            }
            for (int i = 0; i < 2; i++) {
                float top = i == 0 ? 189 : 318;
                fade = keep * (i == 0 ? 1 : ease(t, 3900, 600));
                float slide = i == 0 ? 0 : -18 * (1 - ease(t, 3900, 600));
                dot(c, 499, top + 36 + slide, 9, MINT);
                if (i < mails.length) {
                    write(c, mails[i][1], 522, top + 44 + slide, 21, GREY, false, 280);
                    write(c, mails[i][2], 490, top + 90 + slide, 26, WHITE, true, 310);
                } else {
                    write(c, "Gmail", 522, top + 44 + slide, 21, GREY, false, 280);
                    write(c, i == 0 ? com.blackbearblan.widgets.T.t("Sin correos nuevos") : "\u2014", 490, top + 90 + slide, 26, WHITE, true, 310);
                }
            }
            fade = keep;
        } else if (id == SOUND) {
            dot(c, 880, 217, 32, CARD);
            box(c, 864, 209, 874, 225, 2, MINT);
            Path cone = new Path();
            cone.moveTo(872, 209);
            cone.lineTo(884, 201);
            cone.lineTo(884, 233);
            cone.lineTo(872, 225);
            cone.close();
            p.setStyle(Paint.Style.FILL);
            p.setColor(tint(MINT));
            c.drawPath(cone, p);
            line(c, 892, 209, 894, 217, 3, MINT);
            line(c, 894, 217, 892, 225, 3, MINT);
        } else if (id == VOLUME) {
            box(c, 849, 258, 912, 438, 31, LIFT);
            float level = volume * ease(t, 3500, 900);
            if (level > 0) {
                float top = 438 - 63 - (180 - 63) * level;
                box(c, 849, top, 912, 438, 31, MINT);
            }
            line(c, 872, 407, 889, 407, 3, volume > 0 ? INK : WHITE);
            line(c, 880.5f, 399, 880.5f, 415, 3, volume > 0 ? INK : WHITE);
        } else if (id == PERMS) {
            box(c, 3, 460, 161, 723, 20, CARD);
            for (int i = 0; i < 9; i++)
                box(c, 57 + (i % 3) * 18, 488 + (i / 3) * 18, 69 + (i % 3) * 18, 500 + (i / 3) * 18, 3, i % 2 == 0 ? 0x55FFFFFF : 0x22FFFFFF);
            write(c, com.blackbearblan.widgets.T.t("Permisos"), 32, 587, 24, WHITE, true, 130);
            write(c, com.blackbearblan.widgets.T.t("de la app"), 41, 614, 19, GREY, false, 110);
            box(c, 20, 656, 144, 695, 20, MINT);
            write(c, com.blackbearblan.widgets.T.t("Revisar"), 46, 683, 21, INK, true, 100);
        } else if (id == CALLS) {
            box(c, 178, 460, 590, 723, 28, MINT);
            box(c, 178, 595, 590, 723, 28, CARD);
            box(c, 178, 595, 590, 630, 0, CARD);
            box(c, 204, 486, 244, 516, 6, 0x99FFFFFF);
            for (int i = 0; i < 3; i++) line(c, 543 + i * 11, 494 - i * 5, 543 + i * 11, 506 + i * 5, 4, INK);
            write(c, com.blackbearblan.widgets.T.t("LLAMADA PERDIDA"), 204, 548, 17, 0xFF3F5A4A, true, 360);
            String who = !callsAllowed ? com.blackbearblan.widgets.T.t("Toca para permitir") : missed == 0 ? com.blackbearblan.widgets.T.t("Ninguna") : caller;
            write(c, who, 204, 580, 28, INK, true, 360);
            fade = keep * ease(t, 3300, 600);
            write(c, !callsAllowed ? "--" : String.valueOf(Math.round(missed * ease(t, 3200, 1200))), 204, 668, 38, WHITE, true, 120);
            write(c, !callsAllowed ? com.blackbearblan.widgets.T.t("Registro de llamadas") : missed == 0 ? com.blackbearblan.widgets.T.t("Sin perdidas") : when, 204, 702, 19, GREY, false, 300);
            dot(c, 529, 658, 24, 0x88BBBBBB);
            dot(c, 555, 658, 24, 0x66FFFFFF);
            fade = keep;
        } else if (id == BATTERY) {
            box(c, 612, 460, 912, 723, 22, MINT);
            write(c, charging ? com.blackbearblan.widgets.T.t("Bater\u00eda cargando") : com.blackbearblan.widgets.T.t("Bater\u00eda"), 634, 500, 20, 0xFF2F4A3A, false, 230);
            box(c, 877, 487, 891, 501, 3, INK);
            write(c, Math.round(battery * ease(t, 2600, 2000)) + "%", 634, 551, 44, INK, true, 260);
            int full = Math.round(battery * 12 / 100f);
            float[] shape = {.55f, .7f, .62f, .85f, 1f, .72f, .9f, .66f, .8f, .58f, .74f, .6f};
            for (int i = 0; i < 12; i++) {
                float x = 634 + i * 22.4f;
                float height = 18 + (i < full ? 112 * shape[i] * ease(t, 3700 + i * 60, 600) : 0);
                box(c, x, 702 - height, x + 13, 702, 6.5f, i < full ? INK : 0x33152A1D);
            }
        } else if (id == STORAGE) {
            box(c, 3, 748, 397, 977, 22, CARD);
            write(c, com.blackbearblan.widgets.T.t("Almacenamiento"), 30, 791, 23, WHITE, true, 340);
            write(c, Math.round(storage * ease(t, 3200, 1500)) + "%", 30, 841, 40, MINT, false, 120);
            write(c, "ocupado", 138, 838, 20, GREY, false, 200);
            float filled = storage * 3 / 100f * ease(t, 3400, 1400);
            for (int i = 0; i < 3; i++) {
                float x = 30 + i * 115;
                box(c, x, 868, x + 108, 875, 3.5f, 0x33FFFFFF);
                float part = Math.max(0, Math.min(1, filled - i));
                if (part > 0) box(c, x, 868, x + 108 * part, 875, 3.5f, MINT);
            }
            box(c, 30, 910, 214, 954, 12, LIFT);
            write(c, com.blackbearblan.widgets.T.t("Liberar espacio"), 45, 939, 20, WHITE, false, 160);
        } else if (id == CLOSE) {
            String hello = com.blackbearblan.widgets.T.t("\u00bfAlgo m\u00e1s?"), hint = com.blackbearblan.widgets.T.t("Toca para cerrar");
            write(c, hello.substring(0, Math.round(hello.length() * ease(t, 3700, 800))), 448, 846, 42, MINT, false, 330);
            write(c, "|" + hint.substring(0, Math.round(hint.length() * ease(t, 4200, 900))), 448, 892, 30, GREY, false, 330);
            dot(c, 851, 858, 54, CARD);
            dot(c, 851, 858, 46, MINT);
            line(c, 838, 845, 864, 871, 5, INK);
            line(c, 864, 845, 838, 871, 5, INK);
        }
    }
}

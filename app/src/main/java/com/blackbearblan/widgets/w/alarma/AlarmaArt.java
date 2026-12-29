package com.blackbearblan.widgets.w.alarma;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/** El dibujo del widget: tarjetas de cristal sobre el fondo morado. */
final class AlarmaArt {
    private AlarmaArt() {}

    static final class State {
        boolean en, any, on, sw, running;
        String which = "";       // hora de la alarma a la que pertenecen los dias y el interruptor
        String time = "--:--", line = "", greeting = "";
        String now = "";         // solo la muestra del menu; en el widget la hora la pone un reloj vivo
        int days, opacity = 100;
        float ring;             // parte del dia que falta para sonar
    }

    // alturas de cada bloque sobre 1000; la disposicion del widget usa las mismas
    static final int HEAD = 140, CARD = 300, DAYS = 470, ROW = 640, BUTTON = 850, END = 980;
    static final int INK = 0xFFFFFFFF, SOFT = 0xFFB9B2D6, VIOLET = 0xFF8B6CF6, MINT = 0xFF58E0A8;

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static float k;

    static void draw(Canvas c, float w, float h, State s) {
        k = Math.min(w / 360f, h / 390f);
        float u = h / 1000f, side = w * .045f;
        c.save();
        Path edge = new Path();
        edge.addRoundRect(new RectF(0, 0, w, h), 30 * k, 30 * k, Path.Direction.CW);
        c.clipPath(edge);
        Fondo.paint(c, w, h, Math.round(255 * s.opacity / 100f));
        c.restore();

        // saludo y luna
        text(c, s.greeting, side + 4 * k, HEAD * u * .52f, 19 * k, INK, true, Paint.Align.LEFT);
        text(c, s.en ? "Your alarms at a glance" : "Tus alarmas de un vistazo", side + 4 * k, HEAD * u * .86f, 11.5f * k, SOFT, false, Paint.Align.LEFT);
        float r = 17 * k, mx = w - side - r, my = HEAD * u * .58f;
        disc(c, mx, my, r, 0x38A78BFA);
        moon(c, mx, my, 8 * k, INK);

        // proxima alarma
        RectF a = new RectF(side, HEAD * u + 4 * k, w - side, DAYS * u - 4 * k);
        card(c, a);
        float x = a.left + 14 * k;
        badge(c, x + 9 * k, a.top + 18 * k, 0);
        text(c, s.en ? "Current time" : "Hora actual", x + 24 * k, a.top + 22 * k, 11.5f * k, INK, false, Paint.Align.LEFT);
        if (!s.now.isEmpty()) text(c, s.now, x, a.top + a.height() * .53f, Math.min(40 * k, a.height() * .32f), INK, true, Paint.Align.LEFT);
        text(c, (s.en ? "Alarm  " : "Alarma  ") + s.time, x, a.top + a.height() * .76f, 14 * k, s.on ? INK : SOFT, true, Paint.Align.LEFT);
        // (la cuenta atras la pone el propio widget justo debajo)
        if (!s.line.isEmpty()) text(c, s.line, x, a.bottom - 12 * k, 11 * k, SOFT, false, Paint.Align.LEFT);
        float rr = Math.min(a.height() * .34f, 40 * k), cx = a.right - rr - 16 * k, cy = a.centerY();
        ring(c, cx, cy, rr, 6 * k, s.any ? Math.max(.03f, s.ring) : 0, VIOLET);
        moon(c, cx, cy, rr * .38f, INK);

        // dias con alarma
        RectF d = new RectF(side, DAYS * u + 4 * k, w - side, ROW * u - 4 * k);
        card(c, d);
        text(c, (s.en ? "Alarm days" : "D\u00edas con alarma") + (s.which.isEmpty() ? "" : "  \u00b7  " + s.which), d.left + 14 * k, d.top + d.height() * .32f, 11.5f * k, INK, false, Paint.Align.LEFT);
        float step = (d.width() - 20 * k) / 7, dot = Math.min(step * .36f, d.height() * .22f);
        for (int i = 0; i < 7; i++) {
            float px = d.left + 10 * k + step * (i + .5f), py = d.top + d.height() * .68f;
            boolean lit = (s.days & 1 << i) != 0;
            disc(c, px, py, dot, !lit ? 0x1FFFFFFF : s.sw ? VIOLET : 0x558B6CF6);
            text(c, Alarmas.initial(i, s.en), px, py + dot * .38f, dot * 1.05f, lit ? INK : SOFT, lit, Paint.Align.CENTER);
        }

        // interruptor y cronometro
        float mid = w / 2;
        RectF on = new RectF(side, ROW * u + 4 * k, mid - 4 * k, BUTTON * u - 4 * k);
        RectF sw = new RectF(mid + 4 * k, on.top, w - side, on.bottom);
        card(c, on);
        card(c, sw);
        badge(c, on.left + 19 * k, on.top + 17 * k, 1);
        text(c, s.en ? "Alarm" : "Despertador", on.left + 33 * k, on.top + 21 * k, 11 * k, INK, false, Paint.Align.LEFT);
        text(c, !s.any ? (s.en ? "None" : "Sin alarma") : s.sw ? (s.en ? "On" : "Activada") : (s.en ? "Off" : "Apagada"),
            on.left + 12 * k, on.bottom - 13 * k, 14 * k, s.sw ? INK : SOFT, true, Paint.Align.LEFT);
        RectF pill = new RectF(on.right - 48 * k, on.bottom - 29 * k, on.right - 12 * k, on.bottom - 9 * k);
        round(c, pill, 10 * k, s.sw ? VIOLET : 0x33FFFFFF);
        disc(c, s.sw ? pill.right - 10 * k : pill.left + 10 * k, pill.centerY(), 8 * k, INK);

        badge(c, sw.left + 19 * k, sw.top + 17 * k, 2);
        text(c, s.en ? "Stopwatch" : "Cron\u00f3metro", sw.left + 33 * k, sw.top + 21 * k, 11 * k, INK, false, Paint.Align.LEFT);
        wave(c, sw.left + 12 * k, sw.right - 14 * k, sw.bottom - 20 * k, Math.min(12 * k, sw.height() * .16f));
        if (s.running) text(c, s.en ? "Running" : "En marcha", sw.left + 12 * k, sw.bottom - 6 * k, 9 * k, MINT, false, Paint.Align.LEFT);

        // boton
        RectF b = new RectF(side, BUTTON * u + 3 * k, w - side, END * u);
        p.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom, 0xFF9B6CFF, 0xFF4A5CF0, Shader.TileMode.CLAMP));
        c.drawRoundRect(b, b.height() / 2, b.height() / 2, p);
        p.setShader(null);
        text(c, s.en ? "Open alarm" : "Abrir alarma", w / 2, b.centerY() + 5 * k, 14.5f * k, INK, true, Paint.Align.CENTER);
    }

    private static void card(Canvas c, RectF r) {
        round(c, r, 18 * k, 0x24B9A8FF);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(k);
        p.setColor(0x2EFFFFFF);
        c.drawRoundRect(r, 18 * k, 18 * k, p);
        p.setStyle(Paint.Style.FILL);
    }

    private static void round(Canvas c, RectF r, float radius, int color) {
        p.setColor(color);
        c.drawRoundRect(r, radius, radius, p);
    }

    static void disc(Canvas c, float x, float y, float r, int color) {
        p.setColor(color);
        c.drawCircle(x, y, r, p);
    }

    /** Circulito con dibujo: 0 cama/luna, 1 campana, 2 cronometro. */
    private static void badge(Canvas c, float x, float y, int what) {
        disc(c, x, y, 9 * k, 0xFF5B45B8);
        p.setColor(INK);
        if (what == 0) moon(c, x, y, 4.5f * k, INK);
        else if (what == 1) {
            c.drawArc(new RectF(x - 4 * k, y - 4.5f * k, x + 4 * k, y + 3.5f * k), 180, 180, true, p);
            c.drawRect(x - 4 * k, y - .7f * k, x + 4 * k, y + 2.5f * k, p);
            c.drawCircle(x, y + 4 * k, 1.3f * k, p);
        } else {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.4f * k);
            c.drawCircle(x, y + .5f * k, 4.2f * k, p);
            c.drawLine(x, y + .5f * k, x + 2 * k, y - 1.5f * k, p);
            c.drawLine(x - 1.5f * k, y - 5.5f * k, x + 1.5f * k, y - 5.5f * k, p);
            p.setStyle(Paint.Style.FILL);
        }
    }

    static void moon(Canvas c, float x, float y, float r, int color) {
        Path full = new Path(), bite = new Path();
        full.addCircle(x, y, r, Path.Direction.CW);
        bite.addCircle(x + r * .55f, y - r * .4f, r * .85f, Path.Direction.CW);
        full.op(bite, Path.Op.DIFFERENCE);
        p.setColor(color);
        c.drawPath(full, p);
    }

    static void ring(Canvas c, float x, float y, float r, float thick, float part, int color) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(thick);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0x33FFFFFF);
        c.drawCircle(x, y, r, p);
        p.setColor(color);
        if (part > 0) c.drawArc(new RectF(x - r, y - r, x + r, y + r), -90, 360 * part, false, p);
        p.setStyle(Paint.Style.FILL);
    }

    private static void wave(Canvas c, float from, float to, float y, float tall) {
        Path line = new Path();
        float w = to - from;
        line.moveTo(from, y + tall * .5f);
        line.cubicTo(from + w * .2f, y - tall, from + w * .32f, y + tall * .6f, from + w * .52f, y - tall * .2f);
        line.cubicTo(from + w * .7f, y - tall, from + w * .8f, y, to, y - tall);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(6 * k);
        p.setColor(0x405CC8FF);
        c.drawPath(line, p);
        p.setStrokeWidth(2 * k);
        p.setColor(0xFF7CC8FF);
        c.drawPath(line, p);
        p.setStyle(Paint.Style.FILL);
        disc(c, to, y - tall, 3 * k, INK);
    }

    private static void text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align) {
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        // para que se lea con el fondo transparente
        p.setShadowLayer(3 * k, 0, k, 0x99000000);
        c.drawText(s, x, y, p);
        p.clearShadowLayer();
    }
}

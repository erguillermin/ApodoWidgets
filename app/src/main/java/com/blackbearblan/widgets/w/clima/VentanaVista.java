package com.blackbearblan.widgets.w.clima;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import com.blackbearblan.widgets.Lugar;
import com.blackbearblan.widgets.LugarActivity;

import static com.blackbearblan.widgets.w.clima.Pincel.*;

/**
 * Toda la ventana, dibujada en un lienzo de 720 x 1280 que se ajusta a la pantalla.
 * Widget A: la ventana se encoge a una franja. Widget B: una puerta corredera deja ver otra pantalla.
 */
final class VentanaVista extends View {
    private static final float CW = 648, CH = 1165, CX = 36, CY = 60;
    private final Activity activity;
    private final boolean door;
    private final Pincel p;
    private Datos d;
    private String city;

    private final ClimaArt art = new ClimaArt(168), big = new ClimaArt(320);
    private final Bitmap[] icons = new Bitmap[7];
    private final Bitmap mainIcon = Bitmap.createBitmap(320, 320, Bitmap.Config.ARGB_8888);
    private final Bitmap frost = Bitmap.createBitmap(54, 97, Bitmap.Config.ARGB_8888);
    private final Paint smooth = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final long born = SystemClock.uptimeMillis();

    // 0: ventana entera; 1: encogida (A) o puerta abierta (B)
    private float from, to;
    private long moved;

    private float scale = 1, left, top, downX, downY, lastX, scroll;
    private boolean dragging, onRow;

    VentanaVista(Activity a, boolean door) {
        super(a);
        activity = a;
        this.door = door;
        p = new Pincel(a);
        d = Datos.load(a, false);
        city = Lugar.city();
    }

    void show(Datos now) {
        d = now;
        city = Lugar.city();
        invalidate();
    }

    private float amount() {
        float k = Math.min(1, (SystemClock.uptimeMillis() - moved) / (door ? 1400f : 800f));
        return from + (to - from) * k * k * (3 - 2 * k);
    }

    private void go(float target) {
        from = amount();
        to = target;
        moved = SystemClock.uptimeMillis();
        invalidate();
    }

    private float t() { return (SystemClock.uptimeMillis() - born) % 8000L / 1000f; }

    private float rowTop() { return door ? CY + 725 : 915; }

    private float rowBottom() { return door ? CY + 1015 : 1111; }

    private float maxScroll() { return door ? 472 : 444; }

    @Override protected void onDraw(Canvas c) {
        scale = Math.min(getWidth() / 720f, getHeight() / 1280f);
        left = (getWidth() - 720 * scale) / 2;
        top = (getHeight() - 1280 * scale) / 2;
        c.translate(left, top);
        c.scale(scale, scale);

        // entrada: crece desde abajo
        float in = Math.min(1, (SystemClock.uptimeMillis() - born) / 450f);
        in = 1 - (1 - in) * (1 - in);
        if (in < 1) {
            c.saveLayerAlpha(new RectF(0, 0, 720, 1280), (int) (255 * in));
            c.scale(.6f + .4f * in, .6f + .4f * in, 360, 1200);
        }
        if (door) drawDoor(c, amount());
        else drawShrink(c, amount());
        if (in < 1) c.restore();
        postInvalidateDelayed(33);
    }

    // ---------------------------------------------------------------- piezas

    private String story() { return d.story(); }

    private void header(Canvas c, float x, float y, float right) {
        p.text(c, x, y, Datos.today("EEE"), 80, INK, LEFT);
        p.text(c, x, y + 88, Datos.today("d MMM"), 54, 0xFF827C78, LEFT);
        p.text(c, right, y + 16, city, 32, INK, RIGHT);
        p.text(c, right, y + 58, d.known ? d.temp + "\u00b0 " + Datos.s("ahora", "now") : "", 26, 0xFF6E6864, RIGHT);
    }

    /** Las tarjetas de los proximos 7 dias, que se deslizan con el dedo. */
    private void days(Canvas c, float x0, float y, float tile, float step, float height) {
        if (!d.known) return;
        c.save();
        c.clipRect(x0, y, x0 + CW, y + height + 14);
        float t = t();
        for (int i = 0; i < 7; i++) {
            float x = x0 + 28 + i * step - scroll;
            if (x < x0 - tile || x > x0 + CW) continue;
            p.box(c, x, y + 6, x + tile, y + height, 36, 0xB4FFFFFF);
            p.text(c, x + tile / 2, y + 20, d.days[i], 27, INK, CENTER);
            if (icons[i] == null) icons[i] = Bitmap.createBitmap(168, 168, Bitmap.Config.ARGB_8888);
            art.draw(icons[i], d.dayKind[i], (t + i * .7f) % 8);
            float side = height > 220 ? 132 : 112;
            c.drawBitmap(icons[i], null, new RectF(x + (tile - side) / 2, y + 52, x + (tile + side) / 2, y + 52 + side), smooth);
            if (height > 220) {
                p.text(c, x + tile / 2, y + 190, d.dayMax[i] + "\u00b0", 40, INK, CENTER);
                p.text(c, x + tile / 2, y + 236, d.dayMin[i] + "\u00b0", 28, GREY, CENTER);
            } else {
                p.text(c, x + tile / 2, y + 160, d.dayMax[i] + "\u00b0 / " + d.dayMin[i] + "\u00b0", 25, INK, CENTER);
            }
        }
        c.restore();
    }

    private String[][] facts() {
        String level = d.uv < 3 ? Datos.s(" bajo", " low") : d.uv < 6 ? Datos.s(" medio", " medium") : Datos.s(" alto", " high");
        return new String[][] {
            {Datos.s("Lluvia", "Rain"), d.rain + " %"}, {Datos.s("Viento", "Wind"), d.wind + " km/h"},
            {Datos.s("Humedad", "Humidity"), d.humidity + " %"}, {Datos.s("\u00cdndice UV", "UV index"), d.uv + level},
            {Datos.s("Amanece", "Sunrise"), d.sunrise}, {Datos.s("Anochece", "Sunset"), d.sunset}};
    }

    /** El sol visto a traves del cristal de la franja. */
    private void strip(Canvas c, float x0, float y0, float sunX, float sunY) {
        RectF r = new RectF(x0 + 16, y0 + 16, x0 + 212, y0 + CH - 16);
        p.box(c, r.left, r.top, r.right, r.bottom, 36, 0xFFF4F1ED);
        Path clip = new Path();
        clip.addRoundRect(r, 36, 36, Path.Direction.CW);
        c.save();
        c.clipPath(clip);
        p.fill.setColor(0xFF000000);
        p.fill.setShader(new RadialGradient(sunX, sunY, 215, new int[] {0xD8FF8C30, 0xB8FF9440, 0x00FF9A48},
            new float[] {0, .45f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(sunX, sunY, 215, p.fill);
        p.fill.setShader(null);
        c.restore();
    }

    private void stripWords(Canvas c, float x0, float y0) {
        p.text(c, x0 + 46, y0 + 46, Datos.today("EEE"), 84, INK, LEFT);
        p.text(c, x0 + 46, y0 + 134, Datos.today("d MMM"), 52, 0xFFA09C98, LEFT);
        String[] lines = {d.known ? d.temp + "\u00b0 " + Datos.s("ahora", "now") : "",
            d.firstRain != null ? Datos.s("Lluvia ", "Rain ") + d.firstRain : d.known ? Datos.s("Sin lluvia", "No rain") : "",
            city.length() > 12 ? city.substring(0, 11) + "\u2026" : city};
        for (int i = 0; i < lines.length; i++) p.text(c, x0 + 46, y0 + 500 + i * 38, lines[i], 28, 0xFF463224, LEFT);
        Paint ray = new Paint(Paint.ANTI_ALIAS_FLAG);
        ray.setColor(INK);
        ray.setStrokeWidth(2);
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            c.drawLine(x0 + 114, y0 + 960, x0 + 114 + 30 * (float) Math.cos(a), y0 + 960 + 30 * (float) Math.sin(a), ray);
        }
        p.text(c, x0 + 114, y0 + 1008, "Clima MOV", 28, INK, CENTER);
        p.box(c, x0 + 83, y0 + 1072, x0 + 145, y0 + 1134, 31, DARK);
        p.arrow(c, x0 + 116, y0 + 1103, 1, WHITE);
    }

    // ---------------------------------------------------------------- widget B

    /** La pantalla de detras: tarjeta blanca con toda la informacion. */
    private void third(Canvas c) {
        p.box(c, 0, 0, CW, CH, 52, WHITE);
        p.sun(c, 213, 530 + 6 * (float) Math.sin(2 * Math.PI * t() / 4), 145);
        p.text(c, 612, 52, Datos.s("Pron\u00f3stico de hoy", "Today's forecast"), 27, 0xFF504C48, RIGHT);
        p.text(c, 612, 88, Datos.s("Actualizado ", "Updated ") + d.updated, 23, GREY, RIGHT);
        p.wrap(c, 244, 150, story(), 31, 378, 40, INK);
        if (!d.known) return;
        p.text(c, 612, 480, Datos.s("Sensaci\u00f3n", "Feels like"), 24, GREY, RIGHT);
        p.text(c, 612, 510, d.feels + "\u00b0", 60, INK, RIGHT);
        String[][] f = facts();
        for (int i = 0; i < f.length; i++) {
            float x = 232 + (i % 2) * 200, y = 695 + (i / 2) * 84;
            p.box(c, x, y, x + 188, y + 74, 20, 0xFFF4F1ED);
            p.text(c, x + 14, y + 9, f[i][0], 19, GREY, LEFT);
            p.text(c, x + 14, y + 35, f[i][1], 28, INK, LEFT);
        }
        p.text(c, 232, 965, Datos.s("Por horas", "Hourly"), 26, INK, LEFT);
        for (int i = 0; i < 4; i++) {
            p.text(c, 272 + i * 100, 1004, d.hours[i], 21, GREY, CENTER);
            p.text(c, 272 + i * 100, 1032, d.hourTemps[i] + "\u00b0", 30, INK, CENTER);
        }
        p.blob(c, 418, 1087, 150, Datos.s("Cerrar", "Close"));
    }

    /** Desenfoca la pantalla de detras dibujandola muy pequena. */
    private void blurThird() {
        frost.eraseColor(0xFFEEEAE6);
        Canvas small = new Canvas(frost);
        small.scale(frost.getWidth() / CW, frost.getHeight() / CH);
        third(small);
        int w = frost.getWidth(), h = frost.getHeight();
        int[] a = new int[w * h], b = new int[w * h];
        frost.getPixels(a, 0, w, 0, 0, w, h);
        for (int pass = 0; pass < 2; pass++) {
            box(a, b, w, h, 1, w);
            box(b, a, h, w, w, 1);
        }
        frost.setPixels(a, 0, w, 0, 0, w, h);
    }

    /** Media de 5 puntos seguidos: "n" puntos por fila, "rows" filas. */
    private static void box(int[] in, int[] out, int n, int rows, int step, int stride) {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < n; x++) {
                int r = 0, g = 0, b = 0;
                for (int k = -2; k <= 2; k++) {
                    int v = in[y * stride + Math.max(0, Math.min(n - 1, x + k)) * step];
                    r += (v >> 16) & 255;
                    g += (v >> 8) & 255;
                    b += v & 255;
                }
                out[y * stride + x * step] = 0xFF000000 | (r / 5) << 16 | (g / 5) << 8 | (b / 5);
            }
        }
    }

    private void drawDoor(Canvas c, float u) {
        c.save();
        c.translate(CX, CY);
        Path card = new Path();
        card.addRoundRect(new RectF(0, 0, CW, CH), 52, 52, Path.Direction.CW);
        c.clipPath(card);
        third(c);
        float width = CW - 436 * u;
        if (u > 0) for (int i = 1; i <= 6; i++) p.box(c, -60, 0, width + i * 3, CH, 44, 0x0A3C2314);

        Path leaf = new Path();
        leaf.addRoundRect(new RectF(0, 0, width, CH), 44, 44, Path.Direction.CW);
        c.save();
        c.clipPath(leaf);
        blurThird();
        c.drawBitmap(frost, null, new RectF(0, 0, CW, CH), smooth);
        p.box(c, 0, 0, CW, CH, 0, 0x8AECE5DE);

        float strip = Math.max(0, Math.min(1, (u - .55f) / .4f));
        if (strip < 1) {
            c.saveLayerAlpha(new RectF(0, 0, CW, CH), (int) (255 * (1 - strip)));
            c.translate(width - CW, 0);
            header(c, 44, 36, 604);
            p.box(c, 28, 210, 620, 620, 40, 0x8CFFFFFF);
            p.text(c, 62, 238, Datos.s("Pron\u00f3stico de hoy", "Today's forecast"), 26, 0xFF78726E, LEFT);
            p.wrap(c, 62, 290, story(), 38, 530, 50, INK);
            if (d.known) p.text(c, 62, 560, Datos.s("M\u00e1xima ", "High ") + d.max + "\u00b0 \u00b7 " + Datos.s("M\u00ednima ", "Low ")
                + d.min + "\u00b0 \u00b7 " + Datos.s("Lluvia ", "Rain ") + d.rain + " %", 26, 0xFF5A5450, LEFT);
            p.text(c, 44, 668, Datos.s("Pr\u00f3ximos 7 d\u00edas", "Next 7 days"), 34, INK, LEFT);
            days(c, 0, 725, 142, 156, 276);
            p.blob(c, 300, 1070, 262, Datos.s("M\u00e1s informaci\u00f3n", "More info"));
            c.restore();
        }
        if (strip > 0) {
            c.saveLayerAlpha(new RectF(0, 0, CW, CH), (int) (255 * strip));
            stripWords(c, 0, 0);
            c.restore();
        }
        c.restore();
        c.restore();
    }

    // ---------------------------------------------------------------- widget A

    private void window(Canvas c) {
        p.box(c, 36, 60, 684, 1225, 56, 0xE6EFE9E4);
        header(c, 80, 98, 640);
        p.sun(c, 540, 400 + 6 * (float) Math.sin(2 * Math.PI * t() / 4), 150);
        p.box(c, 64, 272, 520, 650, 40, 0xC8F4F0EC);
        p.text(c, 96, 300, Datos.s("Pron\u00f3stico de hoy", "Today's forecast"), 24, GREY, LEFT);
        p.wrap(c, 96, 342, story(), 34, 400, 44, INK);
        if (d.known) {
            p.text(c, 96, 600, Datos.s("Sensaci\u00f3n ", "Feels like ") + d.feels + "\u00b0", 28, 0xFF5A5450, LEFT);
            String[][] f = facts();
            int[] order = {0, 1, 2, 4, 5, 3};
            for (int i = 0; i < order.length; i++) {
                float x = 64 + (i % 3) * 200, y = 672 + (i / 3) * 92;
                p.box(c, x, y, x + 188, y + 80, 24, 0xB4FFFFFF);
                p.text(c, x + 18, y + 10, f[order[i]][0], 22, GREY, LEFT);
                p.text(c, x + 18, y + 40, f[order[i]][1], 30, INK, LEFT);
            }
            p.text(c, 80, 866, Datos.s("Pr\u00f3ximos 7 d\u00edas", "Next 7 days"), 34, INK, LEFT);
            days(c, 36, 915, 140, 152, 196);
        }
        p.blob(c, 420, 1135, 170, Datos.s("Encoger", "Shrink"));
    }

    /** El widget principal a la izquierda, mientras la ventana esta encogida. */
    private void main(Canvas c) {
        c.save();
        c.translate(22, 250);
        p.widget(c, 350, 780, d, city, 235, false, Datos.s("Cerrar", "Close"));
        big.draw(mainIcon, d.kind(), t());
        c.drawBitmap(mainIcon, null, new RectF(35, 60, 315, 340), smooth);
        c.restore();
    }

    private void drawShrink(Canvas c, float u) {
        if (u <= 0) {
            window(c);
            return;
        }
        c.saveLayerAlpha(new RectF(0, 0, 720, 1280), (int) (255 * u));
        main(c);
        c.restore();
        RectF r = new RectF(36 + 354 * u, 60 + 190 * u, 684 + 14 * u, 1225 - 195 * u);
        float a = Math.max(0, Math.min(1, (u - .35f) / .55f));
        if (a < 1) {
            c.saveLayerAlpha(r, (int) (255 * (1 - a)));
            c.translate(r.left, r.top);
            c.scale(r.width() / CW, r.height() / CH);
            c.translate(-36, -60);
            window(c);
            c.restore();
        }
        if (a > 0) {
            // la franja se dibuja en 308 x 780
            c.saveLayerAlpha(r, (int) (255 * a));
            c.translate(r.left, r.top);
            c.scale(r.width() / 308, r.height() / 780);
            p.box(c, 0, 0, 308, 780, 42, WHITE);
            p.sun(c, 151, 363 + 6 * (float) Math.sin(2 * Math.PI * t() / 4), 135);
            RectF s = new RectF(14, 14, 200, 766);
            p.box(c, s.left, s.top, s.right, s.bottom, 32, 0xFFF4F1ED);
            Path clip = new Path();
            clip.addRoundRect(s, 32, 32, Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            p.fill.setColor(0xFF000000);
            p.fill.setShader(new RadialGradient(151, 363, 200, new int[] {0xD8FF8C30, 0xB8FF9440, 0x00FF9A48},
                new float[] {0, .45f, 1}, Shader.TileMode.CLAMP));
            c.drawCircle(151, 363, 200, p.fill);
            p.fill.setShader(null);
            c.restore();
            p.text(c, 40, 40, Datos.today("EEE"), 84, INK, LEFT);
            p.text(c, 40, 128, Datos.today("d MMM"), 50, 0xFFAAA6A2, LEFT);
            p.text(c, 40, 350, d.known ? d.temp + "\u00b0 " + Datos.s("ahora", "now") : "", 27, 0xFF463224, LEFT);
            p.text(c, 40, 386, d.firstRain != null ? Datos.s("Lluvia ", "Rain ") + d.firstRain : "", 27, 0xFF463224, LEFT);
            p.text(c, 40, 422, city.length() > 11 ? city.substring(0, 10) + "\u2026" : city, 27, 0xFF463224, LEFT);
            p.text(c, 107, 708, "Clima MOV", 26, INK, CENTER);
            p.box(c, 228, 700, 288, 760, 30, DARK);
            p.arrow(c, 256, 730, -1, WHITE);
            c.restore();
        }
    }

    // ---------------------------------------------------------------- dedos

    @Override public boolean onTouchEvent(MotionEvent e) {
        float x = (e.getX() - left) / scale, y = (e.getY() - top) / scale;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = lastX = x;
                downY = y;
                dragging = false;
                onRow = to == 0 && y > rowTop() && y < rowBottom();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(x - downX) > 14) dragging = true;
                if (dragging && onRow) {
                    scroll = Math.max(0, Math.min(maxScroll(), scroll + lastX - x));
                    invalidate();
                }
                lastX = x;
                return true;
            case MotionEvent.ACTION_UP:
                if (!dragging && Math.abs(y - downY) < 20) tap(x, y);
                // en el widget B la puerta tambien se mueve con el dedo
                else if (door && !onRow && Math.abs(x - downX) > 90) go(x < downX ? 1 : 0);
                return true;
        }
        return true;
    }

    private void tap(float x, float y) {
        boolean open = to == 1;
        RectF all = door || !open ? new RectF(36, 60, 684, 1225) : null;
        if (all != null && !all.contains(x, y)) {
            activity.finish();
            return;
        }
        if (!d.located) {
            activity.startActivity(new Intent(activity, LugarActivity.class));
            activity.finish();
        } else if (door) {
            if (!open && y > CY + 1050 && x > CX + 260) go(1);
            else if (open && x < CX + 212 && y > CY + 1040) go(0);
            else if (open && x > CX + 380 && y > CY + 1060) activity.finish();
            else if (!open && y < CY + 200 && x > 360) place();
        } else if (!open) {
            if (y > 1115 && x > 390) go(1);
            else if (y < 240 && x > 360) place();
        } else {
            if (x > 390 && x < 698 && y > 250 && y < 1030) go(0);
            else activity.finish();
        }
    }

    private void place() {
        activity.startActivity(new Intent(activity, LugarActivity.class));
        activity.finish();
    }
}

package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.LinearInterpolator;
import java.util.Calendar;
import java.util.Locale;

/** Cabecera de Ajustes: los widgets van entrando y la camara se aleja hasta verlos todos juntos. */
public class ShowView extends View {
    private static final float LOOP = 13.4f;
    // momento, punto que mira la camara (x, y) y acercamiento
    private static final float[][] CAMERA = {
        {0f, 214, 346, 1.25f}, {1.6f, 214, 340, 1.5f}, {2.5f, 160, 350, 1.55f}, {3.2f, 125, 340, 1.55f},
        {3.9f, 120, 300, 1.45f}, {4.8f, 160, 285, 1.22f}, {5.8f, 172, 250, 1.12f}, {7.2f, 162, 230, 1f}, {LOOP, 162, 230, 1f}};
    // cuando cambia el icono de arriba a la derecha
    private static final float[] ICONS = {5f, 5.8f, 6.5f, 7.2f, 8f, 8.8f, 9.6f, 10.3f, 11.1f, 11.9f};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, LOOP);
    private final PorterDuffXfermode keep = new PorterDuffXfermode(PorterDuff.Mode.DST_IN);

    public ShowView(Context c) {
        super(c);
        setLayerType(LAYER_TYPE_HARDWARE, null);
        clock.setDuration((long) (LOOP * 1000));
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) { invalidate(); }
        });
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); clock.start(); }
    @Override protected void onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow(); }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) clock.resume(); else clock.pause();
    }

    /** La misma altura que las cabeceras de los otros menus, pero todo el ancho. */
    @Override protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        float side = 32 * getResources().getDisplayMetrics().density;
        setMeasuredDimension(width, Math.round((width - side) * 250f / 340f));
    }

    private static float clamp(float x) { return Math.max(0, Math.min(1, x)); }

    private static float ease(float x) { x = clamp(x); return x * x * (3 - 2 * x); }

    /** Entrada con un pequeno rebote. */
    private static float pop(float x) {
        x = clamp(x) - 1;
        return 1 + x * x * (2.6f * x + 1.6f);
    }

    private void fill(int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    private void line(int color, float width) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(width);
        paint.setColor(color);
    }

    private void text(Canvas c, String s, float x, float y, float size, int color, Paint.Align align, boolean bold) {
        fill(color);
        paint.setTextSize(size);
        paint.setTextAlign(align);
        paint.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif-light", Typeface.NORMAL));
        c.drawText(s, x, y, paint);
    }

    /** Una pieza con volumen: sombra, canto y cara. Deja el lienzo listo para pintar dentro. */
    private void tile(Canvas c, RectF r, float born, float now, float fromX, float fromY, int face, int side) {
        float p = pop((now - born) / .55f), far = 1 - ease((now - born) / .7f);
        c.translate(r.centerX() + fromX * far, r.centerY() + fromY * far);
        c.scale(p, p);
        c.translate(-r.centerX(), -r.centerY());
        fill(0x0E000000);
        for (int i = 1; i <= 8; i++)
            c.drawRoundRect(new RectF(r.left - i - 3, r.top - i + 10, r.right + i - 3, r.bottom + i + 10), 24 + i, 24 + i, paint);
        fill(side);
        for (int i = 6; i >= 1; i--)
            c.drawRoundRect(new RectF(r.left + i * .3f, r.top + i, r.right + i * .3f, r.bottom + i), 22, 22, paint);
        fill(face);
        c.drawRoundRect(r, 22, 22, paint);
    }

    private void calendar(Canvas c, float now) {
        if (now < .2f) return;
        c.save();
        tile(c, new RectF(112, 248, 317, 450), .2f, now, 0, 30, 0xFF050506, 0xFF25252A);
        Calendar day = Calendar.getInstance();
        int today = day.get(Calendar.DAY_OF_MONTH), days = day.getActualMaximum(Calendar.DAY_OF_MONTH);
        String month = day.getDisplayName(Calendar.MONTH, Calendar.LONG, new Locale("es", "ES")).toUpperCase(new Locale("es", "ES"));
        int year = day.get(Calendar.YEAR);
        day.set(Calendar.DAY_OF_MONTH, 1);
        int first = (day.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int white = (int) (230 * ease((now - .7f) / .4f)) << 24 | 0xFFFFFF;
        text(c, month, 127, 281, 22, white, Paint.Align.LEFT, false);
        text(c, String.valueOf(year), 303, 281, 22, (int) (230 * ease((now - 1f) / .4f)) << 24 | 0xFFFFFF, Paint.Align.RIGHT, false);
        for (int i = 0; i < 42; i++) {
            int n = i - first + 1;
            if (i >= 35 && n > days) break;
            float x = 134 + (i % 7) * 27, y = 303 + (i / 7) * (first + days > 35 ? 25 : 29);
            float grow = pop((now - .6f - i * .045f) / .3f);
            // a los siete segundos pasa una ola por los puntos
            float wave = clamp(1 - Math.abs((now - 7.4f) - (i % 7 + i / 7) * .09f) / .25f);
            float radius = 11.5f * grow * (1 - .75f * wave);
            if (radius <= 0) continue;
            boolean real = n >= 1 && n <= days;
            boolean green = real && (n == 2 || n == 3), ring = real && (n == 1 || (n >= 19 && n <= 24));
            fill(real && n == today ? 0xFFC43B4B : green ? 0xFF7DE04A : 0xFF303033);
            c.drawCircle(x, y, radius, paint);
            if (ring && n != today) {
                line(0xFF5C9440, 1.2f);
                c.drawCircle(x, y, radius, paint);
            }
            if (real && radius > 8) text(c, String.valueOf(n), x, y + 3.8f, 10.5f, 0xFFF2F2F2, Paint.Align.CENTER, true);
        }
        c.restore();
    }

    private void compass(Canvas c, float now) {
        if (now < 1.8f) return;
        c.save();
        tile(c, new RectF(8, 358, 100, 450), 1.8f, now, -110, 20, 0xFFFDFCF8, 0xFFBDB8AE);
        float x = 54, y = 404;
        fill(0xFFE4E2DC);
        for (int i = 0; i < 8; i++) {
            c.save();
            c.translate(x, y);
            c.rotate(i * 45);
            float long1 = i % 2 == 0 ? 34 : 24;
            Path p = new Path();
            p.moveTo(-6, 0);
            p.lineTo(0, -long1);
            p.lineTo(6, 0);
            p.close();
            c.drawPath(p, paint);
            c.restore();
        }
        fill(0xFFF4F2EC);
        c.drawCircle(x, y, 14, paint);
        c.translate(x, y);
        c.rotate(now * 55 + 70 * (float) Math.sin(now * 1.7f));
        for (int half = 0; half < 2; half++) {
            Path p = new Path();
            p.moveTo(-5, 0);
            p.lineTo(0, half == 0 ? -30 : 30);
            p.lineTo(5, 0);
            p.close();
            fill(half == 0 ? 0xFFD0202E : 0xFF2442C8);
            c.drawPath(p, paint);
        }
        fill(0xFFFFFFFF);
        c.drawCircle(0, 0, 4, paint);
        c.restore();
    }

    private void weather(Canvas c, float now) {
        if (now < 2.8f) return;
        c.save();
        RectF r = new RectF(8, 248, 100, 336);
        tile(c, r, 2.8f, now, -30, -90, 0xFF1257F0, 0xFF0A2F8C);
        fill(0xFF000000);
        paint.setShader(new LinearGradient(0, r.top, 0, r.bottom, new int[] {0xFF0D4EF0, 0xFF4C92F6}, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, 22, 22, paint);
        int a = (int) (255 * ease((now - 3.2f) / .5f)) << 24;
        text(c, "LOS ANGELES \u25C2", 54, 267, 10, a | 0xFFFFFF, Paint.Align.CENTER, true);
        int b = (int) (255 * ease((now - 4.6f) / .4f)) << 24;
        text(c, "38\u00B0", 55, 290, 21, b | 0xFFFFFF, Paint.Align.CENTER, true);
        float sun = pop((now - 4.4f) / .4f);
        fill(0xFFFFCB2E);
        c.drawCircle(54, 303, 5 * sun, paint);
        line(0xFFFFCB2E, 1.4f);
        for (int i = 0; i < 8 && sun > .5f; i++) {
            double angle = i * Math.PI / 4 + now * .6;
            c.drawLine(54 + 7 * (float) Math.cos(angle), 303 + 7 * (float) Math.sin(angle),
                54 + 10 * (float) Math.cos(angle), 303 + 10 * (float) Math.sin(angle), paint);
        }
        text(c, "soleado", 54, 325, 12, (int) (255 * ease((now - 3.6f) / .5f)) << 24 | 0xFFFFFF, Paint.Align.CENTER, true);
        c.restore();
    }

    private void map(Canvas c, float now) {
        if (now < 3.6f) return;
        c.save();
        RectF r = new RectF(8, 116, 315, 232);
        tile(c, r, 3.6f, now, 130, -100, 0xFFF7F8F6, 0xFFAAB0B4);
        Path clip = new Path();
        clip.addRoundRect(r, 22, 22, Path.Direction.CW);
        c.clipPath(clip);
        // las calles se repiten cada 150 puntos para que el recorrido no se acabe
        float travel = (now * 15) % 150;
        for (int k = -2; k <= 1; k++) {
            c.save();
            c.translate(0, k * 150 + travel + 60);
            fill(0xFFF7EFC9);
            c.drawRect(22, 96, 108, 160, paint);
            fill(0xFFCDEBCB);
            c.drawRoundRect(new RectF(196, 108, 262, 150), 8, 8, paint);
            line(0xFFA8DCEB, 9);
            c.drawLine(-5, 152, 120, 186, paint);
            line(0xFFCBD2DA, 8);
            c.drawLine(0, 100, 330, 140, paint);
            c.drawLine(0, 190, 330, 172, paint);
            line(0xFFD9DEE4, 4);
            c.drawLine(40, 60, 110, 230, paint);
            c.drawLine(215, 70, 300, 215, paint);
            c.drawLine(90, 75, 330, 100, paint);
            c.drawLine(10, 215, 150, 130, paint);
            c.drawLine(180, 215, 330, 158, paint);
            for (int i = 0; i < 9; i++) {
                fill(i % 3 == 0 ? 0xFFF29A38 : i % 3 == 1 ? 0xFF6C9BF2 : 0xFFB7BDC6);
                c.drawCircle(25 + (i * 67) % 280, 82 + (i * 41) % 140, 2.6f, paint);
                fill(0xFFC3C8CF);
                c.drawRect(30 + (i * 67) % 280, 81 + (i * 41) % 140, 52 + (i * 67) % 280, 83.5f + (i * 41) % 140, paint);
            }
            c.restore();
        }
        line(0xFFAFC0D2, 13);
        c.drawLine(160, 110, 160, 240, paint);
        fill(0x552AB4C0);
        c.drawCircle(160, 206, 15, paint);
        Path arrow = new Path();
        arrow.moveTo(160, 192);
        arrow.lineTo(172, 216);
        arrow.lineTo(160, 210);
        arrow.lineTo(148, 216);
        arrow.close();
        fill(0xFF17909C);
        c.drawPath(arrow, paint);
        c.restore();
    }

    private void chart(Canvas c, float now) {
        if (now < 6.1f) return;
        c.save();
        tile(c, new RectF(8, 10, 210, 102), 6.1f, now, -90, -60, 0xFF060807, 0xFF232825);
        line(0x2638D060, .8f);
        for (int x = 40; x < 196; x += 20) c.drawLine(x, 24, x, 90, paint);
        for (int y = 40; y < 90; y += 17) c.drawLine(24, y, 196, y, paint);
        text(c, "APODO", 24, 30, 11, 0xFFFFFFFF, Paint.Align.LEFT, true);
        text(c, "Widgets", 24, 42, 9, 0xFFB8BDBA, Paint.Align.LEFT, false);
        float[] ys = {86, 80, 83, 74, 79, 70, 76, 68, 72, 66, 71, 54, 60, 58, 72, 64, 69, 40, 46, 20};
        float drawn = clamp((now - 6.5f) / 6f) * (ys.length - 1);
        Path p = new Path();
        float x = 28, y = ys[0];
        p.moveTo(x, y);
        for (int i = 1; i < ys.length && i - 1 < drawn; i++) {
            float part = Math.min(1, drawn - (i - 1));
            x = 28 + (i - 1 + part) * 8.6f;
            y = ys[i - 1] + (ys[i] - ys[i - 1]) * part;
            p.lineTo(x, y);
        }
        line(0xFF39D65C, 1.5f);
        c.drawPath(p, paint);
        fill(0x2A39FF6A);
        c.drawCircle(x, y, 11, paint);
        fill(0x5A39FF6A);
        c.drawCircle(x, y, 6, paint);
        fill(0xFFA8FFBE);
        c.drawCircle(x, y, 3, paint);
        c.restore();
    }

    /** Iconos propios: camara, lupa, musica, lugar, marcador, mensaje, ajustes, enviar, telefono y estrella. */
    private void symbol(Canvas c, int which) {
        int ink = which == 3 ? 0xFFE0243C : which == 5 ? 0xFF2FCB68 : which == 7 ? 0xFF35A8F0 : which == 9 ? 0xFFFF9D1E : 0xFF101014;
        Path p = new Path();
        line(ink, 6);
        if (which == 0) {
            c.drawRoundRect(new RectF(-22, -15, 22, 18), 8, 8, paint);
            c.drawCircle(0, 2, 8, paint);
            c.drawLine(-9, -22, 9, -22, paint);
        } else if (which == 1) {
            c.drawCircle(-4, -4, 15, paint);
            c.drawLine(8, 8, 20, 20, paint);
        } else if (which == 2) {
            c.drawLine(-7, 14, -7, -14, paint);
            c.drawLine(-7, -14, 17, -19, paint);
            c.drawLine(17, -19, 17, 9, paint);
            fill(ink);
            c.drawCircle(-13, 14, 7, paint);
            c.drawCircle(11, 10, 7, paint);
        } else if (which == 3) {
            fill(ink);
            c.drawCircle(0, -7, 16, paint);
            p.moveTo(-14, 0);
            p.lineTo(0, 25);
            p.lineTo(14, 0);
            p.close();
            c.drawPath(p, paint);
            fill(0xFFFFFFFF);
            c.drawCircle(0, -7, 6, paint);
        } else if (which == 4) {
            p.moveTo(-13, -21);
            p.lineTo(13, -21);
            p.lineTo(13, 21);
            p.lineTo(0, 9);
            p.lineTo(-13, 21);
            p.close();
            c.drawPath(p, paint);
        } else if (which == 5) {
            fill(ink);
            c.drawRoundRect(new RectF(-23, -19, 23, 13), 14, 14, paint);
            p.moveTo(-13, 9);
            p.lineTo(-17, 23);
            p.lineTo(1, 11);
            p.close();
            c.drawPath(p, paint);
            fill(0xFFFFFFFF);
            for (int i = -1; i <= 1; i++) c.drawCircle(i * 11, -3, 3, paint);
        } else if (which == 6) {
            for (int i = 0; i < 8; i++) {
                c.save();
                c.rotate(i * 45);
                c.drawLine(0, -15, 0, -21, paint);
                c.restore();
            }
            line(ink, 9);
            c.drawCircle(0, 0, 11, paint);
        } else if (which == 7) {
            fill(ink);
            p.moveTo(-23, -4);
            p.lineTo(23, -21);
            p.lineTo(9, 21);
            p.lineTo(0, 5);
            p.close();
            c.drawPath(p, paint);
        } else if (which == 8) {
            c.drawRoundRect(new RectF(-13, -23, 13, 23), 7, 7, paint);
            c.drawLine(-4, 15, 4, 15, paint);
        } else {
            fill(ink);
            for (int i = 0; i < 10; i++) {
                double angle = Math.PI * i / 5 - Math.PI / 2;
                float radius = i % 2 == 0 ? 25 : 11;
                float x = radius * (float) Math.cos(angle), y = radius * (float) Math.sin(angle);
                if (i == 0) p.moveTo(x, y);
                else p.lineTo(x, y);
            }
            p.close();
            c.drawPath(p, paint);
        }
    }

    private void icon(Canvas c, float now) {
        if (now < ICONS[0]) return;
        int which = 0;
        while (which + 1 < ICONS.length && now >= ICONS[which + 1]) which++;
        // al cambiar, la pieza se da la vuelta
        float since = now - ICONS[which], turn = which == 0 ? 1 : Math.max(.06f, ease(since / .28f));
        c.save();
        c.translate(266, 56);
        c.scale(turn, 1);
        c.translate(-266, -56);
        tile(c, new RectF(220, 10, 312, 102), ICONS[0], now, 60, -70, 0xFFFDFCFA, 0xFFB9B6B0);
        c.translate(266, 56);
        symbol(c, which);
        c.restore();
    }

    /** Todas las piezas tal como se ven en el segundo dado, dentro de un lienzo de 360 de ancho. */
    private void scene(Canvas c, float now, float high) {
        int k = 0;
        while (k + 2 < CAMERA.length && now >= CAMERA[k + 1][0]) k++;
        float[] a = CAMERA[k], b = CAMERA[k + 1];
        float t = ease((now - a[0]) / (b[0] - a[0]));
        float fx = a[1] + (b[1] - a[1]) * t, fy = a[2] + (b[2] - a[2]) * t, zoom = a[3] + (b[3] - a[3]) * t;
        float fit = (high - 24) / 456f;
        c.save();
        c.translate(360 - 12 - 162 * fit, high / 2);
        // la camara se ladea un poco mientras se mueve
        c.skew(0, .07f * (float) Math.sin(Math.PI * clamp((now - 1f) / 6.2f)));
        c.scale(fit * zoom, fit * zoom);
        c.translate(-fx, -fy);
        calendar(c, now);
        compass(c, now);
        weather(c, now);
        map(c, now);
        chart(c, now);
        icon(c, now);
        c.restore();
    }

    private void words(Canvas c, float high, boolean light) {
        int color = light ? 0xFF0F172A : 0xFFFFFFFF;
        paint.setShadowLayer(5, 0, 1, light ? 0xE6FFFFFF : 0xD9000000);
        float y = high / 2 - 30;
        text(c, "Elige tu estilo", 16, y, 25, color, Paint.Align.LEFT, true);
        text(c, "Tu mundo de", 16, y + 30, 17, color, Paint.Align.LEFT, false);
        text(c, "personalizaci\u00f3n", 16, y + 51, 17, color, Paint.Align.LEFT, false);
        text(c, "empieza aqu\u00ed", 16, y + 72, 17, color, Paint.Align.LEFT, false);
        paint.clearShadowLayer();
    }

    /** Las piezas se desvanecen arriba, abajo y al terminar cada vuelta; no hay fondo ni marco. */
    private void frame(Canvas c, float now, float high, boolean light) {
        scene(c, now, high);
        fill(0xFF000000);
        paint.setXfermode(keep);
        float edge = 10 / high;
        int solid = (int) (255 * (1 - ease((now - (LOOP - .6f)) / .6f))) << 24;
        paint.setShader(new LinearGradient(0, 0, 0, high, new int[] {0, solid, solid, 0},
            new float[] {0f, edge, 1 - edge, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 360, high, paint);
        paint.setShader(null);
        paint.setXfermode(null);
        words(c, high, light);
    }

    /** Letras oscuras si la aplicacion esta en tema claro. */
    private boolean light() {
        View root = getRootView().findViewById(R.id.rootContainer);
        Drawable back = root == null ? null : root.getBackground();
        return back instanceof ColorDrawable && Color.luminance(((ColorDrawable) back).getColor()) > .5f;
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        c.scale(w / 360f, w / 360f);
        frame(c, (Float) clock.getAnimatedValue(), h * 360f / w, light());
    }
}

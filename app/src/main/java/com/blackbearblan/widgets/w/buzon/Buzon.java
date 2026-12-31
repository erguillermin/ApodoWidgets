package com.blackbearblan.widgets.w.buzon;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import com.blackbearblan.widgets.T;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

/** Ajustes y dibujos del widget Buzon: fondo, cabecera y barra de abajo. */
final class Buzon {
    private Buzon() {}

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("buzon", 0); }
    static boolean dark(Context c) { return prefs(c).getBoolean("dark", false); }
    static int opacity(Context c) { return prefs(c).getInt("opacity", 100); }
    static File photo(Context c) { return new File(c.getFilesDir(), "buzon_foto.png"); }
    static String s(String es, String en) { return T.en() ? en : es; }
    static int ink(boolean dark) { return dark ? 0xFFF8F8FA : 0xFF121214; }
    static int gray(boolean dark) { return dark ? 0xFFA2A2AA : 0xFF77777E; }

    static Set<String> stars(Context c) { return new HashSet<String>(prefs(c).getStringSet("stars", new HashSet<String>())); }

    static Paint fill(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        return p;
    }

    static Paint pen(int color, float width) {
        Paint p = fill(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        return p;
    }

    static void text(Canvas c, String s, float x, float y, float size, int color, String face, Paint.Align align) {
        Paint p = fill(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        p.setTypeface(Typeface.create(face, Typeface.NORMAL));
        c.drawText(s, x, y, p);
    }

    /** Fondo, icono de Gmail, titulo, numero sin leer, foto y buscador. Medidas en dp. */
    static void head(Context c, Canvas canvas, float w, float h, int unread) {
        boolean dark = dark(c);
        int alpha = Math.round(opacity(c) * 2.55f);
        RectF all = new RectF(0, 0, w, h);
        canvas.drawRoundRect(all, 32, 32, fill(alpha << 24 | (dark ? 0x121214 : 0xFCFCFD)));
        canvas.drawRoundRect(new RectF(.5f, .5f, w - .5f, h - .5f), 32, 32, pen(0x40FFFFFF, 1));

        // el icono de la app de Gmail instalada; si no esta, un sobre
        Drawable art = null;
        try {
            art = c.getPackageManager().getApplicationIcon("com.google.android.gm");
        } catch (Exception ignored) {}
        if (art != null) {
            art.setBounds(18, 17, 48, 47);
            art.draw(canvas);
        } else {
            Paint line = pen(ink(dark), 2);
            canvas.drawRoundRect(new RectF(19, 22, 47, 42), 4, 4, line);
            canvas.drawLine(20, 24, 33, 33, line);
            canvas.drawLine(33, 33, 46, 24, line);
        }

        String title = s("Todos los correos", "All inboxes");
        Paint measure = new Paint(Paint.ANTI_ALIAS_FLAG);
        measure.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        float size = 17;
        measure.setTextSize(size);
        float room = w - 58 - 58 - (unread > 0 ? 40 : 0);
        if (measure.measureText(title) > room) size = Math.max(12, size * room / measure.measureText(title));
        measure.setTextSize(size);
        text(canvas, title, 58, 38, size, ink(dark), "sans-serif-medium", Paint.Align.LEFT);
        if (unread > 0) {
            float x = 58 + measure.measureText(title) + 7;
            canvas.drawRoundRect(new RectF(x, 22, x + 34, 42), 10, 10, fill(0xFFFF4444));
            text(canvas, unread > 99 ? "99+" : String.valueOf(unread), x + 17, 36, 11, 0xFFFFFFFF, "sans-serif-medium", Paint.Align.CENTER);
        }

        avatar(c, canvas, w - 34, 32, 19, dark);

        RectF search = new RectF(14, 60, w - 14, 100);
        canvas.drawRoundRect(search, 20, 20, fill(dark ? 0x17FFFFFF : 0x0D000000));
        canvas.drawRoundRect(search, 20, 20, pen(dark ? 0x26FFFFFF : 0x99FFFFFF, 1));
        Paint glass = pen(gray(dark), 1.7f);
        canvas.drawCircle(36, 79, 6, glass);
        canvas.drawLine(40.5f, 83.5f, 45, 88, glass);
        text(canvas, s("Buscar en el correo\u2026", "Search mail\u2026"), 54, 85, 13.5f, gray(dark), "sans-serif", Paint.Align.LEFT);
    }

    private static void avatar(Context c, Canvas canvas, float x, float y, float r, boolean dark) {
        Bitmap photo = photo(c).exists() ? BitmapFactory.decodeFile(photo(c).getPath()) : null;
        if (photo != null) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            BitmapShader shader = new BitmapShader(photo, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            Matrix fit = new Matrix();
            float scale = 2 * r / Math.min(photo.getWidth(), photo.getHeight());
            fit.setScale(scale, scale);
            fit.postTranslate(x - photo.getWidth() * scale / 2, y - photo.getHeight() * scale / 2);
            shader.setLocalMatrix(fit);
            p.setShader(shader);
            canvas.drawCircle(x, y, r, p);
            return;
        }
        Paint line = pen(gray(dark), 1.6f);
        canvas.drawCircle(x, y, r - 1, line);
        canvas.drawCircle(x, y - 5, 5.5f, line);
        canvas.drawArc(new RectF(x - 10, y + 3, x + 10, y + 21), 200, 140, false, line);
    }

    /** Centro de cada boton de la barra: correo, tiempo, telefono, galeria y escribir. */
    static float[] spots(float w) {
        float left = 12, right = w - 76, unit = (right - left - 8) / 4.6f;
        return new float[] {left + 4 + unit * .8f, left + 4 + unit * 2.1f, left + 4 + unit * 3.1f, left + 4 + unit * 4.1f, w - 39};
    }

    /** La barra de abajo, de 70 de alto. */
    static void bar(Context c, Canvas canvas, float w) {
        boolean dark = dark(c);
        int ink = ink(dark);
        RectF pill = new RectF(12, 4, w - 76, 60);
        canvas.drawRoundRect(pill, 28, 28, fill(dark ? 0xF21E1E22 : 0xF2FAFAFB));
        canvas.drawRoundRect(pill, 28, 28, pen(dark ? 0x55FFFFFF : 0xFFFFFFFF, 1.6f));
        float[] x = spots(w);
        float unit = (pill.width() - 8) / 4.6f, y = 32;
        RectF chosen = new RectF(16, 9, 16 + unit * 1.6f, 55);
        canvas.drawRoundRect(chosen, 23, 23, fill(dark ? 0x22FFFFFF : 0x14000000));
        Paint line = pen(ink, 1.8f);

        // bandeja
        boolean label = unit * 1.6f >= 68;
        float in = label ? chosen.left + 20 : x[0];
        canvas.drawRoundRect(new RectF(in - 10, y - 10, in + 10, y + 10), 5, 5, line);
        Path tray = new Path();
        tray.moveTo(in - 9, y + 1.5f);
        tray.lineTo(in - 4, y + 1.5f);
        tray.lineTo(in - 2, y + 5);
        tray.lineTo(in + 2, y + 5);
        tray.lineTo(in + 4, y + 1.5f);
        tray.lineTo(in + 9, y + 1.5f);
        canvas.drawPath(tray, line);
        canvas.drawLine(in - 4, y - 5, in + 4, y - 5, line);
        canvas.drawLine(in - 4, y - 1.5f, in + 4, y - 1.5f, line);
        if (label) text(canvas, s("Correo", "Inbox"), in + 15, y + 4, 11.5f, ink, "sans-serif-medium", Paint.Align.LEFT);

        // tiempo: sol y nube
        float a = x[1];
        canvas.drawArc(new RectF(a - 1, y - 10.5f, a + 9, y - .5f), 180, 250, false, line);
        for (int deg = -90; deg <= 0; deg += 45) {
            double rad = Math.toRadians(deg);
            canvas.drawLine(a + 4 + (float) Math.cos(rad) * 7, y - 5.5f + (float) Math.sin(rad) * 7,
                a + 4 + (float) Math.cos(rad) * 9.5f, y - 5.5f + (float) Math.sin(rad) * 9.5f, line);
        }
        Path cloud = new Path();
        cloud.moveTo(a - 6, y + 9);
        cloud.cubicTo(a - 13, y + 9, a - 13, y, a - 6, y + .5f);
        cloud.cubicTo(a - 5, y - 7, a + 5, y - 6.5f, a + 5, y + 1);
        cloud.cubicTo(a + 11.5f, y + .5f, a + 11.5f, y + 9, a + 5, y + 9);
        cloud.close();
        canvas.drawPath(cloud, line);

        // telefono
        float t = x[2];
        Path phone = new Path();
        phone.moveTo(t - 9.5f, y - 6.5f);
        phone.cubicTo(t - 9.5f, y - 8.5f, t - 8, y - 10, t - 6, y - 10);
        phone.lineTo(t - 4, y - 10);
        phone.cubicTo(t - 3, y - 10, t - 1, y - 5, t - 1.5f, y - 4);
        phone.cubicTo(t - 2.5f, y - 2.5f, t - 4, y - 2, t - 4, y - 1.5f);
        phone.cubicTo(t - 2.5f, y + 1.5f, t + .5f, y + 4.5f, t + 3.5f, y + 5.5f);
        phone.cubicTo(t + 4.5f, y + 5, t + 5, y + 3, t + 6, y + 3);
        phone.cubicTo(t + 7, y + 2.5f, t + 10, y + 4.5f, t + 10, y + 5.5f);
        phone.lineTo(t + 10, y + 6.5f);
        phone.cubicTo(t + 10, y + 8.5f, t + 8.5f, y + 10, t + 6.5f, y + 10);
        phone.cubicTo(t - 2.5f, y + 10, t - 9.5f, y + 1.5f, t - 9.5f, y - 6.5f);
        canvas.drawPath(phone, line);

        // galeria
        float g = x[3];
        canvas.drawRoundRect(new RectF(g - 10, y - 9.5f, g + 10, y + 9.5f), 4.5f, 4.5f, line);
        canvas.drawCircle(g - 3.5f, y - 3.5f, 2, line);
        Path hill = new Path();
        hill.moveTo(g - 8.5f, y + 6.5f);
        hill.lineTo(g - 3, y + 1.5f);
        hill.lineTo(g + 1, y + 5);
        hill.lineTo(g + 4.5f, y + .5f);
        hill.lineTo(g + 9, y + 5);
        canvas.drawPath(hill, line);

        // escribir
        float e = x[4];
        canvas.drawCircle(e, y, 28, fill(0xFF3E96FA));
        canvas.drawCircle(e, y, 28, pen(0xFFBEDCFF, 1.6f));
        Path pencil = new Path();
        pencil.moveTo(e - 8, y + 8);
        pencil.lineTo(e - 6.5f, y + 2);
        pencil.lineTo(e + 4, y - 8.5f);
        pencil.lineTo(e + 8.5f, y - 4);
        pencil.lineTo(e - 2, y + 6.5f);
        pencil.close();
        canvas.drawPath(pencil, pen(0xFFFFFFFF, 1.8f));
        canvas.drawLine(e + 1, y - 5.5f, e + 5.5f, y - 1, pen(0xFFFFFFFF, 1.6f));
    }
}

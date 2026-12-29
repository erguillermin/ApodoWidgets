package com.blackbearblan.widgets.w.pagos;

import android.animation.ValueAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.nfc.NfcAdapter;
import android.nfc.cardemulation.CardEmulation;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** La capsula que sale de la barra de arriba: saludo, foto, semana y las apps de pago del telefono. */
final class Capsula {
    static final int NOTHING = 0, PHOTO = 1, ADD = 2;

    private static final class App {
        String pack, name, about;
        Drawable icon;
    }

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final View host;
    private final boolean en;
    private final List<App> apps = new ArrayList<>();
    private ValueAnimator moving;
    private float shape, step;    // forma (con rebote) y avance de 0 a 1
    private boolean open;
    private Bitmap bar, card, soft, softer;
    private boolean dark;    // en el menu negro la capsula tambien es negra
    private float startX, startY;    // de donde sale el boton redondo
    private final RectF from = new RectF(), panel = new RectF(), cross = new RectF();

    Capsula(View host, boolean en) {
        this.host = host;
        this.en = en;
    }

    boolean visible() { return open || step > 0; }

    static File photo(Context c) { return new File(c.getFilesDir(), "perfil.jpg"); }

    /* ---------- las apps de pago instaladas ---------- */

    private void add(PackageManager pm, Map<String, App> out, String pack, String about) {
        if (out.containsKey(pack) || pm.getLaunchIntentForPackage(pack) == null) return;
        try {
            App a = new App();
            a.pack = pack;
            a.name = pm.getApplicationLabel(pm.getApplicationInfo(pack, 0)).toString();
            a.icon = pm.getApplicationIcon(pack);
            a.about = about;
            out.put(pack, a);
        } catch (PackageManager.NameNotFoundException gone) {
            android.util.Log.w("Capsula", gone);
        }
    }

    private void find() {
        Context c = host.getContext();
        PackageManager pm = c.getPackageManager();
        Map<String, App> out = new LinkedHashMap<>();
        try {    // la que el telefono tiene puesta para pagar acercandolo
            NfcAdapter nfc = NfcAdapter.getDefaultAdapter(c);
            if (nfc != null) {
                CardEmulation cards = CardEmulation.getInstance(nfc);
                for (ResolveInfo r : pm.queryIntentServices(new Intent("android.nfc.cardemulation.action.HOST_APDU_SERVICE"), 0)) {
                    ComponentName s = new ComponentName(r.serviceInfo.packageName, r.serviceInfo.name);
                    if (cards.isDefaultServiceForCategory(s, CardEmulation.CATEGORY_PAYMENT))
                        add(pm, out, s.getPackageName(), en ? "Your default for tap to pay" : "La que tienes para pagar");
                }
            }
        } catch (Exception e) {
            android.util.Log.w("Capsula", e);
        }
        add(pm, out, "com.google.android.apps.walletnfcrel", en ? "Pay with your phone" : "Pagar con el m\u00f3vil");
        add(pm, out, "com.samsung.android.spay", en ? "Pay with your phone" : "Pagar con el m\u00f3vil");
        add(pm, out, "com.android.vending", en ? "Purchases and subscriptions" : "Compras y suscripciones");
        add(pm, out, "com.paypal.android.p2pmobile", en ? "Send and pay" : "Enviar y pagar");
        apps.clear();
        for (App a : out.values()) if (apps.size() < 4) apps.add(a);
    }

    /* ---------- el dibujo de la capsula, a 1000 de ancho ---------- */

    private static void text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align, float wide) {
        p.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        p.setTextAlign(align);
        p.setTextSize(size);
        float real = p.measureText(s);
        if (real > wide) p.setTextSize(size * wide / real);
        p.setColor(color);
        c.drawText(s, x, y + size * .35f, p);
    }

    private static void box(Canvas c, float l, float t, float r, float b, float round, int color) {
        p.setColor(color);
        c.drawRoundRect(new RectF(l, t, r, b), round, round, p);
    }

    private static void line(Canvas c, float x1, float y1, float x2, float y2, float thick, int color) {
        p.setColor(color);
        p.setStrokeWidth(thick);
        p.setStyle(Paint.Style.STROKE);
        c.drawLine(x1, y1, x2, y2, p);
        p.setStyle(Paint.Style.FILL);
    }

    private static void disc(Canvas c, float x, float y, float r, int color) {
        p.setColor(color);
        c.drawCircle(x, y, r, p);
    }

    private float height() { return 510 + 220 * Math.max(1, apps.size()) + 200; }

    private void face(Canvas c, float x, float y, float r) {
        File f = photo(host.getContext());
        Bitmap b = f.exists() ? BitmapFactory.decodeFile(f.getPath()) : null;
        Path round = new Path();
        round.addCircle(x, y, r, Path.Direction.CW);
        c.save();
        c.clipPath(round);
        if (b != null) {
            p.setColor(0xFF000000);
            c.drawBitmap(b, new Rect(0, 0, b.getWidth(), b.getHeight()), new RectF(x - r, y - r, x + r, y + r), p);
        } else {
            disc(c, x, y, r, 0xFFCDCDD0);
            disc(c, x, y - r * .2f, r * .34f, 0xFF78787E);
            disc(c, x, y + r * .8f, r * .6f, 0xFF78787E);
        }
        c.restore();
    }

    private void paint() {
        card = Bitmap.createBitmap(1000, Math.round(height()), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(card);
        int paper = dark ? 0xFF161618 : 0xFFFFFFFF, block = dark ? 0xFF242426 : 0xFFF5F5F6, chip = dark ? 0xFF343436 : 0xFFFFFFFF;
        int ink = dark ? 0xFFFFFFFF : 0xFF141416, mute = dark ? 0xFF98989C : 0xFF8C8C92, rim = dark ? 0xFF343436 : 0xFFE8E8EB;
        box(c, 0, 0, 1000, height(), 100, paper);
        Locale where = en ? Locale.UK : new Locale("es", "ES");
        Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR_OF_DAY);
        String hello = hour >= 6 && hour < 13 ? (en ? "Good morning" : "Buenos d\u00edas")
            : hour >= 13 && hour < 21 ? (en ? "Good afternoon" : "Buenas tardes") : (en ? "Good evening" : "Buenas noches");
        text(c, new java.text.SimpleDateFormat(en ? "d MMMM yyyy" : "d 'de' MMMM 'de' yyyy", where).format(now.getTime()), 60, 82, 32, mute, false, Paint.Align.LEFT, 700);
        text(c, hello, 60, 145, 56, ink, true, Paint.Align.LEFT, 700);
        face(c, 884, 118, 66);

        // la semana, de domingo a sabado, con hoy en naranja
        box(c, 40, 220, 960, 480, 60, block);
        String[] days = en ? new String[] {"S", "M", "T", "W", "T", "F", "S"} : new String[] {"D", "L", "M", "X", "J", "V", "S"};
        int today = now.get(Calendar.DAY_OF_WEEK) - 1;
        Calendar day = (Calendar) now.clone();
        day.add(Calendar.DAY_OF_MONTH, -today);
        for (int i = 0; i < 7; i++) {
            float x = 108 + i * 130;
            text(c, days[i], x, 285, 36, ink, true, Paint.Align.CENTER, 90);
            if (i == today) {
                disc(c, x, 380, 42, 0xFFFF844B);
                disc(c, x, 449, 6, 0xFFFF844B);
            }
            text(c, String.valueOf(day.get(Calendar.DAY_OF_MONTH)), x, 380, 34, i == today ? 0xFFFFFFFF : dark ? 0xFFD0D0D4 : 0xFF505056, true, Paint.Align.CENTER, 90);
            day.add(Calendar.DAY_OF_MONTH, 1);
        }

        // una fila por cada app de pago
        for (int i = 0; i < Math.max(1, apps.size()); i++) {
            float y = 510 + i * 220;
            box(c, 40, y, 960, y + 200, 56, block);
            if (apps.isEmpty()) {
                text(c, en ? "No payment apps found" : "No encuentro apps de pago", 500, y + 100, 40, ink, true, Paint.Align.CENTER, 840);
                break;
            }
            App a = apps.get(i);
            disc(c, 140, y + 100, 64, chip);
            a.icon.setBounds(92, Math.round(y + 52), 188, Math.round(y + 148));
            a.icon.draw(c);
            text(c, a.name, 246, y + 76, 40, ink, true, Paint.Align.LEFT, 620);
            text(c, a.about, 246, y + 132, 33, mute, false, Paint.Align.LEFT, 620);
            for (int j = 0; j < 3; j++) disc(c, 906, y + 74 + j * 28, 6, ink);
        }

        // la barra de abajo y el boton de anadir
        float n = height() - 175;
        box(c, 46, n - 2, 762, n + 132, 67, rim);
        box(c, 49, n + 1, 759, n + 129, 64, paper);
        box(c, 60, n + 12, 310, n + 118, 53, block);
        box(c, 96, n + 39, 148, n + 91, 14, ink);
        box(c, 108, n + 52, 136, n + 61, 4, block);
        text(c, en ? "Home" : "Inicio", 170, n + 65, 34, ink, true, Paint.Align.LEFT, 130);
        for (int k = 0; k < 3; k++) {
            float x = 400 + k * 135, y = n + 65;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(5);
            p.setColor(0xFFB4B4BA);
            c.drawRoundRect(new RectF(x - 27, y - 27, x + 27, y + 27), 13, 13, p);
            if (k == 0) {
                c.drawCircle(x, y - 9, 5, p);
                c.drawCircle(x - 10, y + 10, 5, p);
                c.drawCircle(x + 10, y + 10, 5, p);
            } else if (k == 1) {
                c.drawLine(x - 12, y - 8, x + 12, y - 8, p);
                c.drawLine(x - 12, y + 8, x + 12, y + 8, p);
            } else c.drawLine(x - 27, y - 10, x + 27, y - 10, p);
            p.setStyle(Paint.Style.FILL);
        }
        disc(c, 885, n + 65, 70, dark ? 0xFFFFFFFF : 0xFF080809);
        line(c, 885, n + 41, 885, n + 89, 6, dark ? 0xFF080809 : 0xFFFFFFFF);
        line(c, 861, n + 65, 909, n + 65, 6, dark ? 0xFF080809 : 0xFFFFFFFF);

        // dos copias pequenas: al estirarlas se ven borrosas
        soft = Bitmap.createScaledBitmap(card, 125, Math.max(1, card.getHeight() / 8), true);
        softer = Bitmap.createScaledBitmap(soft, 42, Math.max(1, card.getHeight() / 24), true);
    }

    /* ---------- abrir, cerrar y tocar ---------- */

    void open(Bitmap bar, RectF holder, float startX, float startY, float screen, boolean dark, float u) {
        if (visible()) return;
        this.bar = bar;
        from.set(holder);
        this.dark = dark;
        this.startX = startX;
        this.startY = startY;
        find();
        paint();
        float wide = Math.min(500 * u, holder.width() + 20 * u), tall = height() * wide / 1000;
        float top = Math.max(20 * u, Math.min(holder.top, screen - tall - 100 * u));    // que quepa con su boton
        panel.set(holder.centerX() - wide / 2, top, holder.centerX() + wide / 2, top + tall);
        cross.set(panel.right - 104 * u, panel.bottom + 22 * u, panel.right - 36 * u, panel.bottom + 90 * u);
        open = true;
        move(true);
    }

    void close() {
        if (!open) return;
        open = false;
        move(false);
    }

    /** Vuelve a dibujarse, por si ha cambiado la foto. */
    void refresh() {
        if (!visible()) return;
        paint();
        host.invalidate();
    }

    private static float spring(float t) {
        return t >= 1 ? 1 : (float) (1 - Math.exp(-6.2 * t) * Math.cos(8.5 * t));
    }

    private void move(final boolean opening) {
        if (moving != null) moving.cancel();
        final float shapeWas = shape, stepWas = step;
        moving = ValueAnimator.ofFloat(0, 1);
        moving.setDuration(opening ? 730 : 520);
        moving.setInterpolator(new LinearInterpolator());
        moving.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator v) {
                float t = (Float) v.getAnimatedValue();
                if (opening) {
                    shape = t >= 1 ? 1 : shapeWas + (1 - shapeWas) * spring(t * 1.15f);
                    step = stepWas + (1 - stepWas) * Math.min(1, t * 1.25f);
                } else {
                    float e = t * t * (3 - 2 * t);
                    shape = shapeWas * (1 - e);
                    step = stepWas * (1 - e);
                }
                host.invalidate();
            }
        });
        moving.start();
    }

    /** Toque con la capsula abierta. Devuelve PHOTO o ADD si la pantalla tiene que hacer algo. */
    int tap(float x, float y) {
        if (!open) return NOTHING;
        if (cross.contains(x, y) || !panel.contains(x, y)) {
            close();
            return NOTHING;
        }
        float k = 1000 / panel.width(), cx = (x - panel.left) * k, cy = (y - panel.top) * k;
        if (cy < 210 && cx > 790) return PHOTO;
        float n = height() - 175;
        if (cy > n - 10 && cx > 790) return ADD;
        for (int i = 0; i < apps.size(); i++) {
            if (cy < 510 + i * 220 || cy > 710 + i * 220) continue;
            Context c = host.getContext();
            Intent go = c.getPackageManager().getLaunchIntentForPackage(apps.get(i).pack);
            try {
                if (go != null) c.startActivity(go.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Exception e) {
                android.util.Log.w("Capsula", e);
            }
        }
        return NOTHING;
    }

    private static float clamp(float v) { return Math.max(0, Math.min(1, v)); }

    private static float mix(float a, float b, float t) { return a + (b - a) * t; }

    private void stamp(Canvas c, Bitmap b, RectF to, float alpha) {
        if (alpha <= .01f) return;
        p.setColor(Math.round(255 * clamp(alpha)) << 24);
        c.drawBitmap(b, new Rect(0, 0, b.getWidth(), b.getHeight()), to, p);
    }

    void draw(Canvas c, float w, float h, float u) {
        if (!visible()) return;
        p.setColor(Math.round(150 * clamp(step * 1.4f)) << 24);
        c.drawRect(new RectF(0, 0, w, h), p);
        RectF now = new RectF(mix(from.left, panel.left, shape), mix(from.top, panel.top, shape),
            mix(from.right, panel.right, shape), mix(from.bottom, panel.bottom, shape));
        float round = mix(34 * u, 50 * u, clamp(shape));
        Path edge = new Path();
        edge.addRoundRect(now, round, round, Path.Direction.CW);
        c.save();
        c.clipPath(edge);
        // la barra se apaga, entra el fondo y el contenido aparece borroso y se enfoca
        stamp(c, bar, now, 1 - (step - .15f) / .35f);
        p.setColor(Math.round(255 * clamp((step - .12f) / .45f)) << 24 | (dark ? 0x161618 : 0xFFFFFF));
        c.drawRect(now, p);
        float k = clamp((step - .3f) / .55f);
        if (k > 0) {
            float seen = clamp(k * 1.3f);
            if (k < .5f) {
                stamp(c, softer, now, seen);
                stamp(c, soft, now, k * 2);
            } else if (k < 1) {
                stamp(c, soft, now, 1);
                stamp(c, card, now, (k - .5f) * 2);
            } else stamp(c, card, now, 1);
        }
        c.restore();

        // "Anadir" se convierte en un boton redondo y el + gira hasta ser una x
        if (step <= .04f) return;
        float cx = mix(startX, cross.centerX(), shape), cy = mix(startY, cross.centerY(), shape);
        float r = mix(23 * u, 34 * u, clamp(shape));
        int grey = Math.round(mix(105, 62, step));
        disc(c, cx, cy, r, 0xFF000000 | grey * 0x010101);
        // el + gira y deja paso al icono de salir
        float turned = clamp((step - .45f) / .35f);
        if (turned < 1) {
            double a = Math.toRadians(90 * turned);
            float long2 = 13 * u, co = (float) Math.cos(a) * long2, si = (float) Math.sin(a) * long2;
            int ink = Math.round(255 * (1 - turned)) << 24 | 0xFFFFFF;
            line(c, cx - co, cy - si, cx + co, cy + si, 3.4f * u, ink);
            line(c, cx + si, cy - co, cx - si, cy + co, 3.4f * u, ink);
        }
        if (turned > 0) Pantalla.exit(c, cx, cy, 14 * u, Math.round(255 * turned) << 24 | 0xFFFFFF);
    }
}

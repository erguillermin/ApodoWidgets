package com.blackbearblan.widgets.w.casa;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

/** Las tres habitaciones: nombres, fotos, enlaces y estado. Todo se guarda solo en el movil. */
final class Salas {
    static final int N = 3, SCENES = 4, DEVICES = 4;
    static final int RELAX = 0, BRIGHT = 1, CINEMA = 2, OFF = 3;
    static final int[] LEVEL = {40, 100, 12, 0};
    /** Los ambientes ordenados de menos a mas luz. */
    private static final int[] STEPS = {OFF, CINEMA, RELAX, BRIGHT};
    private static final int[][] PHOTOS = {
        {R.drawable.casa_r0_on, R.drawable.casa_r0_off},
        {R.drawable.casa_r1_on, R.drawable.casa_r1_off},
        {R.drawable.casa_r2_on, R.drawable.casa_r2_off}};
    private static final HashMap<String, Bitmap> cache = new HashMap<String, Bitmap>();

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("casa", Context.MODE_PRIVATE); }

    static String s(String es, String en) { return T.en() ? en : es; }

    private static String value(Context c, String key, String start) {
        String v = prefs(c).getString(key, "").trim();
        return v.length() > 0 ? v : start;
    }

    static String name(Context c, int r) {
        String[] start = {s("Dormitorio", "Bedroom"), s("Dormitorio 2", "Bedroom 2"), s("Sal\u00f3n", "Living room")};
        return value(c, "name" + r, start[r]);
    }

    static String sceneName(int i) {
        String[] es = {"Relax", "Claro", "Cine", "Apagar"}, en = {"Relax", "Bright", "Cinema", "Off"};
        return (T.en() ? en : es)[i];
    }

    static String deviceName(Context c, int r, int i) {
        String[] start = {s("L\u00e1mpara", "Lamp"), s("Tira LED", "LED strip"), s("Tele", "TV"), s("Altavoz", "Speaker")};
        return value(c, "dn" + r + "_" + i, start[i]);
    }

    static String sceneLink(Context c, int r, int scene) { return prefs(c).getString("s" + r + "_" + scene, "").trim(); }

    static String deviceLink(Context c, int r, int i, boolean on) {
        return prefs(c).getString((on ? "don" : "doff") + r + "_" + i, "").trim();
    }

    static int room(Context c) { return Math.max(0, Math.min(N - 1, prefs(c).getInt("room", 0))); }

    static void room(Context c, int r) { prefs(c).edit().putInt("room", r).apply(); }

    static int level(Context c, int r) { return prefs(c).getInt("level" + r, 40); }

    static int scene(Context c, int r) { return prefs(c).getInt("scene" + r, RELAX); }

    static void scene(Context c, int r, int scene) {
        prefs(c).edit().putInt("scene" + r, scene).putInt("level" + r, LEVEL[scene]).apply();
    }

    /** El ambiente con mas (+1) o menos (-1) luz que el actual. */
    static int step(Context c, int r, int direction) {
        int now = scene(c, r);
        for (int i = 0; i < STEPS.length; i++)
            if (STEPS[i] == now) return STEPS[Math.max(0, Math.min(STEPS.length - 1, i + direction))];
        return now;
    }

    static int nearest(float level) {
        int best = OFF;
        for (int i = 0; i < SCENES; i++)
            if (Math.abs(LEVEL[i] - level) < Math.abs(LEVEL[best] - level)) best = i;
        return best;
    }

    static boolean device(Context c, int r, int i) { return prefs(c).getBoolean("dv" + r + "_" + i, false); }

    static void device(Context c, int r, int i, boolean on) { prefs(c).edit().putBoolean("dv" + r + "_" + i, on).apply(); }

    static boolean linked(Context c, int r) {
        for (int i = 0; i < SCENES; i++) if (sceneLink(c, r, i).length() > 0) return true;
        return false;
    }

    static String status(Context c, int r, int level) {
        String text = level > 0 ? s("Luz al ", "Light at ") + level + " %" : s("Luz apagada", "Light off");
        return linked(c, r) ? text : text + s(" \u00b7 sin enlaces", " \u00b7 no links");
    }

    static File file(Context c, int r, boolean on) {
        return new File(c.getFilesDir(), "casa_r" + r + (on ? "_on" : "_off") + ".jpg");
    }

    static synchronized void forget() { cache.clear(); }

    private static synchronized Bitmap photo(Context c, int r, boolean on) {
        String key = r + (on ? "on" : "off");
        Bitmap b = cache.get(key);
        if (b != null) return b;
        File own = file(c, r, on);
        if (own.exists()) b = BitmapFactory.decodeFile(own.getPath());
        if (b == null) b = BitmapFactory.decodeResource(c.getResources(), PHOTOS[r][on ? 0 : 1]);
        cache.put(key, b);
        return b;
    }

    /** La habitacion con la luz a "level" (0 a 100), recortada para llenar el hueco. */
    static void drawRoom(Context c, Canvas canvas, int r, RectF into, float level) {
        float k = (float) Math.pow(Math.max(0, Math.min(100, level)) / 100f, .85);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        // con foto propia encendida y sin foto apagada, se oscurece la encendida
        if (file(c, r, true).exists() && !file(c, r, false).exists()) {
            ColorMatrix night = new ColorMatrix();
            night.setSaturation(.45f);
            ColorMatrix dim = new ColorMatrix();
            dim.setScale(.2f, .24f, .34f, 1);
            night.postConcat(dim);
            p.setColorFilter(new ColorMatrixColorFilter(night));
            crop(canvas, photo(c, r, true), into, p);
        } else {
            crop(canvas, photo(c, r, false), into, p);
        }
        p.setColorFilter(null);
        p.setAlpha(Math.round(255 * k));
        crop(canvas, photo(c, r, true), into, p);
    }

    private static void crop(Canvas canvas, Bitmap b, RectF into, Paint p) {
        float want = into.width() / into.height(), have = (float) b.getWidth() / b.getHeight();
        int w = b.getWidth(), h = b.getHeight();
        if (have > want) w = Math.round(h * want);
        else h = Math.round(w / want);
        int x = (b.getWidth() - w) / 2, y = (b.getHeight() - h) / 2;
        canvas.drawBitmap(b, new Rect(x, y, x + w, y + h), into, p);
    }

    /** Abre el enlace en segundo plano. Devuelve si el servicio ha respondido bien. */
    static boolean open(String link) {
        if (!link.startsWith("https://")) return false;
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(link).openConnection();
            connection.setConnectTimeout(3500);
            connection.setReadTimeout(3500);
            int code = connection.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    static void send(final Context context, final String link) {
        if (link.length() == 0) return;
        final Context c = context.getApplicationContext();
        new Thread() {
            public void run() {
                if (!open(link)) failed(c);
            }
        }.start();
    }

    static void failed(final Context c) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
            public void run() {
                android.widget.Toast.makeText(c, s("No se ha podido enviar la orden", "Could not send the command"),
                    android.widget.Toast.LENGTH_LONG).show();
            }
        });
    }
}

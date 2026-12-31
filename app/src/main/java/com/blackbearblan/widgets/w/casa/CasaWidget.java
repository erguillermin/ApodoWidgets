package com.blackbearblan.widgets.w.casa;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Bundle;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.R;

/** Mi casa: tres habitaciones con su foto, su luz y sus ambientes. */
public class CasaWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) update(c, m, id);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        update(c, m, id);
    }

    static int[] ids(Context c) {
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, CasaWidget.class));
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : ids(c)) update(c, m, id);
    }

    private static int[] size(Context c, AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        boolean land = c.getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        int width = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int height = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        return new int[] {width > 0 ? width : 340, height > 0 ? height : 420};
    }

    private static float density(Context c) {
        return Math.min(2f, c.getResources().getDisplayMetrics().density);
    }

    /** Un fotograma del fundido de luz: solo cambia el dibujo. */
    static void frame(Context c, float level) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : ids(c)) {
            int[] s = size(c, m, id);
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ca_widget);
            v.setImageViewBitmap(R.id.ca_img, picture(c, s[0], s[1], density(c), level));
            m.partiallyUpdateAppWidget(id, v);
        }
    }

    static void update(Context c, AppWidgetManager m, int id) {
        int[] s = size(c, m, id);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ca_widget);
        v.setImageViewBitmap(R.id.ca_img, picture(c, s[0], s[1], density(c), Salas.level(c, Salas.room(c))));
        v.setOnClickPendingIntent(R.id.ca_switch, action(c, "switch", 0));
        int[] tabs = {R.id.ca_t0, R.id.ca_t1, R.id.ca_t2};
        for (int i = 0; i < tabs.length; i++) v.setOnClickPendingIntent(tabs[i], action(c, "sala", i));
        int[] scenes = {R.id.ca_s0, R.id.ca_s1, R.id.ca_s2, R.id.ca_s3};
        for (int i = 0; i < scenes.length; i++) v.setOnClickPendingIntent(scenes[i], action(c, "escena", i));
        v.setOnClickPendingIntent(R.id.ca_less, action(c, "paso", -1));
        v.setOnClickPendingIntent(R.id.ca_more, action(c, "paso", 1));
        Intent open = new Intent(c, CasaPantalla.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        v.setOnClickPendingIntent(R.id.ca_photo, PendingIntent.getActivity(c, 0, open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        m.updateAppWidget(id, v);
    }

    private static PendingIntent action(Context c, String what, int value) {
        Intent intent = new Intent(c, CasaAccion.class).setData(Uri.parse("casa:" + what + "/" + value))
            .putExtra("que", what).putExtra("valor", value);
        return PendingIntent.getBroadcast(c, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** El dibujo del widget; las zonas que se tocan de ca_widget.xml usan las mismas medidas. */
    public static Bitmap picture(Context c, int width, int height, float d) {
        return picture(c, width, height, d, Salas.level(c, Salas.room(c)));
    }

    private static Bitmap picture(Context c, int width, int height, float d, float level) {
        int room = Salas.room(c), scene = Salas.scene(c, room);
        Bitmap b = Bitmap.createBitmap(Math.round(width * d), Math.round(height * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        canvas.scale(d, d);
        Path round = new Path();
        round.addRoundRect(new RectF(0, 0, width, height), 26, 26, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(round);
        canvas.drawColor(0xFF111C1D);
        float end = height - 112;
        Salas.drawRoom(c, canvas, room, new RectF(0, 0, width, end), level);
        Paint p = new Paint();
        p.setShader(new LinearGradient(0, end - 90, 0, end, 0x00111C1D, 0xFF111C1D, Shader.TileMode.CLAMP));
        canvas.drawRect(0, end - 90, width, end, p);
        p.setShader(new LinearGradient(0, 0, 0, 100, 0x99000000, 0x00000000, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, width, 100, p);
        canvas.restore();
        Dibujo.box(canvas, .5f, .5f, width - .5f, height - .5f, 26, 0, Dibujo.white(70));

        Dibujo.text(canvas, Salas.name(c, room), 18, 30, 19, Dibujo.white(255), true, Paint.Align.LEFT);
        Dibujo.text(canvas, Salas.status(c, room, Salas.level(c, room)), 18, 47, 11, Dibujo.white(200), false, Paint.Align.LEFT);
        Dibujo.toggle(canvas, width - 56, 16, 40, 22, Salas.level(c, room) > 0);
        float tab = (width - 28) / 3f;
        for (int i = 0; i < Salas.N; i++) {
            float x = 14 + i * tab;
            boolean on = i == room;
            Dibujo.box(canvas, x + 2, 60, x + tab - 2, 86, 13, on ? Dibujo.white(62) : 0x40000000, Dibujo.white(on ? 160 : 50));
            Dibujo.text(canvas, Salas.name(c, i), x + tab / 2, 77, 11, Dibujo.white(on ? 255 : 190), on, Paint.Align.CENTER);
        }
        Dibujo.text(canvas, Salas.s("Brillo", "Brightness"), 18, height - 134, 11, Dibujo.white(200), false, Paint.Align.LEFT);
        Dibujo.text(canvas, Math.round(level) + " %", width - 18, height - 134, 11, Dibujo.white(200), false, Paint.Align.RIGHT);
        Dibujo.bar(canvas, 18, width - 18, height - 128, 5, level);
        float column = (width - 28) / 4f;
        for (int i = 0; i < Salas.SCENES; i++) {
            float x = 14 + column * (i + .5f);
            boolean on = i == scene;
            Dibujo.circle(canvas, x, height - 96, 20, Dibujo.white(on ? 75 : 18), Dibujo.white(on ? 210 : 45));
            Dibujo.icon(canvas, i, x, height - 96, 19, Dibujo.white(255));
            Dibujo.text(canvas, Salas.sceneName(i), x, height - 63, 10.5f, Dibujo.white(on ? 255 : 180), on, Paint.Align.CENTER);
        }
        float half = width / 2f;
        Dibujo.box(canvas, 14, height - 52, half - 4, height - 14, 19, Dibujo.white(18), Dibujo.white(60));
        Dibujo.box(canvas, half + 4, height - 52, width - 14, height - 14, 19, Dibujo.white(18), Dibujo.white(60));
        Dibujo.text(canvas, Salas.s("\u2212  Menos luz", "\u2212  Less light"), (14 + half - 4) / 2, height - 29, 12, Dibujo.white(255), false, Paint.Align.CENTER);
        Dibujo.text(canvas, Salas.s("+  M\u00e1s luz", "+  More light"), (half + 4 + width - 14) / 2, height - 29, 12, Dibujo.white(255), false, Paint.Align.CENTER);
        return b;
    }
}

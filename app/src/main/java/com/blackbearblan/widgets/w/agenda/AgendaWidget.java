package com.blackbearblan.widgets.w.agenda;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.text.TextPaint;
import android.text.TextUtils;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.T;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/** Calendario del mes con las citas de hoy, boton de mensajes e interruptor de dia y noche. */
public class AgendaWidget extends AppWidgetProvider {
    static final String TOGGLE = "com.blackbearblan.widgets.w.agenda.TOGGLE";

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) update(c, m, id);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        update(c, m, id);
    }

    @Override
    public void onReceive(final Context c, Intent intent) {
        String action = intent.getAction();
        if (TOGGLE.equals(action)) {
            animate(c);
        } else if (Intent.ACTION_PROVIDER_CHANGED.equals(action) || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            refresh(c);
        } else {
            super.onReceive(c, intent);
        }
    }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, AgendaWidget.class))) update(c, m, id);
    }

    private void animate(final Context c) {
        final boolean toDay = !Tema.day(c);
        Tema.day(c, toDay);
        final BroadcastReceiver.PendingResult pending = goAsync();
        new Thread() {
            public void run() {
                try {
                    AppWidgetManager m = AppWidgetManager.getInstance(c);
                    int[] ids = m.getAppWidgetIds(new ComponentName(c, AgendaWidget.class));
                    final int frames = 16;
                    for (int i = 1; i <= frames; i++) {
                        float t = (float) i / frames;
                        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ag_widget);
                        v.setImageViewBitmap(R.id.ag_sw, knob(c, toDay ? 1 - t : t, toDay));
                        m.partiallyUpdateAppWidget(ids, v);
                        Thread.sleep(45);
                    }
                    refresh(c);
                } catch (InterruptedException ignored) {
                } finally {
                    pending.finish();
                }
            }
        }.start();
    }

    private static float scale(Context c) {
        return Math.min(2.5f, c.getResources().getDisplayMetrics().density);
    }

    private static Bitmap knob(Context c, float t, boolean day) {
        float d = scale(c);
        Bitmap b = Bitmap.createBitmap(Math.round(84 * d), Math.round(56 * d), Bitmap.Config.ARGB_8888);
        Tema.toggle(new Canvas(b), 42 * d, 28 * d, d, t, day);
        return b;
    }

    static void update(Context c, AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        boolean land = c.getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        int width = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int height = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (width <= 0) width = 340;
        if (height <= 0) height = 440;
        boolean day = Tema.day(c);
        float d = scale(c);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ag_widget);
        v.setImageViewBitmap(R.id.ag_img, picture(c, width, height, d, false));
        v.setImageViewBitmap(R.id.ag_sw, knob(c, day ? 0 : 1, day));
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        v.setOnClickPendingIntent(R.id.ag_sw, PendingIntent.getBroadcast(c, 0,
            new Intent(c, AgendaWidget.class).setAction(TOGGLE), flags));
        Intent messages = new Intent(c, MensajesActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        v.setOnClickPendingIntent(R.id.ag_msg, PendingIntent.getActivity(c, 1, messages, flags));
        Intent open = Datos.calendar(c)
            ? new Intent(Intent.ACTION_VIEW, Uri.parse(CalendarContract.CONTENT_URI + "/time/" + System.currentTimeMillis()))
            : new Intent(c, MensajesActivity.class).putExtra("permisos", true);
        v.setOnClickPendingIntent(R.id.ag_cal, PendingIntent.getActivity(c, 2, open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags));
        m.updateAppWidget(id, v);
    }

    /** El dibujo del widget. Con "toggle" incluye el interruptor (para la vista previa). */
    public static Bitmap picture(Context c, int width, int height, float d, boolean toggle) {
        boolean day = Tema.day(c);
        Bitmap b = Bitmap.createBitmap(Math.round(width * d), Math.round(height * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        canvas.scale(d, d);
        Tema.background(canvas, width, height, 28, day);
        TextPaint p = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        Typeface regular = Typeface.create("sans-serif", Typeface.NORMAL);
        Typeface bold = Typeface.create("sans-serif-medium", Typeface.BOLD);

        Calendar now = Calendar.getInstance();
        Calendar first = (Calendar) now.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        first.set(Calendar.HOUR_OF_DAY, 12);
        int lead = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7;    // semana de lunes a domingo
        int days = now.getActualMaximum(Calendar.DAY_OF_MONTH);
        int rows = (lead + days + 6) / 7;
        Map<Integer, List<Datos.Event>> events = Datos.events(c, Datos.julian(first), Datos.julian(first) + days);

        text(canvas, p, String.valueOf(now.get(Calendar.YEAR)), 22, 30, 12, Tema.muted(day), regular, Paint.Align.LEFT);
        String month = new SimpleDateFormat("LLLL", T.locale()).format(now.getTime());
        month = month.substring(0, 1).toUpperCase(T.locale()) + month.substring(1);
        p.setTypeface(bold);
        p.setTextSize(27);
        float room = width - 190;
        text(canvas, p, month, 22, 60, Math.min(27, 27 * room / Math.max(room, p.measureText(month))), Tema.fg(day), bold, Paint.Align.LEFT);

        // boton de mensajes, en el sitio de la zona que se toca (52 x 52 a 12 del borde)
        RectF button = new RectF(width - 60, 18, width - 16, 62);
        box(canvas, button, 15, Tema.box(day), Tema.edge(day));
        bubble(canvas, button.centerX(), button.centerY(), Tema.fg(day));
        int unread = Datos.unread(c);
        if (unread > 0) {
            fill(canvas, new RectF(width - 27, 11, width - 8, 30), 10, Tema.BADGE);
            text(canvas, p, unread > 99 ? "99+" : String.valueOf(unread), width - 17.5f, 24.5f, unread > 99 ? 9 : 11, 0xFFFFFFFF, bold, Paint.Align.CENTER);
        }
        if (toggle) Tema.toggle(canvas, width - 110, 40, 1, day ? 0 : 1, day);

        // el mes; las citas de hoy van debajo si hay sitio
        float agendaRoom = height > 360 ? Math.min(height * .34f, 190) : 0;
        float top = 80, bottom = height - 12 - (agendaRoom > 0 ? agendaRoom + 10 : 0);
        fill(canvas, new RectF(10, top - 4, width - 10, bottom), 22, Tema.glass(day));
        float cell = (width - 32) / 7f, row = (bottom - top - 24) / rows;
        String[] week = T.en() ? new String[] {"M", "T", "W", "T", "F", "S", "S"} : new String[] {"L", "M", "X", "J", "V", "S", "D"};
        for (int i = 0; i < 7; i++)
            text(canvas, p, week[i], 16 + cell * (i + .5f), top + 15, 11.5f, Tema.muted(day), regular, Paint.Align.CENTER);
        Calendar each = (Calendar) first.clone();
        each.add(Calendar.DAY_OF_MONTH, -lead);
        for (int i = 0; i < rows * 7; i++) {
            float x = 16 + cell * (i % 7 + .5f), y = top + 22 + row * (i / 7 + .5f);
            boolean inside = each.get(Calendar.MONTH) == now.get(Calendar.MONTH);
            boolean today = inside && each.get(Calendar.DAY_OF_MONTH) == now.get(Calendar.DAY_OF_MONTH);
            if (today) {
                float half = Math.min(cell, row) * .48f;
                box(canvas, new RectF(x - half, y - half, x + half, y + half), 11, Tema.box(day), Tema.edge(day));
            }
            int colour = inside ? Tema.fg(day) : (Tema.muted(day) & 0x00FFFFFF) | 0x66000000;
            text(canvas, p, String.valueOf(each.get(Calendar.DAY_OF_MONTH)), x, y + 4.5f, Math.min(14, row * .62f), colour,
                today ? bold : regular, Paint.Align.CENTER);
            if (inside && events.containsKey(Datos.julian(each)))
                fill(canvas, new RectF(x - 6, y + Math.min(12, row * .42f) - 3, x + 6, y + Math.min(12, row * .42f)), 1.5f,
                    (Tema.fg(day) & 0x00FFFFFF) | 0xB0000000);
            each.add(Calendar.DAY_OF_MONTH, 1);
        }

        if (agendaRoom > 0) {
            float y = height - 12 - agendaRoom;
            fill(canvas, new RectF(10, y, width - 10, height - 12), 22, Tema.glass(day));
            String title = Tema.s("Hoy, ", "Today, ") + new SimpleDateFormat(T.en() ? "EEEE d" : "EEEE d", T.locale()).format(now.getTime());
            text(canvas, p, title, 24, y + 24, 14, Tema.fg(day), bold, Paint.Align.LEFT);
            List<Datos.Event> today = events.get(Datos.julian(now));
            if (!Datos.calendar(c)) {
                text(canvas, p, Tema.s("Toca aqu\u00ed para ver tus citas", "Tap here to see your events"), 24, y + 50, 13, Tema.muted(day), regular, Paint.Align.LEFT);
            } else if (today == null) {
                text(canvas, p, Tema.s("No hay citas", "No events"), 24, y + 50, 13, Tema.muted(day), regular, Paint.Align.LEFT);
            } else {
                float line = y + 34;
                SimpleDateFormat hour = new SimpleDateFormat("HH:mm", Locale());
                for (Datos.Event e : today) {
                    if (line + 40 > height - 16) break;
                    fill(canvas, new RectF(18, line, width - 18, line + 40), 12, Tema.chip(day));
                    fill(canvas, new RectF(26, line + 8, 30, line + 32), 2, (Tema.fg(day) & 0x00FFFFFF) | 0xA0000000);
                    p.setTypeface(regular);
                    p.setTextSize(13);
                    String name = TextUtils.ellipsize(e.title, p, width - 70, TextUtils.TruncateAt.END).toString();
                    text(canvas, p, name, 40, line + 18, 13, Tema.fg(day), regular, Paint.Align.LEFT);
                    String when = e.allDay ? Tema.s("Todo el d\u00eda", "All day")
                        : hour.format(new Date(e.begin)) + " \u2013 " + hour.format(new Date(e.end));
                    text(canvas, p, when, 40, line + 33, 11, Tema.muted(day), regular, Paint.Align.LEFT);
                    line += 46;
                }
            }
        }
        return b;
    }

    private static java.util.Locale Locale() { return T.locale(); }

    private static void text(Canvas c, TextPaint p, String s, float x, float y, float size, int color, Typeface face, Paint.Align align) {
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(face);
        p.setTextSize(size);
        p.setColor(color);
        p.setTextAlign(align);
        c.drawText(s, x, y, p);
        p.setTextAlign(Paint.Align.LEFT);
    }

    private static void fill(Canvas c, RectF r, float radius, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        c.drawRoundRect(r, radius, radius, p);
    }

    private static void box(Canvas c, RectF r, float radius, int color, int edge) {
        fill(c, r, radius, color);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1);
        p.setColor(edge);
        c.drawRoundRect(r, radius, radius, p);
    }

    private static void bubble(Canvas c, float x, float y, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
        android.graphics.Path path = new android.graphics.Path();
        path.moveTo(x - 9, y - 8);
        path.lineTo(x + 9, y - 8);
        path.lineTo(x + 9, y + 5);
        path.lineTo(x - 2, y + 5);
        path.lineTo(x - 7, y + 10);
        path.lineTo(x - 7, y + 5);
        path.lineTo(x - 9, y + 5);
        path.close();
        c.drawPath(path, p);
    }
}

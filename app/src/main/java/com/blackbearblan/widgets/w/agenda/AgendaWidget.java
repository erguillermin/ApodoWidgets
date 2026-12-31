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
import android.view.View;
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
    static final String DAY = "com.blackbearblan.widgets.w.agenda.DAY";
    static final String ALL = "com.blackbearblan.widgets.w.agenda.ALL";
    private static final int[] ROWS = {R.id.ag_r0, R.id.ag_r1, R.id.ag_r2, R.id.ag_r3, R.id.ag_r4, R.id.ag_r5};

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
        } else if (DAY.equals(action)) {
            select(c, intent.getLongExtra("dia", System.currentTimeMillis()));
            refresh(c);
        } else if (ALL.equals(action)) {
            Tema.prefs(c).edit().remove("selOn").apply();
            refresh(c);
        } else if (Intent.ACTION_PROVIDER_CHANGED.equals(action) || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            refresh(c);
        } else {
            super.onReceive(c, intent);
        }
    }

    /** El dia tocado, o null para ver todos los mensajes. Cuando cambia la fecha se vuelve a todos. */
    static Calendar selected(Context c) {
        Calendar now = Calendar.getInstance();
        if (Tema.prefs(c).getInt("selOn", 0) != Datos.julian(now)) return null;
        now.setTimeInMillis(Tema.prefs(c).getLong("sel", now.getTimeInMillis()));
        return now;
    }

    /** Tocar otra vez el dia marcado vuelve a todos los mensajes. */
    private static void select(Context c, long when) {
        Calendar tapped = Calendar.getInstance();
        tapped.setTimeInMillis(when);
        Calendar before = selected(c);
        if (before != null && Datos.julian(before) == Datos.julian(tapped)) Tema.prefs(c).edit().remove("selOn").apply();
        else Tema.prefs(c).edit().putLong("sel", when).putInt("selOn", Datos.julian(Calendar.getInstance())).apply();
    }

    private static float boxRoom(int height) { return height > 360 ? Math.min(height * .34f, 190) : 0; }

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
                    // primero el fondo, que es ligero; despues el resto
                    for (int id : ids) {
                        int[] size = size(c, m, id);
                        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ag_widget);
                        v.setImageViewBitmap(R.id.ag_img, picture(c, size[0], size[1], scale(c), false));
                        v.setImageViewBitmap(R.id.ag_sw, knob(c, toDay ? 0 : 1, toDay));
                        m.partiallyUpdateAppWidget(id, v);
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

    private static int[] size(Context c, AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        boolean land = c.getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        int width = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int height = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (width <= 0) width = 340;
        if (height <= 0) height = 440;
        return new int[] {width, height};
    }

    static void update(Context c, AppWidgetManager m, int id) {
        int[] size = size(c, m, id);
        int width = size[0], height = size[1];
        boolean day = Tema.day(c);
        float d = scale(c);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.ag_widget);
        v.setImageViewBitmap(R.id.ag_img, picture(c, width, height, d, false));
        v.setImageViewBitmap(R.id.ag_sw, knob(c, day ? 0 : 1, day));
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        v.setOnClickPendingIntent(R.id.ag_sw, PendingIntent.getBroadcast(c, 0,
            new Intent(c, AgendaWidget.class).setAction(TOGGLE), flags));
        Intent messages = new Intent(c, MensajesActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        v.setOnClickPendingIntent(R.id.ag_msg, PendingIntent.getActivity(c, 1, messages, flags));

        // el mes abre Google Calendar
        Intent calendar = Datos.calendar(c)
            ? new Intent(Intent.ACTION_VIEW, Uri.parse(CalendarContract.CONTENT_URI + "/time/" + System.currentTimeMillis()))
            : new Intent(c, MensajesActivity.class).putExtra("permisos", true);
        v.setOnClickPendingIntent(R.id.ag_title, PendingIntent.getActivity(c, 2, calendar.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags));

        // una zona para tocar encima de cada dia dibujado
        float px = c.getResources().getDisplayMetrics().density;
        float room = boxRoom(height);
        float bottom = height - 12 - (room > 0 ? room + 10 : 0);
        v.setViewPadding(R.id.ag_grid, Math.round(16 * px), Math.round(102 * px), Math.round(16 * px), Math.round((height - bottom + 2) * px));
        Calendar each = Calendar.getInstance();
        each.set(Calendar.DAY_OF_MONTH, 1);
        each.set(Calendar.HOUR_OF_DAY, 12);
        int lead = (each.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int rows = (lead + each.getActualMaximum(Calendar.DAY_OF_MONTH) + 6) / 7;
        each.add(Calendar.DAY_OF_MONTH, -lead);
        for (int r = 0; r < ROWS.length; r++) {
            v.setViewVisibility(ROWS[r], r < rows ? View.VISIBLE : View.GONE);
            v.removeAllViews(ROWS[r]);
            for (int i = 0; r < rows && i < 7; i++) {
                RemoteViews cell = new RemoteViews(c.getPackageName(), R.layout.ag_dia);
                int key = Datos.julian(each);
                PendingIntent tap;
                if (room > 0) {
                    Intent pick = new Intent(c, AgendaWidget.class).setAction(DAY)
                        .setData(Uri.parse("agenda://dia/" + key)).putExtra("dia", each.getTimeInMillis());
                    tap = PendingIntent.getBroadcast(c, 0, pick, flags);
                } else {
                    // widget pequeno: no hay recuadro, se abren directamente
                    Intent list = new Intent(messages).setData(Uri.parse("agenda://dia/" + key)).putExtra("dia", each.getTimeInMillis());
                    tap = PendingIntent.getActivity(c, 3, list, flags);
                }
                cell.setOnClickPendingIntent(R.id.ag_celda, tap);
                v.addView(ROWS[r], cell);
                each.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        v.setViewVisibility(R.id.ag_boxwrap, room > 0 ? View.VISIBLE : View.GONE);
        v.setViewVisibility(R.id.ag_listwrap, room > 0 && Datos.sms(c) ? View.VISIBLE : View.GONE);
        if (room > 0) {
            float top = height - 12 - room;
            v.setViewPadding(R.id.ag_boxwrap, Math.round(10 * px), Math.round(top * px), Math.round(10 * px), Math.round(12 * px));
            v.setViewPadding(R.id.ag_listwrap, Math.round(17 * px), Math.round((top + 34) * px), Math.round(17 * px), Math.round(17 * px));
            // sin permiso, el recuadro entero lo pide; con permiso, su titulo vuelve a todos
            v.setViewVisibility(R.id.ag_box, Datos.sms(c) ? View.GONE : View.VISIBLE);
            v.setOnClickPendingIntent(R.id.ag_box, PendingIntent.getActivity(c, 4, new Intent(messages).putExtra("permisos", true), flags));
            v.setViewPadding(R.id.ag_headwrap, Math.round(10 * px), Math.round(top * px), Math.round(10 * px), 0);
            v.setViewVisibility(R.id.ag_head, selected(c) != null ? View.VISIBLE : View.GONE);
            v.setOnClickPendingIntent(R.id.ag_head, PendingIntent.getBroadcast(c, 1,
                new Intent(c, AgendaWidget.class).setAction(ALL), flags));

            if (android.os.Build.VERSION.SDK_INT >= 31) {
                // la lista viaja dentro del widget: asi todo se redibuja a la vez y al momento
                v.setRemoteAdapter(R.id.ag_list, ListaService.items(c));
            } else {
                Intent items = new Intent(c, ListaService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
                items.setData(Uri.parse(items.toUri(Intent.URI_INTENT_SCHEME)));
                v.setRemoteAdapter(R.id.ag_list, items);
            }
            v.setPendingIntentTemplate(R.id.ag_list, PendingIntent.getActivity(c, 5, new Intent(messages),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE));
        }
        v.setViewVisibility(R.id.ag_headwrap, room > 0 ? View.VISIBLE : View.GONE);
        m.updateAppWidget(id, v);
        if (android.os.Build.VERSION.SDK_INT < 31) m.notifyAppWidgetViewDataChanged(id, R.id.ag_list);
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
        Map<Integer, List<Datos.Event>> events = Datos.events(c, Datos.julian(first) - lead, Datos.julian(first) - lead + rows * 7);
        Calendar chosen = selected(c);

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
        float agendaRoom = boxRoom(height);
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
            boolean picked = agendaRoom > 0 && chosen != null && Datos.julian(each) == Datos.julian(chosen);
            if (picked && !today) {
                float half = Math.min(cell, row) * .48f;
                box(canvas, new RectF(x - half, y - half, x + half, y + half), 11, Tema.box(day), Tema.BADGE);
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
            mensajes(c, canvas, p, width, y, day, chosen, toggle);
        }
        return b;
    }

    /** El titulo del recuadro de abajo. Los mensajes van encima, en una lista que se desliza. */
    private static void mensajes(Context c, Canvas canvas, TextPaint p, int width, float y, boolean day,
            Calendar chosen, boolean preview) {
        Typeface regular = Typeface.create("sans-serif", Typeface.NORMAL);
        Typeface bold = Typeface.create("sans-serif-medium", Typeface.BOLD);
        String title = Tema.s("Mensajes", "Messages"), side;
        if (chosen == null) {
            int unread = Datos.unread(c);
            side = unread > 0 ? unread + Tema.s(" sin leer", " unread") : "";
        } else {
            title = new SimpleDateFormat("EEEE d", T.locale()).format(chosen.getTime());
            title = title.substring(0, 1).toUpperCase(T.locale()) + title.substring(1);
            side = Tema.s("Ver todos", "See all");
        }
        text(canvas, p, title, 24, y + 24, 14, Tema.fg(day), bold, Paint.Align.LEFT);
        text(canvas, p, side, width - 24, y + 23, 11.5f, Tema.muted(day), regular, Paint.Align.RIGHT);
        if (preview) {
            // la vista previa de la galeria no tiene lista: dos tarjetas de muestra
            for (int i = 0; i < 2; i++) {
                float line = y + 34 + i * 49;
                fill(canvas, new RectF(17, line, width - 17, line + 44), 12, Tema.chip(day));
                text(canvas, p, i == 0 ? Tema.s("Mar\u00eda", "Maria") : Tema.s("Correos", "Post"), 30, line + 19, 13, Tema.fg(day), bold, Paint.Align.LEFT);
                text(canvas, p, i == 0 ? Tema.s("\u00bfComemos ma\u00f1ana?", "Lunch tomorrow?") : Tema.s("Tu paquete est\u00e1 en camino", "Your parcel is on its way"),
                    30, line + 36, 12, Tema.muted(day), regular, Paint.Align.LEFT);
            }
            return;
        }
        String empty = null;
        if (!Datos.sms(c)) empty = Tema.s("Toca aqu\u00ed para ver tus mensajes", "Tap here to see your texts");
        else if (chosen != null && Datos.day(c, chosen).isEmpty()) empty = Tema.s("No hay mensajes ese d\u00eda", "No texts that day");
        else if (chosen == null && Datos.threads(c).isEmpty()) empty = Tema.s("No hay mensajes", "No texts");
        if (empty != null) text(canvas, p, empty, 24, y + 54, 13, Tema.muted(day), regular, Paint.Align.LEFT);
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

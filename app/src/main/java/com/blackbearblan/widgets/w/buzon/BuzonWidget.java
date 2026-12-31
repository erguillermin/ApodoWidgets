package com.blackbearblan.widgets.w.buzon;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.GmailStore;
import com.blackbearblan.widgets.Imap;
import com.blackbearblan.widgets.LugarActivity;
import com.blackbearblan.widgets.R;
import java.util.ArrayList;
import java.util.List;

/** Correos en tarjetas que se deslizan, con el tiempo, el telefono y la galeria abajo. */
public class BuzonWidget extends AppWidgetProvider {
    private static final String MAIL = "com.blackbearblan.widgets.w.buzon.MAIL";
    private static final String WEATHER = "com.blackbearblan.widgets.w.buzon.WEATHER";
    private static final String BACK = "com.blackbearblan.widgets.w.buzon.BACK";
    private static volatile int turn;

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) update(c, m, id);
        if (System.currentTimeMillis() - GmailStore.prefs(c).getLong("synced", 0) > 60000 && Imap.connected(c)) {
            GmailStore.prefs(c).edit().putLong("synced", System.currentTimeMillis()).apply();
            sync(c);
        }
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        update(c, m, id);
    }

    @Override public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        if (WEATHER.equals(action)) {
            Buzon.prefs(c).edit().putBoolean("showing", true).apply();
            weather(c.getApplicationContext());
        } else if (BACK.equals(action)) {
            turn++;
            Buzon.prefs(c).edit().putBoolean("showing", false).apply();
            draw(c);
        } else if (MAIL.equals(action)) {
            draw(c);
            if (Imap.connected(c)) sync(c);
        } else {
            super.onReceive(c, intent);
        }
    }

    private void sync(Context c) {
        final PendingResult pending = goAsync();
        Imap.syncLater(c.getApplicationContext(), new Runnable() {
            public void run() {
                if (pending != null) pending.finish();
            }
        });
    }

    static void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, BuzonWidget.class))) update(c, m, id);
    }

    private static int[] size(AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        return w <= 0 || h <= 0 ? new int[] {340, 440} : new int[] {w, h};
    }

    private static float scale(Context c) { return Math.min(2.25f, c.getResources().getDisplayMetrics().density); }

    private static Bitmap paper(int w, float h, float d) {
        return Bitmap.createBitmap(Math.round(w * d), Math.round(h * d), Bitmap.Config.ARGB_8888);
    }

    private static int unread(Context c, List<String[]> mails) {
        if (!Imap.connected(c)) return mails.size();
        int n = 0;
        for (String[] mail : GmailStore.all(c)) if (mail.length > 5 && mail[5].equals("1")) n++;
        return n;
    }

    private static PendingIntent tell(Context c, int code, String action) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, BuzonWidget.class).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent open(Context c, int code, Intent intent) {
        return PendingIntent.getActivity(c, code, intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void update(Context c, AppWidgetManager m, int id) {
        int[] size = size(m, id);
        int w = size[0], h = size[1];
        float d = scale(c);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.bz_widget);
        List<String[]> mails = BuzonService.mails(c);

        Bitmap back = paper(w, h, d);
        Canvas canvas = new Canvas(back);
        canvas.scale(d, d);
        Buzon.head(c, canvas, w, h, unread(c, mails));
        v.setImageViewBitmap(R.id.bz_fondo, back);
        Bitmap bar = paper(w, 70, d);
        canvas = new Canvas(bar);
        canvas.scale(d, d);
        Buzon.bar(c, canvas, w);
        v.setImageViewBitmap(R.id.bz_barra, bar);

        boolean dark = Buzon.dark(c);
        v.setTextViewText(R.id.bz_vacio, Imap.connected(c) ? Buzon.s("No hay correos todav\u00eda", "No mail yet")
            : Buzon.s("Toca tu foto para conectar Gmail", "Tap your photo to connect Gmail"));
        v.setTextColor(R.id.bz_vacio, Buzon.gray(dark));
        if (Build.VERSION.SDK_INT >= 31) {
            RemoteViews.RemoteCollectionItems.Builder list = new RemoteViews.RemoteCollectionItems.Builder()
                .setViewTypeCount(2).setHasStableIds(false);
            java.util.Set<String> stars = Buzon.stars(c);
            for (int i = 0; i < mails.size(); i++) list.addItem(i, BuzonService.row(c, mails.get(i), stars));
            v.setRemoteAdapter(R.id.bz_lista, list.build());
        } else {
            Intent service = new Intent(c, BuzonService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            service.setData(Uri.parse(service.toUri(Intent.URI_INTENT_SCHEME)));
            v.setRemoteAdapter(R.id.bz_lista, service);
        }
        v.setEmptyView(R.id.bz_lista, R.id.bz_vacio);
        v.setPendingIntentTemplate(R.id.bz_lista, PendingIntent.getActivity(c, 9100, new Intent(c, BuzonAbrir.class),
            PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0)));

        Intent gmail = c.getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
        if (gmail == null) gmail = new Intent(c, BuzonAjustes.class);
        v.setOnClickPendingIntent(R.id.bz_titulo, open(c, 9101, gmail));
        v.setOnClickPendingIntent(R.id.bz_foto, open(c, 9102, new Intent(c, BuzonAjustes.class)));
        v.setOnClickPendingIntent(R.id.bz_buscar, open(c, 9103, new Intent(gmail)));
        v.setOnClickPendingIntent(R.id.bz_correo, tell(c, 9104, MAIL));
        v.setOnClickPendingIntent(R.id.bz_tiempo, tell(c, 9105, WEATHER));
        v.setOnClickPendingIntent(R.id.bz_telefono, open(c, 9106, new Intent(Intent.ACTION_DIAL)));
        v.setOnClickPendingIntent(R.id.bz_galeria, open(c, 9107,
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY)));
        v.setOnClickPendingIntent(R.id.bz_escribir, open(c, 9108,
            new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).setPackage("com.google.android.gm")));

        boolean showing = Buzon.prefs(c).getBoolean("showing", false);
        v.setViewVisibility(R.id.bz_tiempo_capa, showing ? View.VISIBLE : View.GONE);
        if (showing) {
            // lo guardado, sin pedir nada: aqui no se puede usar la red
            v.setImageViewBitmap(R.id.bz_tiempo_img, stored(c, w, h, d));
        }
        weatherTaps(c, v);
        m.updateAppWidget(id, v);
        if (Build.VERSION.SDK_INT < 31) m.notifyAppWidgetViewDataChanged(id, R.id.bz_lista);
    }

    private static Bitmap stored(Context c, int w, int h, float d) {
        Bitmap b = paper(w, h, d);
        Canvas canvas = new Canvas(b);
        canvas.scale(d, d);
        Tiempo.load(c, false).draw(canvas, w, h, 1);
        return b;
    }

    private static void weatherTaps(Context c, RemoteViews v) {
        v.setOnClickPendingIntent(R.id.bz_volver, tell(c, 9109, BACK));
        String url = com.blackbearblan.widgets.Lugar.url("https://api.open-meteo.com/v1/forecast?latitude=0&longitude=0");
        v.setOnClickPendingIntent(R.id.bz_tiempo_img, url.startsWith("http") ? tell(c, 9110, WEATHER)
            : open(c, 9111, new Intent(c, LugarActivity.class)));
    }

    /** La ventana crece desde el icono y despues se dibuja la curva, fotograma a fotograma. */
    private void weather(final Context c) {
        final PendingResult pending = goAsync();
        final int mine = ++turn;
        new Thread(new Runnable() {
            public void run() {
                try {
                    Tiempo data = Tiempo.load(c, true);
                    AppWidgetManager m = AppWidgetManager.getInstance(c);
                    int[] ids = m.getAppWidgetIds(new ComponentName(c, BuzonWidget.class));
                    float d = Math.min(1.5f, scale(c));
                    final int grow = 7, frames = 34;
                    for (int f = 1; f <= grow + frames && mine == turn; f++) {
                        for (int id : ids) {
                            int[] size = size(m, id);
                            int w = size[0], h = size[1];
                            Bitmap b = paper(w, h, d);
                            Canvas canvas = new Canvas(b);
                            canvas.scale(d, d);
                            float time = 0;
                            if (f <= grow) {
                                float k = (float) f / grow;
                                k = k * k * (3 - 2 * k);
                                float x = Buzon.spots(w)[1], y = h - 38;
                                Path window = new Path();
                                window.addRoundRect(new RectF((x - 14) * (1 - k), (y - 14) * (1 - k),
                                    x + 14 + (w - x - 14) * k, y + 14 + (h - y - 14) * k), 32, 32, Path.Direction.CW);
                                canvas.clipPath(window);
                            } else time = (float) (f - grow) / frames;
                            data.draw(canvas, w, h, time);
                            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.bz_widget);
                            v.setViewVisibility(R.id.bz_tiempo_capa, View.VISIBLE);
                            v.setImageViewBitmap(R.id.bz_tiempo_img, b);
                            weatherTaps(c, v);
                            // si ya se ha vuelto al correo, este fotograma sobra
                            if (mine == turn) m.partiallyUpdateAppWidget(id, v);
                        }
                        SystemClock.sleep(f <= grow ? 35 : 75);
                    }
                } catch (Exception e) {
                    android.util.Log.w("Buzon", e);
                } finally {
                    pending.finish();
                }
            }
        }).start();
    }

    /** Vista previa para la galeria y los ajustes, con correos de ejemplo. */
    public static Bitmap picture(Context c, int w, int h) {
        float d = scale(c);
        Bitmap b = paper(w, h, d);
        Canvas canvas = new Canvas(b);
        canvas.scale(d, d);
        Buzon.head(c, canvas, w, h, 3);
        boolean dark = Buzon.dark(c);
        String[][] sample = {{"Emily Carter", Buzon.s("Revisi\u00f3n de dise\u00f1o", "Design review"), "11:22"},
            {"Parcel Go", Buzon.s("Tu paquete est\u00e1 en camino", "Your parcel is on its way"), "10:58"},
            {"Ava Anderson", Buzon.s("\u00bfHablamos?", "Shall we talk?"), "8:46"},
            {"Liam Brooks", Buzon.s("Fotos del s\u00e1bado", "Photos from Saturday"), "8:10"}};
        int[] tones = {0xFF5E6EE6, 0xFF2E8C6E, 0xFFD66046, 0xFF8A5AC8};
        for (int i = 0; i < sample.length; i++) {
            float y = 108 + i * 72;
            if (y + 66 > h) break;
            canvas.drawRoundRect(new RectF(14, y, w - 14, y + 66), 22, 22, Buzon.fill(dark ? 0x17FFFFFF : 0x0D000000));
            canvas.drawCircle(46, y + 33, 19, Buzon.fill(tones[i]));
            Buzon.text(canvas, sample[i][0].substring(0, 1), 46, y + 39, 17, 0xFFFFFFFF, "sans-serif-medium", android.graphics.Paint.Align.CENTER);
            Buzon.text(canvas, sample[i][0], 74, y + 27, 12, Buzon.gray(dark), "sans-serif", android.graphics.Paint.Align.LEFT);
            Buzon.text(canvas, sample[i][1], 74, y + 47, 13, Buzon.ink(dark), "sans-serif-medium", android.graphics.Paint.Align.LEFT);
            Buzon.text(canvas, sample[i][2], w - 28, y + 27, 11, Buzon.ink(dark), "sans-serif", android.graphics.Paint.Align.RIGHT);
        }
        canvas.translate(0, h - 70);
        Buzon.bar(c, canvas, w);
        return b;
    }
}

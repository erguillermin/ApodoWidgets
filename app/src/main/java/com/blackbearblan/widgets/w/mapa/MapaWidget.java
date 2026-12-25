package com.blackbearblan.widgets.w.mapa;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;
import java.util.*;

/** Mapa oscuro con tu posicion y la gasolinera mas cercana. */
public class MapaWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager m, int[] ids) {
        final Context c = context.getApplicationContext();
        draw(c);
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            public void run() {
                try {
                    if (!MapaService.running) Store.fetch(c, new Runnable() {
                        public void run() { draw(c); }
                    });
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }).start();
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        draw(c);
    }

    static synchronized void draw(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, MapaWidget.class))) draw(c, m, id);
    }

    private static void draw(Context c, AppWidgetManager m, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.mp_widget);
        float d = c.getResources().getDisplayMetrics().density;
        Bundle options = m.getAppWidgetOptions(id);
        int width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (width <= 0) width = 320;
        if (height <= 0) height = 380;
        height = Math.max(300, height);
        // la imagen no puede pesar demasiado para el escritorio
        float scale = Math.min(d, 900f / Math.max(width, height));
        boolean live = MapaService.running;
        v.setImageViewBitmap(R.id.mp_map, Art.draw(c, (int) (width * scale), (int) (height * scale), scale, live));

        v.setOnClickPendingIntent(R.id.mp_live, live
            ? PendingIntent.getService(c, 501, new Intent(c, MapaService.class).setAction(MapaService.STOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)
            : PendingIntent.getActivity(c, 500, new Intent(c, MapaActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        v.setOnClickPendingIntent(R.id.mp_dest, PendingIntent.getActivity(c, 505,
            new Intent(c, DestinoActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        SharedPreferences p = Store.prefs(c);
        String here = p.contains("lat") ? Store.get(p, "lat") + "," + Store.get(p, "lon") : "0,0";
        v.setOnClickPendingIntent(R.id.mp_open, open(c, 502, "geo:" + here + "?z=16"));
        List<Geo.Station> stations = p.contains("lat") ? Store.stations(c) : new ArrayList<Geo.Station>();
        String card = "geo:" + here + "?q=gasolinera";
        if (!stations.isEmpty()) {
            Geo.Station s = stations.get(0);
            card = "geo:" + here + "?q=" + s.lat + "," + s.lon + "(" + Uri.encode(s.name) + ")";
        }
        Geo.Station goal = Store.destination(c);
        if (goal != null) card = "geo:" + here + "?q=" + goal.lat + "," + goal.lon + "(" + Uri.encode(goal.name) + ")";
        v.setOnClickPendingIntent(R.id.mp_station, open(c, 503, card));
        Style.u(m, id, v);
    }

    private static PendingIntent open(Context c, int code, String uri) {
        return PendingIntent.getActivity(c, code,
            new Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}

package com.blackbearblan.widgets.w.deporte;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.R;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

/** Resultados deportivos: tu liga, su progreso y tu equipo. Cada widget puede seguir una liga distinta. */
public class ResultadosWidget extends AppWidgetProvider {
    private static final String TAB = "com.blackbearblan.widgets.deporte.TAB";
    private static final String SPAN = "com.blackbearblan.widgets.deporte.SPAN";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("deporte", 0); }

    /** El ajuste propio de un widget o, si no tiene, el general. */
    static String get(Context c, String name, int id, String other) {
        SharedPreferences p = prefs(c);
        return p.getString(name + "_" + id, p.getString(name, other));
    }

    @Override public void onUpdate(Context context, AppWidgetManager m, int[] ids) {
        final Context c = context.getApplicationContext();
        for (int id : ids) show(c, id);
        refresh(c, ids, false);
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { show(c, id); }

    @Override public void onDeleted(Context c, int[] ids) {
        SharedPreferences.Editor e = prefs(c).edit();
        for (int id : ids)
            for (String name : new String[] {"sport", "league", "leagueName", "team", "teamName", "light", "alpha", "ink", "tab", "span"})
                e.remove(name + "_" + id);
        e.apply();
    }

    @Override public void onReceive(Context context, Intent i) {
        if (SPAN.equals(i.getAction())) {
            int id = i.getIntExtra("id", 0);
            prefs(context).edit().putInt("span_" + id, i.getIntExtra("span", 0)).apply();
            show(context.getApplicationContext(), id);
            return;
        }
        if (!TAB.equals(i.getAction())) {
            super.onReceive(context, i);
            return;
        }
        Context c = context.getApplicationContext();
        int id = i.getIntExtra("id", 0);
        prefs(c).edit().putInt("tab_" + id, i.getIntExtra("tab", 0)).apply();
        show(c, id);
        refresh(c, new int[] {id}, false);
    }

    private void refresh(final Context c, final int[] ids, final boolean force) {
        final PendingResult pending = goAsync();
        new Thread() {
            @Override public void run() {
                try {
                    for (int id : ids) if (load(c, id, force)) show(c, id);
                } finally {
                    if (pending != null) pending.finish();
                }
            }
        }.start();
    }

    private static String key(Context c, int id) {
        return get(c, "sport", id, "soccer") + "|" + get(c, "league", id, "esp.1") + "|" + get(c, "team", id, "");
    }

    private static File picture(Context c, String url) {
        return new File(c.getCacheDir(), "dep_" + Integer.toHexString(url.hashCode()));
    }

    private static void download(Context c, String url) {
        if (url.isEmpty() || picture(c, url).exists()) return;
        try {
            byte[] data = Datos.bytes(url);
            FileOutputStream out = new FileOutputStream(picture(c, url));
            out.write(data);
            out.close();
        } catch (Exception e) {
            android.util.Log.w("Deporte", e);
        }
    }

    /** La foto de ESPN; si no existe, la de otra fuente. La direccion encontrada se recuerda. */
    private static void face(Context c, JSONObject scorer) throws JSONException {
        String name = scorer.optString("full"), known = prefs(c).getString("face|" + name, "");
        if (known.isEmpty()) {
            String url = scorer.optString("face");
            download(c, url);
            if (!picture(c, url).exists()) url = Fotos.find(name);
            if (url.isEmpty()) return;
            known = url;
            prefs(c).edit().putString("face|" + name, known).apply();
        }
        scorer.put("face", known);
        download(c, known);
    }

    private static Bitmap image(Context c, String url) {
        if (url.isEmpty() || !picture(c, url).exists()) return null;
        BitmapFactory.Options size = new BitmapFactory.Options();
        size.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(picture(c, url).getPath(), size);
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inSampleSize = Math.max(1, size.outWidth / 140);
        return BitmapFactory.decodeFile(picture(c, url).getPath(), o);
    }

    /** Descarga lo del widget si lo guardado tiene mas de 15 minutos. */
    static boolean load(Context c, int id, boolean force) {
        String key = key(c, id);
        SharedPreferences p = prefs(c);
        if (!force && System.currentTimeMillis() - p.getLong("at|" + key, 0) < 15 * 60000L) return false;
        String sport = get(c, "sport", id, "soccer"), league = get(c, "league", id, "esp.1"), team = get(c, "team", id, "");
        try {
            JSONObject data = new JSONObject();
            JSONArray table = Datos.table(sport, league);
            data.put("table", table);
            for (int i = 0; i < table.length(); i++) {
                JSONObject row = table.getJSONObject(i);
                boolean mine = row.getString("id").equals(team);
                if (i >= 3 && !mine) continue;
                download(c, row.optString("logo"));
                if (i < 3) try {
                    row.put("line", Datos.progress(sport, Datos.games(sport, league, row.getString("id"), false)));
                } catch (Exception e) {
                    android.util.Log.w("Deporte", e);
                }
            }
            if (!team.isEmpty()) try {
                JSONArray all = Datos.games(sport, league, team, false);
                List<JSONObject> past = new ArrayList<JSONObject>(), next = new ArrayList<JSONObject>();
                for (int i = 0; i < all.length(); i++)
                    (all.getJSONObject(i).optBoolean("done") ? past : next).add(all.getJSONObject(i));
                // en futbol los partidos por jugar se piden aparte
                if (next.isEmpty() && sport.equals("soccer")) {
                    JSONArray fixtures = Datos.games(sport, league, team, true);
                    for (int i = 0; i < fixtures.length(); i++)
                        if (!fixtures.getJSONObject(i).optBoolean("done")) next.add(fixtures.getJSONObject(i));
                }
                JSONArray games = new JSONArray();
                if (!next.isEmpty()) games.put(next.get(0));
                for (int i = past.size() - 1; i >= 0 && games.length() < 6; i--) games.put(past.get(i));
                for (int i = 0; i < games.length(); i++) download(c, games.getJSONObject(i).optString("logo"));
                data.put("games", games);
            } catch (Exception e) {
                android.util.Log.w("Deporte", e);
            }
            if (sport.equals("soccer")) try {
                JSONArray scorers = Datos.scorers(league);
                for (int i = 0; i < scorers.length(); i++) {
                    face(c, scorers.getJSONObject(i));
                    download(c, scorers.getJSONObject(i).optString("logo"));
                }
                data.put("scorers", scorers);
            } catch (Exception e) {
                android.util.Log.w("Deporte", e);
            }
            p.edit().putString("data|" + key, data.toString()).putLong("at|" + key, System.currentTimeMillis()).apply();
            return true;
        } catch (Exception e) {
            android.util.Log.w("Deporte", e);
            return false;
        }
    }

    private static Tabla.Model model(Context c, int id) {
        Tabla.Model m = new Tabla.Model();
        String sport = get(c, "sport", id, "soccer"), team = get(c, "team", id, "");
        m.league = get(c, "leagueName", id, "LaLiga");
        m.teamName = get(c, "teamName", id, com.blackbearblan.widgets.T.t("Elige tu equipo"));
        m.unit = sport.equals("soccer") || sport.equals("hockey") ? "pts" : "vic";
        m.win = sport.equals("soccer") ? 3 : 1;
        m.span = prefs(c).getInt("span_" + id, 0);
        long at0 = prefs(c).getLong("at|" + key(c, id), 0);
        if (at0 > 0) m.updated = com.blackbearblan.widgets.T.t("Actualizado ") + new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(at0));
        try {
            JSONObject data = new JSONObject(prefs(c).getString("data|" + key(c, id), ""));
            JSONArray table = data.getJSONArray("table");
            m.top = new Tabla.Team[Math.min(3, table.length())];
            for (int i = 0; i < table.length(); i++) {
                JSONObject row = table.getJSONObject(i);
                if (row.getString("id").equals(team)) {
                    m.teamPlace = i + 1;
                    m.teamValue = row.getInt("value");
                    m.teamLogo = image(c, row.optString("logo"));
                }
                if (i >= 3) continue;
                Tabla.Team t = m.top[i] = new Tabla.Team();
                t.name = row.getString("name");
                t.value = row.getInt("value");
                t.logo = image(c, row.optString("logo"));
                JSONArray line = row.optJSONArray("line");
                if (line != null) {
                    t.line = new int[line.length()];
                    for (int j = 0; j < line.length(); j++) t.line[j] = line.getInt(j);
                }
            }
            JSONArray games = data.optJSONArray("games");
            if (games != null) {
                m.games = new Tabla.Game[games.length()];
                SimpleDateFormat day = new SimpleDateFormat("d MMM", com.blackbearblan.widgets.T.locale());
                SimpleDateFormat hour = new SimpleDateFormat("HH:mm", Locale.getDefault());
                for (int i = 0; i < games.length(); i++) {
                    JSONObject o = games.getJSONObject(i);
                    Tabla.Game g = m.games[i] = new Tabla.Game();
                    Date at = new Date(o.getLong("at"));
                    g.when = day.format(at);
                    g.rival = (o.getBoolean("home") ? "" : "en ") + o.getString("rival");
                    g.logo = image(c, o.optString("logo"));
                    int mine = o.getInt("mine"), theirs = o.getInt("theirs");
                    g.result = !o.getBoolean("done") ? 2 : Integer.compare(mine, theirs);
                    g.score = g.result == 2 ? hour.format(at) : mine + " - " + theirs;
                }
            }
            JSONArray scorers = data.optJSONArray("scorers");
            if (scorers != null) {
                m.scorers = new Tabla.Scorer[scorers.length()];
                for (int i = 0; i < scorers.length(); i++) {
                    JSONObject o = scorers.getJSONObject(i);
                    Tabla.Scorer s = m.scorers[i] = new Tabla.Scorer();
                    s.name = o.getString("name");
                    s.goals = o.getInt("goals");
                    s.face = image(c, o.optString("face"));
                    s.logo = image(c, o.optString("logo"));
                }
            }
            if (m.top.length == 0) m.message = com.blackbearblan.widgets.T.t("Esta competici\u00f3n no tiene clasificaci\u00f3n");
        } catch (Exception e) {
            m.top = new Tabla.Team[0];
            m.message = com.blackbearblan.widgets.T.t("Cargando\u2026 si no aparece, toca una pesta\u00f1a");
        }
        return m;
    }

    public static Bitmap picture(Context c, int id, int w, int h, float u) {
        int tab = prefs(c).getInt("tab_" + id, 0);
        Tabla.Model m = model(c, id);
        if (tab == 2 && get(c, "team", id, "").isEmpty()) m.message = com.blackbearblan.widgets.T.t("Toca aqu\u00ed y elige tu equipo");
        return Tabla.draw(w, h, u, tab, get(c, "light", id, "0").equals("1"),
            Integer.parseInt(get(c, "alpha", id, "230")), (int) Long.parseLong(get(c, "ink", id, "0")), m);
    }

    static void show(Context c, int id) {
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        Bundle size = manager.getAppWidgetOptions(id);
        float u = c.getResources().getDisplayMetrics().density;
        int wide = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int high = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        float w = (wide < 100 ? 340 : wide) * u, h = (high < 120 ? 380 : high) * u;
        float shrink = Math.min(1, 900f / w);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.deporte_widget);
        v.setImageViewBitmap(R.id.dep_imagen, picture(c, id, Math.round(w * shrink), Math.round(h * shrink), u * shrink));
        int[] zones = {R.id.dep_tab0, R.id.dep_tab1, R.id.dep_tab2};
        for (int tab = 0; tab < 3; tab++) {
            Intent press = new Intent(c, ResultadosWidget.class).setAction(TAB).putExtra("id", id).putExtra("tab", tab)
                .setData(Uri.parse("deporte:" + id + "/" + tab));
            v.setOnClickPendingIntent(zones[tab], PendingIntent.getBroadcast(c, 0, press,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        PendingIntent settings = PendingIntent.getActivity(c, 0, new Intent(c, ResultadosAjustes.class)
            .putExtra("id", id).setData(Uri.parse("deporte:ajustes/" + id)),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.dep_ajustes, settings);
        v.setOnClickPendingIntent(R.id.dep_cuerpo, settings);
        // la fila de periodos solo se puede tocar en la pestana de progreso
        int bw = Math.round(w * shrink), bh = Math.round(h * shrink);
        float k = Tabla.scale(bw, bh, u * shrink) / shrink;
        v.setViewVisibility(R.id.dep_periodos, prefs(c).getInt("tab_" + id, 0) == 1 ? View.VISIBLE : View.GONE);
        v.setViewPadding(R.id.dep_periodos, Math.round(10 * k), 0, Math.round(10 * k), Math.round(108 * k));
        int[] spans = {R.id.dep_span0, R.id.dep_span1, R.id.dep_span2, R.id.dep_span3};
        for (int s = 0; s < spans.length; s++) {
            Intent press = new Intent(c, ResultadosWidget.class).setAction(SPAN).putExtra("id", id)
                .putExtra("span", Tabla.SPANS[s]).setData(Uri.parse("deporte:" + id + "/span/" + s));
            v.setOnClickPendingIntent(spans[s], PendingIntent.getBroadcast(c, 0, press,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        com.blackbearblan.widgets.Pro.update(manager, id, v);
    }
}

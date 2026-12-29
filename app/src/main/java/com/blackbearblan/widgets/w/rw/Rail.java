package com.blackbearblan.widgets.w.rw;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import java.io.*;
import java.net.*;
import java.util.Date;
import org.json.JSONObject;

public class Rail extends AppWidgetProvider {
    static final String TAB = "rail.TAB";
    // Coordenadas de tu widget anterior (Madrid)
    static final String URL_TIEMPO = "https://api.open-meteo.com/v1/forecast?latitude=40.388&longitude=-3.736"
        + "&current=temperature_2m&daily=temperature_2m_max,temperature_2m_min&timezone=Europe%2FMadrid&forecast_days=1";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("rw_rail", 0); }

    @Override public void onReceive(final Context c, final Intent i) {
        super.onReceive(c, i);
        if (!TAB.equals(i.getAction())) return;
        final int from = slot(prefs(c).getString("tab", "home"));
        prefs(c).edit().putString("tab", i.getStringExtra("tab")).apply();
        work(c, from);
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        draw(c);
        work(c, slot(prefs(c).getString("tab", "home")));
    }

    /** Pide la bandeja de Gmail y espera a que llegue. */
    static void fetch(Context c) {
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        com.blackbearblan.widgets.Imap.syncLater(c.getApplicationContext(), new Runnable() {
            public void run() { done.countDown(); }
        });
        try {
            done.await(8, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}
    }

    static int slot(String tab) { return tab.equals("mail") ? 2 : tab.equals("weather") ? 3 : tab.equals("x") ? 4 : tab.equals("be") ? 5 : 1; }

    void work(final Context c, final int from) {
        final PendingResult pending = goAsync();
        new Thread(new Runnable() { public void run() {
            try {
                String tab = prefs(c).getString("tab", "home");
                slide(c, from, slot(tab));
                draw(c);
                if (tab.equals("mail")) { fetch(c); draw(c); }
                if (tab.equals("weather")) { weather(c); draw(c); }
                if (tab.equals("x") || tab.equals("be")) { Feed.load(c, tab); draw(c); }
            } finally {
                pending.finish();
            }
        }}).start();
    }

    // La capsula se desliza: el borde delantero llega antes y el trasero la sigue (efecto liquido)
    static void slide(Context c, int from, int to) {
        if (from == to) return;
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, Rail.class));
        float d = c.getResources().getDisplayMetrics().density;
        int frames = 12;
        for (int f = 1; f <= frames; f++) {
            float t = f / (float) frames;
            float lead = 1 - (1 - t) * (1 - t) * (1 - t);
            float trail = t * t * (3 - 2 * t);
            float top = from + (to - from) * (to > from ? trail : lead);
            float bottom = from + 1 + (to - from) * (to > from ? lead : trail);
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.rw_rail);
            v.setViewPadding(R.id.track, (int) (5 * d), (int) (top * 48 * d), (int) (5 * d), (int) ((6 - bottom) * 48 * d));
            com.blackbearblan.widgets.Pro.partial(m, ids, v);
            try { Thread.sleep(25); } catch (InterruptedException e) { return; }
        }
    }

    static void weather(Context c) {
        try {
            HttpURLConnection h = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(URL_TIEMPO)).openConnection();
            h.setConnectTimeout(3000);
            h.setReadTimeout(3000);
            BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream()));
            JSONObject j = new JSONObject(r.readLine());
            r.close();
            JSONObject day = j.getJSONObject("daily");
            prefs(c).edit()
                .putString("now", com.blackbearblan.widgets.T.t("Actual: ") + j.getJSONObject("current").getDouble("temperature_2m") + "°C")
                .putString("min", com.blackbearblan.widgets.T.t("Hoy — Máx: ") + day.getJSONArray("temperature_2m_max").getDouble(0)
                    + com.blackbearblan.widgets.T.t("°  ·  Mín: ") + day.getJSONArray("temperature_2m_min").getDouble(0) + "°")
                .putString("at", com.blackbearblan.widgets.T.t("Actualizado ") + android.text.format.DateFormat.format("HH:mm", new Date()))
                .apply();
        } catch (Exception e) {
            prefs(c).edit().putString("at", com.blackbearblan.widgets.T.t("Sin conexión. Toca para reintentar")).apply();
        }
    }

    public static void draw(Context c) {
        SharedPreferences p = prefs(c);
        String tab = p.getString("tab", "home");
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.rw_rail);
        String title, a, b, d;
        java.util.List<String[]> mails = tab.equals("mail") ? com.blackbearblan.widgets.GmailStore.all(c) : null;
        boolean linked = com.blackbearblan.widgets.Imap.connected(c);
        if (tab.equals("mail")) {
            String error = com.blackbearblan.widgets.GmailStore.prefs(c).getString("imap_error", "");
            title = mails.isEmpty() ? "Gmail" : "Gmail \u00b7 " + mails.size();
            a = !error.isEmpty() && linked ? error
                : !mails.isEmpty() ? "" : !linked ? com.blackbearblan.widgets.T.t("Toca aquí para conectar tu correo")
                : com.blackbearblan.widgets.GmailStore.prefs(c).contains("inbox") ? com.blackbearblan.widgets.T.t("Tu bandeja está vacía") : com.blackbearblan.widgets.T.t("Cargando tu bandeja…");
            b = "";
            d = "";
        } else if (tab.equals("weather")) {
            title = ("" + com.blackbearblan.widgets.Lugar.city() + "");
            a = p.getString("now", com.blackbearblan.widgets.T.t("Actual: --°C"));
            b = p.getString("min", "");
            d = p.getString("at", "");
        } else if (tab.equals("x") || tab.equals("be")) {
            title = tab.equals("x") ? "X · @" + Feed.X_USER : "Behance";
            String err = p.getString(tab + "err", "");
            a = p.getString(tab + "0", "");
            b = p.getString(tab + "1", "");
            d = p.getString(tab + "2", "");
            if (a.isEmpty()) a = err.isEmpty() ? com.blackbearblan.widgets.T.t("Cargando…") : err;
            else if (!err.isEmpty()) title += com.blackbearblan.widgets.T.t(" (sin actualizar)");
            if (tab.equals("be") && p.getString("behance", "").isEmpty()) a = com.blackbearblan.widgets.T.t("Abre la app Rail Widget y escribe tu usuario de Behance");
        } else {
            title = com.blackbearblan.widgets.T.t("Inicio");
            a = android.text.format.DateFormat.format(com.blackbearblan.widgets.T.en() ? "EEEE d MMMM" : "EEEE d 'de' MMMM", new Date()).toString();
            b = com.blackbearblan.widgets.T.t("Toca un icono");
            d = "";
        }
        // foto, nombre y texto que elige cada persona
        SharedPreferences me = c.getSharedPreferences("perfil", 0);
        v.setTextViewText(R.id.name, me.getString("name", com.blackbearblan.widgets.T.t("Tu nombre")));
        v.setTextViewText(R.id.role, me.getString("text", com.blackbearblan.widgets.T.t("Toca para editar")));
        android.graphics.Bitmap photo = android.graphics.BitmapFactory.decodeFile(new File(c.getFilesDir(), "avatar.png").getPath());
        if (photo != null) v.setImageViewBitmap(R.id.avatar, photo);
        PendingIntent edit = PendingIntent.getActivity(c, 30, new Intent(c, com.blackbearblan.widgets.EditProfileActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int who : new int[] {R.id.avatar, R.id.name, R.id.role}) v.setOnClickPendingIntent(who, edit);
        v.setTextViewText(R.id.title, title);
        v.setTextViewText(R.id.r1, a);
        v.setTextViewText(R.id.r2, b);
        v.setTextViewText(R.id.r3, d);
        for (int line : new int[] {R.id.r1, R.id.r2, R.id.r3})
            v.setViewVisibility(line, tab.equals("mail") && (line != R.id.r1 || a.isEmpty()) ? android.view.View.GONE : android.view.View.VISIBLE);
        v.setViewVisibility(R.id.rw_list, mails != null && !mails.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);

        v.setTextViewTextSize(R.id.r1, 2, tab.equals("weather") ? 19 : 13);
        float dens = c.getResources().getDisplayMetrics().density;
        v.setViewPadding(R.id.track, (int) (5 * dens), (int) (slot(tab) * 48 * dens), (int) (5 * dens), (int) ((5 - slot(tab)) * 48 * dens));
        int[] ids = {R.id.home, R.id.mail, R.id.weather, R.id.x, R.id.be};
        String[] tabs = {"home", "mail", "weather", "x", "be"};
        for (int n = 0; n < 5; n++) {
            v.setInt(ids[n], "setBackgroundResource", 0);
            Intent i = new Intent(c, Rail.class).setAction(TAB).putExtra("tab", tabs[n]);
            v.setOnClickPendingIntent(ids[n], PendingIntent.getBroadcast(c, n, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        String user = p.getString("behance", "");
        String profile = tab.equals("x") ? "https://x.com/" + Feed.X_USER
            : tab.equals("be") && !user.isEmpty() ? "https://www.behance.net/" + user : null;
        Intent gmail = c.getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
        if (gmail == null) gmail = new Intent(c, com.blackbearblan.widgets.GmailSetupActivity.class);
        if (mails != null && !mails.isEmpty()) {
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                RemoteViews.RemoteCollectionItems.Builder list = new RemoteViews.RemoteCollectionItems.Builder()
                    .setViewTypeCount(1).setHasStableIds(false);
                for (int n = 0; n < mails.size() && n < 200; n++) list.addItem(n, RailService.row(c, mails.get(n)));
                v.setRemoteAdapter(R.id.rw_list, list.build());
            } else {
                v.setRemoteAdapter(R.id.rw_list, new Intent(c, RailService.class));
            }
            int mutable = android.os.Build.VERSION.SDK_INT >= 31 ? 0x02000000 : 0;
            v.setPendingIntentTemplate(R.id.rw_list, PendingIntent.getActivity(c, 31, gmail, PendingIntent.FLAG_UPDATE_CURRENT | mutable));
        }
        if (tab.equals("mail")) {
            Intent open = linked ? gmail : new Intent(c, com.blackbearblan.widgets.GmailSetupActivity.class);
            v.setOnClickPendingIntent(R.id.panel, PendingIntent.getActivity(c, linked ? 9 : 32,
                open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        } else if (profile != null) {
            Intent web = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(profile));
            v.setOnClickPendingIntent(R.id.panel, PendingIntent.getActivity(c, tab.equals("x") ? 20 : 21, web,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        } else {
            Intent i = new Intent(c, Rail.class).setAction(TAB).putExtra("tab", tab);
            v.setOnClickPendingIntent(R.id.panel, PendingIntent.getBroadcast(c, 8, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        ComponentName name = new ComponentName(c, Rail.class);
        com.blackbearblan.widgets.Style.u(manager, name, v);
        if (android.os.Build.VERSION.SDK_INT < 31) manager.notifyAppWidgetViewDataChanged(manager.getAppWidgetIds(name), R.id.rw_list);
    }
}

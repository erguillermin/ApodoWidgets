package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;

/** Elegir el medio de un widget de noticias. */
public class MediosActivity extends Activity {
    private String owner;
    private TextView status;
    private boolean busy;
    private final Handler main = new Handler(Looper.getMainLooper());

    private Class<?> widget() throws ClassNotFoundException { return Class.forName(owner); }

    private void choose(String name, String feed) {
        try {
            Class<?> cls = widget();
            NewsWidget.prefs(this, cls).edit().putString("name", name).putString("feed", feed).remove("items")
                .remove("loaded").putInt("index", 0).apply();
            int[] ids = AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this, cls));
            sendBroadcast(new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(new ComponentName(this, cls))
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
            Toast.makeText(this, com.blackbearblan.widgets.Lang.t("Noticias de ") + name, Toast.LENGTH_SHORT).show();
            finish();
        } catch (ClassNotFoundException e) {
            finish();
        }
    }

    /** Comprueba que el medio se puede leer antes de guardarlo. */
    private void check(final String name, final String known) {
        if (busy) return;
        busy = true;
        status.setText(com.blackbearblan.widgets.Lang.t("Buscando las noticias de ") + name + "...");
        new Thread(new Runnable() {
            public void run() {
                String found = null;
                if (known != null) {
                    try {
                        if (!Rss.parse(Medios.text(known), 1).isEmpty()) found = known;
                    } catch (Exception ignored) {}
                    // si el medio ha cambiado su direccion, se busca en su web
                    if (found == null) {
                        String web = site(known);
                        if (web != null) found = Medios.find(web);
                    }
                    if (found == null) found = Medios.find(name);
                } else found = Medios.find(name);
                final String feed = found;
                main.post(new Runnable() {
                    public void run() {
                        busy = false;
                        if (isFinishing()) return;
                        if (feed == null) status.setText(com.blackbearblan.widgets.Lang.t("No he podido leer ") + name + com.blackbearblan.widgets.Lang.t(". Revisa internet o prueba con otra direcci\u00f3n"));
                        else choose(known == null ? name.replaceFirst("^https?://(www\\.)?", "").replaceAll("/.*", "") : name, feed);
                    }
                });
            }
        }).start();
    }

    private static String site(String feed) {
        String host = android.net.Uri.parse(feed).getHost();
        return host == null ? null : "www." + host.replaceFirst("^(www|rss|feeds|api2|e00-[a-z]+)\\.", "");
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        android.net.Uri data = getIntent().getData();
        owner = data == null ? "" : data.getSchemeSpecificPart();
        int id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (id != 0) {
            setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
            ownerOf(id);
        }
        String current;
        try {
            current = NewsWidget.medium(this, widget());
        } catch (ClassNotFoundException e) {
            finish();
            return;
        }
        Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Elige el medio", "Ahora: " + current);
        final EditText input = e.search(page, "Otro medio, web o tema");
        e.button(page, "Buscar y poner", new View.OnClickListener() {
            public void onClick(View v) {
                String typed = input.getText().toString().trim();
                if (!typed.isEmpty()) check(typed, null);
            }
        });
        status = e.add(page, e.text("", 12, e.soft, false), 8, 0);
        e.section(page, "Medios", null, null);
        int[] colors = {Estilo.ORANGE, Estilo.RED, Estilo.BLUE, Estilo.GREEN};
        int number = 0;
        for (final String[] medium : Medios.LIST) {
            TextView right = medium[1].equals(current) ? e.text("\u2713", 18, e.accent, true) : e.arrow();
            e.item(page, colors[number++ % 4], R.drawable.es_news, medium[1], medium[0], right)
                .card.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { check(medium[1], medium[2]); }
                });
        }
    }

    /** Al abrirse desde el escritorio se sabe que widget es por su numero. */
    private void ownerOf(int id) {
        android.appwidget.AppWidgetProviderInfo info = AppWidgetManager.getInstance(this).getAppWidgetInfo(id);
        if (info != null) owner = info.provider.getClassName();
    }
}

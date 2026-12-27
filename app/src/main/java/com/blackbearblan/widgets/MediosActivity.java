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
    private int d;
    private String owner;
    private TextView status;
    private boolean busy;
    private final Handler main = new Handler(Looper.getMainLooper());

    private GradientDrawable pill(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(26 * d);
        return g;
    }

    private TextView label(String s, int color, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void add(LinearLayout box, View v, int height, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, height);
        p.topMargin = top * d;
        box.addView(v, p);
    }

    private Class<?> widget() throws ClassNotFoundException { return Class.forName(owner); }

    private void choose(String name, String feed) {
        try {
            Class<?> cls = widget();
            NewsWidget.prefs(this, cls).edit().putString("name", name).putString("feed", feed).remove("items")
                .remove("loaded").putInt("index", 0).apply();
            int[] ids = AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this, cls));
            sendBroadcast(new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(new ComponentName(this, cls))
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
            Toast.makeText(this, "Noticias de " + name, Toast.LENGTH_SHORT).show();
            finish();
        } catch (ClassNotFoundException e) {
            finish();
        }
    }

    /** Comprueba que el medio se puede leer antes de guardarlo. */
    private void check(final String name, final String known) {
        if (busy) return;
        busy = true;
        status.setText("Buscando las noticias de " + name + "...");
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
                        if (feed == null) status.setText("No he podido leer " + name + ". Revisa internet o prueba con otra direcci\u00f3n");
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
        d = (int) getResources().getDisplayMetrics().density;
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
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16 * d, 48 * d, 16 * d, 32 * d);
        add(box, label("Elige el medio", 0xFFF59E0B, 26), -2, 0);
        status = label("Ahora: " + current, 0xFFCBD5E1, 15);
        add(box, status, -2, 6);
        final EditText input = new EditText(this);
        input.setHint("Otro medio, web o tema");
        input.setSingleLine(true);
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF9A9FAE);
        input.setBackground(pill(0xFF1B152B));
        input.setPadding(20 * d, 0, 20 * d, 0);
        add(box, input, 54 * d, 16);
        TextView search = label("Buscar y poner", 0xFF0B0914, 16);
        search.setGravity(Gravity.CENTER);
        search.setBackground(pill(0xFFF59E0B));
        search.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String typed = input.getText().toString().trim();
                if (!typed.isEmpty()) check(typed, null);
            }
        });
        add(box, search, 52 * d, 8);
        String group = "";
        for (final String[] medium : Medios.LIST) {
            if (!medium[0].equals(group)) {
                group = medium[0];
                add(box, label(group, 0xFFF8FAFC, 18), -2, 20);
            }
            boolean on = medium[1].equals(current);
            TextView t = label(medium[1], on ? 0xFF0B0914 : 0xFFF8FAFC, 16);
            t.setGravity(Gravity.CENTER_VERTICAL);
            t.setPadding(20 * d, 0, 20 * d, 0);
            t.setBackground(pill(on ? 0xFFF59E0B : 0xFF1B152B));
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { check(medium[1], medium[2]); }
            });
            add(box, t, 52 * d, 8);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0914);
        scroll.addView(box);
        setContentView(scroll);
    }

    /** Al abrirse desde el escritorio se sabe que widget es por su numero. */
    private void ownerOf(int id) {
        android.appwidget.AppWidgetProviderInfo info = AppWidgetManager.getInstance(this).getAppWidgetInfo(id);
        if (info != null) owner = info.provider.getClassName();
    }
}

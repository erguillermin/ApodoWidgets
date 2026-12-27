package com.blackbearblan.widgets.w.deporte;

import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.json.*;

/** Deporte, liga, equipo, fondo blanco o negro, transparencia y color de letra. */
public class ResultadosAjustes extends Activity {
    private static final String[] INKS = {"0", "4294967295", "4279572509", "4294291537", "4281851018", "4284133631", "4294930355"};
    private static final String[] INK_NAMES = {"Autom\u00e1tico", "Blanco", "Negro", "\u00c1mbar", "Verde", "Azul", "Rosa"};

    private int id;
    private float d;
    private final Map<String, String> choice = new HashMap<String, String>();
    private TextView sportButton, leagueButton, teamButton, inkButton, lightButton;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        d = getResources().getDisplayMetrics().density;
        id = getIntent().getIntExtra("id", 0);
        String[][] defaults = {{"sport", "soccer"}, {"league", "esp.1"}, {"leagueName", "LaLiga"}, {"team", ""},
            {"teamName", "Elige tu equipo"}, {"light", "0"}, {"alpha", "230"}, {"ink", "0"}};
        for (String[] one : defaults) choice.put(one[0], ResultadosWidget.get(this, one[0], id, one[1]));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(px(20), px(28), px(20), px(28));
        page.addView(label("Resultados deportivos", 24, Color.WHITE));
        sportButton = button(page, new Runnable() { public void run() { pickSport(); } });
        leagueButton = button(page, new Runnable() { public void run() { pickLeague(); } });
        teamButton = button(page, new Runnable() { public void run() { pickTeam(); } });
        lightButton = button(page, new Runnable() {
            public void run() {
                choice.put("light", choice.get("light").equals("1") ? "0" : "1");
                names();
            }
        });
        inkButton = button(page, new Runnable() { public void run() { pickInk(); } });
        final TextView clear = label("", 14, 0xB3FFFFFF);
        opacity(clear);
        clear.setPadding(0, px(18), 0, px(6));
        page.addView(clear);
        SeekBar bar = new SeekBar(this);
        bar.setMax(255);
        bar.setProgress(Integer.parseInt(choice.get("alpha")));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                choice.put("alpha", String.valueOf(value));
                opacity(clear);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        page.addView(bar);
        TextView save = button(page, new Runnable() { public void run() { save(); } });
        save.setText("Guardar");
        save.setGravity(Gravity.CENTER);
        save.setTextColor(0xFF0B1416);
        GradientDrawable white = box(Color.WHITE);
        white.setCornerRadius(12 * d);
        save.setBackground(white);
        TextView source = label("Datos y escudos: ESPN. Fotos: ESPN, TheSportsDB y Wikipedia. Uso personal.", 11, 0x80FFFFFF);
        source.setPadding(0, px(14), 0, 0);
        page.addView(source);
        names();

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {0xFF0D1A1B, 0xFF102120, 0xFF0B1516});
        GradientDrawable glow = new GradientDrawable();
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setGradientCenter(.98f, .74f);
        glow.setGradientRadius(320 * d);
        glow.setColors(new int[] {0xE66A3C17, 0x006A3C17});
        scroll.setBackground(new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[] {base, glow}));
        setContentView(scroll);
    }

    private void opacity(TextView t) {
        int percent = Math.round(Integer.parseInt(choice.get("alpha")) * 100 / 255f);
        t.setText("Fondo: " + percent + "% opaco  (izquierda transparente, derecha s\u00f3lido)");
    }

    private int sport() { return Math.max(0, Arrays.asList(Datos.SPORTS).indexOf(choice.get("sport"))); }

    private void names() {
        sportButton.setText("Deporte: " + Datos.SPORT_NAMES[sport()]);
        leagueButton.setText("Liga: " + choice.get("leagueName"));
        teamButton.setText("Mi equipo: " + choice.get("teamName"));
        lightButton.setText("Fondo: " + (choice.get("light").equals("1") ? "blanco" : "negro") + " (toca para cambiar)");
        inkButton.setText("Color de letra: " + INK_NAMES[Math.max(0, Arrays.asList(INKS).indexOf(choice.get("ink")))]);
    }

    private void noTeam() {
        choice.put("team", "");
        choice.put("teamName", "Elige tu equipo");
    }

    private void pickSport() {
        new AlertDialog.Builder(this).setItems(Datos.SPORT_NAMES, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int at) {
                choice.put("sport", Datos.SPORTS[at]);
                List<String[]> first = new ArrayList<String[]>();
                first.add(new String[] {new String[] {"esp.1", "nba", "nfl", "mlb", "nhl"}[at],
                    new String[] {"LaLiga", "NBA", "NFL", "MLB", "NHL"}[at]});
                choice.put("league", first.get(0)[0]);
                choice.put("leagueName", first.get(0)[1]);
                noTeam();
                names();
            }
        }).show();
    }

    private void pickLeague() {
        final int sport = sport();
        leagueButton.setText("Cargando ligas\u2026");
        new Thread() {
            @Override public void run() {
                final List<String[]> all = Datos.leagues(sport);
                runOnUiThread(new Runnable() {
                    public void run() {
                        names();
                        search("Liga", all, new Picked() {
                            public void on(String[] one) {
                                choice.put("league", one[0]);
                                choice.put("leagueName", one[1]);
                                noTeam();
                                names();
                            }
                        });
                    }
                });
            }
        }.start();
    }

    private void pickTeam() {
        final String sport = choice.get("sport"), league = choice.get("league");
        teamButton.setText("Cargando equipos\u2026");
        new Thread() {
            @Override public void run() {
                final List<String[]> teams = new ArrayList<String[]>();
                try {
                    JSONArray table = Datos.table(sport, league);
                    for (int i = 0; i < table.length(); i++)
                        teams.add(new String[] {table.getJSONObject(i).getString("id"), table.getJSONObject(i).getString("name")});
                } catch (Exception e) {
                    android.util.Log.w("Deporte", e);
                }
                Collections.sort(teams, new Comparator<String[]>() {
                    public int compare(String[] a, String[] b) { return a[1].compareToIgnoreCase(b[1]); }
                });
                runOnUiThread(new Runnable() {
                    public void run() {
                        names();
                        if (teams.isEmpty()) {
                            Toast.makeText(ResultadosAjustes.this, "No encuentro equipos en esta competici\u00f3n",
                                Toast.LENGTH_LONG).show();
                            return;
                        }
                        search("Equipo", teams, new Picked() {
                            public void on(String[] one) {
                                choice.put("team", one[0]);
                                choice.put("teamName", one[1]);
                                names();
                            }
                        });
                    }
                });
            }
        }.start();
    }

    private interface Picked { void on(String[] one); }

    /** Lista con buscador arriba. */
    private void search(String title, final List<String[]> all, final Picked then) {
        if (isFinishing()) return;
        final List<String[]> shown = new ArrayList<String[]>(all);
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1);
        for (String[] one : all) adapter.add(one[1]);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText input = new EditText(this);
        input.setHint("Buscar");
        input.setSingleLine(true);
        box.addView(input);
        ListView list = new ListView(this);
        list.setAdapter(adapter);
        box.addView(list);
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title).setView(box).show();
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                String typed = s.toString().toLowerCase();
                shown.clear();
                adapter.clear();
                for (String[] one : all)
                    if (one[1].toLowerCase().contains(typed)) {
                        shown.add(one);
                        adapter.add(one[1]);
                    }
            }
        });
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int at, long row) {
                dialog.dismiss();
                then.on(shown.get(at));
            }
        });
    }

    private void pickInk() {
        new AlertDialog.Builder(this).setItems(INK_NAMES, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int at) {
                choice.put("ink", INKS[at]);
                names();
            }
        }).show();
    }

    /** Desde un widget se guarda solo para ese; desde la aplicacion, para todos. */
    private void save() {
        final Context c = getApplicationContext();
        final int[] ids = id != 0 ? new int[] {id}
            : AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, ResultadosWidget.class));
        SharedPreferences.Editor e = ResultadosWidget.prefs(c).edit();
        for (Map.Entry<String, String> one : choice.entrySet()) {
            if (id != 0) e.putString(one.getKey() + "_" + id, one.getValue());
            else {
                e.putString(one.getKey(), one.getValue());
                for (int each : ids) e.remove(one.getKey() + "_" + each);
            }
        }
        e.apply();
        for (int each : ids) ResultadosWidget.show(c, each);
        new Thread() {
            @Override public void run() {
                for (int each : ids) {
                    ResultadosWidget.load(c, each, true);
                    ResultadosWidget.show(c, each);
                }
            }
        }.start();
        Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show();
        finish();
    }

    private int px(int dp) { return Math.round(dp * d); }

    private TextView label(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private GradientDrawable box(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(18 * d);
        return g;
    }

    private TextView button(LinearLayout page, final Runnable then) {
        TextView t = label("", 16, Color.WHITE);
        t.setPadding(px(16), px(15), px(16), px(15));
        t.setBackground(box(0x17FFFFFF));
        t.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { then.run(); } });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = px(12);
        page.addView(t, p);
        return t;
    }
}

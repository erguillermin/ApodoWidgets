package com.blackbearblan.widgets.w.deporte;

import com.blackbearblan.widgets.Estilo;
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
    private Estilo e;
    private final Map<String, String> choice = new HashMap<String, String>();
    private TextView leagueName, teamName;
    private Estilo.Chips sports;
    private LinearLayout favList;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        id = getIntent().getIntExtra("id", 0);
        String[][] defaults = {{"sport", "soccer"}, {"league", "esp.1"}, {"leagueName", "LaLiga"}, {"team", ""},
            {"teamName", "Elige tu equipo"}, {"light", "0"}, {"alpha", "230"}, {"ink", "0"}};
        for (String[] one : defaults) choice.put(one[0], ResultadosWidget.get(this, one[0], id, one[1]));

        e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Resultados deportivos", "Ajustes del widget");
        sports = e.chips(page, new String[] {"F\u00fatbol", "Basket", "NFL", "M\u00e1s"}, Math.min(sport(), 3), new Estilo.Pick() {
            public void on(int at) {
                if (at < 3) setSport(at);
                else pickSport();
            }
        });
        Estilo.Item league = e.item(page, Estilo.BLUE, com.blackbearblan.widgets.R.drawable.es_globe, "Liga", " ", e.arrow());
        ((LinearLayout.LayoutParams) league.card.getLayoutParams()).topMargin = e.px(14);
        leagueName = league.sub;
        league.card.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pickLeague(); } });
        Estilo.Item team = e.item(page, Estilo.RED, com.blackbearblan.widgets.R.drawable.es_ball, "Mi equipo", " ", e.arrow());
        teamName = team.sub;
        team.card.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pickTeam(); } });

        favList = new LinearLayout(this);
        favList.setOrientation(LinearLayout.VERTICAL);
        page.addView(favList);
        choice.put("favs", ResultadosWidget.favs(this, id).toString());
        favorites();

        LinearLayout sheet = e.sheet(page);
        e.add(sheet, e.text("Fondo", 14.5f, e.ink, true), 0, 12);
        e.chips(sheet, new String[] {"Negro", "Blanco"}, choice.get("light").equals("1") ? 1 : 0, new Estilo.Pick() {
            public void on(int i) { choice.put("light", i == 1 ? "1" : "0"); }
        });
        int alpha = Integer.parseInt(choice.get("alpha"));
        final TextView clear = e.caption(sheet, "Opacidad: " + Math.round(alpha * 100 / 255f) + "%");
        ((LinearLayout.LayoutParams) clear.getLayoutParams()).topMargin = e.px(22);
        e.bar(sheet, 255, alpha, new Estilo.Slide() {
            public void on(int value) {
                choice.put("alpha", String.valueOf(value));
                clear.setText("Opacidad: " + Math.round(value * 100 / 255f) + "%");
            }
            public void done() {}
        });
        e.section(sheet, "Color de letra", null, null);
        int[] colors = new int[INKS.length];
        for (int i = 0; i < INKS.length; i++) colors[i] = (int) Long.parseLong(INKS[i]);
        e.dots(sheet, colors, Math.max(0, Arrays.asList(INKS).indexOf(choice.get("ink"))), INKS.length, new Estilo.Pick() {
            public void on(int i) { choice.put("ink", INKS[i]); }
        });
        TextView keep = e.button(sheet, "Guardar", new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });
        ((LinearLayout.LayoutParams) keep.getLayoutParams()).topMargin = e.px(26);
        e.add(sheet, e.text("Datos y escudos: ESPN. Fotos: ESPN, TheSportsDB y Wikipedia. Uso personal.", 11, e.soft, false), 14, 0);
        names();
        // el boton "+ Anadir" del widget entra directamente a elegir equipo
        if (saved == null && getIntent().getBooleanExtra("add", false)) pickTeam();
    }

    private JSONArray favs() {
        try {
            return new JSONArray(choice.get("favs"));
        } catch (JSONException x) {
            return new JSONArray();
        }
    }

    /** Anade el equipo elegido, si no estaba; caben cinco, y el sexto quita el mas antiguo. */
    private void addFavorite() {
        try {
            JSONObject one = new JSONObject();
            for (String name : new String[] {"sport", "league", "leagueName", "team", "teamName"}) one.put(name, choice.get(name));
            JSONArray all = favs();
            for (int i = 0; i < all.length(); i++)
                if (sameTeam(all.getJSONObject(i), one)) return;
            all.put(one);
            while (all.length() > Tabla.MAX_FAVS) all.remove(0);
            choice.put("favs", all.toString());
        } catch (JSONException x) {
            android.util.Log.w("Deporte", x);
        }
    }

    private static boolean sameTeam(JSONObject a, JSONObject b) {
        return a.optString("sport").equals(b.optString("sport")) && a.optString("league").equals(b.optString("league"))
            && a.optString("team").equals(b.optString("team"));
    }

    private void favorites() {
        favList.removeAllViews();
        final JSONArray all = favs();
        if (all.length() == 0) return;
        boolean en = com.blackbearblan.widgets.T.en();
        e.section(favList, en ? "My favourite teams" : "Mis equipos favoritos", null, null);
        for (int i = 0; i < all.length(); i++) {
            final int at = i;
            JSONObject one = all.optJSONObject(i);
            Estilo.Item item = e.item(favList, Estilo.RED, com.blackbearblan.widgets.R.drawable.es_ball, one.optString("teamName"),
                one.optString("leagueName") + (en ? " \u00b7 Tap to remove" : " \u00b7 Toca para quitar"), e.text("\u2715", 16, e.soft, false));
            item.card.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { removeFavorite(at); } });
        }
    }

    private void removeFavorite(int at) {
        JSONArray all = favs();
        JSONObject gone = all.optJSONObject(at);
        if (gone == null) return;
        boolean shown = gone.optString("team").equals(choice.get("team")) && gone.optString("league").equals(choice.get("league"));
        all.remove(at);
        choice.put("favs", all.toString());
        if (shown) {
            JSONObject next = all.optJSONObject(0);
            if (next == null) noTeam();
            else for (String name : new String[] {"sport", "league", "leagueName", "team", "teamName"}) choice.put(name, next.optString(name));
            names();
        }
        favorites();
    }

    private int sport() { return Math.max(0, Arrays.asList(Datos.SPORTS).indexOf(choice.get("sport"))); }

    private void names() {
        sports.mark(Math.min(sport(), 3));
        leagueName.setText(choice.get("leagueName"));
        teamName.setText(choice.get("teamName"));
    }

    private void setSport(int at) {
        choice.put("sport", Datos.SPORTS[at]);
        choice.put("league", new String[] {"esp.1", "nba", "nfl", "mlb", "nhl"}[at]);
        choice.put("leagueName", new String[] {"LaLiga", "NBA", "NFL", "MLB", "NHL"}[at]);
        noTeam();
        names();
    }

    private void noTeam() {
        choice.put("team", "");
        choice.put("teamName", "Elige tu equipo");
    }

    /** "Mas": los deportes que no caben en las fichas. */
    private void pickSport() {
        String[] more = Arrays.copyOfRange(Datos.SPORT_NAMES, 3, Datos.SPORT_NAMES.length);
        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setItems(more, new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int at) { setSport(at + 3); }
            }).create();
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface d) { names(); }
        });
        dialog.show();
    }

    private void pickLeague() {
        final int sport = sport();
        leagueName.setText("Cargando ligas\u2026");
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
        teamName.setText("Cargando equipos\u2026");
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
                            Toast.makeText(ResultadosAjustes.this, com.blackbearblan.widgets.Lang.t("No encuentro equipos en esta competici\u00f3n"),
                                Toast.LENGTH_LONG).show();
                            return;
                        }
                        search("Equipo", teams, new Picked() {
                            public void on(String[] one) {
                                choice.put("team", one[0]);
                                choice.put("teamName", one[1]);
                                addFavorite();
                                names();
                                favorites();
                                if (getIntent().getBooleanExtra("add", false)) save();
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
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(new android.view.ContextThemeWrapper(this,
            android.R.style.Theme_DeviceDefault_Dialog_Alert), android.R.layout.simple_list_item_1);
        for (String[] one : all) adapter.add(one[1]);
        android.content.Context dark = new android.view.ContextThemeWrapper(this, android.R.style.Theme_DeviceDefault_Dialog_Alert);
        LinearLayout box = new LinearLayout(dark);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText input = new EditText(dark);
        input.setHint("Buscar");
        input.setSingleLine(true);
        box.addView(input);
        ListView list = new ListView(dark);
        list.setAdapter(adapter);
        box.addView(list);
        final AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle(title).setView(box).show();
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
        Toast.makeText(this, com.blackbearblan.widgets.Lang.t("Guardado"), Toast.LENGTH_SHORT).show();
        finish();
    }
}

package com.blackbearblan.widgets.w.deporte;

import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

/** Clasificacion, resultados y goleadores, de los datos publicos de la web de ESPN. */
final class Datos {
    private Datos() {}

    private static final String SITE = "https://site.api.espn.com/apis/";

    static final String[] SPORTS = {"soccer", "basketball", "football", "baseball", "hockey"};
    static final String[] SPORT_NAMES = {"F\u00fatbol", "Baloncesto", "F\u00fatbol americano", "B\u00e9isbol", "Hockey"};

    private static final String[][][] KNOWN = {
        {{"esp.1", "LaLiga"}, {"esp.2", "LaLiga 2"}, {"eng.1", "Premier League"}, {"ita.1", "Serie A"},
         {"ger.1", "Bundesliga"}, {"fra.1", "Ligue 1"}, {"por.1", "Liga de Portugal"}, {"ned.1", "Eredivisie"},
         {"uefa.champions", "Champions League"}, {"uefa.europa", "Europa League"}, {"mex.1", "Liga MX"},
         {"arg.1", "Liga Argentina"}, {"bra.1", "Brasileir\u00e3o"}, {"col.1", "Liga de Colombia"},
         {"usa.1", "MLS"}, {"tur.1", "Liga de Turqu\u00eda"}, {"ksa.1", "Liga de Arabia Saud\u00ed"}, {"jpn.1", "J1 League"}},
        {{"nba", "NBA"}, {"wnba", "WNBA"}, {"mens-college-basketball", "NCAA masculina"},
         {"womens-college-basketball", "NCAA femenina"}},
        {{"nfl", "NFL"}, {"college-football", "NCAA"}},
        {{"mlb", "MLB"}},
        {{"nhl", "NHL"}}};

    static byte[] bytes(String address) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(address).openConnection();
        h.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) Chrome/131 Mobile");
        h.setConnectTimeout(10000);
        h.setReadTimeout(20000);
        try {
            if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
            InputStream in = h.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] block = new byte[16384];
            for (int n; (n = in.read(block)) > 0; ) out.write(block, 0, n);
            in.close();
            return out.toByteArray();
        } finally {
            h.disconnect();
        }
    }

    private static JSONObject json(String address) throws Exception {
        return new JSONObject(new String(bytes(address), "UTF-8"));
    }

    /** Ligas de un deporte: {codigo, nombre}. En futbol se pide la lista completa. */
    static List<String[]> leagues(int sport) {
        List<String[]> out = new ArrayList<String[]>(Arrays.asList(KNOWN[sport]));
        if (sport != 0) return out;
        try {
            JSONArray all = json(SITE + "site/v2/leagues/dropdown?sport=soccer&limit=300").getJSONArray("leagues");
            Set<String> seen = new HashSet<String>();
            for (String[] one : out) seen.add(one[0]);
            for (int i = 0; i < all.length(); i++) {
                JSONObject o = all.getJSONObject(i);
                String slug = o.optString("slug"), name = o.optString("name");
                if (!slug.isEmpty() && !name.isEmpty() && seen.add(slug)) out.add(new String[] {slug, name});
            }
        } catch (Exception e) {
            android.util.Log.w("Deporte", e);
        }
        return out;
    }

    private static String logo(JSONObject team) {
        JSONArray logos = team.optJSONArray("logos");
        if (logos != null && logos.length() > 0) return logos.optJSONObject(0).optString("href");
        return team.optString("logo");
    }

    private static double stat(JSONObject entry, String name) {
        JSONArray stats = entry.optJSONArray("stats");
        for (int i = 0; stats != null && i < stats.length(); i++) {
            JSONObject s = stats.optJSONObject(i);
            if (name.equals(s.optString("name"))) return s.optDouble("value", 0);
        }
        return 0;
    }

    private static void entries(JSONObject node, List<JSONObject> out) {
        JSONObject table = node.optJSONObject("standings");
        JSONArray rows = table == null ? null : table.optJSONArray("entries");
        for (int i = 0; rows != null && i < rows.length(); i++) out.add(rows.optJSONObject(i));
        JSONArray children = node.optJSONArray("children");
        for (int i = 0; children != null && i < children.length(); i++) entries(children.optJSONObject(i), out);
    }

    /** La clasificacion entera, ordenada: [{id, name, short, logo, value, played}] */
    static JSONArray table(final String sport, String league) throws Exception {
        List<JSONObject> rows = new ArrayList<JSONObject>();
        entries(json(SITE + "v2/sports/" + sport + "/" + league + "/standings"), rows);
        final boolean soccer = sport.equals("soccer");
        Collections.sort(rows, new Comparator<JSONObject>() {
            public int compare(JSONObject a, JSONObject b) {
                if (soccer) {
                    double ra = stat(a, "rank"), rb = stat(b, "rank");
                    int points = Double.compare(stat(b, "points"), stat(a, "points"));
                    if (points != 0) return points;
                    return Double.compare(ra, rb);
                }
                if (sport.equals("hockey")) return Double.compare(stat(b, "points"), stat(a, "points"));
                return Double.compare(stat(b, "winPercent"), stat(a, "winPercent"));
            }
        });
        JSONArray out = new JSONArray();
        Set<String> seen = new HashSet<String>();
        for (JSONObject row : rows) {
            JSONObject team = row.optJSONObject("team");
            if (team == null || !seen.add(team.optString("id"))) continue;
            boolean points = soccer || sport.equals("hockey");
            out.put(new JSONObject().put("id", team.optString("id")).put("name", team.optString("displayName"))
                .put("short", team.optString("abbreviation", team.optString("shortDisplayName")))
                .put("logo", logo(team))
                .put("value", (int) stat(row, points ? "points" : "wins"))
                .put("played", (int) stat(row, "gamesPlayed"))
                .put("diff", (int) stat(row, "pointDifferential"))
                .put("wins", (int) stat(row, "wins"))
                .put("losses", (int) stat(row, "losses")));
        }
        return out;
    }

    static long time(String iso) {
        try {
            String pattern = iso.length() > 17 ? "yyyy-MM-dd'T'HH:mm:ssXXX" : "yyyy-MM-dd'T'HH:mmXXX";
            return new SimpleDateFormat(pattern, Locale.US).parse(iso).getTime();
        } catch (Exception e) {
            return 0;
        }
    }

    private static int score(JSONObject competitor) {
        JSONObject object = competitor.optJSONObject("score");
        if (object != null) return (int) object.optDouble("value", 0);
        return competitor.optInt("score", 0);
    }

    /** Partidos de un equipo: [{at, done, rival, logo, mine, theirs, home}] */
    static JSONArray games(String sport, String league, String team, boolean fixtures) throws Exception {
        JSONArray events = json(SITE + "site/v2/sports/" + sport + "/" + league + "/teams/" + team + "/schedule"
            + (fixtures ? "?fixture=true" : "")).optJSONArray("events");
        List<JSONObject> list = new ArrayList<JSONObject>();
        for (int i = 0; events != null && i < events.length(); i++) {
            JSONObject event = events.getJSONObject(i);
            JSONObject game = event.getJSONArray("competitions").getJSONObject(0);
            JSONObject type = game.optJSONObject("status") == null ? null : game.optJSONObject("status").optJSONObject("type");
            JSONArray sides = game.getJSONArray("competitors");
            JSONObject mine = null, other = null;
            for (int s = 0; s < sides.length(); s++) {
                JSONObject side = sides.getJSONObject(s);
                if (team.equals(side.optString("id")) || team.equals(side.getJSONObject("team").optString("id"))) mine = side;
                else other = side;
            }
            if (mine == null || other == null) continue;
            JSONObject rival = other.getJSONObject("team");
            list.add(new JSONObject().put("at", time(event.optString("date")))
                .put("done", type != null && type.optBoolean("completed"))
                .put("rival", rival.optString("shortDisplayName", rival.optString("displayName")))
                .put("logo", logo(rival)).put("mine", score(mine)).put("theirs", score(other))
                .put("home", "home".equals(mine.optString("homeAway"))));
        }
        Collections.sort(list, new Comparator<JSONObject>() {
            public int compare(JSONObject a, JSONObject b) {
                return a.optLong("at") < b.optLong("at") ? -1 : a.optLong("at") > b.optLong("at") ? 1 : 0;
            }
        });
        return new JSONArray(list);
    }

    /** Lo acumulado partido a partido: puntos en futbol, victorias en el resto. */
    static JSONArray progress(String sport, JSONArray games) throws Exception {
        JSONArray out = new JSONArray().put(0);
        int total = 0;
        for (int i = 0; i < games.length(); i++) {
            JSONObject g = games.getJSONObject(i);
            if (!g.optBoolean("done")) continue;
            int mine = g.optInt("mine"), theirs = g.optInt("theirs");
            if (sport.equals("soccer")) total += mine > theirs ? 3 : mine == theirs ? 1 : 0;
            else total += mine > theirs ? 1 : 0;
            out.put(total);
        }
        return out;
    }

    private static JSONArray leaders(Object node) {
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            if ("goalsLeaders".equals(o.optString("name")) && o.optJSONArray("leaders") != null)
                return o.optJSONArray("leaders");
            for (Iterator<String> keys = o.keys(); keys.hasNext(); ) {
                JSONArray found = leaders(o.opt(keys.next()));
                if (found != null) return found;
            }
        } else if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length(); i++) {
                JSONArray found = leaders(a.opt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Los tres maximos goleadores: [{name, goals, face, logo}] */
    static JSONArray scorers(String league) throws Exception {
        JSONArray all = leaders(json(SITE + "site/v2/sports/soccer/" + league + "/statistics"));
        JSONArray out = new JSONArray();
        for (int i = 0; all != null && i < all.length() && i < 3; i++) {
            JSONObject one = all.getJSONObject(i);
            JSONObject athlete = one.getJSONObject("athlete");
            JSONObject head = athlete.optJSONObject("headshot");
            JSONObject team = athlete.optJSONObject("team");
            out.put(new JSONObject()
                .put("name", athlete.optString("shortName", athlete.optString("displayName")))
                .put("full", athlete.optString("displayName"))
                .put("goals", (int) one.optDouble("value", 0))
                .put("face", head != null ? head.optString("href")
                    : "https://a.espncdn.com/i/headshots/soccer/players/full/" + athlete.optString("id") + ".png")
                .put("logo", team == null ? "" : logo(team)));
        }
        return out;
    }
}

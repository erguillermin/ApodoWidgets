package com.blackbearblan.widgets;

import android.content.Intent;
import android.graphics.Outline;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;

/** La pantalla de Ajustes: ubicacion, idioma, fondo y color de acento. */
final class Ajustes {
    private static final String[] LANGS = {"", "es", "en"};
    private static final String[] THEMES = {"SYSTEM", "LIGHT", "DARK", "BLACK"};
    private static final int[] ACCENTS = {Estilo.BLUE, Estilo.ORANGE, 0xFF9D7BFF, 0xFF8FBF9A, 0xFFA9D4EA};

    private static int at(String[] list, String v) {
        for (int i = 0; i < list.length; i++) if (list[i].equals(v)) return i;
        return 0;
    }

    static void fill(final Estilo e, LinearLayout page) {
        // las pildoras animadas, dentro de una tarjeta redondeada
        GlassView pills = new GlassView(e.a);
        pills.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline o) { o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), e.px(18)); }
        });
        pills.setClipToOutline(true);
        e.add(page, pills, 0, 11);

        e.section(page, "General", null, null);
        Estilo.Item where = e.item(page, Estilo.BLUE, R.drawable.es_pin, "Ubicaci\u00f3n y tiempo",
            Lugar.prefs(e.a).contains("lat") ? Lugar.city() : "Sin elegir", e.arrow());
        where.card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { e.a.startActivity(new Intent(e.a, LugarActivity.class)); }
        });

        LinearLayout lang = e.card(page);
        e.add(lang, e.text("Idioma", 14.5f, e.ink, true), 0, 10);
        e.chips(lang, new String[] {"Sistema", "Espa\u00f1ol", "English"}, at(LANGS, Lang.choice(e.a)), new Estilo.Pick() {
            public void on(int i) {
                e.a.getSharedPreferences("idioma", 0).edit().putString("v", LANGS[i]).apply();
                e.a.recreate();
            }
        });

        LinearLayout back = e.card(page);
        e.add(back, e.text("Fondo de la aplicaci\u00f3n", 14.5f, e.ink, true), 0, 10);
        e.chips(back, new String[] {"Sistema", "Claro", "Oscuro", "Negro"},
            at(THEMES, Estilo.prefs(e.a).getString("theme", "DARK")), new Estilo.Pick() {
                public void on(int i) {
                    Estilo.prefs(e.a).edit().putString("theme", THEMES[i]).apply();
                    e.a.recreate();
                }
            });

        LinearLayout tone = e.card(page);
        e.add(tone, e.text("Color de acento", 14.5f, e.ink, true), 0, 8);
        int on = 0;
        for (int i = 0; i < ACCENTS.length; i++) if (ACCENTS[i] == e.accent) on = i;
        e.dots(tone, ACCENTS, on, ACCENTS.length, new Estilo.Pick() {
            public void on(int i) {
                Estilo.prefs(e.a).edit().putInt("acento", ACCENTS[i]).apply();
                e.a.recreate();
            }
        });
    }
}

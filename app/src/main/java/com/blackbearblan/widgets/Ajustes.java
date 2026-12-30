package com.blackbearblan.widgets;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Outline;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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

        pro(e, page);
    }

    /** La tarjeta "Hazte Pro". El boton todavia no cobra: falta configurarlo en Google Play. */
    private static void pro(final Estilo e, LinearLayout page) {
        LinearLayout box = e.card(page);
        box.setBackground(e.shape(e.accent & 0x00FFFFFF | 0x1F000000, 18, Estilo.ORANGE));
        e.add(box, e.text("\u2605 Hazte Pro", 17, e.ink, true), 0, 8);
        String[] why = {"\u2713  Todos los widgets", "\u2713  Cambia fondos y colores",
            "\u2713  Todas las funciones", "\u2713  Un solo pago, para siempre"};
        for (String line : why) e.add(box, e.text(line, 13, e.ink, false), 0, 5);

        final boolean test = Pro.testing(e.a), has = Pro.has(e.a);
        TextView buy = e.text(!test ? (has ? "\u2713 Pro activado" : "Desbloquear Pro \u00b7 Muy pronto")
            : has ? "Volver a gratis (prueba)" : "Probar Pro (prueba)", 14, e.onAccent(), true);
        buy.setGravity(Gravity.CENTER);
        buy.setPadding(e.px(12), e.px(12), e.px(12), e.px(12));
        buy.setBackground(e.accentShape(24));
        buy.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!test) {
                    if (has) return;
                    Toast.makeText(e.a, Lang.t("Muy pronto"), Toast.LENGTH_SHORT).show();
                    return;
                }
                Pro.set(e.a, !has);
                e.a.recreate();
            }
        });
        e.add(box, buy, 9, 0);

        if (has) return;
        TextView link = e.text("\u00bfTienes un c\u00f3digo?", 13, e.ink, true);
        link.setGravity(Gravity.CENTER);
        link.setPadding(e.px(12), e.px(12), e.px(12), e.px(4));
        link.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { askCode(e); }
        });
        e.add(box, link, 4, 0);
    }

    private static void askCode(final Estilo e) {
        final EditText input = new EditText(e.a);
        input.setSingleLine(true);
        input.setHint(Lang.t("C\u00f3digo"));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        FrameLayout wrap = new FrameLayout(e.a);
        wrap.setPadding(e.px(20), e.px(8), e.px(20), 0);
        wrap.addView(input);
        new AlertDialog.Builder(e.a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(Lang.t("Introduce tu c\u00f3digo"))
            .setView(wrap)
            .setNegativeButton(Lang.t("Cancelar"), null)
            .setPositiveButton(Lang.t("Activar"), new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int which) {
                    boolean ok = Pro.redeem(e.a, input.getText().toString());
                    Toast.makeText(e.a, Lang.t(ok ? "Pro activado" : "C\u00f3digo no v\u00e1lido"),
                        Toast.LENGTH_SHORT).show();
                    if (ok) e.a.recreate();
                }
            })
            .show();
    }
}

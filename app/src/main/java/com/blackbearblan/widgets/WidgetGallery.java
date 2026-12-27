package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.*;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Galeria de widgets: una tarjeta por cada widget incluido en la app. */
public final class WidgetGallery {
    private static GradientDrawable round(Activity a, int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * a.getResources().getDisplayMetrics().density);
        return g;
    }

    private static String describe(String c) {
        if (c.endsWith(".ResultadosWidget")) return "Tu liga, su progreso y tu equipo";
        if (c.endsWith(".RutaWidget")) return "Horarios para llegar a tu destino";
        if (c.endsWith(".RelojWidget")) return "Al tocarlo corre hasta tu alarma";
        if (c.endsWith(".ProfileWidgetProvider")) return "Tu perfil en una tarjeta";
        if (c.endsWith(".ClimaCarabanchelWidget")) return "El tiempo con previsión por horas";
        if (c.endsWith(".ClimaPanelCardWidget")) return "El tiempo en una tarjeta";
        if (c.endsWith(".ClimaPilaWidget")) return "Tarjetas del tiempo apiladas";
        if (c.endsWith(".ClimaSolNocheWidget")) return "Cambia entre sol y noche";
        if (c.endsWith(".EspinofWidget")) return "Noticias con imagen, del medio que elijas";
        if (c.endsWith(".EspinofTextoWidget")) return "Titulares solo en texto";
        if (c.endsWith(".EspinofPilaWidget")) return "Noticias en tarjetas apiladas";
        if (c.endsWith(".EspinofPortadaRealWidget")) return "La noticia en portada";
        if (c.endsWith(".Spinoff2Widget")) return "Titulares destacados";
        if (c.endsWith(".Spinoff2PilaWidget")) return "Titulares apilados";
        if (c.endsWith(".Spinoff2HubWidget")) return "Correo, mensajes y noticias";
        if (c.endsWith(".Spinoff2CalendarWidget")) return "Calendario del mes";
        if (c.endsWith(".Spinoff2AgendaWidget")) return "Tu agenda";
        if (c.endsWith(".PerfilCardWidgetProvider")) return "Perfil con pestañas";
        if (c.endsWith(".RailDockWidgetProvider")) return "Barra lateral con accesos";
        if (c.endsWith(".Rail")) return "Gmail, tiempo, X y Behance";
        if (c.endsWith(".TiempoCurvaWidget")) return "Toca y el punto avanza";
        if (c.endsWith(".WeatherForecastWidget")) return "Curva y previsión de 3 días";
        if (c.contains(".Profile")) return "Con tu foto, nombre y estado";
        if (c.endsWith(".MedidorWidget")) return "Desliza por las horas";
        if (c.endsWith(".MedidorClasicoWidget")) return "Toca y avanza, con información";
        if (c.endsWith(".CorreoWidget")) return "Desliza para ver tus correos";
        if (c.endsWith(".HoyWidget")) return "Paisaje de día y de noche";
        if (c.endsWith(".MapaWidget")) return "Mapa oscuro con tu posición";
        if (c.endsWith(".NoticiasWidget")) return "Titulares del New York Times";
        if (c.endsWith(".MusicaWidget")) return "Disco que gira con tu música";
        if (c.endsWith(".TarjetaWidget")) return "Carátula grande y controles";
        if (c.endsWith(".DiasWidget")) return "Desliza por los d\u00edas y sus recordatorios";
        if (c.endsWith(".MundoWidget")) return "Tu zona y dos ciudades del mundo";
        return "Widget para tu pantalla";
    }

    /** El texto "Widgets" de arriba, dentro de una pildora del color de acento. */
    public static void pill(Activity a, int accent) {
        TextView t = (TextView) a.getWindow().getDecorView().findViewWithTag("headerPill");
        if (t == null) return;
        int d = (int) a.getResources().getDisplayMetrics().density;
        ViewGroup.LayoutParams lp = t.getLayoutParams();
        lp.width = -2;
        t.setLayoutParams(lp);
        t.setTextSize(20);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Color.parseColor("#0B0914"));
        t.setPadding(20 * d, 6 * d, 20 * d, 6 * d);
        t.setBackground(round(a, accent, 40));
    }

    // orden del menu; cada widget nuevo se anade al final de esta lista, por orden de creacion,
    // y los que no estan en ella van detras
    private static final String[] FIRST = {".MapaWidget", ".HoyWidget", ".NoticiasWidget", ".MedidorWidget",
        ".MedidorClasicoWidget", ".DiasWidget", ".rw.Rail", ".MusicaWidget", ".TarjetaWidget", ".MundoWidget", ".CorreoWidget", ".RelojWidget", ".RutaWidget", ".ResultadosWidget",
        ".Spinoff2CalendarWidget",
        ".w.gwp.", ".w.pt.", ".w.gml."};

    private static int rank(String c) {
        for (int i = 0; i < FIRST.length; i++)
            if (FIRST[i].endsWith(".") ? c.contains(FIRST[i]) : c.endsWith(FIRST[i])) return i;
        return FIRST.length;
    }

    /** Las apps con varios widgets comparten tarjeta. */
    private static String group(String c) {
        // el calendario del mes tiene su propia tarjeta
        if (c.endsWith(".Spinoff2CalendarWidget")) return c;
        // Correo agenda va en su tarjeta, separado de Gmail clean
        if (c.endsWith(".CorreoWidget")) return c;
        if (c.contains(".w.c3.")) return "Clima 3 paneles";
        if (c.contains(".w.ccb.")) return "Clima por horas";
        if (c.contains(".w.c1.")) return "Clima un panel";
        if (c.contains(".w.gcw.")) return "Glass cards";
        if (c.contains(".w.gwp.")) return "Glass widgets pack";
        if (c.contains(".w.gml.")) return "Gmail clean";
        if (c.contains(".w.pt.")) return "Panel tarjetas";
        if (c.contains(".w.tcu.")) return "Tiempo curva";
        if (c.contains(".w.wff.")) return "Weather Forecast glass";
        if (c.contains(".w.wgw.")) return "Weather glass";
        if (c.contains(".w.cg.")) return "Clima grande";
        if (c.contains(".w.esp.")) return "Noticias Espinof";
        if (c.contains(".w.s2.")) return "Spinoff";
        return c;
    }

    private static TextView label(Activity a, String s, int size, int color, boolean bold) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private static void link(final Activity a, LinearLayout card, String text, final Intent intent) {
        int d = (int) a.getResources().getDisplayMetrics().density;
        TextView t = label(a, text, 15, Color.parseColor("#F59E0B"), false);
        t.setPadding(0, 12 * d, 0, 0);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { a.startActivity(intent); }
        });
        card.addView(t);
    }

    /** En Modulos solo "Menu Widgets" en color; en el resto, el nombre y la pildora. */
    public static void header(Activity a, int accent, boolean modules) {
        pill(a, accent);
        View root = a.getWindow().getDecorView();
        View name = root.findViewWithTag("headerName");
        TextView t = (TextView) root.findViewWithTag("headerPill");
        if (name == null || t == null) return;
        // en Ajustes la tarjeta llega hasta arriba
        View settings = root.findViewById(R.id.sectionSettings);
        boolean full = settings != null && settings.getVisibility() == View.VISIBLE;
        name.setVisibility(modules || full ? View.GONE : View.VISIBLE);
        t.setVisibility(modules || full ? View.GONE : View.VISIBLE);
        t.setText(modules ? "Men\u00fa Widgets" : "Widgets");
        if (modules) {
            t.setBackground(null);
            t.setTextColor(accent);
            t.setTextSize(30);
            t.setPadding(0, 0, 0, 0);
        }
    }

    /** Capsula de ubicacion dentro de Ajustes. */
    public static void settings(final Activity a, LinearLayout box) {
        int d = (int) a.getResources().getDisplayMetrics().density;
        // la animacion queda alineada con las capsulas y con aire arriba y abajo
        // ocupa toda la parte de arriba: se sale de los margenes de la pantalla
        LinearLayout.LayoutParams top = new LinearLayout.LayoutParams(-1, -2);
        top.setMargins(-16 * d, -64 * d, -16 * d, 14 * d);
        for (View v = box; v instanceof ViewGroup; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            ((ViewGroup) v).setClipChildren(false);
            if (v instanceof android.widget.ScrollView) break;
        }
        box.addView(new GlassView(a), 0, top);
        LinearLayout where = new LinearLayout(a);
        where.setOrientation(LinearLayout.VERTICAL);
        where.setPadding(19 * d, 19 * d, 19 * d, 19 * d);
        where.setBackground(round(a, Color.parseColor("#1B152B"), 25));
        where.addView(label(a, "Ubicaci\u00f3n de tu ciudad y tiempo", 19, Color.parseColor("#F8FAFC"), true));
        link(a, where, "Elegir o actualizar", new Intent(a, LugarActivity.class));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 12 * d;
        box.addView(where, p);

        LinearLayout lang = new LinearLayout(a);
        lang.setOrientation(LinearLayout.VERTICAL);
        lang.setPadding(19 * d, 19 * d, 19 * d, 19 * d);
        lang.setBackground(round(a, Color.parseColor("#1B152B"), 25));
        lang.addView(label(a, "Idioma", 19, Color.parseColor("#F8FAFC"), true));
        LinearLayout row = new LinearLayout(a);
        String[][] options = {{"", "Sistema"}, {"es", "Espa\u00f1ol"}, {"en", "English"}};
        for (final String[] o : options) {
            boolean on = Lang.choice(a).equals(o[0]);
            TextView t = label(a, o[1], 15, Color.parseColor(on ? "#0B0914" : "#F8FAFC"), on);
            t.setGravity(Gravity.CENTER);
            t.setBackground(round(a, Color.parseColor(on ? "#F59E0B" : "#2A2342"), 24));
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    a.getSharedPreferences("idioma", 0).edit().putString("v", o[0]).apply();
                    a.finish();
                    a.startActivity(new Intent(a, a.getClass()));
                }
            });
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, 48 * d, 1);
            tp.setMargins(3 * d, 12 * d, 3 * d, 0);
            row.addView(t, tp);
        }
        lang.addView(row);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = 12 * d;
        box.addView(lang, lp);
    }

    /** Muestra el diseno real del widget, con datos de ejemplo donde dibuja una imagen. */
    private static View preview(Activity a, AppWidgetProviderInfo p) {
        float density = a.getResources().getDisplayMetrics().density;
        // la lista no se puede rellenar aqui: se muestra una imagen de ejemplo
        String kind = p.provider.getClassName();
        int saved = kind.endsWith(".ProfileStatusWidget") ? R.drawable.cov_status
            : kind.endsWith(".ProfileHeaderWidget") ? R.drawable.cov_header
            : kind.endsWith(".TiempoCurvaProvider") ? R.drawable.cov_curva
            : kind.endsWith(".PanelTermometroWidget") ? R.drawable.cov_termometro
            : kind.endsWith(".EspinofPortadaRealWidget") ? R.drawable.cov_portada : 0;
        if (saved != 0) {
            ImageView cover = new ImageView(a);
            cover.setImageResource(saved);
            cover.setAdjustViewBounds(true);
            return cover;
        }
        if (kind.endsWith(".GmailCleanWidgetProvider")) {
            ImageView cover = new ImageView(a);
            cover.setImageResource(R.drawable.gmail_portada);
            cover.setAdjustViewBounds(true);
            return cover;
        }
        if (kind.endsWith(".DiasWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.dias.DiasWidget.picture(a, 320, 360));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".MundoWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.mundo.MundoWidget.picture(a, 640));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".RelojWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.reloj.RelojWidget.picture(a, 600));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".ClimaCarabanchelProvider")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.ccb.BurbujasArt.draw(900, 510, 3, 1, "Tu ciudad", "18\u00b0", 1,
                "M\u00e1x 21\u00b0 \u00b7 M\u00edn 11\u00b0", new String[] {"13:00", "14:00", "15:00", "16:00", "17:00", "18:00"},
                new String[] {"19\u00b0", "20\u00b0", "21\u00b0", "20\u00b0", "18\u00b0", "16\u00b0"}, new int[] {0, 1, 2, 3, 61, 3}));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".ResultadosWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.deporte.ResultadosWidget.picture(a, 0, 900, 1000, 2.6f));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".EspinofPilaWidget")) {
            String[] titles = {"Toca la tarjeta para pasar a la siguiente noticia", "", "", "", ""};
            String[] counts = {"1 / 5", "", "", "", ""};
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.esp.PilaArt.draw(900, 480, 3,
                new android.graphics.Bitmap[5], titles, counts, 0));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".CorreoWidget") || kind.endsWith(".NoticiasWidget") || kind.endsWith(".HoyWidget")
                || kind.endsWith(".MapaWidget") || kind.endsWith(".MusicaWidget") || kind.endsWith(".TarjetaWidget")) {
            ImageView shot = new ImageView(a);
            shot.setImageResource(kind.endsWith(".CorreoWidget") ? R.drawable.correo_preview
                : kind.endsWith(".HoyWidget") ? R.drawable.ho_preview
                : kind.endsWith(".MapaWidget") ? R.drawable.mp_preview
                : kind.endsWith(".MusicaWidget") ? R.drawable.mu_preview
                : kind.endsWith(".TarjetaWidget") ? R.drawable.tj_preview : R.drawable.nw_preview);
            shot.setAdjustViewBounds(true);
            return shot;
        }
        try {
            FrameLayout stage = new FrameLayout(a) {
                @Override public boolean onInterceptTouchEvent(android.view.MotionEvent e) { return true; }
            };
            stage.setTag("preview");
            GradientDrawable wall = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] {0xFF3B4A5A, 0xFF1D2430, 0xFF0F1117});
            wall.setCornerRadius(20 * density);
            stage.setBackground(wall);
            int pad = (int) (8 * density);
            stage.setPadding(pad, pad, pad, pad);
            int height = Math.max((int) (170 * density), Math.min((int) (340 * density), p.minHeight));
            FrameLayout holder = new FrameLayout(a);
            View widget = new android.widget.RemoteViews(a.getPackageName(), p.initialLayout).apply(a, holder);
            holder.addView(widget, -1, -1);
            stage.addView(holder, -1, height);
            sample(widget, p.provider.getClassName(), density);
            return stage;
        } catch (Exception e) {
            android.util.Log.w("Preview", e);
            return null;
        }
    }

    private static void sample(View v, String cls, float density) {
        if (v.getId() == R.id.w_bg || v.getId() == R.id.w_card) return;
        if (v instanceof ImageView) {
            ImageView image = (ImageView) v;
            ViewGroup.LayoutParams lp = image.getLayoutParams();
            boolean big = lp == null || (!(lp.width > 0 && lp.width < 80 * density) && !(lp.height > 0 && lp.height < 80 * density));
            if (image.getId() == R.id.bateria_bg || image.getId() == R.id.mensajes_bg || image.getId() == R.id.tiempo_bg) {
                GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR, image.getId() == R.id.tiempo_bg
                    ? new int[] {0xFF3A2416, 0xFF5A341C, 0xFF21140C} : new int[] {0xFF0B1B38, 0xFF1C3B6E, 0xFF081430});
                fill.setCornerRadius(20 * density);
                fill.setStroke((int) density, 0x6693C5FD);
                image.setImageDrawable(fill);
            } else if (image.getDrawable() == null && big) {
                if (cls.contains(".w.c3.")) {
                    image.setImageBitmap(com.blackbearblan.widgets.w.c3.MotorClimaPanel.sample());
                } else if (cls.contains(".esp.") || cls.contains("Spinoff")) {
                    GradientDrawable photo = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[] {0xFF8A5A3B, 0xFF4A3560, 0xFF1B2838});
                    photo.setCornerRadius(16 * density);
                    photo.setSize(400, 220);
                    image.setImageDrawable(photo);
                } else {
                    try {
                        org.json.JSONArray t = new org.json.JSONArray("[6,5,5,4,4,5,7,9,11,12,13,13,12,11,10,9,8,7,7,6,6,5,5,4,4]");
                        image.setImageBitmap(CurveWidget.draw(t, 0.55f));
                    } catch (Exception ignored) {}
                }
            }
        }
        if (v instanceof ViewGroup)
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) sample(((ViewGroup) v).getChildAt(i), cls, density);
    }

    private static Class<?> owner(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            return Object.class;
        }
    }

    public static void fill(final Activity a, LinearLayout box) {
        for (int i = 0; i < box.getChildCount(); i++) box.getChildAt(i).setVisibility(View.GONE);
        final AppWidgetManager m = AppWidgetManager.getInstance(a);
        int d = (int) a.getResources().getDisplayMetrics().density;
        LinkedHashMap<String, List<AppWidgetProviderInfo>> groups = new LinkedHashMap<String, List<AppWidgetProviderInfo>>();
        List<AppWidgetProviderInfo> installed = new ArrayList<AppWidgetProviderInfo>(m.getInstalledProviders());
        Collections.sort(installed, new Comparator<AppWidgetProviderInfo>() {
            public int compare(AppWidgetProviderInfo x, AppWidgetProviderInfo y) {
                return rank(x.provider.getClassName()) - rank(y.provider.getClassName());
            }
        });
        for (AppWidgetProviderInfo p : installed) {
            if (!p.provider.getPackageName().equals(a.getPackageName())) continue;
            // repetidos: no salen en el menu (los ya colocados siguen funcionando)
            if (p.provider.getClassName().contains(".w.c1.") || p.provider.getClassName().contains(".w.gcw.")) continue;
            String key = group(p.provider.getClassName());
            if (!groups.containsKey(key)) groups.put(key, new ArrayList<AppWidgetProviderInfo>());
            groups.get(key).add(p);
        }
        LinearLayout.LayoutParams glow = new LinearLayout.LayoutParams(-1, -2);
        glow.bottomMargin = 12 * d;
        box.addView(new AuroraCard(a), glow);
        for (Map.Entry<String, List<AppWidgetProviderInfo>> g : groups.entrySet()) {
            List<AppWidgetProviderInfo> list = g.getValue();
            String cls = list.get(0).provider.getClassName();
            boolean many = list.size() > 1;
            LinearLayout card = new LinearLayout(a);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(19 * d, 19 * d, 14 * d, 19 * d);
            card.setBackground(round(a, Color.parseColor("#1B152B"), 25));
            if (many) card.addView(label(a, g.getKey(), 19, Color.parseColor("#F8FAFC"), true));
            int number = 0;
            for (final AppWidgetProviderInfo p : list) {
                number++;
                LinearLayout row = new LinearLayout(a);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout texts = new LinearLayout(a);
                texts.setOrientation(LinearLayout.VERTICAL);
                String name = p.loadLabel(a.getPackageManager()).toString();
                if (many) {
                    texts.addView(label(a, number + ". " + name, 16, Color.parseColor("#CBD5E1"), false));
                } else {
                    texts.addView(label(a, name, 19, Color.parseColor("#F8FAFC"), true));
                    texts.addView(label(a, describe(cls), 15, Color.parseColor("#CBD5E1"), false));
                }
                row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
                ImageButton add = new ImageButton(a);
                add.setImageResource(R.drawable.ic_install);
                add.setContentDescription("Instalar " + name);
                add.setBackgroundResource(R.drawable.btn_lobes);
                add.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (Build.VERSION.SDK_INT >= 26 && m.isRequestPinAppWidgetSupported())
                            m.requestPinAppWidget(p.provider, null, null);
                        else Toast.makeText(a, "Añádelo desde el menú de widgets", Toast.LENGTH_LONG).show();
                    }
                });
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(56 * d, 56 * d);
                bp.leftMargin = 10 * d;
                row.addView(add, bp);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
                if (many) rp.topMargin = 10 * d;
                card.addView(row, rp);
                String own = p.provider.getClassName();
                if (own.contains(".w.gml.") || own.endsWith(".rw.Rail"))
                    link(a, card, "Configurar Gmail", new Intent(a, GmailSetupActivity.class));
                if (own.matches(".*\\.w\\.(cg|ccb|c1|c3|tcu|wgw|wff|pt|med)\\..*") || own.endsWith(".gwp.TiempoWidgetProvider") || own.endsWith(".rw.Rail") || own.endsWith(".RutaWidget"))
                    link(a, card, "Permisos y ubicaci\u00f3n", new Intent(a, LugarActivity.class));
                if (NewsWidget.class.isAssignableFrom(owner(own)))
                    link(a, card, "Elegir medio de noticias",
                        new Intent(a, MediosActivity.class).setData(android.net.Uri.parse("medio:" + own)));
                View shot = preview(a, p);
                if (shot != null) {
                    LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
                    sp.topMargin = 10 * d;
                    card.addView(shot, sp);
                }
                if (!p.provider.getClassName().contains(".Profile") && !p.provider.getClassName().endsWith(".MusicaWidget")
                        && !p.provider.getClassName().endsWith(".TarjetaWidget") && !p.provider.getClassName().endsWith(".DiasWidget")
                        && !p.provider.getClassName().endsWith(".MundoWidget")
                        && !p.provider.getClassName().endsWith(".RelojWidget")
                        && !p.provider.getClassName().endsWith(".ResultadosWidget"))
                    link(a, card, "Personalizar fondo", new Intent(a, StyleActivity.class)
                        .setData(android.net.Uri.parse("widget:" + p.provider.getClassName()))
                        .putExtra("widget", p.provider.getClassName()).putExtra("name", name));
            }
            if (cls.endsWith(".DiasWidget"))
                link(a, card, "Fondo, letras y permiso", new Intent(a, com.blackbearblan.widgets.w.dias.DiasAjustes.class));
            if (cls.endsWith(".MundoWidget"))
                link(a, card, "Ciudades, colores y transparencia", new Intent(a, com.blackbearblan.widgets.w.mundo.MundoAjustes.class));
            if (cls.endsWith(".RelojWidget"))
                link(a, card, "Elegir esfera y color", new Intent(a, com.blackbearblan.widgets.w.reloj.RelojAjustes.class));
            if (cls.endsWith(".ResultadosWidget"))
                link(a, card, "Elegir deporte, liga, equipo y colores",
                    new Intent(a, com.blackbearblan.widgets.w.deporte.ResultadosAjustes.class));
            if (cls.endsWith(".TarjetaWidget"))
                link(a, card, "Fondo, letras y sombra", new Intent(a, com.blackbearblan.widgets.w.musica.TarjetaActivity.class));
            if (cls.endsWith(".rw.Rail"))
                link(a, card, "Permitir avisos de Gmail", new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            if (cls.contains(".Profile") || cls.endsWith(".rw.Rail"))
                link(a, card, "Cambiar foto y texto", new Intent(a, EditProfileActivity.class));
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
            ip.bottomMargin = 12 * d;
            box.addView(card, ip);
        }
    }
}

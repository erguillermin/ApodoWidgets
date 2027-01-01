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
    private static String describe(String c) {
        if (c.endsWith(".ResultadosWidget")) return "Tu liga, su progreso y tu equipo";
        if (c.endsWith(".RutaWidget")) return "Horarios para llegar a tu destino";
        if (c.endsWith(".AgendaWidget")) return "Calendario, mensajes y d\u00eda o noche";
        if (c.endsWith(".CasaWidget")) return "Tus habitaciones, con su luz";
        if (c.endsWith(".BuzonWidget")) return "Correos, tiempo, tel\u00e9fono y fotos";
        if (c.endsWith(".ClimaWidget")) return "El tiempo con iconos de cristal y ventana corredera";
        if (c.endsWith(".CieloWidget")) return "El tiempo con iconos en 3D que se mueven";
        if (c.endsWith(".RelojWidget")) return "Al tocarlo corre hasta tu alarma";
        if (c.endsWith(".ProfileWidgetProvider")) return "Tu perfil en una tarjeta";
        if (c.endsWith(".ClimaCarabanchelWidget")) return "El tiempo con previsión por horas";
        if (c.endsWith(".ClimaPanelCardWidget")) return "El tiempo en una tarjeta";
        if (c.endsWith(".ClimaPilaWidget")) return "Temperatura y calidad del aire";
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
        if (c.endsWith(".HoyWidget")) return "Paisaje que cambia con el tiempo";
        if (c.endsWith(".MapaWidget")) return "Mapa oscuro con tu posición";
        if (c.endsWith(".NoticiasWidget")) return "Titulares del New York Times";
        if (c.endsWith(".MusicaWidget")) return "Disco que gira con tu música";
        if (c.endsWith(".TarjetaWidget")) return "Carátula grande y controles";
        if (c.endsWith(".VinilWidget")) return "Tocadiscos con controles y pantalla completa";
        if (c.endsWith(".BibliotecaWidget")) return "Tu m\u00fasica con reproductor a pantalla completa";
        if (c.endsWith(".KaraokeWidget")) return "Letra al ritmo y vinilo que gira";
        if (c.endsWith(".TarjetaFotoWidget")) return "Haz una foto y sale tu tarjeta";
        if (c.endsWith(".PagosWidget")) return "Tus tarjetas en cristal semitransparente";
        if (c.endsWith(".DetallesWidget")) return "Casillas con todos los datos del tiempo";
        if (c.endsWith(".AlarmaWidget")) return "Alarma, d\u00edas y cron\u00f3metro";
        if (c.endsWith(".DiasWidget")) return "Desliza por los d\u00edas y sus recordatorios";
        if (c.endsWith(".MundoWidget")) return "Tu zona y dos ciudades del mundo";
        if (c.endsWith(".PanelTarjetasWidget")) return "Tiempo y accesos en tarjetas";
        if (c.endsWith(".PanelCompactoWidget")) return "El panel de tarjetas en pequeño";
        if (c.endsWith(".PanelGraficosWidget")) return "Curva de temperatura y batería";
        if (c.endsWith(".PanelTermometroWidget")) return "Termómetro con máxima y mínima";
        if (c.endsWith(".GmailCleanWidgetProvider")) return "Tus correos con fondo transparente";
        if (c.endsWith(".TiempoWidgetProvider")) return "El tiempo por horas";
        if (c.endsWith(".BateriaWidgetProvider")) return "Nivel y estado de la batería";
        if (c.endsWith(".MensajesWidgetProvider")) return "Tus últimos correos";
        return "Widget para tu pantalla";
    }

    // orden del menu; cada widget nuevo se anade al final de esta lista, por orden de creacion,
    // y los que no estan en ella van detras
    private static final String[] FIRST = {".MapaWidget", ".HoyWidget", ".NoticiasWidget", ".MedidorWidget",
        ".MedidorClasicoWidget", ".DiasWidget", ".rw.Rail", ".MusicaWidget", ".TarjetaWidget", ".MundoWidget", ".CorreoWidget", ".RelojWidget", ".RutaWidget", ".ResultadosWidget", ".VinilWidget", ".BibliotecaWidget", ".KaraokeWidget", ".AlarmaWidget", ".DetallesWidget", ".PagosWidget", ".TarjetaFotoWidget", ".AgendaWidget", ".CasaWidget", ".BuzonWidget", ".CieloWidget", ".ClimaWidget",
        ".Spinoff2CalendarWidget",
        ".w.gwp.", ".w.pt.", ".w.gml."};

    private static int rank(String c) {
        for (int i = 0; i < FIRST.length; i++)
            if (FIRST[i].endsWith(".") ? c.contains(FIRST[i]) : c.endsWith(FIRST[i])) return i;
        return FIRST.length;
    }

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
        if (c.contains(".w.wff.")) return "Weather Forecast glass";
        if (c.contains(".w.wgw.")) return "Weather glass";
        if (c.contains(".w.cg.")) return "Clima grande";
        if (c.contains(".w.esp.")) return "Tus noticias";
        if (c.contains(".w.s2.")) return "Tus noticias";
        return c;
    }

    /** Muestra el diseno real del widget, con datos de ejemplo donde dibuja una imagen. */
    static View preview(Activity a, AppWidgetProviderInfo p) {
        float density = a.getResources().getDisplayMetrics().density;
        // la lista no se puede rellenar aqui: se muestra una imagen de ejemplo
        String kind = p.provider.getClassName();
        int saved = kind.endsWith(".ProfileStatusWidget") ? R.drawable.cov_status
            : kind.endsWith(".ProfileHeaderWidget") ? R.drawable.cov_header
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
        if (kind.endsWith(".ClimaPanelCardWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.cg.ClimaPanelCardWidget.picture(a));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".ClimaPilaWidget") || kind.endsWith(".PanelTermometroWidget")) {
            android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(900, 660,
                android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(b);
            canvas.drawColor(0xFF141924);
            TiempoArt.Day[] days = Pronostico.sample();
            if (kind.endsWith(".ClimaPilaWidget"))
                TiempoArt.deck(canvas, 900, 660, 2.7f, Lang.english(a) ? "Your city" : "Tu ciudad", days, Pronostico.sampleAir(), 0, 0, 9999);
            else TiempoArt.gauge(canvas, 900, 660, 3, Lang.english(a) ? "Your city" : "Tu ciudad", days[0], 1, 1);
            ImageView live = new ImageView(a);
            live.setImageBitmap(b);
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".VinilWidget")) {
            android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(720, 340, android.graphics.Bitmap.Config.ARGB_8888);
            com.blackbearblan.widgets.w.musica.VinilArt.preview(new android.graphics.Canvas(b), 720, 340);
            ImageView live = new ImageView(a);
            live.setImageBitmap(b);
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".KaraokeWidget")) {
            android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(728, 510, android.graphics.Bitmap.Config.ARGB_8888);
            com.blackbearblan.widgets.w.musica.KaraokePreview.draw(new android.graphics.Canvas(b));
            ImageView live = new ImageView(a);
            live.setImageBitmap(b);
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".PagosWidget") || kind.endsWith(".TarjetaFotoWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.pagos.PagosWidget.picture(a));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".DetallesWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.detalles.DetallesPreview.picture(a));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".AgendaWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.agenda.AgendaWidget.picture(a, 340, 440, 2f, true));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".BuzonWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.buzon.BuzonWidget.picture(a, 320, 420));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".CieloWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.cielo.CieloWidget.picture(a, 300, 420));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".ClimaWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.clima.ClimaWidget.picture(a, 300, 500));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".CasaWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.casa.CasaWidget.picture(a, 340, 420, 2f));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".AlarmaWidget")) {
            ImageView live = new ImageView(a);
            live.setImageBitmap(com.blackbearblan.widgets.w.alarma.AlarmaPreview.picture(a));
            live.setAdjustViewBounds(true);
            return live;
        }
        if (kind.endsWith(".BibliotecaWidget")) {
            android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(585, 960, android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(b);
            canvas.scale(1.5f, 1.5f);
            com.blackbearblan.widgets.w.musica.BiblioArt.preview(canvas, 640);
            ImageView live = new ImageView(a);
            live.setImageBitmap(b);
            live.setAdjustViewBounds(true);
            return live;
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
            live.setImageBitmap(com.blackbearblan.widgets.w.ccb.BurbujasArt.draw(900, 510, 3, 1, Lang.english(a) ? "Your city" : "Tu ciudad", "18\u00b0", 1,
                Lang.t("M\u00e1x 21\u00b0 \u00b7 M\u00edn 11\u00b0"), new String[] {"13:00", "14:00", "15:00", "16:00", "17:00", "18:00"},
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
            String[] titles = {Lang.t("Toca la tarjeta para pasar a la siguiente noticia"), "", "", "", ""};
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

    /** Los widgets de la app, en el orden del menu. */
    static List<AppWidgetProviderInfo> all(Activity a) {
        List<AppWidgetProviderInfo> list = new ArrayList<AppWidgetProviderInfo>();
        for (AppWidgetProviderInfo p : AppWidgetManager.getInstance(a).getInstalledProviders()) {
            String c = p.provider.getClassName();
            if (!p.provider.getPackageName().equals(a.getPackageName())) continue;
            // repetidos: no salen en el menu (los ya colocados siguen funcionando)
            if (c.contains(".w.c1.") || c.contains(".w.gcw.")) continue;
            list.add(p);
        }
        Collections.sort(list, new Comparator<AppWidgetProviderInfo>() {
            public int compare(AppWidgetProviderInfo x, AppWidgetProviderInfo y) {
                return rank(x.provider.getClassName()) - rank(y.provider.getClassName());
            }
        });
        return list;
    }

    static String name(Activity a, AppWidgetProviderInfo p) {
        // el nombre, en el idioma elegido en la app y no solo en el del telefono
        try {
            int id = a.getPackageManager().getReceiverInfo(p.provider, 0).labelRes;
            if (id != 0) {
                android.content.res.Configuration config =
                    new android.content.res.Configuration(a.getResources().getConfiguration());
                config.setLocale(Lang.english(a) ? java.util.Locale.UK : new java.util.Locale("es", "ES"));
                return a.createConfigurationContext(config).getResources().getString(id);
            }
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}
        return p.loadLabel(a.getPackageManager()).toString();
    }

    static void pin(Activity a, AppWidgetProviderInfo p) {
        AppWidgetManager m = AppWidgetManager.getInstance(a);
        if (Build.VERSION.SDK_INT >= 26 && m.isRequestPinAppWidgetSupported())
            m.requestPinAppWidget(p.provider, Muestra.extras(a, p), null);
        else Toast.makeText(a, com.blackbearblan.widgets.Lang.t("A\u00f1\u00e1delo desde el men\u00fa de widgets"), Toast.LENGTH_LONG).show();
    }

    /** 1 tiempo, 2 noticias, 3 correo, 4 lo demas. */
    private static int kind(String c) {
        if (NewsWidget.class.isAssignableFrom(owner(c)) || c.contains(".esp.") || c.endsWith(".NoticiasWidget")
                || c.endsWith(".Spinoff2Widget") || c.endsWith(".Spinoff2PilaWidget")) return 2;
        if (c.endsWith(".CorreoWidget") || c.contains(".w.gml.") || c.endsWith(".rw.Rail")) return 3;
        if (c.matches(".*\\.w\\.(cg|ccb|c1|c3|tcu|wgw|wff|pt|med)\\..*") || c.endsWith(".HoyWidget")
                || c.endsWith(".MundoWidget") || c.endsWith(".gwp.TiempoWidgetProvider")) return 1;
        return 4;
    }

    static int icon(String c) {
        if (c.endsWith(".ResultadosWidget")) return R.drawable.es_ball;
        if (c.endsWith(".AgendaWidget")) return R.drawable.es_cal;
        if (c.endsWith(".CasaWidget")) return R.drawable.es_grid;
        if (c.endsWith(".RutaWidget")) return R.drawable.es_train;
        if (c.endsWith(".DetallesWidget")) return R.drawable.es_sun;
        if (c.endsWith(".MapaWidget")) return R.drawable.es_pin;
        if (c.endsWith(".RelojWidget") || c.endsWith(".AlarmaWidget")) return R.drawable.es_clock;
        if (c.endsWith(".DiasWidget") || c.endsWith(".Spinoff2CalendarWidget") || c.endsWith(".Spinoff2AgendaWidget"))
            return R.drawable.es_cal;
        if (c.endsWith(".MusicaWidget") || c.endsWith(".TarjetaWidget") || c.endsWith(".VinilWidget") || c.endsWith(".BibliotecaWidget") || c.endsWith(".KaraokeWidget")) return R.drawable.es_music;
        if (c.endsWith(".HoyWidget")) return R.drawable.es_image;
        if (c.contains(".Profile") || c.contains("Perfil")) return R.drawable.es_user;
        int k = kind(c);
        return k == 1 ? R.drawable.es_sun : k == 2 ? R.drawable.es_news : k == 3 ? R.drawable.es_mail : R.drawable.es_grid;
    }

    private static void option(Estilo e, LinearLayout into, String text, final Intent intent) {
        e.ghost(into, text, new View.OnClickListener() {
            public void onClick(View v) { e.a.startActivity(intent); }
        });
    }

    /** Lo que aparece al tocar un widget: como se ve y sus ajustes. */
    private static void detail(Estilo e, LinearLayout into, AppWidgetProviderInfo p) {
        Activity a = e.a;
        String own = p.provider.getClassName();
        View shot = preview(a, p);
        if (shot != null) {
            shot.setTag("preview");
            e.add(into, shot, 12, 2);
        }
        if (own.contains(".w.gml.") || own.endsWith(".rw.Rail"))
            option(e, into, "Configurar Gmail", new Intent(a, GmailSetupActivity.class));
        if (own.matches(".*\\.w\\.(cg|ccb|c1|c3|tcu|wgw|wff|pt|med)\\..*") || own.endsWith(".gwp.TiempoWidgetProvider")
                || own.endsWith(".rw.Rail") || own.endsWith(".RutaWidget") || own.endsWith(".DetallesWidget"))
            option(e, into, "Permisos y ubicaci\u00f3n", new Intent(a, LugarActivity.class));
        if (own.endsWith(".CasaWidget"))
            option(e, into, "Fotos y enlaces", new Intent(a, com.blackbearblan.widgets.w.casa.CasaActivity.class));
        if (NewsWidget.class.isAssignableFrom(owner(own)))
            option(e, into, "Elegir medio de noticias",
                new Intent(a, MediosActivity.class).setData(android.net.Uri.parse("medio:" + own)));
        if (!own.contains(".Profile") && !own.endsWith(".MusicaWidget") && !own.endsWith(".TarjetaWidget")
                && !own.endsWith(".BuzonWidget") && !own.endsWith(".DiasWidget") && !own.endsWith(".MundoWidget") && !own.endsWith(".RelojWidget")
                && !own.endsWith(".ResultadosWidget") && !own.endsWith(".VinilWidget") && !own.endsWith(".BibliotecaWidget")
                && !own.endsWith(".KaraokeWidget") && !own.endsWith(".AlarmaWidget") && !own.endsWith(".DetallesWidget") && !own.endsWith(".ClimaPanelCardWidget") && !own.endsWith(".PagosWidget") && !own.endsWith(".TarjetaFotoWidget") && !own.endsWith(".AgendaWidget") && !own.endsWith(".CasaWidget")
                && !own.endsWith(".CieloWidget") && !own.endsWith(".ClimaWidget"))
            option(e, into, "Personalizar fondo", new Intent(a, StyleActivity.class)
                .setData(android.net.Uri.parse("widget:" + own)).putExtra("widget", own).putExtra("name", name(a, p)));
        if (own.endsWith(".CieloWidget"))
            option(e, into, "Fondo y transparencia", new Intent(a, com.blackbearblan.widgets.w.cielo.CieloAjustes.class));
        if (own.endsWith(".CieloWidget"))
            option(e, into, "Permisos y ubicaci\u00f3n", new Intent(a, LugarActivity.class));
        if (own.endsWith(".ClimaWidget"))
            option(e, into, "Widget A o B y transparencia", new Intent(a, com.blackbearblan.widgets.w.clima.ClimaAjustes.class));
        if (own.endsWith(".ClimaWidget"))
            option(e, into, "Permisos y ubicaci\u00f3n", new Intent(a, LugarActivity.class));
        if (own.endsWith(".BuzonWidget"))
            option(e, into, "Foto, color y opacidad", new Intent(a, com.blackbearblan.widgets.w.buzon.BuzonAjustes.class));
        if (own.endsWith(".DiasWidget"))
            option(e, into, "Fondo, letras y permiso", new Intent(a, com.blackbearblan.widgets.w.dias.DiasAjustes.class));
        if (own.endsWith(".MundoWidget"))
            option(e, into, "Ciudades, colores y transparencia", new Intent(a, com.blackbearblan.widgets.w.mundo.MundoAjustes.class));
        if (own.endsWith(".RelojWidget"))
            option(e, into, "Elegir esfera y color", new Intent(a, com.blackbearblan.widgets.w.reloj.RelojAjustes.class));
        if (own.endsWith(".ResultadosWidget"))
            option(e, into, "Elegir deporte, liga, equipo y colores",
                new Intent(a, com.blackbearblan.widgets.w.deporte.ResultadosAjustes.class));
        if (own.endsWith(".TarjetaWidget"))
            option(e, into, "Fondo, letras y sombra", new Intent(a, com.blackbearblan.widgets.w.musica.TarjetaActivity.class));
        if (own.endsWith(".VinilWidget"))
            option(e, into, "Abrir la pantalla completa", new Intent(a, com.blackbearblan.widgets.w.musica.VinilActivity.class));
        if (own.endsWith(".BibliotecaWidget"))
            option(e, into, "Abrir la pantalla completa", new Intent(a, com.blackbearblan.widgets.w.musica.BibliotecaActivity.class));
        if (own.endsWith(".KaraokeWidget"))
            option(e, into, "Abrir la pantalla completa", new Intent(a, com.blackbearblan.widgets.w.musica.KaraokeActivity.class));
        if (own.endsWith(".ClimaPanelCardWidget"))
            option(e, into, "Ampliar, fondo, texto y n\u00fameros", new Intent().setClassName(a, "com.blackbearblan.widgets.w.cg.TarjetaClimaActivity"));
        if (own.endsWith(".TarjetaFotoWidget"))
            option(e, into, "Hacer una foto a mi tarjeta", new Intent().setClassName(a, "com.blackbearblan.widgets.w.pagos.PagosActivity").putExtra("foto", true));
        if (own.endsWith(".PagosWidget"))
            option(e, into, "A\u00f1adir tarjetas y transparencia", new Intent().setClassName(a, "com.blackbearblan.widgets.w.pagos.PagosActivity"));
        if (own.endsWith(".DetallesWidget"))
            option(e, into, "Abrir la pantalla completa", new Intent(a, com.blackbearblan.widgets.w.detalles.DetallesActivity.class));
        if (own.endsWith(".AlarmaWidget"))
            option(e, into, "Alarmas, cron\u00f3metro y opacidad", new Intent(a, com.blackbearblan.widgets.w.alarma.AlarmaActivity.class));
        if (own.endsWith(".rw.Rail"))
            option(e, into, "Permitir avisos de Gmail", new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
        if (own.contains(".Profile") || own.endsWith(".rw.Rail"))
            option(e, into, "Cambiar foto y texto", new Intent(a, EditProfileActivity.class));
    }

    private static Estilo.Item entry(final Estilo e, LinearLayout list, final AppWidgetProviderInfo p, int color) {
        String own = p.provider.getClassName();
        String key = group(own);
        TextView add = e.text("A\u00f1adir", 13, e.accent, true);
        add.setPadding(e.px(10), e.px(10), 0, e.px(10));
        add.setContentDescription("Instalar " + name(e.a, p));
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pin(e.a, p); }
        });
        final Estilo.Item it = e.item(list, color, icon(own), name(e.a, p), describe(own), add);
        final LinearLayout more = e.column();
        more.setVisibility(View.GONE);
        it.card.addView(more);
        it.card.setContentDescription(key.equals(own) ? name(e.a, p) : key);
        it.card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (more.getChildCount() == 0) detail(e, more, p);
                more.setVisibility(more.getVisibility() == View.GONE ? View.VISIBLE : View.GONE);
            }
        });
        return it;
    }

    private static void featured(final Estilo e, LinearLayout row, final AppWidgetProviderInfo p, int color,
                                 String title, String sub, final Runnable open) {
        LinearLayout card = e.column();
        card.setPadding(e.px(16), e.px(15), e.px(16), e.px(15));
        card.setBackground(e.cardShape(18));
        LinearLayout head = e.row();
        View bar = new View(e.a);
        bar.setBackground(e.shape(color, 3, 0));
        head.addView(bar, e.px(3), e.px(34));
        TextView t = e.text(title, 14.5f, e.ink, true);
        t.setPadding(e.px(12), 0, 0, 0);
        head.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(head);
        e.rule(card);
        card.addView(e.text(sub, 12, e.soft, false));
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { open.run(); }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(e.px(200), -1);
        lp.rightMargin = e.px(12);
        row.addView(card, lp);
    }

    /** La pantalla "Menu Widgets". */
    static void fill(final Estilo e, LinearLayout page) {
        final Activity a = e.a;
        final List<AppWidgetProviderInfo> list = all(a);
        final EditText search = e.search(page, "Buscar widget\u2026");
        final LinearLayout best = e.column();
        e.add(page, best, 0, 0);
        final LinearLayout cards = e.column();
        final int[] chosen = {0};
        final Estilo.Chips[] chips = new Estilo.Chips[1];
        final int[] colors = {Estilo.BLUE, Estilo.ORANGE, Estilo.RED, Estilo.GREEN};
        final LinkedHashMap<AppWidgetProviderInfo, View> rows = new LinkedHashMap<AppWidgetProviderInfo, View>();
        final Runnable filter = new Runnable() {
            public void run() {
                String typed = search.getText().toString().trim().toLowerCase(Locale.getDefault());
                for (Map.Entry<AppWidgetProviderInfo, View> r : rows.entrySet()) {
                    String own = r.getKey().provider.getClassName();
                    boolean in = chosen[0] == 0 || kind(own) == chosen[0];
                    String words = (name(a, r.getKey()) + " " + describe(own) + " " + group(own)).toLowerCase(Locale.getDefault());
                    r.getValue().setVisibility(in && words.contains(typed) ? View.VISIBLE : View.GONE);
                }
                best.setVisibility(typed.isEmpty() ? View.VISIBLE : View.GONE);
            }
        };
        e.section(best, "Destacados", "Ver todos", new View.OnClickListener() {
            public void onClick(View v) {
                chosen[0] = 0;
                chips[0].mark(0);
                search.setText("");
                filter.run();
            }
        });
        HorizontalScrollView slide = new HorizontalScrollView(a);
        slide.setHorizontalScrollBarEnabled(false);
        slide.setClipChildren(false);
        slide.setClipToPadding(false);
        slide.setPadding(e.px(22), 0, e.px(10), e.px(8));
        LinearLayout row = new LinearLayout(a);
        slide.addView(row);
        for (final AppWidgetProviderInfo p : list) {
            String own = p.provider.getClassName();
            boolean sport = own.endsWith(".ResultadosWidget");
            if (!sport && !own.endsWith(".RutaWidget")) continue;
            Runnable open = new Runnable() {
                public void run() {
                    a.startActivity(new Intent(a, own.endsWith(".ResultadosWidget")
                        ? com.blackbearblan.widgets.w.deporte.ResultadosAjustes.class
                        : com.blackbearblan.widgets.w.ruta.RutaActivity.class));
                }
            };
            featured(e, row, p, sport ? Estilo.RED : Estilo.ORANGE, sport ? "Resultados deportivos" : "Transporte p\u00fablico",
                sport ? "Liga, progreso y equipo" : "Tren, metro, bus y coche", open);
        }
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(-1, -2);
        wide.setMargins(-e.px(22), 0, -e.px(22), 0);
        best.addView(slide, wide);
        e.section(page, "Todos los widgets", null, null);
        chips[0] = e.chips(page, new String[] {"Todos", "Tiempo", "Noticias", "Correo", "M\u00e1s"}, 0, new Estilo.Pick() {
            public void on(int index) {
                chosen[0] = index;
                filter.run();
            }
        });
        e.add(page, cards, 14, 0);
        int number = 0;
        for (AppWidgetProviderInfo p : list) rows.put(p, entry(e, cards, p, colors[number++ % 4]).card);
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int x, int y, int z) {}
            public void onTextChanged(CharSequence s, int x, int y, int z) {}
            public void afterTextChanged(android.text.Editable s) { filter.run(); }
        });
    }
}

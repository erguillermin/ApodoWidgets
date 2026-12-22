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

/** Galeria de widgets: una tarjeta por cada widget incluido en la app. */
public final class WidgetGallery {
    private static GradientDrawable round(Activity a, int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * a.getResources().getDisplayMetrics().density);
        return g;
    }

    private static String describe(String c) {
        if (c.endsWith(".ProfileWidgetProvider")) return "Tu perfil en una tarjeta";
        if (c.endsWith(".ClimaCarabanchelWidget")) return "El tiempo con previsión por horas";
        if (c.endsWith(".ClimaPanelCardWidget")) return "El tiempo en una tarjeta";
        if (c.endsWith(".ClimaPilaWidget")) return "Tarjetas del tiempo apiladas";
        if (c.endsWith(".ClimaSolNocheWidget")) return "Cambia entre sol y noche";
        if (c.endsWith(".EspinofWidget")) return "Noticias de cine con imagen";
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

    public static void fill(final Activity a, LinearLayout box) {
        for (int i = 0; i < box.getChildCount(); i++) box.getChildAt(i).setVisibility(View.GONE);
        final AppWidgetManager m = AppWidgetManager.getInstance(a);
        int d = (int) a.getResources().getDisplayMetrics().density;
        for (final AppWidgetProviderInfo p : m.getInstalledProviders()) {
            if (!p.provider.getPackageName().equals(a.getPackageName())) continue;
            String cls = p.provider.getClassName();
            LinearLayout item = new LinearLayout(a);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(19 * d, 19 * d, 14 * d, 19 * d);
            item.setBackground(round(a, Color.parseColor("#1B152B"), 25));
            LinearLayout row = new LinearLayout(a);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout texts = new LinearLayout(a);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView name = new TextView(a);
            name.setText(cls.endsWith(".ProfileWidgetProvider") ? "Perfil sencillo" : p.loadLabel(a.getPackageManager()));
            name.setTextColor(Color.parseColor("#F8FAFC"));
            name.setTextSize(19);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            texts.addView(name);
            TextView sub = new TextView(a);
            sub.setText(describe(cls));
            sub.setTextColor(Color.parseColor("#CBD5E1"));
            sub.setTextSize(15);
            sub.setPadding(0, 6 * d, 0, 0);
            texts.addView(sub);
            row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
            ImageButton add = new ImageButton(a);
            add.setImageResource(R.drawable.ic_install);
            add.setContentDescription("Instalar");
            add.setBackground(round(a, 0x1AFFFFFF, 24));
            add.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (Build.VERSION.SDK_INT >= 26 && m.isRequestPinAppWidgetSupported())
                        m.requestPinAppWidget(p.provider, null, null);
                    else Toast.makeText(a, "Añádelo desde el menú de widgets", Toast.LENGTH_LONG).show();
                }
            });
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(48 * d, 48 * d);
            bp.leftMargin = 10 * d;
            row.addView(add, bp);
            item.addView(row);
            int accent = Color.parseColor("#F59E0B");
            if (p.provider.getClassName().endsWith(".rw.Rail")) {
                TextView link = new TextView(a);
                link.setText("Permitir avisos de Gmail");
                link.setTextColor(accent);
                link.setPadding(0, 12 * d, 0, 0);
                link.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        a.startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
                    }
                });
                item.addView(link);
            }
            if (cls.endsWith(".ProfileStatusWidget") || cls.endsWith(".ProfileHeaderWidget")) {
                TextView edit = new TextView(a);
                edit.setText("Cambiar foto y texto");
                edit.setTextColor(accent);
                edit.setPadding(0, 12 * d, 0, 0);
                edit.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { a.startActivity(new Intent(a, EditProfileActivity.class)); }
                });
                item.addView(edit);
            }
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
            ip.bottomMargin = 12 * d;
            box.addView(item, ip);
        }
    }
}

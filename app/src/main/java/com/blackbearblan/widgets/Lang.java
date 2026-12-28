package com.blackbearblan.widgets;

import android.app.Activity;
import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.Locale;

/** Traduce al ingles las pantallas de la app. */
public final class Lang {
    private static final String[][] WORDS = {
        {"Tu música con reproductor a pantalla completa", "Your music with a full screen player"},
        {"Tocadiscos con controles y pantalla completa", "Record player with controls and full screen"},
        {"Abrir la pantalla completa", "Open full screen"},
        {"Para los widgets del tiempo", "For the weather widgets"},
        {"¿Dónde estás?", "Where are you?"},
        {"Ciudad", "City"},
        {"Permisos", "Permissions"},
        {"Ajustes de Android", "Android settings"},
        {"Gmail en tus widgets", "Gmail on your widgets"},
        {"Sin conectar", "Not connected"},
        {"Bandeja conectada", "Inbox connected"},
        {"Solo se ven los correos que llegan como aviso", "Only mail that arrives as a notification is shown"},
        {"Se abre en Google", "Opens in Google"},
        {"Abrir Google", "Open Google"},
        {"Conectar mi bandeja", "Connect my inbox"},
        {"Más opciones", "More options"},
        {"Elige el medio", "Choose the source"},
        {"Otro medio, web o tema", "Another source, site or topic"},
        {"Buscar y poner", "Search and set"},
        {"Medios", "Sources"},
        {"Vista previa del widget", "Widget preview"},
        {"Así quedará en tu pantalla", "This is how it will look"},
        {"Color de fondo", "Background colour"},
        {"Tarjeta oscura: sí", "Dark card: yes"},
        {"Tarjeta oscura: no", "Dark card: no"},
        {"Editar perfil", "Edit profile"},
        {"Opacidad del fondo", "Background opacity"},
        {"¿A dónde vas?", "Where to?"},
        {"Calle y número, o nombre del sitio", "Street and number, or place name"},
        {"Buscar", "Search"},
        {"Toca el sitio correcto", "Tap the right place"},
        {"Ahora vas a", "Current destination"},
        {"Quitar destino", "Remove destination"},
        {"Desliza para cambiar de esfera", "Swipe to change the face"},
        {"Listo", "Done"},
        {"Tus ciudades", "Your cities"},
        {"Mi zona", "My area"},
        {"Ciudad 1", "City 1"},
        {"Ciudad 2", "City 2"},
        {"Colores: elige qué cambiar", "Colours: choose what to change"},
        {"Fondo", "Background"},
        {"Texto", "Text"},
        {"Icono", "Icon"},
        {"Vista previa y más colores", "Preview and more colours"},
        {"Fondo, letras y permiso", "Background, text and permission"},
        {"Calendario permitido", "Calendar allowed"},
        {"Se muestran tus eventos", "Your events are shown"},
        {"Letras", "Text"},
        {"Blancas", "White"},
        {"Oscuras", "Dark"},
        {"Negras", "Black"},
        {"Vista previa", "Preview"},
        {"Reproductor tarjeta", "Card player"},
        {"Fondo, letras y sombra", "Background, text and shadow"},
        {"Sombra", "Shadow"},
        {"Así queda el widget", "How the widget looks"},
        {"Transporte público", "Public transport"},
        {"Coche", "Car"},
        {"Autobús", "Bus"},
        {"Tren", "Train"},
        {"Desde", "From"},
        {"Hasta", "To"},
        {"Buscar ruta", "Find route"},
        {"Resultados", "Results"},
        {"Añadir ruta", "Add route"},
        {"Resultados deportivos", "Sports results"},
        {"Ajustes del widget", "Widget settings"},
        {"Fútbol", "Football"},
        {"Más", "More"},
        {"Liga", "League"},
        {"Mi equipo", "My team"},
        {"Blanco", "White"},
        {"Color de letra", "Text colour"},
        {"Buscar widget…", "Search widgets…"},
        {"Destacados", "Featured"},
        {"Ver todos", "See all"},
        {"Todos los widgets", "All widgets"},
        {"Todos", "All"},
        {"Tiempo", "Weather"},
        {"Noticias", "News"},
        {"Correo", "Mail"},
        {"Añadir", "Add"},
        {"Liga, progreso y equipo", "League, progress and team"},
        {"Tren, metro, bus y coche", "Train, metro, bus and car"},
        {"Ubicación y tiempo", "Location and weather"},
        {"Sin elegir", "Not set"},
        {"Añadir widget", "Add widget"},
        {"Aplicación gratuita y licencia", "Free app and licence"},
        {"Esta es una aplicación gratuita diseñada para instalar los widgets de Apodo y bajo su licencia.", "This free app installs Apodo widgets, under their licence."},
        {"Cómo se han creado", "How they were made"},
        {"Cada widget se ha compuesto por capas modulares, esquinas redondeadas, contrastes cuidados y ajustes en vivo para adaptarse a fondos claros, oscuros o negro puro.", "Each widget is built from modular layers, rounded corners, careful contrast and live settings to suit light, dark or pure black backgrounds."},
        {"Color de fondo de la aplicación", "App background colour"},
        {"Sistema", "System"},
        {"Claro", "Light"},
        {"Oscuro", "Dark"},
        {"Negro", "Black"},
        {"Borde de cápsula definido", "Defined capsule border"},
        {"Color de acento", "Accent colour"},
        {"Ámbar", "Amber"},
        {"Violeta", "Violet"},
        {"Salvia", "Sage"},
        {"Hielo", "Ice"},
        {"Guardar", "Save"},
        {"Menú Widgets", "Widget Menu"},
        {"Ubicación de tu ciudad y tiempo", "Your city and weather"},
        {"Elegir o actualizar", "Choose or update"},
        {"Ubicación del tiempo", "Weather location"},
        {"Usar mi ubicación actual", "Use my current location"},
        {"O escribe tu ciudad", "Or type your city"},
        {"Guardar ciudad", "Save city"},
        {"Buscando tu ubicación...", "Finding your location..."},
        {"Activa la ubicación del teléfono o escribe tu ciudad", "Turn on location or type your city"},
        {"No he podido ubicarte. Escribe tu ciudad", "Couldn't find you. Type your city"},
        {"Sin permiso: escribe tu ciudad", "No permission: type your city"},
        {"No encuentro esa ciudad o no hay internet", "City not found, or no internet"},
        {"Personalizar fondo", "Customise background"},
        {"Permitir avisos de Gmail", "Allow Gmail notifications"},
        {"Cambiar foto y texto", "Change photo and text"},
        {"Volver al diseño original", "Restore original design"},
        {"Elegir de la galería", "Choose from gallery"},
        {"Añade tu nombre", "Add your name"},
        {"Tu nombre", "Your name"},
        {"Tu estado", "Your status"},
        {"Ajustes", "Settings"},
        {"1. Permitir leer avisos de Gmail", "1. Allow reading Gmail notifications"},
        {"2. Elegir mi cuenta de Gmail", "2. Choose my Gmail account"},
        {"Ver todas las cuentas", "Show all accounts"},
        {"Permitir leer avisos de Gmail", "Allow reading Gmail notifications"},
        {"Elegir mi cuenta de Gmail", "Choose my Gmail account"},
        {"Abrir permisos de la app", "Open app permissions"},
        {"Tu correo", "Your mail"},
        {"Ver toda mi bandeja", "Show my whole inbox"},
        {"1. Crear contraseña de aplicación", "1. Create app password"},
        {"2. Conectar mi bandeja", "2. Connect my inbox"},
        {"Desconectar bandeja", "Disconnect inbox"},
        {"Tu correo de Gmail", "Your Gmail address"},
        {"Código de 16 letras", "16-letter code"},
        {"El tiempo con previsión por horas", "Weather with hourly forecast"},
        {"El tiempo en una tarjeta", "Weather on one card"},
        {"Temperatura y calidad del aire", "Temperature and air quality"},
        {"Noticias de cine con imagen", "Film news with pictures"},
        {"Titulares solo en texto", "Text-only headlines"},
        {"Noticias en tarjetas apiladas", "News in stacked cards"},
        {"La noticia en portada", "The cover story"},
        {"Titulares destacados", "Top headlines"},
        {"Calendario del mes", "Monthly calendar"},
        {"Con tu foto, nombre y estado", "With your photo, name and status"},
        {"Gmail, tiempo, X y Behance", "Gmail, weather, X and Behance"},
        {"Widget para tu pantalla", "A widget for your screen"},
        {"Clima grande", "Large weather"},
        {"Clima tarjeta", "Weather card"},
        {"Clima en pila", "Stacked weather"},
        {"Clima 3 paneles", "3-panel weather"},
        {"Clima un panel", "1-panel weather"},
        {"Clima por horas", "Hourly weather"},
        {"Noticias Espinof", "Espinof news"},
        {"Noticias en texto", "Text news"},
        {"Noticias en pila", "Stacked news"},
        {"Noticias portada", "Cover news"},
        {"Calendario", "Calendar"},
        {"Panel tarjetas", "Card panel"},
        {"Tiempo curva", "Weather curve"},
        {"Idioma", "Language"},
        {"Permisos y ubicaci\u00f3n", "Permissions and location"},
        {"Configurar Gmail", "Set up Gmail"},
        {"Abrir permisos de la app", "Open app permissions"},
    };
    private static final String[][] STARTS = {
        {"Ubicación: ", "Location: "},
        {"Opacidad del fondo: ", "Background opacity: "},
        {"Opacidad del borde: ", "Border opacity: "},
        {"Opacidad del dock: ", "Dock opacity: "},
        {"Redondeo de cápsula: ", "Capsule rounding: "},
        {"Opacidad: ", "Opacity: "},
        {"Ahora: ", "Now: "},
        {"Tarjeta oscura: ", "Dark card: "},
        {"Buscando ", "Searching "},
    };

    private static boolean inEnglish;

    static void prepare(Context c) { inEnglish = english(c); }

    static String enter() { return inEnglish ? "Enter" : "Entrar"; }

    public static String choice(Context c) { return c.getSharedPreferences("idioma", 0).getString("v", ""); }

    static boolean english(Context c) {
        String v = choice(c);
        return v.isEmpty() ? !Locale.getDefault().getLanguage().equals("es") : v.equals("en");
    }

    private static String translate(String s) {
        String number = s.matches("^\\d\\. .*") ? s.substring(0, 3) : "";
        for (String[] w : WORDS) {
            if (w[0].equals(s)) return w[1];
            if (!number.isEmpty() && w[0].equals(s.substring(3))) return number + w[1];
        }
        for (String[] w : STARTS) if (s.startsWith(w[0])) return w[1] + s.substring(w[0].length());
        return null;
    }

    private static void walk(View v) {
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            if (t.getHint() != null) {
                String h = translate(t.getHint().toString());
                if (h != null) t.setHint(h);
            }
            if (!(v instanceof EditText)) {
                String n = translate(t.getText().toString());
                if (n != null && !n.contentEquals(t.getText())) t.setText(n);
            }
        }
        if (v instanceof ViewGroup && !"preview".equals(v.getTag()))
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) walk(((ViewGroup) v).getChildAt(i));
    }

    /** Traduce una vista que no cuelga de una pantalla, como la hoja de anadir. */
    static void view(View root) {
        if (english(root.getContext())) walk(root);
    }

    static void watch(final Activity a) {
        if (!english(a)) return;
        final View root = a.getWindow().getDecorView();
        final Context app = a.getApplicationContext();
        walk(root);
        root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            public void onGlobalLayout() { if (english(app)) walk(root); }
        });
    }
}

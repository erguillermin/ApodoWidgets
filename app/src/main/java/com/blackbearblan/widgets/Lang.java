package com.blackbearblan.widgets;

import android.app.Activity;
import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.Locale;

/** Traduce al ingles las pantallas de la app. */
public final class Lang {
    private static final String[][] WORDS = {
        {"Alarma, d\u00edas y cron\u00f3metro", "Alarm, days and stopwatch"},
        {"Casillas con todos los datos del tiempo", "Tiles with all the weather details"},
        {"Alarmas, cron\u00f3metro y opacidad", "Alarms, stopwatch and opacity"},
        {"Tiempo y accesos en tarjetas", "Weather and shortcuts on cards"},
        {"El panel de tarjetas en pequeño", "The card panel, smaller"},
        {"Curva de temperatura y batería", "Temperature curve and battery"},
        {"Termómetro con máxima y mínima", "Thermometer with high and low"},
        {"Tus correos con fondo transparente", "Your mail on a transparent background"},
        {"El tiempo por horas", "Weather hour by hour"},
        {"Nivel y estado de la batería", "Battery level and status"},
        {"Tus últimos correos", "Your latest mail"},
        {"activado", "enabled"},
        {"\nCuenta: ", "\nAccount: "},
        {"todas", "all"},
        {"\nCorreos recogidos: ", "\nMail collected: "},
        {"Fondo de la aplicación", "App background"},
        {"Opacidad del borde", "Border opacity"},
        {"Foto guardada", "Photo saved"},
        {"No se pudo cargar esa imagen", "Could not load that image"},
        {"Volver", "Back"},
        {"Cerrar", "Close"},
        {"sin activar", "not enabled"},
        {"Si el permiso sale en gris: abre los permisos de la app, menu de tres puntos, Permitir ajustes restringidos.", "If the permission is greyed out: open the app permissions, three-dot menu, Allow restricted settings."},
        {"Escribe tu correo y la contraseña de 16 letras", "Type your email and the 16-letter password"},
        {"Este teléfono no permite guardar la contraseña", "This phone cannot store the password"},
        {"Conectando...", "Connecting..."},
        {"Tu liga, su progreso y tu equipo", "Your league, its progress and your team"},
        {"Horarios para llegar a tu destino", "Times to reach your destination"},
        {"Al tocarlo corre hasta tu alarma", "Tap it and it runs to your alarm"},
        {"Tu perfil en una tarjeta", "Your profile on a card"},
        {"Cambia entre sol y noche", "Switches between day and night"},
        {"Noticias con imagen, del medio que elijas", "News with pictures from the source you choose"},
        {"Titulares apilados", "Stacked headlines"},
        {"Correo, mensajes y noticias", "Mail, messages and news"},
        {"Tu agenda", "Your agenda"},
        {"Perfil con pestañas", "Profile with tabs"},
        {"Barra lateral con accesos", "Side bar with shortcuts"},
        {"Toca y el punto avanza", "Tap and the dot moves on"},
        {"Curva y previsión de 3 días", "Curve and 3-day forecast"},
        {"Desliza por las horas", "Swipe through the hours"},
        {"Toca y avanza, con información", "Tap to move on, with details"},
        {"Desliza para ver tus correos", "Swipe to see your mail"},
        {"Paisaje que cambia con el tiempo", "Landscape that follows the weather"},
        {"Mapa oscuro con tu posición", "Dark map with your position"},
        {"Titulares del New York Times", "New York Times headlines"},
        {"Disco que gira con tu música", "A disc that spins with your music"},
        {"Carátula grande y controles", "Large cover and controls"},
        {"Letra al ritmo y vinilo que gira", "Lyrics in time and a spinning vinyl"},
        {"Desliza por los días y sus recordatorios", "Swipe through days and reminders"},
        {"Tu zona y dos ciudades del mundo", "Your area and two world cities"},
        {"Máx 21° · Mín 11°", "High 21° · Low 11°"},
        {"Toca la tarjeta para pasar a la siguiente noticia", "Tap the card for the next story"},
        {"Añádelo desde el menú de widgets", "Add it from the widget menu"},
        {"Perfil", "Profile"},
        {"Elegir medio de noticias", "Choose news source"},
        {"Ciudades, colores y transparencia", "Cities, colours and transparency"},
        {"Elegir esfera y color", "Choose dial and colour"},
        {"Elegir deporte, liga, equipo y colores", "Choose sport, league, team and colours"},
        {"Instalar ", "Install "},
        {"Jueves 31", "Thursday 31"},
        {"Viernes 1", "Friday 1"},
        {"Sábado 2", "Saturday 2"},
        {"Automático", "Automatic"},
        {"Datos y escudos: ESPN. Fotos: ESPN, TheSportsDB y Wikipedia. Uso personal.", "Data and crests: ESPN. Photos: ESPN, TheSportsDB and Wikipedia. Personal use."},
        {"Cargando ligas…", "Loading leagues…"},
        {"Cargando equipos…", "Loading teams…"},
        {"No encuentro equipos en esta competición", "No teams found in this competition"},
        {"Equipo", "Team"},
        {"Guardado", "Saved"},
        {"Elige tu equipo", "Choose your team"},
        {"Fútbol americano", "American football"},
        {"Béisbol", "Baseball"},
        {"Baloncesto", "Basketball"},
        {"Liga de Portugal", "Portuguese league"},
        {"Liga de Colombia", "Colombian league"},
        {"Liga de Turquía", "Turkish league"},
        {"Liga de Arabia Saudí", "Saudi league"},
        {"España", "Spain"},
        {"Tecnología", "Technology"},
        {"Cine y series", "Film and TV"},
        {"Buscando…", "Searching…"},
        {"No lo encuentro. Prueba con la calle, el número y la ciudad.", "Not found. Try the street, number and city."},
        {"Permite la ubicación para ver el mapa", "Allow location to see the map"},
        {"Activa la ubicación del teléfono", "Turn on the phone location"},
        {"No se puede abrir en este teléfono", "Cannot be opened on this phone"},
        {"Última a las ", "Last at "},
        {" · cápsula grande", " · large capsule"},
        {"Ciudad ", "City "},
        {"Poner", "Set"},
        {"Cancelar", "Cancel"},
        {"O mueve la barra para cualquier otro color", "Or move the slider for any other colour"},
        {"Título de la canción", "Song title"},
        {"Artista", "Artist"},
        {"Neón", "Neon"},
        {"Cinta de horas", "Hour strip"},
        {"Velocímetro", "Speedometer"},
        {"Negro mate", "Matte black"},
        {"Verde", "Green"},
        {"Reloj neón", "Neon clock"},
        {"Escribe de dónde sales", "Type where you start from"},
        {"Escribe tu destino", "Type your destination"},
        {"Quitar la ruta guardada de ", "Remove the saved route of "},
        {"Datos de transporte: Transitous y sus fuentes", "Transport data: Transitous and its sources"},
        {"Mapa © colaboradores de OpenStreetMap", "Map © OpenStreetMap contributors"},
        {"Mi ubicación", "My location"},
        {"Mi ubicación (", "My location ("},
        {"Escribe al menos tres letras.", "Type at least three letters."},
        {"No hay conexión con el buscador. Prueba otra vez.", "No connection to the search. Try again."},
        {"No encuentro ese sitio. Añade la ciudad.", "Place not found. Add the city."},
        {"Elige de dónde sales", "Choose where you start from"},
        {"Elige a dónde vas", "Choose where you are going"},
        {"Salida: ", "From: "},
        {"Escribe ", "Type "},
        {"de dónde sales", "where you start from"},
        {"tu destino", "your destination"},
        {" (al menos tres letras).", " (at least three letters)."},
        {"Buscando horarios…", "Looking up times…"},
        {"No se pudo consultar. Prueba dentro de un momento.", "Could not check. Try again in a moment."},
        {"No hay horarios de ", "There are no times for "},
        {" para este viaje. En algunas zonas no existen datos públicos.", " for this trip. Some areas have no public data."},
        {"Ruta añadida al widget", "Route added to the widget"},
        {"Widgets actualizados para ", "Widgets updated for "},
        {"Noticias de ", "News from "},
        {"Buscando las noticias de ", "Looking for news from "},
        {"No he podido leer ", "Could not read "},
        {". Revisa internet o prueba con otra dirección", ". Check your internet or try another address"},
        {"Correos recogidos: ", "Mail collected: "},
        {"Permiso: ", "Permission: "},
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
        {"\u2605 Hazte Pro", "\u2605 Go Pro"},
        {"\u2713  Todos los widgets", "\u2713  All widgets"},
        {"\u2713  Cambia fondos y colores", "\u2713  Change backgrounds and colours"},
        {"\u2713  Todas las funciones", "\u2713  All features"},
        {"\u2713  Un solo pago, para siempre", "\u2713  Pay once, keep it forever"},
        {"Desbloquear Pro \u00b7 Muy pronto", "Unlock Pro \u00b7 Coming soon"},
        {"Muy pronto", "Coming soon"},
        {"Probar Pro (prueba)", "Try Pro (test)"},
        {"Volver a gratis (prueba)", "Back to free (test)"},
        {"Disponible en Pro", "Available in Pro"},
        {"\uD83D\uDD12 Ajustes bloqueados. C\u00e1mbiate a Pro", "\uD83D\uDD12 Settings locked. Upgrade to Pro"},
        {"\u2713 Pro activado", "\u2713 Pro unlocked"},
        {"\u00bfTienes un c\u00f3digo?", "Got a code?"},
        {"C\u00f3digo", "Code"},
        {"Introduce tu c\u00f3digo", "Enter your code"},
        {"Activar", "Activate"},
        {"Pro activado", "Pro unlocked"},
        {"C\u00f3digo no v\u00e1lido", "Invalid code"},
        {"Widget Pro", "Pro widget"},
        {"Toca para desbloquear", "Tap to unlock"},
        {"\uD83D\uDD12 Desbloquear Pro", "\uD83D\uDD12 Unlock Pro"},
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
        {"Ampliar, fondo, texto y n\u00fameros", "Expand, background, text and numbers"},
        {"Ver en el tel\u00e9fono", "Preview on phone"},
        {"Clima tarjeta", "Weather card"},
        {"Clima en pila", "Stacked weather"},
        {"Clima 3 paneles", "3-panel weather"},
        {"Clima un panel", "1-panel weather"},
        {"Clima por horas", "Hourly weather"},
        {"Tus noticias", "Your news"},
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
        {"Permiso: sin activar", "Permission: not enabled"},
        {"Permiso: ", "Permission: "},
        {"Instalar ", "Install "},
        {"Quitar la ruta guardada de ", "Remove the saved route of "},
        {"Mi ubicaci\u00f3n (", "My location ("},
        {"Salida: ", "From: "},
        {"\u00daltima a las ", "Last at "},
    };

    private static boolean inEnglish;

    static void prepare(Context c) { inEnglish = english(c); }

    static String enter() { return inEnglish ? "Enter" : "Entrar"; }

    public static String choice(Context c) { return c.getSharedPreferences("idioma", 0).getString("v", ""); }

    public static boolean english(Context c) {
        String v = choice(c);
        return v.isEmpty() ? !Locale.getDefault().getLanguage().equals("es") : v.equals("en");
    }

    /** Busqueda exacta, para los textos que se montan fuera de las pantallas. */
    static String word(String s) {
        for (String[] w : WORDS) if (w[0].equals(s)) return w[1];
        return null;
    }

    /** Para los avisos emergentes, que no son parte de la pantalla: idioma elegido en la app. */
    public static String t(String es) {
        if (WidgetApp.context == null || !english(WidgetApp.context)) return es;
        String s = word(es);
        if (s == null) s = T.known(es);
        return s == null ? es : s;
    }

    private static String translate(String s) {
        String number = s.matches("^\\d\\. .*") ? s.substring(0, 3) : "";
        for (String[] w : WORDS) {
            if (w[0].equals(s)) return w[1];
            if (!number.isEmpty() && w[0].equals(s.substring(3))) return number + w[1];
        }
        for (String[] w : STARTS) if (s.startsWith(w[0])) return w[1] + s.substring(w[0].length());
        return T.known(s);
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

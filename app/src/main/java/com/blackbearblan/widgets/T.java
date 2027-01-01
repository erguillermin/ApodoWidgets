package com.blackbearblan.widgets;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Textos de los widgets en el idioma del sistema: espanol, y para cualquier otro, ingles. */
public final class T {
    private static final Map<String, String> EN = new HashMap<String, String>();

    static String known(String es) { return EN.get(es); }

    public static boolean en() {
        return !Locale.getDefault().getLanguage().equals("es");
    }

    /** Codigo de idioma para los servicios de internet. */
    public static String lang() { return en() ? "en" : "es"; }

    public static String t(String es) {
        if (!en()) return es;
        String s = EN.get(es);
        return s == null ? es : s;
    }

    /** Para fechas y numeros. */
    public static Locale locale() {
        if (!en()) return new Locale("es", "ES");
        Locale system = Locale.getDefault();
        return system.getLanguage().equals("es") ? Locale.UK : system.getLanguage().equals("en") ? system : Locale.UK;
    }

    private static void part0() {
        EN.put("Menú Widgets", "Widget Menu");
        EN.put("Despejado", "Clear");
        EN.put("Nubes", "Clouds");
        EN.put("Niebla", "Fog");
        EN.put("Lluvia", "Rain");
        EN.put("Nieve", "Snow");
        EN.put("Chubascos", "Showers");
        EN.put("Tormenta", "Storm");
        EN.put("Elige ubicación", "Choose location");
        EN.put("Mi ubicación", "My location");
        EN.put("Cargando ", "Loading ");
        EN.put("Tu nombre", "Your name");
        EN.put("Toca para editar", "Tap to edit");
        EN.put("Hoy", "Today");
        EN.put("Próximos días", "Next days");
        EN.put("Temperatura", "Temperature");
        EN.put("Temperatura ", "Temperature ");
        EN.put("Máx ", "High ");
        EN.put("Mín ", "Low ");
        EN.put("Máx", "High");
        EN.put("Mín", "Low");
        EN.put("Buena", "Good");
        EN.put("Aceptable", "Fair");
        EN.put("Moderada", "Moderate");
        EN.put("Mala", "Poor");
        EN.put("Muy mala", "Very poor");
        EN.put("Extremadamente mala", "Extremely poor");
        EN.put("Pésima", "Hazardous");
        EN.put("Calidad del aire: sin datos", "Air quality: no data");
        EN.put("Calidad del aire · ", "Air quality · ");
        EN.put("Ozono", "Ozone");
        EN.put("Mayor a menor · Max ", "High to low · Max ");
        EN.put("Actualizado", "Updated");
        EN.put("Actualizado ", "Updated ");
        EN.put("Rango ", "Range ");
        EN.put("Cargando las horas...", "Loading the hours...");
        EN.put("Toca para ver las horas", "Tap to see the hours");
        EN.put("Toca para cerrar", "Tap to close");
        EN.put("Sin datos todavía", "No data yet");
        EN.put("° · Mín ", "° · Low ");
        EN.put("Temp. mínima", "Min. temp.");
        EN.put(" · toca para reintentar", " · tap to retry");
        EN.put("Poco nuboso", "Partly cloudy");
        EN.put("Nublado", "Cloudy");
        EN.put("Llovizna", "Drizzle");
        EN.put("DÍA", "DAY");
        EN.put("NOCHE", "NIGHT");
        EN.put("Sol / Día · Toca para alternar", "Sun / Day · Tap to switch");
        EN.put("Noche · Toca para alternar", "Night · Tap to switch");
        EN.put("Elige tu equipo", "Choose your team");
        EN.put("Esta competición no tiene clasificación", "This competition has no table");
        EN.put("Cargando… si no aparece, toca una pestaña", "Loading… if nothing shows, tap a tab");
        EN.put("Toca aquí y elige tu equipo", "Tap here to choose your team");
        EN.put("Todo", "All");
        EN.put("Liga", "League");
        EN.put("Progreso", "Progress");
        EN.put("Mi equipo", "My team");
        EN.put("Máximos goleadores", "Top scorers");
        EN.put(" gol", " goal");
        EN.put(" goles", " goals");
        EN.put("(Sin título)", "(No title)");
        EN.put("Todo el día", "All day");
        EN.put("Toca ··· y permite", "Tap ··· and allow");
        EN.put("ver tu calendario", "access to your calendar");
        EN.put("Nada para este día", "Nothing on this day");
        EN.put(" más", " more");
        EN.put("días con recordatorios", "days with reminders");
        EN.put("Actualizar", "Refresh");
        EN.put("TAMBIÉN EN ", "ALSO IN ");
        EN.put("Despejado · amplitud térmica", "Clear · temperature range");
        EN.put("Tiempo · ", "Weather · ");
        EN.put("°  ·  Máx ", "°  ·  High ");
        EN.put("Cargando", "Charging");
        EN.put("En uso", "In use");
        EN.put("%.1f°C · nivel actual", "%.1f°C · current level");
        EN.put("Nivel actual", "Current level");
        EN.put("Recibido a las ", "Received at ");
        EN.put("Recibido el ", "Received on ");
        EN.put("Nuevo", "New");
        EN.put("Recibido", "Received");
        EN.put("Todos", "All");
        EN.put("No hay correos este día", "No mail on this day");
        EN.put("Cargando tu bandeja...", "Loading your inbox...");
        EN.put("Toca los ajustes, abajo a la derecha, para conectar tu bandeja", "Tap settings, bottom right, to connect your inbox");
        EN.put("Todas las cuentas  ▾", "All accounts  ▾");
        EN.put("Toca Ajustes para configurar. Los correos nuevos aparecerán aquí", "Tap Settings to set up. New mail will show here");
        EN.put("No encuentro la app de Gmail", "Gmail app not found");
        EN.put("Cargando · Toca para refrescar", "Charging · Tap to refresh");
        EN.put("Carga completa · Toca para refrescar", "Fully charged · Tap to refresh");
        EN.put("En bateria · Toca para refrescar", "On battery · Tap to refresh");
        EN.put("Los correos nuevos aparecerán aquí. Toca para configurar.", "New mail will show here. Tap to set up.");
        EN.put("Actualizando · ", "Updating · ");
        EN.put(" · Prox. h: ", " · Next h: ");
        EN.put("Viento ", "Wind ");
        EN.put(" · Toca (", " · Tap (");
        EN.put("CARGANDO\nEL TIEMPO", "LOADING\nWEATHER");
        EN.put("ELIGE TU\nCIUDAD", "CHOOSE\nYOUR CITY");
        EN.put("SIN UBICACIÓN", "NO LOCATION");
        EN.put("Máxima de hoy ", "Today's high ");
        EN.put("de la noche", "of the night");
        EN.put("del día", "of the day");
        EN.put("NOCHE\nDESPEJADA", "CLEAR\nNIGHT");
        EN.put("CIELO\nDESPEJADO", "CLEAR\nSKY");
        EN.put("ALGO\nNUBLADO", "PARTLY\nCLOUDY");
        EN.put("MUY\nNUBLADO", "VERY\nCLOUDY");
        EN.put("HAY\nNIEBLA", "FOGGY\nSKY");
        EN.put("CAE\nLLOVIZNA", "LIGHT\nDRIZZLE");
        EN.put("ESTÁ\nLLOVIENDO", "IT IS\nRAINING");
        EN.put("ESTÁ\nNEVANDO", "IT IS\nSNOWING");
        EN.put("HAY\nTORMENTA", "THUNDER\nSTORM");
        EN.put("HAY\nGRANIZO", "IT IS\nHAILING");
        EN.put("VIENTO\nHURACANADO", "GALE FORCE\nWIND");
        EN.put("LLUVIA\nHELADA", "FREEZING\nRAIN");
        EN.put("Sin datos", "No data");
        EN.put("Descargando las calles…", "Downloading streets…");
        EN.put("Sigue ", "Follow ");
        EN.put("tu ruta.", "your route.");
        EN.put("Toca «En directo» para ver dónde estás.", "Tap “Live” to see where you are.");
        EN.put("El mapa se moverá contigo.", "The map will move with you.");
        EN.put("Tu posición, sobre el mapa.", "Your position on the map.");
        EN.put("Estás en ", "You are in ");
        EN.put("El mapa se mueve contigo.", "The map moves with you.");
        EN.put("Posición de ahora mismo.", "Position right now.");
        EN.put("Posición de hace ", "Position from ");
        EN.put(" min.", " min ago.");
        EN.put("Vas a ", "Heading to ");
        EN.put("EN DIRECTO", "LIVE");
        EN.put("hasta llegar", "to arrive");
        EN.put("hasta repostar", "to refuel");
        EN.put("VELOCIDAD: ", "SPEED: ");
        EN.put("Sin posición todavía", "No position yet");
        EN.put("Destino · a ", "Destination · in ");
        EN.put("Buscando gasolineras…", "Looking for fuel stations…");
        EN.put("Gasolinera", "Fuel station");
        EN.put("Mapa en directo", "Live map");
        EN.put("Toca para parar", "Tap to stop");
        EN.put("Destino", "Destination");
        EN.put("Sin conexión a internet.", "No internet connection.");
        EN.put("La conexión va muy lenta.", "The connection is very slow.");
        EN.put("No se bajan las calles (", "Streets could not be downloaded (");
        EN.put("Tu ciudad", "Your city");
        EN.put("Temperatura de las próximas 24 horas", "Temperature for the next 24 hours");
        EN.put("Sin datos. Toca para elegir ciudad", "No data. Tap to choose a city");
        EN.put(" día", " day");
        EN.put(" días", " days");
        EN.put("para fin de mes", "to month end");
        EN.put("Toca para permitir", "Tap to allow");
        EN.put("Ver los correos nuevos", "See new mail");
        EN.put("Sin correos nuevos", "No new mail");
        EN.put("Permisos", "Permissions");
        EN.put("de la app", "of the app");
        EN.put("Revisar", "Check");
        EN.put("LLAMADA PERDIDA", "MISSED CALL");
    }

    private static void part1() {
        EN.put("Ninguna", "None");
        EN.put("Registro de llamadas", "Call log");
        EN.put("Sin perdidas", "No missed calls");
        EN.put("Batería cargando", "Battery charging");
        EN.put("Batería", "Battery");
        EN.put("Almacenamiento", "Storage");
        EN.put("Liberar espacio", "Free up space");
        EN.put("¿Algo más?", "Anything else?");
        EN.put("Ahora", "Now");
        EN.put("° y máx ", "° and high ");
        EN.put("° en 24 horas", "° in 24 hours");
        EN.put("Igual que ahora", "Same as now");
        EN.put(" que ahora", " than now");
        EN.put("más", "more");
        EN.put("Sin datos. Toca para actualizar", "No data. Tap to refresh");
        EN.put("Soleado", "Sunny");
        EN.put("Algo nublado", "Partly cloudy");
        EN.put("Viento", "Wind");
        EN.put("Visibilidad", "Visibility");
        EN.put("Calidad aire", "Air quality");
        EN.put("Humedad", "Humidity");
        EN.put("Sin ubicación", "No location");
        EN.put("Toca para elegirla", "Tap to choose it");
        EN.put("Sídney", "Sydney");
        EN.put("Tu música", "Your music");
        EN.put("Toca para empezar", "Tap to start");
        EN.put("Toca play para empezar", "Press play to start");
        EN.put("Estoy escuchando música", "I'm listening to music");
        EN.put("Compartir", "Share");
        EN.put("Portada", "Home");
        EN.put("Mundo", "World");
        EN.put("Tecnología", "Technology");
        EN.put("Cargando noticias", "Loading news");
        EN.put("Si no aparecen, revisa internet y toca el botón de actualizar.", "If nothing shows, check your internet and tap refresh.");
        EN.put("Batería: ", "Battery: ");
        EN.put("Cargando ahora", "Charging now");
        EN.put("Con batería", "On battery");
        EN.put("Actual: ", "Now: ");
        EN.put("Hoy — Máx: ", "Today — High: ");
        EN.put("  ·  Mín: ", "  ·  Low: ");
        EN.put("°  ·  Mín: ", "°  ·  Low: ");
        EN.put("%.1f°C · batería", "%.1f°C · battery");
        EN.put("Nivel de batería", "Battery level");
        EN.put("Sens. ", "Feels ");
        EN.put("Toca para actualizar", "Tap to refresh");
        EN.put("Toca para reintentar", "Tap to retry");
        EN.put("Gmail · Últimos 3 correos", "Gmail · Last 3 emails");
        EN.put("1. Sin sincronizar — Conecta fuente local\n2. Correo #2 — Pendiente\n3. Correo #3 — Pendiente", "1. Not synced — Connect local source\n2. Email #2 — Pending\n3. Email #3 — Pending");
        EN.put("Hoy · Máx: --°  ·  Mín: --°\nEstado: Sin proveedor meteorológico en APK", "Today · High: --°  ·  Low: --°\nStatus: No weather provider");
        EN.put("Estado del sistema", "System status");
        EN.put("Batería: consulta rápida activa\nTiempo en pantalla: no expuesto por API de widget sin permisos especiales", "Battery: quick check on\nScreen time: needs special permissions");
        EN.put("Neón", "Neon");
        EN.put("Cinta de horas", "Hour tape");
        EN.put("Velocímetro", "Speedometer");
        EN.put("Deportiva", "Sport");
        EN.put("Negro mate", "Matte black");
        EN.put("Naranja", "Orange");
        EN.put("Turquesa", "Turquoise");
        EN.put("Rosa", "Pink");
        EN.put("Azul", "Blue");
        EN.put("Violeta", "Violet");
        EN.put("Verde", "Green");
        EN.put("Amarillo", "Yellow");
        EN.put("Rojo", "Red");
        EN.put("SIN ALARMA", "NO ALARM");
        EN.put("Coche", "Car");
        EN.put("Autobús", "Bus");
        EN.put("Tren", "Train");
        EN.put("Añadir ruta", "Add route");
        EN.put("Línea", "Line");
        EN.put(" desde ", " from ");
        EN.put(" transbordo", " change");
        EN.put(" transbordos", " changes");
        EN.put(" km\nSin contar el tráfico", " km\nTraffic not included");
        EN.put("No hay publicaciones visibles", "No visible posts");
        EN.put("No se pudo actualizar. Toca el icono para reintentar", "Could not refresh. Tap the icon to retry");
        EN.put("Sin conexión. Toca para reintentar", "No connection. Tap to retry");
        EN.put("Toca aquí para conectar tu correo", "Tap here to connect your mail");
        EN.put("Tu bandeja está vacía", "Your inbox is empty");
        EN.put("Cargando tu bandeja…", "Loading your inbox…");
        EN.put("Actual: --°C", "Now: --°C");
        EN.put("Cargando…", "Loading…");
        EN.put(" (sin actualizar)", " (not updated)");
        EN.put("Abre la app Rail Widget y escribe tu usuario de Behance", "Open the app and type your Behance username");
        EN.put("Inicio", "Home");
        EN.put("Toca un icono", "Tap an icon");
        EN.put("No se pudo leer el texto. Pulsa «Abrir web».", "Could not read the text. Tap “Open web”.");
        EN.put("Sin tareas para hoy", "No tasks today");
        EN.put("HOY · ", "TODAY · ");
        EN.put("Tus noticias - Toca para cargar", "Your news - Tap to load");
        EN.put("TUS NOTICIAS", "YOUR NEWS");
        EN.put("--° · Actualizando", "--° · Updating");
        EN.put("Gradiente de día · Toca para alternar modo", "Day gradient · Tap to switch mode");
        EN.put("Gradiente de noche · Toca para alternar modo", "Night gradient · Tap to switch mode");
        EN.put("Mañana", "Tomorrow");
        EN.put("Pasado", "Day after");
        EN.put("Mín 1°  Máx 14°", "Low 1°  High 14°");
        EN.put("°  Máx ", "°  High ");
        EN.put("Día ", "Day ");
        EN.put("Sin remitente", "No sender");
        EN.put("(sin asunto)", "(no subject)");
        EN.put("Google no acepta el correo o la contraseña de aplicación", "Google rejected the address or the app password");
        EN.put("No se ha podido conectar. Revisa internet", "Could not connect. Check your internet");
    }

    static {
        part0();
        part1();
    }
}

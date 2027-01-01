package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetProviderInfo;

import java.util.ArrayList;
import java.util.List;

/** Guia: que hace cada widget y como se usa. */
final class Guia {
    // terminacion de la clase, que es, como funciona, y lo mismo en ingles
    private static final String[][] TEXT = {
        {".MapaWidget", "Un mapa oscuro con tu posición y la gasolinera más cercana.", "Toca «En directo» para que el mapa se mueva contigo. Puedes poner un destino, abrir la zona en Mapas o ir a la gasolinera.", "A dark map with your position and the nearest fuel station.", "Tap “Live” so the map moves with you. You can set a destination, open the area in Maps or go to the fuel station."},
        {".HoyWidget", "El tiempo de hoy sobre un paisaje que cambia con el tiempo que haga, de día y de noche.", "Muestra temperatura mínima, presión, viento, calidad del aire y la máxima. La ubicación se elige en Permisos y ubicación.", "Today's weather over a landscape that follows the conditions, day and night.", "Shows low temperature, pressure, wind, air quality and the high. Choose the place in Permissions and location."},
        {".NoticiasWidget", "Titulares del New York Times (en inglés).", "Elige Portada, Mundo o Tecnología. Con Anterior y Siguiente pasas de noticia; Actualizar descarga las nuevas y Abrir noticia la lee en el navegador.", "Headlines from The New York Times.", "Pick Home, World or Technology. Previous and Next move between stories; Refresh downloads new ones and Open story reads it in the browser."},
        {".MedidorWidget", "Un medidor de temperatura para las próximas 24 horas.", "Desliza por las horas o toca una para ver su temperatura y cómo cambia respecto a ahora.", "A temperature gauge for the next 24 hours.", "Slide through the hours or tap one to see its temperature and how it compares with now."},
        {".MedidorClasicoWidget", "El medidor clásico, con información del teléfono.", "Cada toque avanza una hora. El botón Información muestra batería, almacenamiento, llamadas y correo.", "The classic gauge, with phone information.", "Each tap moves one hour forward. The Information button shows battery, storage, calls and mail."},
        {".DiasWidget", "Un calendario que se desliza por los días con sus recordatorios.", "Tócalo y arrastra con el dedo para avanzar o retroceder. El botón «Hoy» vuelve solo al día actual. Los tres puntos abren los ajustes.", "A calendar you slide through day by day, with your reminders.", "Tap it and drag to move forward or back. The “Today” button glides back to the current day by itself. The three dots open the settings."},
        {".rw.Rail", "Barra con pestañas: Gmail, tiempo, X y Behance.", "Toca un icono para cambiar de pestaña. Para el correo hay que conectar Gmail en sus ajustes.", "A side rail with tabs: Gmail, weather, X and Behance.", "Tap an icon to switch tabs. To see mail, connect Gmail in its settings."},
        {".MusicaWidget", "Un disco que gira con la música que estás escuchando.", "Controla el reproductor que tengas abierto. Necesita el permiso de avisos para ver la canción.", "A disc that spins with the music you are playing.", "It controls whatever player you have open. It needs notification access to see the song."},
        {".TarjetaWidget", "Carátula grande con controles de reproducción.", "Reproducir, pausar y pasar de canción. En sus ajustes cambias fondo, letras y sombra.", "A large cover with playback controls.", "Play, pause and skip. Its settings change the background, text colour and shadow."},
        {".MundoWidget", "El tiempo de tu zona y de dos ciudades del mundo.", "En sus ajustes eliges las ciudades, los colores y la transparencia.", "Weather for your area and two cities around the world.", "Choose the cities, colours and transparency in its settings."},
        {".CorreoWidget", "Agenda semanal de tu correo.", "Toca un día para ver los correos de esa fecha y desliza la lista. Se conecta en Configurar Gmail.", "A weekly planner for your mail.", "Tap a day to see its mail and scroll the list. Connect it in Set up Gmail."},
        {".RelojWidget", "Reloj de neón con varias esferas y colores.", "Al tocarlo las agujas corren hasta tu próxima alarma. La esfera y el color se eligen en sus ajustes.", "A neon clock with several faces and colours.", "Tap it and the hands run to your next alarm. Pick the face and colour in its settings."},
        {".RutaWidget", "Horarios para llegar a tu destino.", "Añade una ruta en coche, autobús, metro o tren y verás cuándo sale y cuánto tarda.", "Times to get to your destination.", "Add a route by car, bus, metro or train to see when it leaves and how long it takes."},
        {".ResultadosWidget", "Resultados, clasificación y goleadores de tu liga.", "Elige deporte, liga y equipo en sus ajustes. Las pestañas cambian entre Liga, Tabla, Progreso y Mi equipo.", "Results, standings and top scorers for your league.", "Choose sport, league and team in its settings. The tabs switch between League, Table, Progress and My team."},
        {".PagosWidget", "Tus tarjetas de pago en cristal semitransparente.", "A\u00f1ade tarjetas con sus 4 \u00faltimos n\u00fameros. Al tocarlo se abre a pantalla completa, donde pasas de tarjeta deslizando y en Gestionar est\u00e1n los ajustes. Solo es un dibujo: no sirve para pagar.", "Your payment cards as see-through glass.", "Add cards with their last 4 digits. Tap it to open full screen and swipe between cards; settings are under Manage. It is only a picture: you cannot pay with it."},
        {".TarjetaFotoWidget", "Haces una foto y sale tu tarjeta de cristal.", "Haz una foto a tu tarjeta o el\u00edgela de la galer\u00eda: se leen el tipo y los 4 \u00faltimos n\u00fameros, los revisas y guardas. La app no guarda la foto. Solo es un dibujo: no sirve para pagar.", "Take a photo and get your glass card.", "Take a photo of your card or pick one: the type and last 4 digits are read, you check them and save. The app does not keep the photo. It is only a picture: you cannot pay with it."},
        {".DetallesWidget", "Casillas con sensaci\u00f3n, viento, humedad, presi\u00f3n y aire.", "El bot\u00f3n de informaci\u00f3n abre el resumen del d\u00eda por partes y por horas. La ciudad se elige en Permisos y ubicaci\u00f3n.", "Tiles with feels like, wind, humidity, pressure and air.", "The info button opens the day summary by parts and by hours. Choose the city in Permissions and location."},
        {".CasaWidget", "Tus habitaciones, con su luz.", "Las pesta\u00f1as cambian de habitaci\u00f3n y la foto abre la pantalla grande. En sus tres puntos pones tus fotos y los enlaces de tus rutinas.", "Your rooms and their light.", "The tabs switch rooms and the photo opens the big screen. Its three dots hold your photos and routine links."},
        {".ClimaWidget", "Icono de cristal en movimiento, temperatura y una ventana con los pr\u00f3ximos 7 d\u00edas.", "Toca \u00abHoy\u00bb para abrir la ventana y desliza los d\u00edas con el dedo. En los ajustes eliges Widget A (la ventana encoge) o B (puerta corredera) y la transparencia.", "A moving glass icon, temperature and a window with the next 7 days.", "Tap Today to open the window and swipe the days. In settings choose Widget A (shrinking window) or B (sliding door) and transparency."},
        {".CieloWidget", "El tiempo de ahora con iconos en 3D que se mueven.", "Se mueve mientras la pantalla est\u00e1 encendida (deja un aviso fijo). Si se para, toca el dibujo. El bot\u00f3n de arriba a la derecha cambia el fondo y el movimiento.", "The weather now with moving 3D icons.", "It moves while the screen is on (with a notification). If it stops, tap the picture. The top-right button changes the background and motion."},
        {".BuzonWidget", "Tus correos en tarjetas, con el tiempo, el teléfono y las fotos a mano.", "Desliza para ver los correos. Toca tu foto para cambiarla, el color y la opacidad. El icono de la nube abre el tiempo y la flecha vuelve.", "Your mail as cards, with weather, phone and photos at hand.", "Scroll through your mail. Tap your photo to change it, the colour and opacity. The cloud icon opens the weather and the arrow goes back."},
        {".AgendaWidget", "Calendario del mes, tus SMS y modo d\u00eda o noche.", "Abajo salen tus mensajes. Toca un d\u00eda para ver solo los de ese d\u00eda y el nombre del mes para abrir tu calendario. El bot\u00f3n del globo abre tus SMS. El interruptor cambia los colores. Da permiso de calendario, SMS y contactos.", "Month calendar, your texts and day or night mode.", "Your texts are listed below. Tap a day to see only that day and the month name to open your calendar. The bubble button opens your texts. The switch changes the colours. Allow calendar, SMS and contacts."},
        {".AlarmaWidget", "Alarma, d\u00edas con alarma y cron\u00f3metro.", "El bot\u00f3n abre la pantalla completa para poner la hora y los d\u00edas, usar el cron\u00f3metro y cambiar la opacidad. Permite las notificaciones y pru\u00e9bala antes de fiarte de ella.", "Alarm, alarm days and stopwatch.", "The button opens the full screen to set the time and days, use the stopwatch and change the opacity. Allow notifications and test it before you rely on it."},
        {".KaraokeWidget", "Carátula con la letra y un vinilo que gira.", "Las palabras se iluminan mientras suena. El botón de arriba de la carátula pausa. Al tocar el widget se abre el tocadiscos a pantalla completa con la foto del artista. La letra y la foto necesitan internet.", "Cover with lyrics and a spinning vinyl.", "Words light up while the song plays. The button at the top of the cover pauses. Tapping the widget opens a full screen turntable with the artist photo. Lyrics and photo need internet."},
        {".VinilWidget", "Reproductor de vinilo para cualquier app de música.", "Muestra carátula, tiempo y volumen. Al tocar la carátula se ve el disco girando fuera de su funda. El corazón guarda la canción, las tres rayas muestran la letra y la X sale.", "A vinyl player for any music app.", "Shows cover, time and volume. Tap the cover to see the record spinning out of its sleeve. The heart saves the song, the three lines show the lyrics and the X leaves."},
        {".BibliotecaWidget", "Tu biblioteca de música con un mini reproductor.", "Toca el mini reproductor o una portada y se abre a pantalla completa, con letra, velocidad, temporizador y salida de sonido.", "Your music library with a mini player.", "Tap the mini player or a cover to open it full screen, with lyrics, speed, sleep timer and audio output."},
        {".Spinoff2CalendarWidget", "Calendario del mes.", "Las flechas cambian de mes y «Hoy» vuelve al mes actual.", "A month calendar.", "The arrows change month and “Today” returns to the current one."},
        {".Spinoff2AgendaWidget", "Las tareas y citas de hoy.", "Muestra lo que tienes para el día.", "Today's tasks and events.", "Shows what you have for the day."},
        {".Spinoff2HubWidget", "Panel de noticias con lector.", "Toca la tarjeta para leer la noticia dentro del widget; Siguiente pasa a otra y Abrir web la abre en el navegador.", "A news panel with a reader.", "Tap the card to read the story inside the widget; Next moves on and Open web opens the browser."},
        {".Spinoff2PilaWidget", "Titulares en tarjetas apiladas.", "Toca para pasar a la siguiente noticia.", "Headlines in stacked cards.", "Tap to move to the next story."},
        {".Spinoff2SkyWidget", "El cielo de ahora, de día o de noche.", "Cada toque alterna entre automático, día y noche.", "The sky right now, day or night.", "Each tap switches between auto, day and night."},
        {".Spinoff2Widget", "Titulares destacados.", "Toca el titular para abrir la noticia.", "Featured headlines.", "Tap a headline to open the story."},
        {".EspinofPortadaRealWidget", "Noticia en portada, con foto grande.", "Elige el medio en sus ajustes. Actualizar descarga las últimas.", "A cover story with a large picture.", "Choose the news source in its settings. Refresh downloads the latest."},
        {".EspinofPilaWidget", "Noticias en una baraja de tarjetas.", "Toca la tarjeta para pasar a la siguiente; «Leer» abre la noticia.", "News as a deck of cards.", "Tap a card to see the next one; “Read” opens the story."},
        {".EspinofTextoWidget", "Titulares solo en texto.", "Muestra el principal y el siguiente. Puedes elegir el medio.", "Text-only headlines.", "Shows the top story and the next one. You can choose the source."},
        {".EspinofWidget", "Noticias con imagen del medio que elijas.", "Actualizar trae las nuevas y tocar la noticia la abre.", "News with pictures from the source you choose.", "Refresh fetches new ones; tap a story to open it."},
        {".ClimaCarabanchelProvider", "El tiempo en burbujas, hora a hora.", "Toca para desplegar las horas y vuelve a tocar para cerrarlas.", "Weather in bubbles, hour by hour.", "Tap to unfold the hours and tap again to close."},
        {".ClimaCarabanchelWidget", "El tiempo con previsión por horas.", "«Hoy» despliega las horas. Muestra máxima, mínima y presión.", "Weather with an hourly forecast.", "“Today” unfolds the hours. Shows high, low and pressure."},
        {".ClimaPanelCardWidget", "El tiempo en casillas y barras.", "El botón de las flechas lo amplía; allí se cambian el fondo y el color del texto.", "Weather in tiles and bars.", "The arrows button expands it; background and text colour are set there."},
        {".ClimaPilaWidget", "Tres tarjetas: línea de temperatura, gráfica y aire.", "Cada toque pasa a la siguiente tarjeta.", "Three cards: temperature line, chart and air quality.", "Each tap shows the next card."},
        {".ClimaMarcoFinoWidget", "El tiempo con un marco fino.", "Muestra temperatura, máxima, mínima y presión.", "Weather with a thin frame.", "Shows temperature, high, low and pressure."},
        {".ClimaSolNocheWidget", "El tiempo con fondo de sol o de noche.", "Toca para alternar entre sol y noche.", "Weather with a sunny or night background.", "Tap to switch between sun and night."},
        {".ClimaVerdeWidget", "Temperatura, horas, mínima y presión.", "Los puntos cambian el color de la línea; la gráfica avanza o retrocede al tocarla.", "Temperature, hours, low and pressure.", "The dots change the line colour; tap the chart to move along it."},
        {".TiempoCurvaWidget", "Curva de temperatura con un punto que avanza.", "Toca para que el punto pase a la siguiente hora.", "A temperature curve with a moving point.", "Tap to move the point to the next hour."},
        {".WeatherForecastWidget", "Curva y previsión de tres días.", "Toca para ver el día siguiente.", "Curve and three-day forecast.", "Tap to see the next day."},
        {".ForecastWidgetProvider", "Previsión en cristal.", "Toca para ver el día siguiente.", "Glass-style forecast.", "Tap to see the next day."},
        {".WeatherCirclesProvider", "La semana en círculos.", "Cada círculo es un día con su temperatura.", "The week in circles.", "Each circle is a day with its temperature."},
        {".TiempoWidgetProvider", "El tiempo por horas, estilo cristal.", "Toca para actualizar.", "Glass-style hourly weather.", "Tap to refresh."},
        {".BateriaWidgetProvider", "Nivel y estado de la batería.", "Toca para refrescar.", "Battery level and status.", "Tap to refresh."},
        {".MensajesWidgetProvider", "Bandeja de mensajes de Gmail.", "Se configura al tocarlo.", "Gmail message inbox.", "Tap it to set it up."},
        {".GmailCleanWidgetProvider", "Bandeja de Gmail limpia.", "Conecta tu cuenta en Configurar Gmail y toca un correo para abrirlo.", "A clean Gmail inbox.", "Connect your account in Set up Gmail and tap an email to open it."},
        {".PanelTarjetasWidget", "Tiempo, mapa y batería en tarjetas.", "Toca el mapa para navegar.", "Weather, map and battery cards.", "Tap the map to navigate."},
        {".PanelCompactoWidget", "El mismo panel en tamaño compacto.", "Toca para actualizar.", "The same panel in a compact size.", "Tap to refresh."},
        {".PanelGraficosWidget", "Panel con curva térmica y columnas de batería.", "Toca para actualizar la animación.", "Panel with a temperature curve and battery columns.", "Tap to refresh the animation."},
        {".PanelDetalleWidget", "Detalle del tiempo: sensación, humedad y presión.", "Toca para actualizar.", "Weather detail: feels like, humidity and pressure.", "Tap to refresh."},
        {".PanelTermometroWidget", "Termómetro con la máxima y la mínima.", "Toca para actualizar la animación.", "Thermometer with high and low.", "Tap to refresh the animation."},
        {".CurveWidget", "Curva de temperatura.", "Muestra cómo cambia la temperatura durante el día.", "Temperature curve.", "Shows how temperature changes through the day."},
        {".ProfileStatusWidget", "Tu foto, nombre y estado.", "Edítalo desde el botón de perfil de la app.", "Your photo, name and status.", "Edit it from the profile button in the app."},
        {".ProfileHeaderWidget", "Cabecera con tu foto y nombre.", "Edítalo desde el botón de perfil de la app.", "A header with your photo and name.", "Edit it from the profile button in the app."},
        {".ProfileWidgetProvider", "Tu perfil en una tarjeta.", "Muestra tu foto y tu enlace.", "Your profile on a card.", "Shows your photo and link."},
        {".PerfilCardWidgetProvider", "Perfil con pestañas.", "Los iconos cambian entre inicio, correo y tiempo, y abren X y Behance.", "A profile card with tabs.", "The icons switch between home, mail and weather, and open X and Behance."},
        {".RailDockWidgetProvider", "Barra lateral con accesos.", "Los iconos cambian entre inicio, correo y tiempo, y abren X y Behance.", "A side bar with shortcuts.", "The icons switch between home, mail and weather, and open X and Behance."},
        {".WeatherWidgetProvider", "Tarjeta del tiempo con máxima y mínima.", "Toca para actualizar.", "Weather card with high and low.", "Tap to refresh."},
        {".WeatherCompactProvider", "El tiempo en tamaño pequeño.", "Toca para actualizar.", "Compact weather.", "Tap to refresh."}
    };

    /** La hoja con todos los widgets; al tocar uno sale su descripcion. */
    static void show(Activity a) {
        boolean en = Lang.english(a);
        List<String> names = new ArrayList<String>();
        List<Integer> icons = new ArrayList<Integer>();
        List<String[]> notes = new ArrayList<String[]>();
        for (AppWidgetProviderInfo p : WidgetGallery.all(a)) {
            String own = p.provider.getClassName();
            for (String[] row : TEXT) {
                if (!own.endsWith(row[0])) continue;
                names.add(WidgetGallery.name(a, p));
                icons.add(WidgetGallery.icon(own));
                notes.add(new String[] {row[en ? 3 : 1], en ? "HOW IT WORKS" : "C\u00d3MO FUNCIONA", row[en ? 4 : 2]});
                break;
            }
        }
        int[] drawn = new int[icons.size()];
        for (int i = 0; i < drawn.length; i++) drawn[i] = icons.get(i);
        Hoja.show(a, en ? "Widget descriptions" : "Descripci\u00f3n de widgets", names.toArray(new String[0]), drawn,
            notes.toArray(new String[0][]), null);
    }
}

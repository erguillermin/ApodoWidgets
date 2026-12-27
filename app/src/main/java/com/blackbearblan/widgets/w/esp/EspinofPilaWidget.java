package com.blackbearblan.widgets.w.esp;

import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

/** Tarjetas apiladas: se toca para pasar y el titular abre la noticia. */
public class EspinofPilaWidget extends NewsWidget {
    @Override protected void show(Context c, AppWidgetManager m, int id, News news) {
        String medium = news.medium.toUpperCase(java.util.Locale.getDefault());
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.esp_widget_espinof_pila);
        v.setTextViewText(R.id.txt_epila_cabecera, medium + "  \u25be");
        v.setTextViewText(R.id.txt_epila_fecha, new java.text.SimpleDateFormat("EEE, d MMM", java.util.Locale.getDefault())
            .format(new java.util.Date()).replace(".", "").toUpperCase(java.util.Locale.getDefault()));
        v.setTextViewText(R.id.txt_epila_contador, news.count() + "  \u203a");
        v.setTextViewText(R.id.txt_epila_titulo, news.title(0));
        v.setTextViewText(R.id.txt_epila_subtitulo, "Toca el titular para leer la noticia");
        v.setImageViewBitmap(R.id.img_epila_portada, news.photo(0));
        v.setOnClickPendingIntent(R.id.txt_epila_cabecera, news.choose());
        v.setOnClickPendingIntent(R.id.txt_epila_titulo, news.open(0));
        v.setOnClickPendingIntent(R.id.epila_tarjeta_frente, action(c, NEXT, 41));
        Style.u(m, id, v);
    }
}

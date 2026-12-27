package com.blackbearblan.widgets.w.esp;

import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

/** Una noticia a toda portada. */
public class EspinofPortadaRealWidget extends NewsWidget {
    @Override protected void show(Context c, AppWidgetManager m, int id, News news) {
        String medium = news.medium.toUpperCase(java.util.Locale.getDefault());
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.esp_widget_espinof_portada_real);
        v.setTextViewText(R.id.txt_eporeal_meta, medium + "  \u25be");
        v.setTextViewText(R.id.txt_eporeal_titulo, news.title(0));
        v.setTextViewText(R.id.txt_eporeal_contador, news.count() + "  \u203a");
        Bitmap photo = news.photo(0);
        if (photo != null) v.setImageViewBitmap(R.id.img_eporeal_foto, photo);
        v.setViewVisibility(R.id.img_eporeal_foto, View.VISIBLE);
        v.setOnClickPendingIntent(R.id.txt_eporeal_meta, news.choose());
        v.setOnClickPendingIntent(R.id.txt_eporeal_titulo, news.open(0));
        v.setOnClickPendingIntent(R.id.eporeal_tarjeta, action(c, NEXT, 1));
        Style.u(m, id, v);
    }
}

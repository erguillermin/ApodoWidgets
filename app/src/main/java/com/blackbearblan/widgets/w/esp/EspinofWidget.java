package com.blackbearblan.widgets.w.esp;

import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

/** Portada con una segunda noticia debajo. */
public class EspinofWidget extends NewsWidget {
    @Override protected void show(Context c, AppWidgetManager m, int id, News news) {
        String medium = news.medium.toUpperCase(java.util.Locale.getDefault());
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.esp_widget_espinof_portada);
        v.setTextViewText(R.id.esp_txt_meta, medium + "  \u25be");
        v.setTextViewText(R.id.esp_txt_accion, com.blackbearblan.widgets.T.t("Actualizar"));
        v.setTextViewText(R.id.esp_txt_titulo, news.title(0));
        v.setTextViewText(R.id.esp_txt_sub_meta, medium + (com.blackbearblan.widgets.T.en() ? " \u00b7 NEXT" : " \u00b7 SIGUIENTE"));
        v.setTextViewText(R.id.esp_txt_secundaria, news.title(1));
        v.setImageViewBitmap(R.id.esp_img_portada, news.photo(0));
        v.setImageViewBitmap(R.id.esp_img_secundaria, news.photo(1));
        v.setOnClickPendingIntent(R.id.esp_txt_meta, news.choose());
        v.setOnClickPendingIntent(R.id.esp_txt_accion, action(c, REFRESH, 21));
        v.setOnClickPendingIntent(R.id.esp_img_portada, news.open(0));
        v.setOnClickPendingIntent(R.id.esp_txt_titulo, news.open(0));
        v.setOnClickPendingIntent(R.id.esp_tarjeta_secundaria, news.open(1));
        Style.u(m, id, v);
    }
}

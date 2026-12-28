package com.blackbearblan.widgets.w.esp;

import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

/** Tres titulares sin foto. */
public class EspinofTextoWidget extends NewsWidget {
    @Override protected void show(Context c, AppWidgetManager m, int id, News news) {
        String medium = news.medium.toUpperCase(java.util.Locale.getDefault());
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.esp_widget_espinof_texto);
        v.setTextViewText(R.id.txt_meta_top, medium + "  \u25be");
        v.setTextViewText(R.id.txt_btn_refrescar, com.blackbearblan.widgets.T.t("Actualizar"));
        v.setTextViewText(R.id.txt_titular_principal, news.title(0));
        v.setTextViewText(R.id.txt_titular_dos, news.title(1));
        v.setTextViewText(R.id.txt_titular_tres, news.title(2));
        v.setTextViewText(R.id.txt_tambien, com.blackbearblan.widgets.T.t("TAMBI\u00c9N EN ") + medium);
        v.setOnClickPendingIntent(R.id.txt_meta_top, news.choose());
        v.setOnClickPendingIntent(R.id.txt_btn_refrescar, action(c, REFRESH, 31));
        v.setOnClickPendingIntent(R.id.txt_titular_principal, news.open(0));
        v.setOnClickPendingIntent(R.id.txt_fila_dos, news.open(1));
        v.setOnClickPendingIntent(R.id.txt_fila_tres, news.open(2));
        v.setOnClickPendingIntent(R.id.btn_siguiente, action(c, NEXT, 32));
        Style.u(m, id, v);
    }
}

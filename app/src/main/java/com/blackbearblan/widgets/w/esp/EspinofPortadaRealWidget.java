package com.blackbearblan.widgets.w.esp;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.blackbearblan.widgets.R;
import com.blackbearblan.widgets.NewsWidget;

public class EspinofPortadaRealWidget extends NewsWidget {
    @Override protected void show(Context c, AppWidgetManager m, int id, String title, String link, Bitmap photo, String count) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.esp_widget_espinof_portada_real);
        v.setTextViewText(R.id.txt_eporeal_titulo, title);
        v.setTextViewText(R.id.txt_eporeal_contador, count + "  ›");
        if (photo != null) v.setImageViewBitmap(R.id.img_eporeal_foto, photo);
        v.setViewVisibility(R.id.img_eporeal_foto, View.VISIBLE);
        v.setOnClickPendingIntent(R.id.txt_eporeal_titulo, web(c, link));
        v.setOnClickPendingIntent(R.id.eporeal_tarjeta, action(c, NEXT, 1));
        v.setTextViewText(R.id.txt_eporeal_meta, "ESPINOF");
        com.blackbearblan.widgets.Style.u(m, id, v);
    }
}

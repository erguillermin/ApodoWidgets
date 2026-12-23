package com.blackbearblan.widgets.w.s2;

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

public class Spinoff2Widget extends NewsWidget {
    @Override protected void show(Context c, AppWidgetManager m, int id, String title, String link, Bitmap photo, String count) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.s2_widget_spinoff2);
        v.setTextViewText(R.id.s2_title, title);
        v.setTextViewText(R.id.s2_count, count + "  ›");
        if (photo != null) v.setImageViewBitmap(R.id.s2_img, photo);
        v.setViewVisibility(R.id.s2_img, View.VISIBLE);
        v.setOnClickPendingIntent(R.id.s2_title, web(c, link));
        v.setOnClickPendingIntent(R.id.s2_root, action(c, NEXT, 1));
        v.setTextViewText(R.id.s2_tag, "ESPINOF");
        com.blackbearblan.widgets.Style.u(m, id, v);
    }
}

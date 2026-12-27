package com.blackbearblan.widgets.w.s2;

import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.view.View;
import android.widget.RemoteViews;
import com.blackbearblan.widgets.*;

/** Titular destacado. */
public class Spinoff2Widget extends NewsWidget {
    @Override protected void show(Context c, AppWidgetManager m, int id, News news) {
        String medium = news.medium.toUpperCase(java.util.Locale.getDefault());
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.s2_widget_spinoff2);
        v.setTextViewText(R.id.s2_tag, medium + "  \u25be");
        v.setTextViewText(R.id.s2_title, news.title(0));
        v.setTextViewText(R.id.s2_count, news.count() + "  \u203a");
        Bitmap photo = news.photo(0);
        if (photo != null) v.setImageViewBitmap(R.id.s2_img, photo);
        v.setViewVisibility(R.id.s2_img, View.VISIBLE);
        v.setOnClickPendingIntent(R.id.s2_tag, news.choose());
        v.setOnClickPendingIntent(R.id.s2_title, news.open(0));
        v.setOnClickPendingIntent(R.id.s2_root, action(c, NEXT, 11));
        Style.u(m, id, v);
    }
}

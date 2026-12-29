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
        if (photo != null) v.setImageViewBitmap(R.id.img_eporeal_foto, round(c, m, id, photo));
        v.setViewVisibility(R.id.img_eporeal_foto, View.VISIBLE);
        v.setOnClickPendingIntent(R.id.txt_eporeal_meta, news.choose());
        v.setOnClickPendingIntent(R.id.txt_eporeal_titulo, news.open(0));
        v.setOnClickPendingIntent(R.id.eporeal_tarjeta, action(c, NEXT, 1));
        Style.u(m, id, v);
    }

    /** Recorta la foto a la forma del hueco y le redondea las esquinas. */
    private static Bitmap round(Context c, AppWidgetManager m, int id, Bitmap photo) {
        android.os.Bundle o = m.getAppWidgetOptions(id);
        int wide = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0), high = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (wide < 60) wide = 320;
        if (high < 60) high = 200;
        float sharp = Math.min(2f, 720f / (wide - 12));
        int w = Math.round((wide - 12) * sharp), h = Math.round((high - 12) * sharp);
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        BitmapShader shader = new BitmapShader(photo, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        float k = Math.max(w / (float) photo.getWidth(), h / (float) photo.getHeight());
        Matrix fit = new Matrix();
        fit.setScale(k, k);
        fit.postTranslate((w - photo.getWidth() * k) / 2, (h - photo.getHeight() * k) / 2);
        shader.setLocalMatrix(fit);
        p.setShader(shader);
        canvas.drawRoundRect(new RectF(0, 0, w, h), 20 * sharp, 20 * sharp, p);
        return out;
    }
}

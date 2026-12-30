package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

/** El dibujo que se ve en la ventana "Anadir a pantalla de inicio", en lugar del cuadro blanco. */
final class Muestra {
    private Muestra() {}

    static Bundle extras(Activity a, AppWidgetProviderInfo p) {
        try {
            View shot = WidgetGallery.preview(a, p);
            if (shot == null) return null;
            int width = Math.round(340 * a.getResources().getDisplayMetrics().density);
            shot.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int w = shot.getMeasuredWidth(), h = shot.getMeasuredHeight();
            if (w <= 0 || h <= 0) return null;
            shot.layout(0, 0, w, h);
            // pequeno, para que quepa en el aviso que se manda al escritorio
            float scale = (float) Math.min(1, Math.sqrt(160000.0 / ((double) w * h)));
            Bitmap picture = Bitmap.createBitmap(Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)),
                Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(picture);
            canvas.scale(scale, scale);
            shot.draw(canvas);
            RemoteViews view = new RemoteViews(a.getPackageName(), R.layout.vista_muestra);
            view.setImageViewBitmap(R.id.vista_muestra_img, picture);
            Bundle extras = new Bundle();
            extras.putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, view);
            return extras;
        } catch (RuntimeException e) {
            android.util.Log.w("Muestra", e);
            return null;
        }
    }
}

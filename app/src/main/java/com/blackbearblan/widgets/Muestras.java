package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Guarda en Descargas una imagen de cada widget, para incluirlas despues como muestra del dialogo de anadir. */
final class Muestras {
    private Muestras() {}

    static void save(final Activity a) {
        if (Build.VERSION.SDK_INT < 29) {
            Toast.makeText(a, Lang.t("Necesita Android 10 o posterior"), Toast.LENGTH_LONG).show();
            return;
        }
        final List<AppWidgetProviderInfo> all = WidgetGallery.all(a);
        final ContentValues file = new ContentValues();
        file.put(MediaStore.MediaColumns.DISPLAY_NAME, "muestras-newidget.zip");
        file.put(MediaStore.MediaColumns.MIME_TYPE, "application/zip");
        file.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        final ZipOutputStream zip;
        try {
            Uri to = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, file);
            OutputStream out = a.getContentResolver().openOutputStream(to);
            zip = new ZipOutputStream(out);
        } catch (Exception e) {
            android.util.Log.w("Muestras", e);
            Toast.makeText(a, Lang.t("No he podido guardar el archivo"), Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(a, Lang.t("Guardando las muestras\u2026"), Toast.LENGTH_SHORT).show();
        final Handler later = new Handler(Looper.getMainLooper());
        later.post(new Runnable() {
            int next, done;

            public void run() {
                try {
                    if (next < all.size()) {
                        AppWidgetProviderInfo p = all.get(next++);
                        try {    // si uno falla, los demas siguen
                            Bitmap b = picture(a, p);
                            if (b != null) {
                                ByteArrayOutputStream png = new ByteArrayOutputStream();
                                b.compress(Bitmap.CompressFormat.PNG, 100, png);
                                zip.putNextEntry(new ZipEntry(p.provider.getClassName() + ".png"));
                                zip.write(png.toByteArray());
                                zip.closeEntry();
                                done++;
                            }
                        } catch (RuntimeException e) {
                            android.util.Log.w("Muestras", p.provider.getClassName(), e);
                        }
                        later.post(this);
                    } else {
                        zip.close();
                        Toast.makeText(a, done + " / " + all.size() + " \u00b7 " + Lang.t("guardado en Descargas: muestras-newidget.zip"), Toast.LENGTH_LONG).show();
                    }
                } catch (java.io.IOException e) {
                    android.util.Log.w("Muestras", e);
                    Toast.makeText(a, Lang.t("No he podido guardar el archivo"), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private static Bitmap picture(Activity a, AppWidgetProviderInfo p) {
        View v = WidgetGallery.preview(a, p);
        if (v == null) return null;
        float density = a.getResources().getDisplayMetrics().density;
        v.measure(View.MeasureSpec.makeMeasureSpec(Math.round(300 * density), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int w = v.getMeasuredWidth(), h = v.getMeasuredHeight();
        if (w <= 0 || h <= 0) return null;
        v.layout(0, 0, w, h);
        float k = Math.min(1f, Math.min(600f / w, 700f / h));
        Bitmap b = Bitmap.createBitmap(Math.max(1, Math.round(w * k)), Math.max(1, Math.round(h * k)), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(k, k);
        v.draw(c);
        return b;
    }
}

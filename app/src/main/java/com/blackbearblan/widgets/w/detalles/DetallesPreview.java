package com.blackbearblan.widgets.w.detalles;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;

/** La muestra del menu de widgets. */
public final class DetallesPreview {
    private DetallesPreview() {}

    static Dibujo.Info sample(boolean en) {
        Dibujo.Info s = new Dibujo.Info();
        s.en = en;
        s.ready = true;
        s.city = "Madrid";
        s.feels = "27";
        s.windName = en ? "NE wind" : "Viento NE";
        s.wind = "8";
        s.humidity = "43";
        s.uv = "7";
        s.uvName = en ? "Strong" : "Alto";
        s.visibility = "10";
        s.pressure = "1017";
        s.air = "32";
        s.airName = en ? "Fair" : "Aceptable";
        s.sunrise = "08:37";
        s.sunset = "17:56";
        s.sun = .7f;
        return s;
    }

    public static Bitmap picture(Context c) {
        Bitmap b = Bitmap.createBitmap(540, 900, Bitmap.Config.ARGB_8888);
        Dibujo.use(c);
        Dibujo.widget(new Canvas(b), 540, 900, sample(com.blackbearblan.widgets.Lang.english(c)));
        return b;
    }
}

package com.blackbearblan.widgets.w.alarma;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;

/** La muestra del menu de widgets. */
public final class AlarmaPreview {
    private AlarmaPreview() {}

    public static Bitmap picture(Context c) {
        AlarmaArt.State s = new AlarmaArt.State();
        s.en = com.blackbearblan.widgets.Lang.english(c);
        s.any = s.on = s.sw = true;
        s.which = "06:45";
        s.time = "06:45";
        s.now = "23:10";
        s.greeting = s.en ? "Good night" : "Buenas noches";
        s.days = 31;
        s.ring = .32f;
        s.line = s.en ? "Monday to Friday" : "De lunes a viernes";
        Bitmap b = Bitmap.createBitmap(720, 780, Bitmap.Config.ARGB_8888);
        AlarmaArt.draw(new Canvas(b), 720, 780, s);
        return b;
    }
}

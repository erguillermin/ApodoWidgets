package com.blackbearblan.widgets.w.musica;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** La muestra del menu de widgets, con datos de ejemplo. */
public final class KaraokePreview {
    private KaraokePreview() {}

    public static void draw(Canvas c) {
        Bitmap art = Art.placeholder();
        c.drawColor(KaraokeArt.BACK);
        KaraokeArt.base(c, art, "Newidget", "Demo");
        c.save();
        c.translate(KaraokeArt.DISC_X - KaraokeArt.LEFT - KaraokeArt.LABEL, KaraokeArt.DISC_Y - KaraokeArt.LABEL);
        KaraokeArt.label(c, art, KaraokeArt.LABEL * 2);
        c.restore();
        KaraokeArt.card(c, art, true);
        KaraokeArt.words(c, com.blackbearblan.widgets.T.en() ? "Your lyrics light up here" : "Aqu\u00ed se ilumina la letra", 3);
    }
}

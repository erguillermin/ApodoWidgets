package com.blackbearblan.widgets.w.alarma;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** El fondo morado que se apaga hacia el negro. */
final class Fondo extends Drawable {
    static void paint(Canvas c, float w, float h, int alpha) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor((alpha << 24));
        c.drawRect(0, 0, w, h, p);
        glow(c, p, w, h, w * .22f, h * .17f, Math.max(w, h * .55f), 0xFF5A3A97, 0x003B2482, alpha);
        glow(c, p, w, h, w * .62f, h * .25f, Math.max(w * .75f, h * .4f), 0xD94A2C95, 0x001D1248, alpha);
    }

    private static void glow(Canvas c, Paint p, float w, float h, float x, float y, float r, int in, int out, int alpha) {
        p.setShader(new RadialGradient(x, y, r, in, out, Shader.TileMode.CLAMP));
        p.setAlpha(alpha);
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
    }

    @Override public void draw(Canvas c) { paint(c, getBounds().width(), getBounds().height(), 255); }
    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter f) {}
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}

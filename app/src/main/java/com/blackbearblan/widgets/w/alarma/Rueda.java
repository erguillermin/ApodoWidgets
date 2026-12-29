package com.blackbearblan.widgets.w.alarma;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

/** Rueda de numeros: se desliza el dedo arriba o abajo para elegir hora o minutos. */
final class Rueda extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int count;
    private float at, lastY, downY;

    Rueda(Context c, int count, int value) {
        super(c);
        this.count = count;
        at = value;
        p.setTextAlign(Paint.Align.CENTER);
    }

    int value() { return Math.floorMod(Math.round(at), count); }

    void set(int value) {
        at = value;
        invalidate();
    }

    private float step() { return getHeight() / 3f; }

    @Override protected void onDraw(Canvas c) {
        float mid = getHeight() / 2f, size = step() * .78f;
        for (int i = (int) Math.floor(at) - 1; i <= (int) Math.floor(at) + 2; i++) {
            float off = i - at, far = Math.min(1, Math.abs(off));
            int n = Math.floorMod(i, count);
            p.setTextSize(size * (1 - .35f * far));
            p.setColor(0xFFFFFFFF);
            p.setAlpha(Math.round(255 - 185 * far));
            c.drawText((n < 10 ? "0" : "") + n, getWidth() / 2f, mid + off * step() + p.getTextSize() * .35f, p);
        }
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        float y = e.getY();
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            getParent().requestDisallowInterceptTouchEvent(true);
            downY = lastY = y;
        } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
            at += (lastY - y) / step();
            lastY = y;
            invalidate();
        } else {
            // un toque arriba o abajo sube o baja uno
            if (e.getAction() == MotionEvent.ACTION_UP && Math.abs(y - downY) < step() * .2f)
                at += y < getHeight() / 3f ? -1 : y > getHeight() * 2 / 3f ? 1 : 0;
            at = Math.round(at);
            invalidate();
        }
        return true;
    }
}

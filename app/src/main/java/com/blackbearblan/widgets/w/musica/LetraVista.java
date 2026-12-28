package com.blackbearblan.widgets.w.musica;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.blackbearblan.widgets.T;

/** La letra entera, encima de la pantalla: se desliza y marca la linea que suena. */
final class LetraVista extends FrameLayout {
    private final LinearLayout column;
    private final ScrollView scroll;
    private Letra shown;
    private int marked = -1;
    private long touched;
    private Runnable close;

    LetraVista(Activity a, Runnable closed) {
        super(a);
        close = closed;
        float d = getResources().getDisplayMetrics().density;
        setBackgroundColor(0xF20A0A0C);
        setClickable(true);
        setFitsSystemWindows(true);
        FrameLayout inner = new FrameLayout(a);
        addView(inner, new LayoutParams(-1, -1));
        column = new LinearLayout(a);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding((int) (28 * d), (int) (24 * d), (int) (28 * d), (int) (160 * d));
        scroll = new ScrollView(a) {
            @Override public boolean onTouchEvent(android.view.MotionEvent e) {
                touched = android.os.SystemClock.uptimeMillis();
                return super.onTouchEvent(e);
            }
        };
        scroll.addView(column);
        LayoutParams lp = new LayoutParams(-1, -1);
        lp.topMargin = (int) (72 * d);
        inner.addView(scroll, lp);
        TextView x = text("\u2715", 24, 0xFFFFFFFF, false);
        x.setGravity(Gravity.CENTER);
        x.setOnClickListener(new OnClickListener() {
            public void onClick(View v) { close.run(); }
        });
        inner.addView(x, new LayoutParams((int) (72 * d), (int) (72 * d), Gravity.TOP | Gravity.START));
        TextView head = text(T.en() ? "Lyrics" : "Letra", 18, 0xFFFFFFFF, true);
        head.setGravity(Gravity.CENTER);
        inner.addView(head, new LayoutParams(-2, (int) (72 * d), Gravity.TOP | Gravity.CENTER_HORIZONTAL));
    }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(getContext());
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    void show(Letra l, long position) {
        if (l != shown) {
            shown = l;
            marked = -1;
            column.removeAllViews();
            int pad = (int) (7 * getResources().getDisplayMetrics().density);
            if (l.lines.isEmpty()) column.addView(text(l.status, 18, 0xCCFFFFFF, false));
            for (String line : l.lines) {
                TextView t = text(line, 20, l.times.isEmpty() ? 0xE6FFFFFF : 0x73FFFFFF, false);
                t.setPadding(0, pad, 0, pad);
                column.addView(t);
            }
            if (!l.lines.isEmpty()) {
                TextView credit = text("LRCLIB.net", 11, 0x66FFFFFF, false);
                credit.setPadding(0, pad * 4, 0, 0);
                column.addView(credit);
            }
            scroll.scrollTo(0, 0);
        }
        int at = l.at(position);
        if (at == marked || at < 0 || at >= column.getChildCount()) return;
        if (marked >= 0 && marked < column.getChildCount()) ((TextView) column.getChildAt(marked)).setTextColor(0x73FFFFFF);
        marked = at;
        TextView now = (TextView) column.getChildAt(at);
        now.setTextColor(0xFFFFFFFF);
        // si la persona esta leyendo por su cuenta no se le mueve
        if (android.os.SystemClock.uptimeMillis() - touched > 4000)
            scroll.smoothScrollTo(0, Math.max(0, now.getTop() - scroll.getHeight() / 3));
    }
}

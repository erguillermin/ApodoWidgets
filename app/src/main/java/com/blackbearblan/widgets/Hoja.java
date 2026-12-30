package com.blackbearblan.widgets;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Hoja que sube desde abajo, con la forma del dock: un hueco arriba y el boton redondo de cerrar. */
public final class Hoja {
    private Hoja() {}

    public interface Pick { void on(int index); }

    public static void show(Activity a, String title, String[] names, int[] icons, final Pick pick) {
        show(a, title, names, icons, (String[][]) null, pick);
    }

    /** La misma hoja, pero al tocar una fila se despliega su texto: {que es, rotulo, como funciona}. */
    public static void show(Activity a, String title, String[] names, int[] icons, final String[][] notes, final Pick pick) {
        show(a, title, names, icons, notes, null, pick);
    }

    /** Con dibujos a color (los iconos de las aplicaciones). */
    public static void show(Activity a, String title, String[] names, int[] icons, Drawable[] pictures, Pick pick) {
        show(a, title, names, icons, null, pictures, pick);
    }

    private static void show(Activity a, String title, String[] names, int[] icons, final String[][] notes,
            Drawable[] pictures, final Pick pick) {
        final Estilo e = new Estilo(a);
        final Dialog dialog = new Dialog(a, android.R.style.Theme_DeviceDefault_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final float d = a.getResources().getDisplayMetrics().density;

        FrameLayout root = new FrameLayout(a);
        LinearLayout panel = e.column();
        // la lista no debe pintarse encima del titulo al deslizar
        panel.setClipChildren(true);
        panel.setClipToPadding(true);
        panel.setPadding(e.px(14), e.px(50), e.px(14), e.px(10));
        panel.setBackground(shape(e.light ? 0xEBFFFFFF : 0xEB1D222C, e.light ? 0x14000000 : 0x1FFFFFFF, d));
        TextView head = e.text(title, 18, e.ink, true);
        head.setGravity(Gravity.CENTER);
        e.add(panel, head, 0, 10);

        LinearLayout list = e.column();
        for (int i = 0; i < names.length; i++) {
            final int at = i;
            LinearLayout row = e.row();
            row.setPadding(e.px(6), e.px(9), e.px(6), e.px(9));
            FrameLayout box = new FrameLayout(a);
            box.setBackground(e.shape(e.light ? 0x0D000000 : 0x0FFFFFFF, 12, e.light ? 0x14000000 : 0x14FFFFFF));
            ImageView mark = e.icon(icons[i], e.soft);
            int side = 20;
            if (pictures != null && pictures[i] != null) {
                mark.setColorFilter(null);
                mark.setImageTintList(null);
                mark.setImageDrawable(pictures[i]);
                side = 30;
            }
            box.addView(mark, new FrameLayout.LayoutParams(e.px(side), e.px(side), Gravity.CENTER));
            row.addView(box, e.px(38), e.px(38));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.leftMargin = e.px(14);
            row.addView(e.text(names[i], 15, e.ink, false), p);
            final View arrow = e.arrow();
            row.addView(arrow);
            row.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x334A8DFF), null, new ColorDrawable(-1)));
            final LinearLayout note = notes == null ? null : note(e, notes[at]);
            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (note != null) {
                        boolean open = note.getVisibility() == View.GONE;
                        note.setVisibility(open ? View.VISIBLE : View.GONE);
                        arrow.animate().rotation(open ? 90 : 0).setDuration(180);
                        return;
                    }
                    dialog.dismiss();
                    pick.on(at);
                }
            });
            list.addView(row);
            if (note != null) list.addView(note);
        }
        ScrollView scroll = new ScrollView(a);
        // los bordes de la lista se difuminan en vez de cortarse
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(e.px(36));
        scroll.addView(list);
        // la lista se desvanece bajo el titulo y abajo; el titulo y la hoja no se mueven
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(e.px(48));
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2));
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(-1, notes != null ? -1 : -2);
        pp.topMargin = e.px(26);
        root.addView(panel, pp);

        ImageView close = e.icon(R.drawable.es_close, e.onAccent());
        close.setPadding(e.px(17), e.px(17), e.px(17), e.px(17));
        close.setBackground(e.shape(e.accent, 40, 0));
        close.setElevation(e.px(8));
        close.setContentDescription("Cerrar");
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dialog.dismiss(); }
        });
        root.addView(close, new FrameLayout.LayoutParams(e.px(56), e.px(56), Gravity.TOP | Gravity.CENTER_HORIZONTAL));

        Lang.view(root);
        dialog.setContentView(root);
        Window w = dialog.getWindow();
        w.setBackgroundDrawable(new ColorDrawable(0));
        w.getDecorView().setPadding(0, 0, 0, 0);
        w.setGravity(Gravity.BOTTOM);
        w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setDimAmount(.6f);
        w.setWindowAnimations(android.R.style.Animation_InputMethod);
        w.setNavigationBarColor(e.light ? 0xEBFFFFFF : 0xEB1D222C);
        // como mucho el 82 % de la pantalla; la lista se desliza
        int most = Math.round(a.getResources().getDisplayMetrics().heightPixels * .82f);
        int wanted = e.px(112 + 56 * names.length);
        // con descripciones la hoja ya sale alta, para que haya sitio al desplegarlas
        w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, notes != null ? most : Math.min(most, wanted));
        dialog.show();
    }

    private static LinearLayout note(Estilo e, String[] text) {
        LinearLayout box = e.column();
        box.setPadding(e.px(58), 0, e.px(10), e.px(12));
        box.addView(e.text(text[0], 14, e.ink, false));
        TextView label = e.text(text[1], 11, e.accent, true);
        label.setPadding(0, e.px(9), 0, e.px(2));
        box.addView(label);
        box.addView(e.text(text[2], 13, e.soft, false));
        box.setVisibility(View.GONE);
        return box;
    }

    private static Drawable shape(final int fill, final int line, final float d) {
        return new Drawable() {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override public void draw(Canvas c) {
                float w = getBounds().width(), h = getBounds().height(), r = 34 * d, mid = w / 2;
                Path path = new Path();
                path.moveTo(0, h);
                path.lineTo(0, r);
                path.cubicTo(0, r * .35f, r * .35f, 0, r, 0);
                path.lineTo(mid - 58 * d, 0);
                path.cubicTo(mid - 34 * d, 0, mid - 34 * d, 38 * d, mid, 38 * d);
                path.cubicTo(mid + 34 * d, 38 * d, mid + 34 * d, 0, mid + 58 * d, 0);
                path.lineTo(w - r, 0);
                path.cubicTo(w - r * .35f, 0, w, r * .35f, w, r);
                path.lineTo(w, h);
                path.close();
                p.setStyle(Paint.Style.FILL);
                p.setColor(fill);
                c.drawPath(path, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(d);
                p.setColor(line);
                c.drawPath(path, p);
            }

            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(ColorFilter f) {}
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }
}

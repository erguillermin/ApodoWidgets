package com.blackbearblan.widgets;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.io.File;

/** El aspecto de todos los menus: fondo azul noche, tarjetas, botones azules y barra inferior. */
public final class Estilo {
    public static final int BLUE = 0xFF4A8DFF, ORANGE = 0xFFF2A93B, RED = 0xFFD83A5E, GREEN = 0xFF5FD068;

    public final Activity a;
    private final float d;
    public final boolean light;
    public final int accent, ink, soft, bg;

    public Estilo(Activity activity) {
        a = activity;
        d = a.getResources().getDisplayMetrics().density;
        SharedPreferences p = prefs(a);
        String theme = p.getString("theme", "DARK");
        boolean day = (a.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            != Configuration.UI_MODE_NIGHT_YES;
        light = theme.equals("LIGHT") || theme.equals("SYSTEM") && day;
        accent = p.getInt("acento", BLUE);
        ink = light ? 0xFF121622 : 0xFFFFFFFF;
        soft = light ? 0xFF687083 : 0xFF8A92A3;
        bg = light ? 0xFFEEF1F6 : theme.equals("BLACK") ? 0xFF000000 : 0xFF11151C;
    }

    public static SharedPreferences prefs(Context c) { return c.getSharedPreferences("apodowidgets_prefs", 0); }

    public int px(float dp) { return Math.round(dp * d); }

    private static int mix(int a, int b, float t) {
        return Color.rgb((int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
            (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
            (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    private int[] blue() {
        return accent == BLUE ? new int[] {0xFF4F97FF, 0xFF3A5FF0}
            : new int[] {mix(accent, Color.WHITE, .08f), mix(accent, Color.BLACK, .18f)};
    }

    /** Letra que se lee encima del color de acento. */
    public int onAccent() {
        return Color.red(accent) * .3f + Color.green(accent) * .59f + Color.blue(accent) * .11f > 165 ? 0xFF11151C : Color.WHITE;
    }

    public GradientDrawable shape(int fill, float radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius * d);
        if (stroke != 0) g.setStroke(Math.max(1, px(1)), stroke);
        return g;
    }

    private GradientDrawable gradient(int top, int bottom, float radius, int stroke) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {top, bottom});
        g.setCornerRadius(radius * d);
        if (stroke != 0) g.setStroke(Math.max(1, px(1)), stroke);
        return g;
    }

    public Drawable accentShape(float radius) {
        int[] c = blue();
        return gradient(c[0], c[1], radius, 0);
    }

    public int stroke() { return light ? 0x14000000 : 0x12FFFFFF; }

    public Drawable cardShape(float radius) {
        return light ? gradient(0xFFFFFFFF, 0xFFF7F8FB, radius, stroke()) : gradient(0xFF1D222C, 0xFF171B23, radius, stroke());
    }

    private static void glow(Canvas c, Paint p, float x, float y, float r, int color) {
        p.setShader(new RadialGradient(x, y, r, color, color & 0xFFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
    }

    private abstract static class Plain extends Drawable {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter f) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private Drawable backdrop() {
        return new Plain() {
            @Override public void draw(Canvas c) {
                c.drawColor(bg);
                p.setColor(0xFF000000);
                glow(c, p, 170 * d, 10 * d, 220 * d, light ? 0x303A5FF0 : 0x483A5FF0);
                glow(c, p, getBounds().width() - 6 * d, 440 * d, 200 * d, light ? 0x24D83A5E : 0x4A7A1F3A);
            }
        };
    }

    public LinearLayout column() {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setClipChildren(false);
        l.setClipToPadding(false);
        return l;
    }

    public LinearLayout row() {
        LinearLayout l = new LinearLayout(a);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setClipChildren(false);
        l.setClipToPadding(false);
        return l;
    }

    public TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    public ImageView icon(int res, int color) {
        ImageView i = new ImageView(a);
        i.setImageResource(res);
        i.setColorFilter(color);
        return i;
    }

    public LinearLayout.LayoutParams lp(int w, int h, float top, float bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = px(top);
        p.bottomMargin = px(bottom);
        return p;
    }

    public <T extends View> T add(LinearLayout box, T v, float top, float bottom) {
        box.addView(v, lp(-1, -2, top, bottom));
        return v;
    }

    /** Pone la pantalla (fondo, scroll y margenes) y devuelve la columna donde va el contenido. */
    public LinearLayout screen(boolean navigation, int tab) {
        FrameLayout root = new FrameLayout(a);
        root.setBackground(backdrop());
        root.setFitsSystemWindows(true);
        ScrollView scroll = new ScrollView(a);
        scroll.setFillViewport(true);
        LinearLayout page = column();
        page.setPadding(px(22), px(18), px(22), px(navigation ? 110 : 26));
        // para que el teclado no salte solo al abrir la pantalla
        page.setFocusableInTouchMode(true);
        scroll.addView(page);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        if (navigation) root.addView(nav(tab), new FrameLayout.LayoutParams(-1, px(98), Gravity.BOTTOM));
        a.setContentView(root);
        Window w = a.getWindow();
        w.setStatusBarColor(bg);
        w.setNavigationBarColor(navigation ? (light ? 0xFFFFFFFF : 0xFF171B24) : bg);
        w.getDecorView().setSystemUiVisibility(light ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0);
        return page;
    }

    private View circle(int res, View.OnClickListener click, String says) {
        ImageView i = icon(res, ink);
        i.setPadding(px(12), px(12), px(12), px(12));
        i.setBackground(shape(light ? 0xFFFFFFFF : 0xFF1D222C, 30, stroke()));
        i.setElevation(px(6));
        i.setOnClickListener(click);
        i.setContentDescription(says);
        return i;
    }

    /** Abre la pantalla principal en la pestana pedida: 0 widgets, 1 ajustes. */
    public void home(int tab) {
        Intent i = new Intent().setClassName(a, "com.blackbearblan.widgets.MainActivity").putExtra("tab", tab)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        a.startActivity(i);
    }

    private void titles(LinearLayout row, String title, String sub, boolean small) {
        LinearLayout both = column();
        if (small && sub != null) both.addView(text(sub, 12, soft, false));
        both.addView(text(title, 21, ink, true));
        if (!small && sub != null) both.addView(text(sub, 12, soft, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.leftMargin = px(14);
        p.rightMargin = px(10);
        row.addView(both, p);
    }

    /** Cabecera con flecha de volver, titulo y rueda. */
    public void head(LinearLayout page, String title, String sub) {
        LinearLayout row = row();
        row.addView(circle(R.drawable.es_back, new View.OnClickListener() {
            public void onClick(View v) { a.finish(); }
        }, "Volver"), px(44), px(44));
        titles(row, title, sub, false);
        row.addView(circle(R.drawable.es_gear, new View.OnClickListener() {
            public void onClick(View v) { home(1); }
        }, "Ajustes"), px(44), px(44));
        add(page, row, 0, 20);
    }

    /** Cabecera de las dos pantallas principales, con la foto del perfil. */
    public void top(LinearLayout page, String sub, View.OnClickListener gear) {
        LinearLayout row = row();
        FrameLayout ring = new FrameLayout(a);
        ring.setBackground(shape(light ? 0xFFDDE2EC : 0xFF232A36, 40, 0));
        ((GradientDrawable) ring.getBackground()).setStroke(px(2), ORANGE);
        ring.setElevation(px(5));
        if (Build.VERSION.SDK_INT >= 28) ring.setOutlineSpotShadowColor(ORANGE);
        Bitmap photo = BitmapFactory.decodeFile(new File(a.getFilesDir(), "avatar.png").getPath());
        if (photo != null) {
            ImageView face = new ImageView(a);
            face.setImageBitmap(photo);
            face.setPadding(px(4), px(4), px(4), px(4));
            ring.addView(face);
        } else {
            TextView letter = text("A", 20, ink, true);
            letter.setGravity(Gravity.CENTER);
            ring.addView(letter, new FrameLayout.LayoutParams(-1, -1));
        }
        ring.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { a.startActivity(new Intent(a, EditProfileActivity.class)); }
        });
        row.addView(ring, px(52), px(52));
        titles(row, "ApodoWidgets", sub, true);
        row.addView(circle(R.drawable.es_gear, gear, "Ajustes"), px(44), px(44));
        add(page, row, 0, 20);
    }

    public LinearLayout card(LinearLayout page) {
        LinearLayout box = column();
        box.setPadding(px(16), px(15), px(16), px(15));
        box.setBackground(cardShape(18));
        box.setElevation(px(5));
        add(page, box, 0, 11);
        return box;
    }

    public View line(int height, int color) {
        View v = new View(a);
        v.setBackgroundColor(color);
        v.setLayoutParams(new LinearLayout.LayoutParams(-1, height));
        return v;
    }

    public View rule(LinearLayout box) {
        View v = line(Math.max(1, px(1)), light ? 0x16000000 : 0x12FFFFFF);
        add(box, v, 12, 12).getLayoutParams().height = Math.max(1, px(1));
        return v;
    }

    public static final class Item {
        public LinearLayout card;
        public TextView title, sub;
    }

    /** Tarjeta con raya de color, icono, dos lineas y algo a la derecha. */
    public Item item(LinearLayout page, int color, int icon, String title, String sub, View right) {
        Item it = new Item();
        it.card = card(page);
        LinearLayout row = row();
        View bar = new View(a);
        bar.setBackground(shape(color, 3, 0));
        row.addView(bar, px(3), px(38));
        if (icon != 0) {
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(px(22), px(22));
            ip.leftMargin = px(12);
            row.addView(icon(icon, ink), ip);
        }
        LinearLayout both = column();
        it.title = text(title, 14.5f, ink, true);
        it.sub = text(sub == null ? "" : sub, 12, soft, false);
        both.addView(it.title);
        if (sub != null) both.addView(it.sub);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.leftMargin = px(12);
        p.rightMargin = px(8);
        row.addView(both, p);
        if (right != null) row.addView(right);
        it.card.addView(row);
        return it;
    }

    public TextView arrow() { return text("\u203a", 20, soft, false); }

    public void section(LinearLayout page, String title, String right, View.OnClickListener click) {
        LinearLayout row = row();
        row.addView(text(title, 16, ink, true), new LinearLayout.LayoutParams(0, -2, 1));
        if (right != null) {
            TextView t = text(right, 12, soft, false);
            t.setOnClickListener(click);
            row.addView(t);
        }
        add(page, row, 11, 12);
    }

    public interface Pick { void on(int index); }

    /** Fila de fichas; la elegida va en azul. Con iconos, el icono va encima. */
    public final class Chips {
        public final LinearLayout view = row();
        private final TextView[] all;

        private Chips(String[] names, int[] icons, int on, final Pick pick) {
            all = new TextView[names.length];
            for (int i = 0; i < names.length; i++) {
                final int at = i;
                TextView t = text(names[i], 12, soft, false);
                t.setGravity(Gravity.CENTER);
                t.setPadding(px(3), px(11), px(3), px(11));
                if (icons != null) {
                    Drawable art = a.getResources().getDrawable(icons[i], null).mutate();
                    art.setBounds(0, 0, px(22), px(22));
                    t.setCompoundDrawables(null, art, null, null);
                    t.setCompoundDrawablePadding(px(4));
                }
                t.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        mark(at);
                        pick.on(at);
                    }
                });
                all[i] = t;
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
                p.leftMargin = i == 0 ? 0 : px(9);
                view.addView(t, p);
            }
            mark(on);
        }

        public void mark(int on) {
            for (int i = 0; i < all.length; i++) {
                boolean sel = i == on;
                all[i].setBackground(sel ? accentShape(14)
                    : shape(light ? 0x0D000000 : 0x0FFFFFFF, 14, light ? 0x14000000 : 0x14FFFFFF));
                all[i].setTextColor(sel ? onAccent() : soft);
                for (Drawable art : all[i].getCompoundDrawables())
                    if (art != null) art.setTint(sel ? onAccent() : soft);
            }
        }
    }

    public Chips chips(LinearLayout page, String[] names, int on, Pick pick) {
        Chips c = new Chips(names, null, on, pick);
        add(page, c.view, 0, 0);
        return c;
    }

    public Chips chips(LinearLayout page, String[] names, int[] icons, int on, Pick pick) {
        Chips c = new Chips(names, icons, on, pick);
        add(page, c.view, 0, 0);
        return c;
    }

    public TextView button(LinearLayout page, String s, View.OnClickListener click) {
        TextView t = text(s, 15, onAccent(), true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(px(12), px(15), px(12), px(15));
        t.setBackground(accentShape(30));
        t.setElevation(px(6));
        if (Build.VERSION.SDK_INT >= 28) t.setOutlineSpotShadowColor(accent);
        t.setOnClickListener(click);
        return add(page, t, 6, 0);
    }

    public TextView ghost(LinearLayout page, String s, View.OnClickListener click) {
        TextView t = text(s, 14, ink, false);
        t.setGravity(Gravity.CENTER);
        t.setPadding(px(12), px(13), px(12), px(13));
        t.setBackground(shape(light ? 0x0D000000 : 0x0DFFFFFF, 30, light ? 0x14000000 : 0x14FFFFFF));
        t.setOnClickListener(click);
        return add(page, t, 10, 0);
    }

    private void style(EditText e, String hint) {
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(14);
        e.setTextColor(ink);
        e.setHintTextColor(light ? 0xFF8A92A3 : 0xFF6F778A);
    }

    public EditText field(LinearLayout page, String hint, int type) {
        EditText e = new EditText(a);
        e.setInputType(type == 0 ? InputType.TYPE_CLASS_TEXT : type);
        style(e, hint);
        e.setBackground(shape(light ? 0xFFE6E9F0 : 0xFF10141B, 14, stroke()));
        e.setPadding(px(16), px(14), px(16), px(14));
        return add(page, e, 0, 10);
    }

    public EditText search(LinearLayout page, String hint) {
        EditText e = new EditText(a);
        style(e, hint);
        e.setBackground(shape(light ? 0xFFFFFFFF : 0xFF1A1F28, 30, stroke()));
        e.setPadding(px(18), px(14), px(18), px(14));
        Drawable lens = a.getResources().getDrawable(R.drawable.es_search, null).mutate();
        lens.setTint(soft);
        lens.setBounds(0, 0, px(18), px(18));
        e.setCompoundDrawables(lens, null, null, null);
        e.setCompoundDrawablePadding(px(10));
        return add(page, e, 0, 0);
    }

    public interface Slide {
        void on(int value);
        void done();
    }

    public TextView caption(LinearLayout page, String s) { return add(page, text(s, 12, soft, false), 0, 0); }

    public SeekBar bar(LinearLayout page, int max, int value, final Slide then) {
        SeekBar bar = new SeekBar(a);
        bar.setMax(max);
        int[] c = blue();
        GradientDrawable track = shape(light ? 0x1F000000 : 0x14FFFFFF, 6, 0);
        GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[] {c[1], c[0]});
        fill.setCornerRadius(px(6));
        LayerDrawable both = new LayerDrawable(new Drawable[] {track, new ClipDrawable(fill, Gravity.START, ClipDrawable.HORIZONTAL)});
        both.setId(0, android.R.id.background);
        both.setId(1, android.R.id.progress);
        for (int i = 0; i < 2; i++) {
            both.setLayerHeight(i, px(6));
            both.setLayerGravity(i, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        }
        bar.setProgressDrawable(both);
        GradientDrawable thumb = shape(Color.WHITE, 20, light ? accent : 0);
        thumb.setSize(px(20), px(20));
        bar.setThumb(thumb);
        bar.setSplitTrack(false);
        bar.setPadding(px(10), px(9), px(10), px(9));
        bar.setProgress(value);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) { then.on(v); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { then.done(); }
        });
        add(page, bar, 6, 4);
        return bar;
    }

    /** Circulos de color; el elegido lleva un aro. */
    public final class Dots {
        public final LinearLayout view = column();
        private final View[] all;
        private final int[] colors;

        private Dots(int[] list, int on, int perRow, final Pick pick) {
            colors = list;
            all = new View[list.length];
            LinearLayout row = null;
            for (int i = 0; i < list.length; i++) {
                if (i % perRow == 0) {
                    row = row();
                    add(view, row, i == 0 ? 0 : 10, 0);
                }
                final int at = i;
                View dot = new View(a);
                dot.setContentDescription("Color " + (i + 1));
                dot.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        mark(at);
                        pick.on(at);
                    }
                });
                all[i] = dot;
                FrameLayout slot = new FrameLayout(a);
                slot.addView(dot, new FrameLayout.LayoutParams(px(36), px(36), Gravity.CENTER));
                row.addView(slot, new LinearLayout.LayoutParams(0, px(40), 1));
            }
            mark(on);
        }

        public void mark(int on) {
            for (int i = 0; i < all.length; i++) {
                // los colores sin opacidad (solo RGB) se pintan opacos
                int fill = colors[i] != 0 && colors[i] >>> 24 == 0 ? colors[i] | 0xFF000000 : colors[i];
                GradientDrawable g = shape(fill, 40, 0);
                // el color 0 es el automatico: mitad claro, mitad oscuro
                if (colors[i] == 0) g = (GradientDrawable) gradient(0xFFFFFFFF, 0xFF555555, 40, 0);
                g.setStroke(px(i == on ? 3 : 2), i == on ? accent : light ? 0x30000000 : 0x20FFFFFF);
                all[i].setBackground(g);
            }
        }
    }

    public Dots dots(LinearLayout page, int[] colors, int on, int perRow, Pick pick) {
        Dots dots = new Dots(colors, on, perRow, pick);
        add(page, dots.view, 0, 0);
        return dots;
    }

    /** La hoja inferior redondeada con sus brillos; llega hasta abajo. */
    public LinearLayout sheet(LinearLayout page) {
        LinearLayout box = column();
        box.setPadding(px(22), px(34), px(22), px(28));
        box.setBackground(new Plain() {
            @Override public void draw(Canvas c) {
                float w = getBounds().width(), h = getBounds().height(), r = 34 * d;
                Path path = new Path();
                path.addRoundRect(new RectF(0, 0, w, h + r), r, r, Path.Direction.CW);
                c.save();
                c.clipPath(path);
                c.drawColor(light ? 0xFFFFFFFF : 0xFF171C27);
                p.setColor(0xFF000000);
                glow(c, p, w * .45f, 130 * d, 160 * d, light ? 0x22F2A93B : 0x557A4A25);
                glow(c, p, w * .85f, 360 * d, 190 * d, light ? 0x1CD83A5E : 0x667A1F3A);
                glow(c, p, w * .05f, 270 * d, 200 * d, light ? 0x1C3A5FF0 : 0x661F3A7A);
                c.restore();
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(d);
                p.setColor(0x554A6BD0);
                c.drawPath(path, p);
                p.setStrokeWidth(2 * d);
                p.setColor(soft);
                c.drawLine(w / 2 - 14 * d, 19 * d, w / 2, 11 * d, p);
                c.drawLine(w / 2, 11 * d, w / 2 + 14 * d, 19 * d, p);
                p.setStyle(Paint.Style.FILL);
            }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2, 1);
        p.setMargins(-px(22), px(18), -px(22), -px(26));
        page.addView(box, p);
        return box;
    }

    private View nav(final int on) {
        FrameLayout all = new FrameLayout(a);
        LinearLayout bar = row();
        GradientDrawable back = shape(light ? 0xFFFFFFFF : 0xFF171B24, 0, stroke());
        float r = 30 * d;
        back.setCornerRadii(new float[] {r, r, r, r, 0, 0, 0, 0});
        bar.setBackground(back);
        int[] icons = {R.drawable.es_home, R.drawable.es_user, 0, R.drawable.es_grid, R.drawable.es_gear};
        String[] says = {"Widgets", "Perfil", "", "Permisos y ubicaci\u00f3n", "Ajustes"};
        for (int i = 0; i < icons.length; i++) {
            final int at = i;
            FrameLayout slot = new FrameLayout(a);
            if (icons[i] != 0) {
                boolean sel = at == 0 && on == 0 || at == 4 && on == 1;
                slot.addView(icon(icons[i], sel ? ink : light ? 0xFFA6ADBC : 0xFF565D6D),
                    new FrameLayout.LayoutParams(px(26), px(26), Gravity.CENTER));
                slot.setContentDescription(says[i]);
                slot.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (at == 0 && on != 0) home(0);
                        else if (at == 1) a.startActivity(new Intent(a, EditProfileActivity.class));
                        else if (at == 3) a.startActivity(new Intent(a, LugarActivity.class));
                        else if (at == 4 && on != 1) home(1);
                    }
                });
            }
            bar.addView(slot, new LinearLayout.LayoutParams(0, -1, 1));
        }
        all.addView(bar, new FrameLayout.LayoutParams(-1, px(86), Gravity.BOTTOM));
        ImageView plus = icon(R.drawable.es_plus, onAccent());
        plus.setPadding(px(15), px(15), px(15), px(15));
        plus.setBackground(accentShape(40));
        plus.setElevation(px(12));
        if (Build.VERSION.SDK_INT >= 28) plus.setOutlineSpotShadowColor(accent);
        plus.setContentDescription("A\u00f1adir widget");
        plus.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { WidgetGallery.choose(a); }
        });
        all.addView(plus, new FrameLayout.LayoutParams(px(58), px(58), Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        return all;
    }
}

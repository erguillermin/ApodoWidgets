package com.blackbearblan.widgets.w.agenda;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Los SMS a pantalla completa: la lista de conversaciones y, al tocar una, sus mensajes. */
public class MensajesActivity extends Activity {
    private float d;
    private boolean day;
    private List<Datos.Message> threads = new ArrayList<Datos.Message>();
    private Datos.Message open;
    private int filter;
    private String search = "";
    private LinearLayout list;
    private ScrollView listScroll;
    private View knobView, pageView;
    private boolean turning;
    /** Si se viene de tocar un dia del calendario, solo los mensajes de ese dia. */
    private long only;

    @Override
    protected void onCreate(Bundle state) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        d = getResources().getDisplayMetrics().density;
        only = getIntent().getLongExtra("dia", 0);
        if (getIntent().hasExtra("hilo")) {
            open = new Datos.Message();
            open.thread = getIntent().getLongExtra("hilo", 0);
            String number = getIntent().getStringExtra("numero");
            open.address = number == null ? "" : number;
        }
        if (state == null) ask();
    }

    private void ask() {
        List<String> missing = new ArrayList<String>();
        for (String p : new String[] {Manifest.permission.READ_SMS, Manifest.permission.RECEIVE_SMS,
                Manifest.permission.READ_CONTACTS, Manifest.permission.READ_CALENDAR})
            if (!Datos.has(this, p)) missing.add(p);
        if (!missing.isEmpty()) requestPermissions(missing.toArray(new String[0]), 1);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        AgendaWidget.refresh(this);
        // si solo se venia por el calendario, ya esta
        if (getIntent().getBooleanExtra("permisos", false) && Datos.calendar(this)) finish();
        else load();
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    @Override
    protected void onPause() {
        super.onPause();
        AgendaWidget.refresh(this);
    }

    private void load() {
        day = Tema.day(this);
        show();
        new Thread() {
            public void run() {
                java.util.Calendar when = java.util.Calendar.getInstance();
                when.setTimeInMillis(only);
                final List<Datos.Message> found = only > 0 ? Datos.day(MensajesActivity.this, when)
                    : Datos.threads(MensajesActivity.this);
                for (Datos.Message m : found) Datos.name(MensajesActivity.this, m.address);
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        threads = found;
                        show();
                    }
                });
            }
        }.start();
    }

    @Override
    public void onBackPressed() {
        if (open != null) {
            open = null;
            show();
        } else {
            super.onBackPressed();
        }
    }

    private int px(float v) { return Math.round(v * d); }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    private GradientDrawable shape(int color, float radius, int edge) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(px(radius));
        if (edge != 0) g.setStroke(Math.max(1, px(1)), edge);
        return g;
    }

    private TextView square(String s, float size) {
        TextView t = text(s, size, Tema.fg(day), true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(shape(Tema.box(day), 15, Tema.edge(day)));
        return t;
    }

    private View knob(final float[] t) {
        return new View(this) {
            @Override
            protected void onDraw(Canvas c) {
                Tema.toggle(c, getWidth() / 2f, getHeight() / 2f, d, t[0], day);
            }
        };
    }

    private View toggle() {
        View v = knob(new float[] {day ? 0 : 1});
        v.setContentDescription(Tema.s("Cambiar entre d\u00eda y noche", "Switch day and night"));
        v.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { turn(); }
        });
        v.setLayoutParams(new LinearLayout.LayoutParams(px(84), px(56)));
        knobView = v;
        return v;
    }

    /** El sol pasa por el eclipse hasta la luna mientras la pantalla se funde de un color a otro. */
    private void turn() {
        if (turning || pageView.getWidth() == 0) return;
        turning = true;
        final float from = day ? 0 : 1;
        int[] at = new int[2], origin = new int[2];
        knobView.getLocationInWindow(at);
        final ViewGroup content = (ViewGroup) findViewById(android.R.id.content);
        content.getLocationInWindow(origin);
        int y = listScroll == null ? 0 : listScroll.getScrollY();

        knobView.setVisibility(View.INVISIBLE);
        Bitmap old = Bitmap.createBitmap(pageView.getWidth(), pageView.getHeight(), Bitmap.Config.ARGB_8888);
        pageView.draw(new Canvas(old));

        day = !day;
        Tema.day(this, day);
        show();
        knobView.setVisibility(View.INVISIBLE);
        if (open == null && listScroll != null) {
            final ScrollView s = listScroll;
            final int back = y;
            s.post(new Runnable() {
                public void run() { s.scrollTo(0, back); }
            });
        }

        final ImageView veil = new ImageView(this);
        veil.setImageBitmap(old);
        veil.setScaleType(ImageView.ScaleType.MATRIX);
        veil.setClickable(true);
        content.addView(veil, new FrameLayout.LayoutParams(-1, -1));
        final float[] t = {from};
        final View moving = knob(t);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(px(84), px(56));
        p.leftMargin = at[0] - origin[0];
        p.topMargin = at[1] - origin[1];
        content.addView(moving, p);

        ValueAnimator run = ValueAnimator.ofFloat(0, 1);
        run.setDuration(720);
        run.setInterpolator(new LinearInterpolator());
        run.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                float k = (Float) a.getAnimatedValue();
                t[0] = from + (1 - 2 * from) * k;
                moving.invalidate();
                veil.setAlpha(1 - k * k * (3 - 2 * k));
            }
        });
        run.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator a) {
                content.removeView(veil);
                content.removeView(moving);
                knobView.setVisibility(View.VISIBLE);
                turning = false;
            }
        });
        run.start();
    }

    /** Flecha lineal hacia atras en una caja de cristal. */
    private View arrow() {
        View v = new View(this) {
            @Override
            protected void onDraw(Canvas c) {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(px(1.8f));
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
                p.setColor(Tema.fg(day));
                float x = getWidth() / 2f, y = getHeight() / 2f;
                Path path = new Path();
                path.moveTo(x + px(8), y);
                path.lineTo(x - px(8), y);
                path.moveTo(x - px(1.5f), y - px(6.5f));
                path.lineTo(x - px(8), y);
                path.lineTo(x - px(1.5f), y + px(6.5f));
                c.drawPath(path, p);
            }
        };
        v.setBackground(shape(Tema.box(day), 15, Tema.edge(day)));
        v.setContentDescription(Tema.s("Atr\u00e1s", "Back"));
        v.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { onBackPressed(); }
        });
        return v;
    }

    private void show() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        final boolean now = day;
        page.setBackground(new Drawable() {
            @Override public void draw(Canvas c) { Tema.background(c, getBounds().width(), getBounds().height(), 0, now); }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(ColorFilter filter) {}
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        });
        page.setPadding(px(14), px(14), px(14), px(10));
        page.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            public WindowInsets onApplyWindowInsets(View v, WindowInsets i) {
                v.setPadding(px(14) + i.getSystemWindowInsetLeft(), px(14) + i.getSystemWindowInsetTop(),
                    px(14) + i.getSystemWindowInsetRight(), px(10) + i.getSystemWindowInsetBottom());
                return i;
            }
        });
        getWindow().getDecorView().setSystemUiVisibility(day ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0);
        if (open == null) threadList(page);
        else conversation(page);
        pageView = page;
        setContentView(page);
    }

    private void threadList(LinearLayout page) {
        int unread = 0;
        for (Datos.Message m : threads) unread += m.unread;
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        String small = unread + Tema.s(" sin leer", " unread"), big = Tema.s("Mensajes", "Messages");
        if (only > 0) {
            small = threads.size() + Tema.s(" mensajes", " messages");
            big = new SimpleDateFormat("EEEE d", com.blackbearblan.widgets.T.locale()).format(new Date(only));
            big = big.substring(0, 1).toUpperCase(com.blackbearblan.widgets.T.locale()) + big.substring(1);
        }
        titles.addView(text(small, 12, Tema.muted(day), false));
        titles.addView(text(big, only > 0 ? 24 : 29, Tema.fg(day), true));
        head.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        head.addView(toggle());
        View close = arrow();
        LinearLayout.LayoutParams side = new LinearLayout.LayoutParams(px(46), px(46));
        side.leftMargin = px(8);
        head.addView(close, side);
        page.addView(head);

        if (!Datos.sms(this)) {
            TextView why = text(Tema.s("Para ver tus SMS, da permiso a la app.\n\nToca aqu\u00ed, entra en Permisos y activa SMS y Contactos.\nSi no te deja: pulsa los tres puntos de arriba y \"Permitir ajustes restringidos\".",
                "To see your texts, allow the app.\n\nTap here, open Permissions and turn on SMS and Contacts.\nIf it is blocked: tap the three dots and \"Allow restricted settings\"."), 15, Tema.fg(day), false);
            why.setBackground(shape(Tema.box(day), 18, Tema.edge(day)));
            why.setPadding(px(18), px(18), px(18), px(18));
            why.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
                }
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.topMargin = px(20);
            page.addView(why, p);
            return;
        }

        final EditText find = new EditText(this);
        find.setHint(Tema.s("Buscar en tus mensajes", "Search your messages"));
        find.setText(search);
        find.setSingleLine(true);
        find.setTextSize(14);
        find.setTextColor(Tema.fg(day));
        find.setHintTextColor(Tema.muted(day));
        find.setBackground(shape(Tema.chip(day), 15, 0));
        find.setPadding(px(14), px(12), px(14), px(12));
        find.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                search = s.toString();
                rows();
            }
        });
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(-1, -2);
        wide.topMargin = px(12);
        page.addView(find, wide);

        LinearLayout chips = new LinearLayout(this);
        String[] names = {Tema.s("Todos", "All"), Tema.s("Sin leer", "Unread"), Tema.s("Personas", "People"), Tema.s("Avisos", "Alerts")};
        for (int i = 0; i < names.length; i++) {
            final int at = i;
            TextView chip = text(names[i], 12.5f, Tema.fg(day), filter == i);
            chip.setPadding(px(13), px(7), px(13), px(7));
            chip.setBackground(filter == i ? shape(Tema.box(day), 12, Tema.edge(day)) : shape(Tema.chip(day), 12, 0));
            chip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    filter = at;
                    show();
                }
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.rightMargin = px(8);
            chips.addView(chip, p);
        }
        LinearLayout.LayoutParams under = new LinearLayout.LayoutParams(-1, -2);
        under.topMargin = px(12);
        under.bottomMargin = px(4);
        page.addView(chips, under);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        listScroll = scroll;
        rows();
    }

    private void rows() {
        list.removeAllViews();
        String wanted = search.trim().toLowerCase();
        int shown = 0;
        for (final Datos.Message m : threads) {
            String name = Datos.name(this, m.address);
            if (filter == 1 && m.unread == 0 || filter == 2 && Datos.notice(m.address) || filter == 3 && !Datos.notice(m.address)) continue;
            if (!wanted.isEmpty() && !name.toLowerCase().contains(wanted) && !m.body.toLowerCase().contains(wanted)) continue;
            if (++shown > 150) break;

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, px(11), 0, px(11));
            row.addView(square(initials(name), 14), new LinearLayout.LayoutParams(px(48), px(48)));
            LinearLayout middle = new LinearLayout(this);
            middle.setOrientation(LinearLayout.VERTICAL);
            TextView who = text(name, 15.5f, Tema.fg(day), true);
            who.setSingleLine(true);
            who.setEllipsize(TextUtils.TruncateAt.END);
            middle.addView(who);
            TextView what = text(m.body.replace('\n', ' '), 13, Tema.muted(day), false);
            what.setSingleLine(true);
            what.setEllipsize(TextUtils.TruncateAt.END);
            middle.addView(what);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.leftMargin = px(12);
            p.rightMargin = px(10);
            row.addView(middle, p);
            LinearLayout end = new LinearLayout(this);
            end.setOrientation(LinearLayout.VERTICAL);
            end.setGravity(Gravity.END);
            end.addView(text(when(m.date), 11, Tema.muted(day), false));
            if (m.unread > 0) {
                TextView n = text(String.valueOf(m.unread), 11, 0xFFFFFFFF, true);
                n.setGravity(Gravity.CENTER);
                n.setMinWidth(px(19));
                n.setPadding(px(5), px(1), px(5), px(1));
                n.setBackground(shape(Tema.BADGE, 10, 0));
                LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(-2, -2);
                q.topMargin = px(5);
                end.addView(n, q);
            }
            row.addView(end);
            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    open = m;
                    show();
                }
            });
            list.addView(row);
            View line = new View(this);
            line.setBackgroundColor(Tema.line(day));
            list.addView(line, new LinearLayout.LayoutParams(-1, Math.max(1, px(1))));
        }
        if (shown == 0) {
            TextView none = text(Tema.s("No hay mensajes", "No messages"), 14, Tema.muted(day), false);
            none.setPadding(0, px(24), 0, 0);
            list.addView(none);
        }
    }

    private void conversation(LinearLayout page) {
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        View back = arrow();
        head.addView(back, new LinearLayout.LayoutParams(px(46), px(46)));
        String name = Datos.name(this, open.address);
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(px(46), px(46));
        a.leftMargin = px(10);
        head.addView(square(initials(name), 14), a);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView who = text(name, 17, Tema.fg(day), true);
        who.setSingleLine(true);
        who.setEllipsize(TextUtils.TruncateAt.END);
        titles.addView(who);
        titles.addView(text("SMS", 12, Tema.muted(day), false));
        LinearLayout.LayoutParams t = new LinearLayout.LayoutParams(0, -2, 1);
        t.leftMargin = px(10);
        head.addView(titles, t);
        head.addView(toggle());
        page.addView(head);

        final ScrollView scroll = new ScrollView(this);
        LinearLayout bubbles = new LinearLayout(this);
        bubbles.setOrientation(LinearLayout.VERTICAL);
        SimpleDateFormat hour = new SimpleDateFormat("d MMM, HH:mm", com.blackbearblan.widgets.T.locale());
        for (Datos.Message m : Datos.conversation(this, open.thread)) {
            LinearLayout bubble = new LinearLayout(this);
            bubble.setOrientation(LinearLayout.VERTICAL);
            bubble.setPadding(px(14), px(10), px(14), px(8));
            bubble.setBackground(m.mine ? shape(Tema.box(day), 16, Tema.edge(day)) : shape(Tema.chip(day), 16, 0));
            TextView body = text(m.body, 15, Tema.fg(day), false);
            body.setTextIsSelectable(true);
            bubble.addView(body, new LinearLayout.LayoutParams(-1, -2));
            TextView time = text(hour.format(new Date(m.date)), 10, Tema.muted(day), false);
            time.setGravity(Gravity.END);
            bubble.addView(time, new LinearLayout.LayoutParams(-1, -2));
            // tarjetas a todo lo ancho, para que el mensaje se lea entero
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.topMargin = px(10);
            bubbles.addView(bubble, p);
        }
        scroll.addView(bubbles, new ScrollView.LayoutParams(-1, -2));
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        scroll.post(new Runnable() {
            public void run() { scroll.fullScroll(View.FOCUS_DOWN); }
        });

        TextView reply = text(Tema.s("Contestar en la app de SMS", "Reply in your SMS app"), 14, Tema.fg(day), true);
        reply.setGravity(Gravity.CENTER);
        reply.setPadding(px(14), px(14), px(14), px(14));
        reply.setBackground(shape(Tema.box(day), 16, Tema.edge(day)));
        final String to = open.address;
        reply.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", to, null)));
                } catch (RuntimeException e) {
                    android.util.Log.w("Agenda", e);
                }
            }
        });
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(-1, -2);
        wide.topMargin = px(10);
        page.addView(reply, wide);
    }

    static String initials(String name) {
        StringBuilder out = new StringBuilder();
        for (String word : name.trim().split("\\s+")) {
            if (!word.isEmpty() && Character.isLetter(word.charAt(0))) out.append(word.charAt(0));
            if (out.length() == 2) break;
        }
        if (out.length() == 1 && name.trim().length() > 1 && Character.isLetter(name.trim().charAt(1))) out.append(name.trim().charAt(1));
        return out.length() == 0 ? "#" : out.toString().toUpperCase();
    }

    private String when(long date) {
        if (DateUtils.isToday(date)) return new SimpleDateFormat("HH:mm", com.blackbearblan.widgets.T.locale()).format(new Date(date));
        if (DateUtils.isToday(date + DateUtils.DAY_IN_MILLIS)) return Tema.s("Ayer", "Yesterday");
        return new SimpleDateFormat("d MMM", com.blackbearblan.widgets.T.locale()).format(new Date(date));
    }
}

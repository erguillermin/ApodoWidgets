package com.blackbearblan.widgets.w.casa;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Ajustes de Mi casa: nombre, fotos y enlaces de cada habitacion, en cajas de cristal como la pantalla grande. */
public class CasaActivity extends Activity {
    private EditText nameField;
    private ScrollView scroll;
    private int room;
    private boolean guide;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(0xFF050C0C);
        getWindow().setNavigationBarColor(0xFF050C0C);
        room = saved != null ? saved.getInt("room") : Salas.room(this);
        guide = saved != null && saved.getBoolean("guide");
        build();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("room", room);
        out.putBoolean("guide", guide);
    }

    @Override
    protected void onPause() {
        super.onPause();
        keep();
        CasaWidget.refresh(this);
    }

    @Override
    public void onBackPressed() {
        if (guide) show(false);
        else super.onBackPressed();
    }

    /** Pasa de los ajustes a la guia de las luces, o al reves. */
    private void show(boolean help) {
        keep();
        nameField = null;
        scroll = null;
        guide = help;
        build();
    }

    private void build() {
        // los enlaces son privados: que no salgan en capturas (la guia no tiene ninguno)
        if (guide) getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        if (guide) {
            buildGuide();
            return;
        }
        final int at = scroll == null ? 0 : scroll.getScrollY();
        LinearLayout page = column();
        page.setPadding(dp(19), dp(16), dp(19), dp(32));

        TextView back = text("\u2039", 28, 255, false);
        back.setGravity(Gravity.CENTER);
        back.setIncludeFontPadding(false);
        back.setPadding(0, 0, dp(2), dp(4));
        back.setBackground(glass(20, 20, 46));
        click(back, new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        page.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));

        TextView h = text(Salas.s("Mi casa", "My home"), 33, 255, false);
        h.setPadding(0, dp(18), 0, 0);
        page.addView(h);
        TextView sub = text(Salas.s("Elige una habitaci\u00f3n y ponla a tu gusto.", "Pick a room and make it yours."), 13, 176, false);
        sub.setPadding(0, dp(2), 0, dp(16));
        page.addView(sub);

        LinearLayout.LayoutParams help = new LinearLayout.LayoutParams(-1, dp(52));
        help.bottomMargin = dp(14);
        page.addView(pill(Salas.s("C\u00f3mo conectar mis luces", "How to connect my lights"), new View.OnClickListener() {
            public void onClick(View v) { show(true); }
        }), help);

        LinearLayout tabs = new LinearLayout(this);
        for (int i = 0; i < Salas.N; i++) tab(tabs, i);
        page.addView(tabs);

        LinearLayout card = card(page, Salas.s("Nombre de la habitaci\u00f3n", "Room name"));
        nameField = input(Salas.prefs(this).getString("name" + room, ""), Salas.name(this, room), false);
        nameField.setTextSize(18);
        card.addView(nameField);

        card = card(page, Salas.s("Fotos", "Photos"));
        LinearLayout shots = new LinearLayout(this);
        shot(shots, true);
        shot(shots, false);
        card.addView(shots);
        boolean own = Salas.file(this, room, true).exists() || Salas.file(this, room, false).exists();
        TextView note = text(own ? Salas.s("Volver a las fotos de la app", "Use the app photos again")
            : Salas.s("Toca una foto para cambiarla", "Tap a photo to change it"), 11, own ? 230 : 133, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(10), 0, dp(2));
        if (own) click(note, new View.OnClickListener() {
            public void onClick(View v) {
                keep();
                Salas.file(CasaActivity.this, room, true).delete();
                Salas.file(CasaActivity.this, room, false).delete();
                Salas.forget();
                build();
            }
        });
        card.addView(note);

        card = card(page, Salas.s("Ambientes", "Scenes"));
        for (int i = 0; i < Salas.SCENES; i++) {
            final String key = "s" + room + "_" + i, title = Salas.sceneName(i);
            row(card, i, title, linkState(Salas.sceneLink(this, room, i).length() > 0), i == Salas.SCENES - 1,
                new View.OnClickListener() {
                    public void onClick(View v) {
                        edit(title, new String[] {key}, new String[] {Salas.s("Enlace", "Link")}, new boolean[] {true});
                    }
                });
        }

        card = card(page, Salas.s("Aparatos", "Devices"));
        for (int i = 0; i < Salas.DEVICES; i++) {
            final String id = room + "_" + i, title = Salas.deviceName(this, room, i);
            int links = (Salas.deviceLink(this, room, i, true).length() > 0 ? 1 : 0)
                + (Salas.deviceLink(this, room, i, false).length() > 0 ? 1 : 0);
            String state = links == 2 ? Salas.s("Enlaces guardados", "Links saved")
                : links == 1 ? Salas.s("Falta un enlace", "One link missing")
                : Salas.s("Encender y apagar", "Turn on and off");
            row(card, 4 + i, title, state, i == Salas.DEVICES - 1, new View.OnClickListener() {
                public void onClick(View v) {
                    edit(title, new String[] {"dn" + id, "don" + id, "doff" + id},
                        new String[] {Salas.s("Nombre", "Name"), Salas.s("Enlace para encender", "Link to turn on"),
                            Salas.s("Enlace para apagar", "Link to turn off")},
                        new boolean[] {false, true, true});
                }
            });
        }

        page.addView(pill(Salas.s("Guardar", "Save"), new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        }), spaced(-1, 52, 20));
        TextView foot = text(Salas.s("Todo se queda en este m\u00f3vil.", "Everything stays on this phone."), 11, 176, false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(12), 0, 0);
        page.addView(foot);

        display(page, at);
    }

    private void display(LinearLayout page, final int at) {
        final ScrollView view = new ScrollView(this);
        scroll = view;
        view.setFitsSystemWindows(true);
        view.addView(page);
        FrameLayout root = new FrameLayout(this);
        root.setBackground(new Fondo());
        root.addView(view);
        setContentView(root);
        view.post(new Runnable() {
            public void run() { view.scrollTo(0, at); }
        });
    }

    private void buildGuide() {
        final int at = scroll == null ? 0 : scroll.getScrollY();
        LinearLayout page = column();
        page.setPadding(dp(19), dp(16), dp(19), dp(32));

        TextView back = text("\u2039", 28, 255, false);
        back.setGravity(Gravity.CENTER);
        back.setIncludeFontPadding(false);
        back.setPadding(0, 0, dp(2), dp(4));
        back.setBackground(glass(20, 20, 46));
        click(back, new View.OnClickListener() {
            public void onClick(View v) { show(false); }
        });
        page.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));

        TextView h = text(Salas.s("Conecta tus luces", "Connect your lights"), 27, 255, false);
        h.setPadding(0, dp(18), 0, 0);
        page.addView(h);
        TextView sub = text(Salas.s("Con Alexa. Solo se hace una vez.", "With Alexa. You only do it once."), 13, 176, false);
        sub.setPadding(0, dp(2), 0, dp(7));
        page.addView(sub);

        step(page, 1, Salas.s("Crea dos \u201ctimbres\u201d", "Create two \u201cdoorbells\u201d"),
            Salas.s("Abre la p\u00e1gina, entra con tu cuenta de Amazon y crea \u201cLuz on\u201d y \u201cLuz off\u201d. Copia sus enlaces.",
                "Open the page, sign in with your Amazon account and create \u201cLuz on\u201d and \u201cLuz off\u201d. Copy their links."));
        step(page, 2, Salas.s("Activa la skill", "Enable the skill"),
            Salas.s("En Alexa: M\u00e1s \u2192 Skills y juegos \u2192 URL Routine Trigger. Di \u201cAlexa, busca dispositivos\u201d.",
                "In Alexa: More \u2192 Skills & Games \u2192 URL Routine Trigger. Say \u201cAlexa, discover devices\u201d."));
        step(page, 3, Salas.s("Crea dos rutinas", "Create two routines"),
            Salas.s("M\u00e1s \u2192 Rutinas \u2192 +. Cuando suene \u201cLuz on\u201d, enciende la luz. Con \u201cLuz off\u201d, ap\u00e1gala.",
                "More \u2192 Routines \u2192 +. When \u201cLuz on\u201d rings, turn the light on. With \u201cLuz off\u201d, turn it off."));
        step(page, 4, Salas.s("Pega los enlaces", "Paste the links"),
            Salas.s("En Ambientes: el de \u201cLuz on\u201d en Claro y el de \u201cLuz off\u201d en Apagar.",
                "Under Scenes: the \u201cLuz on\u201d link in Bright and the \u201cLuz off\u201d link in Off."));

        page.addView(pill(Salas.s("Abrir la p\u00e1gina", "Open the page"), new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.virtualsmarthome.xyz/url_routine_trigger/")));
                } catch (Exception e) {
                    Toast.makeText(CasaActivity.this, Salas.s("No he podido abrir la p\u00e1gina", "Could not open the page"), Toast.LENGTH_LONG).show();
                }
            }
        }), spaced(-1, 52, 16));
        TextView foot = text(Salas.s("Es un servicio de otra empresa.\nNo compartas tus enlaces: sirven para encender tus luces.",
            "This service belongs to another company.\nDon't share your links: they switch your lights."), 11, 176, false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(12), 0, 0);
        page.addView(foot);

        display(page, at);
    }

    /** Un paso de la guia: numero en un circulo blanco, titulo y explicacion. */
    private void step(LinearLayout into, int number, String title, String body) {
        LinearLayout card = new LinearLayout(this);
        card.setPadding(dp(13), dp(13), dp(14), dp(14));
        card.setBackground(glass(20, 31, 43));
        TextView n = text(String.valueOf(number), 13, 255, true);
        n.setTextColor(0xFF141A1A);
        n.setGravity(Gravity.CENTER);
        n.setIncludeFontPadding(false);
        n.setBackground(shape(14, 0xFFFFFFFF, 0));
        LinearLayout.LayoutParams dot = new LinearLayout.LayoutParams(dp(27), dp(27));
        dot.topMargin = dp(1);
        card.addView(n, dot);
        LinearLayout words = column();
        words.setPadding(dp(12), 0, 0, 0);
        words.addView(text(title, 14, 255, true));
        TextView t = text(body, 12, 180, false);
        t.setPadding(0, dp(3), 0, 0);
        t.setLineSpacing(0, 1.12f);
        words.addView(t);
        card.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        into.addView(card, spaced(-1, -2, 9));
    }

    /** Guarda el nombre escrito. */
    private void keep() {
        if (nameField != null)
            Salas.prefs(this).edit().putString("name" + room, nameField.getText().toString().trim()).apply();
    }

    private String linkState(boolean saved) {
        return saved ? Salas.s("Enlace guardado", "Link saved") : Salas.s("Toca para pegar el enlace", "Tap to paste the link");
    }

    private void tab(LinearLayout into, final int i) {
        LinearLayout tab = column();
        tab.setPadding(dp(6), dp(6), dp(6), dp(8));
        tab.setBackground(i == room ? glass(18, 48, 144) : glass(18, 12, 32));
        Bitmap b = Bitmap.createBitmap(300, 200, Bitmap.Config.ARGB_8888);
        Salas.drawRoom(this, new Canvas(b), i, new RectF(0, 0, 300, 200), 100);
        tab.addView(picture(b, 13), new LinearLayout.LayoutParams(-1, dp(60)));
        TextView name = text(Salas.name(this, i), 11, i == room ? 255 : 168, i == room);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        name.setPadding(0, dp(6), 0, 0);
        tab.addView(name);
        click(tab, new View.OnClickListener() {
            public void onClick(View v) {
                keep();
                room = i;
                build();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.leftMargin = i == 0 ? 0 : dp(8);
        into.addView(tab, lp);
    }

    private void shot(LinearLayout into, final boolean on) {
        FrameLayout box = new FrameLayout(this);
        Bitmap b = Bitmap.createBitmap(420, 330, Bitmap.Config.ARGB_8888);
        Salas.drawRoom(this, new Canvas(b), room, new RectF(0, 0, 420, 330), on ? 100 : 0);
        box.addView(picture(b, 15), new FrameLayout.LayoutParams(-1, -1));
        TextView label = text(on ? Salas.s("Encendida", "Lit") : Salas.s("Apagada", "Dark"), 11, 255, false);
        label.setTextColor(0xFF141A1A);
        label.setPadding(dp(10), dp(5), dp(10), dp(5));
        label.setBackground(shape(20, 0xE8FFFFFF, 0));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        lp.setMargins(dp(7), 0, 0, dp(7));
        box.addView(label, lp);
        click(box, new View.OnClickListener() {
            public void onClick(View v) { pick(on); }
        });
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, dp(110), 1);
        size.leftMargin = on ? 0 : dp(9);
        into.addView(box, size);
    }

    private void row(LinearLayout into, int icon, String title, String state, boolean last, View.OnClickListener tap) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));
        ImageView image = new ImageView(this);
        image.setImageBitmap(icon(icon));
        image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        image.setPadding(dp(10), dp(10), dp(10), dp(10));
        image.setBackground(glass(12, 28, 42));
        row.addView(image, new LinearLayout.LayoutParams(dp(37), dp(37)));
        LinearLayout words = column();
        words.setPadding(dp(11), 0, dp(8), 0);
        words.addView(text(title, 15, 255, false));
        words.addView(text(state, 11, 133, false));
        row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        TextView go = text("\u203a", 20, 230, false);
        go.setGravity(Gravity.CENTER);
        go.setIncludeFontPadding(false);
        go.setPadding(dp(2), 0, 0, dp(3));
        go.setBackground(shape(16, 0x14FFFFFF, 0));
        row.addView(go, new LinearLayout.LayoutParams(dp(32), dp(32)));
        click(row, tap);
        into.addView(row);
        if (!last) {
            View line = new View(this);
            line.setBackgroundColor(0x1AFFFFFF);
            into.addView(line, new LinearLayout.LayoutParams(-1, 1));
        }
    }

    private Bitmap icon(int kind) {
        int px = dp(18);
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Dibujo.icon(new Canvas(b), kind, px / 2f, px / 2f, px, 0xFFFFFFFF);
        return b;
    }

    /** Ventana de cristal para escribir el nombre y pegar los enlaces. */
    private void edit(String title, final String[] keys, String[] hints, final boolean[] links) {
        keep();
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        LinearLayout box = column();
        box.setPadding(dp(20), dp(18), dp(20), dp(18));
        box.setBackground(shape(26, 0xFF1B2627, 0x40FFFFFF));
        box.addView(text(title, 20, 255, false));
        final EditText[] fields = new EditText[keys.length];
        for (int i = 0; i < keys.length; i++) {
            TextView hint = text(hints[i], 12, 150, false);
            hint.setPadding(0, dp(12), 0, 0);
            box.addView(hint);
            fields[i] = input(Salas.prefs(this).getString(keys[i], ""), links[i] ? "https://" : title, links[i]);
            box.addView(fields[i]);
        }
        box.addView(pill(Salas.s("Guardar", "Save"), new View.OnClickListener() {
            public void onClick(View v) {
                SharedPreferences.Editor e = Salas.prefs(CasaActivity.this).edit();
                for (int i = 0; i < keys.length; i++) {
                    String value = fields[i].getText().toString().trim();
                    if (links[i] && value.length() > 0 && !value.startsWith("https://")) {
                        Toast.makeText(CasaActivity.this, Salas.s("Los enlaces deben empezar por https://",
                            "Links must start with https://"), Toast.LENGTH_LONG).show();
                        return;
                    }
                    e.putString(keys[i], value);
                }
                e.apply();
                d.dismiss();
                build();
            }
        }), spaced(-1, 46, 18));
        ScrollView inside = new ScrollView(this);
        inside.addView(box);
        d.setContentView(inside);
        d.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        d.show();
        d.getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * .9f), ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void pick(boolean on) {
        keep();
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
        startActivityForResult(intent, on ? 1 : 2);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            Uri uri = data.getData();
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, o);
            in.close();
            o.inSampleSize = 1;
            while (Math.max(o.outWidth, o.outHeight) / o.inSampleSize > 1400) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            in = getContentResolver().openInputStream(uri);
            Bitmap b = BitmapFactory.decodeStream(in, null, o);
            in.close();
            File file = Salas.file(this, room, request == 1);
            FileOutputStream out = new FileOutputStream(file);
            b.compress(Bitmap.CompressFormat.JPEG, 92, out);
            out.close();
            Salas.forget();
            build();
        } catch (Exception e) {
            Toast.makeText(this, Salas.s("No he podido abrir la foto", "Could not open the photo"), Toast.LENGTH_LONG).show();
        }
    }

    private EditText input(String value, String hint, boolean url) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setText(value);
        e.setHint(hint);
        e.setTextSize(15);
        e.setTextColor(0xFFFFFFFF);
        e.setHintTextColor(0x66FFFFFF);
        e.getBackground().mutate().setTint(0x73FFFFFF);
        if (url) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        return e;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout card(LinearLayout into, String title) {
        LinearLayout card = column();
        card.setPadding(dp(15), dp(14), dp(15), dp(14));
        card.setBackground(glass(22, 31, 43));
        TextView t = text(title, 13, 208, false);
        t.setPadding(0, 0, 0, dp(8));
        card.addView(t);
        into.addView(card, spaced(-1, -2, 12));
        return card;
    }

    private TextView pill(String label, View.OnClickListener tap) {
        TextView b = text(label, 16, 255, false);
        b.setTextColor(0xFF141A1A);
        b.setGravity(Gravity.CENTER);
        b.setBackground(shape(26, 0xFFF4F5F3, 0));
        click(b, tap);
        return b;
    }

    private LinearLayout.LayoutParams spaced(int width, int height, int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height < 0 ? height : dp(height));
        lp.topMargin = dp(top);
        return lp;
    }

    private void click(View v, View.OnClickListener tap) {
        v.setClickable(true);
        v.setFocusable(true);
        v.setOnClickListener(tap);
    }

    private TextView text(String value, int size, int alpha, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Dibujo.white(alpha));
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable shape(int radius, int fill, int edge) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radius));
        if (edge != 0) g.setStroke(Math.max(1, dp(1) * 3 / 4), edge);
        return g;
    }

    /** Caja de cristal: un poco mas clara arriba a la izquierda. */
    private GradientDrawable glass(int radius, int light, int edge) {
        GradientDrawable g = shape(radius, 0, Dibujo.white(edge));
        g.setOrientation(GradientDrawable.Orientation.TL_BR);
        g.setColors(new int[] {Dibujo.white(light), Dibujo.white(light / 3)});
        return g;
    }

    /** Foto recortada para llenar el hueco, con las esquinas redondeadas. */
    private View picture(final Bitmap b, final int radius) {
        return new View(this) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

            @Override
            protected void onDraw(Canvas c) {
                float k = Math.max((float) getWidth() / b.getWidth(), (float) getHeight() / b.getHeight());
                Matrix m = new Matrix();
                m.setScale(k, k);
                m.postTranslate((getWidth() - b.getWidth() * k) / 2, (getHeight() - b.getHeight() * k) / 2);
                BitmapShader shader = new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                shader.setLocalMatrix(m);
                p.setShader(shader);
                c.drawRoundRect(new RectF(0, 0, getWidth(), getHeight()), dp(radius), dp(radius), p);
            }
        };
    }

    /** El mismo fondo difuminado que la pantalla grande. */
    private static class Fondo extends Drawable {
        @Override
        public void draw(Canvas c) {
            float w = getBounds().width(), h = getBounds().height();
            c.drawColor(0xFF050C0C);
            float[][] blobs = {{0, .2f, .8f}, {.75f, .28f, .6f}, {.25f, .55f, .8f}, {1, .65f, .6f}};
            int[] colors = {0xCC3E524E, 0xAA463E2C, 0xAA303C3A, 0x99243436};
            Paint p = new Paint();
            for (int i = 0; i < blobs.length; i++) {
                p.setShader(new RadialGradient(w * blobs[i][0], h * blobs[i][1], w * blobs[i][2], colors[i], colors[i] & 0x00FFFFFF, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
            }
        }

        @Override
        public void setAlpha(int alpha) { }

        @Override
        public void setColorFilter(ColorFilter filter) { }

        @Override
        public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}

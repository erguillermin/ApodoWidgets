package com.blackbearblan.widgets.w.pagos;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.blackbearblan.widgets.Lang;

import java.util.List;

/** Anadir tarjetas, elegir su transparencia y la del fondo, y borrarlas. */
public class PagosActivity extends Activity {
    private static final String[] TYPES = {"Visa", "Mastercard", "Amex", ""};
    private boolean en;
    private float d;
    private LinearLayout page, saved;
    private ImageView shown;
    private EditText last, name, balance;
    private final TextView[] kinds = new TextView[TYPES.length];
    private int kind;
    private boolean photo;
    private String store;
    private TextView told;

    private String t(String es, String english) { return en ? english : es; }

    private int px(float v) { return Math.round(v * d); }

    private GradientDrawable round(int color, float radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * d);
        return g;
    }

    private TextView text(String s, float size, int color) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        return v;
    }

    private TextView pill(String s, View.OnClickListener click) {
        TextView v = text(s, 14, 0xFFFFFFFF);
        v.setGravity(Gravity.CENTER);
        v.setPadding(px(12), px(12), px(12), px(12));
        v.setBackground(round(0x24FFFFFF, 26));
        v.setOnClickListener(click);
        return v;
    }

    private LinearLayout.LayoutParams lp(int w, int h, float top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = px(top);
        return p;
    }

    private EditText field(String hint, int type, int max) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextColor(0xFFFFFFFF);
        e.setHintTextColor(0x80FFFFFF);
        e.setInputType(type);
        e.setFilters(new InputFilter[] {new InputFilter.LengthFilter(max)});
        e.setBackground(round(0x18FFFFFF, 14));
        e.setPadding(px(14), px(12), px(14), px(12));
        e.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) { show(); }
        });
        return e;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        en = Lang.english(this);
        photo = getIntent().getBooleanExtra("foto", false);
        store = Tarjetas.store(photo);
        d = getResources().getDisplayMetrics().density;
        getWindow().setStatusBarColor(0xFF776658);
        getWindow().setNavigationBarColor(0xFF2C3648);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(px(20), px(16), px(20), px(28));
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0xFF776658, 0xFF45496A, 0xFF2C3648}));
        scroll.setFitsSystemWindows(true);
        scroll.addView(page);

        TextView title = text(t("Tus\ntarjetas", "Your\ncards"), 40, 0xFFFFFFFF);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setLineSpacing(0, .95f);
        LinearLayout head = new LinearLayout(this);
        head.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        TextView date = text(new java.text.SimpleDateFormat(t("EEEE, d MMMM", "EEEE, d MMMM"), en ? java.util.Locale.UK : new java.util.Locale("es", "ES"))
            .format(new java.util.Date()).toUpperCase(java.util.Locale.getDefault()), 12, 0xCCFFFFFF);
        date.setGravity(Gravity.END);
        head.addView(date);
        page.addView(head, lp(-1, -2, 10));
        page.addView(text(t("Solo hacen falta los 4 \u00faltimos n\u00fameros. No escribas el n\u00famero entero ni el c\u00f3digo de detr\u00e1s.",
            "Only the last 4 digits are needed. Do not type the full number or the security code."), 13, 0x99FFFFFF), lp(-1, -2, 6));
        if (photo) {
            LinearLayout take = new LinearLayout(this);
            TextView camera = pill(t("Hacer foto", "Take photo"), new View.OnClickListener() {
                public void onClick(View v) {
                    shoot();
                }
            });
            camera.setBackground(round(0xF0FFFFFF, 26));
            camera.setTextColor(0xFF15171C);
            take.addView(camera, new LinearLayout.LayoutParams(0, -2, 1));
            LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(0, -2, 1);
            second.leftMargin = px(8);
            take.addView(pill(t("Elegir de la galer\u00eda", "Choose from gallery"), new View.OnClickListener() {
                public void onClick(View v) {
                    try {
                        Camara.pick(PagosActivity.this);
                    } catch (Exception e) {
                        Toast.makeText(PagosActivity.this, t("No encuentro la galer\u00eda", "No gallery app found"), Toast.LENGTH_LONG).show();
                    }
                }
            }), second);
            page.addView(take, lp(-1, -2, 14));
            told = text(t("La foto se lee en el tel\u00e9fono y la app no la guarda. Si lee los n\u00fameros, la tarjeta se guarda sola y se abre girando; si salen mal, b\u00f3rrala aqu\u00ed. Si la haces con la c\u00e1mara, mira que no quede en tu galer\u00eda.",
                "The photo is read on the phone and the app does not keep it. If the numbers are read, the card is saved and opens spinning; if they are wrong, delete it here. If you use the camera, make sure it is not left in your gallery."), 13, 0x99FFFFFF);
            page.addView(told, lp(-1, -2, 8));
        }
        shown = new ImageView(this);
        shown.setAdjustViewBounds(true);
        shown.setPadding(px(14), px(14), px(14), px(14));
        GradientDrawable glass = round(0x20FFFFFF, 34);
        glass.setStroke(px(1), 0x26FFFFFF);
        shown.setBackground(glass);
        page.addView(shown, lp(-1, -2, 18));

        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < TYPES.length; i++) {
            final int which = i;
            kinds[i] = pill(TYPES[i].isEmpty() ? t("Otra", "Other") : TYPES[i], new View.OnClickListener() {
                public void onClick(View v) {
                    kind = which;
                    show();
                }
            });
            kinds[i].setTextSize(12);
            kinds[i].setSingleLine(true);
            kinds[i].setPadding(px(2), px(22), px(2), px(22));
            LinearLayout.LayoutParams each = new LinearLayout.LayoutParams(0, -2, 1);
            if (i > 0) each.leftMargin = px(6);
            row.addView(kinds[i], each);
        }
        row.setPadding(px(8), px(8), px(8), px(8));
        GradientDrawable holder = round(0x10FFFFFF, 28);
        holder.setStroke(px(1), 0x30FFFFFF);
        row.setBackground(holder);
        page.addView(row, lp(-1, -2, 18));
        last = field(t("4 \u00faltimos n\u00fameros", "Last 4 digits"), InputType.TYPE_CLASS_NUMBER, 4);
        page.addView(last, lp(-1, -2, 12));
        name = field(t("Nombre (si quieres)", "Name (optional)"), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, 24);
        page.addView(name, lp(-1, -2, 10));
        balance = field(t("Saldo que quieras anotar (si quieres)", "Balance note (optional)"), InputType.TYPE_CLASS_TEXT, 18);
        page.addView(balance, lp(-1, -2, 10));
        TextView keep = pill(t("Guardar tarjeta", "Save card"), new View.OnClickListener() {
            public void onClick(View v) { keep(); }
        });
        keep.setBackground(round(0xF0FFFFFF, 26));
        keep.setTextColor(0xFF15171C);
        page.addView(keep, lp(-1, -2, 14));
        page.addView(pill(t("Salir", "Exit"), new View.OnClickListener() {
            public void onClick(View v) {
                // desde el widget sale a la pantalla de inicio; desde la app vuelve a la app
                if (getIntent().getBooleanExtra("panel", false)) finishAndRemoveTask();
                else finish();
            }
        }), lp(-1, -2, 8));

        page.addView(text(t("Tarjeta (menos = m\u00e1s transparente)", "Card (lower = more see-through)"), 14, 0xFFFFFFFF), lp(-1, -2, 22));
        SeekBar bar = new SeekBar(this);
        bar.setMax(100);
        bar.setProgress(Tarjetas.opacity(this, store));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                if (!user) return;
                Tarjetas.prefs(PagosActivity.this, store).edit().putInt("opacidad", value).apply();
                show();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {
                PagosWidget.draw(getApplicationContext());
                list();
            }
        });
        page.addView(bar, lp(-1, -2, 8));
        page.addView(text(t("Fondo del widget: transparente \u2190 \u2192 opaco", "Widget background: clear \u2190 \u2192 solid"), 14, 0xFFFFFFFF), lp(-1, -2, 18));
        SeekBar back = new SeekBar(this);
        back.setMax(100);
        back.setProgress(Tarjetas.backdrop(this, store));
        back.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                if (!user) return;
                Tarjetas.prefs(PagosActivity.this, store).edit().putInt("fondo", value).apply();
                PagosWidget.draw(getApplicationContext());
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        page.addView(back, lp(-1, -2, 8));
        saved = new LinearLayout(this);
        saved.setOrientation(LinearLayout.VERTICAL);
        page.addView(saved, lp(-1, -2, 10));
        setContentView(scroll);
        if (state != null) {
            kind = state.getInt("tipo");
        }
        show();
        list();
        if (photo && state == null && getIntent().getBooleanExtra("camara", false)) shoot();
    }

    private void shoot() {
        try {
            Camara.shoot(this);
        } catch (Exception e) {
            android.util.Log.w("Camara", e);
            Toast.makeText(this, t("No puedo abrir la c\u00e1mara. Haz la foto y el\u00edgela de la galer\u00eda", "Cannot open the camera. Take the photo and choose it from the gallery")
                + " (" + e.getClass().getSimpleName() + ")", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tipo", kind);
    }

    @Override protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        show();
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != Camara.SHOOT && request != Camara.PICK) return;
        if (result != RESULT_OK) {
            Camara.forget(this);
            return;
        }
        told.setText(t("Leyendo la foto\u2026", "Reading the photo\u2026"));
        Camara.read(this, request, data, new Camara.Done() {
            public void read(Lector.Read r) {
                if (isFinishing()) return;
                if (!r.type.isEmpty())
                    for (int i = 0; i < TYPES.length; i++) if (TYPES[i].equals(r.type)) kind = i;
                last.setText(r.last);
                if (r.last.length() == 4) {
                    keep();    // a la primera: guardada y al panel
                    return;
                }
                told.setText(t("No he podido leer los n\u00fameros. Prueba con m\u00e1s luz y sin reflejos, o escr\u00edbelos t\u00fa.",
                    "I could not read the numbers. Try more light and no glare, or type them."));
                show();
            }
        });
    }

    private Tarjetas.Card typed() {
        Tarjetas.Card card = new Tarjetas.Card();
        card.type = TYPES[kind];
        card.last = last == null ? "" : last.getText().toString();
        card.name = name == null ? "" : name.getText().toString().trim();
        card.balance = balance == null ? "" : balance.getText().toString().trim();
        return card;
    }

    private Bitmap picture(Tarjetas.Card card) {
        Bitmap b = Bitmap.createBitmap(680, 429, Bitmap.Config.ARGB_8888);
        Tarjetas.card(new Canvas(b), new RectF(2, 2, 678, 427), card, Tarjetas.opacity(this, store), en);
        return b;
    }

    private void show() {
        if (shown == null || name == null) return;
        for (int i = 0; i < kinds.length; i++) {
            kinds[i].setBackground(round(i == kind ? 0xF0FFFFFF : 0x1CFFFFFF, 20));
            kinds[i].setTextColor(i == kind ? 0xFF15171C : 0xFFFFFFFF);
        }
        shown.setImageBitmap(picture(typed()));
    }

    private void keep() {
        Tarjetas.Card card = typed();
        if (card.last.length() != 4) {
            Toast.makeText(this, t("Escribe los 4 \u00faltimos n\u00fameros", "Type the last 4 digits"), Toast.LENGTH_LONG).show();
            return;
        }
        // la misma tarjeta otra vez no se repite: se elige la que ya estaba
        List<Tarjetas.Card> old = Tarjetas.all(this, store);
        int same = -1;
        for (int i = 0; i < old.size(); i++) if (old.get(i).type.equals(card.type) && old.get(i).last.equals(card.last)) same = i;
        if (same < 0) Tarjetas.add(this, store, card);
        else Tarjetas.prefs(this, store).edit().putInt("actual", same).apply();
        last.setText("");
        name.setText("");
        balance.setText("");
        PagosWidget.draw(getApplicationContext());
        Toast.makeText(this, t("Tarjeta guardada", "Card saved"), Toast.LENGTH_SHORT).show();
        // directa al panel grande, que la presenta girando
        startActivity(new Intent(this, PagosPantalla.class).putExtra("foto", photo)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }

    private void list() {
        saved.removeAllViews();
        for (final Tarjetas.Card card : Tarjetas.all(this, store)) {
            ImageView art = new ImageView(this);
            art.setAdjustViewBounds(true);
            art.setImageBitmap(picture(card));
            saved.addView(art, lp(-1, -2, 14));
            saved.addView(pill(t("Borrar la tarjeta ", "Delete card ") + card.last, new View.OnClickListener() {
                public void onClick(View v) {
                    Tarjetas.delete(PagosActivity.this, store, card.id);
                    PagosWidget.draw(getApplicationContext());
                    list();
                }
            }), lp(-1, -2, 6));
        }
    }
}

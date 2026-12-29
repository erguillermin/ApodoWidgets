package com.blackbearblan.widgets.w.pagos;

import android.app.Activity;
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
        d = getResources().getDisplayMetrics().density;
        getWindow().setStatusBarColor(0xFF191B1F);
        getWindow().setNavigationBarColor(0xFF191B1F);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(px(20), px(16), px(20), px(28));
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF191B1F);
        scroll.setFitsSystemWindows(true);
        scroll.addView(page);

        page.addView(text(t("Tus tarjetas", "Your cards"), 24, 0xFFFFFFFF));
        page.addView(text(t("Solo hacen falta los 4 \u00faltimos n\u00fameros. No escribas el n\u00famero entero ni el c\u00f3digo de detr\u00e1s.",
            "Only the last 4 digits are needed. Do not type the full number or the security code."), 13, 0x99FFFFFF), lp(-1, -2, 6));
        shown = new ImageView(this);
        shown.setAdjustViewBounds(true);
        page.addView(shown, lp(-1, -2, 14));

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
            LinearLayout.LayoutParams each = new LinearLayout.LayoutParams(0, -2, 1);
            if (i > 0) each.leftMargin = px(6);
            row.addView(kinds[i], each);
        }
        page.addView(row, lp(-1, -2, 14));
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

        page.addView(text(t("Tarjeta (menos = m\u00e1s transparente)", "Card (lower = more see-through)"), 14, 0xFFFFFFFF), lp(-1, -2, 22));
        SeekBar bar = new SeekBar(this);
        bar.setMax(100);
        bar.setProgress(Tarjetas.opacity(this));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                if (!user) return;
                Tarjetas.prefs(PagosActivity.this).edit().putInt("opacidad", value).apply();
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
        back.setProgress(Tarjetas.backdrop(this));
        back.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                if (!user) return;
                Tarjetas.prefs(PagosActivity.this).edit().putInt("fondo", value).apply();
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
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tipo", kind);
    }

    @Override protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        show();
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
        Tarjetas.card(new Canvas(b), new RectF(2, 2, 678, 427), card, Tarjetas.opacity(this), en);
        return b;
    }

    private void show() {
        if (shown == null || name == null) return;
        for (int i = 0; i < kinds.length; i++) {
            kinds[i].setBackground(round(i == kind ? 0xF0FFFFFF : 0x24FFFFFF, 26));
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
        Tarjetas.add(this, card);
        last.setText("");
        name.setText("");
        balance.setText("");
        PagosWidget.draw(getApplicationContext());
        list();
        show();
        Toast.makeText(this, t("Tarjeta guardada", "Card saved"), Toast.LENGTH_LONG).show();
    }

    private void list() {
        saved.removeAllViews();
        for (final Tarjetas.Card card : Tarjetas.all(this)) {
            ImageView art = new ImageView(this);
            art.setAdjustViewBounds(true);
            art.setImageBitmap(picture(card));
            saved.addView(art, lp(-1, -2, 14));
            saved.addView(pill(t("Borrar la tarjeta ", "Delete card ") + card.last, new View.OnClickListener() {
                public void onClick(View v) {
                    Tarjetas.delete(PagosActivity.this, card.id);
                    PagosWidget.draw(getApplicationContext());
                    list();
                }
            }), lp(-1, -2, 6));
        }
    }
}

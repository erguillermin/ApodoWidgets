package com.blackbearblan.widgets.w.musica;

import android.graphics.Color;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;
import com.blackbearblan.widgets.Estilo;
import android.app.Activity;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** Ajustes del reproductor tarjeta: fondo, color de letra y sombra. */
public class TarjetaActivity extends Activity {
    private Estilo e;
    private FrameLayout stage;
    private LinearLayout player;
    private TextView song, singer;
    private ImageView note;

    private void preview() {
        SharedPreferences p = TarjetaWidget.prefs(this);
        boolean light = p.getBoolean("white", false);
        int fill = (p.getInt("opacity", 100) * 255 / 100) << 24 | (light ? 0x1D222C : 0xF4F5F7);
        player.setBackground(e.shape(fill, 18, e.stroke()));
        player.setElevation(e.px(p.getInt("shadow", 50) / 8f));
        song.setTextColor(light ? Color.WHITE : 0xFF11151C);
        singer.setTextColor(light ? 0xFF8A92A3 : 0xFF525A6B);
        note.setColorFilter(light ? Color.WHITE : 0xFF11151C);
        stage.removeAllViews();
        stage.addView(TarjetaWidget.views(this, 300, Now.read(this)).apply(this, stage),
            new FrameLayout.LayoutParams(-1, e.px(160)));
    }

    private void slider(LinearLayout box, final String text, final String key, int fallback) {
        int value = TarjetaWidget.prefs(this).getInt(key, fallback);
        final TextView t = e.caption(box, text + ": " + value + "%");
        ((LinearLayout.LayoutParams) t.getLayoutParams()).topMargin = e.px(20);
        e.bar(box, 100, value, new Estilo.Slide() {
            public void on(int v) {
                TarjetaWidget.prefs(TarjetaActivity.this).edit().putInt(key, v).apply();
                t.setText(text + ": " + v + "%");
                preview();
            }
            public void done() { TarjetaWidget.draw(TarjetaActivity.this); }
        });
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Reproductor tarjeta", "Fondo, letras y sombra");

        Now now = Now.read(this);
        player = e.card(page);
        LinearLayout row = e.row();
        ImageView art = new ImageView(this);
        GradientDrawable cover = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] {Estilo.RED, 0xFF3A5FF0});
        cover.setCornerRadius(e.px(14));
        art.setBackground(cover);
        if (now != null && now.art != null) {
            art.setImageBitmap(now.art);
            art.setScaleType(ImageView.ScaleType.CENTER_CROP);
            art.setClipToOutline(true);
        }
        row.addView(art, e.px(64), e.px(64));
        LinearLayout texts = e.column();
        boolean playing = now != null && now.title != null && !now.title.isEmpty();
        song = e.text(playing ? now.title : "T\u00edtulo de la canci\u00f3n", 14.5f, e.ink, true);
        singer = e.text(playing ? now.artist : "Artista", 12, e.soft, false);
        song.setSingleLine(true);
        singer.setSingleLine(true);
        texts.addView(song);
        texts.addView(singer);
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(0, -2, 1);
        wide.setMargins(e.px(12), 0, e.px(10), 0);
        row.addView(texts, wide);
        note = e.icon(com.blackbearblan.widgets.R.drawable.es_music, e.ink);
        row.addView(note, e.px(24), e.px(24));
        player.addView(row);
        int done = playing && now.duration > 0 ? (int) (now.position * 100 / now.duration) : 42;
        e.bar(player, 100, done, new Estilo.Slide() {
            public void on(int v) {}
            public void done() {}
        }).setEnabled(false);

        LinearLayout sheet = e.sheet(page);
        e.add(sheet, e.text("Letras", 14.5f, e.ink, true), 0, 12);
        e.chips(sheet, new String[] {"Blancas", "Negras"}, TarjetaWidget.prefs(this).getBoolean("white", false) ? 0 : 1,
            new Estilo.Pick() {
                public void on(int i) {
                    TarjetaWidget.prefs(TarjetaActivity.this).edit().putBoolean("white", i == 0).apply();
                    preview();
                    TarjetaWidget.draw(TarjetaActivity.this);
                }
            });
        slider(sheet, "Opacidad del fondo", "opacity", 100);
        slider(sheet, "Sombra", "shadow", 50);
        TextView keep = e.button(sheet, "Guardar", new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        ((LinearLayout.LayoutParams) keep.getLayoutParams()).topMargin = e.px(26);
        e.section(sheet, "As\u00ed queda el widget", null, null);
        stage = new FrameLayout(this) {
            @Override public boolean onInterceptTouchEvent(android.view.MotionEvent m) { return true; }
        };
        stage.setTag("preview");
        e.add(sheet, stage, 0, 0);
        preview();
    }

    @Override protected void onPause() {
        super.onPause();
        TarjetaWidget.draw(this);
    }
}

package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class StyleActivity extends Activity {
    private static final int[] COLORS = {0xFF11151C, 0xFF1D2430, 0xFF3A5FF0, 0xFFD83A5E, 0xFFF2A93B, 0xFFFFFFFF};
    private int color, alpha, cards, letters;
    private GradientDrawable preview, inner;
    private TextView sampleTitle, sampleSub;

    private void paint() {
        preview.setColor((color & 0xFFFFFF) | ((alpha * 255 / 100) << 24));
        inner.setColor((cards * 255 / 100) << 24 | 0x111318);
        boolean pale = letters == 2 || letters == 0 && cards < 30 && Style.pale(color, alpha);
        sampleTitle.setTextColor(pale ? 0xFF11151C : Color.WHITE);
        sampleSub.setTextColor(pale ? 0xCC11151C : 0xB3FFFFFF);
    }

    private void refresh(String key) {
        ComponentName name = new ComponentName(this, key);
        int[] ids = AppWidgetManager.getInstance(this).getAppWidgetIds(name);
        if (ids.length > 0)
            sendBroadcast(new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(name)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        final String key = getIntent().getStringExtra("widget");
        if (key == null) { finish(); return; }
        final SharedPreferences p = getSharedPreferences("style", 0);
        color = p.getInt("c_" + key, 0xFF111318);
        alpha = p.getInt("a_" + key, 55);
        letters = p.getInt("l_" + key, 0);
        boolean hasCards = false;
        for (android.appwidget.AppWidgetProviderInfo info : AppWidgetManager.getInstance(this).getInstalledProviders())
            if (info.provider.getPackageName().equals(getPackageName()) && info.provider.getClassName().equals(key))
                hasCards = Style.hasCards(info.initialLayout);
        cards = p.getInt("k_" + key, hasCards ? 50 : 0);
        final Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Personalizar fondo", getIntent().getStringExtra("name"));

        FrameLayout wall = new FrameLayout(this);
        GradientDrawable sky = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] {0xFF3B4A5A, 0xFF0F1117});
        sky.setCornerRadius(e.px(18));
        wall.setBackground(sky);
        LinearLayout sample = e.column();
        sample.setPadding(e.px(20), e.px(20), e.px(20), e.px(20));
        sampleTitle = e.text("Vista previa del widget", 14.5f, Color.WHITE, true);
        sampleSub = e.text("As\u00ed quedar\u00e1 en tu pantalla", 12, 0xB3FFFFFF, false);
        sample.addView(sampleTitle);
        sample.addView(sampleSub);
        preview = e.shape(0, 18, 0x40FFFFFF);
        inner = e.shape(0, 12, 0);
        android.graphics.drawable.LayerDrawable both = new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[] {preview, inner});
        both.setLayerInset(1, e.px(10), e.px(10), e.px(10), e.px(10));
        sample.setBackground(both);
        wall.addView(sample, new FrameLayout.LayoutParams(e.px(280), -2, android.view.Gravity.CENTER));
        page.addView(wall, e.lp(-1, e.px(190), 0, 0));
        paint();

        LinearLayout sheet = e.sheet(page);
        e.add(sheet, e.text("Color de fondo", 14.5f, e.ink, true), 0, 14);
        int on = -1;
        for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == color) on = i;
        final Estilo.Chips[] box = new Estilo.Chips[1];
        e.dots(sheet, COLORS, on, COLORS.length, new Estilo.Pick() {
            public void on(int i) {
                color = COLORS[i];
                // un color claro con tarjeta oscura encima no se veria claro
                if (Style.pale(color, 100)) { cards = 0; if (box[0] != null) box[0].mark(1); }
                paint();
            }
        });
        final TextView label = e.caption(sheet, "Opacidad: " + alpha + "%");
        ((LinearLayout.LayoutParams) label.getLayoutParams()).topMargin = e.px(24);
        e.bar(sheet, 100, alpha, new Estilo.Slide() {
            public void on(int value) {
                alpha = value;
                label.setText("Opacidad: " + value + "%");
                paint();
            }
            public void done() {}
        });
        final int dark = cards > 0 ? cards : 50;
        Estilo.Chips chips = e.chips(sheet, new String[] {"Tarjeta oscura: s\u00ed", "Tarjeta oscura: no"}, cards > 0 ? 0 : 1,
            new Estilo.Pick() {
                public void on(int i) { cards = i == 0 ? dark : 0; paint(); }
            });
        box[0] = chips;
        ((LinearLayout.LayoutParams) chips.view.getLayoutParams()).topMargin = e.px(14);
        {
            Estilo.Chips text = e.chips(sheet, new String[] {"Letra: auto", "Letra blanca", "Letra negra"}, letters,
                new Estilo.Pick() {
                    public void on(int i) { letters = i; paint(); }
                });
            ((LinearLayout.LayoutParams) text.view.getLayoutParams()).topMargin = e.px(14);
        }
        TextView keep = e.button(sheet, "Guardar", new View.OnClickListener() {
            public void onClick(View v) {
                p.edit().putInt("c_" + key, color).putInt("a_" + key, alpha).putInt("k_" + key, cards).putInt("l_" + key, letters).apply();
                refresh(key);
                finish();
            }
        });
        ((LinearLayout.LayoutParams) keep.getLayoutParams()).topMargin = e.px(22);
        e.ghost(sheet, "Volver al dise\u00f1o original", new View.OnClickListener() {
            public void onClick(View v) {
                p.edit().remove("c_" + key).remove("a_" + key).remove("k_" + key).remove("l_" + key).apply();
                refresh(key);
                finish();
            }
        });
    }
}

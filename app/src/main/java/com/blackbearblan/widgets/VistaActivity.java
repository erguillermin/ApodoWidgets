package com.blackbearblan.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** Ventana sobre el fondo de pantalla del telefono: el widget que vas a anadir y los que ya tienes. */
public class VistaActivity extends Activity {
    private boolean placed;
    private int index;
    private float d;
    private boolean en;
    private List<AppWidgetProviderInfo> all, mine;
    private FrameLayout stage;
    private TextView title, count, add, first, second;
    private LinearLayout arrows;

    private String t(String es, String english) { return en ? english : es; }

    private int px(float v) { return Math.round(v * d); }

    private GradientDrawable round(int color, float radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * d);
        return g;
    }

    private TextView text(String s, int size, int color) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        return v;
    }

    private TextView pill(String s, View.OnClickListener click) {
        TextView v = text(s, 14, 0xFFFFFFFF);
        v.setPadding(px(18), px(9), px(18), px(9));
        v.setOnClickListener(click);
        return v;
    }

    private void tone(TextView v, boolean on) {
        v.setBackground(round(on ? 0xF0FFFFFF : 0x66000000, 22));
        v.setTextColor(on ? 0xFF15171C : 0xFFFFFFFF);
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        d = getResources().getDisplayMetrics().density;
        en = Lang.english(this);
        getWindow().setStatusBarColor(0);
        getWindow().setNavigationBarColor(0);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setFitsSystemWindows(true);
        page.setPadding(px(16), px(12), px(16), px(16));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        first = pill(t("Para a\u00f1adir", "To add"), new View.OnClickListener() {
            public void onClick(View v) { turn(false); }
        });
        second = pill(t("Puestos", "Placed"), new View.OnClickListener() {
            public void onClick(View v) { turn(true); }
        });
        top.addView(first);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-2, -2);
        gap.leftMargin = px(8);
        top.addView(second, gap);
        top.addView(new FrameLayout(this), new LinearLayout.LayoutParams(0, 1, 1));
        android.widget.ImageView close = new android.widget.ImageView(this);
        close.setImageResource(R.drawable.es_bajar);
        close.setPadding(px(10), px(10), px(10), px(10));
        GradientDrawable ring = round(0x40000000, 22);
        ring.setStroke(px(1), 0x59FFFFFF);
        close.setBackground(ring);
        close.setContentDescription(t("Cerrar", "Close"));
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        top.addView(close, px(42), px(42));
        page.addView(top, -1, -2);

        stage = new FrameLayout(this);
        page.addView(stage, new LinearLayout.LayoutParams(-1, 0, 1));
        title = text("", 16, 0xFFFFFFFF);
        title.setShadowLayer(6, 0, 1, 0xCC000000);
        page.addView(title, -1, -2);
        arrows = new LinearLayout(this);
        arrows.setGravity(Gravity.CENTER);
        arrows.setPadding(0, px(8), 0, 0);
        TextView back = pill("\u2039", new View.OnClickListener() {
            public void onClick(View v) { move(-1); }
        });
        TextView next = pill("\u203a", new View.OnClickListener() {
            public void onClick(View v) { move(1); }
        });
        tone(back, false);
        tone(next, false);
        count = text("", 13, 0xFFFFFFFF);
        count.setShadowLayer(6, 0, 1, 0xCC000000);
        add = pill(t("A\u00f1adir al escritorio", "Add to home screen"), new View.OnClickListener() {
            public void onClick(View v) { pin(); }
        });
        tone(add, true);
        arrows.addView(back);
        arrows.addView(count, px(64), -2);
        arrows.addView(next);
        LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(-2, -2);
        wide.leftMargin = px(12);
        arrows.addView(add, wide);
        page.addView(arrows, -1, -2);
        setContentView(page);
        page.setAlpha(0);
        page.setScaleX(.92f);
        page.setScaleY(.92f);
        page.animate().alpha(1).scaleX(1).scaleY(1).setDuration(320).setInterpolator(new DecelerateInterpolator());
    }

    @Override protected void onResume() {
        super.onResume();
        all = WidgetGallery.all(this);
        mine = new ArrayList<AppWidgetProviderInfo>();
        AppWidgetManager m = AppWidgetManager.getInstance(this);
        for (AppWidgetProviderInfo p : m.getInstalledProviders())
            if (p.provider.getPackageName().equals(getPackageName())
                    && m.getAppWidgetIds(new ComponentName(getPackageName(), p.provider.getClassName())).length > 0) mine.add(p);
        show();
    }

    private void turn(boolean which) {
        placed = which;
        show();
    }

    private void move(int step) {
        if (all.isEmpty()) return;
        index = (index + step + all.size()) % all.size();
        show();
    }

    private void show() {
        tone(first, !placed);
        tone(second, placed);
        stage.removeAllViews();
        arrows.setVisibility(placed ? View.GONE : View.VISIBLE);
        if (placed) {
            title.setText(mine.isEmpty() ? "" : t("Tus widgets de Newidget", "Your Newidget widgets"));
            if (mine.isEmpty()) {
                TextView none = text(t("Todav\u00eda no tienes ning\u00fan widget de Newidget puesto.", "You have no Newidget widgets yet."), 15, 0xFFFFFFFF);
                none.setBackground(round(0x99000000, 18));
                none.setPadding(px(18), px(16), px(18), px(16));
                stage.addView(none, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
                return;
            }
            LinearLayout list = new LinearLayout(this);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(0, px(10), 0, px(10));
            for (AppWidgetProviderInfo p : mine) add(list, p);
            ScrollView scroll = new ScrollView(this);
            scroll.addView(list);
            stage.addView(scroll, -1, -1);
            return;
        }
        if (all.isEmpty()) return;
        index = Math.min(index, all.size() - 1);
        AppWidgetProviderInfo p = all.get(index);
        title.setText(WidgetGallery.name(this, p));
        count.setText((index + 1) + " / " + all.size());
        LinearLayout middle = new LinearLayout(this);
        middle.setOrientation(LinearLayout.VERTICAL);
        middle.setGravity(Gravity.CENTER);
        add(middle, p);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(middle);
        stage.addView(scroll, -1, -1);
        middle.setAlpha(0);
        middle.animate().alpha(1).setDuration(200);
    }

    private void add(LinearLayout into, AppWidgetProviderInfo p) {
        View shot = WidgetGallery.preview(this, p);
        if (shot == null) return;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = px(12);
        into.addView(shot, lp);
    }

    private void pin() {
        if (all.isEmpty()) return;
        AppWidgetManager m = AppWidgetManager.getInstance(this);
        if (Build.VERSION.SDK_INT >= 26 && m.isRequestPinAppWidgetSupported()) m.requestPinAppWidget(all.get(index).provider, Muestra.extras(this, all.get(index)), null);
        else Toast.makeText(this, t("A\u00f1\u00e1delo desde el men\u00fa de widgets", "Add it from the widgets menu"), Toast.LENGTH_LONG).show();
    }
}

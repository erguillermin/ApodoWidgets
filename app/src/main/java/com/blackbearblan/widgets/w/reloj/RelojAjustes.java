package com.blackbearblan.widgets.w.reloj;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Elegir el color de neon del reloj. */
public class RelojAjustes extends Activity {
    private int id, d;
    private ImageView sample;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(22 * d, 34 * d, 22 * d, 34 * d);
        TextView title = new TextView(this);
        title.setText("Color de ne\u00f3n");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        box.addView(title);
        sample = new ImageView(this);
        box.addView(sample, new LinearLayout.LayoutParams(-1, 280 * d));

        LinearLayout row = null;
        for (int i = 0; i < RelojArte.COLORS.length; i++) {
            if (i % 4 == 0) {
                row = new LinearLayout(this);
                box.addView(row);
            }
            final int tone = i;
            TextView t = new TextView(this);
            t.setText(RelojArte.NAMES[i]);
            t.setGravity(Gravity.CENTER);
            t.setTextColor(0xFF0B0914);
            t.setTextSize(13);
            t.setBackground(round(RelojArte.COLORS[i]));
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { choose(tone); }
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 50 * d, 1);
            p.setMargins(4 * d, 8 * d, 4 * d, 0);
            row.addView(t, p);
        }
        TextView done = new TextView(this);
        done.setText("Listo");
        done.setTextSize(17);
        done.setTextColor(Color.WHITE);
        done.setGravity(Gravity.CENTER);
        done.setBackground(round(0xFF2A2342));
        done.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 52 * d);
        p.topMargin = 22 * d;
        box.addView(done, p);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF000000);
        scroll.addView(box);
        setContentView(scroll);
        sample.setImageBitmap(picture(RelojWidget.tone(this, id)));
        if (id != 0) setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
    }

    private android.graphics.Bitmap picture(int tone) {
        return new RelojArte(this, tone, 600).frame(305, 60, 0, "ALARMA", "07:30", 1, true);
    }

    private void choose(int tone) {
        SharedPreferences.Editor e = RelojWidget.prefs(this).edit();
        if (id != 0) e.putInt("c" + id, tone);
        else {
            // desde el menu de la app: vale para todos los relojes
            e.clear().putInt("c", tone);
        }
        e.apply();
        sample.setImageBitmap(picture(tone));
        RelojWidget.refresh(this);
    }

    private GradientDrawable round(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(25 * d);
        return g;
    }
}

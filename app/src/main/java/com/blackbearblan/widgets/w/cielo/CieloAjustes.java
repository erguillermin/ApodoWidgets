package com.blackbearblan.widgets.w.cielo;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.blackbearblan.widgets.Estilo;

/** Ajustes del widget del tiempo: cuanto se ve el fondo. */
public class CieloAjustes extends Activity {
    private int alpha;

    private static String label(int alpha) {
        return Cielo.s("Opacidad del fondo: ", "Background opacity: ") + Math.round(alpha * 100 / 255f) + "%";
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        alpha = Cielo.alpha(this);
        Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, Cielo.s("El tiempo", "Weather"), Cielo.s("Ajustes del widget", "Widget settings"));
        LinearLayout sheet = e.sheet(page);
        final TextView clear = e.caption(sheet, label(alpha));
        e.bar(sheet, 255, alpha, new Estilo.Slide() {
            public void on(int value) {
                alpha = value;
                clear.setText(label(value));
            }
            public void done() {}
        });
        e.add(sheet, e.text(Cielo.s("0% es transparente y 100% es negro.", "0% is transparent and 100% is black."), 12, e.soft, false), 10, 0);
        TextView keep = e.button(sheet, Cielo.s("Guardar", "Save"), new View.OnClickListener() {
            public void onClick(View v) {
                Cielo.prefs(CieloAjustes.this).edit().putInt("alpha", alpha).apply();
                CieloWidget.redraw(getApplicationContext());
                finish();
            }
        });
        ((LinearLayout.LayoutParams) keep.getLayoutParams()).topMargin = e.px(26);
    }
}

package com.blackbearblan.widgets.w.cielo;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.blackbearblan.widgets.Estilo;

/** Ajustes del widget del tiempo: cuanto se ve el fondo. */
public class CieloAjustes extends Activity {
    private int alpha;
    private boolean moving;

    private static String label(int alpha) {
        return Cielo.s("Opacidad del fondo: ", "Background opacity: ") + Math.round(alpha * 100 / 255f) + "%";
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        alpha = Cielo.alpha(this);
        moving = Cielo.moving(this);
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
        e.add(sheet, e.text(Cielo.s("Movimiento", "Motion"), 14.5f, e.ink, true), 26, 12);
        e.chips(sheet, new String[] {Cielo.s("Siempre", "Always"), Cielo.s("Apagado", "Off")}, moving ? 0 : 1, new Estilo.Pick() {
            public void on(int i) { moving = i == 0; }
        });
        e.add(sheet, e.text(Cielo.s("En \u00abSiempre\u00bb gasta m\u00e1s bater\u00eda y deja un aviso fijo. Si se para, "
            + "permite la actividad en segundo plano.", "\"Always\" uses more battery and keeps a notification. If it stops, "
            + "allow background activity."), 12, e.soft, false), 10, 0);
        TextView allow = e.button(sheet, Cielo.s("Permitir en segundo plano", "Allow in background"), new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
            }
        });
        ((LinearLayout.LayoutParams) allow.getLayoutParams()).topMargin = e.px(14);
        TextView keep = e.button(sheet, Cielo.s("Guardar", "Save"), new View.OnClickListener() {
            public void onClick(View v) {
                Cielo.prefs(CieloAjustes.this).edit().putInt("alpha", alpha).putBoolean("moving", moving).apply();
                CieloWidget.redraw(getApplicationContext());
                if (moving) CieloServicio.start(CieloAjustes.this);
                else stopService(new Intent(CieloAjustes.this, CieloServicio.class));
                finish();
            }
        });
        ((LinearLayout.LayoutParams) keep.getLayoutParams()).topMargin = e.px(26);
    }
}

package com.blackbearblan.widgets.w.clima;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.blackbearblan.widgets.Estilo;

/** Ajustes de Clima MOV: widget A o B, opacidad y movimiento. */
public class ClimaAjustes extends Activity {
    private int alpha, tone;
    private boolean moving, door;

    private static String label(int alpha) {
        return Datos.s("Opacidad del fondo: ", "Background opacity: ") + Math.round(alpha * 100 / 255f) + "%";
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        alpha = Datos.alpha(this);
        moving = Datos.moving(this);
        door = Datos.door(this);
        tone = Datos.tone(this);
        Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Clima MOV", Datos.s("Ajustes del widget", "Widget settings"));
        LinearLayout sheet = e.sheet(page);
        e.add(sheet, e.text(Datos.s("Tipo de ventana", "Window type"), 14.5f, e.ink, true), 0, 12);
        e.chips(sheet, new String[] {"Widget A", "Widget B"}, door ? 1 : 0, new Estilo.Pick() {
            public void on(int i) { door = i == 1; }
        });
        e.add(sheet, e.text(Datos.s("A: la ventana se encoge. B: puerta corredera.", "A: the window shrinks. B: sliding door."),
            12, e.soft, false), 10, 0);
        final TextView clear = e.caption(sheet, label(alpha));
        e.bar(sheet, 255, alpha, new Estilo.Slide() {
            public void on(int value) {
                alpha = value;
                clear.setText(label(value));
            }
            public void done() {}
        });
        e.add(sheet, e.text(Datos.s("Color de los textos", "Text colour"), 14.5f, e.ink, true), 26, 12);
        e.chips(sheet, new String[] {Datos.s("Autom\u00e1tico", "Automatic"), Datos.s("Blanco", "White"),
            Datos.s("Negro", "Black")}, tone, new Estilo.Pick() {
            public void on(int i) { tone = i; }
        });
        e.add(sheet, e.text(Datos.s("En autom\u00e1tico, con el fondo transparente se adapta a tu fondo de pantalla.",
            "Automatic adapts to your wallpaper when the background is transparent."), 12, e.soft, false), 10, 0);
        e.add(sheet, e.text(Datos.s("Movimiento", "Motion"), 14.5f, e.ink, true), 26, 12);
        e.chips(sheet, new String[] {Datos.s("Siempre", "Always"), Datos.s("Apagado", "Off")}, moving ? 0 : 1, new Estilo.Pick() {
            public void on(int i) { moving = i == 0; }
        });
        e.add(sheet, e.text(Datos.s("En \u00abSiempre\u00bb gasta m\u00e1s bater\u00eda y deja un aviso fijo. Si se para, "
            + "permite la actividad en segundo plano.", "\"Always\" uses more battery and keeps a notification. If it stops, "
            + "allow background activity."), 12, e.soft, false), 10, 0);
        TextView allow = e.button(sheet, Datos.s("Permitir en segundo plano", "Allow in background"), new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
            }
        });
        ((LinearLayout.LayoutParams) allow.getLayoutParams()).topMargin = e.px(14);
        TextView keep = e.button(sheet, Datos.s("Guardar", "Save"), new View.OnClickListener() {
            public void onClick(View v) {
                Datos.prefs(ClimaAjustes.this).edit().putInt("alpha", alpha).putBoolean("moving", moving)
                    .putBoolean("door", door).putInt("tone", tone).apply();
                ClimaWidget.redraw(getApplicationContext());
                if (moving) ClimaServicio.start(ClimaAjustes.this);
                else stopService(new Intent(ClimaAjustes.this, ClimaServicio.class));
                finish();
            }
        });
        ((LinearLayout.LayoutParams) keep.getLayoutParams()).topMargin = e.px(26);
    }
}

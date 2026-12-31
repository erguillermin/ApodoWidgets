package com.blackbearblan.widgets.w.dias;

import com.blackbearblan.widgets.Estilo;
import android.Manifest;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** Ajustes del calendario deslizante: transparencia del fondo, color de letra y permiso. */
public class DiasAjustes extends Activity {
    private ImageView stage;
    private TextView allowTitle, allowSub, mark;

    private void preview() {
        stage.setImageBitmap(DiasWidget.picture(this, 320, 360));
        boolean ok = Dial.allowed(this);
        allowTitle.setText(com.blackbearblan.widgets.Lang.t(ok ? "Calendario permitido" : "Permitir ver mi calendario"));
        allowSub.setText(com.blackbearblan.widgets.Lang.t(ok ? "Se muestran tus eventos" : "Toca para dar permiso"));
        mark.setText(ok ? "\u2713" : "\u203a");
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int widget = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (widget != 0) setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widget));
        Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Calendario", "Fondo, letras y permiso");

        LinearLayout month = e.card(page);
        java.util.Calendar day = java.util.Calendar.getInstance();
        java.util.Locale es = java.util.Locale.getDefault();
        String title = new java.text.SimpleDateFormat("LLLL yyyy", es).format(day.getTime());
        e.add(month, e.text(title.substring(0, 1).toUpperCase(es) + title.substring(1), 14.5f, e.ink, true), 0, 12);
        String[] days = new String[5];
        for (int i = 0; i < days.length; i++) {
            days[i] = new java.text.SimpleDateFormat("EEE", es).format(day.getTime()).replace(".", "").toUpperCase(es)
                + "\n" + day.get(java.util.Calendar.DAY_OF_MONTH);
            day.add(java.util.Calendar.DATE, 1);
        }
        e.chips(month, days, 0, new Estilo.Pick() {
            public void on(int i) {}
        });

        mark = e.text("", 18, Estilo.GREEN, true);
        Estilo.Item allow = e.item(page, Estilo.GREEN, com.blackbearblan.widgets.R.drawable.es_cal, " ", " ", mark);
        allowTitle = allow.title;
        allowSub = allow.sub;
        allow.card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!Dial.allowed(DiasAjustes.this)) requestPermissions(new String[] {Manifest.permission.READ_CALENDAR}, 1);
            }
        });

        LinearLayout sheet = e.sheet(page);
        e.add(sheet, e.text("Letras", 14.5f, e.ink, true), 0, 12);
        e.chips(sheet, new String[] {"Blancas", "Oscuras"}, Dial.prefs(this).getBoolean("white", false) ? 0 : 1, new Estilo.Pick() {
            public void on(int i) {
                Dial.prefs(DiasAjustes.this).edit().putBoolean("white", i == 0).apply();
                preview();
                DiasWidget.draw(DiasAjustes.this);
            }
        });
        int value = Dial.prefs(this).getInt("opacity", 80);
        final TextView t = e.caption(sheet, "Opacidad del fondo: " + value + "%");
        ((LinearLayout.LayoutParams) t.getLayoutParams()).topMargin = e.px(24);
        e.bar(sheet, 100, value, new Estilo.Slide() {
            public void on(int v) {
                Dial.prefs(DiasAjustes.this).edit().putInt("opacity", v).apply();
                t.setText("Opacidad del fondo: " + v + "%");
                preview();
            }
            public void done() { DiasWidget.draw(DiasAjustes.this); }
        });
        TextView keep = e.button(sheet, "Guardar", new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        ((LinearLayout.LayoutParams) keep.getLayoutParams()).topMargin = e.px(24);

        e.section(sheet, "Vista previa", null, null);
        stage = new ImageView(this);
        stage.setAdjustViewBounds(true);
        stage.setPadding(e.px(12), e.px(12), e.px(12), e.px(12));
        GradientDrawable wall = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[] {0xFF6B7FA8, 0xFF3D3560, 0xFF14111F});
        wall.setCornerRadius(e.px(18));
        stage.setBackground(wall);
        e.add(sheet, stage, 0, 0);
        preview();
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        preview();
        DiasWidget.draw(this);
        // si Android ya no muestra la pregunta, se abre la ficha de la aplicacion
        if (!Dial.allowed(this) && !shouldShowRequestPermissionRationale(Manifest.permission.READ_CALENDAR))
            startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:" + getPackageName())));
    }

    @Override protected void onPause() {
        super.onPause();
        DiasWidget.draw(this);
    }
}

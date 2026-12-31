package com.blackbearblan.widgets;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/** Las dos pantallas principales: la lista de widgets (0) y los ajustes (1). */
public class MainActivity extends Activity {
    private int tab;
    private String drawn = "";

    /** Lo que se ve en la pantalla y puede cambiar desde otro menu. */
    private String look() {
        return Estilo.prefs(this).getString("theme", "") + Estilo.prefs(this).getInt("acento", 0) + Lang.choice(this)
            + Lugar.prefs(this).getString("city", "") + new java.io.File(getFilesDir(), "avatar.png").lastModified();
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        tab = state != null ? state.getInt("tab") : getIntent().getIntExtra("tab", 0);
        show();
        // solo al abrir la app desde su icono
        if (state == null && Intent.ACTION_MAIN.equals(getIntent().getAction())) Intro.show(this);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        tab = intent.getIntExtra("tab", 0);
        show();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("tab", tab);
    }

    // la foto, la ciudad o el color pueden haber cambiado en otra pantalla
    @Override protected void onRestart() {
        super.onRestart();
        // solo se repinta si algo ha cambiado, para no perder por donde ibas
        if (!look().equals(drawn)) show();
    }

    private void show() {
        drawn = look();
        Estilo e = new Estilo(this);
        LinearLayout page = e.screen(true, tab);
        View.OnClickListener gear = new View.OnClickListener() {
            public void onClick(View v) {
                tab = 1;
                show();
            }
        };
        if (tab == 1) {
            e.top(page, "Ajustes", gear);
            Ajustes.fill(e, page);
        } else if (tab == 2) {
            e.top(page, Lang.english(this) ? "Widget guide" : "Gu\u00eda de widgets", gear);
            Guia.fill(e, page);
        } else {
            e.top(page, "Men\u00fa Widgets", gear);
            WidgetGallery.fill(e, page);
        }
    }

    @Override public void onBackPressed() {
        if (tab != 0) {
            tab = 0;
            Dock.held = -1;
            show();
        } else super.onBackPressed();
    }
}

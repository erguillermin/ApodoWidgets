package com.blackbearblan.widgets.w.buzon;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import java.util.Set;

/** Lo que pasa al tocar una tarjeta: marcar la estrella o abrir ese correo en Gmail. */
public class BuzonAbrir extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String star = getIntent().getStringExtra("star");
        if (star != null) {
            Set<String> stars = Buzon.stars(this);
            if (!stars.remove(star)) stars.add(star);
            Buzon.prefs(this).edit().putStringSet("stars", stars).apply();
            BuzonWidget.draw(this);
        } else {
            startActivity(new Intent().setClassName(this, "com.blackbearblan.widgets.w.gml.MailOpen")
                .putExtra("subject", getIntent().getStringExtra("subject")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
        finish();
    }
}

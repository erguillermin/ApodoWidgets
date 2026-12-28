package com.blackbearblan.widgets.w.gml;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/** Abre Gmail buscando el correo tocado; si esa version no admite la busqueda, abre Gmail. */
public class MailOpen extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String subject = String.valueOf(getIntent().getStringExtra("subject")).replace("\"", " ");
        try {
            startActivity(new Intent(Intent.ACTION_SEARCH).setPackage("com.google.android.gm")
                .putExtra("query", "subject:\"" + subject + "\"").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            Intent gmail = getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
            if (gmail != null) startActivity(gmail);
            else Toast.makeText(this, com.blackbearblan.widgets.T.t("No encuentro la app de Gmail"), Toast.LENGTH_LONG).show();
        }
        finish();
    }
}

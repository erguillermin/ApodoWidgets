package com.blackbearblan.widgets;

import android.accounts.AccountManager;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class GmailSetupActivity extends Activity {
    private TextView status;

    private void button(LinearLayout box, String text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(click);
        box.addView(b);
    }

    private void show() {
        String account = GmailStore.prefs(this).getString("account", "");
        String granted = android.provider.Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        boolean ok = granted != null && granted.contains(getPackageName());
        status.setText("Permiso: " + (ok ? "activado" : "sin activar") + "\nCuenta: " + (account.isEmpty() ? "todas" : account)
            + "\n\nAparecen los correos que lleguen como aviso de Gmail.");
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 160, 48, 48);
        status = new TextView(this);
        status.setTextSize(18);
        box.addView(status);
        button(box, "1. Permitir leer avisos de Gmail", new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")); }
        });
        button(box, "2. Elegir mi cuenta de Gmail", new View.OnClickListener() {
            public void onClick(View v) {
                startActivityForResult(AccountManager.newChooseAccountIntent(null, null, new String[] {"com.google"}, null, null, null, null), 1);
            }
        });
        button(box, "Ver todas las cuentas", new View.OnClickListener() {
            public void onClick(View v) { choose(""); }
        });
        setContentView(box);
    }

    private void choose(String account) {
        GmailStore.prefs(this).edit().putString("account", account).apply();
        GmailStore.refresh(this);
        show();
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        if (result == RESULT_OK && data != null) choose(data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME));
    }

    @Override protected void onResume() {
        super.onResume();
        show();
        GmailStore.refresh(this);
    }
}

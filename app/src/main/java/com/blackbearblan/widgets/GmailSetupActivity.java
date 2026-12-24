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
            + "\nCorreos recogidos: " + GmailStore.count(this) + "\n\nAparecen los correos que lleguen como aviso de Gmail. Si el permiso sale en gris o dice ajuste restringido: toca Abrir permisos de la app, menu de tres puntos arriba, Permitir ajustes restringidos, y vuelve a tocar el boton 1.");
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int widgetId = getIntent().getIntExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (widgetId != 0)
            setResult(RESULT_OK, new android.content.Intent().putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 160, 48, 48);
        status = new TextView(this);
        status.setTextSize(18);
        box.addView(status);
        button(box, "1. Permitir leer avisos de Gmail", new View.OnClickListener() {
            public void onClick(View v) { openAccess(); }
        });
        button(box, "2. Elegir mi cuenta de Gmail", new View.OnClickListener() {
            public void onClick(View v) {
                startActivityForResult(AccountManager.newChooseAccountIntent(null, null, new String[] {"com.google"}, null, null, null, null), 1);
            }
        });
        button(box, "Ver todas las cuentas", new View.OnClickListener() {
            public void onClick(View v) { choose(""); }
        });
        button(box, "Abrir permisos de la app", new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:" + getPackageName())));
            }
        });
        box.setBackgroundColor(0xFF0B0914);
        status.setTextColor(0xFFF8FAFC);
        setContentView(box);
        if (state == null && getIntent().getBooleanExtra("direct", false) && !Perms.notificationsAllowed(this)) openAccess();
    }

    /** Abre directamente el interruptor de avisos de esta app. */
    private void openAccess() {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            try {
                startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                        new android.content.ComponentName(this, com.blackbearblan.widgets.w.rw.Mails.class).flattenToString()));
                return;
            } catch (android.content.ActivityNotFoundException ignored) {}
        }
        startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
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
        if (android.os.Build.VERSION.SDK_INT >= 24)
            android.service.notification.NotificationListenerService.requestRebind(
                new android.content.ComponentName(this, com.blackbearblan.widgets.w.rw.Mails.class));
        show();
        GmailStore.refresh(this);
    }
}

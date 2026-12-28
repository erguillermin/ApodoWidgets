package com.blackbearblan.widgets;

import android.accounts.AccountManager;
import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;

public class GmailSetupActivity extends Activity {
    private TextView status, state, inbox, disconnect;
    private EditText email, password;

    private boolean allowed() { return Perms.notificationsAllowed(this); }

    private void show() {
        String account = GmailStore.prefs(this).getString("account", "");
        boolean connected = Imap.connected(this);
        status.setText(com.blackbearblan.widgets.Lang.t("Permiso: ") + (allowed() ? com.blackbearblan.widgets.Lang.t("activado") : com.blackbearblan.widgets.Lang.t("sin activar")) + com.blackbearblan.widgets.Lang.t("\nCuenta: ") + (account.isEmpty() ? com.blackbearblan.widgets.Lang.t("todas") : account)
            + com.blackbearblan.widgets.Lang.t("\nCorreos recogidos: ") + GmailStore.count(this));
        String error = GmailStore.prefs(this).getString("imap_error", "");
        state.setText(connected ? com.blackbearblan.widgets.Lang.t("Bandeja conectada") : com.blackbearblan.widgets.Lang.t("Sin conectar"));
        inbox.setText(!connected ? "Solo se ven los correos que llegan como aviso"
            : GmailStore.prefs(this).getString("imap_user", "") + (error.isEmpty() ? "" : "\n" + error));
        disconnect.setVisibility(connected ? View.VISIBLE : View.GONE);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int widgetId = getIntent().getIntExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (widgetId != 0)
            setResult(RESULT_OK, new Intent().putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId));
        Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Tu correo", "Gmail en tus widgets");
        Estilo.Item now = e.item(page, Estilo.GREEN, R.drawable.es_mail, "Sin conectar", " ", null);
        this.state = now.title;
        inbox = now.sub;
        e.button(page, "Permitir leer avisos de Gmail", new View.OnClickListener() {
            public void onClick(View v) { openAccess(); }
        });
        e.ghost(page, "Elegir mi cuenta de Gmail", new View.OnClickListener() {
            public void onClick(View v) {
                startActivityForResult(AccountManager.newChooseAccountIntent(null, null, new String[] {"com.google"}, null, null, null, null), 1);
            }
        });
        e.section(page, "Ver toda mi bandeja", null, null);
        LinearLayout one = e.card(page);
        e.add(one, e.text("1. Crear contrase\u00f1a de aplicaci\u00f3n", 14.5f, e.ink, true), 0, 0);
        e.add(one, e.text("Se abre en Google", 12, e.soft, false), 4, 2);
        e.ghost(one, "Abrir Google", new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://myaccount.google.com/apppasswords")));
                } catch (android.content.ActivityNotFoundException ignored) {}
            }
        });
        LinearLayout two = e.card(page);
        e.add(two, e.text("2. Conectar mi bandeja", 14.5f, e.ink, true), 0, 12);
        email = e.field(two, "Tu correo de Gmail", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        email.setText(GmailStore.prefs(this).getString("imap_user", GmailStore.prefs(this).getString("account", "")));
        password = e.field(two, "C\u00f3digo de 16 letras", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        password.setTypeface(android.graphics.Typeface.DEFAULT);
        e.button(two, "Conectar mi bandeja", new View.OnClickListener() {
            public void onClick(View v) { connect(); }
        });
        disconnect = e.ghost(two, "Desconectar bandeja", new View.OnClickListener() {
            public void onClick(View v) {
                GmailStore.prefs(GmailSetupActivity.this).edit().remove("secret").remove("inbox").remove("imap_user")
                    .remove("imap_error").apply();
                GmailStore.refresh(GmailSetupActivity.this);
                show();
            }
        });
        e.section(page, "M\u00e1s opciones", null, null);
        status = e.add(page, e.text("", 12, e.soft, false), 0, 0);
        e.ghost(page, "Ver todas las cuentas", new View.OnClickListener() {
            public void onClick(View v) { choose(""); }
        });
        e.ghost(page, "Abrir permisos de la app", new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
            }
        });
        e.add(page, e.text("Si el permiso sale en gris: abre los permisos de la app, menu de tres puntos, Permitir ajustes restringidos.",
            12, e.soft, false), 12, 0);
        if (state == null && getIntent().getBooleanExtra("direct", false) && !allowed() && !Imap.connected(this)) openAccess();
    }

    private void connect() {
        String user = email.getText().toString().trim();
        String secret = password.getText().toString().replace(" ", "");
        if (!user.contains("@") || secret.length() != 16) {
            Toast.makeText(this, com.blackbearblan.widgets.Lang.t("Escribe tu correo y la contrase\u00f1a de 16 letras"), Toast.LENGTH_LONG).show();
            return;
        }
        try {
            GmailStore.prefs(this).edit().putString("imap_user", user).putString("secret", Secret.seal(secret))
                .remove("imap_error").apply();
        } catch (Exception e) {
            Toast.makeText(this, com.blackbearblan.widgets.Lang.t("Este tel\u00e9fono no permite guardar la contrase\u00f1a"), Toast.LENGTH_LONG).show();
            return;
        }
        password.setText("");
        inbox.setText("Conectando...");
        new Thread(new Runnable() {
            public void run() {
                final String error = Imap.sync(getApplicationContext());
                runOnUiThread(new Runnable() {
                    public void run() {
                        // si Google la rechaza, no se guarda
                        if (error != null && error.startsWith("Google")) {
                            GmailStore.prefs(GmailSetupActivity.this).edit().remove("secret").apply();
                            show();
                            inbox.setText(error);
                        } else show();
                        GmailStore.refresh(GmailSetupActivity.this);
                    }
                });
            }
        }).start();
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
        if (!account.isEmpty() && !Imap.connected(this)) email.setText(account);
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
        Imap.syncLater(getApplicationContext(), new Runnable() {
            public void run() {
                runOnUiThread(new Runnable() { public void run() { show(); } });
            }
        });
    }
}

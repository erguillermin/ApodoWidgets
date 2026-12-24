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
    private static final int AMBER = 0xFFF59E0B, DARK = 0xFF0B0914, PANEL = 0xFF1B152B, LIGHT = 0xFFF8FAFC;
    private TextView status, inbox, disconnect;
    private EditText email, password;
    private int d;

    private GradientDrawable pill(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * d);
        return g;
    }

    private TextView text(LinearLayout box, String s, int size, int color, boolean bold, int top) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        add(box, t, -2, top);
        return t;
    }

    private void add(LinearLayout box, View v, int height, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, height);
        p.topMargin = top * d;
        box.addView(v, p);
    }

    private TextView capsule(LinearLayout box, String s, int fill, int ink, View.OnClickListener click) {
        TextView t = text(box, s, 16, ink, true, 12);
        t.setGravity(android.view.Gravity.CENTER);
        t.setMinHeight(56 * d);
        t.setPadding(18 * d, 10 * d, 18 * d, 10 * d);
        t.setBackground(pill(fill, 30));
        t.setOnClickListener(click);
        return t;
    }

    private EditText field(LinearLayout box, String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setTypeface(android.graphics.Typeface.DEFAULT);
        e.setTextColor(LIGHT);
        e.setHintTextColor(0xFF9A9FAE);
        e.setBackground(pill(PANEL, 30));
        e.setPadding(22 * d, 0, 22 * d, 0);
        add(box, e, 56 * d, 12);
        return e;
    }

    private boolean allowed() { return Perms.notificationsAllowed(this); }

    private void show() {
        String account = GmailStore.prefs(this).getString("account", "");
        boolean connected = Imap.connected(this);
        status.setText("Permiso: " + (allowed() ? "activado" : "sin activar") + "\nCuenta: " + (account.isEmpty() ? "todas" : account)
            + "\nCorreos recogidos: " + GmailStore.count(this));
        String error = GmailStore.prefs(this).getString("imap_error", "");
        inbox.setText(!connected ? "Sin conectar: solo se ven los correos que llegan como aviso."
            : "Bandeja conectada: " + GmailStore.prefs(this).getString("imap_user", "") + (error.isEmpty() ? "" : "\n" + error));
        disconnect.setVisibility(connected ? View.VISIBLE : View.GONE);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        int widgetId = getIntent().getIntExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (widgetId != 0)
            setResult(RESULT_OK, new Intent().putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16 * d, 64 * d, 16 * d, 40 * d);

        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setContentDescription("Volver");
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setBackground(pill(PANEL, 30));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        box.addView(back, new LinearLayout.LayoutParams(72 * d, 48 * d));

        text(box, "Tu correo", 28, AMBER, true, 20);
        status = text(box, "", 18, LIGHT, false, 18);
        status.setBackground(pill(PANEL, 25));
        status.setPadding(22 * d, 20 * d, 22 * d, 20 * d);

        capsule(box, "Permitir leer avisos de Gmail", AMBER, DARK, new View.OnClickListener() {
            public void onClick(View v) { openAccess(); }
        });
        capsule(box, "Elegir mi cuenta de Gmail", PANEL, LIGHT, new View.OnClickListener() {
            public void onClick(View v) {
                startActivityForResult(AccountManager.newChooseAccountIntent(null, null, new String[] {"com.google"}, null, null, null, null), 1);
            }
        });
        capsule(box, "Ver todas las cuentas", PANEL, LIGHT, new View.OnClickListener() {
            public void onClick(View v) { choose(""); }
        });
        capsule(box, "Abrir permisos de la app", PANEL, LIGHT, new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
            }
        });
        text(box, "Si el permiso sale en gris: abre los permisos de la app, menu de tres puntos, Permitir ajustes restringidos.",
            13, 0xFF9A9FAE, false, 12).setPadding(22 * d, 0, 22 * d, 0);

        text(box, "Ver toda mi bandeja", 22, AMBER, true, 32);
        inbox = text(box, "", 15, LIGHT, false, 12);
        inbox.setBackground(pill(PANEL, 25));
        inbox.setPadding(22 * d, 18 * d, 22 * d, 18 * d);
        capsule(box, "1. Crear contrase\u00f1a de aplicaci\u00f3n", PANEL, LIGHT, new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://myaccount.google.com/apppasswords")));
                } catch (android.content.ActivityNotFoundException ignored) {}
            }
        });
        email = field(box, "Tu correo de Gmail", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        email.setText(GmailStore.prefs(this).getString("imap_user", GmailStore.prefs(this).getString("account", "")));
        password = field(box, "C\u00f3digo de 16 letras", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        capsule(box, "2. Conectar mi bandeja", AMBER, DARK, new View.OnClickListener() {
            public void onClick(View v) { connect(); }
        });
        disconnect = capsule(box, "Desconectar bandeja", 0x00000000, AMBER, new View.OnClickListener() {
            public void onClick(View v) {
                GmailStore.prefs(GmailSetupActivity.this).edit().remove("secret").remove("inbox").remove("imap_user")
                    .remove("imap_error").apply();
                GmailStore.refresh(GmailSetupActivity.this);
                show();
            }
        });
        ((GradientDrawable) disconnect.getBackground()).setStroke(d, AMBER);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(DARK);
        scroll.addView(box);
        setContentView(scroll);
        if (state == null && getIntent().getBooleanExtra("direct", false) && !allowed() && !Imap.connected(this)) openAccess();
    }

    private void connect() {
        String user = email.getText().toString().trim();
        String secret = password.getText().toString().replace(" ", "");
        if (!user.contains("@") || secret.length() != 16) {
            Toast.makeText(this, "Escribe tu correo y la contrase\u00f1a de 16 letras", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            GmailStore.prefs(this).edit().putString("imap_user", user).putString("secret", Secret.seal(secret))
                .remove("imap_error").apply();
        } catch (Exception e) {
            Toast.makeText(this, "Este tel\u00e9fono no permite guardar la contrase\u00f1a", Toast.LENGTH_LONG).show();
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

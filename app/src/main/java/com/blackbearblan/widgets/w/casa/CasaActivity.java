package com.blackbearblan.widgets.w.casa;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/** Ajustes de Mi casa: nombre, fotos y enlaces de cada habitacion. */
public class CasaActivity extends Activity {
    private final Map<String, EditText> fields = new LinkedHashMap<String, EditText>();
    private int room;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        // los enlaces son privados: que no salgan en capturas
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        room = saved != null ? saved.getInt("room") : Salas.room(this);
        build();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("room", room);
    }

    @Override
    protected void onPause() {
        super.onPause();
        keep();
        CasaWidget.refresh(this);
    }

    private void build() {
        fields.clear();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(20), dp(16), dp(30));
        page.addView(label(Salas.s("Mi casa", "My home"), 26, 0xFFFFFFFF));
        page.addView(label(Salas.s("Todo se guarda solo en este m\u00f3vil. Sin enlaces, los botones solo cambian el dibujo.",
            "Everything stays on this phone. Without links the buttons only change the picture."), 14, 0xFFB6B5BE));
        LinearLayout tabs = new LinearLayout(this);
        for (int i = 0; i < Salas.N; i++) {
            final int next = i;
            Button b = button(tabs, Salas.name(this, i), new View.OnClickListener() {
                public void onClick(View v) {
                    keep();
                    room = next;
                    build();
                }
            });
            b.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            b.setAlpha(i == room ? 1f : .5f);
        }
        page.addView(tabs);
        field(page, "name" + room, Salas.s("Nombre de la habitaci\u00f3n", "Room name"), false);

        title(page, Salas.s("Fotos", "Photos"));
        for (int i = 0; i < 2; i++) {
            final boolean on = i == 0;
            String state = Salas.file(this, room, on).exists() ? Salas.s(" (tuya)", " (yours)") : "";
            button(page, (on ? Salas.s("Elegir foto encendida", "Pick the lit photo") : Salas.s("Elegir foto apagada", "Pick the dark photo")) + state,
                new View.OnClickListener() {
                    public void onClick(View v) { pick(on); }
                });
        }
        button(page, Salas.s("Volver a las fotos de la app", "Use the app photos again"), new View.OnClickListener() {
            public void onClick(View v) {
                keep();
                Salas.file(CasaActivity.this, room, true).delete();
                Salas.file(CasaActivity.this, room, false).delete();
                Salas.forget();
                build();
            }
        });

        title(page, Salas.s("Enlaces de los ambientes", "Scene links"));
        for (int i = 0; i < Salas.SCENES; i++) link(page, "s" + room + "_" + i, Salas.sceneName(i));

        title(page, Salas.s("Aparatos", "Devices"));
        for (int i = 0; i < Salas.DEVICES; i++) {
            field(page, "dn" + room + "_" + i, Salas.deviceName(this, room, i), false);
            link(page, "don" + room + "_" + i, Salas.s("Enlace para encender", "Link to turn on"));
            link(page, "doff" + room + "_" + i, Salas.s("Enlace para apagar", "Link to turn off"));
        }
        button(page, Salas.s("Guardar", "Save"), new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0C1516);
        scroll.setFitsSystemWindows(true);
        scroll.addView(page);
        setContentView(scroll);
    }

    /** Guarda lo escrito. Un enlace que no sea https se descarta y se avisa. */
    private void keep() {
        SharedPreferences.Editor e = Salas.prefs(this).edit();
        boolean bad = false;
        for (Map.Entry<String, EditText> f : fields.entrySet()) {
            String v = f.getValue().getText().toString().trim();
            boolean link = f.getKey().startsWith("s") || f.getKey().startsWith("do");
            if (link && v.length() > 0 && !v.startsWith("https://")) bad = true;
            else e.putString(f.getKey(), v);
        }
        e.apply();
        if (bad) Toast.makeText(this, Salas.s("Los enlaces deben empezar por https://", "Links must start with https://"), Toast.LENGTH_LONG).show();
    }

    private void pick(boolean on) {
        keep();
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
        startActivityForResult(intent, on ? 1 : 2);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            Uri uri = data.getData();
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, o);
            in.close();
            o.inSampleSize = 1;
            while (Math.max(o.outWidth, o.outHeight) / o.inSampleSize > 1400) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            in = getContentResolver().openInputStream(uri);
            Bitmap b = BitmapFactory.decodeStream(in, null, o);
            in.close();
            File file = Salas.file(this, room, request == 1);
            FileOutputStream out = new FileOutputStream(file);
            b.compress(Bitmap.CompressFormat.JPEG, 92, out);
            out.close();
            Salas.forget();
            build();
        } catch (Exception e) {
            Toast.makeText(this, Salas.s("No he podido abrir la foto", "Could not open the photo"), Toast.LENGTH_LONG).show();
        }
    }

    private void link(LinearLayout into, String key, String hint) {
        field(into, key, hint, true);
    }

    private void field(LinearLayout into, String key, String hint, boolean url) {
        into.addView(label(hint, 13, 0xFF9AA5A5));
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setText(Salas.prefs(this).getString(key, ""));
        e.setTextSize(14);
        e.setTextColor(0xFFFFFFFF);
        e.setHintTextColor(0xFF667070);
        e.setHint(url ? "https://" : hint);
        if (url) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        fields.put(key, e);
        into.addView(e);
    }

    private void title(LinearLayout into, String text) {
        TextView t = label(text, 18, 0xFFFFFFFF);
        t.setPadding(0, dp(20), 0, dp(6));
        into.addView(t);
    }

    private Button button(LinearLayout into, String text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setOnClickListener(click);
        into.addView(b);
        return b;
    }

    private TextView label(String text, int size, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, dp(4), 0, dp(2));
        return t;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}

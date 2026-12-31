package com.blackbearblan.widgets.w.buzon;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.graphics.Matrix;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.blackbearblan.widgets.Estilo;
import com.blackbearblan.widgets.GmailSetupActivity;
import com.blackbearblan.widgets.Lang;
import com.blackbearblan.widgets.LugarActivity;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Ajustes del Buzon: foto, color, opacidad, Gmail y ubicacion. */
public class BuzonAjustes extends Activity {
    private ImageView stage;

    private void preview() { stage.setImageBitmap(BuzonWidget.picture(this, 320, 420)); }

    private void apply() {
        preview();
        BuzonWidget.draw(this);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int widget = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (widget != 0) setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widget));
        final Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Buz\u00f3n", "Foto, color y opacidad");
        LinearLayout sheet = e.sheet(page);
        e.button(sheet, "Elegir mi foto", new View.OnClickListener() {
            public void onClick(View v) {
                startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("image/*"), 1);
            }
        });
        e.add(sheet, e.text("Color del fondo", 14.5f, e.ink, true), 18, 12);
        e.chips(sheet, new String[] {"Blanco", "Negro"}, Buzon.dark(this) ? 1 : 0, new Estilo.Pick() {
            public void on(int i) {
                Buzon.prefs(BuzonAjustes.this).edit().putBoolean("dark", i == 1).apply();
                apply();
            }
        });
        int value = Buzon.opacity(this);
        final TextView t = e.caption(sheet, Lang.t("Opacidad del fondo") + ": " + value + "%");
        ((LinearLayout.LayoutParams) t.getLayoutParams()).topMargin = e.px(24);
        e.bar(sheet, 100, value, new Estilo.Slide() {
            public void on(int v) {
                Buzon.prefs(BuzonAjustes.this).edit().putInt("opacity", v).apply();
                t.setText(Lang.t("Opacidad del fondo") + ": " + v + "%");
                preview();
            }
            public void done() { BuzonWidget.draw(BuzonAjustes.this); }
        });
        e.ghost(sheet, "Configurar Gmail", new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(BuzonAjustes.this, GmailSetupActivity.class)); }
        });
        e.ghost(sheet, "Permisos y ubicaci\u00f3n", new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(BuzonAjustes.this, LugarActivity.class)); }
        });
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

    /** Se guarda una copia pequena y derecha de la foto elegida. */
    @Override protected void onActivityResult(int code, int result, Intent data) {
        if (code != 1 || result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = getContentResolver().openInputStream(data.getData());
            BitmapFactory.decodeStream(in, null, o);
            in.close();
            int sample = 1;
            while (Math.min(o.outWidth, o.outHeight) / (sample * 2) >= 200) sample *= 2;
            o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            in = getContentResolver().openInputStream(data.getData());
            Bitmap picture = BitmapFactory.decodeStream(in, null, o);
            in.close();
            int turn = 0;
            if (android.os.Build.VERSION.SDK_INT >= 24) {
                in = getContentResolver().openInputStream(data.getData());
                int way = new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
                in.close();
                turn = way == 6 ? 90 : way == 3 ? 180 : way == 8 ? 270 : 0;
            }
            int side = Math.min(picture.getWidth(), picture.getHeight());
            Matrix m = new Matrix();
            m.setScale(Math.min(1, 200f / side), Math.min(1, 200f / side));
            m.postRotate(turn);
            Bitmap square = Bitmap.createBitmap(picture, (picture.getWidth() - side) / 2, (picture.getHeight() - side) / 2, side, side, m, true);
            FileOutputStream out = new FileOutputStream(Buzon.photo(this));
            square.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
            apply();
        } catch (Exception ex) {
            Toast.makeText(this, Lang.t("No se ha podido leer esa foto"), Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onPause() {
        super.onPause();
        BuzonWidget.draw(this);
    }
}

package com.blackbearblan.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.*;
import com.blackbearblan.widgets.R;
import android.os.Bundle;
import java.io.*;

public class EditProfileActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        final SharedPreferences p = getSharedPreferences("perfil", 0);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 160, 48, 48);
        Button photo = new Button(this);
        photo.setText("Elegir foto de la galería");
        photo.setOnClickListener(new android.view.View.OnClickListener() {
            public void onClick(android.view.View x) {
                startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 1);
            }
        });
        final EditText name = new EditText(this);
        name.setHint("Tu nombre");
        name.setText(p.getString("name", ""));
        final EditText text = new EditText(this);
        text.setHint("Tu estado");
        text.setText(p.getString("text", ""));
        Button save = new Button(this);
        save.setText("Guardar");
        save.setOnClickListener(new android.view.View.OnClickListener() {
            public void onClick(android.view.View x) {
                p.edit().putString("name", name.getText().toString()).putString("text", text.getText().toString()).apply();
                ProfileBase.refreshAll(EditProfileActivity.this);
                finish();
            }
        });
        box.addView(photo);
        box.addView(name);
        box.addView(text);
        box.addView(save);
        setContentView(box);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        if (result != RESULT_OK || data == null) return;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = getContentResolver().openInputStream(data.getData());
            BitmapFactory.decodeStream(in, null, o);
            in.close();
            o.inSampleSize = Math.max(1, Math.min(o.outWidth, o.outHeight) / 320);
            o.inJustDecodeBounds = false;
            in = getContentResolver().openInputStream(data.getData());
            Bitmap src = BitmapFactory.decodeStream(in, null, o);
            in.close();
            // recorte cuadrado y circular
            int s = Math.min(src.getWidth(), src.getHeight());
            Bitmap out = Bitmap.createBitmap(240, 240, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            c.drawCircle(120, 120, 120, paint);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            int x = (src.getWidth() - s) / 2, y = (src.getHeight() - s) / 2;
            c.drawBitmap(src, new Rect(x, y, x + s, y + s), new Rect(0, 0, 240, 240), paint);
            FileOutputStream f = new FileOutputStream(new File(getFilesDir(), "avatar.png"));
            out.compress(Bitmap.CompressFormat.PNG, 100, f);
            f.close();
            ProfileBase.refreshAll(this);
            Toast.makeText(this, "Foto guardada", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo cargar esa imagen", Toast.LENGTH_LONG).show();
        }
    }
}

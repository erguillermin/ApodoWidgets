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
    private ImageView avatar;

    private void slider(final Estilo e, LinearLayout box, final String text, final String key, int fallback,
                        final SharedPreferences p) {
        final TextView t = e.caption(box, text + ": " + p.getInt(key, fallback) + "%");
        e.bar(box, 100, p.getInt(key, fallback), new Estilo.Slide() {
            public void on(int value) {
                p.edit().putInt(key, value).apply();
                t.setText(text + ": " + value + "%");
            }
            public void done() { ProfileBase.refreshAll(EditProfileActivity.this); }
        });
    }

    private void showPhoto() {
        Bitmap photo = BitmapFactory.decodeFile(new File(getFilesDir(), "avatar.png").getPath());
        if (photo != null) avatar.setImageBitmap(photo);
        else avatar.setImageResource(R.drawable.pf_empty);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        final SharedPreferences p = getSharedPreferences("perfil", 0);
        final Estilo e = new Estilo(this);
        LinearLayout page = e.screen(false, -1);
        e.head(page, "Editar perfil", null);

        avatar = new ImageView(this);
        avatar.setBackground(e.shape(e.light ? 0xFFDDE2EC : 0xFF232A36, 80, 0));
        ((android.graphics.drawable.GradientDrawable) avatar.getBackground()).setStroke(e.px(2), Estilo.ORANGE);
        avatar.setPadding(e.px(5), e.px(5), e.px(5), e.px(5));
        LinearLayout.LayoutParams round = e.lp(e.px(118), e.px(118), 10, 4);
        round.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        page.addView(avatar, round);
        showPhoto();

        TextView choose = e.ghost(page, "Elegir de la galer\u00eda", new android.view.View.OnClickListener() {
            public void onClick(android.view.View x) {
                startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 1);
            }
        });
        LinearLayout.LayoutParams narrow = (LinearLayout.LayoutParams) choose.getLayoutParams();
        narrow.width = e.px(220);
        narrow.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        narrow.bottomMargin = e.px(22);

        final EditText name = e.field(page, "Tu nombre", 0);
        name.setText(p.getString("name", "Tu nombre").equals("Tu nombre") ? "" : p.getString("name", ""));
        final EditText status = e.field(page, "Tu estado", 0);
        status.setText(p.getString("text", "Tu estado").equals("Tu estado") ? "" : p.getString("text", ""));
        android.text.TextWatcher live = new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(android.text.Editable x) {
                String n = name.getText().toString(), t = status.getText().toString();
                p.edit().putString("name", n.isEmpty() ? "Tu nombre" : n).putString("text", t.isEmpty() ? "Tu estado" : t).apply();
            }
        };
        name.addTextChangedListener(live);
        status.addTextChangedListener(live);

        LinearLayout card = e.card(page);
        slider(e, card, "Opacidad del fondo", "bg", 55, p);
        slider(e, card, "Opacidad del borde", "line", 15, p);
        e.button(page, "Guardar", new android.view.View.OnClickListener() {
            public void onClick(android.view.View x) {
                ProfileBase.refreshAll(EditProfileActivity.this);
                finish();
            }
        });
    }

    @Override protected void onPause() {
        super.onPause();
        ProfileBase.refreshAll(this);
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
            showPhoto();
            Toast.makeText(this, com.blackbearblan.widgets.Lang.t("Foto guardada"), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, com.blackbearblan.widgets.Lang.t("No se pudo cargar esa imagen"), Toast.LENGTH_LONG).show();
        }
    }
}

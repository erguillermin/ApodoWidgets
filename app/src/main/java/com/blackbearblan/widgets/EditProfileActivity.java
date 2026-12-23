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
    private TextView previewName, previewText;
    private android.graphics.drawable.GradientDrawable card;
    private int d;

    private android.graphics.drawable.GradientDrawable pill(int color, int radius) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius * d);
        return g;
    }

    private TextView label(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void add(LinearLayout box, android.view.View v, int height, int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, height);
        lp.topMargin = top * d;
        box.addView(v, lp);
    }

    private EditText field(LinearLayout box, String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xFF9A9FAE);
        e.setBackground(pill(0xFF1B152B, 30));
        e.setPadding(22 * d, 0, 22 * d, 0);
        add(box, e, 56 * d, 10);
        return e;
    }

    private void paintPreview(SharedPreferences p) {
        card.setColor(Color.argb(p.getInt("bg", 55) * 255 / 100, 17, 19, 24));
        card.setStroke(d, Color.argb(p.getInt("line", 15) * 255 / 100, 255, 255, 255));
    }

    private void slider(LinearLayout box, final String text, final String key, int fallback, final SharedPreferences p) {
        final TextView t = label(text + ": " + p.getInt(key, fallback) + "%", 15, Color.WHITE);
        add(box, t, -2, 16);
        SeekBar bar = new SeekBar(this);
        bar.setMax(100);
        bar.setProgress(p.getInt(key, fallback));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFF59E0B));
        bar.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFFF59E0B));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                p.edit().putInt(key, value).apply();
                t.setText(text + ": " + value + "%");
                paintPreview(p);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { ProfileBase.refreshAll(EditProfileActivity.this); }
        });
        add(box, bar, 40 * d, 4);
    }

    private void showPhoto() {
        Bitmap photo = BitmapFactory.decodeFile(new File(getFilesDir(), "avatar.png").getPath());
        if (photo != null) avatar.setImageBitmap(photo);
        else avatar.setImageResource(R.drawable.pf_empty);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = (int) getResources().getDisplayMetrics().density;
        final SharedPreferences p = getSharedPreferences("perfil", 0);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16 * d, 48 * d, 16 * d, 32 * d);

        // vista previa sobre un fondo de color
        FrameLayout stage = new FrameLayout(this);
        android.graphics.drawable.GradientDrawable wall = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[] {0xFF7C4A21, 0xFF2A1F45, 0xFF0B0914});
        wall.setCornerRadius(32 * d);
        stage.setBackground(wall);
        stage.setPadding(16 * d, 24 * d, 16 * d, 24 * d);
        LinearLayout widget = new LinearLayout(this);
        widget.setGravity(android.view.Gravity.CENTER_VERTICAL);
        widget.setPadding(16 * d, 16 * d, 16 * d, 16 * d);
        card = pill(0, 26);
        widget.setBackground(card);
        avatar = new ImageView(this);
        widget.addView(avatar, new LinearLayout.LayoutParams(64 * d, 64 * d));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(14 * d, 0, 0, 0);
        previewName = label(p.getString("name", "Tu nombre"), 18, Color.WHITE);
        previewName.setTypeface(Typeface.DEFAULT_BOLD);
        previewText = label(p.getString("text", "Tu estado"), 14, 0xFFCBD5E1);
        texts.addView(previewName);
        texts.addView(previewText);
        widget.addView(texts);
        stage.addView(widget);
        add(box, stage, -2, 0);
        showPhoto();
        paintPreview(p);

        TextView choose = label("Elegir de la galería", 16, 0xFF0B0914);
        choose.setTypeface(Typeface.DEFAULT_BOLD);
        choose.setGravity(android.view.Gravity.CENTER);
        choose.setBackground(pill(0xFFF59E0B, 30));
        choose.setOnClickListener(new android.view.View.OnClickListener() {
            public void onClick(android.view.View x) {
                startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 1);
            }
        });
        add(box, choose, 56 * d, 18);
        final EditText name = field(box, "Añade tu nombre", p.getString("name", ""));
        final EditText status = field(box, "Tu estado", p.getString("text", ""));
        android.text.TextWatcher live = new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(android.text.Editable e) {
                String n = name.getText().toString(), t = status.getText().toString();
                previewName.setText(n.isEmpty() ? "Tu nombre" : n);
                previewText.setText(t.isEmpty() ? "Tu estado" : t);
                p.edit().putString("name", n.isEmpty() ? "Tu nombre" : n).putString("text", t.isEmpty() ? "Tu estado" : t).apply();
            }
        };
        name.addTextChangedListener(live);
        status.addTextChangedListener(live);

        TextView settings = label("Ajustes", 17, Color.WHITE);
        settings.setTypeface(Typeface.DEFAULT_BOLD);
        settings.setGravity(android.view.Gravity.CENTER);
        settings.setBackground(pill(0xFF1B152B, 30));
        add(box, settings, 52 * d, 22);
        slider(box, "Opacidad del fondo", "bg", 55, p);
        slider(box, "Opacidad del borde", "line", 15, p);

        TextView save = label("Guardar", 16, 0xFF0B0914);
        save.setTypeface(Typeface.DEFAULT_BOLD);
        save.setGravity(android.view.Gravity.CENTER);
        save.setBackground(pill(0xFFF59E0B, 30));
        save.setOnClickListener(new android.view.View.OnClickListener() {
            public void onClick(android.view.View x) {
                ProfileBase.refreshAll(EditProfileActivity.this);
                finish();
            }
        });
        add(box, save, 56 * d, 22);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0914);
        scroll.addView(box);
        setContentView(scroll);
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
            Toast.makeText(this, "Foto guardada", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo cargar esa imagen", Toast.LENGTH_LONG).show();
        }
    }
}

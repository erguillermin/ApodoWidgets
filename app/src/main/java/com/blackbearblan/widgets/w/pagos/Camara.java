package com.blackbearblan.widgets.w.pagos;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import androidx.core.content.FileProvider;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.io.File;
import java.io.InputStream;

/** Hacer o elegir la foto y leerla en el propio telefono. */
final class Camara {
    private Camara() {}

    static final int SHOOT = 71, PICK = 72;

    interface Done { void read(Lector.Read r); }

    private static File file(Activity a) { return new File(a.getCacheDir(), "tarjeta.jpg"); }

    static void shoot(Activity a) {
        Uri to = FileProvider.getUriForFile(a, a.getPackageName() + ".fotos", file(a));
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, to);
        i.setClipData(ClipData.newRawUri("", to));
        i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        a.startActivityForResult(i, SHOOT);
    }

    static void pick(Activity a) {
        a.startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), PICK);
    }

    /** La foto de la camara no se conserva. */
    static void forget(Activity a) { file(a).delete(); }

    static void read(final Activity a, int request, Intent data, final Done done) {
        try {
            Uri from = request == SHOOT ? Uri.fromFile(file(a)) : data.getData();
            Bitmap photo = load(a, from);
            if (photo == null) throw new java.io.IOException("sin imagen");
            final TextRecognizer reader = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            reader.process(InputImage.fromBitmap(photo, 0))
                .addOnSuccessListener(new OnSuccessListener<Text>() {
                    public void onSuccess(Text text) {
                        forget(a);
                        reader.close();
                        done.read(Lector.read(text.getText()));
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    public void onFailure(Exception e) {
                        forget(a);
                        reader.close();
                        done.read(new Lector.Read());
                    }
                });
        } catch (Exception e) {
            android.util.Log.w("Camara", e);
            forget(a);
            done.read(new Lector.Read());
        }
    }

    /** La foto, de un tamano comodo y derecha. */
    private static Bitmap load(Activity a, Uri from) throws java.io.IOException {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        try (InputStream in = a.getContentResolver().openInputStream(from)) {
            BitmapFactory.decodeStream(in, null, o);
        }
        o.inSampleSize = 1;
        while (Math.max(o.outWidth, o.outHeight) / o.inSampleSize > 2400) o.inSampleSize *= 2;
        o.inJustDecodeBounds = false;
        Bitmap b;
        try (InputStream in = a.getContentResolver().openInputStream(from)) {
            b = BitmapFactory.decodeStream(in, null, o);
        }
        if (b == null || Build.VERSION.SDK_INT < 24) return b;
        int turn = 0;
        try (InputStream in = a.getContentResolver().openInputStream(from)) {
            int way = new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
            turn = way == 6 ? 90 : way == 3 ? 180 : way == 8 ? 270 : 0;
        }
        if (turn == 0) return b;
        Matrix m = new Matrix();
        m.postRotate(turn);
        return Bitmap.createBitmap(b, 0, 0, b.getWidth(), b.getHeight(), m, true);
    }
}

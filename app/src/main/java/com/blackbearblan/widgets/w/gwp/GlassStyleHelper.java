package com.blackbearblan.widgets.w.gwp;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;

/* loaded from: classes.dex */
public class GlassStyleHelper {
    public static Bitmap buildGlassCardBitmap(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        float min = Math.min(i, i2) * 0.18f;
        RectF rectF = new RectF(6.0f, 6.0f, i - 6.0f, i2 - 6.0f);
        Paint paint = new Paint(1);
        paint.setShader(new LinearGradient(0.0f, 0.0f, i * 0.85f, i2, new int[]{i3, i4, i5}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rectF, min, min, paint);
        paint.setShader(null);
        Paint paint2 = new Paint(1);
        paint2.setShader(new RadialGradient(i * 0.72f, i2 * 0.28f, Math.max(i, i2) * 0.52f, new int[]{i6, 0}, new float[]{0.0f, 1.0f}, Shader.TileMode.CLAMP));
        try {
            paint2.setMaskFilter(new BlurMaskFilter(28.0f, BlurMaskFilter.Blur.NORMAL));
        } catch (Throwable th) {
        }
        canvas.drawRoundRect(rectF, min, min, paint2);
        paint2.setShader(null);
        paint2.setMaskFilter(null);
        Paint paint3 = new Paint(1);
        paint3.setShader(new LinearGradient(0.0f, 6.0f, 0.0f, 0.45f * i2, new int[]{Color.parseColor("#24FFFFFF"), 0}, new float[]{0.0f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rectF, min, min, paint3);
        paint3.setShader(null);
        Paint paint4 = new Paint(1);
        paint4.setStyle(Paint.Style.STROKE);
        paint4.setStrokeWidth(2.2f);
        paint4.setColor(i7);
        canvas.drawRoundRect(rectF, min, min, paint4);
        return createBitmap;
    }

    public static PendingIntent buildRefreshIntent(Context context, Class<?> cls, String str, int i) {
        Intent intent = new Intent(context, cls);
        intent.setAction(str);
        int i2 = 134217728;
        if (Build.VERSION.SDK_INT >= 23) {
            i2 = 201326592;
        }
        return PendingIntent.getBroadcast(context, i, intent, i2);
    }
}

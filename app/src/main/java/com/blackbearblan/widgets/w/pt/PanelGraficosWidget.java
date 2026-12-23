package com.blackbearblan.widgets.w.pt;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

/* loaded from: classes.dex */
public class PanelGraficosWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH_GRAFICOS = "com.blackbearblan.widgets.w.pt.ACTION_REFRESH_GRAFICOS";
    private static final String PREFS = "panel_tarjetas_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        actualizar(context, appWidgetManager, iArr, null);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) PanelGraficosWidget.class));
        if ("android.intent.action.BATTERY_CHANGED".equals(action)) {
            actualizar(context, appWidgetManager, appWidgetIds, intent);
        } else if (ACTION_REFRESH_GRAFICOS.equals(action) || "android.appwidget.action.APPWIDGET_UPDATE".equals(action)) {
            actualizar(context, appWidgetManager, appWidgetIds, null);
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x00b6  */
    /* JADX WARN: Removed duplicated region for block: B:33:0x0007 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void actualizar(android.content.Context r26, android.appwidget.AppWidgetManager r27, int[] r28, android.content.Intent r29) {
        /*
            Method dump skipped, instructions count: 536
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.blackbearblan.widgets.w.pt.PanelGraficosWidget.actualizar(android.content.Context, android.appwidget.AppWidgetManager, int[], android.content.Intent):void");
    }

    private Bitmap crearCurvaTermica(int i, int i2, int i3, int i4, int i5) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        float f = i2 - (2.0f * 14.0f);
        float f2 = i2 - 14.0f;
        float[] fArr = {0.22f, 0.35f, 0.28f, 0.68f, 0.85f, 0.72f};
        fArr[fArr.length - 1] = Math.max(0.08f, Math.min(1.0f, (i5 - i3) / Math.max(1.0f, i4 - i3)));
        Paint paint = new Paint(1);
        paint.setColor(Color.parseColor("#26FFFFFF"));
        paint.setStrokeWidth(1.5f);
        canvas.drawLine(10.0f, (0.5f * f) + 14.0f, i - 10.0f, (0.5f * f) + 14.0f, paint);
        canvas.drawLine(10.0f, f2, i - 10.0f, f2, paint);
        Path path = new Path();
        Path path2 = new Path();
        float length = (i - (2.0f * 10.0f)) / (fArr.length - 1.0f);
        float f3 = f2 - (fArr[0] * f);
        int i6 = 0;
        float f4 = 10.0f;
        while (i6 < fArr.length) {
            float f5 = 10.0f + (i6 * length);
            float f6 = f2 - (fArr[i6] * f);
            if (i6 == 0) {
                path.moveTo(f5, f6);
                path2.moveTo(f5, f2);
                path2.lineTo(f5, f6);
            } else {
                float f7 = (f4 + f5) * 0.5f;
                path.cubicTo(f7, f3, f7, f6, f5, f6);
                path2.cubicTo(f7, f3, f7, f6, f5, f6);
            }
            i6++;
            f3 = f6;
            f4 = f5;
        }
        path2.lineTo(f4, f2);
        path2.close();
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.FILL);
        paint2.setShader(new LinearGradient(0.0f, 14.0f, 0.0f, f2, Color.parseColor("#88FB923C"), Color.parseColor("#08EA580C"), Shader.TileMode.CLAMP));
        canvas.drawPath(path2, paint2);
        Paint paint3 = new Paint(1);
        paint3.setStyle(Paint.Style.STROKE);
        paint3.setStrokeWidth(3.5f);
        paint3.setColor(Color.parseColor("#FB923C"));
        canvas.drawPath(path, paint3);
        Paint paint4 = new Paint(1);
        paint4.setColor(Color.parseColor("#FB923C"));
        canvas.drawCircle(f4, f3, 7.0f, paint4);
        Paint paint5 = new Paint(1);
        paint5.setColor(-1);
        canvas.drawCircle(f4, f3, 3.0f, paint5);
        return createBitmap;
    }

    private Bitmap crearColumnasBateria(int i, int i2, int i3) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        float f = i2 - (2.0f * 14.0f);
        float f2 = i2 - 14.0f;
        float f3 = ((i - (2.0f * 10.0f)) - ((7 - 1.0f) * 8.0f)) / 7;
        float[] fArr = {0.42f, 0.58f, 0.48f, 0.72f, 0.65f, 0.85f, Math.max(0.15f, i3 / 100.0f)};
        Paint paint = new Paint(1);
        paint.setColor(Color.parseColor("#33FFFFFF"));
        Paint paint2 = new Paint(1);
        paint2.setShader(new LinearGradient(0.0f, 14.0f, 0.0f, f2, Color.parseColor("#FB923C"), Color.parseColor("#EA580C"), Shader.TileMode.CLAMP));
        int i4 = 0;
        while (i4 < 7) {
            float f4 = (i4 * (f3 + 8.0f)) + 10.0f;
            canvas.drawRoundRect(new RectF(f4, f2 - Math.max(10.0f, fArr[i4] * f), f4 + f3, f2), 5.0f, 5.0f, i4 == 6 ? paint2 : paint);
            i4++;
        }
        return createBitmap;
    }
}

package com.blackbearblan.widgets.w.gml;
import com.blackbearblan.widgets.R;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

/* loaded from: classes.dex */
public class GmailCleanWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH_GMAIL_CLEAN = "com.blackbearblan.widgets.w.gml.ACTION_REFRESH_GMAIL_CLEAN";
    private static final int MAX_MESSAGES = 6;
    private static final int UNIFORM_ACCENT_COLOR = Color.parseColor("#93C5FD");
    private static final int UNIFORM_BAR_COLOR = Color.parseColor("#8093C5FD");

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        for (int i : iArr) {
            updateWidget(context, appWidgetManager, i);
        }
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        AppWidgetManager appWidgetManager;
        int[] appWidgetIds;
        super.onReceive(context, intent);
        String action = intent != null ? intent.getAction() : null;
        if (("android.appwidget.action.APPWIDGET_UPDATE".equals(action) || ACTION_REFRESH_GMAIL_CLEAN.equals(action)) && (appWidgetIds = (appWidgetManager = AppWidgetManager.getInstance(context)).getAppWidgetIds(new ComponentName(context, (Class<?>) GmailCleanWidgetProvider.class))) != null) {
            for (int i : appWidgetIds) {
                updateWidget(context, appWidgetManager, i);
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:31:0x0076  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0109 A[LOOP:1: B:33:0x00a1->B:35:0x0109, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:39:0x010f A[LOOP:2: B:38:0x00b9->B:39:0x010f, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:43:0x00cf  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void updateWidget(android.content.Context r12, android.appwidget.AppWidgetManager r13, int r14) {
        /*
            Method dump skipped, instructions count: 318
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.blackbearblan.widgets.w.gml.GmailCleanWidgetProvider.updateWidget(android.content.Context, android.appwidget.AppWidgetManager, int):void");
    }

    private Bitmap buildRowBitmap(String str, int i, int i2, String str2) {
        String str3;
        String str4;
        String str5;
        Bitmap createBitmap = Bitmap.createBitmap(1120, 168, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        if (str == null || str.trim().isEmpty()) {
            return createBitmap;
        }
        RectF rectF = new RectF(6.0f, 6.0f, 1120 - 6.0f, 168 - 6.0f);
        Paint paint = new Paint(1);
        paint.setColor(Color.parseColor("#26090C12"));
        try {
            paint.setMaskFilter(new BlurMaskFilter(12.0f, BlurMaskFilter.Blur.NORMAL));
        } catch (Throwable th) {
        }
        canvas.drawRoundRect(rectF, 22.0f, 22.0f, paint);
        paint.setMaskFilter(null);
        Paint paint2 = new Paint(1);
        paint2.setShader(new LinearGradient(0.0f, rectF.top, 0.0f, rectF.bottom, new int[]{Color.parseColor("#40212838"), Color.parseColor("#52161B26"), Color.parseColor("#6B0C0F16")}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rectF, 22.0f, 22.0f, paint2);
        paint2.setShader(null);
        Paint paint3 = new Paint(1);
        paint3.setStyle(Paint.Style.STROKE);
        paint3.setStrokeWidth(1.4f);
        paint3.setColor(Color.parseColor("#2EE2E8F0"));
        try {
            paint3.setMaskFilter(new BlurMaskFilter(2.5f, BlurMaskFilter.Blur.NORMAL));
        } catch (Throwable th2) {
        }
        canvas.drawRoundRect(rectF, 22.0f, 22.0f, paint3);
        paint3.setMaskFilter(null);
        String[] split = str.split("\\|");
        String trim = (split.length <= 0 || split[0].trim().isEmpty()) ? "Gmail" : split[0].trim();
        if (split.length >= 3 && !split[2].trim().isEmpty()) {
            str2 = split[2].trim();
        }
        if (split.length >= 2 && !split[1].trim().isEmpty()) {
            str3 = split[1].trim();
        } else if (split.length == 1) {
            str3 = str.trim();
        } else {
            str3 = "Sin asunto";
        }
        int lastIndexOf = str2.lastIndexOf(" ");
        if (lastIndexOf <= 0 || lastIndexOf >= str2.length() - 1) {
            str4 = "";
            str5 = str2;
        } else {
            str5 = str2.substring(0, lastIndexOf).trim();
            str4 = str2.substring(lastIndexOf + 1).trim();
        }
        Paint paint4 = new Paint(1);
        paint4.setColor(i);
        paint4.setTextSize(26.0f);
        paint4.setFakeBoldText(true);
        Paint paint5 = new Paint(1);
        paint5.setColor(Color.parseColor("#E2E8F0"));
        paint5.setTextSize(24.0f);
        if (!str4.isEmpty()) {
            drawSpacedText(canvas, str5, 22.0f, 66.0f, paint4, 165.0f, 3.6f);
            drawSpacedText(canvas, str4, 22.0f, 118.0f, paint5, 165.0f, 3.2f);
        } else {
            drawSpacedText(canvas, str5, 22.0f, 92.0f, paint4, 165.0f, 3.6f);
        }
        float f = 22.0f + 165.0f + 12.0f;
        float f2 = 8.0f + f;
        Paint paint6 = new Paint(1);
        paint6.setColor(i2);
        canvas.drawRoundRect(new RectF(f, 26.0f, f2, 168 - 26.0f), 4.0f, 4.0f, paint6);
        float f3 = f2 + 22.0f;
        float f4 = (1120 - 28.0f) - f3;
        Paint paint7 = new Paint(1);
        paint7.setColor(Color.parseColor("#CBD5E1"));
        paint7.setTextSize(24.0f);
        Paint paint8 = new Paint(1);
        paint8.setColor(Color.parseColor("#FFFFFF"));
        paint8.setTextSize(32.0f);
        paint8.setFakeBoldText(true);
        drawSpacedText(canvas, trim, f3, 64.0f, paint7, f4, 3.2f);
        drawSpacedText(canvas, str3, f3, 120.0f, paint8, f4, 3.6f);
        return createBitmap;
    }

    private void drawSpacedText(Canvas canvas, String str, float f, float f2, Paint paint, float f3, float f4) {
        if (str != null && !str.isEmpty()) {
            String fitSpacedText = fitSpacedText(str, paint, f3, f4);
            for (int i = 0; i < fitSpacedText.length(); i++) {
                String valueOf = String.valueOf(fitSpacedText.charAt(i));
                canvas.drawText(valueOf, f, f2, paint);
                f += paint.measureText(valueOf) + f4;
            }
        }
    }

    private float measureSpacedWidth(String str, Paint paint, float f) {
        float f2 = 0.0f;
        if (str != null && !str.isEmpty()) {
            for (int i = 0; i < str.length(); i++) {
                f2 += paint.measureText(String.valueOf(str.charAt(i)));
                if (i < str.length() - 1) {
                    f2 += f;
                }
            }
        }
        return f2;
    }

    private String fitSpacedText(String str, Paint paint, float f, float f2) {
        if (measureSpacedWidth(str, paint, f2) > f) {
            float measureSpacedWidth = measureSpacedWidth("...", paint, f2);
            int length = str.length();
            while (length > 0 && measureSpacedWidth(str.substring(0, length), paint, f2) + measureSpacedWidth > f) {
                length--;
            }
            return String.valueOf(str.substring(0, Math.max(0, length))) + "...";
        }
        return str;
    }
}

package com.blackbearblan.widgets.w.pt;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes.dex */
public class PanelTermometroWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH_TERMOMETRO = "com.blackbearblan.widgets.w.pt.ACTION_REFRESH_TERMOMETRO";
    private static final String PREFS = "panel_tarjetas_prefs";

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        actualizar(context, appWidgetManager, iArr);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH_TERMOMETRO.equals(action) || "android.appwidget.action.APPWIDGET_UPDATE".equals(action)) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            actualizar(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) PanelTermometroWidget.class)));
        }
    }

    private void actualizar(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            String string = sharedPreferences.getString("ciudad_termometro", ("" + com.blackbearblan.widgets.Lugar.city() + ""));
            String string2 = sharedPreferences.getString("estado_clima", "soleado");
            int i = sharedPreferences.getInt("temp_num", 11);
            int i2 = sharedPreferences.getInt("temp_arriba", i + 1);
            int i3 = sharedPreferences.getInt("temp_abajo", i - 1);
            String string3 = sharedPreferences.getString("temp_actual", String.valueOf(i) + "°");
            String string4 = sharedPreferences.getString("humedad", "68%");
            String string5 = sharedPreferences.getString("presion", "1018");
            int i4 = Calendar.getInstance().get(11);
            boolean z = i4 < 7 || i4 >= 20;
            String format = new SimpleDateFormat("d 'de' MMMM", new Locale("es", "ES")).format(new Date());
            Bitmap crearFondoAtmosferico = crearFondoAtmosferico(720, 540, z, string2);
            Bitmap crearIconoClima = crearIconoClima(102, 102, string2, z);
            Bitmap crearIconoHumedadLine = crearIconoHumedadLine(54, 54);
            Bitmap crearIconoPresionLine = crearIconoPresionLine(54, 54);
            Bitmap crearEscalaDifuminada = crearEscalaDifuminada(380, 680, String.valueOf(i2) + "°", string3, String.valueOf(i3) + "°");
            for (int i5 : iArr) {
                RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.pt_widget_panel_termometro);
                remoteViews.setImageViewBitmap(R.id.term_img_fondo, crearFondoAtmosferico);
                remoteViews.setTextViewText(R.id.term_txt_ciudad, string);
                remoteViews.setImageViewBitmap(R.id.term_img_clima, crearIconoClima);
                remoteViews.setTextViewText(R.id.term_txt_fecha, format);
                remoteViews.setImageViewBitmap(R.id.term_img_humedad, crearIconoHumedadLine);
                remoteViews.setTextViewText(R.id.term_txt_humedad, string4);
                remoteViews.setImageViewBitmap(R.id.term_img_presion, crearIconoPresionLine);
                remoteViews.setTextViewText(R.id.term_txt_presion, string5);
                remoteViews.setImageViewBitmap(R.id.term_img_escala, crearEscalaDifuminada);
                Intent intent = new Intent(context, (Class<?>) PanelTermometroWidget.class);
                intent.setAction(ACTION_REFRESH_TERMOMETRO);
                remoteViews.setOnClickPendingIntent(R.id.term_tarjeta, PendingIntent.getBroadcast(context, (i5 * 40) + 1, intent, 201326592));
                com.blackbearblan.widgets.Style.u(appWidgetManager, i5, remoteViews);
            }
        }
    }

    private Bitmap crearFondoAtmosferico(int i, int i2, boolean z, String str) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        String lowerCase = str == null ? "" : str.toLowerCase(Locale.US);
        boolean z2 = lowerCase.contains("nub") || lowerCase.contains("lluv") || z;
        Paint paint = new Paint(1);
        if (z) {
            paint.setShader(new LinearGradient(0.0f, 0.0f, i * 0.4f, i2, Color.parseColor("#0B1220"), Color.parseColor("#18263A"), Shader.TileMode.CLAMP));
        } else {
            paint.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, i2, Color.parseColor("#1D5FA8"), Color.parseColor("#4B96D8"), Shader.TileMode.CLAMP));
        }
        canvas.drawRect(0.0f, 0.0f, i, i2, paint);
        if (!z) {
            Paint paint2 = new Paint(1);
            paint2.setShader(new RadialGradient(0.78f * i, 0.22f * i2, i * 0.34f, new int[]{Color.parseColor("#FFF4B8"), Color.parseColor("#88FBBF24"), Color.parseColor("#00FBBF24")}, new float[]{0.0f, 0.35f, 1.0f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0.0f, 0.0f, i, i2, paint2);
        }
        if (z2) {
            Bitmap createBitmap2 = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
            Canvas canvas2 = new Canvas(createBitmap2);
            Paint paint3 = new Paint(1);
            paint3.setStyle(Paint.Style.FILL);
            paint3.setColor(z ? Color.parseColor("#667C96B4") : Color.parseColor("#66FFFFFF"));
            paint3.setMaskFilter(new BlurMaskFilter(38.0f, BlurMaskFilter.Blur.NORMAL));
            canvas2.drawOval(new RectF((-i) * 0.08f, i2 * 0.08f, i * 0.56f, i2 * 0.44f), paint3);
            canvas2.drawOval(new RectF(i * 0.22f, i2 * 0.04f, i * 0.78f, i2 * 0.4f), paint3);
            canvas2.drawOval(new RectF(i * 0.48f, i2 * 0.14f, i * 1.05f, i2 * 0.52f), paint3);
            canvas2.drawOval(new RectF(i * 0.05f, i2 * 0.55f, i * 0.72f, i2 * 0.92f), paint3);
            canvas.drawBitmap(createBitmap2, 0.0f, 0.0f, (Paint) null);
            createBitmap2.recycle();
        }
        Paint paint4 = new Paint(1);
        paint4.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, i2, z ? Color.parseColor("#55090E1A") : Color.parseColor("#380B192C"), z ? Color.parseColor("#88070B14") : Color.parseColor("#66091526"), Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, 0.0f, i, i2, paint4);
        return createBitmap;
    }

    private Bitmap crearIconoHumedadLine(int i, int i2) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3.6f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(Color.parseColor("#E5E7EB"));
        float f = i * 0.5f;
        Path path = new Path();
        path.moveTo(f, i2 * 0.14f);
        path.cubicTo(i * 0.8f, i2 * 0.45f, i * 0.8f, i2 * 0.82f, f, i2 * 0.86f);
        path.cubicTo(i * 0.2f, i2 * 0.82f, i * 0.2f, i2 * 0.45f, f, i2 * 0.14f);
        path.close();
        canvas.drawPath(path, paint);
        return createBitmap;
    }

    private Bitmap crearIconoPresionLine(int i, int i2) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3.6f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.parseColor("#E5E7EB"));
        float f = i * 0.5f;
        float f2 = i2 * 0.54f;
        float f3 = i * 0.34f;
        canvas.drawArc(new RectF(f - f3, f2 - f3, f + f3, f2 + f3), 150.0f, 240.0f, false, paint);
        canvas.drawLine(f, f2, f + (f3 * 0.55f), f2 - (f3 * 0.55f), paint);
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.FILL);
        paint2.setColor(Color.parseColor("#E5E7EB"));
        canvas.drawCircle(f, f2, 3.2f, paint2);
        return createBitmap;
    }

    private Bitmap crearIconoClima(int i, int i2, String str, boolean z) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        String lowerCase = str == null ? "soleado" : str.toLowerCase(Locale.US);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5.5f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.parseColor("#FB923C"));
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.FILL);
        paint2.setColor(Color.parseColor("#FBBF24"));
        Paint paint3 = new Paint(1);
        paint3.setStyle(Paint.Style.STROKE);
        paint3.setStrokeWidth(5.0f);
        paint3.setStrokeCap(Paint.Cap.ROUND);
        paint3.setColor(Color.parseColor("#FBBF24"));
        Paint paint4 = new Paint(1);
        paint4.setStyle(Paint.Style.STROKE);
        paint4.setStrokeWidth(5.5f);
        paint4.setStrokeCap(Paint.Cap.ROUND);
        paint4.setStrokeJoin(Paint.Join.ROUND);
        paint4.setColor(Color.parseColor("#E5E7EB"));
        Paint paint5 = new Paint(1);
        paint5.setStyle(Paint.Style.FILL);
        paint5.setColor(Color.parseColor("#121316"));
        if (lowerCase.contains("lluv")) {
            if (z) {
                dibujarLunaCreciente(canvas, 0.3f * i, 0.28f * i2, 0.16f * i, paint2);
            } else {
                canvas.drawCircle(i * 0.34f, i2 * 0.3f, i * 0.14f, paint);
            }
            RectF rectF = new RectF(i * 0.24f, i2 * 0.44f, i * 0.78f, i2 * 0.66f);
            canvas.drawRoundRect(rectF, 22.0f, 22.0f, paint5);
            canvas.drawCircle(i * 0.42f, i2 * 0.46f, i * 0.13f, paint5);
            canvas.drawCircle(i * 0.6f, i2 * 0.42f, i * 0.16f, paint5);
            canvas.drawRoundRect(rectF, 22.0f, 22.0f, paint4);
            canvas.drawArc(new RectF(i * 0.28f, i2 * 0.26f, i * 0.74f, i2 * 0.58f), 195.0f, 155.0f, false, paint4);
            Paint paint6 = new Paint(1);
            paint6.setStyle(Paint.Style.STROKE);
            paint6.setStrokeWidth(5.0f);
            paint6.setStrokeCap(Paint.Cap.ROUND);
            paint6.setColor(Color.parseColor("#60A5FA"));
            canvas.drawLine(0.38f * i, 0.73f * i2, 0.33f * i, 0.87f * i2, paint6);
            canvas.drawLine(0.54f * i, 0.73f * i2, 0.49f * i, 0.87f * i2, paint6);
            canvas.drawLine(0.7f * i, 0.73f * i2, 0.65f * i, 0.87f * i2, paint6);
        } else if (lowerCase.contains("nub")) {
            if (z) {
                dibujarLunaCreciente(canvas, 0.29f * i, 0.3f * i2, 0.16f * i, paint2);
            } else {
                canvas.drawCircle(i * 0.33f, i2 * 0.32f, i * 0.15f, paint);
            }
            RectF rectF2 = new RectF(i * 0.25f, i2 * 0.48f, i * 0.8f, i2 * 0.72f);
            canvas.drawRoundRect(rectF2, 24.0f, 24.0f, paint5);
            canvas.drawCircle(i * 0.43f, i2 * 0.5f, i * 0.14f, paint5);
            canvas.drawCircle(i * 0.62f, i2 * 0.46f, i * 0.17f, paint5);
            canvas.drawRoundRect(rectF2, 24.0f, 24.0f, paint4);
            canvas.drawArc(new RectF(i * 0.29f, i2 * 0.3f, i * 0.76f, i2 * 0.64f), 195.0f, 155.0f, false, paint4);
        } else if (z) {
            dibujarLunaCreciente(canvas, 0.46f * i, 0.52f * i2, 0.25f * i, paint2);
            Paint paint7 = new Paint(1);
            paint7.setStyle(Paint.Style.STROKE);
            paint7.setStrokeWidth(3.5f);
            paint7.setStrokeCap(Paint.Cap.ROUND);
            paint7.setColor(Color.parseColor("#FDE68A"));
            float f = i * 0.78f;
            float f2 = 0.25f * i2;
            canvas.drawLine(f - 6.0f, f2, 6.0f + f, f2, paint7);
            canvas.drawLine(f, f2 - 6.0f, f, f2 + 6.0f, paint7);
        } else {
            float f3 = i * 0.5f;
            float f4 = i2 * 0.5f;
            float f5 = i * 0.2f;
            for (int i3 = 0; i3 < 8; i3++) {
                double d = (i3 * 3.141592653589793d) / 4.0d;
                canvas.drawLine((((float) Math.cos(d)) * (8.0f + f5)) + f3, (((float) Math.sin(d)) * (8.0f + f5)) + f4, (((float) Math.cos(d)) * (17.0f + f5)) + f3, (((float) Math.sin(d)) * (17.0f + f5)) + f4, paint3);
            }
            canvas.drawCircle(f3, f4, f5, paint);
        }
        return createBitmap;
    }

    private void dibujarLunaCreciente(Canvas canvas, float f, float f2, float f3, Paint paint) {
        int max = Math.max(48, (int) (3.2f * f3));
        Bitmap createBitmap = Bitmap.createBitmap(max, max, Bitmap.Config.ARGB_8888);
        Canvas canvas2 = new Canvas(createBitmap);
        float f4 = max * 0.5f;
        float f5 = max * 0.5f;
        canvas2.drawCircle(f4, f5, f3, paint);
        Paint paint2 = new Paint(1);
        paint2.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        canvas2.drawCircle((0.45f * f3) + f4, f5 - (0.22f * f3), 0.85f * f3, paint2);
        canvas.drawBitmap(createBitmap, f - f4, f2 - f5, (Paint) null);
        createBitmap.recycle();
    }

    private Bitmap crearEscalaDifuminada(int i, int i2, String str, String str2, String str3) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        float f = i * 0.54f;
        Typeface create = Typeface.create("sans-serif-light", 0);
        Bitmap createBitmap2 = Bitmap.createBitmap(i, 260, Bitmap.Config.ARGB_8888);
        Canvas canvas2 = new Canvas(createBitmap2);
        Paint paint = new Paint(1);
        paint.setTypeface(create);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(184.0f);
        paint.setColor(Color.parseColor("#E6FFFFFF"));
        paint.setMaskFilter(new BlurMaskFilter(7.5f, BlurMaskFilter.Blur.NORMAL));
        canvas2.drawText(str, f, 186.0f, paint);
        Paint paint2 = new Paint(1);
        paint2.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        paint2.setShader(new LinearGradient(0.0f, 24.0f, 0.0f, 24.0f + 186.0f, Color.parseColor("#18FFFFFF"), Color.parseColor("#FFFFFFFF"), Shader.TileMode.CLAMP));
        canvas2.drawRect(0.0f, 0.0f, i, 260, paint2);
        canvas.drawBitmap(createBitmap2, 0.0f, (360.0f - 192.0f) - 186.0f, (Paint) null);
        createBitmap2.recycle();
        Paint paint3 = new Paint(1);
        paint3.setTypeface(create);
        paint3.setTextAlign(Paint.Align.CENTER);
        paint3.setTextSize(184.0f);
        paint3.setColor(-1);
        canvas.drawText(str2, f, 360.0f, paint3);
        Bitmap createBitmap3 = Bitmap.createBitmap(i, 260, Bitmap.Config.ARGB_8888);
        Canvas canvas3 = new Canvas(createBitmap3);
        Paint paint4 = new Paint(1);
        paint4.setTypeface(create);
        paint4.setTextAlign(Paint.Align.CENTER);
        paint4.setTextSize(184.0f);
        paint4.setColor(Color.parseColor("#E6FFFFFF"));
        paint4.setMaskFilter(new BlurMaskFilter(7.5f, BlurMaskFilter.Blur.NORMAL));
        canvas3.drawText(str3, f, 128.0f, paint4);
        Paint paint5 = new Paint(1);
        paint5.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        paint5.setShader(new LinearGradient(0.0f, 128.0f - 88.0f, 0.0f, 88.0f + 128.0f, Color.parseColor("#FFFFFFFF"), Color.parseColor("#18FFFFFF"), Shader.TileMode.CLAMP));
        canvas3.drawRect(0.0f, 0.0f, i, 260, paint5);
        canvas.drawBitmap(createBitmap3, 0.0f, (360.0f + 192.0f) - 128.0f, (Paint) null);
        createBitmap3.recycle();
        return createBitmap;
    }
}

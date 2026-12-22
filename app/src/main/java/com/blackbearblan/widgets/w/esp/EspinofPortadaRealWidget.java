package com.blackbearblan.widgets.w.esp;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.widget.RemoteViews;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class EspinofPortadaRealWidget extends AppWidgetProvider {
    private static final String ACTION_SIGUIENTE = "com.blackbearblan.widgets.w.esp.ACTION_EPOREAL_SIGUIENTE";
    private static final String[] FEEDS = {"https://www.espinof.com/index.xml", "https://www.espinof.com/feedburner.xml"};
    private static final int MAX_ITEMS = 3;
    private static final String PREFS = "espinof_portada_real_prefs";

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_SIGUIENTE.equals(intent.getAction())) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            int i = (sharedPreferences.getInt("eporeal_idx", 0) + 1) % Math.max(1, sharedPreferences.getInt("eporeal_total", MAX_ITEMS));
            sharedPreferences.edit().putInt("eporeal_idx", i).apply();
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) EspinofPortadaRealWidget.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                pintar(context, appWidgetManager, appWidgetIds, false);
                cargarImagenActualEnSegundoPlano(context, appWidgetManager, appWidgetIds, i);
            }
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintar(context, appWidgetManager, iArr, true);
            final BroadcastReceiver.PendingResult goAsync = goAsync();
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofPortadaRealWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    List list;
                    Bitmap descargarBitmapEscalado;
                    try {
                        try {
                            List arrayList = new ArrayList();
                            String[] strArr = EspinofPortadaRealWidget.FEEDS;
                            int length = strArr.length;
                            int i = 0;
                            while (true) {
                                if (i >= length) {
                                    list = arrayList;
                                    break;
                                }
                                try {
                                    arrayList = EspinofPortadaRealWidget.extraerItems(EspinofPortadaRealWidget.descargarTexto(strArr[i]));
                                } catch (Exception e) {
                                }
                                if (!arrayList.isEmpty()) {
                                    list = arrayList;
                                    break;
                                }
                                i++;
                            }
                            if (!list.isEmpty()) {
                                int min = Math.min(EspinofPortadaRealWidget.MAX_ITEMS, list.size());
                                SharedPreferences.Editor edit = context.getSharedPreferences(EspinofPortadaRealWidget.PREFS, 0).edit();
                                edit.putInt("eporeal_total", min);
                                for (int i2 = 0; i2 < min; i2++) {
                                    edit.putString("eporeal_tit_" + i2, ((String[]) list.get(i2))[0]);
                                    edit.putString("eporeal_img_" + i2, ((String[]) list.get(i2))[1]);
                                }
                                edit.commit();
                                Handler handler = new Handler(Looper.getMainLooper());
                                final Context context2 = context;
                                final AppWidgetManager appWidgetManager2 = appWidgetManager;
                                final int[] iArr2 = iArr;
                                handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofPortadaRealWidget.1.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        EspinofPortadaRealWidget.pintar(context2, appWidgetManager2, iArr2, true);
                                    }
                                });
                                for (int i3 = 0; i3 < min; i3++) {
                                    String str = ((String[]) list.get(i3))[1];
                                    if (str != null && str.startsWith("http") && (descargarBitmapEscalado = EspinofPortadaRealWidget.descargarBitmapEscalado(str, 520, 240)) != null) {
                                        EspinofPortadaRealWidget.guardarCacheBitmap(context, i3, descargarBitmapEscalado);
                                        Handler handler2 = new Handler(Looper.getMainLooper());
                                        final Context context3 = context;
                                        final AppWidgetManager appWidgetManager3 = appWidgetManager;
                                        final int[] iArr3 = iArr;
                                        handler2.post(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofPortadaRealWidget.1.3
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                EspinofPortadaRealWidget.pintar(context3, appWidgetManager3, iArr3, false);
                                            }
                                        });
                                    }
                                }
                            }
                        } finally {
                            Handler handler3 = new Handler(Looper.getMainLooper());
                            final Context context4 = context;
                            final AppWidgetManager appWidgetManager4 = appWidgetManager;
                            final int[] iArr4 = iArr;
                            final BroadcastReceiver.PendingResult pendingResult = goAsync;
                            handler3.post(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofPortadaRealWidget.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    EspinofPortadaRealWidget.pintar(context4, appWidgetManager4, iArr4, false);
                                    try {
                                        pendingResult.finish();
                                    } catch (Exception e2) {
                                    }
                                }
                            });
                        }
                    } catch (Exception e2) {
                    }
                }
            }).start();
        }
    }

    private static void cargarImagenActualEnSegundoPlano(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr, final int i) {
        final String string = context.getSharedPreferences(PREFS, 0).getString("eporeal_img_" + i, "");
        if (string != null && string.startsWith("http")) {
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofPortadaRealWidget.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Bitmap descargarBitmapEscalado = EspinofPortadaRealWidget.descargarBitmapEscalado(string, 520, 240);
                        if (descargarBitmapEscalado == null) {
                            return;
                        }
                        EspinofPortadaRealWidget.guardarCacheBitmap(context, i, descargarBitmapEscalado);
                        Handler handler = new Handler(Looper.getMainLooper());
                        final Context context2 = context;
                        final AppWidgetManager appWidgetManager2 = appWidgetManager;
                        final int[] iArr2 = iArr;
                        handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofPortadaRealWidget.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                EspinofPortadaRealWidget.pintar(context2, appWidgetManager2, iArr2, false);
                            }
                        });
                    } catch (Exception e) {
                    }
                }
            }).start();
        }
    }

    private static File archivoCache(Context context, int i) {
        File file = new File(context.getCacheDir(), "eporeal_imgs");
        if (!file.exists()) {
            file.mkdirs();
        }
        return new File(file, "portada_" + i + ".jpg");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void guardarCacheBitmap(Context context, int i, Bitmap bitmap) {
        Throwable th;
        FileOutputStream fileOutputStream;
        FileOutputStream fileOutputStream2;
        try {
            fileOutputStream2 = new FileOutputStream(archivoCache(context, i));
            try {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fileOutputStream2);
                fileOutputStream2.flush();
                if (fileOutputStream2 != null) {
                    try {
                        fileOutputStream2.close();
                    } catch (Exception e) {
                    }
                }
            } catch (Exception e2) {
                if (fileOutputStream2 != null) {
                    try {
                        fileOutputStream2.close();
                    } catch (Exception e3) {
                    }
                }
            } catch (Throwable th2) {
                th = th2;
                fileOutputStream = fileOutputStream2;
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                        throw th;
                    } catch (Exception e4) {
                        throw th;
                    }
                }
                throw th;
            }
        } catch (Exception e5) {
            fileOutputStream2 = null;
        } catch (Throwable th3) {
            th = th3;
            fileOutputStream = null;
        }
    }

    private static Bitmap leerCacheBitmap(Context context, int i) {
        File archivoCache = archivoCache(context, i);
        if (!archivoCache.exists() || archivoCache.length() == 0) {
            return null;
        }
        try {
            return BitmapFactory.decodeFile(archivoCache.getAbsolutePath());
        } catch (Exception e) {
            return null;
        }
    }

    private static Bitmap crearEscenaRespaldo(int i, boolean z) {
        int parseColor;
        int parseColor2;
        String str;
        int i2;
        int i3;
        Bitmap createBitmap = Bitmap.createBitmap(440, 132, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(0);
        RectF rectF = new RectF(0.0f, 0.0f, 440, 132);
        Path path = new Path();
        path.addRoundRect(rectF, 18.0f, 18.0f, Path.Direction.CW);
        canvas.clipPath(path);
        if (i == 1) {
            parseColor = Color.parseColor("#6B3E26");
            parseColor2 = Color.parseColor("#182635");
            int parseColor3 = Color.parseColor("#88FDBA74");
            int parseColor4 = Color.parseColor("#F59E0B");
            str = z ? "CARGANDO FOTO..." : "CINE · ESTRENOS";
            i2 = parseColor4;
            i3 = parseColor3;
        } else if (i == 2) {
            parseColor = Color.parseColor("#254B6E");
            parseColor2 = Color.parseColor("#101D2C");
            int parseColor5 = Color.parseColor("#887DD3FC");
            int parseColor6 = Color.parseColor("#38BDF8");
            str = z ? "CARGANDO FOTO..." : "SERIES · PLATAFORMAS";
            i2 = parseColor6;
            i3 = parseColor5;
        } else {
            parseColor = Color.parseColor("#7A4628");
            parseColor2 = Color.parseColor("#162332");
            int parseColor7 = Color.parseColor("#88FDBA74");
            int parseColor8 = Color.parseColor("#FB923C");
            str = z ? "CARGANDO FOTO..." : "ESPINOF · PORTADA";
            i2 = parseColor8;
            i3 = parseColor7;
        }
        Paint paint = new Paint(1);
        paint.setShader(new LinearGradient(0.0f, 0.0f, 440, 132, parseColor, parseColor2, Shader.TileMode.CLAMP));
        canvas.drawRect(rectF, paint);
        Paint paint2 = new Paint(1);
        paint2.setShader(new RadialGradient(440 * 0.72f, 132 * 0.36f, 132 * 0.75f, i3, 0, Shader.TileMode.CLAMP));
        canvas.drawRect(rectF, paint2);
        Paint paint3 = new Paint(1);
        paint3.setColor(i2);
        canvas.drawRoundRect(new RectF(16.0f, 16.0f, 50.0f, 21.0f), 3.0f, 3.0f, paint3);
        Paint paint4 = new Paint(1);
        paint4.setColor(-1);
        paint4.setTextSize(14.0f);
        canvas.drawText(str, 60.0f, 23.0f, paint4);
        return createBitmap;
    }

    private static PendingIntent crearIntentSiguiente(Context context) {
        Intent intent = new Intent(context, (Class<?>) EspinofPortadaRealWidget.class);
        intent.setAction(ACTION_SIGUIENTE);
        int i = 134217728;
        if (Build.VERSION.SDK_INT >= 23) {
            i = 201326592;
        }
        return PendingIntent.getBroadcast(context, 909, intent, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintar(Context context, AppWidgetManager appWidgetManager, int[] iArr, boolean z) {
        String str;
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int max = Math.max(1, sharedPreferences.getInt("eporeal_total", MAX_ITEMS));
        int i = sharedPreferences.getInt("eporeal_idx", 0) % max;
        StringBuilder sb = new StringBuilder("ESPINOF · ");
        if (i % MAX_ITEMS == 1) {
            str = "CINE";
        } else {
            str = i % MAX_ITEMS == 2 ? "SERIES" : "PORTADA";
        }
        String sb2 = sb.append(str).toString();
        String string = sharedPreferences.getString("eporeal_tit_" + i, "Últimas noticias de cine y series en Espinof");
        if (string == null || string.trim().isEmpty()) {
            string = "Últimas noticias de cine y series en Espinof";
        }
        Bitmap leerCacheBitmap = leerCacheBitmap(context, i);
        if (leerCacheBitmap == null) {
            leerCacheBitmap = crearEscenaRespaldo(i % MAX_ITEMS, z);
        }
        PendingIntent crearIntentSiguiente = crearIntentSiguiente(context);
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.esp_widget_espinof_portada_real);
        remoteViews.setTextViewText(R.id.txt_eporeal_meta, sb2);
        remoteViews.setTextViewText(R.id.txt_eporeal_contador, String.valueOf(i + 1) + " / " + max + "  ›");
        remoteViews.setTextViewText(R.id.txt_eporeal_titulo, string);
        remoteViews.setImageViewBitmap(R.id.img_eporeal_foto, leerCacheBitmap);
        remoteViews.setOnClickPendingIntent(R.id.eporeal_tarjeta, crearIntentSiguiente);
        appWidgetManager.updateAppWidget(iArr, remoteViews);
    }

    private static String limpiarTexto(String str) {
        String spanned;
        if (str == null) {
            return "";
        }
        String replaceAll = str.replaceAll("<!\\[CDATA\\[|\\]\\]>", "");
        if (Build.VERSION.SDK_INT >= 24) {
            spanned = Html.fromHtml(replaceAll, 0).toString();
        } else {
            spanned = Html.fromHtml(replaceAll).toString();
        }
        return spanned.replaceAll("\\s+", " ").trim();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static List<String[]> extraerItems(String str) {
        String str2;
        ArrayList arrayList = new ArrayList();
        if (str == null || str.length() == 0) {
            return arrayList;
        }
        Matcher matcher = Pattern.compile("<item\\b[^>]*>(.*?)</item>", 34).matcher(str);
        while (matcher.find() && arrayList.size() < MAX_ITEMS) {
            String group = matcher.group(1);
            String str3 = "";
            Matcher matcher2 = Pattern.compile("<title[^>]*>(.*?)</title>", 34).matcher(group);
            if (matcher2.find()) {
                str3 = limpiarTexto(matcher2.group(1));
            }
            if (!str3.isEmpty()) {
                String str4 = "";
                Matcher matcher3 = Pattern.compile("<img[^>]*src=[\"']([^\"']+)[\"']", 2).matcher(group);
                while (true) {
                    if (!matcher3.find()) {
                        str2 = "";
                        break;
                    }
                    str2 = limpiarTexto(matcher3.group(1));
                    if (str2.startsWith("http")) {
                        if (str4.isEmpty()) {
                            str4 = str2;
                        }
                        if (!str2.contains("375_142")) {
                            break;
                        }
                    }
                }
                if (!str2.isEmpty()) {
                    str4 = str2;
                }
                arrayList.add(new String[]{str3, str4});
            }
        }
        return arrayList;
    }

    private static HttpURLConnection abrirConexion(String str) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        httpURLConnection.setInstanceFollowRedirects(true);
        httpURLConnection.setUseCaches(false);
        httpURLConnection.setConnectTimeout(10000);
        httpURLConnection.setReadTimeout(12000);
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131.0.0.0 Mobile Safari/537.36");
        httpURLConnection.setRequestProperty("Referer", "https://www.espinof.com/");
        return httpURLConnection;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String descargarTexto(String str) throws Exception {
        HttpURLConnection abrirConexion = abrirConexion(str);
        InputStream inputStream = abrirConexion.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (true) {
            int read = inputStream.read(bArr);
            if (read != -1) {
                byteArrayOutputStream.write(bArr, 0, read);
            } else {
                inputStream.close();
                abrirConexion.disconnect();
                return byteArrayOutputStream.toString("UTF-8");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Bitmap descargarBitmapEscalado(String str, int i, int i2) throws Exception {
        HttpURLConnection abrirConexion = abrirConexion(str);
        InputStream inputStream = abrirConexion.getInputStream();
        Bitmap decodeStream = BitmapFactory.decodeStream(inputStream);
        inputStream.close();
        abrirConexion.disconnect();
        if (decodeStream == null) {
            return null;
        }
        int width = decodeStream.getWidth();
        int height = decodeStream.getHeight();
        if (width > 0 && height > 0) {
            float min = Math.min(i / width, i2 / height);
            if (min < 1.0f) {
                Bitmap createScaledBitmap = Bitmap.createScaledBitmap(decodeStream, Math.max(1, Math.round(width * min)), Math.max(1, Math.round(height * min)), true);
                if (createScaledBitmap != decodeStream) {
                    decodeStream.recycle();
                }
                return createScaledBitmap;
            }
            return decodeStream;
        }
        return decodeStream;
    }
}

package com.blackbearblan.widgets.w.s2;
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
import android.os.Build;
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
public class Spinoff2PilaWidget extends AppWidgetProvider {
    private static final String ACTION_PILA_SIGUIENTE = "com.blackbearblan.widgets.w.s2.ACTION_PILA_SIGUIENTE";
    private static final String FEED_URL = com.blackbearblan.widgets.T.en()
        ? "https://feeds.bbci.co.uk/news/rss.xml" : "https://www.espinof.com/index.xml";
    private static final int MAX_ITEMS = 3;
    private static final String PREFS = "spinoff2_pila_prefs";

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_PILA_SIGUIENTE.equals(intent.getAction())) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            sharedPreferences.edit().putInt("idx", (sharedPreferences.getInt("idx", 0) + 1) % Math.max(1, sharedPreferences.getInt("total", MAX_ITEMS))).apply();
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) Spinoff2PilaWidget.class));
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                mostrarActual(context, appWidgetManager, appWidgetIds);
                String string = sharedPreferences.getString("tit_0", "");
                if (string == null || string.isEmpty()) {
                    descargarYActualizar(context, appWidgetManager, appWidgetIds, null);
                }
            }
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            mostrarActual(context, appWidgetManager, iArr);
            descargarYActualizar(context, appWidgetManager, iArr, goAsync());
        }
    }

    private static void descargarYActualizar(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr, final BroadcastReceiver.PendingResult pendingResult) {
        new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.s2.Spinoff2PilaWidget.1
            @Override // java.lang.Runnable
            public void run() {
                Bitmap bajarBitmapLigero;
                try {
                    List parsearItems = Spinoff2PilaWidget.parsearItems(Spinoff2PilaWidget.bajarTexto(Spinoff2PilaWidget.FEED_URL));
                    if (!parsearItems.isEmpty()) {
                        int min = Math.min(Spinoff2PilaWidget.MAX_ITEMS, parsearItems.size());
                        SharedPreferences.Editor edit = context.getSharedPreferences(Spinoff2PilaWidget.PREFS, 0).edit();
                        edit.putInt("total", min);
                        for (int i = 0; i < min; i++) {
                            edit.putString("tit_" + i, ((String[]) parsearItems.get(i))[0]);
                            edit.putString("img_" + i, ((String[]) parsearItems.get(i))[1]);
                        }
                        edit.commit();
                        for (int i2 = 0; i2 < min; i2++) {
                            String str = ((String[]) parsearItems.get(i2))[1];
                            if (str != null && str.startsWith("http") && (bajarBitmapLigero = Spinoff2PilaWidget.bajarBitmapLigero(str, 240, 120)) != null) {
                                Spinoff2PilaWidget.guardarImg(context, i2, bajarBitmapLigero);
                            }
                        }
                        Spinoff2PilaWidget.mostrarActual(context, appWidgetManager, iArr);
                    }
                    if (pendingResult != null) {
                        try {
                            pendingResult.finish();
                        } catch (Exception e) {
                        }
                    }
                } catch (Exception e2) {
                    if (pendingResult != null) {
                        try {
                            pendingResult.finish();
                        } catch (Exception e3) {
                        }
                    }
                } catch (Throwable th) {
                    if (pendingResult != null) {
                        try {
                            pendingResult.finish();
                        } catch (Exception e4) {
                        }
                    }
                    throw th;
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void mostrarActual(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int max = Math.max(1, sharedPreferences.getInt("total", MAX_ITEMS));
        int i = sharedPreferences.getInt("idx", 0) % max;
        String string = sharedPreferences.getString("tit_" + i, com.blackbearblan.widgets.T.t("Tus noticias - Toca para cargar"));
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.s2_widget_spinoff2_pila);
        remoteViews.setTextViewText(R.id.s2p_tag, com.blackbearblan.widgets.T.t("TUS NOTICIAS"));
        remoteViews.setTextViewText(R.id.s2p_count, String.valueOf(i + 1) + " / " + max);
        remoteViews.setTextViewText(R.id.s2p_title, string);
        Bitmap leerImg = leerImg(context, i);
        if (leerImg != null) {
            remoteViews.setViewVisibility(R.id.s2p_img, 0);
            remoteViews.setImageViewBitmap(R.id.s2p_img, leerImg);
        } else {
            remoteViews.setViewVisibility(R.id.s2p_img, 8);
        }
        Intent intent = new Intent(context, (Class<?>) Spinoff2PilaWidget.class);
        intent.setAction(ACTION_PILA_SIGUIENTE);
        int i2 = 134217728;
        if (Build.VERSION.SDK_INT >= 23) {
            i2 = 201326592;
        }
        remoteViews.setOnClickPendingIntent(R.id.s2p_root, PendingIntent.getBroadcast(context, 199, intent, i2));
        com.blackbearblan.widgets.Style.u(appWidgetManager, iArr, remoteViews);
    }

    private static File imgFile(Context context, int i) {
        File file = new File(context.getCacheDir(), "s2_pila");
        if (!file.exists()) {
            file.mkdirs();
        }
        return new File(file, "n_" + i + ".jpg");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void guardarImg(Context context, int i, Bitmap bitmap) {
        Throwable th;
        FileOutputStream fileOutputStream;
        FileOutputStream fileOutputStream2;
        try {
            fileOutputStream2 = new FileOutputStream(imgFile(context, i));
            try {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 60, fileOutputStream2);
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

    private static Bitmap leerImg(Context context, int i) {
        File imgFile = imgFile(context, i);
        if (!imgFile.exists() || imgFile.length() == 0) {
            return null;
        }
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeFile(imgFile.getAbsolutePath(), options);
        } catch (Exception e) {
            return null;
        }
    }

    private static String limpiar(String str) {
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
    public static List<String[]> parsearItems(String str) {
        String str2;
        ArrayList arrayList = new ArrayList();
        if (str == null || str.isEmpty()) {
            return arrayList;
        }
        Matcher matcher = Pattern.compile("<item\\b[^>]*>(.*?)</item>", 34).matcher(str);
        while (matcher.find() && arrayList.size() < MAX_ITEMS) {
            String group = matcher.group(1);
            Matcher matcher2 = Pattern.compile("<title[^>]*>(.*?)</title>", 34).matcher(group);
            String limpiar = matcher2.find() ? limpiar(matcher2.group(1)) : "";
            if (!limpiar.isEmpty()) {
                Matcher matcher3 = Pattern.compile("<img[^>]*src=[\"']([^\"']+)[\"']", 2).matcher(group);
                while (true) {
                    if (!matcher3.find()) {
                        str2 = "";
                        break;
                    }
                    str2 = limpiar(matcher3.group(1));
                    if (str2.startsWith("http") && !str2.contains("375_142")) {
                        break;
                    }
                }
                if (str2.isEmpty()) {
                    Matcher matcher4 = Pattern.compile("<img[^>]*src=[\"']([^\"']+)[\"']", 2).matcher(group);
                    if (matcher4.find()) {
                        str2 = limpiar(matcher4.group(1));
                    }
                }
                if (str2.isEmpty()) {
                    // los medios en ingles ponen la foto en <media:thumbnail>
                    Matcher media = Pattern.compile("<media:(?:thumbnail|content)\\b[^>]*?url=[\"']([^\"']+)[\"']").matcher(group);
                    if (media.find()) str2 = limpiar(media.group(1));
                }
                arrayList.add(new String[]{limpiar, str2});
            }
        }
        return arrayList;
    }

    private static HttpURLConnection conectar(String str) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(str)).openConnection();
        httpURLConnection.setInstanceFollowRedirects(true);
        httpURLConnection.setConnectTimeout(10000);
        httpURLConnection.setReadTimeout(12000);
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15)");
        httpURLConnection.setRequestProperty("Referer", str.replaceFirst("(https?://[^/]+/).*", "$1"));
        return httpURLConnection;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String bajarTexto(String str) throws Exception {
        HttpURLConnection conectar = conectar(str);
        InputStream inputStream = conectar.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (true) {
            int read = inputStream.read(bArr);
            if (read != -1) {
                byteArrayOutputStream.write(bArr, 0, read);
            } else {
                inputStream.close();
                conectar.disconnect();
                return byteArrayOutputStream.toString("UTF-8");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Bitmap bajarBitmapLigero(String str, int i, int i2) throws Exception {
        HttpURLConnection conectar = conectar(str);
        InputStream inputStream = conectar.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (true) {
            int read = inputStream.read(bArr);
            if (read == -1) {
                break;
            }
            byteArrayOutputStream.write(bArr, 0, read);
        }
        inputStream.close();
        conectar.disconnect();
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        if (byteArray.length == 0) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length, options);
        int i3 = 1;
        while (true) {
            if (options.outWidth / i3 <= i * 2 && options.outHeight / i3 <= i2 * 2) {
                break;
            }
            i3 *= 2;
        }
        BitmapFactory.Options options2 = new BitmapFactory.Options();
        options2.inSampleSize = i3;
        options2.inPreferredConfig = Bitmap.Config.RGB_565;
        Bitmap decodeByteArray = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length, options2);
        if (decodeByteArray == null) {
            return null;
        }
        int width = decodeByteArray.getWidth();
        int height = decodeByteArray.getHeight();
        if (width > 0 && height > 0) {
            float min = Math.min(i / width, i2 / height);
            if (min < 1.0f) {
                Bitmap createScaledBitmap = Bitmap.createScaledBitmap(decodeByteArray, Math.max(1, Math.round(width * min)), Math.max(1, Math.round(height * min)), true);
                if (createScaledBitmap != decodeByteArray) {
                    decodeByteArray.recycle();
                }
                return createScaledBitmap;
            }
            return decodeByteArray;
        }
        return decodeByteArray;
    }
}

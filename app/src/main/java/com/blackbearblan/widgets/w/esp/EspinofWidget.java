package com.blackbearblan.widgets.w.esp;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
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
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Xml;
import android.widget.RemoteViews;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.xmlpull.v1.XmlPullParser;

/* loaded from: classes.dex */
public class EspinofWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH_ESPINOF = "com.blackbearblan.widgets.w.esp.ACTION_REFRESH_ESPINOF";
    private static final String[] FEEDS = {"https://www.espinof.com/feedburner.xml", "https://www.espinof.com/index.xml"};
    private static final String PREFS = "espinof_widget_prefs";

    private static class NoticiaItem {
        String enlace;
        String imagenUrl;
        String titulo;

        private NoticiaItem() {
            this.titulo = "";
            this.enlace = "";
            this.imagenUrl = "";
        }

        /* synthetic */ NoticiaItem(NoticiaItem noticiaItem) {
            this();
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        pintarYRefrescar(context, appWidgetManager, iArr);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH_ESPINOF.equals(action) || "android.appwidget.action.APPWIDGET_UPDATE".equals(action)) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            pintarYRefrescar(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) EspinofWidget.class)));
        }
    }

    private void pintarYRefrescar(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            renderizarDesdePrefs(context, appWidgetManager, iArr, "Sync...");
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    String str = "";
                    List list;
                    Bitmap bitmap;
                    Bitmap bitmap2;
                    String str2 = "";
                    try {
                        List arrayList = new ArrayList();
                        String[] strArr = EspinofWidget.FEEDS;
                        int length = strArr.length;
                        int i = 0;
                        while (true) {
                            if (i >= length) {
                                list = arrayList;
                                break;
                            }
                            try {
                                arrayList = EspinofWidget.this.parsearFeed(EspinofWidget.this.descargarTexto(strArr[i]));
                            } catch (Exception e) {
                                str2 = e.getClass().getSimpleName();
                            }
                            if (!arrayList.isEmpty()) {
                                list = arrayList;
                                break;
                            } else {
                                str2 = "XML sin items";
                                i++;
                            }
                        }
                        if (!list.isEmpty()) {
                            SharedPreferences.Editor edit = context.getSharedPreferences(EspinofWidget.PREFS, 0).edit();
                            NoticiaItem noticiaItem = (NoticiaItem) list.get(0);
                            String limpiarTexto = EspinofWidget.this.limpiarTexto(noticiaItem.titulo);
                            edit.putString("tit1", limpiarTexto);
                            edit.putString("url1", noticiaItem.enlace.isEmpty() ? "https://www.espinof.com" : noticiaItem.enlace);
                            String normalizarUrl = EspinofWidget.this.normalizarUrl(EspinofWidget.this.limpiarTexto(noticiaItem.imagenUrl));
                            if (normalizarUrl.isEmpty() && !noticiaItem.enlace.isEmpty()) {
                                normalizarUrl = EspinofWidget.this.normalizarUrl(EspinofWidget.this.extraerOgImageDePagina(noticiaItem.enlace));
                            }
                            if (normalizarUrl.isEmpty()) {
                                bitmap = null;
                            } else {
                                bitmap = EspinofWidget.this.descargarBitmapSeguro(normalizarUrl, 640, 280);
                            }
                            if (bitmap != null) {
                                EspinofWidget.this.guardarCacheBmp(context, "portada1.jpg", bitmap);
                                bitmap.recycle();
                                str = "Foto OK";
                            } else {
                                Bitmap crearPortadaEditorial = EspinofWidget.this.crearPortadaEditorial(640, 280, limpiarTexto, "ESPINOF");
                                EspinofWidget.this.guardarCacheBmp(context, "portada1.jpg", crearPortadaEditorial);
                                crearPortadaEditorial.recycle();
                                str = normalizarUrl.isEmpty() ? "Sin URL img" : "Err img";
                            }
                            if (list.size() > 1) {
                                NoticiaItem noticiaItem2 = (NoticiaItem) list.get(1);
                                edit.putString("tit2", EspinofWidget.this.limpiarTexto(noticiaItem2.titulo));
                                edit.putString("url2", noticiaItem2.enlace.isEmpty() ? "https://www.espinof.com" : noticiaItem2.enlace);
                                String normalizarUrl2 = EspinofWidget.this.normalizarUrl(EspinofWidget.this.limpiarTexto(noticiaItem2.imagenUrl));
                                String normalizarUrl3 = (!normalizarUrl2.isEmpty() || noticiaItem2.enlace.isEmpty()) ? normalizarUrl2 : EspinofWidget.this.normalizarUrl(EspinofWidget.this.extraerOgImageDePagina(noticiaItem2.enlace));
                                if (normalizarUrl3.isEmpty()) {
                                    bitmap2 = null;
                                } else {
                                    bitmap2 = EspinofWidget.this.descargarBitmapSeguro(normalizarUrl3, 180, 180);
                                }
                                if (bitmap2 != null) {
                                    EspinofWidget.this.guardarCacheBmp(context, "portada2.jpg", bitmap2);
                                    bitmap2.recycle();
                                } else {
                                    Bitmap crearPortadaEditorial2 = EspinofWidget.this.crearPortadaEditorial(180, 180, "ESP", "CINE");
                                    EspinofWidget.this.guardarCacheBmp(context, "portada2.jpg", crearPortadaEditorial2);
                                    crearPortadaEditorial2.recycle();
                                }
                            }
                            edit.putString("estado_img", str);
                            edit.apply();
                        } else {
                            str = str2.isEmpty() ? "Feed vacío" : str2;
                        }
                    } catch (Exception e2) {
                        String simpleName = e2.getClass().getSimpleName();
                        if (simpleName.length() > 14) {
                            simpleName = simpleName.substring(0, 14);
                        }
                        str = simpleName;
                    }
                    final String estado = str;
                    Handler handler = new Handler(Looper.getMainLooper());
                    final Context context2 = context;
                    final AppWidgetManager appWidgetManager2 = appWidgetManager;
                    final int[] iArr2 = iArr;
                    handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofWidget.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            EspinofWidget.this.renderizarDesdePrefs(context2, appWidgetManager2, iArr2, estado);
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void renderizarDesdePrefs(Context context, AppWidgetManager appWidgetManager, int[] iArr, String str) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        String string = sharedPreferences.getString("tit1", "Últimas noticias de cine y series en Espinof");
        String string2 = sharedPreferences.getString("url1", "https://www.espinof.com");
        String string3 = sharedPreferences.getString("tit2", "Estrenos, críticas y novedades del audiovisual");
        String string4 = sharedPreferences.getString("url2", "https://www.espinof.com");
        String string5 = sharedPreferences.getString("estado_img", str);
        if ("Sync...".equals(str)) {
            string5 = "Sync...";
        }
        String str2 = "ESPINOF · " + new SimpleDateFormat("EEE, d MMM", new Locale("es", "ES")).format(new Date()).toUpperCase(Locale.US);
        Bitmap crearBadgeLine = crearBadgeLine(48, 48);
        Bitmap cargarCacheBmp = cargarCacheBmp(context, "portada1.jpg");
        if (cargarCacheBmp == null) {
            cargarCacheBmp = crearPortadaEditorial(640, 280, string, "ESPINOF");
        }
        Bitmap cargarCacheBmp2 = cargarCacheBmp(context, "portada2.jpg");
        if (cargarCacheBmp2 == null) {
            cargarCacheBmp2 = crearPortadaEditorial(180, 180, "ESP", "CINE");
        }
        for (int i : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.esp_widget_espinof_portada);
            remoteViews.setImageViewBitmap(R.id.esp_img_badge, crearBadgeLine);
            remoteViews.setTextViewText(R.id.esp_txt_meta, str2);
            remoteViews.setTextViewText(R.id.esp_txt_accion, string5);
            remoteViews.setTextViewText(R.id.esp_txt_titulo, string);
            remoteViews.setImageViewBitmap(R.id.esp_img_portada, cargarCacheBmp);
            remoteViews.setTextViewText(R.id.esp_txt_sub_meta, "ESPINOF · DESTACADO");
            remoteViews.setTextViewText(R.id.esp_txt_secundaria, string3);
            remoteViews.setImageViewBitmap(R.id.esp_img_secundaria, cargarCacheBmp2);
            PendingIntent activity = PendingIntent.getActivity(context, (i * 70) + 1, new Intent("android.intent.action.VIEW", Uri.parse(string2)), 201326592);
            remoteViews.setOnClickPendingIntent(R.id.esp_img_portada, activity);
            remoteViews.setOnClickPendingIntent(R.id.esp_txt_titulo, activity);
            remoteViews.setOnClickPendingIntent(R.id.esp_tarjeta_secundaria, PendingIntent.getActivity(context, (i * 70) + 2, new Intent("android.intent.action.VIEW", Uri.parse(string4)), 201326592));
            Intent intent = new Intent(context, (Class<?>) EspinofWidget.class);
            intent.setAction(ACTION_REFRESH_ESPINOF);
            remoteViews.setOnClickPendingIntent(R.id.esp_txt_accion, PendingIntent.getBroadcast(context, (i * 70) + 3, intent, 201326592));
            com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String normalizarUrl(String str) {
        if (str == null) {
            return "";
        }
        String trim = str.trim();
        return trim.startsWith("//") ? "https:" + trim : trim;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String descargarTexto(String str) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(str)).openConnection();
        httpURLConnection.setConnectTimeout(12000);
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setInstanceFollowRedirects(true);
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");
        httpURLConnection.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, text/html, */*;q=0.8");
        httpURLConnection.setRequestProperty("Accept-Language", "es-ES,es;q=0.9,en;q=0.8");
        int responseCode = httpURLConnection.getResponseCode();
        if (responseCode < 200 || responseCode >= 400) {
            httpURLConnection.disconnect();
            throw new Exception("HTTP_" + responseCode);
        }
        InputStream inputStream = httpURLConnection.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4096];
        while (true) {
            int read = inputStream.read(bArr);
            if (read != -1) {
                byteArrayOutputStream.write(bArr, 0, read);
            } else {
                inputStream.close();
                httpURLConnection.disconnect();
                return byteArrayOutputStream.toString("UTF-8");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:12:0x001a, code lost:
    
        r0 = "";
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.lang.String extraerOgImageDePagina(java.lang.String r4) {
        /*
            r3 = this;
            java.lang.String r0 = r3.descargarTexto(r4)     // Catch: java.lang.Exception -> L32
            java.lang.String r1 = "<meta[^>]+(?:property|name)=[\"'](?:og:image|twitter:image)[\"'][^>]+content=[\"']([^\"']+)[\"']"
            r2 = 2
            java.util.regex.Pattern r1 = java.util.regex.Pattern.compile(r1, r2)     // Catch: java.lang.Exception -> L32
            java.util.regex.Matcher r1 = r1.matcher(r0)     // Catch: java.lang.Exception -> L32
            boolean r2 = r1.find()     // Catch: java.lang.Exception -> L32
            if (r2 == 0) goto L1b
            r0 = 1
            java.lang.String r0 = r1.group(r0)     // Catch: java.lang.Exception -> L32
        L1a:
            return r0
        L1b:
            java.lang.String r1 = "<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+(?:property|name)=[\"'](?:og:image|twitter:image)[\"']"
            r2 = 2
            java.util.regex.Pattern r1 = java.util.regex.Pattern.compile(r1, r2)     // Catch: java.lang.Exception -> L32
            java.util.regex.Matcher r0 = r1.matcher(r0)     // Catch: java.lang.Exception -> L32
            boolean r1 = r0.find()     // Catch: java.lang.Exception -> L32
            if (r1 == 0) goto L33
            r1 = 1
            java.lang.String r0 = r0.group(r1)     // Catch: java.lang.Exception -> L32
            goto L1a
        L32:
            r0 = move-exception
        L33:
            java.lang.String r0 = ""
            goto L1a
        */
        throw new UnsupportedOperationException("Method not decompiled: com.blackbearblan.widgets.w.esp.EspinofWidget.extraerOgImageDePagina(java.lang.String):java.lang.String");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bitmap descargarBitmapSeguro(String str, int i, int i2) {
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(str)).openConnection();
            httpURLConnection.setConnectTimeout(12000);
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setInstanceFollowRedirects(true);
            httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");
            httpURLConnection.setRequestProperty("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8");
            httpURLConnection.setRequestProperty("Referer", "https://www.espinof.com/");
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode < 200 || responseCode >= 400) {
                httpURLConnection.disconnect();
                return null;
            }
            InputStream inputStream = httpURLConnection.getInputStream();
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
            httpURLConnection.disconnect();
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            if (byteArray.length == 0) {
                return null;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length, options);
            if (options.outWidth <= 0 || options.outHeight <= 0) {
                return null;
            }
            int i3 = 1;
            while (true) {
                if (options.outWidth / i3 <= i * 2 && options.outHeight / i3 <= i2 * 2) {
                    break;
                }
                i3 *= 2;
            }
            BitmapFactory.Options options2 = new BitmapFactory.Options();
            options2.inSampleSize = Math.max(1, i3);
            Bitmap decodeByteArray = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length, options2);
            if (decodeByteArray == null) {
                return null;
            }
            Bitmap createScaledBitmap = Bitmap.createScaledBitmap(decodeByteArray, i, i2, true);
            if (createScaledBitmap != decodeByteArray) {
                decodeByteArray.recycle();
                return createScaledBitmap;
            }
            return createScaledBitmap;
        } catch (Exception e) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<NoticiaItem> parsearFeed(String str) {
        String attributeValue;
        ArrayList arrayList = new ArrayList();
        if (str != null && !str.trim().isEmpty()) {
            try {
                XmlPullParser newPullParser = Xml.newPullParser();
                newPullParser.setFeature("http://xmlpull.org/v1/doc/features.html#process-namespaces", false);
                newPullParser.setInput(new StringReader(str));
                String str2 = "";
                NoticiaItem noticiaItem = null;
                boolean z = false;
                for (int eventType = newPullParser.getEventType(); eventType != 1; eventType = newPullParser.next()) {
                    String name = newPullParser.getName();
                    if (eventType == 2) {
                        if ("item".equalsIgnoreCase(name) || "entry".equalsIgnoreCase(name)) {
                            noticiaItem = new NoticiaItem(null);
                            z = true;
                        } else if (z && noticiaItem != null) {
                            str2 = name == null ? "" : name.toLowerCase(Locale.US);
                            if ("enclosure".equals(str2) || "media:content".equals(str2) || "media:thumbnail".equals(str2)) {
                                String attributeValue2 = newPullParser.getAttributeValue(null, "url");
                                if (attributeValue2 != null && !attributeValue2.isEmpty() && noticiaItem.imagenUrl.isEmpty()) {
                                    noticiaItem.imagenUrl = attributeValue2;
                                }
                            } else if ("link".equals(str2) && noticiaItem.enlace.isEmpty() && (attributeValue = newPullParser.getAttributeValue(null, "href")) != null && !attributeValue.isEmpty()) {
                                noticiaItem.enlace = attributeValue;
                            }
                        }
                    } else if (eventType == 4 && z && noticiaItem != null) {
                        String text = newPullParser.getText();
                        if (text != null) {
                            if ("title".equals(str2)) {
                                noticiaItem.titulo = String.valueOf(noticiaItem.titulo) + text;
                            } else if ("link".equals(str2)) {
                                noticiaItem.enlace = String.valueOf(noticiaItem.enlace) + text;
                            } else if (("description".equals(str2) || "content:encoded".equals(str2) || "summary".equals(str2) || "content".equals(str2)) && noticiaItem.imagenUrl.isEmpty()) {
                                Matcher matcher = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", 2).matcher(text);
                                if (matcher.find()) {
                                    noticiaItem.imagenUrl = matcher.group(1);
                                }
                            }
                        }
                    } else if (eventType != 3) {
                        continue;
                    } else {
                        if (("item".equalsIgnoreCase(name) || "entry".equalsIgnoreCase(name)) && noticiaItem != null) {
                            noticiaItem.titulo = noticiaItem.titulo.trim();
                            noticiaItem.enlace = noticiaItem.enlace.trim();
                            if (!noticiaItem.titulo.isEmpty()) {
                                arrayList.add(noticiaItem);
                                if (arrayList.size() >= 3) {
                                    break;
                                }
                            }
                            noticiaItem = null;
                            z = false;
                        }
                        str2 = "";
                    }
                }
            } catch (Exception e) {
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String limpiarTexto(String str) {
        return str == null ? "" : str.replace("&amp;", "&").replace("&quot;", "\"").replace("&#039;", "'").replace("&apos;", "'").replace("&lt;", "<").replace("&gt;", ">").replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void guardarCacheBmp(Context context, String str, Bitmap bitmap) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(context.getCacheDir(), str));
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fileOutputStream);
            fileOutputStream.flush();
            fileOutputStream.close();
        } catch (Exception e) {
        }
    }

    private Bitmap cargarCacheBmp(Context context, String str) {
        try {
            File file = new File(context.getCacheDir(), str);
            if (!file.exists() || file.length() == 0) {
                return null;
            }
            return BitmapFactory.decodeFile(file.getAbsolutePath());
        } catch (Exception e) {
            return null;
        }
    }

    private Bitmap crearBadgeLine(int i, int i2) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4.0f);
        paint.setColor(Color.parseColor("#9FB3BE"));
        canvas.drawCircle(i * 0.5f, i2 * 0.5f, i * 0.34f, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(i * 0.5f, i2 * 0.5f, i * 0.11f, paint);
        return createBitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bitmap crearPortadaEditorial(int i, int i2, String str, String str2) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        Paint paint = new Paint(1);
        paint.setShader(new LinearGradient(0.0f, 0.0f, i, i2, Color.parseColor("#1F3744"), Color.parseColor("#0F1B22"), Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, 0.0f, i, i2, paint);
        Paint paint2 = new Paint(1);
        paint2.setColor(Color.parseColor("#FB923C"));
        paint2.setStrokeWidth(5.0f);
        canvas.drawLine(32.0f, 34.0f, 92.0f, 34.0f, paint2);
        Paint paint3 = new Paint(1);
        paint3.setTypeface(Typeface.create("sans-serif-medium", 1));
        paint3.setTextSize(22.0f);
        paint3.setColor(Color.parseColor("#CBD5E1"));
        canvas.drawText(str2, 104.0f, 42.0f, paint3);
        if (i >= 300) {
            Paint paint4 = new Paint(1);
            paint4.setTypeface(Typeface.create("sans-serif-light", 0));
            paint4.setTextSize(28.0f);
            paint4.setColor(Color.parseColor("#F8FAFC"));
            if (str != null && str.length() > 42) {
                str = String.valueOf(str.substring(0, 42)) + "...";
            } else if (str == null) {
                str = "";
            }
            canvas.drawText(str, 32.0f, i2 - 34.0f, paint4);
        }
        return createBitmap;
    }
}

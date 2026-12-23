package com.blackbearblan.widgets.w.esp;
import com.blackbearblan.widgets.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Xml;
import android.widget.RemoteViews;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.xmlpull.v1.XmlPullParser;

/* loaded from: classes.dex */
public class EspinofTextoWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH_TEXTO = "com.blackbearblan.widgets.w.esp.ACTION_REFRESH_TEXTO";
    private static final String[] FEEDS = {"https://www.espinof.com/feedburner.xml", "https://www.espinof.com/index.xml"};
    private static final String PREFS = "espinof_texto_prefs";

    private static class NoticiaSimple {
        String enlace;
        String titulo;

        private NoticiaSimple() {
            this.titulo = "";
            this.enlace = "";
        }

        /* synthetic */ NoticiaSimple(NoticiaSimple noticiaSimple) {
            this();
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        actualizarWidget(context, appWidgetManager, iArr);
    }

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_REFRESH_TEXTO.equals(action) || "android.appwidget.action.APPWIDGET_UPDATE".equals(action)) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            actualizarWidget(context, appWidgetManager, appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) EspinofTextoWidget.class)));
        }
    }

    private void actualizarWidget(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            pintar(context, appWidgetManager, iArr, "Sync...");
            new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofTextoWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    List list;
                    String substring;
                    String str = "Listo";
                    String str2 = "";
                    try {
                        List arrayList = new ArrayList();
                        String[] strArr = EspinofTextoWidget.FEEDS;
                        int length = strArr.length;
                        int i = 0;
                        while (true) {
                            if (i >= length) {
                                list = arrayList;
                                break;
                            }
                            try {
                                arrayList = EspinofTextoWidget.this.parsearTitulares(EspinofTextoWidget.this.descargarTexto(strArr[i]));
                            } catch (Exception e) {
                                str2 = e.getClass().getSimpleName();
                            }
                            if (!arrayList.isEmpty()) {
                                list = arrayList;
                                break;
                            } else {
                                str2 = "XML vacio";
                                i++;
                            }
                        }
                        if (!list.isEmpty()) {
                            SharedPreferences.Editor edit = context.getSharedPreferences(EspinofTextoWidget.PREFS, 0).edit();
                            for (int i2 = 0; i2 < Math.min(3, list.size()); i2++) {
                                NoticiaSimple noticiaSimple = (NoticiaSimple) list.get(i2);
                                edit.putString("tit_" + i2, EspinofTextoWidget.this.limpiarTexto(noticiaSimple.titulo));
                                edit.putString("url_" + i2, noticiaSimple.enlace.isEmpty() ? "https://www.espinof.com" : noticiaSimple.enlace);
                            }
                            edit.apply();
                        } else {
                            if (str2.isEmpty()) {
                                substring = "Sin datos";
                            } else {
                                substring = str2.length() > 14 ? str2.substring(0, 14) : str2;
                            }
                            str = substring;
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
                    handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.esp.EspinofTextoWidget.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            EspinofTextoWidget.this.pintar(context2, appWidgetManager2, iArr2, estado);
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pintar(Context context, AppWidgetManager appWidgetManager, int[] iArr, String str) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        String string = sharedPreferences.getString("tit_0", "Últimas noticias de cine y series en Espinof");
        String string2 = sharedPreferences.getString("url_0", "https://www.espinof.com");
        String string3 = sharedPreferences.getString("tit_1", "Estrenos, críticas y novedades del audiovisual");
        String string4 = sharedPreferences.getString("url_1", "https://www.espinof.com");
        String string5 = sharedPreferences.getString("tit_2", "Toca para leer o actualizar el feed");
        String string6 = sharedPreferences.getString("url_2", "https://www.espinof.com");
        String str2 = "ESPINOF · " + new SimpleDateFormat("EEE, d MMM", new Locale("es", "ES")).format(new Date()).toUpperCase(Locale.US);
        for (int i : iArr) {
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.esp_widget_espinof_texto);
            remoteViews.setTextViewText(R.id.txt_meta_top, str2);
            remoteViews.setTextViewText(R.id.txt_btn_refrescar, str);
            remoteViews.setTextViewText(R.id.txt_titular_principal, string);
            remoteViews.setTextViewText(R.id.txt_titular_dos, string3);
            remoteViews.setTextViewText(R.id.txt_titular_tres, string5);
            remoteViews.setOnClickPendingIntent(R.id.txt_titular_principal, abrirUrl(context, (i * 90) + 1, string2));
            remoteViews.setOnClickPendingIntent(R.id.txt_fila_dos, abrirUrl(context, (i * 90) + 2, string4));
            remoteViews.setOnClickPendingIntent(R.id.txt_fila_tres, abrirUrl(context, (i * 90) + 3, string6));
            Intent intent = new Intent(context, (Class<?>) EspinofTextoWidget.class);
            intent.setAction(ACTION_REFRESH_TEXTO);
            remoteViews.setOnClickPendingIntent(R.id.txt_btn_refrescar, PendingIntent.getBroadcast(context, (i * 90) + 4, intent, 201326592));
            com.blackbearblan.widgets.Style.u(appWidgetManager, i, remoteViews);
        }
    }

    private PendingIntent abrirUrl(Context context, int i, String str) {
        return PendingIntent.getActivity(context, i, new Intent("android.intent.action.VIEW", Uri.parse(str)), 201326592);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String descargarTexto(String str) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url(str)).openConnection();
        httpURLConnection.setConnectTimeout(12000);
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setInstanceFollowRedirects(true);
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");
        httpURLConnection.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*;q=0.8");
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
    public List<NoticiaSimple> parsearTitulares(String str) {
        String attributeValue;
        ArrayList arrayList = new ArrayList();
        if (str != null && !str.trim().isEmpty()) {
            try {
                XmlPullParser newPullParser = Xml.newPullParser();
                newPullParser.setFeature("http://xmlpull.org/v1/doc/features.html#process-namespaces", false);
                newPullParser.setInput(new StringReader(str));
                String str2 = "";
                NoticiaSimple noticiaSimple = null;
                boolean z = false;
                for (int eventType = newPullParser.getEventType(); eventType != 1; eventType = newPullParser.next()) {
                    String name = newPullParser.getName();
                    if (eventType == 2) {
                        if ("item".equalsIgnoreCase(name) || "entry".equalsIgnoreCase(name)) {
                            noticiaSimple = new NoticiaSimple(null);
                            z = true;
                        } else if (z && noticiaSimple != null) {
                            str2 = name == null ? "" : name.toLowerCase(Locale.US);
                            if ("link".equals(str2) && noticiaSimple.enlace.isEmpty() && (attributeValue = newPullParser.getAttributeValue(null, "href")) != null && !attributeValue.isEmpty()) {
                                noticiaSimple.enlace = attributeValue;
                            }
                        }
                    } else if (eventType == 4 && z && noticiaSimple != null) {
                        String text = newPullParser.getText();
                        if (text != null) {
                            if ("title".equals(str2)) {
                                noticiaSimple.titulo = String.valueOf(noticiaSimple.titulo) + text;
                            } else if ("link".equals(str2)) {
                                noticiaSimple.enlace = String.valueOf(noticiaSimple.enlace) + text;
                            }
                        }
                    } else if (eventType != 3) {
                        continue;
                    } else {
                        if (("item".equalsIgnoreCase(name) || "entry".equalsIgnoreCase(name)) && noticiaSimple != null) {
                            noticiaSimple.titulo = noticiaSimple.titulo.trim();
                            noticiaSimple.enlace = noticiaSimple.enlace.trim();
                            if (!noticiaSimple.titulo.isEmpty()) {
                                arrayList.add(noticiaSimple);
                                if (arrayList.size() >= 3) {
                                    break;
                                }
                            }
                            noticiaSimple = null;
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
}

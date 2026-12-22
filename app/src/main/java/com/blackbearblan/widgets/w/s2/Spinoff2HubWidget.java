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
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.Spanned;
import android.widget.RemoteViews;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class Spinoff2HubWidget extends AppWidgetProvider {
    private static final String ACTION_MAIL = "com.blackbearblan.widgets.w.s2.HUB_TAB_MAIL";
    private static final String ACTION_MSG = "com.blackbearblan.widgets.w.s2.HUB_TAB_MSG";
    private static final String ACTION_NEWS = "com.blackbearblan.widgets.w.s2.HUB_TAB_NEWS";
    private static final String ACTION_NEXT = "com.blackbearblan.widgets.w.s2.HUB_NEXT";
    private static final String ACTION_PREV = "com.blackbearblan.widgets.w.s2.HUB_PREV";
    private static final String FEED_URL = "https://www.espinof.com/index.xml";
    private static final String PREFS = "spinoff2_hub_prefs";
    private static final Handler UI_HANDLER = new Handler(Looper.getMainLooper());
    private static int stepToken = 0;

    @Override // android.appwidget.AppWidgetProvider, android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        boolean z;
        boolean z2;
        super.onReceive(context, intent);
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            String string = sharedPreferences.getString("tab", "none");
            boolean z3 = sharedPreferences.getBoolean("open", false) && !"none".equals(string);
            String str = null;
            if (ACTION_MAIL.equals(action) || ACTION_MSG.equals(action) || ACTION_NEWS.equals(action)) {
                if (ACTION_MAIL.equals(action)) {
                    str = "mail";
                } else {
                    str = ACTION_MSG.equals(action) ? "msg" : "news";
                }
                if (str.equals(string) && z3) {
                    str = "none";
                    z = true;
                    z2 = false;
                } else {
                    z = true;
                    z2 = true;
                }
            } else if (ACTION_NEXT.equals(action)) {
                if (!z3) {
                    str = "mail";
                    z = true;
                    z2 = true;
                } else if ("mail".equals(string)) {
                    str = "msg";
                    z = true;
                    z2 = true;
                } else if ("msg".equals(string)) {
                    str = "news";
                    z = true;
                    z2 = true;
                } else {
                    str = "mail";
                    z = true;
                    z2 = true;
                }
            } else if (!ACTION_PREV.equals(action)) {
                z = false;
                z2 = false;
            } else if (!z3) {
                str = "none";
                z = true;
                z2 = false;
            } else if ("news".equals(string)) {
                str = "msg";
                z = true;
                z2 = true;
            } else if ("msg".equals(string)) {
                str = "mail";
                z = true;
                z2 = true;
            } else {
                str = "none";
                z = true;
                z2 = false;
            }
            if (z) {
                sharedPreferences.edit().putString("tab", str).putBoolean("open", z2).apply();
                AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
                int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, (Class<?>) Spinoff2HubWidget.class));
                if (appWidgetIds != null && appWidgetIds.length > 0) {
                    if (z2) {
                        desplegarProgresivo(context.getApplicationContext(), appWidgetManager, appWidgetIds, "news".equals(str));
                    } else {
                        cancelarSecuencia();
                        pintarWidget(context, appWidgetManager, appWidgetIds, 0);
                    }
                }
            }
        }
    }

    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] iArr) {
        if (iArr != null && iArr.length != 0) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            boolean z = sharedPreferences.getBoolean("open", false) && !"none".equals(sharedPreferences.getString("tab", "none"));
            pintarWidget(context, appWidgetManager, iArr, z ? 3 : 0);
            cargarNoticias(context, appWidgetManager, iArr, goAsync(), z);
        }
    }

    private static synchronized int cancelarSecuencia() {
        int i;
        synchronized (Spinoff2HubWidget.class) {
            stepToken++;
            i = stepToken;
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static synchronized boolean esTokenActual(int i) {
        boolean z;
        synchronized (Spinoff2HubWidget.class) {
            z = i == stepToken;
        }
        return z;
    }

    private static void desplegarProgresivo(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr, final boolean z) {
        final int cancelarSecuencia = cancelarSecuencia();
        UI_HANDLER.removeCallbacksAndMessages(null);
        pintarWidget(context, appWidgetManager, iArr, 1);
        UI_HANDLER.postDelayed(new Runnable() { // from class: com.blackbearblan.widgets.w.s2.Spinoff2HubWidget.1
            @Override // java.lang.Runnable
            public void run() {
                if (!Spinoff2HubWidget.esTokenActual(cancelarSecuencia)) {
                    return;
                }
                Spinoff2HubWidget.pintarWidget(context, appWidgetManager, iArr, 2);
            }
        }, 500L);
        UI_HANDLER.postDelayed(new Runnable() { // from class: com.blackbearblan.widgets.w.s2.Spinoff2HubWidget.2
            @Override // java.lang.Runnable
            public void run() {
                if (!Spinoff2HubWidget.esTokenActual(cancelarSecuencia)) {
                    return;
                }
                Spinoff2HubWidget.pintarWidget(context, appWidgetManager, iArr, 3);
                if (!z) {
                    return;
                }
                Spinoff2HubWidget.cargarNoticias(context, appWidgetManager, iArr, null, true);
            }
        }, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void cargarNoticias(final Context context, final AppWidgetManager appWidgetManager, final int[] iArr, final BroadcastReceiver.PendingResult pendingResult, final boolean z) {
        new Thread(new Runnable() { // from class: com.blackbearblan.widgets.w.s2.Spinoff2HubWidget.3
            @Override // java.lang.Runnable
            public void run() {
                Spanned fromHtml;
                int i = 0;
                try {
                    HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(Spinoff2HubWidget.FEED_URL).openConnection();
                    httpURLConnection.setInstanceFollowRedirects(true);
                    httpURLConnection.setConnectTimeout(10000);
                    httpURLConnection.setReadTimeout(12000);
                    httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15)");
                    InputStream inputStream = httpURLConnection.getInputStream();
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[4096];
                    while (true) {
                        int read = inputStream.read(bArr);
                        if (read == -1) {
                            break;
                        } else {
                            byteArrayOutputStream.write(bArr, 0, read);
                        }
                    }
                    inputStream.close();
                    httpURLConnection.disconnect();
                    ArrayList arrayList = new ArrayList();
                    Matcher matcher = Pattern.compile("<item\\b[^>]*>(.*?)</item>", 34).matcher(byteArrayOutputStream.toString("UTF-8"));
                    while (matcher.find() && arrayList.size() < 3) {
                        Matcher matcher2 = Pattern.compile("<title[^>]*>(.*?)</title>", 34).matcher(matcher.group(1));
                        if (matcher2.find()) {
                            String replaceAll = matcher2.group(1).replaceAll("<!\\[CDATA\\[|\\]\\]>", "");
                            if (Build.VERSION.SDK_INT >= 24) {
                                fromHtml = Html.fromHtml(replaceAll, 0);
                            } else {
                                fromHtml = Html.fromHtml(replaceAll);
                            }
                            String trim = fromHtml.toString().replaceAll("\\s+", " ").trim();
                            if (!trim.isEmpty()) {
                                arrayList.add(trim);
                            }
                        }
                    }
                    if (!arrayList.isEmpty()) {
                        SharedPreferences.Editor edit = context.getSharedPreferences(Spinoff2HubWidget.PREFS, 0).edit();
                        while (i < 3) {
                            edit.putString("news_" + i, i < arrayList.size() ? (String) arrayList.get(i) : "Sin mas noticias en Espinof");
                            i++;
                        }
                        edit.apply();
                        if (z) {
                            Handler handler = Spinoff2HubWidget.UI_HANDLER;
                            final Context context2 = context;
                            final AppWidgetManager appWidgetManager2 = appWidgetManager;
                            final int[] iArr2 = iArr;
                            handler.post(new Runnable() { // from class: com.blackbearblan.widgets.w.s2.Spinoff2HubWidget.3.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Spinoff2HubWidget.pintarWidget(context2, appWidgetManager2, iArr2, 3);
                                }
                            });
                        }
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

    private static void pintarPaso(RemoteViews remoteViews, int i, int i2, int i3, int i4, String str) {
        boolean z = i3 >= i4;
        remoteViews.setViewVisibility(i, z ? 0 : 8);
        if (!z) {
            str = "";
        }
        remoteViews.setTextViewText(i2, str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pintarWidget(Context context, AppWidgetManager appWidgetManager, int[] iArr, int i) {
        String str;
        String string;
        String string2;
        String str2;
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        String string3 = sharedPreferences.getString("tab", "none");
        boolean z = sharedPreferences.getBoolean("open", false) && !"none".equals(string3) && i > 0;
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.s2_widget_spinoff2_hub);
        if (!z) {
            remoteViews.setTextViewText(R.id.s2h_label, "Notificacion");
            pintarPaso(remoteViews, R.id.s2h_pill_1, R.id.s2h_item_1, 0, 1, "");
            pintarPaso(remoteViews, R.id.s2h_pill_2, R.id.s2h_item_2, 0, 2, "");
            pintarPaso(remoteViews, R.id.s2h_pill_3, R.id.s2h_item_3, 0, 3, "");
        } else {
            if ("mail".equals(string3)) {
                str = "Notificacion · Correo";
                string = sharedPreferences.getString("mail_0", "Correo 1: Bandeja lista");
                String string4 = sharedPreferences.getString("mail_1", "Correo 2: Sin correos nuevos");
                string2 = sharedPreferences.getString("mail_2", "Correo 3: Pulsa para abrir Gmail");
                str2 = string4;
            } else if ("msg".equals(string3)) {
                str = "Notificacion · Mensajes";
                string = sharedPreferences.getString("msg_0", "Mensaje 1: Sin mensajes recientes");
                String string5 = sharedPreferences.getString("msg_1", "Mensaje 2: Conversaciones al dia");
                string2 = sharedPreferences.getString("msg_2", "Mensaje 3: Pulsa para abrir Mensajes");
                str2 = string5;
            } else {
                str = "Notificacion · Espinof";
                string = sharedPreferences.getString("news_0", "1. Cargando Espinof...");
                String string6 = sharedPreferences.getString("news_1", "2. Cargando Espinof...");
                string2 = sharedPreferences.getString("news_2", "3. Cargando Espinof...");
                str2 = string6;
            }
            remoteViews.setTextViewText(R.id.s2h_label, str);
            pintarPaso(remoteViews, R.id.s2h_pill_1, R.id.s2h_item_1, i, 1, string);
            pintarPaso(remoteViews, R.id.s2h_pill_2, R.id.s2h_item_2, i, 2, str2);
            pintarPaso(remoteViews, R.id.s2h_pill_3, R.id.s2h_item_3, i, 3, string2);
        }
        int i2 = Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728;
        remoteViews.setOnClickPendingIntent(R.id.s2h_btn_mail, PendingIntent.getBroadcast(context, 301, new Intent(context, (Class<?>) Spinoff2HubWidget.class).setAction(ACTION_MAIL), i2));
        remoteViews.setOnClickPendingIntent(R.id.s2h_btn_msg, PendingIntent.getBroadcast(context, 302, new Intent(context, (Class<?>) Spinoff2HubWidget.class).setAction(ACTION_MSG), i2));
        remoteViews.setOnClickPendingIntent(R.id.s2h_btn_news, PendingIntent.getBroadcast(context, 303, new Intent(context, (Class<?>) Spinoff2HubWidget.class).setAction(ACTION_NEWS), i2));
        remoteViews.setOnClickPendingIntent(R.id.s2h_btn_prev, PendingIntent.getBroadcast(context, 305, new Intent(context, (Class<?>) Spinoff2HubWidget.class).setAction(ACTION_PREV), i2));
        remoteViews.setOnClickPendingIntent(R.id.s2h_btn_next, PendingIntent.getBroadcast(context, 306, new Intent(context, (Class<?>) Spinoff2HubWidget.class).setAction(ACTION_NEXT), i2));
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("https://www.google.com"));
        intent.addFlags(268435456);
        remoteViews.setOnClickPendingIntent(R.id.s2h_search_circle, PendingIntent.getActivity(context, 304, intent, i2));
        for (int i3 : iArr) {
            appWidgetManager.updateAppWidget(i3, remoteViews);
        }
    }
}

package com.blackbearblan.widgets.w.musica;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.MediaDescription;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** El reproductor elegido y la lista que tiene puesta. */
final class Lista {
    private Lista() {}

    static String chosen(Context c) { return c.getSharedPreferences("vinil", 0).getString("reproductor", ""); }

    static void choose(Context c, String app) {
        c.getSharedPreferences("vinil", 0).edit().putString("reproductor", app).apply();
    }

    /** La sesion del elegido; si no esta abierto, la del que este sonando. */
    static MediaController controller(Context c) {
        List<MediaController> all = Now.sessions(c);
        String app = chosen(c);
        if (all != null) for (MediaController m : all) if (m.getPackageName().equals(app)) return m;
        if (!app.isEmpty()) return null;
        MediaController m = Now.player(c);
        return m == null || m.getPackageName().equals(c.getPackageName()) ? null : m;
    }

    /** Cambia cuando cambia la lista. */
    static String mark(Context c) {
        MediaController m = controller(c);
        List<MediaSession.QueueItem> q = m == null ? null : m.getQueue();
        if (q == null || q.isEmpty()) return "";
        return m.getPackageName() + q.size() + ":" + q.get(0).getQueueId() + ":" + q.get(q.size() - 1).getQueueId();
    }

    /** Todas las canciones que el reproductor ensena de su lista. Algunos solo ensenan una parte, o nada. */
    static List<Coleccion.Item> songs(Context c) {
        List<Coleccion.Item> out = new ArrayList<Coleccion.Item>();
        MediaController m = controller(c);
        List<MediaSession.QueueItem> q = m == null ? null : m.getQueue();
        if (q == null) return out;
        for (MediaSession.QueueItem one : q) {
            MediaDescription d = one.getDescription();
            if (d == null || d.getTitle() == null || out.size() >= 300) continue;
            Coleccion.Item it = new Coleccion.Item();
            it.title = d.getTitle().toString();
            it.artist = d.getSubtitle() == null ? "" : d.getSubtitle().toString();
            it.app = m.getPackageName();
            it.queue = one.getQueueId();
            it.remote = true;
            it.icon = d.getIconBitmap();
            it.picture = d.getIconUri() == null ? "" : d.getIconUri().toString();
            out.add(it);
        }
        return out;
    }

    /** Los reproductores de musica instalados, por nombre. */
    static List<String> players(Context c) {
        final PackageManager p = c.getPackageManager();
        Set<String> found = new LinkedHashSet<String>();
        for (ResolveInfo r : p.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC), 0))
            found.add(r.activityInfo.packageName);
        for (ResolveInfo r : p.queryIntentServices(new Intent("android.media.browse.MediaBrowserService"), 0))
            found.add(r.serviceInfo.packageName);
        for (ResolveInfo r : p.queryIntentActivities(new Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH), 0))
            found.add(r.activityInfo.packageName);
        Collections.addAll(found, "com.spotify.music", "com.google.android.apps.youtube.music", "deezer.android.app",
            "com.apple.android.music", "com.amazon.mp3", "com.aspiro.tidal", "com.soundcloud.android");
        List<String> apps = new ArrayList<String>();
        for (String app : found)
            if (!app.equals(c.getPackageName()) && p.getLaunchIntentForPackage(app) != null) apps.add(app);
        Collections.sort(apps, new Comparator<String>() {
            public int compare(String a, String b) {
                return label(p, a).compareToIgnoreCase(label(p, b));
            }
        });
        return apps;
    }

    static String label(PackageManager p, String app) {
        try {
            return p.getApplicationLabel(p.getApplicationInfo(app, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return app;
        }
    }
}

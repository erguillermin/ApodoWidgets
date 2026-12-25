package com.blackbearblan.widgets.w.rw;
import com.blackbearblan.widgets.R;

import android.app.Notification;
import android.content.SharedPreferences;
import android.service.notification.*;

public class Mails extends NotificationListenerService {
    @Override public void onListenerConnected() {
        com.blackbearblan.widgets.Perms.refresh(this);
        com.blackbearblan.widgets.w.musica.Watch.start(this);
        StatusBarNotification[] active = getActiveNotifications();
        if (active != null)
            for (StatusBarNotification n : active) com.blackbearblan.widgets.GmailStore.add(this, n);
    }

    @Override public void onListenerDisconnected() {
        com.blackbearblan.widgets.w.musica.Watch.stop();
    }

    @Override public void onNotificationPosted(StatusBarNotification s) {
        com.blackbearblan.widgets.GmailStore.add(this, s);
        if (s.getPackageName().equals("com.google.android.gm"))
            com.blackbearblan.widgets.Imap.syncLater(getApplicationContext(), null);
        Notification n = s.getNotification();
        if (!s.getPackageName().equals("com.google.android.gm")) return;
        if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
        CharSequence from = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence subject = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        if (from == null || subject == null) return;
        String mail = from + "\n" + subject;
        SharedPreferences p = Rail.prefs(this);
        String a = p.getString("m0", null), b = p.getString("m1", null);
        if (mail.equals(a) || mail.equals(b) || mail.equals(p.getString("m2", null))) return;
        SharedPreferences.Editor e = p.edit().putString("m0", mail);
        if (a != null) e.putString("m1", a);
        if (b != null) e.putString("m2", b);
        e.apply();
        Rail.draw(this);
    }
}

package com.blackbearblan.widgets.w.rw;
import com.blackbearblan.widgets.R;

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
    }
}

package com.blackbearblan.widgets;

import android.app.Activity;
import android.os.Bundle;

public class WidgetApp extends android.app.Application {
    static android.content.Context context;

    @Override public void onCreate() {
        super.onCreate();
        context = this;
        final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        main.postDelayed(new Runnable() {
            public void run() { if (unlocked()) Perms.refresh(context); }
        }, 1500);
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            public void onActivityCreated(Activity a, Bundle b) {}
            public void onActivityStarted(Activity a) {
                if (!unlocked()) return;
                Lang.watch(a); Lugar.auto(a); Perms.refresh(context);
            }
            public void onActivityResumed(Activity a) {}
            public void onActivityPaused(Activity a) {}
            public void onActivityStopped(Activity a) { if (unlocked()) Perms.refresh(context); }
            public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            public void onActivityDestroyed(Activity a) {}
        });
    }

    /** Antes del primer desbloqueo (al sonar una alarma) no se pueden leer los ajustes normales. */
    private boolean unlocked() {
        return android.os.Build.VERSION.SDK_INT < 24 || ((android.os.UserManager) getSystemService(USER_SERVICE)).isUserUnlocked();
    }
}

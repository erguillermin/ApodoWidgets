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
            public void run() { Perms.refresh(context); }
        }, 1500);
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            public void onActivityCreated(Activity a, Bundle b) {}
            public void onActivityStarted(Activity a) { Lang.watch(a); Lugar.auto(a); Perms.refresh(context); }
            public void onActivityResumed(Activity a) {}
            public void onActivityPaused(Activity a) {}
            public void onActivityStopped(Activity a) { Perms.refresh(context); }
            public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            public void onActivityDestroyed(Activity a) {}
        });
    }
}

package com.blackbearblan.widgets;

public class WidgetApp extends android.app.Application {
    static android.content.Context context;

    @Override public void onCreate() {
        super.onCreate();
        context = this;
    }
}

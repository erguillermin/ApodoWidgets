package com.blackbearblan.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews

class ProfileWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_profile)

            val xIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/Blackbearblan"))
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                xIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            com.blackbearblan.widgets.Pro.update(appWidgetManager, appWidgetId, views)
        }
    }
}

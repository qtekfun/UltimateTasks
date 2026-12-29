// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.quickadd

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.alforjadigital.ultimatetasks.R

/** A "New task" bar for the home screen (RF-17). It shows no data, so it never needs updating. */
class QuickAddWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val open = PendingIntent.getActivity(
            context,
            0,
            QuickAddActivity.intent(context),
            PendingIntent.FLAG_IMMUTABLE
        )
        val views = RemoteViews(context.packageName, R.layout.quick_add_widget)
        views.setOnClickPendingIntent(R.id.quick_add, open)
        manager.updateAppWidget(ids, views)
    }
}

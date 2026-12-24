package com.school.bells

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import java.time.LocalDateTime
import java.util.Locale

class BellWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, BellWidget::class.java))
            ids.forEach { update(context, manager, it) }
        }

        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            val state = BellCalculator.compute(LocalDateTime.now(), VacationStore.load(context))
            views.setTextViewText(R.id.widgetTitle, state.label)
            views.setTextViewText(R.id.widgetTimer, formatRemain(state.remainingSeconds))
            views.setTextViewText(R.id.widgetInfo, state.info)
            manager.updateAppWidget(id, views)
        }

        private fun formatRemain(sec: Long): String {
            if (sec <= 0) return "--:--"
            val m = sec / 60
            val s = sec % 60
            return String.format(Locale.US, "%02d:%02d", m, s)
        }
    }
}

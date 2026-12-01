package app.dadsidekick.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import app.dadsidekick.R
import app.dadsidekick.capture.CaptureActivity

/** Home-screen button: one tap and you're talking. */
class RecordWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        val tap = PendingIntent.getActivity(
            context,
            0,
            Intent(context, CaptureActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val views = RemoteViews(context.packageName, R.layout.widget_record).apply {
            setOnClickPendingIntent(R.id.widget_root, tap)
        }
        widgetIds.forEach { manager.updateAppWidget(it, views) }
    }
}

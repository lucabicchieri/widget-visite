package com.lucabicchieri.widgetvisite

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalTime
import java.util.Date
import java.util.Locale

class VisiteWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        render(context)
        RefreshWorker.schedule(context)
        RefreshWorker.refreshNow(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            RefreshWorker.refreshNow(context)
        }
    }

    override fun onEnabled(context: Context) {
        RefreshWorker.schedule(context)
    }

    companion object {
        const val ACTION_REFRESH = "com.lucabicchieri.widgetvisite.REFRESH"
        private const val NRG_COLOR = 0xFFF5A524.toInt()
        private const val PADEL_COLOR = 0xFF4FB6F0.toInt()

        fun render(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, VisiteWidget::class.java))
            if (ids.isEmpty()) return

            val store = Store(context)
            val views = RemoteViews(context.packageName, R.layout.widget_visite)
            val today = LocalDate.now().toString()
            val fresh = store.updatedDay == today
            val hour = LocalTime.now().hour

            val s1 = if (fresh) store.loadStats("stats1") else null
            val s2 = if (fresh) store.loadStats("stats2") else null
            fill(views, s1, NRG_COLOR, hour, R.id.total1, R.id.peak1, R.id.chart1, R.id.top1)
            fill(views, s2, PADEL_COLOR, hour, R.id.total2, R.id.peak2, R.id.chart2, R.id.top2)

            val status = when {
                !store.configured -> "apri l'app per configurare"
                store.lastError.isNotBlank() -> "errore, tocca per riprovare"
                store.updatedAt > 0 && fresh ->
                    "agg. " + SimpleDateFormat("HH:mm", Locale.ITALY).format(Date(store.updatedAt))
                else -> "tocca per aggiornare"
            }
            views.setTextViewText(R.id.updated, status)

            val intent = if (store.configured) {
                val i = Intent(context, VisiteWidget::class.java).setAction(ACTION_REFRESH)
                PendingIntent.getBroadcast(context, 0, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            } else {
                val i = Intent(context, MainActivity::class.java)
                PendingIntent.getActivity(context, 1, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            }
            views.setOnClickPendingIntent(R.id.root, intent)

            manager.updateAppWidget(ids, views)
        }

        private fun fill(
            views: RemoteViews, s: SiteStats?, color: Int, hour: Int,
            totalId: Int, peakId: Int, chartId: Int, topId: Int
        ) {
            if (s == null) {
                views.setTextViewText(totalId, "–")
                views.setTextViewText(peakId, "")
                views.setTextViewText(topId, "")
            } else {
                views.setTextViewText(totalId, NumberFormat.getIntegerInstance(Locale.ITALY).format(s.total))
                val peak = Chart.peakHour(s.hours, hour)
                views.setTextViewText(peakId, if (peak >= 0) "picco alle $peak:00" else "")
                views.setTextViewText(topId, if (s.topPage.isNotBlank()) "Più vista  ${s.topPage}" else "")
            }
            views.setImageViewBitmap(chartId, Chart.draw(s?.hours, color, hour))
        }
    }
}

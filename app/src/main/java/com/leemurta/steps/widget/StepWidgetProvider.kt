package com.leemurta.steps.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.leemurta.steps.MainActivity
import com.leemurta.steps.R
import com.leemurta.steps.data.StepRepository
import com.leemurta.steps.worker.SyncStepsWorker
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class StepWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onEnabled(context: Context) {
        scheduleSyncWork(context)
        // Kick off an immediate sync so the widget has real data right away
        WorkManager.getInstance(context)
            .enqueue(OneTimeWorkRequestBuilder<SyncStepsWorker>().build())
    }

    override fun onDisabled(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    companion object {
        private const val WORK_NAME = "step_sync_periodic"

        private val RING_IDS = listOf(
            R.id.ring_0, R.id.ring_1, R.id.ring_2,
            R.id.ring_3, R.id.ring_4, R.id.ring_5, R.id.ring_6
        )
        private val LABEL_IDS = listOf(
            R.id.label_0, R.id.label_1, R.id.label_2,
            R.id.label_3, R.id.label_4, R.id.label_5, R.id.label_6
        )
        private val STEPS_IDS = listOf(
            R.id.steps_0, R.id.steps_1, R.id.steps_2,
            R.id.steps_3, R.id.steps_4, R.id.steps_5, R.id.steps_6
        )

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, StepWidgetProvider::class.java)
            )
            ids.forEach { id -> updateWidget(context, manager, id) }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val repository = StepRepository(context)
            val weekSteps = repository.getWeekSteps()
            val goal = repository.getGoal()
            val ringSize = context.resources.getDimensionPixelSize(R.dimen.ring_size)
            val today = LocalDate.now()
            val dayFormatter = DateTimeFormatter.ofPattern("EEE")

            val views = RemoteViews(context.packageName, R.layout.step_widget)

            // Tap the widget to open MainActivity
            val tapIntent = Intent(context, MainActivity::class.java)
            val tapPending = PendingIntent.getActivity(
                context, 0, tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, tapPending)

            weekSteps.forEachIndexed { index, daySteps ->
                val bitmap = StepWidgetRenderer.renderRing(daySteps.steps, goal, ringSize)
                views.setImageViewBitmap(RING_IDS[index], bitmap)

                val date = if (daySteps.date.isNotEmpty()) {
                    LocalDate.parse(daySteps.date)
                } else {
                    today.minusDays((6 - index).toLong())
                }
                views.setTextViewText(
                    LABEL_IDS[index],
                    if (date.isEqual(today)) "Today" else date.format(dayFormatter)
                )

                val stepsText = when {
                    daySteps.steps == 0L    -> "—"
                    daySteps.steps >= 1000L -> String.format("%.1fk", daySteps.steps / 1000f)
                    else                    -> daySteps.steps.toString()
                }
                views.setTextViewText(STEPS_IDS[index], stepsText)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun scheduleSyncWork(context: Context) {
            val request = PeriodicWorkRequestBuilder<SyncStepsWorker>(1, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}

package com.leemurta.steps.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.leemurta.steps.data.StepRepository
import com.leemurta.steps.health.HealthConnectManager
import com.leemurta.steps.widget.StepWidgetProvider

class SyncStepsWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val healthManager = HealthConnectManager(applicationContext)
        val repository = StepRepository(applicationContext)

        if (!healthManager.isPermissionGranted()) {
            // Permission must be re-granted from the Activity — nothing to do here
            return Result.failure()
        }

        return try {
            val steps = healthManager.readLast7Days()
            repository.saveWeekSteps(steps)
            StepWidgetProvider.updateAllWidgets(applicationContext)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

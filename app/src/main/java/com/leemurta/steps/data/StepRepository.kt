package com.leemurta.steps.data

import android.content.Context
import android.content.SharedPreferences

data class DaySteps(
    val date: String, // ISO format: "2024-01-15"
    val steps: Long
)

class StepRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveWeekSteps(days: List<DaySteps>) {
        prefs.edit().apply {
            days.forEachIndexed { index, daySteps ->
                putLong("steps_$index", daySteps.steps)
                putString("date_$index", daySteps.date)
            }
            putLong(KEY_LAST_SYNC, System.currentTimeMillis())
            apply()
        }
    }

    fun getWeekSteps(): List<DaySteps> {
        return (0..6).map { index ->
            DaySteps(
                date = prefs.getString("date_$index", "") ?: "",
                steps = prefs.getLong("steps_$index", 0L)
            )
        }
    }

    fun getGoal(): Long = prefs.getLong(KEY_GOAL, DEFAULT_GOAL)

    fun setGoal(goal: Long) {
        prefs.edit().putLong(KEY_GOAL, goal).apply()
    }

    fun getLastSync(): Long = prefs.getLong(KEY_LAST_SYNC, 0L)

    companion object {
        private const val PREFS_NAME = "step_widget_prefs"
        private const val KEY_GOAL = "step_goal"
        private const val KEY_LAST_SYNC = "last_sync"
        const val DEFAULT_GOAL = 10_000L
    }
}

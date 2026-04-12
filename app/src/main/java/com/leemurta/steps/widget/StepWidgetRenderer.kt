package com.leemurta.steps.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

object StepWidgetRenderer {

    private val COLOR_GOAL_MET   = Color.parseColor("#30d158") // green
    private val COLOR_CLOSE      = Color.parseColor("#ff9f0a") // orange
    private val COLOR_IN_PROGRESS = Color.parseColor("#0a84ff") // blue
    private val COLOR_BG_RING    = Color.parseColor("#3a3a3c") // dark grey

    // Renders a single ring to a Bitmap. sizePx should be the pixel dimension of the ImageView.
    fun renderRing(steps: Long, goal: Long, sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val strokeWidth = sizePx * 0.12f
        val margin = strokeWidth / 2f + 2f
        val oval = RectF(margin, margin, sizePx - margin, sizePx - margin)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
        }

        // Background ring
        paint.color = COLOR_BG_RING
        canvas.drawOval(oval, paint)

        // Progress arc
        if (steps > 0 && goal > 0) {
            val pct = (steps.toFloat() / goal.toFloat()).coerceAtMost(1f)
            paint.color = when {
                pct >= 1.0f -> COLOR_GOAL_MET
                pct >= 0.8f -> COLOR_CLOSE
                else        -> COLOR_IN_PROGRESS
            }
            canvas.drawArc(oval, -90f, 360f * pct, false, paint)
        }

        return bitmap
    }
}

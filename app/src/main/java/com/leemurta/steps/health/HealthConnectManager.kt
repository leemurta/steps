package com.leemurta.steps.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.leemurta.steps.data.DaySteps
import java.time.LocalDate
import java.time.ZoneId

class HealthConnectManager(private val context: Context) {

    private val client: HealthConnectClient by lazy {
        HealthConnectClient.getOrCreate(context)
    }

    val requiredPermissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class)
    )

    suspend fun isPermissionGranted(): Boolean {
        return try {
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(requiredPermissions)
        } catch (e: Exception) {
            false
        }
    }

    // Returns 7 DaySteps ordered oldest → newest (index 0 = 6 days ago, index 6 = today)
    suspend fun readLast7Days(): List<DaySteps> {
        val today = LocalDate.now()
        val zone = ZoneId.systemDefault()

        return (6 downTo 0).map { daysBack ->
            val date = today.minusDays(daysBack.toLong())
            val start = date.atStartOfDay(zone).toInstant()
            val end = date.plusDays(1).atStartOfDay(zone).toInstant()

            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = StepsRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, end)
                )
            )

            val total = response.records.sumOf { it.count }
            DaySteps(date = date.toString(), steps = total)
        }
    }
}

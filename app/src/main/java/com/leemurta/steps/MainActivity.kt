package com.leemurta.steps

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.lifecycleScope
import com.leemurta.steps.health.HealthConnectManager
import com.leemurta.steps.widget.StepWidgetProvider
import kotlinx.coroutines.launch

// Entry point — only needed to grant Health Connect READ_STEPS permission.
// After permission is granted once, WorkManager handles everything in the background.
class MainActivity : AppCompatActivity() {

    private val healthManager by lazy { HealthConnectManager(this) }

    private val permissionLauncher = registerForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(healthManager.requiredPermissions)) {
            onPermissionGranted()
        } else {
            updateStatus("Permission denied. Please grant step access in Health Connect.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        lifecycleScope.launch {
            if (healthManager.isPermissionGranted()) {
                onPermissionGranted()
            } else {
                permissionLauncher.launch(healthManager.requiredPermissions)
            }
        }

        findViewById<Button>(R.id.btn_refresh).setOnClickListener {
            StepWidgetProvider.updateAllWidgets(this)
            updateStatus("Widget refreshed.")
        }
    }

    private fun onPermissionGranted() {
        updateStatus("Health Connect connected. Widget is active.")
        StepWidgetProvider.updateAllWidgets(this)
    }

    private fun updateStatus(message: String) {
        findViewById<TextView>(R.id.tv_status).text = message
    }
}

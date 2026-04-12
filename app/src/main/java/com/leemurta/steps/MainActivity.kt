package com.leemurta.steps

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.lifecycleScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.leemurta.steps.health.HealthConnectManager
import com.leemurta.steps.worker.SyncStepsWorker
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val healthManager by lazy { HealthConnectManager(this) }

    private val permissionLauncher = registerForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(healthManager.requiredPermissions)) {
            onPermissionGranted()
        } else {
            updateStatus("Permission denied. Open Health Connect and grant Steps access.")
            findViewById<Button>(R.id.btn_open_health_connect).visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnRefresh = findViewById<Button>(R.id.btn_refresh)
        val btnInstall = findViewById<Button>(R.id.btn_install_health_connect)
        val btnOpenHC = findViewById<Button>(R.id.btn_open_health_connect)

        btnRefresh.setOnClickListener { triggerSync() }

        btnInstall.setOnClickListener {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.healthdata"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }

        btnOpenHC.setOnClickListener {
            startActivity(
                packageManager.getLaunchIntentForPackage("com.google.android.apps.healthdata")
                    ?: Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.healthdata"))
            )
        }

        checkHealthConnect()
    }

    private fun checkHealthConnect() {
        when (HealthConnectClient.getSdkStatus(this)) {
            HealthConnectClient.SDK_UNAVAILABLE -> {
                updateStatus("Health Connect is not supported on this device.")
            }
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> {
                updateStatus("Health Connect needs to be installed.")
                findViewById<Button>(R.id.btn_install_health_connect).visibility = View.VISIBLE
            }
            HealthConnectClient.SDK_AVAILABLE -> {
                lifecycleScope.launch {
                    if (healthManager.isPermissionGranted()) {
                        onPermissionGranted()
                    } else {
                        updateStatus("Requesting Health Connect permission...")
                        permissionLauncher.launch(healthManager.requiredPermissions)
                    }
                }
            }
        }
    }

    private fun onPermissionGranted() {
        updateStatus("Connected. Syncing steps...")
        triggerSync()
    }

    private fun triggerSync() {
        // Run an immediate one-time sync, then WorkManager periodic takes over
        WorkManager.getInstance(this)
            .enqueue(OneTimeWorkRequestBuilder<SyncStepsWorker>().build())
        updateStatus("Syncing from Health Connect...")
    }

    private fun updateStatus(message: String) {
        findViewById<TextView>(R.id.tv_status).text = message
    }
}

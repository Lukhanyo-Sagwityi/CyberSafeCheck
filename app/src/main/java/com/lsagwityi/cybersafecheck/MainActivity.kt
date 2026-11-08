package com.lsagwityi.cybersafecheck

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.work.PeriodicWorkRequestBuilder
import com.google.android.material.appbar.MaterialToolbar
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

const val NOTIFICATION_CHANNEL_ID = "breach_check_reminders"
const val BREACH_REMINDER_WORK = "breach_check_reminder"
class MainActivity : AppCompatActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar= findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        createNotificationChannel()
        requestNotificationPermission()
        scheduleBreachReminder()

    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean{
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val navHostFragment=supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        as NavHostFragment
        val navController=navHostFragment.navController

        return NavigationUI.onNavDestinationSelected(
            item, navController) || super.onOptionsItemSelected(item)
    }
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID,
                    "Password Check Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Reminders to re-check password exposure"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(this, permission) !=
                PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(permission)
            }
        }
    }
    private fun scheduleBreachReminder() {
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val request = PeriodicWorkRequestBuilder<BreachCheckReminderWorker>(15,
                TimeUnit.MINUTES).setConstraints(constraints).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(BREACH_REMINDER_WORK,
                ExistingPeriodicWorkPolicy.KEEP, request)
    }
}

package com.matrusneh.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.matrusneh.app.databinding.ActivityMainBinding
import com.matrusneh.app.worker.CheckupReminderWorker
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ViewBinding — inflates activity_main.xml
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up Navigation Component
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Connect Bottom Navigation to Navigation Controller
        // This automatically highlights the correct tab and handles back navigation
        binding.bottomNavigation.setupWithNavController(navController)

        // Schedule a sample check-up reminder (3 days from now)
        // In real app, this would be set from user's actual check-up date
        scheduleCheckupReminder(
            checkupName = "Anomaly Scan",
            daysUntilCheckup = 12L
        )
    }

    /**
     * Schedule a WorkManager reminder for an upcoming check-up.
     * Fires 3 days before the check-up date.
     *
     * @param checkupName - Name of the check-up (e.g., "Anomaly Scan")
     * @param daysUntilCheckup - How many days away the check-up is
     */
    private fun scheduleCheckupReminder(checkupName: String, daysUntilCheckup: Long) {
        if (daysUntilCheckup <= 3) return  // Already close — don't schedule

        val inputData = workDataOf(
            CheckupReminderWorker.KEY_CHECKUP_NAME to checkupName,
            CheckupReminderWorker.KEY_DAYS_REMAINING to 3
        )

        val reminderRequest = OneTimeWorkRequestBuilder<CheckupReminderWorker>()
            .setInitialDelay(daysUntilCheckup - 3, TimeUnit.DAYS)
            .setInputData(inputData)
            .addTag("checkup_reminder")
            .build()

        // enqueueUniqueWork prevents duplicate reminders
        WorkManager.getInstance(this)
            .enqueue(reminderRequest)
    }
}
